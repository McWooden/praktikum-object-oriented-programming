package isl2026;

public class BayarDana implements Pembayaran {
    private String nomorTujuan = "085809128734";
    private String atasNama = "Nabila";

    @Override
    public boolean prosesBayar(int nominal) {
        return nominal > 0;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer DANA (" + nomorTujuan + " a.n. " + atasNama + ")";
    }
}
