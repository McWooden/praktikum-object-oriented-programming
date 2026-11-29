package isl2026;

/**
 * Checked exception tunggal untuk seluruh pelanggaran aturan bisnis domain ISL 2026.
 * Disederhanakan dari 4 kelas exception terpisah menjadi 1 kelas dengan enum Kode.
 */
public class IslException extends Exception {
    private static final long serialVersionUID = 1L;

    public enum Kode {
        KUOTA_PENUH,
        DUPLIKASI_ROMBEL,
        DATA_TIDAK_DITEMUKAN
    }

    private final Kode kode;
    private final String konteks;

    public IslException(Kode kode, String pesan, String konteks) {
        super(pesan);
        this.kode = kode;
        this.konteks = konteks;
    }

    public IslException(Kode kode, String pesan) {
        this(kode, pesan, "");
    }

    public Kode getKode() {
        return kode;
    }

    public String getKonteks() {
        return konteks;
    }
}
