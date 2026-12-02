package id.ac.sigap.data;

import java.util.ArrayList;
import java.util.List;

import id.ac.sigap.model.Posko;

/**
 * Satu-satunya sumber data seed deterministik: 15 posko dan graph 6 vertex.
 * Seluruh nilai adalah data simulasi, bukan data operasional kebencanaan atau
 * jarak jalan terverifikasi.
 */
public final class DataSeeder {

    public static final int JUMLAH_VERTEX = 6;

    private static final String[] NAMA_VERTEX = {
            "Posko Utama Bandung",
            "Pangalengan",
            "Ciwidey",
            "Majalaya",
            "Rancaekek",
            "Lembang"
    };

    // Matriks jarak simetris (estimasi simulasi, km). 0.0 di luar diagonal = tidak
    // ada jalur langsung.
    // Urutan baris/kolom: 0 Utama, 1 Pangalengan, 2 Ciwidey, 3 Majalaya, 4
    // Rancaekek, 5 Lembang.
    private static final double[][] MATRIKS_JARAK = {
            { 0.0, 41.5, 37.0, 27.5, 17.0, 16.5 },
            { 41.5, 0.0, 29.0, 0.0, 0.0, 0.0 },
            { 37.0, 29.0, 0.0, 0.0, 0.0, 0.0 },
            { 27.5, 0.0, 0.0, 0.0, 14.5, 0.0 },
            { 17.0, 0.0, 0.0, 14.5, 0.0, 31.0 },
            { 16.5, 0.0, 0.0, 0.0, 31.0, 0.0 }
    };

    private DataSeeder() {
    }

    /**
     * Membuat daftar baru berisi 15 posko seed; status awal diturunkan dari aturan
     * rasio 0,5 kg per jiwa.
     */
    public static List<Posko> buatDaftarPosko() {
        List<Posko> daftar = new ArrayList<>();
        daftar.add(buatPosko("PSK-PGL-001", "Balai Desa Margamukti", "Pangalengan", 320, 95.0));
        daftar.add(buatPosko("PSK-CWD-002", "Balai Desa Panundaan", "Ciwidey", 210, 180.5));
        daftar.add(buatPosko("PSK-MJL-003", "Gedung Serbaguna Padamulya", "Majalaya", 540, 120.0));
        daftar.add(buatPosko("PSK-RCK-004", "Balai Desa Sukamanah", "Rancaekek", 275, 310.0));
        daftar.add(buatPosko("PSK-LMB-005", "Aula Desa Cibodas", "Lembang", 150, 75.0));
        daftar.add(buatPosko("PSK-PGL-006", "GOR Warnasari", "Pangalengan", 410, 60.0));
        daftar.add(buatPosko("PSK-CWD-007", "SDN Lebakmuncang", "Ciwidey", 180, 220.0));
        daftar.add(buatPosko("PSK-MJL-008", "Masjid Jami Biru", "Majalaya", 360, 45.5));
        daftar.add(buatPosko("PSK-RCK-009", "Aula SMPN Jelegong", "Rancaekek", 480, 250.0));
        daftar.add(buatPosko("PSK-LMB-010", "Balai Desa Gudangkahuripan", "Lembang", 230, 114.5));
        daftar.add(buatPosko("PSK-PGL-011", "Pos Pelayanan Pulosari", "Pangalengan", 95, 140.0));
        daftar.add(buatPosko("PSK-CWD-012", "Tenda Darurat Rawabogo", "Ciwidey", 300, 25.0));
        daftar.add(buatPosko("PSK-MJL-013", "Lapangan Majasetra", "Majalaya", 620, 200.0));
        daftar.add(buatPosko("PSK-RCK-014", "Balai Desa Bojongloa", "Rancaekek", 140, 120.0));
        daftar.add(buatPosko("PSK-LMB-015", "Pos Pengungsian Wangunharja", "Lembang", 250, 130.0));
        return daftar;
    }

    /** Membuat repository baru yang sudah terisi seluruh posko seed. */
    public static PoskoRepository buatRepositorySeed() {
        PoskoRepository repository = new PoskoRepository();
        for (Posko posko : buatDaftarPosko()) {
            repository.tambah(posko);
        }
        return repository;
    }

    /** Salinan nama vertex; mengubah hasilnya tidak memengaruhi data seed. */
    public static String[] getNamaVertex() {
        return NAMA_VERTEX.clone();
    }

    /**
     * Salinan dalam (deep copy) matriks 6x6; mengubah hasilnya tidak memengaruhi
     * data seed.
     */
    public static double[][] getMatriksJarak() {
        double[][] salinan = new double[JUMLAH_VERTEX][];
        for (int baris = 0; baris < JUMLAH_VERTEX; baris++) {
            salinan[baris] = MATRIKS_JARAK[baris].clone();
        }
        return salinan;
    }

    private static Posko buatPosko(String kodePosko, String namaLokasi, String kecamatan,
            int jumlahPengungsi, double stokLogistik) {
        String status = Posko.tentukanStatusAkhir(jumlahPengungsi, stokLogistik);
        return new Posko(kodePosko, namaLokasi, kecamatan, jumlahPengungsi, stokLogistik, status);
    }
}