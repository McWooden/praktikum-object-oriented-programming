package model.transaksi;

import exception.IslException;
import model.lomba.CabangLomba;
import model.user.PerwakilanRombel;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Pendaftaran {
    public static final int HARGA_PAKET_BUNDLING = 250000;

    private final String idPendaftaran;
    private final PerwakilanRombel peserta;
    private final Set<CabangLomba> daftarLombaDipilih;
    private final boolean paketBundling;
    private String metodeBayar;
    private String buktiBayar;
    private String statusBayar; // PENDING, LUNAS, DITOLAK
    private final String tanggalDaftar;

    public Pendaftaran(String idPendaftaran, PerwakilanRombel peserta, boolean paketBundling, String tanggalDaftar) {
        if (idPendaftaran == null || idPendaftaran.isBlank()) {
            throw new IllegalArgumentException("ID pendaftaran wajib diisi!");
        }
        if (peserta == null) {
            throw new IllegalArgumentException("Data perwakilan rombel wajib diisi!");
        }
        this.idPendaftaran = idPendaftaran.trim();
        this.peserta = peserta;
        this.paketBundling = paketBundling;
        this.tanggalDaftar = tanggalDaftar;
        this.daftarLombaDipilih = new LinkedHashSet<>();
        this.statusBayar = "PENDING";
    }

    /**
     * Menambahkan cabang lomba ke pendaftaran tanpa duplikasi (berbasis Set).
     *
     * @return true jika lomba baru ditambahkan, false jika lomba sudah ada di pendaftaran ini
     * @throws IslException jika kuota cabang lomba sudah habis
     */
    public boolean tambahLomba(CabangLomba lomba) throws IslException {
        if (lomba == null) {
            throw new IllegalArgumentException("Cabang lomba tidak boleh null!");
        }
        if (daftarLombaDipilih.contains(lomba)) {
            return false;
        }
        lomba.kurangiKuota();
        return daftarLombaDipilih.add(lomba);
    }

    public int hitungTotalBiaya() {
        if (daftarLombaDipilih.isEmpty()) return 0;
        if (paketBundling) return HARGA_PAKET_BUNDLING;
        int total = 0;
        for (CabangLomba l : daftarLombaDipilih) {
            total += l.getBiaya();
        }
        return total;
    }

    public void setPembayaran(String metodeBayar, String buktiBayar) {
        validasiInputPembayaran(metodeBayar, buktiBayar);
        this.metodeBayar = metodeBayar;
        this.buktiBayar = buktiBayar.trim();
    }

    private void validasiInputPembayaran(String metodeBayar, String buktiBayar) {
        if (metodeBayar == null || metodeBayar.isBlank()) {
            throw new IllegalArgumentException("Metode pembayaran wajib diisi!");
        }
        if (buktiBayar == null || buktiBayar.isBlank()) {
            throw new IllegalArgumentException("Referensi/bukti pembayaran wajib diisi!");
        }
    }

    public void verifikasi(boolean setuju) {
        this.statusBayar = setuju ? "LUNAS" : "DITOLAK";
    }

    public String getIdPendaftaran() { return idPendaftaran; }
    public PerwakilanRombel getPeserta() { return peserta; }
    public Set<CabangLomba> getDaftarLombaDipilih() { return Collections.unmodifiableSet(daftarLombaDipilih); }
    public boolean isPaketBundling() { return paketBundling; }
    public String getMetodeBayar() { return metodeBayar; }
    public String getBuktiBayar() { return buktiBayar; }
    public String getStatusBayar() { return statusBayar; }
    public String getTanggalDaftar() { return tanggalDaftar; }

    public void displayTransaksi() {
        System.out.println("ID Registrasi  : " + idPendaftaran + " | Tanggal: " + tanggalDaftar);
        System.out.println("Skema          : " + (paketBundling ? "Paket Bundling Rombel (Rp250.000)" : "Cabang Lomba Satuan"));
        System.out.printf("Total Biaya    : Rp%,d%n", hitungTotalBiaya());
        System.out.println("Metode & Bukti : " + metodeBayar + " [Ref: " + buktiBayar + "]");
        System.out.println("Status Bayar   : " + statusBayar);
        String cabangStr = daftarLombaDipilih.stream()
                .map(CabangLomba::getNamaLomba)
                .collect(Collectors.joining(", "));
        System.out.println("Cabang Diikuti : " + cabangStr);
        peserta.displayInfo();
        System.out.println("--------------------------------------------------");
    }
}
