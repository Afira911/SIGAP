package id.ac.sigap.util;

import id.ac.sigap.model.PermintaanBantuan;
import id.ac.sigap.model.Posko;
import java.util.List;
import java.util.Locale;

/**
 * Pemformat teks tampilan CLI. Semua method mengembalikan String tanpa mencetak,
 * sehingga mudah diuji. Teks sengaja memakai karakter ASCII agar tampil benar
 * di konsol Windows.
 */
public final class DisplayFormatter {

    private static final String GARIS = "=".repeat(62);

    private DisplayFormatter() {
    }

    public static String banner() {
        return String.join("\n",
                GARIS,
                " SISTEM INFORMASI GRAF & ALOKASI POSKO (SIGAP)",
                " Simulasi pengelolaan posko bencana. Seluruh data adalah data simulasi.",
                GARIS);
    }

    public static String menuUtama() {
        return String.join("\n",
                "=== SISTEM INFORMASI GRAF & ALOKASI POSKO (SIGAP) ===",
                "1. Input Permintaan Bantuan",
                "2. Proses Antrean Bantuan / Undo Input Terakhir",
                "3. Urutkan Prioritas Pengungsi & Cari Data Posko",
                "4. Cek Posko Stok Kritis (BST) & Lacak Instan (Hash)",
                "5. Cek Akses Jalur & Jaringan Distribusi (Graph)",
                "6. Uji Performa Algoritma (Benchmark 500 Data)",
                "0. Keluar");
    }

    public static String menuAntrean() {
        return String.join("\n",
                "--- Proses Antrean / Undo ---",
                "1. Proses antrean terdepan",
                "2. Undo input terakhir",
                "3. Lihat antrean pending",
                "0. Kembali");
    }

    public static String menuUrutCari() {
        return String.join("\n",
                "--- Urutkan & Cari Data Posko ---",
                "1. Quick Sort prioritas pengungsi",
                "2. Shell Sort stok logistik",
                "3. Binary Search kode posko",
                "4. Linear Search nama lokasi",
                "5. Hitung total pengungsi (rekursif)",
                "6. Tampilkan kecamatan unik",
                "0. Kembali");
    }

    public static String menuIndeks() {
        return String.join("\n",
                "--- Stok Kritis (BST) & Lacak Instan (Hash) ---",
                "1. Tampilkan BST in-order",
                "2. Tampilkan posko stok minimum",
                "3. Cari posko via Hash Table",
                "0. Kembali");
    }

    public static String menuGraph() {
        return String.join("\n",
                "--- Jalur & Jaringan Distribusi (Graph) ---",
                "1. BFS: jalur dengan hop minimum",
                "2. DFS: cek konektivitas",
                "3. Prim: hitung MST",
                "4. Tampilkan matriks adjacency",
                "0. Kembali");
    }

    /** Contoh: "25.0 kg". */
    public static String formatKg(double nilai) {
        return String.format(Locale.ROOT, "%.1f kg", nilai);
    }

    public static String formatTabelPosko(List<Posko> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return "(Tidak ada data posko)";
        }
        String[] judul = {"Kode", "Nama Lokasi", "Kecamatan", "Pengungsi", "Stok (kg)", "Status"};
        int[] lebar = new int[judul.length];
        for (int i = 0; i < judul.length; i++) {
            lebar[i] = judul[i].length();
        }
        String[][] baris = new String[daftar.size()][];
        for (int r = 0; r < daftar.size(); r++) {
            Posko p = daftar.get(r);
            baris[r] = new String[] {
                p.getKodePosko(),
                p.getNamaLokasi(),
                p.getKecamatan(),
                String.valueOf(p.getJumlahPengungsi()),
                String.format(Locale.ROOT, "%.1f", p.getStokLogistik()),
                p.getStatus()
            };
            for (int c = 0; c < judul.length; c++) {
                lebar[c] = Math.max(lebar[c], baris[r][c].length());
            }
        }

        StringBuilder hasil = new StringBuilder();
        hasil.append(susunBaris(judul, lebar)).append('\n');
        hasil.append(susunGaris(lebar));
        for (String[] isi : baris) {
            hasil.append('\n').append(susunBaris(isi, lebar));
        }
        return hasil.toString();
    }

    public static String formatPermintaan(PermintaanBantuan permintaan) {
        return "#" + permintaan.getRequestId()
                + " | " + permintaan.getKodePosko()
                + " | " + formatKg(permintaan.getJumlahBantuanKg())
                + " | " + permintaan.getCreatedAt().toString().replace('T', ' ');
    }

    public static String formatDaftarPending(List<PermintaanBantuan> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return "(Tidak ada permintaan pending)";
        }
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < daftar.size(); i++) {
            if (i > 0) {
                hasil.append('\n');
            }
            hasil.append(i + 1).append(". ").append(formatPermintaan(daftar.get(i)));
        }
        return hasil.toString();
    }

    /** Contoh: "Pangalengan -> Posko Utama Bandung -> Lembang". */
    public static String formatJalur(List<Integer> jalur, String[] label) {
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < jalur.size(); i++) {
            if (i > 0) {
                hasil.append(" -> ");
            }
            hasil.append(label[jalur.get(i)]);
        }
        return hasil.toString();
    }

    /** Matriks adjacency: "-" berarti tidak ada jalur langsung. */
    public static String formatMatriks(double[][] matriks, String[] label) {
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < matriks.length; i++) {
            hasil.append('[').append(i).append("] ").append(label[i]).append('\n');
        }
        hasil.append('\n').append("      ");
        for (int j = 0; j < matriks.length; j++) {
            hasil.append(String.format(Locale.ROOT, "%7s", "[" + j + "]"));
        }
        for (int i = 0; i < matriks.length; i++) {
            hasil.append('\n').append(String.format(Locale.ROOT, "%-6s", "[" + i + "]"));
            for (int j = 0; j < matriks.length; j++) {
                String sel;
                if (i == j) {
                    sel = "0.0";
                } else if (matriks[i][j] > 0.0) {
                    sel = String.format(Locale.ROOT, "%.1f", matriks[i][j]);
                } else {
                    sel = "-";
                }
                hasil.append(String.format(Locale.ROOT, "%7s", sel));
            }
        }
        return hasil.toString();
    }

    private static String susunBaris(String[] sel, int[] lebar) {
        StringBuilder hasil = new StringBuilder();
        for (int c = 0; c < sel.length; c++) {
            if (c > 0) {
                hasil.append(" | ");
            }
            boolean rataKanan = c == 3 || c == 4;
            boolean kolomTerakhir = c == sel.length - 1;
            if (rataKanan) {
                hasil.append(tambahKiri(sel[c], lebar[c]));
            } else if (kolomTerakhir) {
                hasil.append(sel[c]);
            } else {
                hasil.append(tambahKanan(sel[c], lebar[c]));
            }
        }
        return hasil.toString();
    }

    private static String susunGaris(int[] lebar) {
        StringBuilder hasil = new StringBuilder();
        for (int c = 0; c < lebar.length; c++) {
            if (c > 0) {
                hasil.append("-+-");
            }
            hasil.append("-".repeat(lebar[c]));
        }
        return hasil.toString();
    }

    private static String tambahKanan(String teks, int lebar) {
        return teks + " ".repeat(lebar - teks.length());
    }

    private static String tambahKiri(String teks, int lebar) {
        return " ".repeat(lebar - teks.length()) + teks;
    }
}
