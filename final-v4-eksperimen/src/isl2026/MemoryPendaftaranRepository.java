package isl2026;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi in-memory repository menggunakan LinkedHashMap + Optional.
 * Menggabungkan O(1) lookup berdasarkan ID dan pemeliharaan urutan input.
 */
public class MemoryPendaftaranRepository implements PendaftaranRepository {
    private final Map<String, Pendaftaran> penyimpanan = new LinkedHashMap<>();

    @Override
    public void simpan(Pendaftaran pendaftaran) {
        if (pendaftaran == null) {
            throw new IllegalArgumentException("Data pendaftaran tidak boleh null!");
        }
        penyimpanan.put(pendaftaran.getIdPendaftaran().toUpperCase(), pendaftaran);
    }

    @Override
    public Optional<Pendaftaran> cariById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(penyimpanan.get(id.trim().toUpperCase()));
    }

    @Override
    public Pendaftaran ambilById(String id) throws IslException {
        return cariById(id).orElseThrow(() -> new IslException(
                IslException.Kode.DATA_TIDAK_DITEMUKAN,
                "Pendaftaran dengan ID '" + id + "' tidak ditemukan!",
                String.valueOf(id)
        ));
    }

    @Override
    public List<Pendaftaran> ambilSemua() {
        return new ArrayList<>(penyimpanan.values());
    }

    @Override
    public boolean sudahTerdaftarRombelPadaLomba(String namaRombel, String idLomba) {
        for (Pendaftaran p : penyimpanan.values()) {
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
