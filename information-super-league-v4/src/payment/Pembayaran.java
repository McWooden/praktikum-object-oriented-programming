package payment;

public interface Pembayaran {
    boolean prosesBayar(int nominal);
    String getNamaMetode();
}
