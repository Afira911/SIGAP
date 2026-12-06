package id.ac.sigap.module4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import id.ac.sigap.module4.PoskoGraph.MstResult;
import id.ac.sigap.module4.PoskoGraph.Sisi;

class PoskoGraphTest {

    @Test
    void harusMemuatLabelDanMatriksDariSeed() {
        PoskoGraph graph = new PoskoGraph();
        assertEquals("Posko Utama Bandung", graph.getLabel(0));
        assertEquals("Pangalengan", graph.getLabel(1));
        assertEquals("Lembang", graph.getLabel(5));

        double[][] matriks = graph.initMatriksPosko();
        assertEquals(6, matriks.length);
        assertEquals(41.5, matriks[0][1], 1e-6);
        assertEquals(matriks[0][1], matriks[1][0], 1e-6);
    }

    @Test
    void harusMenolakIndeksDiLuarRentang() {
        PoskoGraph graph = new PoskoGraph();
        assertThrows(IllegalArgumentException.class, () -> graph.getLabel(-1));
        assertThrows(IllegalArgumentException.class, () -> graph.getLabel(6));
        assertThrows(IllegalArgumentException.class, () -> graph.telusurJalurBFS(0, 6));
        assertThrows(IllegalArgumentException.class, () -> graph.cekKoneksiDFS(-1));
        assertThrows(IllegalArgumentException.class, () -> graph.cariTidakTerjangkau(6));
        assertThrows(IllegalArgumentException.class, () -> graph.hitungRuteKonvoiMST(-1));
    }

    @Test
    void harusMenemukanJalurTerpendekHopDenganBFS() {
        PoskoGraph graph = new PoskoGraph();

        Optional<List<Integer>> jalur1Ke3 = graph.telusurJalurBFS(1, 3);
        assertTrue(jalur1Ke3.isPresent());
        assertEquals(List.of(1, 0, 3), jalur1Ke3.get());

        Optional<List<Integer>> jalur2Ke5 = graph.telusurJalurBFS(2, 5);
        assertTrue(jalur2Ke5.isPresent());
        assertEquals(List.of(2, 0, 5), jalur2Ke5.get());

        Optional<List<Integer>> jalurSama = graph.telusurJalurBFS(4, 4);
        assertTrue(jalurSama.isPresent());
        assertEquals(List.of(4), jalurSama.get());
    }

    @Test
    void harusMenjalankanDFSDanMendekteksiTidakTerjangkau() {
        PoskoGraph graph = new PoskoGraph();
        List<Integer> kunjungan = graph.cekKoneksiDFS(0);
        assertEquals(6, kunjungan.size());
        assertTrue(graph.cariTidakTerjangkau(0).isEmpty());
    }

    @Test
    void harusMenghitungMSTPrimDariVertexNolPadaSeed() {
        PoskoGraph graph = new PoskoGraph();
        MstResult mst = graph.hitungRuteKonvoiMST(0);

        assertTrue(mst.lengkap());
        assertEquals(5, mst.sisi().size());
        assertEquals(114.0, mst.totalKm(), 1e-6);
        assertEquals(new Sisi(0, 5, 16.5), mst.sisi().get(0));
    }

    @Test
    void harusMenanganiGrafTerputus() {
        double[][] matriksTerputus = {
            { 0.0, 10.0, 0.0, 0.0 },
            { 10.0, 0.0, 0.0, 0.0 },
            { 0.0, 0.0, 0.0, 5.0 },
            { 0.0, 0.0, 5.0, 0.0 }
        };
        String[] label = { "V0", "V1", "V2", "V3" };

        PoskoGraph graph = new PoskoGraph(matriksTerputus, label);

        assertTrue(graph.telusurJalurBFS(0, 3).isEmpty());
        assertEquals(List.of(2, 3), graph.cariTidakTerjangkau(0));

        MstResult mst = graph.hitungRuteKonvoiMST(0);
        assertFalse(mst.lengkap());
        assertEquals(1, mst.sisi().size());
        assertEquals(10.0, mst.totalKm(), 1e-6);
    }
}