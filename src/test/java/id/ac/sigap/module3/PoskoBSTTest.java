package id.ac.sigap.module3;

import id.ac.sigap.model.Posko;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PoskoBSTTest {
    // Konstruktor enam field sesuai Posko.java di develop.
    static Posko posko(int nomor, double stok) {
        return new Posko(String.format(java.util.Locale.ROOT, "PSK-BDG-%03d", nomor),
                "Posko " + nomor, "Ciwidey", 100, stok,
                stok >= 50 ? "Terkendali" : "Menunggu Bantuan");
    }

    @Test
    void pohonKosong() {
        PoskoBST bst = new PoskoBST();
        assertTrue(bst.tampilInOrderBST().isEmpty());
        assertTrue(bst.cariPoskoStokMinimum().isEmpty());
    }

    @Test
    void urutStokDanKodeSaatStokSama() {
        PoskoBST bst = new PoskoBST();
        Posko a = posko(3, 50);
        Posko b = posko(2, 10);
        Posko c = posko(1, 10);
        Posko d = posko(4, 80);
        for (Posko p : List.of(a, b, c, d)) {
            bst.insertBST(p);
        }
        assertEquals(List.of(c, b, a, d), bst.tampilInOrderBST());
        assertSame(c, bst.cariPoskoStokMinimum().orElseThrow());
    }

    @Test
    void kunciSamaTidakDuplikatDanKosongkan() {
        PoskoBST bst = new PoskoBST();
        Posko a = posko(1, 10);
        Posko b = posko(1, 10);
        bst.insertBST(a);
        bst.insertBST(b);
        assertEquals(1, bst.tampilInOrderBST().size());
        assertSame(b, bst.cariPoskoStokMinimum().orElseThrow());
        bst.kosongkan();
        assertTrue(bst.cariPoskoStokMinimum().isEmpty());
    }
}
