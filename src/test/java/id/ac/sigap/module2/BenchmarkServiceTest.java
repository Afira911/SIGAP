package id.ac.sigap.module2;

import id.ac.sigap.module2.BenchmarkService.BenchmarkResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenchmarkServiceTest {

    @Test
    void benchmarkMelaporkan500DataDanPengulanganPositif() {
        BenchmarkResult hasil = new BenchmarkService().jalankanBenchmark();
        assertEquals(500, hasil.jumlahData());
        assertTrue(hasil.jumlahPengulangan() > 0);
    }

    @Test
    void benchmarkMenghasilkanWaktuFiniteDanTidakNegatif() {
        BenchmarkResult hasil = new BenchmarkService().jalankanBenchmark();
        assertTrue(Double.isFinite(hasil.rataQuickSortMs()) && hasil.rataQuickSortMs() >= 0.0);
        assertTrue(Double.isFinite(hasil.rataShellSortMs()) && hasil.rataShellSortMs() >= 0.0);
    }

    @Test
    void benchmarkDapatDijalankanBerulangKali() {
        BenchmarkService service = new BenchmarkService();
        assertEquals(service.jalankanBenchmark().jumlahData(), service.jalankanBenchmark().jumlahData());
    }
}
