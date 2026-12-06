package id.ac.sigap.module1;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.PermintaanBantuan;
import id.ac.sigap.model.Posko;
import id.ac.sigap.module3.IndexService;
import id.ac.sigap.structures.ManualQueue;
import id.ac.sigap.structures.ManualStack;

/**
 * Mengelola permintaan bantuan dengan Queue FIFO dan Stack LIFO.
 * Kedua struktur selalu menyimpan kumpulan ID pending yang sama.
 */
public class AntreanService {

    private static final int KAPASITAS = 100;

    private final PoskoRepository repository;
    private final IndexService indexService;
    private final KecamatanRegistry registry;

    // Nama field queue dan stack dipertahankan sesuai kontrak pengujian.
    private final ManualQueue<PermintaanBantuan> queue = new ManualQueue<>(KAPASITAS);
    private final ManualStack<PermintaanBantuan> stack = new ManualStack<>(KAPASITAS);

    private long requestIdBerikutnya = 1L;

    public AntreanService(
            PoskoRepository repository,
            IndexService indexService,
            KecamatanRegistry registry) {

        if (repository == null || indexService == null || registry == null) {
            throw new IllegalArgumentException("Repository, IndexService, dan Registry tidak boleh null.");
        }

        this.repository = repository;
        this.indexService = indexService;
        this.registry = registry;
    }

    /**
     * Menghasilkan ID unik yang terus meningkat dan tidak menggunakan ulang ID.
     */
    public long buatRequestIdBerikutnya() {
        if (requestIdBerikutnya <= 0 || requestIdBerikutnya == Long.MAX_VALUE) {
            throw new IllegalStateException("Nomor ID permintaan telah mencapai batas.");
        }
        return requestIdBerikutnya++;
    }

    /**
     * Memasukkan permintaan setelah seluruh validasi selesai.
     * Tidak ada struktur yang diubah jika permintaan ditolak.
     */
    public boolean tambahAntrean(PermintaanBantuan request) {
        if (request == null) {
            return false;
        }

        String kode = request.getKodePosko();
        if (!KodePoskoValidator.validasiKodePosko(kode)) {
            return false;
        }

        Optional<Posko> hasilCari = repository.cariByKode(kode);
        if (hasilCari.isEmpty()) {
            return false;
        }

        double jumlahKg = request.getJumlahBantuanKg();
        if (!Double.isFinite(jumlahKg) || jumlahKg <= 0.0) {
            return false;
        }

        Posko posko = hasilCari.get();
        if (!Double.isFinite(posko.getStokLogistik())
                || !Double.isFinite(posko.getStokLogistik() + jumlahKg)) {
            return false;
        }

        if (queue.isFull() || stack.isFull()) {
            return false;
        }

        if (request.getRequestId() <= 0 || sudahPending(request.getRequestId())) {
            return false;
        }

        // Semua kondisi penolakan diperiksa sebelum mutasi pertama.
        queue.enqueue(request);
        stack.push(request);
        registry.daftarkan(posko.getKecamatan());
        return true;
    }

    private boolean sudahPending(long requestId) {
        for (PermintaanBantuan request : daftarPending()) {
            if (request.getRequestId() == requestId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Memproses permintaan tertua. Jika penambahan stok menghasilkan infinity,
     * state Queue, Stack, stok, dan status dibiarkan tetap.
     */
    public Optional<PermintaanBantuan> prosesAntrean() {
        if (queue.isEmpty()) {
            return Optional.empty();
        }

        PermintaanBantuan request = queue.peek();
        Posko posko = repository.cariByKode(request.getKodePosko())
                .orElseThrow(() -> new IllegalStateException(
                        "Posko untuk permintaan " + request.getRequestId() + " tidak ditemukan."));

        double stokBaru = posko.getStokLogistik() + request.getJumlahBantuanKg();
        if (!Double.isFinite(stokBaru)) {
            throw new IllegalStateException("Penambahan stok melampaui batas bilangan double.");
        }

        // Perubahan domain dilakukan setelah seluruh pemeriksaan yang berpotensi gagal.
        posko.setStatus(Posko.STATUS_DALAM_PENYALURAN);
        posko.setStokLogistik(stokBaru);
        posko.setStatus(Posko.tentukanStatusAkhir(
                posko.getJumlahPengungsi(), posko.getStokLogistik()));

        queue.dequeue();
        hapusDariStack(request.getRequestId());
        indexService.perbarui(posko);

        return Optional.of(request);
    }

    /**
     * Menghapus ID yang diproses dari dasar Stack tanpa mengubah urutan sisanya.
     */
    private void hapusDariStack(long requestId) {
        ManualStack<PermintaanBantuan> sementara = new ManualStack<>(KAPASITAS);

        while (!stack.isEmpty()) {
            sementara.push(stack.pop());
        }

        while (!sementara.isEmpty()) {
            PermintaanBantuan tersimpan = sementara.pop();
            if (tersimpan.getRequestId() != requestId) {
                stack.push(tersimpan);
            }
        }
    }

    /**
     * Membatalkan input pending terbaru (LIFO) dan menghapus ID yang sama
     * dari Queue tanpa mengubah urutan FIFO item lainnya.
     */
    public boolean undoInputTerakhir() {
        if (stack.isEmpty()) {
            return false;
        }

        PermintaanBantuan terakhir = stack.pop();
        List<PermintaanBantuan> tersisa = new ArrayList<>();

        while (!queue.isEmpty()) {
            PermintaanBantuan current = queue.dequeue();
            if (current.getRequestId() != terakhir.getRequestId()) {
                tersisa.add(current);
            }
        }

        for (PermintaanBantuan request : tersisa) {
            queue.enqueue(request);
        }

        return true;
    }

    public int jumlahPending() {
        return queue.size();
    }

    /**
     * Mengembalikan salinan isi Queue dalam urutan FIFO.
     */
    public List<PermintaanBantuan> daftarPending() {
        List<PermintaanBantuan> hasil = new ArrayList<>();
        int jumlah = queue.size();

        for (int i = 0; i < jumlah; i++) {
            PermintaanBantuan request = queue.dequeue();
            hasil.add(request);
            queue.enqueue(request);
        }

        return hasil;
    }

    /**
     * Menjumlahkan pengungsi secara rekursif mulai dari indeks tertentu.
     */
    public static int hitungTotalPengungsiRekursif(List<Posko> daftar, int index) {
        if (daftar == null || index < 0) {
            throw new IllegalArgumentException("Daftar tidak boleh null dan indeks tidak boleh negatif.");
        }

        if (index >= daftar.size()) {
            return 0;
        }

        return daftar.get(index).getJumlahPengungsi()
                + hitungTotalPengungsiRekursif(daftar, index + 1);
    }
}
