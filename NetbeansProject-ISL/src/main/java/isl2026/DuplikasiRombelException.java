package isl2026;

/**
 * Checked exception saat satu rombel mencoba mendaftar lebih dari satu kali pada cabang lomba yang sama.
 */
public class DuplikasiRombelException extends IslException {
    private static final long serialVersionUID = 1L;

    private final String namaRombel;
    private final String namaLomba;

    public DuplikasiRombelException(String namaRombel, String namaLomba) {
        super("Rombel " + namaRombel + " sudah terdaftar pada lomba " + namaLomba + "!");
        this.namaRombel = namaRombel;
        this.namaLomba = namaLomba;
    }

    public DuplikasiRombelException(String namaRombel, String namaLomba, Throwable sebab) {
        super("Rombel " + namaRombel + " sudah terdaftar pada lomba " + namaLomba + "!", sebab);
        this.namaRombel = namaRombel;
        this.namaLomba = namaLomba;
    }

    public String getNamaRombel() {
        return namaRombel;
    }

    public String getNamaLomba() {
        return namaLomba;
    }
}
