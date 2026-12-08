package service;

import exception.IslException;
import model.lomba.CabangLomba;
import model.transaksi.Pendaftaran;
import payment.Pembayaran;
import repository.PendaftaranRepository;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class PendaftaranService {
    private final PendaftaranRepository repository;

    public PendaftaranService(PendaftaranRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository tidak boleh null!");
        }
        this.repository = repository;
    }

    /**
     * FITUR 1: Pendaftaran Tim Rombel & Pembayaran.
     * Menerapkan pola tangkap, pulihkan keadaan (rollback kuota lomba), dan lempar ulang.
     */
    public boolean daftarkanPeserta(Pendaftaran pendaftaran, Pembayaran metode, String buktiBayar)
            throws IslException {
        if (pendaftaran == null) {
            throw new IllegalArgumentException("Data pendaftaran tidak boleh null!");
        }
        if (metode == null) {
            pulihkanKuotaLomba(pendaftaran);
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih!");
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

    private void validasiKeunikanRombel(Pendaftaran pendaftaran) throws IslException {
        String rombel = pendaftaran.getPeserta().getNamaRombel();
        for (CabangLomba lomba : pendaftaran.getDaftarLombaDipilih()) {
            if (repository.sudahTerdaftarLunasPadaLomba(rombel, lomba.getIdLomba())) {
                throw new IslException("Rombel '" + rombel + "' sudah LUNAS pada lomba '" + lomba.getNamaLomba() + "'.");
            }
        }
    }

    private void hapusPendingRombelLainnya(Pendaftaran lunas) {
        String rombel = lunas.getPeserta().getNamaRombel();
        for (Pendaftaran lain : repository.semua()) {
            if (lain.getIdPendaftaran().equalsIgnoreCase(lunas.getIdPendaftaran())) {
                continue;
            }
            if (!"PENDING".equals(lain.getStatusBayar())) {
                continue;
            }
            if (!lain.getPeserta().getNamaRombel().equalsIgnoreCase(rombel)) {
                continue;
            }
            boolean bentrok = lain.getDaftarLombaDipilih().stream().anyMatch(lLain ->
                    lunas.getDaftarLombaDipilih().stream()
                            .anyMatch(lLunas -> lLunas.getIdLomba().equalsIgnoreCase(lLain.getIdLomba())));
            if (bentrok) {
                pulihkanKuotaLomba(lain);
                repository.hapus(lain.getIdPendaftaran());
            }
        }
    }

    public void pulihkanKuotaLomba(Pendaftaran pendaftaran) {
        if (pendaftaran == null) {
            return;
        }
        for (CabangLomba lomba : pendaftaran.getDaftarLombaDipilih()) {
            lomba.pulihkanKuota();
        }
    }

    /**
     * FITUR 2: Verifikasi Pembayaran Panitia & Hitung Kas Lunas.
     */
    public void verifikasiPembayaran(String idPendaftaran, boolean setuju)
            throws IslException {
        Pendaftaran p = repository.ambil(idPendaftaran);
        String statusSebelum = p.getStatusBayar();
        p.verifikasi(setuju);
        if (setuju) {
            hapusPendingRombelLainnya(p);
        } else if (!"DITOLAK".equals(statusSebelum)) {
            pulihkanKuotaLomba(p);
        }
    }

    public List<Pendaftaran> getSemuaPendaftaran() {
        return repository.semua();
    }

    public int hitungTotalKasLunas() {
        int total = 0;
        for (Pendaftaran p : repository.semua()) {
            if ("LUNAS".equals(p.getStatusBayar())) {
                total += p.hitungTotalBiaya();
            }
        }
        return total;
    }

    /**
     * Rekapitulasi jumlah tim pendaftar (selain status DITOLAK) per nama cabang lomba terurut alfabetis.
     */
    public Map<String, Long> rekapJumlahTimPerLomba() {
        return repository.semua().stream()
                .filter(p -> !"DITOLAK".equals(p.getStatusBayar()))
                .flatMap(p -> p.getDaftarLombaDipilih().stream())
                .collect(Collectors.groupingBy(
                        CabangLomba::getNamaLomba,
                        TreeMap::new,
                        Collectors.counting()
                ));
    }
}
