package id.ac.sigap.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ConsoleInputTest {

    private final ByteArrayOutputStream keluaran = new ByteArrayOutputStream();

    private ConsoleInput buat(String isi) {
        return new ConsoleInput(
                new ByteArrayInputStream(isi.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(keluaran, true, StandardCharsets.UTF_8));
    }

    private String teksKeluaran() {
        return keluaran.toString(StandardCharsets.UTF_8);
    }

    @Test
    void bacaTeksMencetakPromptDanMemangkasSpasi() {
        ConsoleInput input = buat("  PSK-CWD-012  \n");

        assertEquals("PSK-CWD-012", input.bacaTeks("Kode: "));
        assertTrue(teksKeluaran().contains("Kode: "));
    }

    @Test
    void bacaTeksBarisKosongMengembalikanStringKosong() {
        assertEquals("", buat("\n").bacaTeks("> "));
    }

    @Test
    void bacaTeksMelemparExceptionSaatInputHabis() {
        ConsoleInput input = buat("");

        assertNotNull(assertThrows(ConsoleInput.InputBerakhirException.class, () -> input.bacaTeks("> ")));
    }

    @Test
    void bacaPilihanMengulangSampaiValid() {
        ConsoleInput input = buat("x\n9\n-1\n\n3.5\n3\n");

        assertEquals(3, input.bacaPilihan("Pilih: ", 0, 6));
        String hasil = teksKeluaran();
        assertTrue(hasil.contains("Pilihan tidak valid. Masukkan angka 0 sampai 6."));
    }

    @Test
    void bacaPilihanMenerimaBatasBawahDanAtas() {
        ConsoleInput input = buat("0\n6\n");

        assertEquals(0, input.bacaPilihan("Pilih: ", 0, 6));
        assertEquals(6, input.bacaPilihan("Pilih: ", 0, 6));
    }

    @Test
    void bacaPilihanMenolakAngkaSangatPanjang() {
        ConsoleInput input = buat("99999999999999999999\n2\n");

        assertEquals(2, input.bacaPilihan("Pilih: ", 0, 6));
        assertTrue(teksKeluaran().contains("Pilihan tidak valid"));
    }

    @Test
    void bacaPilihanMelemparExceptionSaatInputHabis() {
        ConsoleInput input = buat("x\n");

        assertNotNull(assertThrows(ConsoleInput.InputBerakhirException.class,
                () -> input.bacaPilihan("Pilih: ", 0, 6)));
    }

    @Test
    void uraiDesimalMenerimaFormatYangBenar() {
        assertEquals(Optional.of(10.0), ConsoleInput.uraiDesimal("10"));
        assertEquals(Optional.of(2.5), ConsoleInput.uraiDesimal("2.5"));
        assertEquals(Optional.of(2.5), ConsoleInput.uraiDesimal("2,5"));
        assertEquals(Optional.of(3.0), ConsoleInput.uraiDesimal("+3"));
        assertEquals(Optional.of(7.0), ConsoleInput.uraiDesimal(" 7 "));
        assertEquals(Optional.of(0.5), ConsoleInput.uraiDesimal(".5"));
        assertEquals(Optional.of(-5.0), ConsoleInput.uraiDesimal("-5"));
    }

    @Test
    void uraiDesimalMenolakFormatYangSalah() {
        String[] salah = {"", "   ", "abc", "10d", "10f", "1e3", "NaN", "Infinity", "-Infinity",
            "-", "+", ".", "1.2.3", "1,2,3", "0x10", "12abc", "1 000", "\u0661\u0662"};
        for (String teks : salah) {
            assertFalse(ConsoleInput.uraiDesimal(teks).isPresent(), "seharusnya ditolak: [" + teks + "]");
        }
        assertFalse(ConsoleInput.uraiDesimal(null).isPresent());
    }

    @Test
    void uraiDesimalMenolakNilaiTidakTerhingga() {
        String terlaluBesar = "1" + "0".repeat(400);

        assertFalse(ConsoleInput.uraiDesimal(terlaluBesar).isPresent());
    }

    @Test
    void bacaBilanganDesimalMembacaSatuBaris() {
        ConsoleInput input = buat("12,5\nabc\n");

        assertEquals(Optional.of(12.5), input.bacaBilanganDesimal("kg: "));
        assertFalse(input.bacaBilanganDesimal("kg: ").isPresent());
    }
}
