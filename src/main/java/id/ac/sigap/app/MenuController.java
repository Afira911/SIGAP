package id.ac.sigap.app;

import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.PermintaanBantuan;
import id.ac.sigap.model.Posko;
import id.ac.sigap.module1.AntreanService;
import id.ac.sigap.module1.KecamatanRegistry;
import id.ac.sigap.module1.KodePoskoValidator;
import id.ac.sigap.module2.BenchmarkService;
import id.ac.sigap.module2.BenchmarkService.BenchmarkResult;
import id.ac.sigap.module2.SortSearchService;
import id.ac.sigap.module3.IndexService;
import id.ac.sigap.module4.PoskoGraph;
import id.ac.sigap.module4.PoskoGraph.MstResult;
import id.ac.sigap.module4.PoskoGraph.Sisi;
import id.ac.sigap.structures.ManualQueue;
import id.ac.sigap.util.ConsoleInput;
import id.ac.sigap.util.DisplayFormatter;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Orkestrasi menu CLI. Kelas ini hanya membaca input, memanggil service modul, dan
 * mencetak hasil; aturan bisnis tetap berada di service masing-masing modul.
 */
public class MenuController {

    private final ConsoleInput input;
    private final PrintStream out;
    private final PoskoRepository repository;
    private final IndexService indexService;
    private final AntreanService antreanService;
    private final KecamatanRegistry kecamatanRegistry;
    private final SortSearchService sortSearchService;
    private final BenchmarkService benchmarkService;
    private final PoskoGraph graph;

    public MenuController(ConsoleInput input, PrintStream out, PoskoRepository repository,
            IndexService indexService, AntreanService antreanService,
            KecamatanRegistry kecamatanRegistry, SortSearchService sortSearchService,
            BenchmarkService benchmarkService, PoskoGraph graph) {
        this.input = Objects.requireNonNull(input);
        this.out = Objects.requireNonNull(out);
        this.repository = Objects.requireNonNull(repository);
        this.indexService = Objects.requireNonNull(indexService);
        this.antreanService = Objects.requireNonNull(antreanService);
        this.kecamatanRegistry = Objects.requireNonNull(kecamatanRegistry);
        this.sortSearchService = Objects.requireNonNull(sortSearchService);
        this.benchmarkService = Objects.requireNonNull(benchmarkService);
        this.graph = Objects.requireNonNull(graph);
    }

    /** Menjalankan aplikasi sampai pengguna memilih keluar atau input habis. */
    public void jalankan() {
        try {
            tampilkanRingkasanAwal();
            boolean lanjut = true;
            while (lanjut) {
                out.println();
                out.println(DisplayFormatter.menuUtama());
                int pilihan = input.bacaPilihan("Pilih menu: ", 0, 6);
                lanjut = tanganiPilihanUtama(pilihan);
            }
        } catch (ConsoleInput.InputBerakhirException e) {
            out.println();
            out.println("Input berakhir. Keluar dari SIGAP.");
        }
    }

    private void tampilkanRingkasanAwal() {
        out.println(DisplayFormatter.banner());
        out.println("Posko dimuat       : " + repository.jumlahPosko());
        out.println("Total pengungsi    : "
                + AntreanService.hitungTotalPengungsiRekursif(repository.getDaftarPosko(), 0));
        out.println("Kecamatan unik     : " + kecamatanRegistry.getWilayahUnik().size());
        out.println("Vertex graph       : " + graph.initMatriksPosko().length);
        out.println("Kapasitas antrean  : " + ManualQueue.DEFAULT_CAPACITY
                + " (pending: " + antreanService.jumlahPending() + ")");
    }

    private boolean tanganiPilihanUtama(int pilihan) {
        try {
            switch (pilihan) {
                case 1 -> inputPermintaan();
                case 2 -> menuAntrean();
                case 3 -> menuUrutCari();
                case 4 -> menuIndeks();
                case 5 -> menuGraph();
                case 6 -> jalankanBenchmark();
                default -> {
                    out.println("Terima kasih. Keluar dari SIGAP.");
                    return false;
                }
            }
        } catch (ConsoleInput.InputBerakhirException e) {
            throw e;
        } catch (RuntimeException e) {
            out.println("Operasi gagal: " + pesan(e) + " Kembali ke menu utama.");
        }
        return true;
    }

    private static String pesan(RuntimeException e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() + "." : e.getMessage();
    }

    // ---------- Menu 1: input permintaan ----------

    private void inputPermintaan() {
        out.println("--- Input Permintaan Bantuan ---");
        String kode = input.bacaTeks("Kode posko (contoh PSK-CWD-012): ");
        Optional<Double> jumlah = input.bacaBilanganDesimal("Jumlah bantuan (kg): ");

        if (!KodePoskoValidator.validasiKodePosko(kode)) {
            out.println("Format kode posko tidak valid. Gunakan format PSK-WIL-NNN, misalnya PSK-CWD-012.");
            return;
        }
        Optional<Posko> posko = repository.cariByKode(kode);
        if (posko.isEmpty()) {
            out.println("Kode posko tidak ditemukan: " + kode);
            return;
        }
        if (jumlah.isEmpty() || jumlah.get() <= 0.0) {
            out.println("Jumlah bantuan tidak valid. Masukkan bilangan lebih dari 0 (kg).");
            return;
        }
        if (antreanService.jumlahPending() >= ManualQueue.DEFAULT_CAPACITY) {
            out.println("Antrean penuh (kapasitas " + ManualQueue.DEFAULT_CAPACITY
                    + "). Proses permintaan terlebih dahulu.");
            return;
        }

        PermintaanBantuan permintaan = new PermintaanBantuan(
                antreanService.buatRequestIdBerikutnya(), kode, jumlah.get(), LocalDateTime.now());
        if (!antreanService.tambahAntrean(permintaan)) {
            out.println("Permintaan ditolak: stok posko tidak dapat menampung penambahan ini.");
            return;
        }
        out.println("Permintaan #" + permintaan.getRequestId() + " berhasil dimasukkan ke antrean.");
        out.println("Posko          : " + kode + " - " + posko.get().getNamaLokasi());
        out.println("Jumlah         : " + DisplayFormatter.formatKg(permintaan.getJumlahBantuanKg()));
        out.println("Jumlah pending : " + antreanService.jumlahPending());
    }

    // ---------- Menu 2: proses / undo ----------

    private void menuAntrean() {
        int pilihan;
        do {
            out.println();
            out.println(DisplayFormatter.menuAntrean());
            pilihan = input.bacaPilihan("Pilih: ", 0, 3);
            switch (pilihan) {
                case 1 -> prosesTerdepan();
                case 2 -> undoTerakhir();
                case 3 -> lihatPending();
                default -> {
                }
            }
        } while (pilihan != 0);
    }

    private void prosesTerdepan() {
        List<PermintaanBantuan> pending = antreanService.daftarPending();
        if (pending.isEmpty()) {
            out.println("Tidak ada permintaan pending untuk diproses.");
            return;
        }
        PermintaanBantuan terdepan = pending.get(0);
        Posko posko = repository.cariByKode(terdepan.getKodePosko()).orElseThrow(
                () -> new IllegalStateException("Posko untuk permintaan pending tidak ditemukan."));
        double stokSebelum = posko.getStokLogistik();
        String statusSebelum = posko.getStatus();

        Optional<PermintaanBantuan> hasil = antreanService.prosesAntrean();
        if (hasil.isEmpty()) {
            out.println("Permintaan tidak dapat diproses.");
            return;
        }
        double batas = posko.getJumlahPengungsi() * Posko.BATAS_RASIO_LOGISTIK;
        out.println("Permintaan #" + hasil.get().getRequestId() + " diproses (FIFO).");
        out.println("Posko         : " + posko.getKodePosko() + " - " + posko.getNamaLokasi());
        out.println("Stok          : " + DisplayFormatter.formatKg(stokSebelum) + " -> "
                + DisplayFormatter.formatKg(posko.getStokLogistik())
                + " (+" + DisplayFormatter.formatKg(hasil.get().getJumlahBantuanKg()) + ")");
        out.println("Status        : " + statusSebelum + " -> " + posko.getStatus());
        out.println("Aturan status : Terkendali jika stok >= "
                + DisplayFormatter.formatKg(batas) + " (0.5 kg x " + posko.getJumlahPengungsi()
                + " pengungsi)");
        out.println("Sisa pending  : " + antreanService.jumlahPending());
    }

    private void undoTerakhir() {
        if (antreanService.undoInputTerakhir()) {
            out.println("Input terakhir dibatalkan. Sisa pending: " + antreanService.jumlahPending());
        } else {
            out.println("Tidak ada permintaan pending untuk di-undo.");
        }
    }

    private void lihatPending() {
        out.println("Antrean pending (terlama di atas), jumlah: " + antreanService.jumlahPending());
        out.println(DisplayFormatter.formatDaftarPending(antreanService.daftarPending()));
    }

    // ---------- Menu 3: urut dan cari ----------

    private void menuUrutCari() {
        int pilihan;
        do {
            out.println();
            out.println(DisplayFormatter.menuUrutCari());
            pilihan = input.bacaPilihan("Pilih: ", 0, 6);
            switch (pilihan) {
                case 1 -> quickSortPengungsi();
                case 2 -> shellSortStok();
                case 3 -> binarySearchKode();
                case 4 -> linearSearchLokasi();
                case 5 -> out.println("Total pengungsi seluruh posko (rekursif): "
                        + AntreanService.hitungTotalPengungsiRekursif(repository.getDaftarPosko(), 0));
                case 6 -> tampilkanKecamatanUnik();
                default -> {
                }
            }
        } while (pilihan != 0);
    }

    private void quickSortPengungsi() {
        List<Posko> salinan = repository.salinDaftarPosko();
        if (salinan.isEmpty()) {
            out.println("Belum ada data posko.");
            return;
        }
        sortSearchService.quickSortByPengungsi(salinan, 0, salinan.size() - 1);
        out.println("Quick Sort: jumlah pengungsi menurun (seri: kode posko naik).");
        out.println(DisplayFormatter.formatTabelPosko(salinan));
    }

    private void shellSortStok() {
        List<Posko> salinan = repository.salinDaftarPosko();
        if (salinan.isEmpty()) {
            out.println("Belum ada data posko.");
            return;
        }
        sortSearchService.shellSortByStok(salinan);
        out.println("Shell Sort: stok logistik naik (seri: kode posko naik).");
        out.println(DisplayFormatter.formatTabelPosko(salinan));
    }

    private void binarySearchKode() {
        String kode = input.bacaTeks("Kode posko yang dicari: ");
        if (kode.isEmpty()) {
            out.println("Kode posko tidak boleh kosong.");
            return;
        }
        List<Posko> terurut = repository.salinDaftarPosko();
        terurut.sort(Comparator.comparing(Posko::getKodePosko));
        int indeks = sortSearchService.binarySearchByKode(terurut, kode);
        if (indeks < 0) {
            out.println("Posko dengan kode " + kode + " tidak ditemukan.");
            return;
        }
        out.println("Ditemukan pada indeks " + indeks + " (daftar terurut menurut kode):");
        out.println(DisplayFormatter.formatTabelPosko(List.of(terurut.get(indeks))));
    }

    private void linearSearchLokasi() {
        String kataKunci = input.bacaTeks("Kata kunci nama lokasi: ");
        if (kataKunci.isEmpty()) {
            out.println("Kata kunci tidak boleh kosong.");
            return;
        }
        List<Posko> hasil = sortSearchService.linearSearchByLokasi(repository.salinDaftarPosko(), kataKunci);
        if (hasil.isEmpty()) {
            out.println("Tidak ada posko dengan nama lokasi yang memuat \"" + kataKunci + "\".");
            return;
        }
        out.println(hasil.size() + " posko ditemukan:");
        out.println(DisplayFormatter.formatTabelPosko(hasil));
    }

    private void tampilkanKecamatanUnik() {
        out.println("Kecamatan unik (" + kecamatanRegistry.getWilayahUnik().size() + "):");
        int nomor = 1;
        for (String kecamatan : kecamatanRegistry.getWilayahUnik()) {
            out.println(nomor++ + ". " + kecamatan);
        }
    }

    // ---------- Menu 4: BST dan Hash ----------

    private void menuIndeks() {
        int pilihan;
        do {
            out.println();
            out.println(DisplayFormatter.menuIndeks());
            pilihan = input.bacaPilihan("Pilih: ", 0, 3);
            switch (pilihan) {
                case 1 -> tampilkanBst();
                case 2 -> tampilkanStokMinimum();
                case 3 -> cariViaHash();
                default -> {
                }
            }
        } while (pilihan != 0);
    }

    private void tampilkanBst() {
        List<Posko> urut = indexService.tampilInOrderBST();
        if (urut.isEmpty()) {
            out.println("BST masih kosong. Belum ada data posko.");
            return;
        }
        out.println("BST in-order: stok naik (seri: kode posko naik).");
        out.println(DisplayFormatter.formatTabelPosko(urut));
    }

    private void tampilkanStokMinimum() {
        Optional<Posko> minimum = indexService.cariPoskoStokMinimum();
        if (minimum.isEmpty()) {
            out.println("BST masih kosong. Belum ada data posko.");
            return;
        }
        out.println("Posko dengan stok paling kritis (simpul paling kiri BST):");
        out.println(DisplayFormatter.formatTabelPosko(List.of(minimum.get())));
    }

    private void cariViaHash() {
        String kode = input.bacaTeks("Kode posko yang dilacak: ");
        if (kode.isEmpty()) {
            out.println("Kode posko tidak boleh kosong.");
            return;
        }
        Optional<Posko> hasil = indexService.lacakPoskoHash(kode);
        if (hasil.isEmpty()) {
            out.println("Posko dengan kode " + kode + " tidak ditemukan di Hash Table.");
            return;
        }
        out.println("Ditemukan lewat Hash Table:");
        out.println(DisplayFormatter.formatTabelPosko(List.of(hasil.get())));
    }

    // ---------- Menu 5: graph ----------

    private void menuGraph() {
        int pilihan;
        do {
            out.println();
            out.println(DisplayFormatter.menuGraph());
            pilihan = input.bacaPilihan("Pilih: ", 0, 4);
            switch (pilihan) {
                case 1 -> jalankanBfs();
                case 2 -> jalankanDfs();
                case 3 -> jalankanPrim();
                case 4 -> out.println(DisplayFormatter.formatMatriks(graph.initMatriksPosko(), labelVertex()));
                default -> {
                }
            }
        } while (pilihan != 0);
    }

    private String[] labelVertex() {
        int jumlah = graph.initMatriksPosko().length;
        String[] label = new String[jumlah];
        for (int i = 0; i < jumlah; i++) {
            label[i] = graph.getLabel(i);
        }
        return label;
    }

    private void tampilkanDaftarVertex() {
        String[] label = labelVertex();
        for (int i = 0; i < label.length; i++) {
            out.println("[" + i + "] " + label[i]);
        }
    }

    private void jalankanBfs() {
        tampilkanDaftarVertex();
        int maks = graph.initMatriksPosko().length - 1;
        int asal = input.bacaPilihan("Vertex asal (0-" + maks + "): ", 0, maks);
        int tujuan = input.bacaPilihan("Vertex tujuan (0-" + maks + "): ", 0, maks);
        Optional<List<Integer>> jalur = graph.telusurJalurBFS(asal, tujuan);
        if (jalur.isEmpty()) {
            out.println("Tidak ada jalur dari " + graph.getLabel(asal) + " ke " + graph.getLabel(tujuan) + ".");
            return;
        }
        String[] label = labelVertex();
        double[][] matriks = graph.initMatriksPosko();
        double totalKm = 0.0;
        for (int i = 0; i + 1 < jalur.get().size(); i++) {
            totalKm += matriks[jalur.get().get(i)][jalur.get().get(i + 1)];
        }
        out.println("BFS: jalur dengan jumlah hop paling sedikit (bukan jarak km terpendek).");
        out.println("Jalur  : " + DisplayFormatter.formatJalur(jalur.get(), label));
        out.println("Hop    : " + (jalur.get().size() - 1) + " hop");
        out.println("Jarak sepanjang jalur ini: " + DisplayFormatter.formatKg(totalKm).replace(" kg", " km"));
    }

    private void jalankanDfs() {
        tampilkanDaftarVertex();
        int maks = graph.initMatriksPosko().length - 1;
        int awal = input.bacaPilihan("Vertex awal (0-" + maks + "): ", 0, maks);
        String[] label = labelVertex();
        List<Integer> urutan = graph.cekKoneksiDFS(awal);
        List<Integer> tidakTerjangkau = graph.cariTidakTerjangkau(awal);
        out.println("DFS rekursif dari " + label[awal] + ".");
        out.println("Urutan kunjungan : " + DisplayFormatter.formatJalur(urutan, label));
        if (tidakTerjangkau.isEmpty()) {
            out.println("Semua vertex terjangkau dari titik ini (graf terhubung).");
        } else {
            out.println("Vertex tidak terjangkau : " + DisplayFormatter.formatJalur(tidakTerjangkau, label)
                    .replace(" -> ", ", "));
        }
    }

    private void jalankanPrim() {
        String[] label = labelVertex();
        MstResult hasil = graph.hitungRuteKonvoiMST(0);
        out.println("Prim dari " + label[0] + ": jaringan rentang minimum (minimum spanning network),"
                + " bukan itinerari kendaraan.");
        for (Sisi sisi : hasil.sisi()) {
            out.println(String.format(Locale.ROOT, "  %s - %s : %.1f km",
                    label[sisi.dari()], label[sisi.ke()], sisi.jarakKm()));
        }
        if (hasil.lengkap()) {
            out.println(String.format(Locale.ROOT, "Total jaringan: %.1f km (%d sisi)",
                    hasil.totalKm(), hasil.sisi().size()));
        } else {
            out.println("Tidak ada MST lengkap: graf tidak terhubung.");
        }
    }

    // ---------- Menu 6: benchmark ----------

    private void jalankanBenchmark() {
        out.println("Menjalankan benchmark, mohon tunggu...");
        BenchmarkResult hasil = benchmarkService.jalankanBenchmark();
        out.println("Jumlah data      : " + hasil.jumlahData());
        out.println("Pengulangan      : " + hasil.jumlahPengulangan());
        out.println(String.format(Locale.ROOT, "Rata-rata Quick Sort : %.3f ms", hasil.rataQuickSortMs()));
        out.println(String.format(Locale.ROOT, "Rata-rata Shell Sort : %.3f ms", hasil.rataShellSortMs()));
        out.println("Hasil bergantung lingkungan dan hanya ilustratif.");
    }
}
