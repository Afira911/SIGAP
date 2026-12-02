package id.ac.sigap.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.sigap.model.Posko;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class DataSeederTest {

    private static final Pattern POLA_KODE = Pattern.compile("PSK-[A-Z]{3}-[0-9]{3}");

    private static final Map<String, String> KODE_WILAYAH = Map.of(
            "Pangalengan", "PGL",
            "Ciwidey", "CWD",
            "Majalaya", "MJL",
            "Rancaekek", "RCK",
            "Lembang", "LMB");

    @Test
    void seedMemuatTepat15Posko() {
        assertEquals(15, DataSeeder.buatDaftarPosko().size());
    }

    @Test
    void kodePoskoUnikDanBerformatValid() {
        Set<String> kodeTerlihat = new HashSet<>();
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            String kode = posko.getKodePosko();
            assertEquals(Posko.PANJANG_KODE_POSKO, kode.length(), "Panjang kode salah: " + kode);
            assertTrue(POLA_KODE.matcher(kode).matches(), "Format kode salah: " + kode);
            assertTrue(kodeTerlihat.add(kode), "Kode duplikat: " + kode);
        }
        assertEquals(15, kodeTerlihat.size());
    }

    @Test
    void segmenWilayahKodeSesuaiKecamatan() {
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            String segmenWilayah = posko.getKodePosko().substring(4, 7);
            assertEquals(KODE_WILAYAH.get(posko.getKecamatan()), segmenWilayah,
                    "Segmen wilayah tidak sesuai kecamatan: " + posko.getKodePosko());
        }
    }

    @Test
    void kelimaKecamatanTerwakili() {
        Set<String> kecamatanSeed = new HashSet<>();
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            kecamatanSeed.add(posko.getKecamatan());
        }
        assertEquals(new HashSet<>(Posko.KECAMATAN_DIIZINKAN), kecamatanSeed);
        assertEquals(5, kecamatanSeed.size());
    }

    @Test
    void fieldWajibSeedValid() {
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            String kode = posko.getKodePosko();
            assertFalse(posko.getNamaLokasi().isBlank(), "Nama lokasi kosong: " + kode);
            assertTrue(Posko.KECAMATAN_DIIZINKAN.contains(posko.getKecamatan()), "Kecamatan tidak valid: " + kode);
            assertTrue(posko.getJumlahPengungsi() >= 0, "Pengungsi negatif: " + kode);
            assertTrue(Double.isFinite(posko.getStokLogistik()), "Stok tidak terhingga: " + kode);
            assertTrue(posko.getStokLogistik() >= 0.0, "Stok negatif: " + kode);
            assertTrue(Posko.STATUS_DIIZINKAN.contains(posko.getStatus()), "Status tidak valid: " + kode);
        }
    }

    @Test
    void seedDeterministik() {
        List<Posko> pertama = DataSeeder.buatDaftarPosko();
        List<Posko> kedua = DataSeeder.buatDaftarPosko();
        assertEquals(pertama.size(), kedua.size());
        for (int i = 0; i < pertama.size(); i++) {
            Posko a = pertama.get(i);
            Posko b = kedua.get(i);
            assertEquals(a.getKodePosko(), b.getKodePosko());
            assertEquals(a.getNamaLokasi(), b.getNamaLokasi());
            assertEquals(a.getKecamatan(), b.getKecamatan());
            assertEquals(a.getJumlahPengungsi(), b.getJumlahPengungsi());
            assertEquals(a.getStokLogistik(), b.getStokLogistik(), 0.0);
            assertEquals(a.getStatus(), b.getStatus());
        }
    }

    @Test
    void statusSeedKonsistenDenganRasio() {
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            String diharapkan = Posko.tentukanStatusAkhir(posko.getJumlahPengungsi(), posko.getStokLogistik());
            assertEquals(diharapkan, posko.getStatus(), "Status tidak konsisten: " + posko.getKodePosko());
        }
    }

    @Test
    void seedMemuatStokKritisDanAman() {
        boolean adaKritis = false;
        boolean adaAman = false;
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            if (Posko.STATUS_MENUNGGU_BANTUAN.equals(posko.getStatus())) {
                adaKritis = true;
            }
            if (Posko.STATUS_TERKENDALI.equals(posko.getStatus())) {
                adaAman = true;
            }
        }
        assertTrue(adaKritis, "Seed harus memuat posko berstatus Menunggu Bantuan");
        assertTrue(adaAman, "Seed harus memuat posko berstatus Terkendali");
    }

    @Test
    void seedMemuatKasusBatasRasio() {
        PoskoRepository repository = DataSeeder.buatRepositorySeed();

        Posko tepatDiBatas = repository.cariByKode("PSK-LMB-005").orElseThrow();
        assertEquals(tepatDiBatas.getJumlahPengungsi() * Posko.BATAS_RASIO_LOGISTIK,
                tepatDiBatas.getStokLogistik(), 0.0);
        assertEquals(Posko.STATUS_TERKENDALI, tepatDiBatas.getStatus());

        Posko sedikitDiBawah = repository.cariByKode("PSK-LMB-010").orElseThrow();
        assertTrue(sedikitDiBawah.getStokLogistik() < sedikitDiBawah.getJumlahPengungsi() * Posko.BATAS_RASIO_LOGISTIK);
        assertEquals(Posko.STATUS_MENUNGGU_BANTUAN, sedikitDiBawah.getStatus());
    }

    @Test
    void stokKembarTersediaUntukUjiTieBreakBst() {
        Set<Double> stokBerbeda = new HashSet<>();
        List<Posko> daftar = DataSeeder.buatDaftarPosko();
        for (Posko posko : daftar) {
            stokBerbeda.add(posko.getStokLogistik());
        }
        assertTrue(stokBerbeda.size() < daftar.size(), "Seed harus memuat minimal satu pasangan stok kembar");
    }

    @Test
    void stokMinimumSeedUnik() {
        double stokMinimum = Double.MAX_VALUE;
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            stokMinimum = Math.min(stokMinimum, posko.getStokLogistik());
        }
        int jumlahPoskoMinimum = 0;
        String kodeMinimum = null;
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            if (posko.getStokLogistik() == stokMinimum) {
                jumlahPoskoMinimum++;
                kodeMinimum = posko.getKodePosko();
            }
        }
        assertEquals(25.0, stokMinimum, 0.0);
        assertEquals(1, jumlahPoskoMinimum);
        assertEquals("PSK-CWD-012", kodeMinimum);
    }

    @Test
    void totalPengungsiSeedAdalah4560() {
        int total = 0;
        for (Posko posko : DataSeeder.buatDaftarPosko()) {
            total += posko.getJumlahPengungsi();
        }
        assertEquals(4560, total);
    }

    @Test
    void namaVertexAdalahEnamSesuaiPrd() {
        String[] nama = DataSeeder.getNamaVertex();
        assertEquals(6, nama.length);
        assertEquals("Posko Utama Bandung", nama[0]);
        assertEquals("Pangalengan", nama[1]);
        assertEquals("Ciwidey", nama[2]);
        assertEquals("Majalaya", nama[3]);
        assertEquals("Rancaekek", nama[4]);
        assertEquals("Lembang", nama[5]);
    }

    @Test
    void matriksBerukuran6x6() {
        double[][] matriks = DataSeeder.getMatriksJarak();
        assertEquals(DataSeeder.JUMLAH_VERTEX, matriks.length);
        for (double[] baris : matriks) {
            assertEquals(DataSeeder.JUMLAH_VERTEX, baris.length);
        }
    }

    @Test
    void diagonalMatriksNol() {
        double[][] matriks = DataSeeder.getMatriksJarak();
        for (int i = 0; i < matriks.length; i++) {
            assertEquals(0.0, matriks[i][i], 0.0, "Diagonal harus 0.0 pada indeks " + i);
        }
    }

    @Test
    void matriksSimetris() {
        double[][] matriks = DataSeeder.getMatriksJarak();
        for (int i = 0; i < matriks.length; i++) {
            for (int j = 0; j < matriks.length; j++) {
                assertEquals(matriks[i][j], matriks[j][i], 0.0,
                        "Matriks tidak simetris pada (" + i + "," + j + ")");
            }
        }
    }

    @Test
    void nilaiMatriksFiniteDanTidakNegatif() {
        for (double[] baris : DataSeeder.getMatriksJarak()) {
            for (double nilai : baris) {
                assertTrue(Double.isFinite(nilai));
                assertTrue(nilai >= 0.0);
            }
        }
    }

    @Test
    void adaJalurTerputusDiLuarDiagonal() {
        double[][] matriks = DataSeeder.getMatriksJarak();
        int jumlahTerputus = 0;
        for (int i = 0; i < matriks.length; i++) {
            for (int j = i + 1; j < matriks.length; j++) {
                if (matriks[i][j] == 0.0) {
                    jumlahTerputus++;
                }
            }
        }
        assertTrue(jumlahTerputus >= 1, "Seed harus memuat minimal satu jalur terputus");
    }

    @Test
    void grafSeedTerhubungDariVertexNol() {
        assertEquals(DataSeeder.JUMLAH_VERTEX, hitungVertexTerjangkau(DataSeeder.getMatriksJarak()));
    }

    @Test
    void salinanDataTidakMengubahSumber() {
        double[][] salinanMatriks = DataSeeder.getMatriksJarak();
        salinanMatriks[0][1] = 999.0;
        assertEquals(41.5, DataSeeder.getMatriksJarak()[0][1], 0.0);

        String[] salinanNama = DataSeeder.getNamaVertex();
        salinanNama[0] = "Diubah";
        assertEquals("Posko Utama Bandung", DataSeeder.getNamaVertex()[0]);
    }

    @Test
    void repositorySeedBerisi15PoskoDanBisaDicari() {
        PoskoRepository repository = DataSeeder.buatRepositorySeed();
        assertEquals(15, repository.jumlahPosko());

        Optional<Posko> ditemukan = repository.cariByKode("PSK-PGL-001");
        assertTrue(ditemukan.isPresent());
        assertEquals("Pangalengan", ditemukan.get().getKecamatan());
        assertFalse(repository.cariByKode("PSK-XXX-999").isPresent());
    }

    private static int hitungVertexTerjangkau(double[][] matriks) {
        int jumlahVertex = matriks.length;
        boolean[] dikunjungi = new boolean[jumlahVertex];
        int[] tumpukan = new int[jumlahVertex];
        int atas = 0;
        tumpukan[atas++] = 0;
        dikunjungi[0] = true;
        int terjangkau = 1;
        while (atas > 0) {
            int vertex = tumpukan[--atas];
            for (int tetangga = 0; tetangga < jumlahVertex; tetangga++) {
                if (matriks[vertex][tetangga] > 0.0 && !dikunjungi[tetangga]) {
                    dikunjungi[tetangga] = true;
                    terjangkau++;
                    tumpukan[atas++] = tetangga;
                }
            }
        }
        return terjangkau;
    }
}