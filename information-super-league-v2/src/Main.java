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

    void main() {
        regCounter = DataSeeder.inisialisasi(daftarLomba, service);

        boolean berjalan = true;
        while (berjalan) {
            long jumlahPending = service.getSemuaPendaftaran().stream()
                    .filter(p -> "PENDING".equals(p.getStatusBayar()))
                    .count();
            MenuView.tampilkanMenu(jumlahPending);
            IO.print("Pilih opsi menu (0-5): ");
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> lihatDaftarLomba();
                case "2" -> daftarkanTimRombel();
                case "3" -> verifikasiPembayaranPanitia();
                case "4" -> lihatPesertaPerLomba();
                case "5" -> lihatRekapitulasiKas();
                case "0" -> {
                    IO.println("\nTerima kasih telah menggunakan Sistem Pendaftaran ISL 2026!");
                    berjalan = false;
                }
                default -> IO.println("\n[Peringatan] Pilihan tidak valid. Silakan coba lagi.");
            }

            if (berjalan) {
                IO.print("\nTekan [ENTER] untuk kembali ke menu utama...");
                scanner.nextLine();
            }
        }
    }

    private static void tampilkanMenu() {
        IO.println("\n==================================================");
        IO.println("\u001B[0;97m▄▓▀▀▄\u001B[0;37m              \u001B[0;97m▄▄▄▄▄\u001B[0;37m       \u001B[0m");
        IO.println("\u001B[0;97m▀▀▀▀▀\u001B[0;37m \u001B[0;97m▄▄▄▓█▀▀█▓█▓█\u001B[0;37m \u001B[0;97m█▓\u001B[0;97;47m▀\u001B[0;97m██\u001B[0;37m       \u001B[0m");
        IO.println("\u001B[0;97;47m▓\u001B[0;97m█\u001B[0;97;47m▀▀▓\u001B[0;37m \u001B[0;97;47m▄█▀▀▓\u001B[0;37m  \u001B[0;97;47m▒▀▀▀▓\u001B[0;37m \u001B[0;97;47m▓\u001B[0;97m█\u001B[0;97;47m▀▀▓\u001B[0;37m       \u001B[0m");
        IO.println("\u001B[0;97;47m▒\u001B[0;37m██\u001B[0;97;47m▄▒\u001B[0;37m \u001B[0;97;47m▓\u001B[0;37m█\u001B[0;97;47m▀\u001B[0;37m█\u001B[0;97;47m▒\u001B[0;37m▄       \u001B[0;97;47m▒\u001B[0;37m██\u001B[0;97;47m▄▒\u001B[0;37m       \u001B[0m");
        IO.println("\u001B[0;37m▀▀██▌  ▀██████▀▀▀▄ ▀▀██▌       \u001B[0m");
        IO.println("\u001B[0;94;44m░\u001B[0;34m█▄▄█\u001B[0;37m       ▀\u001B[0;34m▄▄██▄\u001B[0;37m \u001B[0;94;44m░\u001B[0;34m█▄▄\u001B[0;37m        \u001B[0m");
        IO.println("\u001B[0;94;44m▒▄\u001B[0;34m█\u001B[0;94;44m▀▐\u001B[0;37m \u001B[0;34m▐\u001B[0;94;44m▀\u001B[0;34m█\u001B[0;94;44m▄▓\u001B[0;37m  \u001B[0;94;44m▒\u001B[0;34m██\u001B[0;94;44m▀▒\u001B[0;37m \u001B[0;94;44m▒▄\u001B[0;34m█\u001B[0;94;44m▀\u001B[0;34m▌\u001B[0;37m  \u001B[0;34m▐█\u001B[0;94;44m▄▄\u001B[0;34m▌\u001B[0m");
        IO.println("\u001B[0;94;44m▓\u001B[0;94m██\u001B[0;94;44m▌▐\u001B[0;37m \u001B[0;94;44m█▌▄▓\u001B[0;94m█\u001B[0;37m  \u001B[0;94;44m▓\u001B[0;94m█\u001B[0;94;44m▄▄▓\u001B[0;37m \u001B[0;94;44m▓\u001B[0;94m██\u001B[0;94;44m▌▐\u001B[0;37m  \u001B[0;94;44m▓▐▓\u001B[0;94m█\u001B[0;94;44m▓\u001B[0m");
        IO.println("\u001B[0;94m██\u001B[0;94;44m▀\u001B[0;94m██\u001B[0;37m \u001B[0;94m▓████▄▄██\u001B[0;94;44m▄\u001B[0;94m█▀\u001B[0;37m \u001B[0;94m▀█\u001B[0;94;44m▀\u001B[0;94m██▄▄█\u001B[0;94;44m▄\u001B[0;94m██▀\u001B[0m");
        IO.println("Siap tanding di Information Super League?");
        IO.println("1. Lihat Daftar 7 Cabang Lomba & Kuota");
        IO.println("2. Daftarkan Tim Perwakilan Rombel (Fitur 1)");
        long jumlahPending = service.getSemuaPendaftaran().stream()
                .filter(p -> "PENDING".equals(p.getStatusBayar()))
                .count();
        IO.println("3. Verifikasi Pembayaran Panitia (" + jumlahPending + " Pending)");
        IO.println("4. Lihat Daftar Peserta per Cabang Lomba");
        IO.println("5. Lihat Ringkasan Transaksi & Total Kas Lunas");
        IO.println("0. Keluar");
        IO.println("==================================================");
    }

    private static void lihatDaftarLomba() {
        IO.println("\n--- [PILIH ARENA TANDINGMU DI ISL 2026!] ---");
        for (CabangLomba l : daftarLomba) {
            l.displayInfo();
        }
        IO.println("--------------------------------------------------");
        IO.println("Mau borong semua 7 lomba buat satu rombel?");
        IO.println("Cukup Rp250.000 aja—lebih hemat, tinggal gas!");
    }

    private static void daftarkanTimRombel() {
        IO.println("\n--- [PENDAFTARAN TIM PERWAKILAN ROMBEL] ---");
        try {
            PerwakilanRombel peserta = bacaProfilPerwakilan();
            String regId = String.format("REG-%03d", regCounter);
            String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

            boolean isBundling = pilihSkemaBundling();
            Pendaftaran pendaftaran = new Pendaftaran(regId, peserta, isBundling, tanggal);

            isiPilihanLomba(pendaftaran, isBundling);
            prosesPembayaranDanSimpan(pendaftaran);
        } catch (IslException | IllegalArgumentException e) {
            IO.println("\n[Gagal] " + e.getMessage());
        }
    }

    private static String bacaTeksWajib(String prompt) {
        while (true) {
            IO.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isBlank()) return input;
            IO.println("[Peringatan] Input tidak boleh kosong, silakan ulangi.");
        }
    }

    private static String bacaAngkaWajib(String prompt) {
        while (true) {
            IO.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.matches("\\d+")) return input;
            IO.println("[Peringatan] Masukkan angka saja, silakan ulangi.");
        }
    }

    private static PerwakilanRombel bacaProfilPerwakilan() {
        String namaKetua = bacaTeksWajib("Nama Ketua Tim            : ");
        String angkatan = bacaAngkaWajib("Angkatan (angka, cth 2025): ");
        String rombel = bacaAngkaWajib("Rombel (angka, cth 1)     : ");
        String asalRombel = angkatan + " - Rombel " + rombel;
        String namaTim = bacaTeksWajib("Nama Tim                  : ");
        String kontak = bacaTeksWajib("Kontak (WA)               : ");
        String regId = String.format("REG-%03d", regCounter);
        return new PerwakilanRombel("P-" + regId, namaKetua, "123", asalRombel, namaTim, kontak);
    }

    private static boolean pilihSkemaBundling() {
        IO.println("\nPilih Skema Pendaftaran:");
        IO.println("1. Cabang Lomba Satuan");
        IO.println("2. Paket Bundling Rombel (Rp250.000 - Semua Lomba)");
        while (true) {
            IO.print("Pilihan (1/2): ");
            String pilihan = scanner.nextLine().trim();
            if ("1".equals(pilihan)) return false;
            if ("2".equals(pilihan)) return true;
            IO.println("[Peringatan] Pilihan tidak valid! Masukkan 1 atau 2.");
        }
    }

    private static void isiPilihanLomba(Pendaftaran pendaftaran, boolean isBundling)
            throws IslException {
        if (isBundling) {
            for (CabangLomba l : daftarLomba) {
                pendaftaran.tambahLomba(l);
            }
            IO.println("[Info] Seluruh 7 cabang lomba otomatis dimasukkan ke Paket Bundling.");
            return;
        }

        lihatDaftarLomba();
        while (true) {
            IO.print("Masukkan ID Lomba yang dipilih (contoh: L01): ");
            String idLomba = scanner.nextLine().trim();
            try {
                CabangLomba lomba = cariLombaById(idLomba);
                boolean ditambahkan = pendaftaran.tambahLomba(lomba);
                if (ditambahkan) {
                    IO.println("[Ok] " + lomba.getNamaLomba() + " ditambahkan.");
                } else {
                    IO.println("[Info] " + lomba.getNamaLomba() + " sudah dipilih sebelumnya.");
                }
            } catch (IslException e) {
                IO.println("[Gagal] " + e.getMessage());
            }

            if (pendaftaran.getDaftarLombaDipilih().isEmpty()) {
                IO.println("[Peringatan] Minimal pilih 1 cabang lomba terlebih dahulu.");
                continue;
            }
            while (true) {
                IO.print("Tambah cabang lomba lain? (y/n): ");
                String lanjut = scanner.nextLine().trim();
                if ("y".equalsIgnoreCase(lanjut)) break;
                if ("n".equalsIgnoreCase(lanjut)) return;
                IO.println("[Peringatan] Ketik y atau n.");
            }
        }
    }

    private static void prosesPembayaranDanSimpan(Pendaftaran pendaftaran) throws IslException {
        IO.print(String.format("\nTotal Tagihan: Rp%,d%n", pendaftaran.hitungTotalBiaya()));
        IO.println("Metode Pembayaran:");
        IO.println("1. Transfer DANA (085809128734 a.n. Nabila)");
        IO.println("2. Tunai / Cash (Panitia: Fauzan)");

        Pembayaran metode;
        while (true) {
            IO.print("Pilih metode (1/2): ");
            String pilBayar = scanner.nextLine().trim();
            if ("1".equals(pilBayar)) {
                metode = new BayarDana();
                break;
            } else if ("2".equals(pilBayar)) {
                metode = new BayarTunai();
                break;
            }
            IO.println("[Peringatan] Metode tidak valid! Pilih 1 (DANA) atau 2 (Tunai).");
        }
        String bukti = bacaTeksWajib("Masukkan Nomor Referensi / Bukti Bayar: ");

        if (service.daftarkanPeserta(pendaftaran, metode, bukti)) {
            regCounter++;
            IO.println("\n[Sukses] Pendaftaran berhasil dicatat!");
            pendaftaran.displayTransaksi();
        } else {
            IO.println("\n[Gagal] Pembayaran tidak valid (total tagihan nol).");
        }
    }

    private static void verifikasiPembayaranPanitia() {
        IO.println("\n--- [VERIFIKASI PEMBAYARAN PANITIA] ---");
        Panitia panitia = new Panitia("PNT-01", "Fauzan Fahmi Basyir", "panitia123", "Bendahara");
        IO.print("Masukkan Password Panitia (default: panitia123): ");
        if (!panitia.login(scanner.nextLine().trim())) {
            IO.println("[Gagal] Password panitia salah!");
            return;
        }

        if (service.getSemuaPendaftaran().isEmpty()) {
            IO.println("Belum ada data pendaftaran.");
            return;
        }

        for (Pendaftaran p : service.getSemuaPendaftaran()) {
            IO.print(String.format("- %s | Rombel: %s (%s) | Total: Rp%,d | Status: %s%n",
                    p.getIdPendaftaran(), p.getPeserta().getNamaRombel(),
                    p.getPeserta().getNamaTim(), p.hitungTotalBiaya(), p.getStatusBayar()));
        }

        try {
            IO.print("\nMasukkan ID Registrasi yang diverifikasi (contoh: REG-001): ");
            String id = scanner.nextLine().trim();
            boolean setuju;
            while (true) {
                IO.print("Setujui pembayaran menjadi LUNAS? (y/n): ");
                String jawab = scanner.nextLine().trim();
                if ("y".equalsIgnoreCase(jawab)) {
                    setuju = true;
                    break;
                } else if ("n".equalsIgnoreCase(jawab)) {
                    setuju = false;
                    break;
                }
                IO.println("[Peringatan] Pilihan tidak valid! Ketik y atau n.");
            }

            service.verifikasiPembayaran(id, setuju);
            IO.println("[Sukses] Status registrasi " + id + " diperbarui!");
        } catch (IslException e) {
            IO.println("[Gagal] " + e.getMessage());
        }
    }

    private static void lihatPesertaPerLomba() {
        IO.println("\n--- [DAFTAR PESERTA PER CABANG LOMBA] ---");
        Map<String, Long> rekap = service.rekapJumlahTimPerLomba();
        for (CabangLomba l : daftarLomba) {
            long terisi = rekap.getOrDefault(l.getNamaLomba(), 0L);
            long totalKuota = terisi + l.getKuota();
            IO.print(String.format("\n[%s] %-32s | Tim: %d/%d%n",
                    l.getIdLomba(), l.getNamaLomba(), terisi, totalKuota));

            int no = 1;
            for (Pendaftaran p : service.getSemuaPendaftaran()) {
                for (CabangLomba cl : p.getDaftarLombaDipilih()) {
                    if (cl.getIdLomba().equalsIgnoreCase(l.getIdLomba())) {
                        IO.println("  " + no++ + ". [" + p.getPeserta().getNamaRombel()
                                + "] Tim " + p.getPeserta().getNamaTim()
                                + " (" + p.getStatusBayar() + ")");
                    }
                }
            }
            if (no == 1) {
                IO.println("  (Belum ada peserta terdaftar)");
            }
        }
    }

    private static void lihatRekapitulasiKas() {
        IO.println("\n==================================================");
        IO.println("     RINGKASAN TRANSAKSI & KAS ISL 2026");
        IO.println("==================================================");
        for (Pendaftaran p : service.getSemuaPendaftaran()) {
            IO.print(String.format("- [%s] %-16s | Rp%,-8d | %s | Tim %s%n",
                    p.getIdPendaftaran(), p.getPeserta().getNamaRombel(),
                    p.hitungTotalBiaya(), p.getStatusBayar(), p.getPeserta().getNamaTim()));
        }
        IO.println("--------------------------------------------------");
        IO.println("REKAP TIM PER CABANG LOMBA (TERURUT):");
        for (Map.Entry<String, Long> entry : service.rekapJumlahTimPerLomba().entrySet()) {
            IO.println("- " + entry.getKey() + ": " + entry.getValue() + " tim");
        }
        IO.print(String.format("TOTAL PEMASUKAN KAS (STATUS LUNAS): Rp%,d%n", service.hitungTotalKasLunas()));

        IO.print("\nMasukkan Kode Registrasi untuk lihat detail (kosongkan untuk kembali): ");
        String kode = scanner.nextLine().trim();
        if (kode.isEmpty()) {
            return;
        }
        try {
            Pendaftaran detail = repository.ambil(kode);
            IO.println("\n--- [DETAIL TRANSAKSI " + detail.getIdPendaftaran() + "] ---");
            detail.displayTransaksi();
        } catch (IslException e) {
            IO.println("[Gagal] " + e.getMessage());
        }
    }

    private static CabangLomba cariLombaById(String id) throws IslException {
        for (CabangLomba l : daftarLomba) {
            if (l.getIdLomba().equalsIgnoreCase(id)) return l;
        }
        throw new IslException("Cabang Lomba dengan ID '" + id + "' tidak ditemukan.");
    }
}
