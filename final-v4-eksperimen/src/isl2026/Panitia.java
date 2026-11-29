package isl2026;

/**
 * Entitas panitia pelaksana dengan otorisasi verifikasi pembayaran dan kas.
 */
public class Panitia extends Pengguna {
    private final String divisi;

    public Panitia(String id, String nama, String password, String divisi) {
        super(id, nama, password);
        this.divisi = (divisi == null || divisi.isBlank()) ? "Umum" : divisi.trim();
    }

    public String getDivisi() {
        return divisi;
    }

    @Override
    public void displayInfo() {
        System.out.println("Panitia     : " + getNama() + " (ID: " + getId() + " | Divisi: " + divisi + ")");
    }
}
