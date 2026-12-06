package id.ac.sigap.module1;

/**
 * Validasi format kode posko {@code PSK-WIL-NNN} karakter demi karakter,
 * tanpa regex dan tanpa Character.isLetter/isDigit (yang menerima karakter
 * Unicode non-ASCII).
 *
 * <p>
 * Kelas ini hanya memeriksa format. Pemeriksaan keberadaan kode di repository
 * dilakukan oleh AntreanService.
 * </p>
 */
public final class KodePoskoValidator {

    private static final int PANJANG_KODE = 11;

    private KodePoskoValidator() {
    }

    /**
     * Memeriksa apakah kode posko berformat PSK-WIL-NNN.
     * <ul>
     * <li>panjang tepat 11</li>
     * <li>indeks 0-2: P, S, K</li>
     * <li>indeks 3 dan 7: tanda hubung ASCII '-'</li>
     * <li>indeks 4-6: huruf kapital A-Z</li>
     * <li>indeks 8-10: angka 0-9</li>
     * </ul>
     *
     * @param kodePosko kode yang diperiksa; boleh null
     * @return true jika seluruh aturan terpenuhi, false jika tidak (termasuk null)
     */
    public static boolean validasiKodePosko(String kodePosko) {
        if (kodePosko == null || kodePosko.length() != PANJANG_KODE) {
            return false;
        }

        if (kodePosko.charAt(0) != 'P'
                || kodePosko.charAt(1) != 'S'
                || kodePosko.charAt(2) != 'K') {
            return false;
        }

        if (kodePosko.charAt(3) != '-' || kodePosko.charAt(7) != '-') {
            return false;
        }

        for (int i = 4; i <= 6; i++) {
            if (!isHurufKapital(kodePosko.charAt(i))) {
                return false;
            }
        }

        for (int i = 8; i <= 10; i++) {
            if (!isAngka(kodePosko.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    private static boolean isHurufKapital(char c) {
        return c >= 'A' && c <= 'Z';
    }

    private static boolean isAngka(char c) {
        return c >= '0' && c <= '9';
    }
}
