package id.ac.sigap.module3;

import id.ac.sigap.model.Posko;
import java.util.Objects;
import java.util.Optional;

/** Hash table berkapasitas tetap dengan linear probing, tanpa penghapusan. */
public class PoskoHashTable {
    private static final int SIZE = 23;
    private final Posko[] tabel = new Posko[SIZE];

    private int hash(String kodePosko) {
        int jumlah = 0;
        for (int i = 0; i < kodePosko.length(); i++) {
            jumlah = (jumlah + kodePosko.charAt(i)) % SIZE;
        }
        return jumlah;
    }

    public boolean insertHash(Posko posko) {
        Objects.requireNonNull(posko);
        String kode = posko.getKodePosko();
        int awal = hash(kode);
        // Maksimal SIZE percobaan: tidak ada loop tanpa akhir.
        for (int i = 0; i < SIZE; i++) {
            int index = (awal + i) % SIZE;
            Posko isi = tabel[index];
            if (isi == null || isi.getKodePosko().equals(kode)) {
                tabel[index] = posko;
                return true;
            }
        }
        return false;
    }

    public Optional<Posko> lacakPoskoHash(String kodePosko) {
        if (kodePosko == null) {
            return Optional.empty();
        }
        int awal = hash(kodePosko);
        for (int i = 0; i < SIZE; i++) {
            int index = (awal + i) % SIZE;
            Posko isi = tabel[index];
            if (isi == null) {
                return Optional.empty();
            }
            if (isi.getKodePosko().equals(kodePosko)) {
                return Optional.of(isi);
            }
        }
        return Optional.empty();
    }
}
