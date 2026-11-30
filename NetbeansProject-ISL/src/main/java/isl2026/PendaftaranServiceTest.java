package isl2026;

public class PendaftaranServiceTest {
    public static void main(String[] args) throws IslException {
        PendaftaranRepository repo = new MemoryPendaftaranRepository();
        PendaftaranService service = new PendaftaranService(repo);

        CabangLomba futsal = new CabangLomba("L01", "Futsal", 80000, 8);

        // --- UJI FITUR 1: PENDAFTARAN & PEMBAYARAN ---
        PerwakilanRombel timA = new PerwakilanRombel("P01", "Raka", "123", "TI-25-A", "Garuda TI", "08123456789");
        Pendaftaran reg1 = new Pendaftaran("REG-001", timA, false, "11-11-2026");
        reg1.tambahLomba(futsal);

        boolean sukses1 = service.daftarkanPeserta(reg1, new BayarDana(), "TRX-DANA-001");
        cek(sukses1 && "PENDING".equals(reg1.getStatusBayar()), "Uji 1A gagal");
        cek(futsal.getKuota() == 7, "Kuota futsal harus berkurang menjadi 7");
        System.out.println("[PASS] Uji 1A Berhasil: Pendaftaran Rombel TI-25-A sukses.");

        // Skenario 1B (Gagal - Duplikasi Rombel pada lomba yang sama + rollback kuota)
        Pendaftaran regGanda = new Pendaftaran("REG-002", timA, false, "11-11-2026");
        regGanda.tambahLomba(futsal);
        boolean ditolak = false;
        try {
            service.daftarkanPeserta(regGanda, new BayarTunai(), "KWT-002");
        } catch (DuplikasiRombelException e) {
            ditolak = true;
        }
        cek(ditolak, "Uji 1B gagal: Duplikasi rombel harus ditolak");
        cek(futsal.getKuota() == 7, "Kuota futsal harus di-rollback kembali menjadi 7");
        System.out.println("[PASS] Uji 1B Berhasil: Duplikasi rombel ditolak & kuota di-rollback.");

        // --- UJI FITUR 2: VERIFIKASI PANITIA & KAS LUNAS ---
        service.verifikasiPembayaran("REG-001", true);
        cek("LUNAS".equals(reg1.getStatusBayar()), "Status harus berubah menjadi LUNAS");
        cek(service.hitungTotalKasLunas() == 80000, "Total kas lunas harus Rp80.000");
        System.out.println("[PASS] Uji 2A Berhasil: Verifikasi LUNAS & kas Rp80.000 sesuai.");

        // Skenario 2B (Gagal - ID Pendaftaran tidak ada)
        boolean idTidakAda = false;
        try {
            service.verifikasiPembayaran("REG-999", true);
        } catch (DataTidakDitemukanException e) {
            idTidakAda = true;
        }
        cek(idTidakAda, "Uji 2B gagal: ID tidak ditemukan harus ditolak");
        System.out.println("[PASS] Uji 2B Berhasil: ID pendaftaran fiktif ditolak.");

        System.out.println("\n=== SEMUA PENGUJIAN FITUR 1 & FITUR 2 LULUS ===");
    }

    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) throw new AssertionError(pesan);
    }
}
