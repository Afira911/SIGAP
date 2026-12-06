package id.ac.sigap.module1;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Menyimpan daftar kecamatan unik memakai {@link LinkedHashSet}.
 * Urutan tampil mengikuti urutan pertama kali sebuah kecamatan didaftarkan.
 */
public class KecamatanRegistry {

    private final Set<String> wilayah;

    public KecamatanRegistry() {
        this.wilayah = new LinkedHashSet<>();
    }

    /**
     * Mendaftarkan kecamatan. Nilai yang sudah ada tidak ditambahkan lagi oleh Set.
     *
     * @param kecamatan nama kecamatan, tidak boleh null atau kosong
     * @throws IllegalArgumentException jika kecamatan null atau hanya berisi spasi
     */
    public void daftarkan(String kecamatan) {
        if (kecamatan == null || kecamatan.isBlank()) {
            throw new IllegalArgumentException("Nama kecamatan tidak boleh kosong.");
        }
        wilayah.add(kecamatan);
    }

    /**
     * Mengembalikan salinan read-only dari kecamatan unik, urut sesuai pendaftaran.
     * Perubahan pada hasil ini tidak memengaruhi isi registry.
     */
    public Set<String> getWilayahUnik() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(wilayah));
    }
}