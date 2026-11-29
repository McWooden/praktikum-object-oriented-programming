package isl2026;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Entitas transaksi pendaftaran tim perwakilan rombel.
 */
public class Pendaftaran {
    public static final int HARGA_BUNDLING = 250000;

    private final String idPendaftaran;
    private final PerwakilanRombel peserta;
    private final Set<CabangLomba> daftarLombaDipilih = new LinkedHashSet<>();
    private final boolean paketBundling;
    private final String tanggal;

    private String metodeBayar = "-";
    private String buktiBayar = "-";
    private String statusBayar = "PENDING";

    public Pendaftaran(String idPendaftaran, PerwakilanRombel peserta, boolean paketBundling, String tanggal) {
        if (idPendaftaran == null || idPendaftaran.isBlank()) {
            throw new IllegalArgumentException("ID pendaftaran wajib diisi!");
        }
        if (peserta == null) {
            throw new IllegalArgumentException("Data peserta wajib diisi!");
        }
        this.idPendaftaran = idPendaftaran.trim().toUpperCase();
        this.peserta = peserta;
        this.paketBundling = paketBundling;
        this.tanggal = (tanggal == null || tanggal.isBlank()) ? "-" : tanggal.trim();
    }

    public boolean tambahLomba(CabangLomba lomba) throws IslException {
        if (lomba == null) {
            throw new IllegalArgumentException("Cabang lomba tidak boleh null!");
        }
        if (daftarLombaDipilih.contains(lomba)) {
            return false;
        }
        lomba.kurangiKuota();
        daftarLombaDipilih.add(lomba);
        return true;
    }

    public int hitungTotalBiaya() {
        if (daftarLombaDipilih.isEmpty()) {
            return 0;
        }
        if (paketBundling) {
            return HARGA_BUNDLING;
        }
        int total = 0;
        for (CabangLomba lomba : daftarLombaDipilih) {
            total += lomba.getBiaya();
        }
        return total;
    }

    public void setPembayaran(String metodeBayar, String buktiBayar) {
        if (metodeBayar == null || metodeBayar.isBlank()) {
            throw new IllegalArgumentException("Metode pembayaran wajib diisi!");
        }
        if (buktiBayar == null || buktiBayar.isBlank()) {
            throw new IllegalArgumentException("Referensi/bukti pembayaran wajib diisi!");
        }
        this.metodeBayar = metodeBayar.trim();
        this.buktiBayar = buktiBayar.trim();
    }

    public void verifikasi(boolean setuju) {
        this.statusBayar = setuju ? "LUNAS" : "DITOLAK";
    }

    public String getIdPendaftaran() {
        return idPendaftaran;
    }

    public PerwakilanRombel getPeserta() {
        return peserta;
    }

    public Set<CabangLomba> getDaftarLombaDipilih() {
        return Collections.unmodifiableSet(daftarLombaDipilih);
    }

    public boolean isPaketBundling() {
        return paketBundling;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public String getBuktiBayar() {
        return buktiBayar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public static String formatRupiah(int nominal) {
        return "Rp" + String.format(Locale.US, "%,d", nominal).replace(',', '.');
    }

    public void cetakRingkasan() {
        String skema = paketBundling ? "Paket Bundling Rombel (Rp250.000)" : "Cabang Lomba Satuan";
        String cabang = daftarLombaDipilih.stream()
                .map(CabangLomba::getNamaLomba)
                .collect(Collectors.joining(", "));
        System.out.println("ID Registrasi : " + idPendaftaran + " | Tanggal: " + tanggal);
        System.out.println("Skema         : " + skema);
        System.out.println("Total Biaya   : " + formatRupiah(hitungTotalBiaya()));
        System.out.println("Metode & Bukti : " + metodeBayar + " [Ref: " + buktiBayar + "]");
        System.out.println("Status Bayar  : " + statusBayar);
        System.out.println("Cabang Diikuti : " + cabang);
        peserta.displayInfo();
    }
}
