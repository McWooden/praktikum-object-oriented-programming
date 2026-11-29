package isl2026;

import java.util.Objects;

/**
 * Entitas cabang lomba resmi ISL 2026 dengan validasi kuota dan kontrak equals/hashCode.
 */
public class CabangLomba {
    private final String idLomba;
    private final String namaLomba;
    private final int biaya;
    private int kuota;

    public CabangLomba(String idLomba, String namaLomba, int biaya, int kuota) {
        if (idLomba == null || idLomba.isBlank()) {
            throw new IllegalArgumentException("ID lomba tidak boleh kosong!");
        }
        if (namaLomba == null || namaLomba.isBlank()) {
            throw new IllegalArgumentException("Nama lomba tidak boleh kosong!");
        }
        if (biaya < 0) {
            throw new IllegalArgumentException("Biaya lomba tidak boleh negatif!");
        }
        if (kuota < 0) {
            throw new IllegalArgumentException("Kuota lomba tidak boleh negatif!");
        }
        this.idLomba = idLomba.trim().toUpperCase();
        this.namaLomba = namaLomba.trim();
        this.biaya = biaya;
        this.kuota = kuota;
    }

    public void kurangiKuota() throws IslException {
        if (this.kuota <= 0) {
            throw new IslException(
                    IslException.Kode.KUOTA_PENUH,
                    "Kuota lomba '" + namaLomba + "' (" + idLomba + ") sudah penuh! Sisa kuota: " + kuota,
                    idLomba
            );
        }
        this.kuota--;
    }

    public void pulihkanKuota() {
        this.kuota++;
    }

    public String getIdLomba() {
        return idLomba;
    }

    public String getNamaLomba() {
        return namaLomba;
    }

    public int getBiaya() {
        return biaya;
    }

    public int getKuota() {
        return kuota;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CabangLomba)) return false;
        CabangLomba other = (CabangLomba) o;
        return idLomba.equalsIgnoreCase(other.idLomba);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idLomba.toUpperCase());
    }
}
