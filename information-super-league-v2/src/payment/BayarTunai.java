package payment;

import model.user.Panitia;

public class BayarTunai implements Pembayaran {
    private String penerima = "Fauzan";

    @Override
    public boolean prosesBayar(int nominal) {
        return nominal > 0;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai / Cash (Panitia: " + penerima + ")";
    }
}
