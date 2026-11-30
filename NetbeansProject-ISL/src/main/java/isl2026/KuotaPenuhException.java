package isl2026;

/**
 * Checked exception saat kuota cabang lomba sudah habis atau tidak mencukupi.
 */
public class KuotaPenuhException extends IslException {
    private static final long serialVersionUID = 1L;

    private final String idLomba;
    private final String namaLomba;
    private final int sisaKuota;

    public KuotaPenuhException(String idLomba, String namaLomba, int sisaKuota) {
        super("Kuota lomba '" + namaLomba + "' (" + idLomba + ") sudah penuh! Sisa kuota: " + sisaKuota);
        this.idLomba = idLomba;
        this.namaLomba = namaLomba;
        this.sisaKuota = sisaKuota;
    }

    public KuotaPenuhException(String idLomba, String namaLomba, int sisaKuota, Throwable sebab) {
        super("Kuota lomba '" + namaLomba + "' (" + idLomba + ") sudah penuh! Sisa kuota: " + sisaKuota, sebab);
        this.idLomba = idLomba;
        this.namaLomba = namaLomba;
        this.sisaKuota = sisaKuota;
    }

    public String getIdLomba() {
        return idLomba;
    }

    public String getNamaLomba() {
        return namaLomba;
    }

    public int getSisaKuota() {
        return sisaKuota;
    }
}
