package isl2026;

/**
 * Implementasi pembayaran melalui Transfer DANA.
 */
public class BayarDana implements Pembayaran {
    private final String nomorTujuan = "085809128734";
    private final String atasNama = "Nabila";

    @Override
    public boolean prosesBayar(int nominal) {
        return nominal > 0;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer DANA (" + nomorTujuan + " a.n. " + atasNama + ")";
    }
}
