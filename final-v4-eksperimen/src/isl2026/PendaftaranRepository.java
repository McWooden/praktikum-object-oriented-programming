package isl2026;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak abstraksi penyimpanan transaksi pendaftaran (Dependency Inversion Principle).
 */
public interface PendaftaranRepository {
    void simpan(Pendaftaran pendaftaran);
    Optional<Pendaftaran> cariById(String id);
    Pendaftaran ambilById(String id) throws IslException;
    List<Pendaftaran> ambilSemua();
    boolean sudahTerdaftarRombelPadaLomba(String namaRombel, String idLomba);
}
