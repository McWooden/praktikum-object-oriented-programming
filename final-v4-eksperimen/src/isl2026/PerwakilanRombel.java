package isl2026;

/**
 * Entitas peserta perwakilan rombongan belajar (rombel).
 */
public class PerwakilanRombel extends Pengguna {
    private final String namaRombel;
    private final String namaTim;
    private final String kontak;

    public PerwakilanRombel(String id, String namaKetua, String password,
                            String namaRombel, String namaTim, String kontak) {
        super(id, namaKetua, password);
        if (namaRombel == null || namaRombel.isBlank()) {
            throw new IllegalArgumentException("Nama rombel wajib diisi!");
        }
        if (namaTim == null || namaTim.isBlank()) {
            throw new IllegalArgumentException("Nama tim wajib diisi!");
        }
        if (kontak == null || kontak.isBlank()) {
            throw new IllegalArgumentException("Kontak WA wajib diisi!");
        }
        this.namaRombel = namaRombel.trim().toUpperCase();
        this.namaTim = namaTim.trim();
        this.kontak = kontak.trim();
    }

    public String getNamaRombel() {
        return namaRombel;
    }

    public String getNamaTim() {
        return namaTim;
    }

    public String getKontak() {
        return kontak;
    }

    @Override
    public void displayInfo() {
        System.out.println("ID Peserta  : " + getId());
        System.out.println("Nama Tim    : " + namaTim + " (Ketua: " + getNama() + ")");
        System.out.println("Asal Rombel : " + namaRombel);
        System.out.println("Kontak      : " + kontak);
    }
}
