package id.ac.sigap.module4;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import id.ac.sigap.data.DataSeeder;
import id.ac.sigap.structures.ManualQueue;

public class PoskoGraph {

    public record Sisi(int dari, int ke, double jarakKm) {
    }

    public record MstResult(boolean lengkap, List<Sisi> sisi, double totalKm) {
    }

    private final int jumlahVertex;
    private final String[] labelVertex;
    private final double[][] matriksJarak;

    public PoskoGraph() {
        this(DataSeeder.getMatriksJarak(), DataSeeder.getNamaVertex());
    }

    PoskoGraph(double[][] matriks, String[] label) {
        if (matriks == null || label == null || label.length == 0 || matriks.length != label.length) {
            throw new IllegalArgumentException("Matriks dan label vertex tidak valid.");
        }
        int n = label.length;
        double[][] salinanMatriks = new double[n][n];
        for (int i = 0; i < n; i++) {
            if (label[i] == null || label[i].isBlank()) {
                throw new IllegalArgumentException("Label vertex tidak boleh kosong.");
            }
            if (matriks[i] == null || matriks[i].length != n) {
                throw new IllegalArgumentException("Matriks harus berbentuk persegi berukuran " + n + "x" + n + ".");
            }
            for (int j = 0; j < n; j++) {
                double bobot = matriks[i][j];
                if (!Double.isFinite(bobot) || bobot < 0.0) {
                    throw new IllegalArgumentException("Bobot jarak harus bilangan berhingga dan tidak negatif.");
                }
                salinanMatriks[i][j] = bobot;
            }
        }
        this.jumlahVertex = n;
        this.labelVertex = label.clone();
        this.matriksJarak = salinanMatriks;
    }

    public double[][] initMatriksPosko() {
        double[][] salinan = new double[jumlahVertex][jumlahVertex];
        for (int i = 0; i < jumlahVertex; i++) {
            salinan[i] = matriksJarak[i].clone();
        }
        return salinan;
    }

    public String getLabel(int indeks) {
        validasiIndeks(indeks);
        return labelVertex[indeks];
    }

    public Optional<List<Integer>> telusurJalurBFS(int asal, int tujuan) {
        validasiIndeks(asal);
        validasiIndeks(tujuan);

        if (asal == tujuan) {
            List<Integer> jalurTunggal = new ArrayList<>();
            jalurTunggal.add(asal);
            return Optional.of(jalurTunggal);
        }

        boolean[] dikunjungi = new boolean[jumlahVertex];
        int[] sebelumnya = new int[jumlahVertex];
        for (int i = 0; i < jumlahVertex; i++) {
            sebelumnya[i] = -1;
        }

        ManualQueue<Integer> antrean = new ManualQueue<>(DataSeeder.JUMLAH_VERTEX);
        dikunjungi[asal] = true;
        antrean.enqueue(asal);

        boolean ditemukan = false;
        while (!antrean.isEmpty()) {
            int sekarang = antrean.dequeue();
            if (sekarang == tujuan) {
                ditemukan = true;
                break;
            }
            for (int tetangga = 0; tetangga < jumlahVertex; tetangga++) {
                if (sekarang != tetangga && matriksJarak[sekarang][tetangga] > 0.0 && !dikunjungi[tetangga]) {
                    dikunjungi[tetangga] = true;
                    sebelumnya[tetangga] = sekarang;
                    antrean.enqueue(tetangga);
                }
            }
        }

        if (!ditemukan) {
            return Optional.empty();
        }

        List<Integer> jalur = new ArrayList<>();
        for (int simpul = tujuan; simpul != -1; simpul = sebelumnya[simpul]) {
            jalur.add(simpul);
        }
        Collections.reverse(jalur);
        return Optional.of(jalur);
    }

    public List<Integer> cekKoneksiDFS(int awal) {
        validasiIndeks(awal);
        boolean[] dikunjungi = new boolean[jumlahVertex];
        List<Integer> urutanKunjungan = new ArrayList<>();
        dfsRekursif(awal, dikunjungi, urutanKunjungan);
        return urutanKunjungan;
    }

    private void dfsRekursif(int sekarang, boolean[] dikunjungi, List<Integer> hasil) {
        dikunjungi[sekarang] = true;
        hasil.add(sekarang);
        for (int tetangga = 0; tetangga < jumlahVertex; tetangga++) {
            if (sekarang != tetangga && matriksJarak[sekarang][tetangga] > 0.0 && !dikunjungi[tetangga]) {
                dfsRekursif(tetangga, dikunjungi, hasil);
            }
        }
    }

    public List<Integer> cariTidakTerjangkau(int awal) {
        validasiIndeks(awal);
        boolean[] terjangkau = new boolean[jumlahVertex];
        List<Integer> dummy = new ArrayList<>();
        dfsRekursif(awal, terjangkau, dummy);

        List<Integer> tidakTerjangkau = new ArrayList<>();
        for (int i = 0; i < jumlahVertex; i++) {
            if (!terjangkau[i]) {
                tidakTerjangkau.add(i);
            }
        }
        return tidakTerjangkau;
    }

    public MstResult hitungRuteKonvoiMST(int mulai) {
        validasiIndeks(mulai);

        boolean[] diPohon = new boolean[jumlahVertex];
        List<Sisi> daftarSisi = new ArrayList<>();
        double totalJarak = 0.0;

        diPohon[mulai] = true;
        int jumlahSimpulTerhubung = 1;

        while (jumlahSimpulTerhubung < jumlahVertex) {
            int simpulAsalTerbaik = -1;
            int simpulTujuanTerbaik = -1;
            double bobotTerbaik = Double.POSITIVE_INFINITY;

            for (int u = 0; u < jumlahVertex; u++) {
                if (!diPohon[u]) {
                    continue;
                }
                for (int v = 0; v < jumlahVertex; v++) {
                    if (u != v && !diPohon[v] && matriksJarak[u][v] > 0.0) {
                        double bobot = matriksJarak[u][v];
                        if (bobot < bobotTerbaik) {
                            bobotTerbaik = bobot;
                            simpulAsalTerbaik = u;
                            simpulTujuanTerbaik = v;
                        }
                    }
                }
            }

            if (simpulTujuanTerbaik == -1) {
                break;
            }

            diPohon[simpulTujuanTerbaik] = true;
            daftarSisi.add(new Sisi(simpulAsalTerbaik, simpulTujuanTerbaik, bobotTerbaik));
            totalJarak += bobotTerbaik;
            jumlahSimpulTerhubung++;
        }

        boolean lengkap = (jumlahSimpulTerhubung == jumlahVertex);
        return new MstResult(lengkap, daftarSisi, totalJarak);
    }

    private void validasiIndeks(int indeks) {
        if (indeks < 0 || indeks >= jumlahVertex) {
            throw new IllegalArgumentException("Indeks vertex di luar rentang 0.." + (jumlahVertex - 1) + ": " + indeks);
        }
    }
}