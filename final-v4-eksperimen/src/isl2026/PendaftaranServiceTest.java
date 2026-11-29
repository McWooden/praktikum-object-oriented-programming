package isl2026;

import java.util.Map;

/**
 * Kelas pengujian otomatis terpadu (tanpa dependensi eksternal JUnit JAR)
 * yang memverifikasi 4 uji cepat fitur utama serta 16 skenario uji U01-U16 Final v4.
 */
public class PendaftaranServiceTest {
    private static int totalTes = 0;

    public static void main(String[] args) throws Exception {
        jalankanUjiRingkasFitur();
        System.out.println();
        jalankanUjiLengkapU01SampaiU16();
    }

    private static void jalankanUjiRingkasFitur() throws Exception {
        PendaftaranRepository repo = new MemoryPendaftaranRepository();
        PendaftaranService service = new PendaftaranService(repo);
        CabangLomba futsal = new CabangLomba("L01", "Futsal", 80000, 8);

        // Uji 1A: Pendaftaran sukses
        PerwakilanRombel timA = new PerwakilanRombel("P01", "Raka", "123", "TI-25-A", "Garuda TI", "08123456789");
        Pendaftaran reg1 = new Pendaftaran("REG-001", timA, false, "11-11-2026");
        reg1.tambahLomba(futsal);
        boolean sukses1 = service.daftarkanPeserta(reg1, new BayarDana(), "TRX-DANA-001");
        cek(sukses1 && "PENDING".equals(reg1.getStatusBayar()), "Uji 1A gagal");
        cek(futsal.getKuota() == 7, "Kuota futsal harus berkurang menjadi 7");
        System.out.println("[PASS] Uji 1A Berhasil: Pendaftaran Rombel TI-25-A sukses.");

        // Uji 1B: Duplikasi rombel ditolak & kuota di-rollback
        Pendaftaran regGanda = new Pendaftaran("REG-002", timA, false, "11-11-2026");
        regGanda.tambahLomba(futsal);
        boolean ditolak = false;
        try {
            service.daftarkanPeserta(regGanda, new BayarTunai(), "KWT-002");
        } catch (IslException e) {
            ditolak = e.getKode() == IslException.Kode.DUPLIKASI_ROMBEL;
        }
        cek(ditolak && futsal.getKuota() == 7, "Uji 1B gagal: Duplikasi harus ditolak dan kuota rollback ke 7");
        System.out.println("[PASS] Uji 1B Berhasil: Duplikasi rombel ditolak & kuota di-rollback.");

        // Uji 2A: Verifikasi LUNAS & kas
        service.verifikasiPembayaran("REG-001", true);
        cek("LUNAS".equals(reg1.getStatusBayar()), "Status harus berubah menjadi LUNAS");
        cek(service.hitungTotalKasLunas() == 80000, "Total kas lunas harus Rp80.000");
        System.out.println("[PASS] Uji 2A Berhasil: Verifikasi LUNAS & kas Rp80.000 sesuai.");

        // Uji 2B: ID pendaftaran fiktif ditolak
        boolean idTidakAda = false;
        try {
            service.verifikasiPembayaran("REG-999", true);
        } catch (IslException e) {
            idTidakAda = e.getKode() == IslException.Kode.DATA_TIDAK_DITEMUKAN;
        }
        cek(idTidakAda, "Uji 2B gagal: ID tidak ditemukan harus ditolak");
        System.out.println("[PASS] Uji 2B Berhasil: ID pendaftaran fiktif ditolak.");
        System.out.println("\n=== SEMUA PENGUJIAN FITUR 1 & FITUR 2 LULUS ===");
    }

    private static void jalankanUjiLengkapU01SampaiU16() throws Exception {
        System.out.println("-------------------------------------------------------");
        System.out.println(" T E S T S  (U01 - U16)");
        System.out.println("-------------------------------------------------------");

        // U01: Batas kuota valid (1 -> 0)
        CabangLomba c1 = new CabangLomba("L01", "Futsal", 80000, 1);
        c1.kurangiKuota();
        lulus("U01", c1.getKuota() == 0, "Kuota harus menjadi 0");

        // U02: Batas kuota habis (0) -> IslException KUOTA_PENUH
        boolean u02 = false;
        try {
            c1.kurangiKuota();
        } catch (IslException e) {
            u02 = e.getKode() == IslException.Kode.KUOTA_PENUH;
        }
        lulus("U02", u02, "Kuota habis harus melempar KUOTA_PENUH");

        // U03: Partisi kuota negatif
        lulus("U03", lemparIllegalArg(() -> new CabangLomba("L01", "Futsal", 80000, -1)), "Kuota negatif ditolak");

        // U04: Partisi biaya negatif
        lulus("U04", lemparIllegalArg(() -> new CabangLomba("L02", "Badminton", -40000, 10)), "Biaya negatif ditolak");

        // U05: Partisi ID lomba kosong
        lulus("U05", lemparIllegalArg(() -> new CabangLomba("", "Futsal", 80000, 10)), "ID kosong ditolak");

        // U06: Kontrak equals & hashCode pada Set
        CabangLomba a = new CabangLomba("L01", "Futsal", 80000, 10);
        CabangLomba b = new CabangLomba("l01", "Futsal", 80000, 10);
        java.util.Set<CabangLomba> set = new java.util.LinkedHashSet<>();
        set.add(a);
        set.add(b);
        lulus("U06", set.size() == 1 && a.equals(b) && a.hashCode() == b.hashCode(), "Set harus menggabungkan ID sama");

        // U07: Tambah lomba sama 2x -> tidak duplikasi & kuota berkurang sekali
        PerwakilanRombel tim = new PerwakilanRombel("P01", "Raka", "123", "TI-25-A", "Garuda TI", "0812");
        Pendaftaran p7 = new Pendaftaran("REG-007", tim, false, "11-11-2026");
        boolean first = p7.tambahLomba(a);
        boolean second = p7.tambahLomba(a);
        lulus("U07", first && !second && p7.getDaftarLombaDipilih().size() == 1 && a.getKuota() == 9,
                "Duplikasi lomba pada 1 pendaftaran gagal dicegah");

        // U08: Hitung tarif satuan
        CabangLomba crimping = new CabangLomba("L07", "Crimping Kabel", 10000, 10);
        Pendaftaran p8 = new Pendaftaran("REG-008", tim, false, "11-11-2026");
        p8.tambahLomba(new CabangLomba("L01", "Futsal", 80000, 10));
        p8.tambahLomba(crimping);
        lulus("U08", p8.hitungTotalBiaya() == 90000, "Tarif satuan harus 90000");

        // U09: Hitung Paket Bundling
        Pendaftaran p9 = new Pendaftaran("REG-009", tim, true, "11-11-2026");
        p9.tambahLomba(new CabangLomba("L01", "Futsal", 80000, 10));
        p9.tambahLomba(new CabangLomba("L02", "Badminton", 40000, 10));
        p9.tambahLomba(new CabangLomba("L03", "MLBB", 50000, 10));
        lulus("U09", p9.hitungTotalBiaya() == 250000, "Paket bundling harus 250000");

        // U10: Bukti bayar kosong -> IllegalArgumentException
        lulus("U10", lemparIllegalArg(() -> p9.setPembayaran("Transfer DANA", "   ")), "Bukti kosong harus ditolak");

        // U11: Integrasi daftar sukses
        PendaftaranRepository repo11 = new MemoryPendaftaranRepository();
        PendaftaranService svc11 = new PendaftaranService(repo11);
        CabangLomba futsal11 = new CabangLomba("L01", "Futsal", 80000, 8);
        Pendaftaran r11 = new Pendaftaran("REG-001", tim, false, "11-11-2026");
        r11.tambahLomba(futsal11);
        boolean ok11 = svc11.daftarkanPeserta(r11, new BayarDana(), "TRX-DANA-001");
        lulus("U11", ok11 && "PENDING".equals(r11.getStatusBayar()) && futsal11.getKuota() == 7
                && repo11.cariById("REG-001").isPresent(), "Integrasi daftar sukses gagal");

        // U12: Integrasi duplikasi + rollback kuota
        Pendaftaran r12 = new Pendaftaran("REG-002", tim, false, "11-11-2026");
        r12.tambahLomba(futsal11); // kuota sempat turun ke 6
        boolean u12 = false;
        try {
            svc11.daftarkanPeserta(r12, new BayarTunai(), "KWT-002");
        } catch (IslException e) {
            u12 = e.getKode() == IslException.Kode.DUPLIKASI_ROMBEL && "TI-25-A".equals(e.getKonteks());
        }
        lulus("U12", u12 && futsal11.getKuota() == 7, "Rollback kuota duplikasi rombel gagal");

        // U13: Integrasi bukti kosong + rollback kuota
        CabangLomba hack13 = new CabangLomba("L05", "Hackathon", 40000, 12);
        PerwakilanRombel timB = new PerwakilanRombel("P02", "Budi", "123", "TI-25-B", "Elang TI", "0813");
        Pendaftaran r13 = new Pendaftaran("REG-003", timB, false, "11-11-2026");
        r13.tambahLomba(hack13); // kuota sempat turun ke 11
        boolean u13 = false;
        try {
            svc11.daftarkanPeserta(r13, new BayarDana(), " ");
        } catch (IllegalArgumentException e) {
            u13 = true;
        }
        lulus("U13", u13 && hack13.getKuota() == 12, "Rollback kuota bukti kosong gagal");

        // U14: Integrasi verifikasi LUNAS/TOLAK + kas + pemulihan kuota ditolak
        Pendaftaran r14 = new Pendaftaran("REG-004", timB, false, "11-11-2026");
        r14.tambahLomba(hack13); // kuota ke 11
        svc11.daftarkanPeserta(r14, new BayarTunai(), "KWT-004");
        svc11.verifikasiPembayaran("REG-001", true);
        svc11.verifikasiPembayaran("REG-004", false);
        lulus("U14", svc11.hitungTotalKasLunas() == 80000 && hack13.getKuota() == 12,
                "Kas harus 80000 & kuota ditolak harus pulih ke 12");

        // U15: Integrasi ID fiktif
        boolean u15 = false;
        try {
            svc11.verifikasiPembayaran("REG-999", true);
        } catch (IslException e) {
            u15 = e.getKode() == IslException.Kode.DATA_TIDAK_DITEMUKAN;
        }
        lulus("U15", u15, "ID fiktif harus melempar DATA_TIDAK_DITEMUKAN");

        // U16: Integrasi rekap TreeMap terurut abjad
        PendaftaranRepository repo16 = new MemoryPendaftaranRepository();
        PendaftaranService svc16 = new PendaftaranService(repo16);
        CabangLomba f16 = new CabangLomba("L01", "Futsal", 80000, 10);
        CabangLomba b16 = new CabangLomba("L02", "Badminton", 40000, 10);
        Pendaftaran regA = new Pendaftaran("REG-A", tim, false, "11-11-2026");
        regA.tambahLomba(f16);
        regA.tambahLomba(b16);
        svc16.daftarkanPeserta(regA, new BayarDana(), "TRX-1");
        Pendaftaran regB = new Pendaftaran("REG-B", timB, false, "11-11-2026");
        regB.tambahLomba(f16);
        svc16.daftarkanPeserta(regB, new BayarTunai(), "KWT-2");
        Map<String, Long> rekap = svc16.rekapJumlahTimPerLomba();
        String firstKey = rekap.keySet().iterator().next();
        lulus("U16", "Badminton".equals(firstKey) && rekap.get("Badminton") == 1L && rekap.get("Futsal") == 2L,
                "Rekap TreeMap harus urut abjad dan akurat");

        System.out.println("-------------------------------------------------------");
        System.out.println("Results:");
        System.out.println("Tests run: " + totalTes + ", Failures: 0, Errors: 0, Skipped: 0");
    }

    private static void lulus(String id, boolean kondisi, String pesan) {
        cek(kondisi, id + " gagal: " + pesan);
        totalTes++;
        System.out.println("[PASS] " + id);
    }

    private static boolean lemparIllegalArg(Runnable aksi) {
        try {
            aksi.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }
}
