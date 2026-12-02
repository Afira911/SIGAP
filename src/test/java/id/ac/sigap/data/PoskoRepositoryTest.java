package id.ac.sigap.data;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import id.ac.sigap.model.Posko;

class PoskoRepositoryTest {

    private static Posko buatPosko(String kodePosko, String namaLokasi) {
        return new Posko(kodePosko, namaLokasi, "Pangalengan", 100, 50.0, Posko.STATUS_TERKENDALI);
    }

    @Test
    void repositoriBaruKosong() {
        PoskoRepository repository = new PoskoRepository();
        assertTrue(repository.isEmpty());
        assertEquals(0, repository.jumlahPosko());
    }

    @Test
    void tambahLaluCariByKode() {
        PoskoRepository repository = new PoskoRepository();
        Posko posko = buatPosko("PSK-PGL-001", "Balai Uji");
        repository.tambah(posko);

        assertEquals(1, repository.jumlahPosko());
        assertTrue(repository.adaKode("PSK-PGL-001"));
        assertSame(posko, repository.cariByKode("PSK-PGL-001").orElseThrow());
    }

    @Test
    void cariKodeTidakAdaMengembalikanKosong() {
        PoskoRepository repository = new PoskoRepository();
        repository.tambah(buatPosko("PSK-PGL-001", "Balai Uji"));

        assertFalse(repository.cariByKode("PSK-PGL-002").isPresent());
        assertFalse(repository.adaKode("PSK-PGL-002"));
    }

    @Test
    void cariKodeNullMengembalikanKosong() {
        PoskoRepository repository = new PoskoRepository();
        assertFalse(repository.cariByKode(null).isPresent());
    }

    @Test
    void kodeDuplikatDitolakTanpaMengubahIsi() {
        PoskoRepository repository = new PoskoRepository();
        Posko asli = buatPosko("PSK-PGL-001", "Balai Asli");
        repository.tambah(asli);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.tambah(buatPosko("PSK-PGL-001", "Balai Duplikat")));
        assertTrue(exception.getMessage() != null);

        assertEquals(1, repository.jumlahPosko());
        assertSame(asli, repository.cariByKode("PSK-PGL-001").orElseThrow());
    }

    @Test
    void poskoNullDitolak() {
        PoskoRepository repository = new PoskoRepository();
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.tambah(null));
        assertTrue(exception.getMessage() != null);
        assertEquals(0, repository.jumlahPosko());
    }

    @Test
    void daftarMasterTidakBisaDimodifikasiLangsung() {
        PoskoRepository repository = new PoskoRepository();
        repository.tambah(buatPosko("PSK-PGL-001", "Balai Uji"));

        UnsupportedOperationException exception = assertThrows(
        UnsupportedOperationException.class,
        () -> repository.getDaftarPosko().add(buatPosko("PSK-CWD-002", "Balai Lain")));
        assertTrue(exception.getMessage() != null);
        assertEquals(1, repository.jumlahPosko());
    }

    @Test
    void salinanTidakMengubahUrutanRepositori() {
        PoskoRepository repository = DataSeeder.buatRepositorySeed();
        String kodePertama = repository.getDaftarPosko().get(0).getKodePosko();

        List<Posko> salinan = repository.salinDaftarPosko();
        Collections.reverse(salinan);

        assertEquals(kodePertama, repository.getDaftarPosko().get(0).getKodePosko());
        assertEquals(15, repository.jumlahPosko());
    }

    @Test
    void salinanMenunjukObjekKanonikYangSama() {
        PoskoRepository repository = new PoskoRepository();
        Posko posko = buatPosko("PSK-PGL-001", "Balai Uji");
        repository.tambah(posko);

        List<Posko> salinan = repository.salinDaftarPosko();
        assertSame(posko, salinan.get(0));
    }
}