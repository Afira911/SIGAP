package id.ac.sigap.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.model.PermintaanBantuan;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class DisplayFormatterTest {

    private static final String[] LABEL = {"A", "B", "C", "D", "E", "F"};

    @Test
    void bannerMemuatNamaLengkapAplikasi() {
        assertTrue(DisplayFormatter.banner().contains("SISTEM INFORMASI GRAF & ALOKASI POSKO (SIGAP)"));
    }

    @Test
    void menuUtamaMemuatEnamPilihanDanKeluar() {
        String menu = DisplayFormatter.menuUtama();

        assertTrue(menu.contains("1. Input Permintaan Bantuan"));
        assertTrue(menu.contains("2. Proses Antrean Bantuan / Undo Input Terakhir"));
        assertTrue(menu.contains("3. Urutkan Prioritas Pengungsi & Cari Data Posko"));
        assertTrue(menu.contains("4. Cek Posko Stok Kritis (BST) & Lacak Instan (Hash)"));
        assertTrue(menu.contains("5. Cek Akses Jalur & Jaringan Distribusi (Graph)"));
        assertTrue(menu.contains("6. Uji Performa Algoritma (Benchmark 500 Data)"));
        assertTrue(menu.contains("0. Keluar"));
    }

    @Test
    void submenuMemuatPilihanKembali() {
        assertTrue(DisplayFormatter.menuAntrean().contains("0. Kembali"));
        assertTrue(DisplayFormatter.menuUrutCari().contains("0. Kembali"));
        assertTrue(DisplayFormatter.menuIndeks().contains("0. Kembali"));
        assertTrue(DisplayFormatter.menuGraph().contains("0. Kembali"));
        assertTrue(DisplayFormatter.menuUrutCari().contains("6. Tampilkan kecamatan unik"));
        assertTrue(DisplayFormatter.menuGraph().contains("4. Tampilkan matriks adjacency"));
    }

    @Test
    void formatKgSatuDesimal() {
        assertEquals("25.0 kg", DisplayFormatter.formatKg(25.0));
        assertEquals("0.5 kg", DisplayFormatter.formatKg(0.5));
        assertEquals("114.8 kg", DisplayFormatter.formatKg(114.75));
    }

    @Test
    void tabelPoskoMemuatHeaderDanLimaBelasBaris() {
        String tabel = DisplayFormatter.formatTabelPosko(DataSeeder.buatDaftarPosko());
        String[] baris = tabel.split("\n");

        assertEquals(17, baris.length); // header + garis + 15 posko
        assertTrue(baris[0].contains("Kode"));
        assertTrue(baris[0].contains("Pengungsi"));
        assertTrue(tabel.contains("PSK-CWD-012"));
        assertTrue(tabel.contains("Tenda Darurat Rawabogo"));
        assertTrue(tabel.contains("Menunggu Bantuan"));
        assertTrue(tabel.contains("Terkendali"));
    }

    @Test
    void tabelPoskoTidakMemilikiSpasiBerlebihDiUjungBaris() {
        for (String baris : DisplayFormatter.formatTabelPosko(DataSeeder.buatDaftarPosko()).split("\n")) {
            assertEquals(baris.stripTrailing(), baris);
        }
    }

    @Test
    void tabelPoskoKosongAtauNullMenampilkanPesan() {
        assertEquals("(Tidak ada data posko)", DisplayFormatter.formatTabelPosko(Collections.emptyList()));
        assertEquals("(Tidak ada data posko)", DisplayFormatter.formatTabelPosko(null));
    }

    @Test
    void formatPermintaanMemuatIdKodeDanJumlah() {
        PermintaanBantuan p = new PermintaanBantuan(7L, "PSK-LMB-005", 12.5, LocalDateTime.of(2026, 12, 6, 10, 30));

        String teks = DisplayFormatter.formatPermintaan(p);

        assertTrue(teks.contains("#7"));
        assertTrue(teks.contains("PSK-LMB-005"));
        assertTrue(teks.contains("12.5 kg"));
        assertTrue(teks.contains("2026-12-06 10:30"));
    }

    @Test
    void daftarPendingBernomorDanKosongBerpesan() {
        PermintaanBantuan a = new PermintaanBantuan(1L, "PSK-CWD-012", 10.0, LocalDateTime.of(2026, 12, 6, 10, 0));
        PermintaanBantuan b = new PermintaanBantuan(2L, "PSK-LMB-005", 20.0, LocalDateTime.of(2026, 12, 6, 10, 1));

        String[] baris = DisplayFormatter.formatDaftarPending(List.of(a, b)).split("\n");

        assertEquals(2, baris.length);
        assertTrue(baris[0].startsWith("1. #1"));
        assertTrue(baris[1].startsWith("2. #2"));
        assertEquals("(Tidak ada permintaan pending)", DisplayFormatter.formatDaftarPending(Collections.emptyList()));
        assertEquals("(Tidak ada permintaan pending)", DisplayFormatter.formatDaftarPending(null));
    }

    @Test
    void formatJalurMenyusunLabelDenganPanah() {
        assertEquals("B -> A -> F", DisplayFormatter.formatJalur(List.of(1, 0, 5), LABEL));
        assertEquals("C", DisplayFormatter.formatJalur(List.of(2), LABEL));
    }

    @Test
    void formatMatriksMemakaiStripUntukTanpaJalurLangsung() {
        String teks = DisplayFormatter.formatMatriks(DataSeeder.getMatriksJarak(), DataSeeder.getNamaVertex());

        assertTrue(teks.contains("[0] Posko Utama Bandung"));
        assertTrue(teks.contains("[5] Lembang"));
        assertTrue(teks.contains("41.5"));
        assertTrue(teks.contains("0.0"));
        assertTrue(teks.contains("-"));
        assertEquals(6 + 1 + 1 + 6, teks.split("\n").length); // legenda, kosong, header kolom, 6 baris
    }
}
