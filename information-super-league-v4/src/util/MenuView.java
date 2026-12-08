package util;

/**
 * Helper untuk menampilkan header ASCII dan menu utama aplikasi.
 */
public class MenuView {

    public static void tampilkanMenu(long jumlahPending) {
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
        IO.println("3. Verifikasi Pembayaran Panitia (" + jumlahPending + " Pending)");
        IO.println("4. Lihat Daftar Peserta per Cabang Lomba");
        IO.println("5. Lihat Ringkasan Transaksi & Total Kas Lunas");
        IO.println("6. Setup Data Seed (Muat / Kosongkan Peserta)");
        IO.println("0. Keluar");
        IO.println("==================================================");
    }
}
