package model.user;

public class PerwakilanRombel extends Pengguna {
    private String namaRombel;
    private String namaTim;
    private String kontak;

    public PerwakilanRombel(String id, String namaKetua, String password, String namaRombel, String namaTim, String kontak) {
        super(id, namaKetua, password);
        if (namaRombel == null || namaRombel.isBlank()) {
            throw new IllegalArgumentException("Nama rombel wajib diisi!");
        }
        this.namaRombel = namaRombel.toUpperCase();
        this.namaTim = namaTim;
        this.kontak = kontak;
    }

    public String getNamaRombel() { return namaRombel; }
    public String getNamaTim() { return namaTim; }
    public String getKontak() { return kontak; }

    @Override
    public void displayInfo() {
        System.out.println("ID Peserta  : " + getId());
        System.out.println("Nama Tim    : " + namaTim + " (Ketua: " + getNama() + ")");
        System.out.println("Asal Rombel : " + namaRombel);
        System.out.println("Kontak      : " + kontak);
    }
}
