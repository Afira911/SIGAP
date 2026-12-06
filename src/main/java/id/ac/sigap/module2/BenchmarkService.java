package id.ac.sigap.module2;

import id.ac.sigap.model.Posko;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Benchmark Quick Sort vs Shell Sort pada 500 posko simulasi.
 *
 * <p>Data dibuat dengan seed tetap dan terpisah dari repository. Kedua algoritma menerima
 * salinan dari dataset yang sama. Pembuatan data dan penyalinan berada di luar pengukuran
 * {@link System#nanoTime()}. Hasil bergantung pada lingkungan (JDK, CPU, beban sistem) dan
 * hanya bersifat ilustratif, bukan perbandingan mutlak.
 *
 * <p>Catatan untuk tampilan CLI: sertakan kalimat "Hasil bergantung lingkungan dan hanya
 * ilustratif" saat mencetak {@link BenchmarkResult}.
 */
public class BenchmarkService {

    private static final int JUMLAH_DATA = 500;
    private static final int JUMLAH_WARMUP = 5;
    private static final int JUMLAH_PENGULANGAN = 20;
    private static final long SEED_ACAK = 20261203L;
    private static final String[] KODE_WILAYAH = {"PGL", "CWD", "MJL", "RCK", "LMB"};
    private static final String[] NAMA_KECAMATAN =
            {"Pangalengan", "Ciwidey", "Majalaya", "Rancaekek", "Lembang"};
    private static final double NANO_KE_MS = 1_000_000.0;

    private final SortSearchService sortSearchService = new SortSearchService();

    /** Hasil benchmark; waktu rata-rata dalam milidetik per satu kali sorting. */
    public record BenchmarkResult(int jumlahData, int jumlahPengulangan,
                                  double rataQuickSortMs, double rataShellSortMs) {
    }

    /**
     * Menjalankan benchmark: warm-up, lalu {@value #JUMLAH_PENGULANGAN} pengulangan terukur
     * pada dataset 500 posko yang sama.
     *
     * @throws IllegalStateException jika salah satu algoritma menghasilkan urutan yang salah
     */
    public BenchmarkResult jalankanBenchmark() {
        List<Posko> dataAsli = buatDataBenchmark();

        // Warm-up (tidak diukur) agar JIT sudah bekerja sebelum pengukuran.
        for (int i = 0; i < JUMLAH_WARMUP; i++) {
            List<Posko> untukQuick = new ArrayList<>(dataAsli);
            List<Posko> untukShell = new ArrayList<>(dataAsli);
            sortSearchService.quickSortByPengungsi(untukQuick, 0, untukQuick.size() - 1);
            sortSearchService.shellSortByStok(untukShell);
        }

        long totalQuickNano = 0;
        long totalShellNano = 0;
        for (int i = 0; i < JUMLAH_PENGULANGAN; i++) {
            // Penyalinan di luar area waktu.
            List<Posko> untukQuick = new ArrayList<>(dataAsli);
            List<Posko> untukShell = new ArrayList<>(dataAsli);

            long mulaiQuick = System.nanoTime();
            sortSearchService.quickSortByPengungsi(untukQuick, 0, untukQuick.size() - 1);
            totalQuickNano += System.nanoTime() - mulaiQuick;

            long mulaiShell = System.nanoTime();
            sortSearchService.shellSortByStok(untukShell);
            totalShellNano += System.nanoTime() - mulaiShell;

            // Pemeriksaan kebenaran di luar area waktu.
            pastikanUrutPengungsiMenurun(untukQuick);
            pastikanUrutStokNaik(untukShell);
        }

        return new BenchmarkResult(
                dataAsli.size(),
                JUMLAH_PENGULANGAN,
                totalQuickNano / (double) JUMLAH_PENGULANGAN / NANO_KE_MS,
                totalShellNano / (double) JUMLAH_PENGULANGAN / NANO_KE_MS);
    }

    /** 500 posko dengan kode unik (5 wilayah x 100 nomor) dan nilai acak seed tetap. */
    private List<Posko> buatDataBenchmark() {
        Random acak = new Random(SEED_ACAK);
        List<Posko> data = new ArrayList<>(JUMLAH_DATA);
        for (int i = 0; i < JUMLAH_DATA; i++) {
            int wilayah = i % KODE_WILAYAH.length;
            int nomor = (i / KODE_WILAYAH.length) + 1;
            String kode = String.format("PSK-%s-%03d", KODE_WILAYAH[wilayah], nomor);
            int pengungsi = acak.nextInt(2000);
            double stok = acak.nextInt(500_000) / 100.0;
            data.add(new Posko(kode, "Lokasi Benchmark " + (i + 1), NAMA_KECAMATAN[wilayah],
                    pengungsi, stok, "Menunggu Bantuan"));
        }
        return data;
    }

    private void pastikanUrutPengungsiMenurun(List<Posko> hasil) {
        for (int i = 1; i < hasil.size(); i++) {
            if (hasil.get(i - 1).getJumlahPengungsi() < hasil.get(i).getJumlahPengungsi()) {
                throw new IllegalStateException("Quick Sort menghasilkan urutan yang salah.");
            }
        }
    }

    private void pastikanUrutStokNaik(List<Posko> hasil) {
        for (int i = 1; i < hasil.size(); i++) {
            if (hasil.get(i - 1).getStokLogistik() > hasil.get(i).getStokLogistik()) {
                throw new IllegalStateException("Shell Sort menghasilkan urutan yang salah.");
            }
        }
    }
}
