package exception;

/**
 * Kelas induk checked exception untuk seluruh kesalahan aturan bisnis aplikasi ISL 2026.
 */
public class IslException extends Exception {
    private static final long serialVersionUID = 1L;

    public IslException(String pesan) {
        super(pesan);
    }

    public IslException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
