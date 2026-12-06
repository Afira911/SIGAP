package id.ac.sigap.module2;

import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.Posko;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortSearchServiceTest {

    private SortSearchService service;

    @BeforeEach
    void setUp() {
        service = new SortSearchService();
    }

    /** Satu-satunya tempat membuat Posko di test ini. */
    private static Posko buat(String kode, String nama, int pengungsi, double stok) {
        return new Posko(kode, nama, "Pangalengan", pengungsi, stok, "Menunggu Bantuan");
    }

    private static void quickSortPenuh(SortSearchService s, List<Posko> list) {
        s.quickSortByPengungsi(list, 0, list.size() - 1);
    }

    private static List<String> kode(List<Posko> list) {
        List<String> hasil = new ArrayList<>();
        for (Posko p : list) {
            hasil.add(p.getKodePosko());
        }
        return hasil;
    }

    private static List<Posko> urutKode(List<Posko> list) {
        List<Posko> salinan = new ArrayList<>(list);
        salinan.sort(Comparator.comparing(Posko::getKodePosko));
        return salinan;
    }

    // ---------- Quick Sort ----------

    @Test
    void quickSortListKosongTidakError() {
        List<Posko> list = new ArrayList<>();
        quickSortPenuh(service, list);
        assertTrue(list.isEmpty());
    }

    @Test
    void quickSortSatuElemen() {
        List<Posko> list = new ArrayList<>(List.of(buat("PSK-PGL-001", "A", 10, 5.0)));
        quickSortPenuh(service, list);
        assertEquals(List.of("PSK-PGL-001"), kode(list));
    }

    @Test
    void quickSortNilaiKembarTieBreakKodeNaik() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-003", "C", 100, 1.0),
                buat("PSK-PGL-001", "A", 100, 1.0),
                buat("PSK-PGL-004", "D", 200, 1.0),
                buat("PSK-PGL-002", "B", 100, 1.0)));
        quickSortPenuh(service, list);
        assertEquals(List.of("PSK-PGL-004", "PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003"),
                kode(list));
    }

    @Test
    void quickSortSemuaNilaiSama() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-003", "C", 50, 1.0),
                buat("PSK-PGL-001", "A", 50, 1.0),
                buat("PSK-PGL-002", "B", 50, 1.0)));
        quickSortPenuh(service, list);
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003"), kode(list));
    }

    @Test
    void quickSortSudahTerurut() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-001", "A", 300, 1.0),
                buat("PSK-PGL-002", "B", 200, 1.0),
                buat("PSK-PGL-003", "C", 100, 1.0)));
        quickSortPenuh(service, list);
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003"), kode(list));
    }

    @Test
    void quickSortTerbalik() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-003", "C", 100, 1.0),
                buat("PSK-PGL-002", "B", 200, 1.0),
                buat("PSK-PGL-001", "A", 300, 1.0)));
        quickSortPenuh(service, list);
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003"), kode(list));
    }

    @Test
    void quickSortHanyaMengubahRentangYangDiminta() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-001", "A", 10, 1.0),
                buat("PSK-PGL-002", "B", 20, 1.0),
                buat("PSK-PGL-003", "C", 30, 1.0),
                buat("PSK-PGL-004", "D", 40, 1.0)));
        service.quickSortByPengungsi(list, 1, 3);
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-004", "PSK-PGL-003", "PSK-PGL-002"),
                kode(list));
    }

    @Test
    void quickSortDataSeedSamaDenganPembandingReferensi() {
        PoskoRepository repo = DataSeeder.buatRepositorySeed();
        List<Posko> salinan = repo.salinDaftarPosko();
        quickSortPenuh(service, salinan);

        List<Posko> acuan = repo.salinDaftarPosko();
        acuan.sort(Comparator.comparingInt(Posko::getJumlahPengungsi).reversed()
                .thenComparing(Posko::getKodePosko));
        assertEquals(kode(acuan), kode(salinan));
    }

    @Test
    void quickSortArgumenTidakValid() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-001", "A", 10, 1.0),
                buat("PSK-PGL-002", "B", 20, 1.0)));
        assertThrows(IllegalArgumentException.class, () -> service.quickSortByPengungsi(null, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.quickSortByPengungsi(list, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> service.quickSortByPengungsi(list, 0, 2));
    }

    // ---------- Shell Sort ----------

    @Test
    void shellSortListKosongTidakError() {
        List<Posko> list = new ArrayList<>();
        service.shellSortByStok(list);
        assertTrue(list.isEmpty());
    }

    @Test
    void shellSortSatuElemen() {
        List<Posko> list = new ArrayList<>(List.of(buat("PSK-PGL-001", "A", 10, 5.0)));
        service.shellSortByStok(list);
        assertEquals(List.of("PSK-PGL-001"), kode(list));
    }

    @Test
    void shellSortNilaiKembarTieBreakKodeNaik() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-003", "C", 1, 120.0),
                buat("PSK-PGL-001", "A", 1, 120.0),
                buat("PSK-PGL-004", "D", 1, 50.0),
                buat("PSK-PGL-002", "B", 1, 120.0)));
        service.shellSortByStok(list);
        assertEquals(List.of("PSK-PGL-004", "PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003"),
                kode(list));
    }

    @Test
    void shellSortSudahTerurut() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-001", "A", 1, 10.0),
                buat("PSK-PGL-002", "B", 1, 20.0),
                buat("PSK-PGL-003", "C", 1, 30.0)));
        service.shellSortByStok(list);
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003"), kode(list));
    }

    @Test
    void shellSortTerbalik() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-005", "E", 1, 50.0),
                buat("PSK-PGL-004", "D", 1, 40.0),
                buat("PSK-PGL-003", "C", 1, 30.0),
                buat("PSK-PGL-002", "B", 1, 20.0),
                buat("PSK-PGL-001", "A", 1, 10.0)));
        service.shellSortByStok(list);
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-002", "PSK-PGL-003", "PSK-PGL-004",
                "PSK-PGL-005"), kode(list));
    }

    @Test
    void shellSortDataSeedStokMinimumDiAwalDanStokKembarBerurutKode() {
        PoskoRepository repo = DataSeeder.buatRepositorySeed();
        List<Posko> salinan = repo.salinDaftarPosko();
        service.shellSortByStok(salinan);

        assertEquals("PSK-CWD-012", salinan.get(0).getKodePosko());
        assertEquals(25.0, salinan.get(0).getStokLogistik());

        List<String> urutan = kode(salinan);
        assertTrue(urutan.indexOf("PSK-MJL-003") < urutan.indexOf("PSK-RCK-014"));

        List<Posko> acuan = repo.salinDaftarPosko();
        acuan.sort(Comparator.comparingDouble(Posko::getStokLogistik)
                .thenComparing(Posko::getKodePosko));
        assertEquals(kode(acuan), urutan);
    }

    @Test
    void shellSortListNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.shellSortByStok(null));
    }

    // ---------- Binary Search ----------

    @Test
    void binarySearchListKosongMengembalikanMinusSatu() {
        assertEquals(-1, service.binarySearchByKode(new ArrayList<>(), "PSK-PGL-001"));
    }

    @Test
    void binarySearchSatuElemen() {
        List<Posko> list = List.of(buat("PSK-PGL-001", "A", 1, 1.0));
        assertEquals(0, service.binarySearchByKode(list, "PSK-PGL-001"));
        assertEquals(-1, service.binarySearchByKode(list, "PSK-PGL-002"));
    }

    @Test
    void binarySearchMenemukanSemuaKodeSeed() {
        List<Posko> terurut = urutKode(DataSeeder.buatRepositorySeed().salinDaftarPosko());
        for (int i = 0; i < terurut.size(); i++) {
            assertEquals(i, service.binarySearchByKode(terurut, terurut.get(i).getKodePosko()));
        }
    }

    @Test
    void binarySearchKodeTidakDitemukan() {
        List<Posko> terurut = urutKode(DataSeeder.buatRepositorySeed().salinDaftarPosko());
        assertEquals(-1, service.binarySearchByKode(terurut, "PSK-XXX-999"));
        assertEquals(-1, service.binarySearchByKode(terurut, "PSK-AAA-000"));
        assertEquals(-1, service.binarySearchByKode(terurut, "PSK-ZZZ-999"));
        assertEquals(-1, service.binarySearchByKode(terurut, ""));
    }

    @Test
    void binarySearchArgumenNullDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> service.binarySearchByKode(null, "PSK-PGL-001"));
        assertThrows(IllegalArgumentException.class,
                () -> service.binarySearchByKode(new ArrayList<>(), null));
    }

    // ---------- Linear Search ----------

    @Test
    void linearSearchListKosongMengembalikanListKosong() {
        assertTrue(service.linearSearchByLokasi(new ArrayList<>(), "posko").isEmpty());
    }

    @Test
    void linearSearchTidakPekaHurufBesarKecilDanMengembalikanSemuaYangCocok() {
        List<Posko> list = List.of(
                buat("PSK-PGL-001", "Balai Desa Pangalengan", 1, 1.0),
                buat("PSK-PGL-002", "SDN 1 Pangalengan", 1, 1.0),
                buat("PSK-CWD-003", "Masjid Agung Ciwidey", 1, 1.0));
        assertEquals(List.of("PSK-PGL-001", "PSK-PGL-002"),
                kode(service.linearSearchByLokasi(list, "PANGALENGAN")));
        assertEquals(List.of("PSK-PGL-001"),
                kode(service.linearSearchByLokasi(list, "balai")));
        assertEquals(List.of("PSK-CWD-003"),
                kode(service.linearSearchByLokasi(list, "aGuNg")));
    }

    @Test
    void linearSearchSubstringDiTengahKata() {
        List<Posko> list = List.of(buat("PSK-PGL-001", "Lapangan Olahraga", 1, 1.0));
        assertEquals(1, service.linearSearchByLokasi(list, "hrag").size());
    }

    @Test
    void linearSearchTidakAdaYangCocok() {
        List<Posko> list = List.of(buat("PSK-PGL-001", "Balai Desa", 1, 1.0));
        assertTrue(service.linearSearchByLokasi(list, "stadion").isEmpty());
    }

    @Test
    void linearSearchTidakMengubahListMasukan() {
        List<Posko> list = new ArrayList<>(List.of(
                buat("PSK-PGL-002", "Balai B", 1, 1.0),
                buat("PSK-PGL-001", "Balai A", 1, 1.0)));
        List<Posko> hasil = service.linearSearchByLokasi(list, "balai");
        assertNotSame(list, hasil);
        assertEquals(List.of("PSK-PGL-002", "PSK-PGL-001"), kode(list));
    }

    @Test
    void linearSearchArgumenNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.linearSearchByLokasi(null, "a"));
        assertThrows(IllegalArgumentException.class,
                () -> service.linearSearchByLokasi(new ArrayList<>(), null));
    }

    // ---------- Urutan repository tidak berubah ----------

    @Test
    void semuaOperasiPadaSalinanTidakMengubahUrutanRepository() {
        PoskoRepository repo = DataSeeder.buatRepositorySeed();
        List<Posko> sebelum = new ArrayList<>(repo.getDaftarPosko());

        List<Posko> salinanQuick = repo.salinDaftarPosko();
        assertNotSame(repo.getDaftarPosko(), salinanQuick);
        quickSortPenuh(service, salinanQuick);

        List<Posko> salinanShell = repo.salinDaftarPosko();
        service.shellSortByStok(salinanShell);

        List<Posko> salinanKode = repo.salinDaftarPosko();
        salinanKode.sort(Comparator.comparing(Posko::getKodePosko));
        service.binarySearchByKode(salinanKode, "PSK-CWD-012");

        service.linearSearchByLokasi(repo.salinDaftarPosko(), "a");

        List<Posko> sesudah = repo.getDaftarPosko();
        assertEquals(sebelum.size(), sesudah.size());
        for (int i = 0; i < sebelum.size(); i++) {
            assertSame(sebelum.get(i), sesudah.get(i), "Urutan repository berubah pada indeks " + i);
        }
    }
}
