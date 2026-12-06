package id.ac.sigap.module3;

import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.model.Posko;
import org.junit.jupiter.api.Test;
import java.util.List;
import static id.ac.sigap.module3.PoskoBSTTest.posko;
import static org.junit.jupiter.api.Assertions.*;

class IndexServiceTest {
    @Test
    void repositoryKosong() {
        IndexService service = new IndexService(new PoskoRepository());
        assertTrue(service.tampilInOrderBST().isEmpty());
        assertTrue(service.cariPoskoStokMinimum().isEmpty());
        assertTrue(service.lacakPoskoHash("PSK-BDG-001").isEmpty());
    }

    @Test
    void indeksIkutBerubahSetelahDistribusi() {
        PoskoRepository repo = new PoskoRepository();
        Posko a = posko(1, 10);
        Posko b = posko(2, 20);
        Posko c = posko(3, 30);
        repo.tambah(a);
        repo.tambah(b);
        repo.tambah(c);
        IndexService service = new IndexService(repo);
        assertSame(a, service.cariPoskoStokMinimum().orElseThrow());
        a.setStokLogistik(60);
        service.perbarui(a);
        assertEquals(List.of(b, c, a), service.tampilInOrderBST());
        assertSame(b, service.cariPoskoStokMinimum().orElseThrow());
        assertSame(a, service.lacakPoskoHash(a.getKodePosko()).orElseThrow());
        assertEquals(60.0, service.lacakPoskoHash(a.getKodePosko()).orElseThrow()
                .getStokLogistik());
        assertEquals(List.of(a, b, c), repo.getDaftarPosko());
    }

    @Test
    void bangunUlangSetelahDataBaru() {
        PoskoRepository repo = new PoskoRepository();
        IndexService service = new IndexService(repo);
        Posko a = posko(1, 15);
        repo.tambah(a);
        service.bangunUlang();
        assertSame(a, service.cariPoskoStokMinimum().orElseThrow());
        assertSame(a, service.lacakPoskoHash(a.getKodePosko()).orElseThrow());
    }

    @Test
    void tolakObjekBukanKanonik() {
        PoskoRepository repo = new PoskoRepository();
        Posko a = posko(1, 10);
        repo.tambah(a);
        IndexService service = new IndexService(repo);
        assertThrows(IllegalArgumentException.class, () -> service.perbarui(posko(1, 50)));
        assertThrows(IllegalArgumentException.class, () -> service.perbarui(posko(2, 10)));
        assertSame(a, service.lacakPoskoHash(a.getKodePosko()).orElseThrow());
    }
    @Test
    void seedAsliMinimumStokKembarDanHashSeluruhPosko() {
        PoskoRepository repo = DataSeeder.buatRepositorySeed();
        List<Posko> urutanAsli = repo.salinDaftarPosko();
        IndexService service = new IndexService(repo);
        Posko minimum = service.cariPoskoStokMinimum().orElseThrow();
        assertEquals("PSK-CWD-012", minimum.getKodePosko());
        assertEquals(25.0, minimum.getStokLogistik());
        List<Posko> urut = service.tampilInOrderBST();
        assertEquals(15, urut.size());
        List<Posko> kembar = urut.stream().filter(p -> p.getStokLogistik() == 120.0).toList();
        assertEquals(2, kembar.size());
        assertEquals("PSK-MJL-003", kembar.get(0).getKodePosko());
        assertEquals("PSK-RCK-014", kembar.get(1).getKodePosko());
        for (int i = 1; i < urut.size(); i++) {
            assertTrue(urut.get(i - 1).getStokLogistik() <= urut.get(i).getStokLogistik());
        }
        for (Posko posko : urutanAsli) {
            assertSame(posko, service.lacakPoskoHash(posko.getKodePosko()).orElseThrow());
        }
        assertEquals(urutanAsli, repo.getDaftarPosko());
    }

    @Test
    void perubahanStokSeedAsliMemindahkanMinimum() {
        PoskoRepository repo = DataSeeder.buatRepositorySeed();
        IndexService service = new IndexService(repo);
        Posko posko = repo.cariByKode("PSK-CWD-012").orElseThrow();
        posko.setStokLogistik(325.0);
        posko.perbaruiStatusBerdasarkanRasio();
        service.perbarui(posko);
        assertEquals("PSK-MJL-008", service.cariPoskoStokMinimum().orElseThrow().getKodePosko());
        assertSame(posko, service.tampilInOrderBST().get(14));
        assertSame(posko, service.lacakPoskoHash("PSK-CWD-012").orElseThrow());
        assertEquals(325.0, service.lacakPoskoHash("PSK-CWD-012").orElseThrow().getStokLogistik());
        assertEquals("Terkendali", service.lacakPoskoHash("PSK-CWD-012").orElseThrow().getStatus());
    }
}
