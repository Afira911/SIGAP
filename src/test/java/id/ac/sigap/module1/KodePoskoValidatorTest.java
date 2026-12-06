package id.ac.sigap.module1;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KodePoskoValidatorTest {

    @Test
    void kodeSeedAcuanDinyatakanValid() {
        String[] kodeValid = {
                "PSK-PGL-001", "PSK-CWD-002", "PSK-MJL-003", "PSK-LMB-005",
                "PSK-LMB-010", "PSK-CWD-012", "PSK-RCK-014"
        };
        for (String kode : kodeValid) {
            assertTrue(KodePoskoValidator.validasiKodePosko(kode), kode);
        }
    }

    @Test
    void batasHurufDanAngkaDiterima() {
        assertTrue(KodePoskoValidator.validasiKodePosko("PSK-AAA-000"));
        assertTrue(KodePoskoValidator.validasiKodePosko("PSK-ZZZ-999"));
    }

    @Test
    void nullDanKosongDitolak() {
        assertFalse(KodePoskoValidator.validasiKodePosko(null));
        assertFalse(KodePoskoValidator.validasiKodePosko(""));
        assertFalse(KodePoskoValidator.validasiKodePosko("           "));
    }

    @Test
    void panjangSelainSebelasDitolak() {
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-01"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-0123"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-012 "));
        assertFalse(KodePoskoValidator.validasiKodePosko(" PSK-CWD-012"));
    }

    @Test
    void prefixSalahDitolak() {
        assertFalse(KodePoskoValidator.validasiKodePosko("XSK-CWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PXK-CWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSX-CWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("psk-CWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("Psk-CWD-012"));
    }

    @Test
    void pemisahSalahDitolak() {
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK_CWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD_012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK CWD 012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSKXCWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWDX012"));
        // en dash (U+2013) bukan tanda hubung ASCII
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK\u2013CWD-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD\u2013012"));
    }

    @Test
    void kodeWilayahHarusHurufKapital() {
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-cwd-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-Cwd-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWd-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CW1-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-123-012"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CW -012"));
    }

    @Test
    void nomorUrutHarusAngka() {
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-0A2"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-A12"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-01B"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-0.2"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD--12"));
    }

    @Test
    void karakterUnicodeNonAsciiDitolak() {
        // angka Arab-Indic dan huruf fullwidth lolos Character.isDigit/isLetter, tetapi
        // bukan ASCII
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-CWD-\u0660\u0661\u0662"));
        assertFalse(KodePoskoValidator.validasiKodePosko("PSK-\uFF23WD-012"));
    }
}