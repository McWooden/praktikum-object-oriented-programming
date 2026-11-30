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
import util.DataSeeder;
import util.MenuView;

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
        regCounter = DataSeeder.inisialisasi(daftarLomba, service);

        boolean berjalan = true;
        while (berjalan) {
            long jumlahPending = service.getSemuaPendaftaran().stream()
                    .filter(p -> "PENDING".equals(p.getStatusBayar()))
                    .count();
            MenuView.tampilkanMenu(jumlahPending);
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
        System.out.println("\u001B[0;97m▄▓▀▀▄\u001B[0;37m              \u001B[0;97m▄▄▄▄▄\u001B[0;37m       \u001B[0m");
        System.out.println("\u001B[0;97m▀▀▀▀▀\u001B[0;37m \u001B[0;97m▄▄▄▓█▀▀█▓█▓█\u001B[0;37m \u001B[0;97m█▓\u001B[0;97;47m▀\u001B[0;97m██\u001B[0;37m       \u001B[0m");
        System.out.println("\u001B[0;97;47m▓\u001B[0;97m█\u001B[0;97;47m▀▀▓\u001B[0;37m \u001B[0;97;47m▄█▀▀▓\u001B[0;37m  \u001B[0;97;47m▒▀▀▀▓\u001B[0;37m \u001B[0;97;47m▓\u001B[0;97m█\u001B[0;97;47m▀▀▓\u001B[0;37m       \u001B[0m");
        System.out.println("\u001B[0;97;47m▒\u001B[0;37m██\u001B[0;97;47m▄▒\u001B[0;37m \u001B[0;97;47m▓\u001B[0;37m█\u001B[0;97;47m▀\u001B[0;37m█\u001B[0;97;47m▒\u001B[0;37m▄       \u001B[0;97;47m▒\u001B[0;37m██\u001B[0;97;47m▄▒\u001B[0;37m       \u001B[0m");
        System.out.println("\u001B[0;37m▀▀██▌  ▀██████▀▀▀▄ ▀▀██▌       \u001B[0m");
        System.out.println("\u001B[0;94;44m░\u001B[0;34m█▄▄█\u001B[0;37m       ▀\u001B[0;34m▄▄██▄\u001B[0;37m \u001B[0;94;44m░\u001B[0;34m█▄▄\u001B[0;37m        \u001B[0m");
        System.out.println("\u001B[0;94;44m▒▄\u001B[0;34m█\u001B[0;94;44m▀▐\u001B[0;37m \u001B[0;34m▐\u001B[0;94;44m▀\u001B[0;34m█\u001B[0;94;44m▄▓\u001B[0;37m  \u001B[0;94;44m▒\u001B[0;34m██\u001B[0;94;44m▀▒\u001B[0;37m \u001B[0;94;44m▒▄\u001B[0;34m█\u001B[0;94;44m▀\u001B[0;34m▌\u001B[0;37m  \u001B[0;34m▐█\u001B[0;94;44m▄▄\u001B[0;34m▌\u001B[0m");
        System.out.println("\u001B[0;94;44m▓\u001B[0;94m██\u001B[0;94;44m▌▐\u001B[0;37m \u001B[0;94;44m█▌▄▓\u001B[0;94m█\u001B[0;37m  \u001B[0;94;44m▓\u001B[0;94m█\u001B[0;94;44m▄▄▓\u001B[0;37m \u001B[0;94;44m▓\u001B[0;94m██\u001B[0;94;44m▌▐\u001B[0;37m  \u001B[0;94;44m▓▐▓\u001B[0;94m█\u001B[0;94;44m▓\u001B[0m");
        System.out.println("\u001B[0;94m██\u001B[0;94;44m▀\u001B[0;94m██\u001B[0;37m \u001B[0;94m▓████▄▄██\u001B[0;94;44m▄\u001B[0;94m█▀\u001B[0;37m \u001B[0;94m▀█\u001B[0;94;44m▀\u001B[0;94m██▄▄█\u001B[0;94;44m▄\u001B[0;94m██▀\u001B[0m");
        System.out.println("Siap tanding di Information Super League?");
        System.out.println("1. Lihat Daftar 7 Cabang Lomba & Kuota");
        System.out.println("2. Daftarkan Tim Perwakilan Rombel (Fitur 1)");
        long jumlahPending = service.getSemuaPendaftaran().stream()
                .filter(p -> "PENDING".equals(p.getStatusBayar()))
                .count();
        System.out.println("3. Verifikasi Pembayaran Panitia (" + jumlahPending + " Pending)");
        System.out.println("4. Lihat Daftar Peserta per Cabang Lomba");
        System.out.println("5. Lihat Ringkasan Transaksi & Total Kas Lunas");
        System.out.println("0. Keluar");
        System.out.println("==================================================");
    }

    private static void lihatDaftarLomba() {
        System.out.println("\n--- [PILIH ARENA TANDINGMU DI ISL 2026!] ---");
        for (CabangLomba l : daftarLomba) {
            l.displayInfo();
        }
        System.out.println("--------------------------------------------------");
        System.out.println("Mau borong semua 7 lomba buat satu rombel?");
        System.out.println("Cukup Rp250.000 aja—lebih hemat, tinggal gas!");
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
        System.out.print("Nama Ketua Tim            : ");
        String namaKetua = scanner.nextLine().trim();
        System.out.print("Angkatan (contoh: 2025)   : ");
        String angkatan = scanner.nextLine().trim();
        System.out.print("Rombel (contoh: Rombel 1) : ");
        String rombel = scanner.nextLine().trim();
        String asalRombel = angkatan + " - " + rombel;
        System.out.print("Nama Tim                  : ");
        String namaTim = scanner.nextLine().trim();
        System.out.print("Kontak (WA)               : ");
        String kontak = scanner.nextLine().trim();
        String regId = String.format("REG-%03d", regCounter);
        return new PerwakilanRombel("P-" + regId, namaKetua, "123", asalRombel, namaTim, kontak);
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
        Map<String, Long> rekap = service.rekapJumlahTimPerLomba();
        for (CabangLomba l : daftarLomba) {
            long terisi = rekap.getOrDefault(l.getNamaLomba(), 0L);
            long totalKuota = terisi + l.getKuota();
            System.out.printf("\n[%s] %-32s | Tim: %d/%d%n",
                    l.getIdLomba(), l.getNamaLomba(), terisi, totalKuota);

            int no = 1;
            for (Pendaftaran p : service.getSemuaPendaftaran()) {
                for (CabangLomba cl : p.getDaftarLombaDipilih()) {
                    if (cl.getIdLomba().equalsIgnoreCase(l.getIdLomba())) {
                        System.out.println("  " + no++ + ". [" + p.getPeserta().getNamaRombel()
                                + "] Tim " + p.getPeserta().getNamaTim()
                                + " (" + p.getStatusBayar() + ")");
                    }
                }
            }
            if (no == 1) {
                System.out.println("  (Belum ada peserta terdaftar)");
            }
        }
    }

    private static void lihatRekapitulasiKas() {
        System.out.println("\n==================================================");
        System.out.println("     RINGKASAN TRANSAKSI & KAS ISL 2026");
        System.out.println("==================================================");
        for (Pendaftaran p : service.getSemuaPendaftaran()) {
            System.out.printf("- [%s] %-16s | Rp%,-8d | %s | Tim %s%n",
                    p.getIdPendaftaran(), p.getPeserta().getNamaRombel(),
                    p.hitungTotalBiaya(), p.getStatusBayar(), p.getPeserta().getNamaTim());
        }
        System.out.println("--------------------------------------------------");
        System.out.println("REKAP TIM PER CABANG LOMBA (TERURUT):");
        for (Map.Entry<String, Long> entry : service.rekapJumlahTimPerLomba().entrySet()) {
            System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " tim");
        }
        System.out.printf("TOTAL PEMASUKAN KAS (STATUS LUNAS): Rp%,d%n", service.hitungTotalKasLunas());

        System.out.print("\nMasukkan Kode Registrasi untuk lihat detail (kosongkan untuk kembali): ");
        String kode = scanner.nextLine().trim();
        if (kode.isEmpty()) {
            return;
        }
        try {
            Pendaftaran detail = repository.ambil(kode);
            System.out.println("\n--- [DETAIL TRANSAKSI " + detail.getIdPendaftaran() + "] ---");
            detail.displayTransaksi();
        } catch (IslException e) {
            System.out.println("[Gagal] " + e.getMessage());
        }
    }

    private static CabangLomba cariLombaById(String id) throws IslException {
        for (CabangLomba l : daftarLomba) {
            if (l.getIdLomba().equalsIgnoreCase(id)) return l;
        }
        throw new IslException("Cabang Lomba dengan ID '" + id + "' tidak ditemukan.");
    }
}
