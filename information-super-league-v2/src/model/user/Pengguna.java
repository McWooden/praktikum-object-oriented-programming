package model.user;

public abstract class Pengguna {
    private String id;
    private String nama;
    private String password;

    public Pengguna(String id, String nama, String password) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID tidak boleh kosong!");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong!");
        this.id = id;
        this.nama = nama;
        this.password = password;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }

    public boolean login(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public abstract void displayInfo();
}
