package isl2026;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Antarmuka konsol CLI utama untuk Sistem Pendaftaran ISL 2026 (Versi Eksperimen Ringkas).
 */
public class Main {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final List<CabangLomba> daftarLomba = new ArrayList<>();
    private static final PendaftaranRepository repository = new MemoryPendaftaranRepository();
    private static final PendaftaranService service = new PendaftaranService(repository);
    private static final Panitia adminPanitia = new Panitia("ADM-01", "Fauzan Fahmi Basyir", "panitia123", "Kesekretariatan");
    private static int nomorUrutReg = 1;

    public static void main(String[] args) {
        inisialisasiDataAwal();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean berjalan = true;
            while (berjalan) {
                tampilkanMenuUtama();
                if (!scanner.hasNextLine()) {
                    break;
                }
                String pilihan = scanner.nextLine().trim();
                switch (pilihan) {
                    case "1" -> tampilkanDaftarLomba();
                    case "2" -> daftarkanTimRombel(scanner);
                    case "3" -> verifikasiPembayaranPanitia(scanner);
                    case "4" -> tampilkanDaftarPesertaPerLomba(scanner);
                    case "5" -> tampilkanRingkasanDanKas();
                    case "0" -> {
                        berjalan = false;
                        System.out.println("\nTerima kasih telah menggunakan Sistem Pendaftaran ISL 2026.");
                    }
                    default -> System.out.println("[Peringatan] Pilihan menu tidak valid (pilih 0-5).");
                }
                if (berjalan && scanner.hasNextLine()) {
                    System.out.print("\nTekan [ENTER] untuk kembali ke menu utama...");
                    scanner.nextLine();
                }
            }
        }
    }

    private static void inisialisasiDataAwal() {
        daftarLomba.add(new CabangLomba("L01", "Futsal", 80000, 16));
        daftarLomba.add(new CabangLomba("L02", "Badminton (Ganda Putra/Putri)", 40000, 16));
        daftarLomba.add(new CabangLomba("L03", "Mobile Legends", 50000, 24));
        daftarLomba.add(new CabangLomba("L04", "PlayStation (PS)", 20000, 16));
        daftarLomba.add(new CabangLomba("L05", "Hackathon", 40000, 12));
        daftarLomba.add(new CabangLomba("L06", "Capture The Flag (CTF)", 20000, 16));
        daftarLomba.add(new CabangLomba("L07", "Crimping Kabel", 10000, 20));

        // Seed 1 data awal agar alur verifikasi & deteksi duplikasi dapat langsung diuji
        try {
            PerwakilanRombel timA = new PerwakilanRombel("P-001", "Raka", "pass123", "TI-25-A", "Garuda TI", "08123456789");
            Pendaftaran reg1 = new Pendaftaran(buatIdRegistrasi(), timA, false, "11-11-2026");
            reg1.tambahLomba(cariLombaById("L01"));
            service.daftarkanPeserta(reg1, new BayarDana(), "TRX-DANA-001");
        } catch (IslException e) {
            System.out.println("[Init Error] " + e.getMessage());
        }
    }

    private static void tampilkanMenuUtama() {
        System.out.println("\n=============================================================");
        System.out.println("          SISTEM PENDAFTARAN ISL 2026 (JAVA CLI v4)");
        System.out.println("=============================================================");
        System.out.println("1. Lihat Daftar 7 Cabang Lomba & Kuota");
        System.out.println("2. Daftarkan Tim Perwakilan Rombel (Fitur 1)");
        System.out.println("3. Verifikasi Pembayaran Panitia (Fitur 2)");
        System.out.println("4. Lihat Daftar Peserta per Cabang Lomba");
        System.out.println("5. Lihat Ringkasan Transaksi & Total Kas Lunas");
        System.out.println("0. Keluar");
        System.out.println("=============================================================");
        System.out.print("Pilih opsi menu (0-5): ");
    }

    private static void tampilkanDaftarLomba() {
        System.out.println("\n=============================================================");
        System.out.println("         DAFTAR 7 CABANG LOMBA RESMI ISL 2026");
        System.out.println("=============================================================");
        System.out.printf("%-5s %-32s %-12s %-10s%n", "ID", "Nama Cabang Lomba", "Biaya", "Sisa Kuota");
        System.out.println("-------------------------------------------------------------");
        for (CabangLomba l : daftarLomba) {
            System.out.printf("%-5s %-32s %-12s %-10d%n",
                    l.getIdLomba(), l.getNamaLomba(), Pendaftaran.formatRupiah(l.getBiaya()), l.getKuota());
        }
        System.out.println("-------------------------------------------------------------");
        System.out.println("* Tersedia Paket Bundling Rombel: Rp250.000 (Semua 7 Lomba)");
    }

    private static void daftarkanTimRombel(Scanner scanner) {
        System.out.println("\n--- [PENDAFTARAN TIM PERWAKILAN ROMBEL] ---");
        try {
            String idReg = buatIdRegistrasi();
            PerwakilanRombel peserta = bacaProfilPerwakilan(scanner, "P-" + idReg);
            boolean bundling = pilihSkemaBundling(scanner);
            String tanggal = LocalDate.now().format(FORMAT_TANGGAL);
            Pendaftaran pendaftaran = new Pendaftaran(idReg, peserta, bundling, tanggal);
            isiPilihanLomba(scanner, pendaftaran, bundling);
            prosesPembayaranDanSimpan(scanner, pendaftaran);
        } catch (IslException | IllegalArgumentException e) {
            nomorUrutReg--;
            System.out.println("[Gagal] " + e.getMessage());
        }
    }

    private static PerwakilanRombel bacaProfilPerwakilan(Scanner scanner, String idPeserta) {
        System.out.print("Nama Ketua Tim : ");
        String namaKetua = scanner.nextLine().trim();
        System.out.print("Asal Rombel    : ");
        String rombel = scanner.nextLine().trim();
        System.out.print("Nama Tim       : ");
        String namaTim = scanner.nextLine().trim();
        System.out.print("Kontak (WA)    : ");
        String kontak = scanner.nextLine().trim();
        return new PerwakilanRombel(idPeserta, namaKetua, "pass123", rombel, namaTim, kontak);
    }

    private static boolean pilihSkemaBundling(Scanner scanner) {
        System.out.println("\nPilih Skema Pendaftaran:");
        System.out.println("1. Cabang Lomba Satuan");
        System.out.println("2. Paket Bundling Rombel (Rp250.000 - Semua Lomba)");
        System.out.print("Pilihan (1/2): ");
        String opsi = scanner.nextLine().trim();
        if ("2".equals(opsi)) {
            System.out.println("[Info] Seluruh 7 cabang lomba otomatis dimasukkan ke Paket Bundling.");
            return true;
        }
        return false;
    }

    private static void isiPilihanLomba(Scanner scanner, Pendaftaran pendaftaran, boolean bundling)
            throws IslException {
        if (bundling) {
            for (CabangLomba lomba : daftarLomba) {
                pendaftaran.tambahLomba(lomba);
            }
            return;
        }
        tampilkanDaftarLomba();
        boolean lanjut = true;
        while (lanjut) {
            System.out.print("Masukkan ID Lomba (misal L01): ");
            String idLomba = scanner.nextLine().trim();
            CabangLomba lomba = cariLombaById(idLomba);
            boolean ditambahkan = pendaftaran.tambahLomba(lomba);
            if (!ditambahkan) {
                System.out.println("[Info] Lomba '" + lomba.getNamaLomba() + "' sudah dipilih sebelumnya.");
            } else {
                System.out.println("[Info] " + lomba.getNamaLomba() + " ditambahkan.");
            }
            System.out.print("Tambah cabang lomba lain? (y/n): ");
            lanjut = "y".equalsIgnoreCase(scanner.nextLine().trim());
        }
    }

    private static void prosesPembayaranDanSimpan(Scanner scanner, Pendaftaran pendaftaran)
            throws IslException {
        int total = pendaftaran.hitungTotalBiaya();
        System.out.println("\nTotal Tagihan: " + Pendaftaran.formatRupiah(total));
        System.out.println("Metode Pembayaran:");
        System.out.println("1. Transfer DANA (085809128734 a.n. Nabila)");
        System.out.println("2. Tunai / Cash (Panitia: Fauzan)");
        System.out.print("Pilih metode (1/2): ");
        String pilihMetode = scanner.nextLine().trim();
        Pembayaran metode = "1".equals(pilihMetode) ? new BayarDana() : new BayarTunai();

        System.out.print("Masukkan Nomor Referensi / Bukti Bayar: ");
        String bukti = scanner.nextLine().trim();

        service.daftarkanPeserta(pendaftaran, metode, bukti);
        System.out.println("\n[Sukses] Pendaftaran berhasil dicatat!");
        pendaftaran.cetakRingkasan();
        System.out.println("-------------------------------------------------------------");
    }

    private static void verifikasiPembayaranPanitia(Scanner scanner) {
        System.out.println("\n--- [VERIFIKASI PEMBAYARAN PANITIA] ---");
        System.out.print("Masukkan Password Panitia (default: panitia123): ");
        String sandi = scanner.nextLine().trim();
        if (!adminPanitia.login(sandi)) {
            System.out.println("[Ditolak] Password panitia salah!");
            return;
        }

        List<Pendaftaran> daftar = service.ambilSemuaPendaftaran();
        if (daftar.isEmpty()) {
            System.out.println("Belum ada data pendaftaran.");
            return;
        }
        for (Pendaftaran p : daftar) {
            System.out.println("- " + p.getIdPendaftaran() + " | Rombel: " + p.getPeserta().getNamaRombel()
                    + " (" + p.getPeserta().getNamaTim() + ") | Total: "
                    + Pendaftaran.formatRupiah(p.hitungTotalBiaya()) + " | Status: " + p.getStatusBayar());
        }

        System.out.print("\nMasukkan ID Registrasi yang diverifikasi (contoh: REG-001): ");
        String idReg = scanner.nextLine().trim();
        System.out.print("Setujui pembayaran menjadi LUNAS? (y/n): ");
        boolean setuju = "y".equalsIgnoreCase(scanner.nextLine().trim());
        try {
            service.verifikasiPembayaran(idReg, setuju);
            System.out.println("[Sukses] Status registrasi " + idReg.toUpperCase() + " diperbarui!");
        } catch (IslException e) {
            System.out.println("[Gagal] " + e.getMessage());
        }
    }

    private static void tampilkanDaftarPesertaPerLomba(Scanner scanner) {
        System.out.println("\n--- [DAFTAR PESERTA PER CABANG LOMBA] ---");
        tampilkanDaftarLomba();
        System.out.print("Masukkan ID Lomba yang ingin dilihat (contoh: L01): ");
        String idLomba = scanner.nextLine().trim();
        try {
            CabangLomba target = cariLombaById(idLomba);
            System.out.println("\nPeserta Cabang: " + target.getNamaLomba() + " (" + target.getIdLomba() + ")");
            boolean ada = false;
            for (Pendaftaran p : service.ambilSemuaPendaftaran()) {
                if ("DITOLAK".equals(p.getStatusBayar())) {
                    continue;
                }
                if (p.getDaftarLombaDipilih().contains(target)) {
                    ada = true;
                    System.out.println("- [" + p.getIdPendaftaran() + "] " + p.getPeserta().getNamaRombel()
                            + " | Tim: " + p.getPeserta().getNamaTim()
                            + " | Status: " + p.getStatusBayar());
                }
            }
            if (!ada) {
                System.out.println("(Belum ada tim terdaftar pada cabang ini)");
            }
        } catch (IslException e) {
            System.out.println("[Gagal] " + e.getMessage());
        }
    }

    private static void tampilkanRingkasanDanKas() {
        System.out.println("\n=============================================================");
        System.out.println("            REKAPITULASI PENDAFTARAN & KAS ISL 2026");
        System.out.println("=============================================================");
        for (Pendaftaran p : service.ambilSemuaPendaftaran()) {
            p.cetakRingkasan();
            System.out.println("-------------------------------------------------------------");
        }
        System.out.println("REKAP TIM PER CABANG LOMBA (TERURUT):");
        for (Map.Entry<String, Long> entry : service.rekapJumlahTimPerLomba().entrySet()) {
            System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " tim");
        }
        System.out.println("TOTAL PEMASUKAN KAS (STATUS LUNAS): "
                + Pendaftaran.formatRupiah(service.hitungTotalKasLunas()));
    }

    public static CabangLomba cariLombaById(String idLomba) throws IslException {
        for (CabangLomba lomba : daftarLomba) {
            if (lomba.getIdLomba().equalsIgnoreCase(idLomba)) {
                return lomba;
            }
        }
        throw new IslException(
                IslException.Kode.DATA_TIDAK_DITEMUKAN,
                "Cabang lomba dengan ID '" + idLomba + "' tidak ditemukan!",
                String.valueOf(idLomba)
        );
    }

    private static String buatIdRegistrasi() {
        return String.format("REG-%03d", nomorUrutReg++);
    }
}
