package isl2026;

/**
 * Implementasi pembayaran Tunai / Cash langsung ke panitia.
 */
public class BayarTunai implements Pembayaran {
    private final String penerima = "Fauzan";

    @Override
    public boolean prosesBayar(int nominal) {
        return nominal > 0;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai / Cash (Panitia: " + penerima + ")";
    }
}
