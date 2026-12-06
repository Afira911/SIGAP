package id.ac.sigap.module3;

import id.ac.sigap.data.PoskoRepository;
import id.ac.sigap.model.Posko;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Mengelola indeks turunan; repository tetap menjadi sumber kebenaran. */
public class IndexService {
    private final PoskoRepository repository;
    private final PoskoBST bst = new PoskoBST();
    private final PoskoHashTable hashTable = new PoskoHashTable();

    public IndexService(PoskoRepository repository) {
        this.repository = Objects.requireNonNull(repository);
        bangunUlang();
    }

    public void bangunUlang() {
        List<Posko> daftar = repository.getDaftarPosko();
        // Repository tidak memiliki operasi hapus dalam kontrak v1.
        // Cegah indeks parsial jika jumlah data melampaui kapasitas hash.
        if (daftar.size() > 23) {
            throw new IllegalStateException("Kapasitas Hash Table (23) terlampaui.");
        }
        bst.kosongkan();
        for (Posko posko : daftar) {
            upsertHash(posko);
            bst.insertBST(posko);
        }
    }

    public void perbarui(Posko posko) {
        Objects.requireNonNull(posko);
        // Jangan memasukkan objek salinan atau posko di luar repository.
        Posko kanonik = null;
        for (Posko data : repository.getDaftarPosko()) {
            if (data.getKodePosko().equals(posko.getKodePosko())) {
                kanonik = data;
                break;
            }
        }
        if (kanonik == null || kanonik != posko) {
            throw new IllegalArgumentException("Gunakan Posko asli dari repository.");
        }
        if (repository.getDaftarPosko().size() > 23) {
            throw new IllegalStateException("Kapasitas Hash Table (23) terlampaui.");
        }
        upsertHash(kanonik);
        bangunUlang();
    }

    private void upsertHash(Posko posko) {
        if (!hashTable.insertHash(posko)) {
            throw new IllegalStateException("Hash Table penuh.");
        }
    }

    public List<Posko> tampilInOrderBST() {
        return bst.tampilInOrderBST();
    }

    public Optional<Posko> cariPoskoStokMinimum() {
        return bst.cariPoskoStokMinimum();
    }

    public Optional<Posko> lacakPoskoHash(String kodePosko) {
        return hashTable.lacakPoskoHash(kodePosko);
    }
}
