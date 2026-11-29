package isl2026;

/**
 * Kontrak polimorfik kanal pembayaran resmi ISL 2026.
 */
public interface Pembayaran {
    boolean prosesBayar(int nominal);
    String getNamaMetode();
}
