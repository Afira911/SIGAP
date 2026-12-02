package id.ac.sigap.model;

import java.util.List;
import java.util.Objects;

/**
 * Data master satu posko. Kontrak atribut mengikuti PRD.md bagian 5.1.
 * Format karakter kode (PSK-WIL-NNN) divalidasi oleh KodePoskoValidator di Module 1;
 * kelas ini hanya menjaga panjang kode dan semua rentang nilai atribut.
 */
public class Posko {

    public static final int PANJANG_KODE_POSKO = 11;
    public static final double BATAS_RASIO_LOGISTIK = 0.5;

    public static final String STATUS_MENUNGGU_BANTUAN = "Menunggu Bantuan";
    public static final String STATUS_DALAM_PENYALURAN = "Dalam Penyaluran";
    public static final String STATUS_TERKENDALI = "Terkendali";

    public static final List<String> KECAMATAN_DIIZINKAN =
            List.of("Pangalengan", "Ciwidey", "Majalaya", "Rancaekek", "Lembang");

    public static final List<String> STATUS_DIIZINKAN =
            List.of(STATUS_MENUNGGU_BANTUAN, STATUS_DALAM_PENYALURAN, STATUS_TERKENDALI);

    private final String kodePosko;
    private String namaLokasi;
    private String kecamatan;
    private int jumlahPengungsi;
    private double stokLogistik;
    private String status;

    public Posko(String kodePosko, String namaLokasi, String kecamatan,
                 int jumlahPengungsi, double stokLogistik, String status) {
        this.kodePosko = validasiKodePosko(kodePosko);
        this.namaLokasi = validasiNamaLokasi(namaLokasi);
        this.kecamatan = validasiKecamatan(kecamatan);
        this.jumlahPengungsi = validasiJumlahPengungsi(jumlahPengungsi);
        this.stokLogistik = validasiStokLogistik(stokLogistik);
        this.status = validasiStatus(status);
    }

    /**
     * Aturan status akhir setelah pemrosesan bantuan:
     * stokLogistik >= jumlahPengungsi * 0.5 berarti Terkendali, selain itu Menunggu Bantuan.
     */
    public static String tentukanStatusAkhir(int jumlahPengungsi, double stokLogistik) {
        if (stokLogistik >= jumlahPengungsi * BATAS_RASIO_LOGISTIK) {
            return STATUS_TERKENDALI;
        }
        return STATUS_MENUNGGU_BANTUAN;
    }

    public void perbaruiStatusBerdasarkanRasio() {
        this.status = tentukanStatusAkhir(jumlahPengungsi, stokLogistik);
    }

    public String getKodePosko() {
        return kodePosko;
    }

    public String getNamaLokasi() {
        return namaLokasi;
    }

    public void setNamaLokasi(String namaLokasi) {
        this.namaLokasi = validasiNamaLokasi(namaLokasi);
    }

    public String getKecamatan() {
        return kecamatan;
    }

    public void setKecamatan(String kecamatan) {
        this.kecamatan = validasiKecamatan(kecamatan);
    }

    public int getJumlahPengungsi() {
        return jumlahPengungsi;
    }

    public void setJumlahPengungsi(int jumlahPengungsi) {
        this.jumlahPengungsi = validasiJumlahPengungsi(jumlahPengungsi);
    }

    public double getStokLogistik() {
        return stokLogistik;
    }

    public void setStokLogistik(double stokLogistik) {
        this.stokLogistik = validasiStokLogistik(stokLogistik);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = validasiStatus(status);
    }

    private static String validasiKodePosko(String kodePosko) {
        if (kodePosko == null || kodePosko.length() != PANJANG_KODE_POSKO) {
            throw new IllegalArgumentException(
                    "Kode posko harus tepat " + PANJANG_KODE_POSKO + " karakter.");
        }
        return kodePosko;
    }

    private static String validasiNamaLokasi(String namaLokasi) {
        if (namaLokasi == null || namaLokasi.isBlank()) {
            throw new IllegalArgumentException("Nama lokasi tidak boleh kosong.");
        }
        return namaLokasi.trim();
    }

    private static String validasiKecamatan(String kecamatan) {
        if (kecamatan == null || !KECAMATAN_DIIZINKAN.contains(kecamatan)) {
            throw new IllegalArgumentException("Kecamatan tidak dikenal: " + kecamatan);
        }
        return kecamatan;
    }

    private static int validasiJumlahPengungsi(int jumlahPengungsi) {
        if (jumlahPengungsi < 0) {
            throw new IllegalArgumentException("Jumlah pengungsi tidak boleh negatif.");
        }
        return jumlahPengungsi;
    }

    private static double validasiStokLogistik(double stokLogistik) {
        if (!Double.isFinite(stokLogistik) || stokLogistik < 0.0) {
            throw new IllegalArgumentException("Stok logistik harus bilangan terhingga dan tidak negatif.");
        }
        return stokLogistik;
    }

    private static String validasiStatus(String status) {
        if (status == null || !STATUS_DIIZINKAN.contains(status)) {
            throw new IllegalArgumentException("Status tidak dikenal: " + status);
        }
        return status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Posko)) {
            return false;
        }
        Posko posko = (Posko) other;
        return kodePosko.equals(posko.kodePosko);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodePosko);
    }

    @Override
    public String toString() {
        return "Posko{kodePosko='" + kodePosko + "', namaLokasi='" + namaLokasi
                + "', kecamatan='" + kecamatan + "', jumlahPengungsi=" + jumlahPengungsi
                + ", stokLogistik=" + stokLogistik + ", status='" + status + "'}";
    }
}