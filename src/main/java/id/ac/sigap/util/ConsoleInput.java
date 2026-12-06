package id.ac.sigap.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * Pembaca input konsol. Hanya mengurai teks menjadi nilai; aturan bisnis
 * (format kode posko, keberadaan kode, dan sebagainya) diperiksa oleh pemanggil.
 */
public class ConsoleInput {

    /** Dilempar saat input habis (EOF) atau gagal dibaca, agar program keluar dengan tertib. */
    public static class InputBerakhirException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public InputBerakhirException() {
            super("Input berakhir.");
        }

        public InputBerakhirException(Throwable penyebab) {
            super("Input tidak dapat dibaca.", penyebab);
        }
    }

    private final BufferedReader pembaca;
    private final PrintStream keluaran;

    public ConsoleInput(InputStream masukan, PrintStream keluaran) {
        this.pembaca = new BufferedReader(
                new InputStreamReader(Objects.requireNonNull(masukan), StandardCharsets.UTF_8));
        this.keluaran = Objects.requireNonNull(keluaran);
    }

    /** Menampilkan prompt lalu membaca satu baris (tanpa spasi di awal/akhir). */
    public String bacaTeks(String prompt) {
        keluaran.print(prompt);
        keluaran.flush();
        try {
            String baris = pembaca.readLine();
            if (baris == null) {
                throw new InputBerakhirException();
            }
            return baris.trim();
        } catch (IOException e) {
            throw new InputBerakhirException(e);
        }
    }

    /** Mengulang prompt sampai pengguna memasukkan bilangan bulat dalam rentang min..max. */
    public int bacaPilihan(String prompt, int min, int max) {
        while (true) {
            Optional<Integer> nilai = uraiBulat(bacaTeks(prompt));
            if (nilai.isPresent() && nilai.get() >= min && nilai.get() <= max) {
                return nilai.get();
            }
            keluaran.println("Pilihan tidak valid. Masukkan angka " + min + " sampai " + max + ".");
        }
    }

    /** Membaca bilangan desimal; Optional kosong jika format salah atau tidak terhingga. */
    public Optional<Double> bacaBilanganDesimal(String prompt) {
        return uraiDesimal(bacaTeks(prompt));
    }

    /**
     * Mengurai bilangan desimal karakter demi karakter: tanda opsional di awal, angka,
     * dan satu pemisah desimal (titik atau koma). Notasi lain seperti "1e3", "10d", "NaN",
     * atau "0x10" ditolak. Hasil tidak terhingga juga ditolak.
     */
    public static Optional<Double> uraiDesimal(String teks) {
        if (teks == null) {
            return Optional.empty();
        }
        String bersih = teks.trim().replace(',', '.');
        int awal = 0;
        if (!bersih.isEmpty() && (bersih.charAt(0) == '+' || bersih.charAt(0) == '-')) {
            awal = 1;
        }
        int jumlahAngka = 0;
        int jumlahTitik = 0;
        for (int i = awal; i < bersih.length(); i++) {
            char c = bersih.charAt(i);
            if (c >= '0' && c <= '9') {
                jumlahAngka++;
            } else if (c == '.') {
                jumlahTitik++;
            } else {
                return Optional.empty();
            }
        }
        if (jumlahAngka == 0 || jumlahTitik > 1) {
            return Optional.empty();
        }
        double nilai = Double.parseDouble(bersih);
        if (!Double.isFinite(nilai)) {
            return Optional.empty();
        }
        return Optional.of(nilai);
    }

    private static Optional<Integer> uraiBulat(String teks) {
        if (teks.isEmpty() || teks.length() > 9) {
            return Optional.empty();
        }
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            if (c < '0' || c > '9') {
                return Optional.empty();
            }
        }
        return Optional.of(Integer.parseInt(teks));
    }
}
