package id.ac.sigap.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Permintaan bantuan logistik. Menyimpan kode posko (bukan salinan objek
 * Posko).
 * Objek ini immutable. Pengecekan format dan keberadaan kode dilakukan Module 1
 * sebelum objek dibuat; di sini hanya nilai dasar yang dijaga.
 */
public final class PermintaanBantuan {

    private final long requestId;
    private final String kodePosko;
    private final double jumlahBantuanKg;
    private final LocalDateTime createdAt;

    public PermintaanBantuan(long requestId, String kodePosko,
            double jumlahBantuanKg, LocalDateTime createdAt) {
        if (requestId <= 0) {
            throw new IllegalArgumentException("ID permintaan harus bilangan positif.");
        }
        if (kodePosko == null || kodePosko.isBlank()) {
            throw new IllegalArgumentException("Kode posko pada permintaan tidak boleh kosong.");
        }
        if (!Double.isFinite(jumlahBantuanKg) || jumlahBantuanKg <= 0.0) {
            throw new IllegalArgumentException("Jumlah bantuan harus bilangan terhingga dan lebih dari nol.");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Waktu permintaan tidak boleh kosong.");
        }
        this.requestId = requestId;
        this.kodePosko = kodePosko;
        this.jumlahBantuanKg = jumlahBantuanKg;
        this.createdAt = createdAt;
    }

    public long getRequestId() {
        return requestId;
    }

    public String getKodePosko() {
        return kodePosko;
    }

    public double getJumlahBantuanKg() {
        return jumlahBantuanKg;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PermintaanBantuan)) {
            return false;
        }
        PermintaanBantuan permintaan = (PermintaanBantuan) other;
        return requestId == permintaan.requestId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(requestId);
    }

    @Override
    public String toString() {
        return "PermintaanBantuan{requestId=" + requestId + ", kodePosko='" + kodePosko
                + "', jumlahBantuanKg=" + jumlahBantuanKg + ", createdAt=" + createdAt + "}";
    }
}