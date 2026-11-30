package isl2026;

import java.util.Optional;

/**
 * Implementasi in-memory PendaftaranRepository berbasis InMemoryRepository generik.
 */
public class MemoryPendaftaranRepository extends InMemoryRepository<Pendaftaran, String>
        implements PendaftaranRepository {

    public MemoryPendaftaranRepository() {
        super("Pendaftaran", p -> normalisasiId(p.getIdPendaftaran()));
    }

    private static String normalisasiId(String id) {
        return id == null ? null : id.trim().toUpperCase();
    }

    @Override
    public Optional<Pendaftaran> cari(String id) {
        return super.cari(normalisasiId(id));
    }

    @Override
    public Pendaftaran ambil(String id) throws DataTidakDitemukanException {
        return cari(id).orElseThrow(() ->
                new DataTidakDitemukanException("Pendaftaran", id == null ? "null" : id));
    }

    @Override
    public boolean sudahTerdaftarRombelPadaLomba(String namaRombel, String idLomba) {
        if (namaRombel == null || idLomba == null) {
            return false;
        }
        for (Pendaftaran p : semua()) {
            if ("DITOLAK".equals(p.getStatusBayar())) {
                continue;
            }
            if (p.getPeserta().getNamaRombel().equalsIgnoreCase(namaRombel)) {
                for (CabangLomba l : p.getDaftarLombaDipilih()) {
                    if (l.getIdLomba().equalsIgnoreCase(idLomba)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
