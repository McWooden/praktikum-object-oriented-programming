package isl2026;

/**
 * Superclass abstrak untuk seluruh pengguna sistem pendaftaran ISL 2026.
 */
public abstract class Pengguna {
    private final String id;
    private final String nama;
    private final String password;

    public Pengguna(String id, String nama, String password) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID tidak boleh kosong!");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong!");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong!");
        }
        this.id = id.trim();
        this.nama = nama.trim();
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public boolean login(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public abstract void displayInfo();
}
