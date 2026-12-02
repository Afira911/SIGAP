package id.ac.sigap.data;

import id.ac.sigap.model.Posko;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Satu-satunya sumber data master posko. BST dan Hash Table adalah indeks
 * turunan
 * yang harus dibangun ulang dari repository ini setelah stok berubah.
 */
public class PoskoRepository {

    private final ArrayList<Posko> daftarPosko = new ArrayList<>();

    /**
     * Menambah posko baru; kode duplikat atau null ditolak tanpa mengubah isi
     * repository.
     */
    public void tambah(Posko posko) {
        if (posko == null) {
            throw new IllegalArgumentException("Posko tidak boleh null.");
        }
        if (adaKode(posko.getKodePosko())) {
            throw new IllegalArgumentException("Kode posko sudah terdaftar: " + posko.getKodePosko());
        }
        daftarPosko.add(posko);
    }

    public Optional<Posko> cariByKode(String kodePosko) {
        if (kodePosko == null) {
            return Optional.empty();
        }
        for (Posko posko : daftarPosko) {
            if (posko.getKodePosko().equals(kodePosko)) {
                return Optional.of(posko);
            }
        }
        return Optional.empty();
    }

    public boolean adaKode(String kodePosko) {
        return cariByKode(kodePosko).isPresent();
    }

    /**
     * Tampilan baca-saja atas daftar master; urutan repository tidak boleh diubah
     * dari luar.
     */
    public List<Posko> getDaftarPosko() {
        return Collections.unmodifiableList(daftarPosko);
    }

    /**
     * Salinan daftar untuk sorting/searching tampilan. Elemennya tetap objek Posko
     * kanonik
     * yang sama, tetapi urutan salinan bebas diubah tanpa memengaruhi repository.
     */
    public List<Posko> salinDaftarPosko() {
        return new ArrayList<>(daftarPosko);
    }

    public int jumlahPosko() {
        return daftarPosko.size();
    }

    public boolean isEmpty() {
        return daftarPosko.isEmpty();
    }
}