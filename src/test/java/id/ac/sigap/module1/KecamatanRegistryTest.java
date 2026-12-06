package id.ac.sigap.module1;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KecamatanRegistryTest {

    private static final String PESAN_KOSONG = "Nama kecamatan tidak boleh kosong.";

    private KecamatanRegistry registry;

    @BeforeEach
    @SuppressWarnings("unused")
    void siapkan() {
        registry = new KecamatanRegistry();
    }

    @Test
    void registryBaruKosong() {
        assertTrue(registry.getWilayahUnik().isEmpty());
    }

    @Test
    void daftarkanSatuKecamatan() {
        registry.daftarkan("Ciwidey");

        Set<String> hasil = registry.getWilayahUnik();
        assertEquals(1, hasil.size());
        assertTrue(hasil.contains("Ciwidey"));
    }

    @Test
    void kecamatanDuplikatHanyaTersimpanSekali() {
        registry.daftarkan("Lembang");
        registry.daftarkan("Lembang");
        registry.daftarkan("Lembang");

        assertEquals(1, registry.getWilayahUnik().size());
    }

    @Test
    void urutanMengikutiPendaftaranPertama() {
        registry.daftarkan("Majalaya");
        registry.daftarkan("Pangalengan");
        registry.daftarkan("Majalaya");
        registry.daftarkan("Lembang");
        registry.daftarkan("Pangalengan");

        List<String> urutan = new ArrayList<>(registry.getWilayahUnik());
        assertEquals(List.of("Majalaya", "Pangalengan", "Lembang"), urutan);
    }

    @Test
    void kelimaKecamatanSeedTerwakili() {
        String[] semua = { "Pangalengan", "Ciwidey", "Majalaya", "Rancaekek", "Lembang" };
        // tiga posko per kecamatan seperti data seed: total 15 pendaftaran
        for (int ulang = 0; ulang < 3; ulang++) {
            for (String kecamatan : semua) {
                registry.daftarkan(kecamatan);
            }
        }

        assertEquals(5, registry.getWilayahUnik().size());
        assertEquals(List.of(semua), new ArrayList<>(registry.getWilayahUnik()));
    }

    @Test
    void daftarkanNullDitolakTanpaMengubahIsi() {
        registry.daftarkan("Ciwidey");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> registry.daftarkan(null));

        assertEquals(PESAN_KOSONG, e.getMessage());
        assertEquals(1, registry.getWilayahUnik().size());
    }

    @Test
    void daftarkanKosongAtauSpasiDitolakTanpaMengubahIsi() {
        IllegalArgumentException kosong = assertThrows(IllegalArgumentException.class, () -> registry.daftarkan(""));
        IllegalArgumentException spasi = assertThrows(IllegalArgumentException.class, () -> registry.daftarkan("   "));

        assertEquals(PESAN_KOSONG, kosong.getMessage());
        assertEquals(PESAN_KOSONG, spasi.getMessage());
        assertTrue(registry.getWilayahUnik().isEmpty());
    }

    @Test
    void hasilGetWilayahUnikTidakBisaDiubah() {
        registry.daftarkan("Ciwidey");
        Set<String> hasil = registry.getWilayahUnik();

        assertNotNull(assertThrows(UnsupportedOperationException.class, () -> hasil.add("Lembang")));
        assertNotNull(assertThrows(UnsupportedOperationException.class, () -> hasil.remove("Ciwidey")));
        assertEquals(1, registry.getWilayahUnik().size());
    }

    @Test
    void snapshotLamaTidakBerubahSetelahPendaftaranBaru() {
        registry.daftarkan("Ciwidey");
        Set<String> snapshot = registry.getWilayahUnik();

        registry.daftarkan("Lembang");

        assertFalse(snapshot.contains("Lembang"));
        assertEquals(2, registry.getWilayahUnik().size());
    }
}