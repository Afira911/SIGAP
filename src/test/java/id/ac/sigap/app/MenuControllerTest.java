package id.ac.sigap.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.Posko;
import id.ac.sigap.module1.AntreanService;
import id.ac.sigap.module1.KecamatanRegistry;
import id.ac.sigap.module2.BenchmarkService;
import id.ac.sigap.module2.SortSearchService;
import id.ac.sigap.module3.IndexService;
import id.ac.sigap.module4.PoskoGraph;
import id.ac.sigap.util.ConsoleInput;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Menguji MenuController dengan input terskrip, tanpa konsol sungguhan. */
class MenuControllerTest {

    private PoskoRepository repository;
    private IndexService indexService;
    private KecamatanRegistry registry;
    private AntreanService antreanService;

    @BeforeEach
    @SuppressWarnings("unused") // dipanggil JUnit lewat reflection
    void siapkan() {
        repository = DataSeeder.buatRepositorySeed();
        indexService = new IndexService(repository);
        registry = new KecamatanRegistry();
        for (Posko posko : repository.getDaftarPosko()) {
            registry.daftarkan(posko.getKecamatan());
        }
        antreanService = new AntreanService(repository, indexService, registry);
    }

    /** Menjalankan menu dengan skrip input (baris dipisah newline) dan mengembalikan seluruh output. */
    private String jalankan(String skrip) {
        ByteArrayOutputStream keluaran = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(keluaran, true, StandardCharsets.UTF_8);
        ConsoleInput input = new ConsoleInput(
                new ByteArrayInputStream(skrip.getBytes(StandardCharsets.UTF_8)), out);
        MenuController menu = new MenuController(input, out, repository, indexService, antreanService,
                registry, new SortSearchService(), new BenchmarkService(), new PoskoGraph());
        menu.jalankan();
        return keluaran.toString(StandardCharsets.UTF_8);
    }

    private static boolean urut(String teks, String lebihAwal, String lebihAkhir) {
        int a = teks.indexOf(lebihAwal);
        int b = teks.indexOf(lebihAkhir);
        return a >= 0 && b >= 0 && a < b;
    }

    // ---------- startup dan navigasi ----------

    @Test
    void konstruktorMenolakArgumenNull() {
        ConsoleInput input = new ConsoleInput(new ByteArrayInputStream(new byte[0]), System.out);
        assertNotNull(assertThrows(NullPointerException.class, () -> new MenuController(null, System.out,
                repository, indexService, antreanService, registry, new SortSearchService(),
                new BenchmarkService(), new PoskoGraph())));
        assertNotNull(assertThrows(NullPointerException.class, () -> new MenuController(input, System.out,
                repository, indexService, antreanService, registry, new SortSearchService(),
                new BenchmarkService(), null)));
    }

    @Test
    void startupMenampilkanBannerRingkasanDanMenu() {
        String hasil = jalankan("0\n");

        assertTrue(hasil.contains("SISTEM INFORMASI GRAF & ALOKASI POSKO (SIGAP)"));
        assertTrue(hasil.contains("Posko dimuat       : 15"));
        assertTrue(hasil.contains("Total pengungsi    : 4560"));
        assertTrue(hasil.contains("Kecamatan unik     : 5"));
        assertTrue(hasil.contains("Vertex graph       : 6"));
        assertTrue(hasil.contains("1. Input Permintaan Bantuan"));
        assertTrue(hasil.contains("Terima kasih"));
    }

    @Test
    void pilihanMenuTidakValidMengulangMenuTanpaKeluar() {
        String hasil = jalankan("9\nabc\n\n-1\n0\n");

        assertTrue(hasil.contains("Pilihan tidak valid. Masukkan angka 0 sampai 6."));
        assertTrue(hasil.contains("Terima kasih"));
    }

    @Test
    void inputHabisMembuatProgramKeluarDenganTertib() {
        String hasil = jalankan("");

        assertTrue(hasil.contains("Input berakhir. Keluar dari SIGAP."));
    }

    @Test
    void inputHabisDiTengahSubmenuJugaKeluarDenganTertib() {
        String hasil = jalankan("2\n");

        assertTrue(hasil.contains("Input berakhir. Keluar dari SIGAP."));
    }

    // ---------- menu 1: input permintaan ----------

    @Test
    void inputPermintaanValidMasukAntreanDanMendaftarkanKecamatan() {
        String hasil = jalankan("1\nPSK-CWD-012\n125\n0\n");

        assertTrue(hasil.contains("Permintaan #1 berhasil dimasukkan ke antrean."));
        assertTrue(hasil.contains("Jumlah pending : 1"));
        assertEquals(1, antreanService.jumlahPending());
        assertEquals("PSK-CWD-012", antreanService.daftarPending().get(0).getKodePosko());
    }

    @Test
    void inputPermintaanMenerimaKomaDesimal() {
        jalankan("1\nPSK-CWD-012\n12,5\n0\n");

        assertEquals(12.5, antreanService.daftarPending().get(0).getJumlahBantuanKg(), 1e-9);
    }

    @Test
    void kodeBerformatSalahDitolakTanpaMengubahState() {
        String hasil = jalankan("1\npsk-cwd-012\n10\n1\nPSK-CWD-12\n10\n1\nXYZ\n10\n0\n");

        assertTrue(hasil.contains("Format kode posko tidak valid."));
        assertEquals(0, antreanService.jumlahPending());
    }

    @Test
    void kodeBerformatBenarTetapiTidakAdaDitolak() {
        String hasil = jalankan("1\nPSK-ZZZ-999\n10\n0\n");

        assertTrue(hasil.contains("Kode posko tidak ditemukan: PSK-ZZZ-999"));
        assertEquals(0, antreanService.jumlahPending());
    }

    @Test
    void jumlahTidakValidDitolakTanpaMengubahState() {
        String skrip = "1\nPSK-CWD-012\nabc\n"
                + "1\nPSK-CWD-012\n0\n"
                + "1\nPSK-CWD-012\n-5\n"
                + "1\nPSK-CWD-012\nNaN\n"
                + "1\nPSK-CWD-012\nInfinity\n"
                + "1\nPSK-CWD-012\n\n"
                + "0\n";

        String hasil = jalankan(skrip);

        assertTrue(hasil.contains("Jumlah bantuan tidak valid."));
        assertEquals(0, antreanService.jumlahPending());
    }

    @Test
    void antreanPenuhMenolakPermintaanKeSeratusSatu() {
        StringBuilder skrip = new StringBuilder();
        for (int i = 0; i < 101; i++) {
            skrip.append("1\nPSK-CWD-012\n1\n");
        }
        skrip.append("0\n");

        String hasil = jalankan(skrip.toString());

        assertTrue(hasil.contains("Antrean penuh (kapasitas 100)."));
        assertEquals(100, antreanService.jumlahPending());
    }

    // ---------- menu 2: proses / undo ----------

    @Test
    void prosesMenambahStokMengubahStatusDanMemperbaruiIndeks() {
        String hasil = jalankan("1\nPSK-CWD-012\n125\n2\n1\n0\n0\n");

        assertTrue(hasil.contains("Permintaan #1 diproses (FIFO)."));
        assertTrue(hasil.contains("25.0 kg -> 150.0 kg (+125.0 kg)"));
        assertTrue(hasil.contains("Menunggu Bantuan -> Terkendali"));
        Posko posko = repository.cariByKode("PSK-CWD-012").orElseThrow();
        assertEquals(150.0, posko.getStokLogistik(), 1e-9);
        assertEquals(Posko.STATUS_TERKENDALI, posko.getStatus());
        assertEquals(150.0, indexService.lacakPoskoHash("PSK-CWD-012").orElseThrow().getStokLogistik(), 1e-9);
        assertEquals("PSK-MJL-008", indexService.cariPoskoStokMinimum().orElseThrow().getKodePosko());
        assertEquals(0, antreanService.jumlahPending());
    }

    @Test
    void prosesPadaAntreanKosongMenampilkanPesan() {
        String hasil = jalankan("2\n1\n0\n0\n");

        assertTrue(hasil.contains("Tidak ada permintaan pending untuk diproses."));
    }

    @Test
    void prosesMengikutiUrutanFifo() {
        String hasil = jalankan("1\nPSK-CWD-012\n10\n1\nPSK-LMB-005\n20\n2\n1\n0\n0\n");

        assertEquals(35.0, repository.cariByKode("PSK-CWD-012").orElseThrow().getStokLogistik(), 1e-9);
        assertEquals(75.0, repository.cariByKode("PSK-LMB-005").orElseThrow().getStokLogistik(), 1e-9);
        assertTrue(hasil.contains("Permintaan #1 diproses (FIFO)."));
        assertEquals(1, antreanService.jumlahPending());
        assertEquals("PSK-LMB-005", antreanService.daftarPending().get(0).getKodePosko());
    }

    @Test
    void undoHanyaMembatalkanPermintaanPendingTerbaru() {
        String hasil = jalankan("1\nPSK-CWD-012\n10\n1\nPSK-LMB-005\n20\n2\n2\n0\n0\n");

        assertTrue(hasil.contains("Input terakhir dibatalkan. Sisa pending: 1"));
        assertEquals(1, antreanService.jumlahPending());
        assertEquals("PSK-CWD-012", antreanService.daftarPending().get(0).getKodePosko());
        assertEquals(25.0, repository.cariByKode("PSK-CWD-012").orElseThrow().getStokLogistik(), 1e-9);
    }

    @Test
    void undoPadaAntreanKosongMenampilkanPesan() {
        String hasil = jalankan("2\n2\n0\n0\n");

        assertTrue(hasil.contains("Tidak ada permintaan pending untuk di-undo."));
    }

    @Test
    void permintaanYangSudahDiprosesTidakBisaDiundo() {
        String hasil = jalankan("1\nPSK-CWD-012\n10\n2\n1\n2\n0\n0\n");

        assertTrue(hasil.contains("Tidak ada permintaan pending untuk di-undo."));
        assertEquals(35.0, repository.cariByKode("PSK-CWD-012").orElseThrow().getStokLogistik(), 1e-9);
    }

    @Test
    void lihatPendingMenampilkanUrutanFifo() {
        String hasil = jalankan("1\nPSK-CWD-012\n10\n1\nPSK-LMB-005\n20\n2\n3\n0\n0\n");

        assertTrue(hasil.contains("Antrean pending (terlama di atas), jumlah: 2"));
        assertTrue(urut(hasil, "1. #1 | PSK-CWD-012", "2. #2 | PSK-LMB-005"));
    }

    // ---------- menu 3: urut dan cari ----------

    @Test
    void quickSortMenampilkanPengungsiMenurunTanpaMengubahRepository() {
        String hasil = jalankan("3\n1\n0\n0\n");

        assertTrue(urut(hasil, "PSK-MJL-013", "PSK-MJL-003"));
        assertTrue(urut(hasil, "PSK-MJL-003", "PSK-PGL-011"));
        assertEquals("PSK-PGL-001", repository.getDaftarPosko().get(0).getKodePosko());
    }

    @Test
    void shellSortMenampilkanStokNaikTanpaMengubahRepository() {
        String hasil = jalankan("3\n2\n0\n0\n");

        assertTrue(urut(hasil, "PSK-CWD-012", "PSK-MJL-008"));
        assertTrue(urut(hasil, "PSK-MJL-008", "PSK-RCK-004"));
        assertEquals("PSK-PGL-001", repository.getDaftarPosko().get(0).getKodePosko());
    }

    @Test
    void binarySearchMenemukanDanTidakMenemukan() {
        String hasil = jalankan("3\n3\nPSK-LMB-005\n3\nPSK-ZZZ-999\n3\n\n0\n0\n");

        assertTrue(hasil.contains("Ditemukan pada indeks"));
        assertTrue(hasil.contains("Aula Desa Cibodas"));
        assertTrue(hasil.contains("Posko dengan kode PSK-ZZZ-999 tidak ditemukan."));
        assertTrue(hasil.contains("Kode posko tidak boleh kosong."));
        assertEquals("PSK-PGL-001", repository.getDaftarPosko().get(0).getKodePosko());
    }

    @Test
    void linearSearchTidakPekaHurufBesarKecil() {
        String hasil = jalankan("3\n4\nbALai\n4\nxyz-tidak-ada\n4\n\n0\n0\n");

        assertTrue(hasil.contains("5 posko ditemukan:"));
        assertTrue(hasil.contains("PSK-PGL-001"));
        assertTrue(hasil.contains("Balai Desa Bojongloa"));
        assertFalse(urut(hasil, "5 posko ditemukan:", "Aula Desa Cibodas"));
        assertTrue(hasil.contains("Tidak ada posko dengan nama lokasi yang memuat \"xyz-tidak-ada\"."));
        assertTrue(hasil.contains("Kata kunci tidak boleh kosong."));
    }

    @Test
    void totalPengungsiRekursifDanKecamatanUnik() {
        String hasil = jalankan("3\n5\n6\n0\n0\n");

        assertTrue(hasil.contains("Total pengungsi seluruh posko (rekursif): 4560"));
        assertTrue(hasil.contains("Kecamatan unik (5):"));
        assertTrue(hasil.contains("1. Pangalengan"));
        assertTrue(hasil.contains("5. Lembang"));
    }

    // ---------- menu 4: BST dan Hash ----------

    @Test
    void bstInOrderDanStokMinimum() {
        String hasil = jalankan("4\n1\n2\n0\n0\n");

        assertTrue(hasil.contains("BST in-order: stok naik"));
        assertTrue(urut(hasil, "PSK-CWD-012", "PSK-RCK-004"));
        assertTrue(hasil.contains("Posko dengan stok paling kritis"));
    }

    @Test
    void bstMengikutiStokSetelahPemrosesan() {
        String hasil = jalankan("1\nPSK-CWD-012\n125\n2\n1\n0\n4\n2\n0\n0\n");

        int awal = hasil.indexOf("Posko dengan stok paling kritis");
        assertTrue(awal >= 0);
        assertTrue(hasil.substring(awal).contains("PSK-MJL-008"));
    }

    @Test
    void hashTableMenemukanDanTidakMenemukanKode() {
        String hasil = jalankan("4\n3\nPSK-LMB-010\n3\nPSK-ZZZ-999\n3\n\n0\n0\n");

        assertTrue(hasil.contains("Ditemukan lewat Hash Table:"));
        assertTrue(hasil.contains("Balai Desa Gudangkahuripan"));
        assertTrue(hasil.contains("Posko dengan kode PSK-ZZZ-999 tidak ditemukan di Hash Table."));
        assertTrue(hasil.contains("Kode posko tidak boleh kosong."));
    }

    // ---------- menu 5: graph ----------

    @Test
    void bfsMenampilkanJalurHopMinimum() {
        String hasil = jalankan("5\n1\n1\n5\n0\n0\n");

        assertTrue(hasil.contains("Pangalengan -> Posko Utama Bandung -> Lembang"));
        assertTrue(hasil.contains("2 hop"));
        assertTrue(hasil.contains("58.0 km"));
        assertTrue(hasil.contains("bukan jarak km terpendek"));
    }

    @Test
    void bfsAsalSamaDenganTujuanBerjalanNolHop() {
        String hasil = jalankan("5\n1\n2\n2\n0\n0\n");

        assertTrue(hasil.contains("0 hop"));
    }

    @Test
    void bfsMenolakIndeksVertexDiLuarRentang() {
        String hasil = jalankan("5\n1\n9\n-1\nx\n0\n5\n0\n0\n");

        assertTrue(hasil.contains("Pilihan tidak valid. Masukkan angka 0 sampai 5."));
    }

    @Test
    void dfsMenampilkanSemuaVertexTerjangkauPadaGrafSeed() {
        String hasil = jalankan("5\n2\n0\n0\n0\n");

        assertTrue(hasil.contains("Urutan kunjungan : Posko Utama Bandung"));
        assertTrue(hasil.contains("Semua vertex terjangkau"));
    }

    @Test
    void primMenampilkanLimaSisiDanTotal() {
        String hasil = jalankan("5\n3\n0\n0\n");

        assertTrue(hasil.contains("jaringan rentang minimum (minimum spanning network)"));
        assertTrue(hasil.contains("bukan itinerari kendaraan"));
        assertTrue(hasil.contains("Total jaringan: 114.0 km (5 sisi)"));
    }

    @Test
    void matriksAdjacencyMenampilkanLegendaDanJarak() {
        String hasil = jalankan("5\n4\n0\n0\n");

        assertTrue(hasil.contains("[0] Posko Utama Bandung"));
        assertTrue(hasil.contains("41.5"));
    }

    // ---------- menu 6: benchmark ----------

    @Test
    void benchmarkMenampilkanHasilDanCatatanIlustratif() {
        String hasil = jalankan("6\n0\n");

        assertTrue(hasil.contains("Jumlah data      : 500"));
        assertTrue(hasil.contains("Rata-rata Quick Sort"));
        assertTrue(hasil.contains("Rata-rata Shell Sort"));
        assertTrue(hasil.contains("Hasil bergantung lingkungan dan hanya ilustratif."));
    }

    // ---------- sinkronisasi menu dan service ----------

    @Test
    void urutanInputProsesUndoDariMenuTetapKonsisten() {
        String skrip = "1\nPSK-CWD-012\n10\n"
                + "1\nPSK-LMB-005\n20\n"
                + "1\nPSK-PGL-006\n30\n"
                + "2\n1\n2\n0\n"
                + "1\nPSK-MJL-008\n40\n"
                + "2\n1\n0\n"
                + "0\n";

        jalankan(skrip);

        // masuk: CWD, LMB, PGL; proses CWD; undo PGL; masuk MJL; proses LMB; sisa MJL
        assertEquals(1, antreanService.jumlahPending());
        assertEquals("PSK-MJL-008", antreanService.daftarPending().get(0).getKodePosko());
        assertEquals(35.0, repository.cariByKode("PSK-CWD-012").orElseThrow().getStokLogistik(), 1e-9);
        assertEquals(95.0, repository.cariByKode("PSK-LMB-005").orElseThrow().getStokLogistik(), 1e-9);
        assertEquals(60.0, repository.cariByKode("PSK-PGL-006").orElseThrow().getStokLogistik(), 1e-9);
    }
}
