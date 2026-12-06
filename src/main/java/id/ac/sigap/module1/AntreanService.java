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

public class AntreanService {

    private static final int KAPASITAS = 100;

    private final PoskoRepository repository;
    private final IndexService indexService;
    private final KecamatanRegistry kecamatanRegistry;

    private final ManualQueue<PermintaanBantuan> queue = new ManualQueue<>(KAPASITAS);
    private final ManualStack<PermintaanBantuan> stack = new ManualStack<>(KAPASITAS);

    private long requestIdBerikutnya = 1;

    public AntreanService(PoskoRepository repository, IndexService indexService,
            KecamatanRegistry kecamatanRegistry) {
        if (repository == null || indexService == null || kecamatanRegistry == null) {
            throw new IllegalArgumentException(
                    "Repository, IndexService, dan KecamatanRegistry tidak boleh null.");
        }
        this.repository = repository;
        this.indexService = indexService;
        this.kecamatanRegistry = kecamatanRegistry;
    }

    /**
     * Menambah permintaan ke Queue dan Stack. Semua pemeriksaan dilakukan sebelum
     * state diubah, sehingga penolakan tidak meninggalkan jejak.
     *
     * @return true jika diterima; false jika null, format/kode posko tidak valid,
     *         ID sudah pending, stok akan melampaui batas bilangan, atau
     *         Queue/Stack
     *         penuh
     */
    public boolean tambahAntrean(PermintaanBantuan permintaan) {
        if (permintaan == null) {
            return false;
        }
        String kode = permintaan.getKodePosko();
        if (!KodePoskoValidator.validasiKodePosko(kode)) {
            return false;
        }
        Optional<Posko> posko = repository.cariByKode(kode);
        if (posko.isEmpty()) {
            return false;
        }
        if (!Double.isFinite(posko.get().getStokLogistik() + permintaan.getJumlahBantuanKg())) {
            return false;
        }
        if (queue.isFull() || stack.isFull()) {
            return false;
        }
        if (sudahPending(permintaan.getRequestId())) {
            return false;
        }

        queue.enqueue(permintaan);
        stack.push(permintaan);
        kecamatanRegistry.daftarkan(posko.get().getKecamatan());
        return true;
    }

    /**
     * Memproses permintaan tertua (FR-06): tambah stok, hitung status akhir, buang
     * dari Stack, lalu perbarui indeks BST dan Hash.
     *
     * @return permintaan yang diproses, atau kosong jika tidak ada yang pending
     * @throws IllegalStateException jika posko permintaan hilang dari repository
     *                               atau stok baru melampaui batas bilangan; state
     *                               tidak diubah
     */
    public Optional<PermintaanBantuan> prosesAntrean() {
        PermintaanBantuan terdepan = queue.peek();
        if (terdepan == null) {
            return Optional.empty();
        }
        // Semua yang bisa gagal diperiksa sebelum dequeue agar state tetap utuh.
        Posko posko = repository.cariByKode(terdepan.getKodePosko())
                .orElseThrow(() -> new IllegalStateException(
                        "Posko tidak ditemukan: " + terdepan.getKodePosko()));
        double stokBaru = posko.getStokLogistik() + terdepan.getJumlahBantuanKg();
        if (!Double.isFinite(stokBaru)) {
            throw new IllegalStateException(
                    "Stok baru melampaui batas untuk posko " + posko.getKodePosko() + ".");
        }

        queue.dequeue();
        posko.setStatus(Posko.STATUS_DALAM_PENYALURAN);
        posko.setStokLogistik(stokBaru);
        posko.setStatus(Posko.tentukanStatusAkhir(posko.getJumlahPengungsi(), posko.getStokLogistik()));

        if (!hapusDariStack(terdepan.getRequestId())) {
            throw new IllegalStateException(
                    "Queue dan Stack tidak sinkron untuk request " + terdepan.getRequestId() + ".");
        }
        indexService.perbarui(posko);
        return Optional.of(terdepan);
    }

    /**
     * Membatalkan input terbaru yang masih pending: pop dari Stack, lalu bangun
     * ulang Queue tanpa ID itu. Permintaan yang sudah diproses tidak bisa di-undo.
     *
     * @return true jika ada yang dibatalkan; false jika tidak ada yang pending
     */
    public boolean undoInputTerakhir() {
        PermintaanBantuan target = stack.pop();
        if (target == null) {
            return false;
        }

        boolean ditemukan = false;
        int jumlah = queue.size();
        for (int i = 0; i < jumlah; i++) {
            PermintaanBantuan item = queue.dequeue();
            if (item.getRequestId() == target.getRequestId()) {
                ditemukan = true;
            } else {
                queue.enqueue(item);
            }
        }
        if (!ditemukan) {
            stack.push(target);
            throw new IllegalStateException(
                    "Queue dan Stack tidak sinkron untuk request " + target.getRequestId() + ".");
        }
        return true;
    }

    /** Jumlah permintaan yang masih pending. */
    public int jumlahPending() {
        return queue.size();
    }

    /**
     * Total pengungsi secara rekursif.
     *
     * @param list  daftar posko
     * @param index indeks awal (0 untuk seluruh daftar)
     * @return jumlah pengungsi dari {@code index} sampai akhir; 0 jika
     *         {@code index >= list.size()}
     * @throws IllegalArgumentException jika list null atau index negatif
     */
    public static int hitungTotalPengungsiRekursif(List<Posko> list, int index) {
        if (list == null) {
            throw new IllegalArgumentException("Daftar posko tidak boleh null.");
        }
        if (index < 0) {
            throw new IllegalArgumentException("Indeks tidak boleh negatif.");
        }
        if (index >= list.size()) {
            return 0;
        }
        return list.get(index).getJumlahPengungsi() + hitungTotalPengungsiRekursif(list, index + 1);
    }

    /**
     * ID permintaan berikutnya: mulai dari 1, hanya naik, tidak pernah dipakai
     * ulang.
     */
    public long buatRequestIdBerikutnya() {
        return requestIdBerikutnya++;
    }

    /** Salinan permintaan pending, urutan FIFO (tertua lebih dulu). */
    public List<PermintaanBantuan> daftarPending() {
        List<PermintaanBantuan> hasil = new ArrayList<>();
        int jumlah = queue.size();
        // Putar Queue satu putaran penuh; urutan asli kembali dan tidak pernah penuh.
        for (int i = 0; i < jumlah; i++) {
            PermintaanBantuan item = queue.dequeue();
            hasil.add(item);
            queue.enqueue(item);
        }
        return hasil;
    }

    private boolean sudahPending(long requestId) {
        for (PermintaanBantuan pending : daftarPending()) {
            if (pending.getRequestId() == requestId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Membuang satu ID dari Stack tanpa mengubah urutan sisanya.
     * Pop semua ke Stack penampung (urutan terbalik), lewati ID target, lalu pop
     * penampung dan push kembali sehingga urutan asli pulih.
     *
     * @return true jika ID ditemukan dan dibuang
     */
    private boolean hapusDariStack(long requestId) {
        ManualStack<PermintaanBantuan> penampung = new ManualStack<>(KAPASITAS);
        boolean ditemukan = false;
        while (!stack.isEmpty()) {
            PermintaanBantuan item = stack.pop();
            if (item.getRequestId() == requestId) {
                ditemukan = true;
            } else {
                penampung.push(item);
            }
        }
        while (!penampung.isEmpty()) {
            stack.push(penampung.pop());
        }
        return ditemukan;
    }
}
