package model.lomba;

import exception.IslException;

import java.util.Objects;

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
            throw new IllegalArgumentException("Kuota tidak boleh negatif!");
        }
        this.idLomba = idLomba.trim().toUpperCase();
        this.namaLomba = namaLomba;
        this.biaya = biaya;
        this.kuota = kuota;
    }

    public String getIdLomba() { return idLomba; }
    public String getNamaLomba() { return namaLomba; }
    public int getBiaya() { return biaya; }
    public int getKuota() { return kuota; }

    public void setKuota(int kuota) {
        if (kuota < 0) {
            throw new IllegalArgumentException("Kuota tidak boleh negatif!");
        }
        this.kuota = kuota;
    }

    /**
     * Mengurangi kuota cabang lomba sebesar 1 apabila kuota masih tersedia.
     *
     * @throws IslException jika sisa kuota sudah 0 atau kurang
     */
    public void kurangiKuota() throws IslException {
        if (this.kuota <= 0) {
            throw new IslException("Kuota lomba '" + namaLomba + "' (" + idLomba + ") sudah penuh (sisa: " + kuota + ").");
        }
        this.kuota--;
    }

    /**
     * Memulihkan kuota cabang lomba sebesar 1 saat terjadi rollback transaksi gagal.
     */
    public void pulihkanKuota() {
        this.kuota++;
    }

    public void displayInfo() {
        IO.print(String.format("[%s] %-32s | Tarif: Rp%,d | Sisa Kuota: %d%n",
                idLomba, namaLomba, biaya, kuota));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CabangLomba)) return false;
        CabangLomba other = (CabangLomba) o;
        return Objects.equals(idLomba, other.idLomba);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idLomba);
    }
}
