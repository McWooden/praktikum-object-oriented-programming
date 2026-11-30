package isl2026;

/**
 * Checked exception saat entitas (pendaftaran atau cabang lomba) tidak ditemukan berdasarkan ID.
 */
public class DataTidakDitemukanException extends IslException {
    private static final long serialVersionUID = 1L;

    private final String jenisData;
    private final String idDicari;

    public DataTidakDitemukanException(String jenisData, String idDicari) {
        super(jenisData + " dengan ID '" + idDicari + "' tidak ditemukan!");
        this.jenisData = jenisData;
        this.idDicari = idDicari;
    }

    public DataTidakDitemukanException(String jenisData, String idDicari, Throwable sebab) {
        super(jenisData + " dengan ID '" + idDicari + "' tidak ditemukan!", sebab);
        this.jenisData = jenisData;
        this.idDicari = idDicari;
    }

    public String getJenisData() {
        return jenisData;
    }

    public String getIdDicari() {
        return idDicari;
    }
}
