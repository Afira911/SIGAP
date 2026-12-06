package id.ac.sigap.module2;

import id.ac.sigap.model.Posko;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modul 2: Quick Sort, Shell Sort, Binary Search, dan Linear Search untuk {@link Posko}.
 *
 * <p>Seluruh algoritma ditulis manual. Method sorting mengubah urutan list yang diberikan,
 * sehingga pemanggil wajib memberikan salinan (misalnya dari
 * {@code PoskoRepository.salinDaftarPosko()}), tidak pernah
 * {@code PoskoRepository.getDaftarPosko()}.
 */
public class SortSearchService {

    /**
     * Quick Sort: jumlahPengungsi menurun, tie-break kodePosko naik.
     * Mengurutkan elemen pada indeks {@code low..high} (inklusif) di dalam {@code list}.
     * Jika {@code low >= high} (list kosong atau satu elemen) tidak ada yang dilakukan.
     *
     * @throws IllegalArgumentException jika list null atau rentang berada di luar list
     */
    public void quickSortByPengungsi(List<Posko> list, int low, int high) {
        if (list == null) {
            throw new IllegalArgumentException("Daftar posko tidak boleh null.");
        }
        if (low >= high) {
            return;
        }
        if (low < 0 || high >= list.size()) {
            throw new IllegalArgumentException(
                    "Rentang indeks tidak valid: low=" + low + ", high=" + high
                            + ", ukuran=" + list.size() + ".");
        }
        // Rekursi hanya pada bagian yang lebih kecil, bagian yang lebih besar diulang
        // lewat loop agar kedalaman rekursi tetap kecil.
        while (low < high) {
            int pivot = partisi(list, low, high);
            if (pivot - low < high - pivot) {
                quickSortByPengungsi(list, low, pivot - 1);
                low = pivot + 1;
            } else {
                quickSortByPengungsi(list, pivot + 1, high);
                high = pivot - 1;
            }
        }
    }

    /**
     * Shell Sort: stokLogistik naik, tie-break kodePosko naik.
     * Mengurutkan seluruh list in-place (gap n/2, lalu dibagi dua tiap putaran).
     *
     * @throws IllegalArgumentException jika list null
     */
    public void shellSortByStok(List<Posko> list) {
        if (list == null) {
            throw new IllegalArgumentException("Daftar posko tidak boleh null.");
        }
        int n = list.size();
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                Posko sisip = list.get(i);
                int j = i;
                while (j >= gap && bandingkanStok(list.get(j - gap), sisip) > 0) {
                    list.set(j, list.get(j - gap));
                    j -= gap;
                }
                list.set(j, sisip);
            }
        }
    }

    /**
     * Binary Search kode posko persis. Prasyarat: list sudah terurut naik menurut
     * {@code kodePosko}. Method ini tidak mengurutkan. Pemanggil menyiapkan salinan terurut
     * dengan {@code salinan.sort(Comparator.comparing(Posko::getKodePosko))}.
     *
     * @return indeks posko pada list, atau -1 jika tidak ditemukan
     * @throws IllegalArgumentException jika list atau kode null
     */
    public int binarySearchByKode(List<Posko> sortedList, String kodePosko) {
        if (sortedList == null) {
            throw new IllegalArgumentException("Daftar posko tidak boleh null.");
        }
        if (kodePosko == null) {
            throw new IllegalArgumentException("Kode posko tidak boleh null.");
        }
        int kiri = 0;
        int kanan = sortedList.size() - 1;
        while (kiri <= kanan) {
            int tengah = kiri + (kanan - kiri) / 2;
            int hasil = sortedList.get(tengah).getKodePosko().compareTo(kodePosko);
            if (hasil == 0) {
                return tengah;
            } else if (hasil < 0) {
                kiri = tengah + 1;
            } else {
                kanan = tengah - 1;
            }
        }
        return -1;
    }

    /**
     * Linear Search substring pada {@code namaLokasi}, tidak peka huruf besar/kecil.
     * Mengembalikan semua posko yang cocok sesuai urutan list (list kosong jika tidak ada).
     * Kata kunci kosong cocok dengan semua posko; validasi input kosong dilakukan oleh CLI.
     *
     * @throws IllegalArgumentException jika list atau kata kunci null
     */
    public List<Posko> linearSearchByLokasi(List<Posko> list, String kataKunci) {
        if (list == null) {
            throw new IllegalArgumentException("Daftar posko tidak boleh null.");
        }
        if (kataKunci == null) {
            throw new IllegalArgumentException("Kata kunci tidak boleh null.");
        }
        String kunci = kataKunci.toLowerCase(Locale.ROOT);
        List<Posko> hasil = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Posko posko = list.get(i);
            if (posko.getNamaLokasi().toLowerCase(Locale.ROOT).contains(kunci)) {
                hasil.add(posko);
            }
        }
        return hasil;
    }

    // ---------- helper privat ----------

    /** Partisi Lomuto dengan pivot elemen tengah; mengembalikan indeks akhir pivot. */
    private int partisi(List<Posko> list, int low, int high) {
        tukar(list, low + (high - low) / 2, high);
        Posko pivot = list.get(high);
        int batas = low;
        for (int i = low; i < high; i++) {
            if (bandingkanPengungsi(list.get(i), pivot) < 0) {
                tukar(list, i, batas);
                batas++;
            }
        }
        tukar(list, batas, high);
        return batas;
    }

    private void tukar(List<Posko> list, int a, int b) {
        if (a == b) {
            return;
        }
        Posko sementara = list.get(a);
        list.set(a, list.get(b));
        list.set(b, sementara);
    }

    /** Negatif jika a harus berada sebelum b: pengungsi menurun, lalu kode naik. */
    private int bandingkanPengungsi(Posko a, Posko b) {
        int hasil = Integer.compare(b.getJumlahPengungsi(), a.getJumlahPengungsi());
        if (hasil != 0) {
            return hasil;
        }
        return a.getKodePosko().compareTo(b.getKodePosko());
    }

    /** Negatif jika a harus berada sebelum b: stok naik, lalu kode naik. */
    private int bandingkanStok(Posko a, Posko b) {
        int hasil = Double.compare(a.getStokLogistik(), b.getStokLogistik());
        if (hasil != 0) {
            return hasil;
        }
        return a.getKodePosko().compareTo(b.getKodePosko());
    }
}
