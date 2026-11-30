package model.user;

public class Panitia extends Pengguna {
    private String divisi;

    public Panitia(String id, String nama, String password, String divisi) {
        super(id, nama, password);
        this.divisi = divisi;
    }

    public String getDivisi() { return divisi; }

    @Override
    public void displayInfo() {
        System.out.println("Panitia     : " + getNama() + " (Divisi " + divisi + ")");
    }
}
