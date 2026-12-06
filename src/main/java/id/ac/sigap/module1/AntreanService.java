package id.ac.sigap.module1;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import id.ac.sigap.dhttps://github.com/Afira911/SIGAP/pull/11/conflict?name=src%252Fmain%252Fjava%252Fid%252Fac%252Fsigap%252Fmodule1%252FAntreanService.java&base_oid=00b7fb160af8f6607f16dec033c4975ca24d5bf9&head_oid=3bd239fde4dff4ef3554d60dac9082678fea9e77ata.PoskoRepository;
import id.ac.sigap.model.PermintaanBantuan;
import id.ac.sigap.model.Posko;
import id.ac.sigap.module3.IndexService;
import id.ac.sigap.structures.ManualQueue;
import id.ac.sigap.structures.ManualStack;

public class AntreanService {

    private static final int KAPASITAS = 100;

    private final PoskoRepository repository;
    private final IndexService indexService;
    private final KecamatanRegistry registry;
  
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

  
    public long buatRequestIdBerikutnya() {
        if (requestIdBerikutnya <= 0 || requestIdBerikutnya == Long.MAX_VALUE) {
            throw new IllegalStateException("Nomor ID permintaan telah mencapai batas.");
        }
        return requestIdBerikutnya++;
    }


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

        posko.setStatus(Posko.STATUS_DALAM_PENYALURAN);
        posko.setStokLogistik(stokBaru);
        posko.setStatus(Posko.tentukanStatusAkhir(
                posko.getJumlahPengungsi(), posko.getStokLogistik()));

        queue.dequeue();
        hapusDariStack(request.getRequestId());
        indexService.perbarui(posko);

        return Optional.of(request);
    }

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
