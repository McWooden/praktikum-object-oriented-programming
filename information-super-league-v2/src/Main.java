import exception.IslException;
import model.lomba.CabangLomba;
import model.transaksi.Pendaftaran;
import model.user.Panitia;
import model.user.PerwakilanRombel;
import payment.BayarDana;
import payment.BayarTunai;
import payment.Pembayaran;
import repository.PendaftaranRepository;
import service.PendaftaranService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final ArrayList<CabangLomba> daftarLomba = new ArrayList<>();
    private static final PendaftaranRepository repository = new PendaftaranRepository();
    private static final PendaftaranService service = new PendaftaranService(repository);

    private static final Scanner scanner = new Scanner(System.in);
    private static int regCounter = 1;

    public static void main(String[] args) {
        inisialisasiDataAwal();

        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            System.out.print("Pilih opsi menu (0-5): ");
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> lihatDaftarLomba();
                case "2" -> daftarkanTimRombel();
                case "3" -> verifikasiPembayaranPanitia();
                case "4" -> lihatPesertaPerLomba();
                case "5" -> lihatRekapitulasiKas();
                case "0" -> {
                    System.out.println("\nTerima kasih telah menggunakan Sistem Pendaftaran ISL 2026!");
                    berjalan = false;
                }
                default -> System.out.println("\n[Peringatan] Pilihan tidak valid. Silakan coba lagi.");
            }

            if (berjalan) {
                System.out.print("\nTekan [ENTER] untuk kembali ke menu utama...");
                scanner.nextLine();
            }
        }
    }

    private static void tampilkanMenu() {
        System.out.println("\n==================================================");
        System.out.println("   ___  ____  _     ");
        System.out.println("  |_ _|/ ___|| |    ");
        System.out.println("   | | \\___ \\| |    ");
        System.out.println("   | |  ___) | |___ ");
        System.out.println("  |___||____/|_____|  2026");
        System.out.println("--------------------------------------------------");
        System.out.println("Siap tanding di Information Super League 2026?");
        System.out.println("Daftar lomba, cek kuota, sampai bayar—semua beres");
        System.out.println("dari satu tempat. Mau ngapain hari ini?");
        System.out.println("==================================================");
        System.out.println("1. Lihat Daftar 7 Cabang Lomba & Kuota");
        System.out.println("2. Daftarkan Tim Perwakilan Rombel (Fitur 1)");
        System.out.println("3. Verifikasi Pembayaran Panitia (Fitur 2)");
        System.out.println("4. Lihat Daftar Peserta per Cabang Lomba");
        System.out.println("5. Lihat Ringkasan Transaksi & Total Kas Lunas");
        System.out.println("0. Keluar");
        System.out.println("==================================================");
    }

    private static void lihatDaftarLomba() {
        System.out.println("\n--- [DAFTAR CABANG LOMBA RESMI ISL 2026] ---");
        for (CabangLomba l : daftarLomba) {
            l.displayInfo();
        }
        System.out.println("--------------------------------------------------");
        System.out.println("* Paket Bundling Rombel: Rp250.000 (Semua 7 Cabang Lomba)");
    }

    private static void daftarkanTimRombel() {
        System.out.println("\n--- [PENDAFTARAN TIM PERWAKILAN ROMBEL] ---");
        try {
            PerwakilanRombel peserta = bacaProfilPerwakilan();
            String regId = String.format("REG-%03d", regCounter);
            String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

            boolean isBundling = pilihSkemaBundling();
            Pendaftaran pendaftaran = new Pendaftaran(regId, peserta, isBundling, tanggal);

            isiPilihanLomba(pendaftaran, isBundling);
            prosesPembayaranDanSimpan(pendaftaran);
        } catch (IslException | IllegalArgumentException e) {
            System.out.println("\n[Gagal] " + e.getMessage());
        }
    }

    private static PerwakilanRombel bacaProfilPerwakilan() {
        System.out.print("Nama Ketua Tim : ");
        String namaKetua = scanner.nextLine().trim();
        System.out.print("Asal Rombel    : ");
        String rombel = scanner.nextLine().trim();
        System.out.print("Nama Tim       : ");
        String namaTim = scanner.nextLine().trim();
        System.out.print("Kontak (WA)    : ");
        String kontak = scanner.nextLine().trim();
        String regId = String.format("REG-%03d", regCounter);
        return new PerwakilanRombel("P-" + regId, namaKetua, "123", rombel, namaTim, kontak);
    }

    private static boolean pilihSkemaBundling() {
        System.out.println("\nPilih Skema Pendaftaran:");
        System.out.println("1. Cabang Lomba Satuan");
        System.out.println("2. Paket Bundling Rombel (Rp250.000 - Semua Lomba)");
        System.out.print("Pilihan (1/2): ");
        return "2".equals(scanner.nextLine().trim());
    }

    private static void isiPilihanLomba(Pendaftaran pendaftaran, boolean isBundling)
            throws IslException {
        if (isBundling) {
            for (CabangLomba l : daftarLomba) {
                pendaftaran.tambahLomba(l);
            }
            System.out.println("[Info] Seluruh 7 cabang lomba otomatis dimasukkan ke Paket Bundling.");
            return;
        }

        lihatDaftarLomba();
        boolean tambahLagi = true;
        while (tambahLagi) {
            System.out.print("Masukkan ID Lomba yang dipilih (contoh: L01): ");
            String idLomba = scanner.nextLine().trim();
            try {
                CabangLomba lomba = cariLombaById(idLomba);
                boolean ditambahkan = pendaftaran.tambahLomba(lomba);
                if (ditambahkan) {
                    System.out.println("[Ok] " + lomba.getNamaLomba() + " ditambahkan.");
                } else {
                    System.out.println("[Info] " + lomba.getNamaLomba() + " sudah dipilih sebelumnya.");
                }
            } catch (IslException e) {
                System.out.println("[Gagal] " + e.getMessage());
            }
            System.out.print("Tambah cabang lomba lain? (y/n): ");
            tambahLagi = "y".equalsIgnoreCase(scanner.nextLine().trim());
        }
    }

    private static void prosesPembayaranDanSimpan(Pendaftaran pendaftaran) throws IslException {
        System.out.printf("\nTotal Tagihan: Rp%,d%n", pendaftaran.hitungTotalBiaya());
        System.out.println("Metode Pembayaran:");
        System.out.println("1. Transfer DANA (085809128734 a.n. Nabila)");
        System.out.println("2. Tunai / Cash (Panitia: Fauzan)");
        System.out.print("Pilih metode (1/2): ");
        String pilBayar = scanner.nextLine().trim();

        Pembayaran metode = "1".equals(pilBayar) ? new BayarDana() : new BayarTunai();
        System.out.print("Masukkan Nomor Referensi / Bukti Bayar: ");
        String bukti = scanner.nextLine().trim();

        if (service.daftarkanPeserta(pendaftaran, metode, bukti)) {
            regCounter++;
            System.out.println("\n[Sukses] Pendaftaran berhasil dicatat!");
            pendaftaran.displayTransaksi();
        } else {
            System.out.println("\n[Gagal] Pembayaran tidak valid (total tagihan nol).");
        }
    }

    private static void verifikasiPembayaranPanitia() {
        System.out.println("\n--- [VERIFIKASI PEMBAYARAN PANITIA] ---");
        Panitia panitia = new Panitia("PNT-01", "Fauzan Fahmi Basyir", "panitia123", "Bendahara");
        System.out.print("Masukkan Password Panitia (default: panitia123): ");
        if (!panitia.login(scanner.nextLine().trim())) {
            System.out.println("[Gagal] Password panitia salah!");
            return;
        }

        if (service.getSemuaPendaftaran().isEmpty()) {
            System.out.println("Belum ada data pendaftaran.");
            return;
        }

        for (Pendaftaran p : service.getSemuaPendaftaran()) {
            System.out.printf("- %s | Rombel: %s (%s) | Total: Rp%,d | Status: %s%n",
                    p.getIdPendaftaran(), p.getPeserta().getNamaRombel(),
                    p.getPeserta().getNamaTim(), p.hitungTotalBiaya(), p.getStatusBayar());
        }

        try {
            System.out.print("\nMasukkan ID Registrasi yang diverifikasi (contoh: REG-001): ");
            String id = scanner.nextLine().trim();
            System.out.print("Setujui pembayaran menjadi LUNAS? (y/n): ");
            boolean setuju = "y".equalsIgnoreCase(scanner.nextLine().trim());

            service.verifikasiPembayaran(id, setuju);
            System.out.println("[Sukses] Status registrasi " + id + " diperbarui!");
        } catch (IslException e) {
            System.out.println("[Gagal] " + e.getMessage());
        }
    }

    private static void lihatPesertaPerLomba() {
        System.out.println("\n--- [DAFTAR PESERTA PER CABANG LOMBA] ---");
        lihatDaftarLomba();
        System.out.print("Masukkan ID Lomba yang ingin dilihat (contoh: L01): ");
        String idLomba = scanner.nextLine().trim();

        CabangLomba lomba;
        try {
            lomba = cariLombaById(idLomba);
        } catch (IslException e) {
            System.out.println("[Gagal] " + e.getMessage());
            return;
        }

        System.out.println("\nPESERTA LOMBA: " + lomba.getNamaLomba().toUpperCase());
        int no = 1;
        for (Pendaftaran p : service.getSemuaPendaftaran()) {
            for (CabangLomba cl : p.getDaftarLombaDipilih()) {
                if (cl.getIdLomba().equalsIgnoreCase(idLomba)) {
                    System.out.println(no++ + ". [" + p.getIdPendaftaran() + "] Rombel "
                            + p.getPeserta().getNamaRombel() + " - Tim " + p.getPeserta().getNamaTim()
                            + " (" + p.getStatusBayar() + ")");
                }
            }
        }
        if (no == 1) System.out.println("(Belum ada peserta terdaftar)");
    }

    private static void lihatRekapitulasiKas() {
        System.out.println("\n==================================================");
        System.out.println("     REKAPITULASI PENDAFTARAN & KAS ISL 2026");
        System.out.println("==================================================");
        for (Pendaftaran p : service.getSemuaPendaftaran()) {
            p.displayTransaksi();
        }
        System.out.println("REKAP TIM PER CABANG LOMBA (TERURUT):");
        for (Map.Entry<String, Long> entry : service.rekapJumlahTimPerLomba().entrySet()) {
            System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " tim");
        }
        System.out.printf("TOTAL PEMASUKAN KAS (STATUS LUNAS): Rp%,d%n", service.hitungTotalKasLunas());
    }

    private static CabangLomba cariLombaById(String id) throws IslException {
        for (CabangLomba l : daftarLomba) {
            if (l.getIdLomba().equalsIgnoreCase(id)) return l;
        }
        throw new IslException("Cabang Lomba dengan ID '" + id + "' tidak ditemukan.");
    }

    private static void inisialisasiDataAwal() {
        daftarLomba.add(new CabangLomba("L01", "Futsal", 80000, 12));
        daftarLomba.add(new CabangLomba("L02", "Badminton (Ganda Putra/Putri)", 40000, 16));
        daftarLomba.add(new CabangLomba("L03", "Mobile Legends", 50000, 16));
        daftarLomba.add(new CabangLomba("L04", "PlayStation (PS)", 20000, 16));
        daftarLomba.add(new CabangLomba("L05", "Hackathon", 40000, 10));
        daftarLomba.add(new CabangLomba("L06", "Capture The Flag (CTF)", 20000, 15));
        daftarLomba.add(new CabangLomba("L07", "Crimping Kabel", 10000, 20));

        try {
            PerwakilanRombel contohTim = new PerwakilanRombel("P-001", "Raka", "123", "TI-25-A", "Garuda TI", "08123456789");
            Pendaftaran contohReg = new Pendaftaran("REG-001", contohTim, false, "11-11-2026");
            contohReg.tambahLomba(daftarLomba.get(0));
            service.daftarkanPeserta(contohReg, new BayarDana(), "TRX-DANA-001");
            regCounter = 2;
        } catch (IslException e) {
            throw new IllegalStateException("Gagal inisialisasi data awal ISL 2026", e);
        }
    }
}
