package util;

/**
 * Helper untuk menampilkan header ASCII dan menu utama aplikasi.
 */
public class MenuView {

    public static void tampilkanMenu(long jumlahPending) {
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
        System.out.println("3. Verifikasi Pembayaran Panitia (" + jumlahPending + " Pending)");
        System.out.println("4. Lihat Daftar Peserta per Cabang Lomba");
        System.out.println("5. Lihat Ringkasan Transaksi & Total Kas Lunas");
        System.out.println("0. Keluar");
        System.out.println("==================================================");
    }
}
