package id.ac.sigap.module3;

import id.ac.sigap.model.Posko;
import org.junit.jupiter.api.Test;
import static id.ac.sigap.module3.PoskoBSTTest.posko;
import static org.junit.jupiter.api.Assertions.*;

class PoskoHashTableTest {
    @Test
    void kosongDanKodeTidakAda() {
        PoskoHashTable hash = new PoskoHashTable();
        assertTrue(hash.lacakPoskoHash("PSK-BDG-001").isEmpty());
        assertTrue(hash.lacakPoskoHash(null).isEmpty());
    }

    @Test
    void collisionDanUpsert() {
        PoskoHashTable hash = new PoskoHashTable();
        // 001 dan 010 memiliki jumlah ASCII yang sama.
        Posko a = posko(1, 10);
        Posko b = posko(10, 20);
        assertTrue(hash.insertHash(a));
        assertTrue(hash.insertHash(b));
        assertSame(a, hash.lacakPoskoHash(a.getKodePosko()).orElseThrow());
        assertSame(b, hash.lacakPoskoHash(b.getKodePosko()).orElseThrow());
        Posko baru = posko(10, 60);
        assertTrue(hash.insertHash(baru));
        assertSame(baru, hash.lacakPoskoHash(b.getKodePosko()).orElseThrow());
    }

    @Test
    void penuhTetapBisaUpdateDanTidakLoopSelamanya() {
        PoskoHashTable hash = new PoskoHashTable();
        for (int i = 1; i <= 23; i++) {
            assertTrue(hash.insertHash(posko(i, i)));
        }
        assertFalse(hash.insertHash(posko(24, 24)));
        assertTrue(hash.lacakPoskoHash("PSK-BDG-024").isEmpty());
        Posko baru = posko(23, 100);
        assertTrue(hash.insertHash(baru));
        assertSame(baru, hash.lacakPoskoHash(baru.getKodePosko()).orElseThrow());
        for (int i = 1; i <= 23; i++) {
            Posko p = posko(i, i);
            assertEquals(p.getKodePosko(), hash.lacakPoskoHash(p.getKodePosko())
                    .orElseThrow().getKodePosko());
        }
    }
    @Test
    void upsertTidakMenghabiskanSlotTambahan() {
        PoskoHashTable hash = new PoskoHashTable();
        assertTrue(hash.insertHash(posko(1, 10)));
        for (int i = 0; i < 30; i++) {
            assertTrue(hash.insertHash(posko(1, i)));
        }
        for (int i = 2; i <= 23; i++) {
            assertTrue(hash.insertHash(posko(i, i)));
        }
        assertFalse(hash.insertHash(posko(24, 24)));
        assertEquals(29.0, hash.lacakPoskoHash("PSK-BDG-001").orElseThrow().getStokLogistik());
    }
}
