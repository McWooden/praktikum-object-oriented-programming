package repository;

import exception.IslException;
import model.lomba.CabangLomba;
import model.transaksi.Pendaftaran;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Penyimpanan in-memory sederhana untuk data Pendaftaran.
 */
public class PendaftaranRepository {
    private final Map<String, Pendaftaran> penyimpanan = new LinkedHashMap<>();

    private static String normalisasiId(String id) {
        return id == null ? null : id.trim().toUpperCase();
    }

    public void simpan(Pendaftaran pendaftaran) {
        if (pendaftaran == null || pendaftaran.getIdPendaftaran() == null) {
            throw new IllegalArgumentException("Data atau ID pendaftaran tidak boleh null!");
        }
        penyimpanan.put(normalisasiId(pendaftaran.getIdPendaftaran()), pendaftaran);
    }

    public Pendaftaran ambil(String id) throws IslException {
        Pendaftaran hasil = id == null ? null : penyimpanan.get(normalisasiId(id));
        if (hasil == null) {
            throw new IslException("Pendaftaran dengan ID '" + id + "' tidak ditemukan.");
        }
        return hasil;
    }

    public void hapus(String id) {
        if (id != null) {
            penyimpanan.remove(normalisasiId(id));
        }
    }

    public void kosongkan() {
        penyimpanan.clear();
    }

    public List<Pendaftaran> semua() {
        return new ArrayList<>(penyimpanan.values());
    }

    public boolean sudahTerdaftarRombelPadaLomba(String namaRombel, String idLomba) {
        return sudahTerdaftarRombelDenganStatus(namaRombel, idLomba, false);
    }

    public boolean sudahTerdaftarLunasPadaLomba(String namaRombel, String idLomba) {
        return sudahTerdaftarRombelDenganStatus(namaRombel, idLomba, true);
    }

    private boolean sudahTerdaftarRombelDenganStatus(String namaRombel, String idLomba, boolean hanyaLunas) {
        if (namaRombel == null || idLomba == null) {
            return false;
        }
        for (Pendaftaran p : penyimpanan.values()) {
            if ("DITOLAK".equals(p.getStatusBayar())) {
                continue;
            }
            if (hanyaLunas && !"LUNAS".equals(p.getStatusBayar())) {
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
