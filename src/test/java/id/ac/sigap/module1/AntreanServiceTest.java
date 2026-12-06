package id.ac.sigap.module1;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.PermintaanBantuan;
import id.ac.sigap.model.Posko;
import id.ac.sigap.module3.IndexService;
import id.ac.sigap.structures.ManualQueue;
import id.ac.sigap.structures.ManualStack;

class AntreanServiceTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 12, 6, 12, 0);

    private PoskoRepository repository;
    private IndexService indexService;
    private KecamatanRegistry registry;
    private AntreanService service;

    @BeforeEach
    @SuppressWarnings("unused")
    void siapkan() {
        repository = DataSeeder.buatRepositorySeed();
        indexService = new IndexService(repository);
        registry = new KecamatanRegistry();
        service = new AntreanService(repository, indexService, registry);
    }

    // ---------- helper ----------

    private static PermintaanBantuan buat(AntreanService layanan, String kode, double kg) {
        return new PermintaanBantuan(layanan.buatRequestIdBerikutnya(), kode, kg, WAKTU);
    }

    private PermintaanBantuan buat(String kode, double kg) {
        return buat(service, kode, kg);
    }

    private static List<Long> idDari(List<PermintaanBantuan> daftar) {
        List<Long> hasil = new ArrayList<>();
        for (PermintaanBantuan p : daftar) {
            hasil.add(p.getRequestId());
        }
        return hasil;
    }

    @SuppressWarnings("unchecked")
    private static ManualQueue<PermintaanBantuan> queueDari(AntreanService layanan)
            throws ReflectiveOperationException {
        Field field = AntreanService.class.getDeclaredField("queue");
        field.setAccessible(true);
        return (ManualQueue<PermintaanBantuan>) field.get(layanan);
    }

    @SuppressWarnings("unchecked")
    private static ManualStack<PermintaanBantuan> stackDari(AntreanService layanan)
            throws ReflectiveOperationException {
        Field field = AntreanService.class.getDeclaredField("stack");
        field.setAccessible(true);
        return (ManualStack<PermintaanBantuan>) field.get(layanan);
    }

    /** ID Stack dari dasar ke puncak; Stack dikembalikan seperti semula. */
    private static List<Long> idStackDasarKePuncak(AntreanService layanan)
            throws ReflectiveOperationException {
        ManualStack<PermintaanBantuan> stack = stackDari(layanan);
        List<PermintaanBantuan> puncakKeDasar = new ArrayList<>();
        while (!stack.isEmpty()) {
            puncakKeDasar.add(stack.pop());
        }
        for (int i = puncakKeDasar.size() - 1; i >= 0; i--) {
            stack.push(puncakKeDasar.get(i));
        }
        List<Long> hasil = idDari(puncakKeDasar);
        Collections.reverse(hasil);
        return hasil;
    }

    private void pastikanSinkron() throws ReflectiveOperationException {
        pastikanSinkron(service);
    }

    private static void pastikanSinkron(AntreanService layanan) throws ReflectiveOperationException {
        List<Long> idQueue = idDari(layanan.daftarPending());
        List<Long> idStack = idStackDasarKePuncak(layanan);
        assertEquals(idQueue, idStack, "ID Queue dan Stack harus sama dan searah");
        assertEquals(idQueue.size(), layanan.jumlahPending());
        assertEquals(queueDari(layanan).size(), stackDari(layanan).size());
    }

    private double stok(String kode) {
        return repository.cariByKode(kode).orElseThrow().getStokLogistik();
    }

    private String status(String kode) {
        return repository.cariByKode(kode).orElseThrow().getStatus();
    }

    // ---------- konstruktor dan kondisi awal ----------

    @Test
    void konstruktorMenolakArgumenNull() {
        assertNotNull(assertThrows(IllegalArgumentException.class,
                () -> new AntreanService(null, indexService, registry)));
        assertNotNull(assertThrows(IllegalArgumentException.class,
                () -> new AntreanService(repository, null, registry)));
        assertNotNull(assertThrows(IllegalArgumentException.class,
                () -> new AntreanService(repository, indexService, null)));
    }

    @Test
    void kondisiAwalKosong() throws ReflectiveOperationException {
        assertEquals(0, service.jumlahPending());
        assertTrue(service.daftarPending().isEmpty());
        assertTrue(service.prosesAntrean().isEmpty());
        assertFalse(service.undoInputTerakhir());
        assertEquals(100, queueDari(service).capacity());
        assertEquals(100, stackDari(service).capacity());
        pastikanSinkron();
    }

    // ---------- ID permintaan ----------

    @Test
    void requestIdMulaiDariSatuDanHanyaNaik() {
        assertEquals(1L, service.buatRequestIdBerikutnya());
        assertEquals(2L, service.buatRequestIdBerikutnya());
        assertEquals(3L, service.buatRequestIdBerikutnya());
    }

    @Test
    void requestIdTidakDipakaiUlangMeskiPermintaanDitolak() {
        PermintaanBantuan ditolak = buat("PSK-ZZZ-999", 10.0);
        assertFalse(service.tambahAntrean(ditolak));
        assertEquals(2L, service.buatRequestIdBerikutnya());
    }

    // ---------- tambahAntrean ----------

    @Test
    void tambahAntreanValidMasukQueueDanStack() throws ReflectiveOperationException {
        PermintaanBantuan p = buat("PSK-CWD-002", 25.5);

        assertTrue(service.tambahAntrean(p));

        assertEquals(1, service.jumlahPending());
        assertSame(p, service.daftarPending().get(0));
        assertSame(p, stackDari(service).peek());
        assertTrue(registry.getWilayahUnik().contains("Ciwidey"));
        pastikanSinkron();
    }

    @Test
    void tambahAntreanMendaftarkanKecamatanTanpaDuplikat() {
        service.tambahAntrean(buat("PSK-CWD-002", 1.0));
        service.tambahAntrean(buat("PSK-CWD-007", 1.0));
        service.tambahAntrean(buat("PSK-LMB-005", 1.0));

        assertEquals(List.of("Ciwidey", "Lembang"), new ArrayList<>(registry.getWilayahUnik()));
    }

    @Test
    void tambahAntreanNullDitolak() throws ReflectiveOperationException {
        assertFalse(service.tambahAntrean(null));
        assertEquals(0, service.jumlahPending());
        pastikanSinkron();
    }

    @Test
    void formatKodeSalahDitolakTanpaMengubahState() throws ReflectiveOperationException {
        double stokAwal = stok("PSK-CWD-002");
        String[] kodeSalah = { "psk-cwd-002", "PSK-CWD-02", "PSK_CWD_002", "PSK-CW1-002", "PSK-CWD-0A2",
                "XSK-CWD-002" };
        for (String kode : kodeSalah) {
            assertFalse(service.tambahAntrean(buat(kode, 10.0)), kode);
        }

        assertEquals(0, service.jumlahPending());
        assertTrue(registry.getWilayahUnik().isEmpty());
        assertEquals(stokAwal, stok("PSK-CWD-002"));
        assertEquals(DataSeeder.buatDaftarPosko().size(), repository.jumlahPosko());
        pastikanSinkron();
    }

    @Test
    void kodeBerformatBenarTetapiTidakAdaDitolak() throws ReflectiveOperationException {
        assertFalse(service.tambahAntrean(buat("PSK-ZZZ-999", 10.0)));
        assertFalse(service.tambahAntrean(buat("PSK-PGL-002", 10.0)));

        assertEquals(0, service.jumlahPending());
        assertTrue(registry.getWilayahUnik().isEmpty());
        pastikanSinkron();
    }

    @Test
    void requestIdYangSudahPendingDitolak() throws ReflectiveOperationException {
        PermintaanBantuan p = buat("PSK-CWD-002", 10.0);
        assertTrue(service.tambahAntrean(p));

        assertFalse(service.tambahAntrean(p));
        assertFalse(service.tambahAntrean(new PermintaanBantuan(p.getRequestId(), "PSK-LMB-005", 5.0, WAKTU)));

        assertEquals(1, service.jumlahPending());
        assertFalse(registry.getWilayahUnik().contains("Lembang"));
        pastikanSinkron();
    }

    @Test
    void stokYangAkanMelampauiBatasBilanganDitolak() {
        PoskoRepository repoBesar = new PoskoRepository();
        repoBesar.tambah(new Posko("PSK-PGL-001", "Lokasi Uji", "Pangalengan", 10,
                Double.MAX_VALUE, Posko.STATUS_TERKENDALI));
        AntreanService layanan = new AntreanService(repoBesar, new IndexService(repoBesar),
                new KecamatanRegistry());

        assertFalse(layanan.tambahAntrean(buat(layanan, "PSK-PGL-001", Double.MAX_VALUE)));
        assertEquals(0, layanan.jumlahPending());
    }

    // ---------- Queue/Stack penuh ----------

    @Test
    void queueDanStackPenuhMenolakPermintaanKeSeratusSatu() throws ReflectiveOperationException {
        for (int i = 0; i < 100; i++) {
            assertTrue(service.tambahAntrean(buat("PSK-CWD-002", 1.0)), "permintaan ke-" + (i + 1));
        }
        assertEquals(100, service.jumlahPending());

        assertFalse(service.tambahAntrean(buat("PSK-LMB-005", 1.0)));

        assertEquals(100, service.jumlahPending());
        assertFalse(registry.getWilayahUnik().contains("Lembang"));
        pastikanSinkron();
    }

    @Test
    void setelahPenuhDanDiprosesBisaMenerimaLagi() throws ReflectiveOperationException {
        for (int i = 0; i < 100; i++) {
            service.tambahAntrean(buat("PSK-CWD-002", 1.0));
        }
        assertTrue(service.prosesAntrean().isPresent());

        assertTrue(service.tambahAntrean(buat("PSK-CWD-002", 1.0)));
        assertEquals(100, service.jumlahPending());
        pastikanSinkron();
    }

    @Test
    void stackPenuhMenolakTanpaMengisiQueue() throws ReflectiveOperationException {
        ManualStack<PermintaanBantuan> stack = stackDari(service);
        for (int i = 0; i < 100; i++) {
            stack.push(new PermintaanBantuan(1000 + i, "PSK-CWD-002", 1.0, WAKTU));
        }

        assertFalse(service.tambahAntrean(buat("PSK-LMB-005", 5.0)));

        assertEquals(0, queueDari(service).size());
        assertEquals(100, stack.size());
        assertTrue(registry.getWilayahUnik().isEmpty());
    }

    @Test
    void queuePenuhMenolakTanpaMengisiStack() throws ReflectiveOperationException {
        ManualQueue<PermintaanBantuan> queue = queueDari(service);
        for (int i = 0; i < 100; i++) {
            queue.enqueue(new PermintaanBantuan(1000 + i, "PSK-CWD-002", 1.0, WAKTU));
        }

        assertFalse(service.tambahAntrean(buat("PSK-LMB-005", 5.0)));

        assertEquals(0, stackDari(service).size());
        assertEquals(100, queue.size());
        assertTrue(registry.getWilayahUnik().isEmpty());
    }

    // ---------- prosesAntrean ----------

    @Test
    void prosesMengambilPermintaanTertuaDanMenambahStok() throws ReflectiveOperationException {
        PermintaanBantuan pertama = buat("PSK-CWD-012", 25.0);
        PermintaanBantuan kedua = buat("PSK-PGL-001", 10.0);
        service.tambahAntrean(pertama);
        service.tambahAntrean(kedua);

        Optional<PermintaanBantuan> hasil = service.prosesAntrean();

        assertSame(pertama, hasil.orElseThrow());
        assertEquals(50.0, stok("PSK-CWD-012"));
        assertEquals(95.0, stok("PSK-PGL-001"));
        assertEquals(1, service.jumlahPending());
        assertSame(kedua, service.daftarPending().get(0));
        pastikanSinkron();
    }

    @Test
    void prosesKosongTidakMengubahApaPun() throws ReflectiveOperationException {
        double stokAwal = stok("PSK-CWD-012");

        assertTrue(service.prosesAntrean().isEmpty());

        assertEquals(stokAwal, stok("PSK-CWD-012"));
        pastikanSinkron();
    }

    @Test
    void statusTepatDiBatasRasioMenjadiTerkendali() {
        // PSK-CWD-012: 300 jiwa, stok 25.0, batas 150.0
        assertEquals(Posko.STATUS_MENUNGGU_BANTUAN, status("PSK-CWD-012"));
        service.tambahAntrean(buat("PSK-CWD-012", 125.0));

        service.prosesAntrean();

        assertEquals(150.0, stok("PSK-CWD-012"));
        assertEquals(Posko.STATUS_TERKENDALI, status("PSK-CWD-012"));
    }

    @Test
    void statusDiBawahBatasTetapMenungguBantuan() {
        service.tambahAntrean(buat("PSK-CWD-012", 124.5));

        service.prosesAntrean();

        assertEquals(149.5, stok("PSK-CWD-012"));
        assertEquals(Posko.STATUS_MENUNGGU_BANTUAN, status("PSK-CWD-012"));
    }

    @Test
    void poskoSeedDiBawahBatasBerubahTerkendaliSetelahCukup() {
        // PSK-LMB-010: 230 jiwa, stok 114.5, batas 115.0 (sedikit di bawah)
        assertEquals(Posko.STATUS_MENUNGGU_BANTUAN, status("PSK-LMB-010"));
        service.tambahAntrean(buat("PSK-LMB-010", 0.5));

        service.prosesAntrean();

        assertEquals(115.0, stok("PSK-LMB-010"));
        assertEquals(Posko.STATUS_TERKENDALI, status("PSK-LMB-010"));
    }

    @Test
    void poskoTepatDiBatasSeedTetapTerkendaliSetelahDiproses() {
        // PSK-LMB-005: 150 jiwa, stok 75.0, tepat di batas
        assertEquals(Posko.STATUS_TERKENDALI, status("PSK-LMB-005"));
        service.tambahAntrean(buat("PSK-LMB-005", 1.0));

        service.prosesAntrean();

        assertEquals(76.0, stok("PSK-LMB-005"));
        assertEquals(Posko.STATUS_TERKENDALI, status("PSK-LMB-005"));
    }

    @Test
    void prosesMemperbaruiBstDanHash() {
        // Stok minimum seed: PSK-CWD-012 (25.0), berikutnya PSK-MJL-008 (45.5)
        assertEquals("PSK-CWD-012", indexService.cariPoskoStokMinimum().orElseThrow().getKodePosko());
        service.tambahAntrean(buat("PSK-CWD-012", 100.0));

        service.prosesAntrean();

        assertEquals("PSK-MJL-008", indexService.cariPoskoStokMinimum().orElseThrow().getKodePosko());
        Posko dariHash = indexService.lacakPoskoHash("PSK-CWD-012").orElseThrow();
        assertSame(repository.cariByKode("PSK-CWD-012").orElseThrow(), dariHash);
        assertEquals(125.0, dariHash.getStokLogistik());

        List<Posko> inOrder = indexService.tampilInOrderBST();
        assertEquals(repository.jumlahPosko(), inOrder.size());
        for (int i = 1; i < inOrder.size(); i++) {
            assertTrue(inOrder.get(i - 1).getStokLogistik() <= inOrder.get(i).getStokLogistik());
        }
    }

    @Test
    void prosesTidakMengubahUrutanRepository() {
        List<Posko> urutanAwal = repository.salinDaftarPosko();
        service.tambahAntrean(buat("PSK-RCK-014", 20.0));
        service.tambahAntrean(buat("PSK-PGL-001", 20.0));

        service.prosesAntrean();
        service.prosesAntrean();

        assertEquals(urutanAwal, repository.getDaftarPosko());
    }

    @Test
    void prosesMembuangIdDariStackTanpaMengacakUrutanSisa() throws ReflectiveOperationException {
        PermintaanBantuan r1 = buat("PSK-CWD-002", 1.0);
        PermintaanBantuan r2 = buat("PSK-PGL-001", 1.0);
        PermintaanBantuan r3 = buat("PSK-LMB-005", 1.0);
        PermintaanBantuan r4 = buat("PSK-RCK-004", 1.0);
        for (PermintaanBantuan p : List.of(r1, r2, r3, r4)) {
            service.tambahAntrean(p);
        }

        assertSame(r1, service.prosesAntrean().orElseThrow());

        assertEquals(List.of(r2.getRequestId(), r3.getRequestId(), r4.getRequestId()),
                idStackDasarKePuncak(service));
        assertSame(r4, stackDari(service).peek());
        pastikanSinkron();
    }

    @Test
    void prosesBerulangMengikutiUrutanFifo() throws ReflectiveOperationException {
        List<PermintaanBantuan> masuk = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PermintaanBantuan p = buat("PSK-CWD-002", 1.0);
            service.tambahAntrean(p);
            masuk.add(p);
        }

        for (PermintaanBantuan diharapkan : masuk) {
            assertSame(diharapkan, service.prosesAntrean().orElseThrow());
            pastikanSinkron();
        }
        assertTrue(service.prosesAntrean().isEmpty());
        assertTrue(stackDari(service).isEmpty());
    }

    @Test
    void prosesDenganStokMelampauiBatasMelemparDanStateUtuh() throws ReflectiveOperationException {
        PoskoRepository repoBesar = new PoskoRepository();
        double stokAwal = Double.MAX_VALUE * 0.75;
        repoBesar.tambah(new Posko("PSK-PGL-001", "Lokasi Uji", "Pangalengan", 10,
                stokAwal, Posko.STATUS_TERKENDALI));
        AntreanService layanan = new AntreanService(repoBesar, new IndexService(repoBesar),
                new KecamatanRegistry());
        double kg = Double.MAX_VALUE * 0.2;
        assertTrue(layanan.tambahAntrean(buat(layanan, "PSK-PGL-001", kg)));
        assertTrue(layanan.tambahAntrean(buat(layanan, "PSK-PGL-001", kg)));
        assertTrue(layanan.prosesAntrean().isPresent());
        double stokSetelahPertama = repoBesar.cariByKode("PSK-PGL-001").orElseThrow().getStokLogistik();

        assertNotNull(assertThrows(IllegalStateException.class, layanan::prosesAntrean));

        Posko posko = repoBesar.cariByKode("PSK-PGL-001").orElseThrow();
        assertEquals(stokSetelahPertama, posko.getStokLogistik());
        assertEquals(Posko.STATUS_TERKENDALI, posko.getStatus());
        assertEquals(1, layanan.jumlahPending());
        pastikanSinkron(layanan);
    }

    // ---------- undoInputTerakhir ----------

    @Test
    void undoKosongMengembalikanFalse() throws ReflectiveOperationException {
        assertFalse(service.undoInputTerakhir());
        pastikanSinkron();
    }

    @Test
    void undoHanyaMenghapusPermintaanTerbaru() throws ReflectiveOperationException {
        PermintaanBantuan r1 = buat("PSK-CWD-012", 10.0);
        PermintaanBantuan r2 = buat("PSK-PGL-001", 10.0);
        service.tambahAntrean(r1);
        service.tambahAntrean(r2);

        assertTrue(service.undoInputTerakhir());

        assertEquals(1, service.jumlahPending());
        assertSame(r1, service.daftarPending().get(0));
        assertSame(r1, stackDari(service).peek());
        pastikanSinkron();
        assertSame(r1, service.prosesAntrean().orElseThrow());
    }

    @Test
    void undoTidakMengubahStokDanUrutanFifoSisa() throws ReflectiveOperationException {
        PermintaanBantuan r1 = buat("PSK-CWD-012", 10.0);
        PermintaanBantuan r2 = buat("PSK-CWD-012", 20.0);
        PermintaanBantuan r3 = buat("PSK-CWD-012", 30.0);
        service.tambahAntrean(r1);
        service.tambahAntrean(r2);
        service.tambahAntrean(r3);

        service.undoInputTerakhir();

        assertEquals(25.0, stok("PSK-CWD-012"));
        assertEquals(List.of(r1.getRequestId(), r2.getRequestId()), idDari(service.daftarPending()));
        pastikanSinkron();
    }

    @Test
    void undoBerulangSampaiKosong() throws ReflectiveOperationException {
        for (int i = 0; i < 3; i++) {
            service.tambahAntrean(buat("PSK-CWD-002", 1.0));
        }

        assertTrue(service.undoInputTerakhir());
        assertTrue(service.undoInputTerakhir());
        assertTrue(service.undoInputTerakhir());
        assertFalse(service.undoInputTerakhir());

        assertEquals(0, service.jumlahPending());
        pastikanSinkron();
    }

    @Test
    void permintaanYangSudahDiprosesTidakBisaDiUndo() throws ReflectiveOperationException {
        service.tambahAntrean(buat("PSK-CWD-012", 10.0));
        service.prosesAntrean();

        assertFalse(service.undoInputTerakhir());

        assertEquals(35.0, stok("PSK-CWD-012"));
        assertEquals(0, service.jumlahPending());
        pastikanSinkron();
    }

    @Test
    void prosesLaluUndoHanyaMembatalkanYangMasihPending() throws ReflectiveOperationException {
        PermintaanBantuan r1 = buat("PSK-CWD-012", 10.0);
        PermintaanBantuan r2 = buat("PSK-CWD-012", 20.0);
        service.tambahAntrean(r1);
        service.tambahAntrean(r2);
        service.prosesAntrean(); // r1 diproses

        assertTrue(service.undoInputTerakhir()); // r2 dibatalkan
        assertFalse(service.undoInputTerakhir()); // r1 sudah diproses

        assertEquals(35.0, stok("PSK-CWD-012"));
        assertEquals(0, service.jumlahPending());
        pastikanSinkron();
    }

    @Test
    void permintaanBisaDitambahLagiSetelahUndo() throws ReflectiveOperationException {
        PermintaanBantuan r1 = buat("PSK-CWD-002", 1.0);
        service.tambahAntrean(r1);
        service.undoInputTerakhir();

        PermintaanBantuan r2 = buat("PSK-CWD-002", 2.0);
        assertTrue(service.tambahAntrean(r2));

        assertEquals(List.of(r2.getRequestId()), idDari(service.daftarPending()));
        pastikanSinkron();
    }

    // ---------- wrap-around dan urutan campuran ----------

    @Test
    void wrapAroundMenjagaUrutanFifoDanSinkron() throws ReflectiveOperationException {
        for (int i = 0; i < 100; i++) {
            assertTrue(service.tambahAntrean(buat("PSK-LMB-005", 1.0)));
        }
        for (int i = 0; i < 60; i++) {
            assertTrue(service.prosesAntrean().isPresent());
        }
        for (int i = 0; i < 60; i++) {
            assertTrue(service.tambahAntrean(buat("PSK-LMB-005", 1.0)));
        }

        List<Long> diharapkan = new ArrayList<>();
        for (long id = 61; id <= 160; id++) {
            diharapkan.add(id);
        }
        assertEquals(diharapkan, idDari(service.daftarPending()));
        assertEquals(135.0, stok("PSK-LMB-005"));
        pastikanSinkron();

        for (long id = 61; id <= 160; id++) {
            assertEquals(id, service.prosesAntrean().orElseThrow().getRequestId());
        }
        assertTrue(service.prosesAntrean().isEmpty());
        assertEquals(235.0, stok("PSK-LMB-005"));
    }

    @Test
    void urutanAcakEnqueueProsesUndoSelaluSinkronDenganModel() throws ReflectiveOperationException {
        String[] kodeAda = { "PSK-PGL-001", "PSK-CWD-002", "PSK-MJL-003", "PSK-RCK-004", "PSK-LMB-005",
                "PSK-CWD-012", "PSK-RCK-014", "PSK-LMB-010" };
        Random acak = new Random(20261206L);
        List<PermintaanBantuan> model = new ArrayList<>();
        Map<String, Double> stokDiharapkan = new HashMap<>();
        for (Posko p : repository.getDaftarPosko()) {
            stokDiharapkan.put(p.getKodePosko(), p.getStokLogistik());
        }

        for (int i = 0; i < 95; i++) {
            PermintaanBantuan p = buat(kodeAda[acak.nextInt(kodeAda.length)], (acak.nextInt(40) + 1) / 2.0);
            assertTrue(service.tambahAntrean(p));
            model.add(p);
        }

        for (int langkah = 0; langkah < 1500; langkah++) {
            int pilihan = acak.nextInt(100);
            if (pilihan < 40) {
                PermintaanBantuan p = buat(kodeAda[acak.nextInt(kodeAda.length)],
                        (acak.nextInt(40) + 1) / 2.0);
                boolean diterima = service.tambahAntrean(p);
                assertEquals(model.size() < 100, diterima, "langkah " + langkah);
                if (diterima) {
                    model.add(p);
                }
            } else if (pilihan < 70) {
                Optional<PermintaanBantuan> hasil = service.prosesAntrean();
                if (model.isEmpty()) {
                    assertTrue(hasil.isEmpty(), "langkah " + langkah);
                } else {
                    PermintaanBantuan tertua = model.remove(0);
                    assertSame(tertua, hasil.orElseThrow(), "langkah " + langkah);
                    stokDiharapkan.merge(tertua.getKodePosko(), tertua.getJumlahBantuanKg(), Double::sum);
                }
            } else {
                boolean berhasil = service.undoInputTerakhir();
                assertEquals(!model.isEmpty(), berhasil, "langkah " + langkah);
                if (berhasil) {
                    model.remove(model.size() - 1);
                }
            }
            assertEquals(idDari(model), idDari(service.daftarPending()), "langkah " + langkah);
            pastikanSinkron();
        }

        for (Posko p : repository.getDaftarPosko()) {
            assertEquals(stokDiharapkan.get(p.getKodePosko()), p.getStokLogistik(), p.getKodePosko());
            assertEquals(Posko.tentukanStatusAkhir(p.getJumlahPengungsi(), p.getStokLogistik()),
                    p.getStatus(), p.getKodePosko());
            assertSame(p, indexService.lacakPoskoHash(p.getKodePosko()).orElseThrow());
        }
    }

    // ---------- daftarPending ----------

    @Test
    void daftarPendingBerupaSalinanDanTidakMengubahAntrean() throws ReflectiveOperationException {
        PermintaanBantuan r1 = buat("PSK-CWD-002", 1.0);
        PermintaanBantuan r2 = buat("PSK-LMB-005", 1.0);
        service.tambahAntrean(r1);
        service.tambahAntrean(r2);

        List<PermintaanBantuan> salinan = service.daftarPending();
        salinan.clear();

        assertEquals(2, service.jumlahPending());
        assertEquals(List.of(r1.getRequestId(), r2.getRequestId()), idDari(service.daftarPending()));
        assertEquals(List.of(r1.getRequestId(), r2.getRequestId()), idDari(service.daftarPending()));
        pastikanSinkron();
    }

    // ---------- hitungTotalPengungsiRekursif ----------

    @Test
    void totalPengungsiSeedAdalah4560() {
        assertEquals(4560, AntreanService.hitungTotalPengungsiRekursif(repository.getDaftarPosko(), 0));
    }

    @Test
    void totalPengungsiSamaDenganPenjumlahanManual() {
        int manual = 0;
        for (Posko p : repository.getDaftarPosko()) {
            manual += p.getJumlahPengungsi();
        }
        assertEquals(manual, AntreanService.hitungTotalPengungsiRekursif(repository.salinDaftarPosko(), 0));
    }

    @Test
    void totalPengungsiDaftarKosongAdalahNol() {
        assertEquals(0, AntreanService.hitungTotalPengungsiRekursif(new ArrayList<>(), 0));
    }

    @Test
    void totalPengungsiIndeksDiLuarDaftarAdalahNol() {
        int jumlah = repository.jumlahPosko();
        assertEquals(0, AntreanService.hitungTotalPengungsiRekursif(repository.getDaftarPosko(), jumlah));
        assertEquals(0, AntreanService.hitungTotalPengungsiRekursif(repository.getDaftarPosko(), jumlah + 5));
    }

    @Test
    void totalPengungsiDariIndeksTerakhirHanyaSatuPosko() {
        List<Posko> daftar = repository.getDaftarPosko();
        int terakhir = daftar.size() - 1;
        assertEquals(daftar.get(terakhir).getJumlahPengungsi(),
                AntreanService.hitungTotalPengungsiRekursif(daftar, terakhir));
        assertEquals(250, AntreanService.hitungTotalPengungsiRekursif(daftar, terakhir));
    }

    @Test
    void totalPengungsiMenolakInputTidakValid() {
        List<Posko> daftar = repository.getDaftarPosko();
        assertNotNull(assertThrows(IllegalArgumentException.class,
                () -> AntreanService.hitungTotalPengungsiRekursif(null, 0)));
        assertNotNull(assertThrows(IllegalArgumentException.class,
                () -> AntreanService.hitungTotalPengungsiRekursif(daftar, -1)));
    }

    @Test
    void totalPengungsiTidakMengubahDaftar() {
        List<Posko> sebelum = repository.salinDaftarPosko();
        AntreanService.hitungTotalPengungsiRekursif(repository.getDaftarPosko(), 0);
        assertEquals(sebelum, repository.getDaftarPosko());
    }
}
