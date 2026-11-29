package isl2026;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Service orkestrasi logika bisnis Fitur 1 (Pendaftaran), Fitur 2 (Verifikasi & Kas),
 * rollback kuota otomatis, dan rekapitulasi tim per cabang lomba.
 */
public class PendaftaranService {
    private final PendaftaranRepository repository;

    public PendaftaranService(PendaftaranRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository tidak boleh null!");
        }
        this.repository = repository;
    }

    public boolean daftarkanPeserta(Pendaftaran pendaftaran, Pembayaran metode, String buktiBayar)
            throws IslException {
        if (pendaftaran == null || metode == null) {
            throw new IllegalArgumentException("Pendaftaran dan metode pembayaran wajib diisi!");
        }
        try {
            validasiKeunikanRombel(pendaftaran);
            int total = pendaftaran.hitungTotalBiaya();
            if (!metode.prosesBayar(total)) {
                pulihkanKuotaLomba(pendaftaran);
                return false;
            }
            pendaftaran.setPembayaran(metode.getNamaMetode(), buktiBayar);
            repository.simpan(pendaftaran);
            return true;
        } catch (IslException | RuntimeException e) {
            pulihkanKuotaLomba(pendaftaran);
            throw e;
        }
    }

    public void verifikasiPembayaran(String idPendaftaran, boolean setuju) throws IslException {
        Pendaftaran pendaftaran = repository.ambilById(idPendaftaran);
        String statusSebelumnya = pendaftaran.getStatusBayar();
        pendaftaran.verifikasi(setuju);
        if (!setuju && !"DITOLAK".equals(statusSebelumnya)) {
            pulihkanKuotaLomba(pendaftaran);
        }
    }

    public int hitungTotalKasLunas() {
        return repository.ambilSemua().stream()
                .filter(p -> "LUNAS".equals(p.getStatusBayar()))
                .mapToInt(Pendaftaran::hitungTotalBiaya)
                .sum();
    }

    public Map<String, Long> rekapJumlahTimPerLomba() {
        return repository.ambilSemua().stream()
                .filter(p -> !"DITOLAK".equals(p.getStatusBayar()))
                .flatMap(p -> p.getDaftarLombaDipilih().stream())
                .collect(Collectors.groupingBy(
                        CabangLomba::getNamaLomba,
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public List<Pendaftaran> ambilSemuaPendaftaran() {
        return repository.ambilSemua();
    }

    private void validasiKeunikanRombel(Pendaftaran pendaftaran) throws IslException {
        String rombel = pendaftaran.getPeserta().getNamaRombel();
        for (CabangLomba lomba : pendaftaran.getDaftarLombaDipilih()) {
            if (repository.sudahTerdaftarRombelPadaLomba(rombel, lomba.getIdLomba())) {
                throw new IslException(
                        IslException.Kode.DUPLIKASI_ROMBEL,
                        "Rombel " + rombel + " sudah terdaftar pada lomba " + lomba.getNamaLomba() + "!",
                        rombel
                );
            }
        }
    }

    private void pulihkanKuotaLomba(Pendaftaran pendaftaran) {
        for (CabangLomba lomba : pendaftaran.getDaftarLombaDipilih()) {
            lomba.pulihkanKuota();
        }
    }
}
