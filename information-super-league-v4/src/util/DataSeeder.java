package util;

import exception.IslException;
import model.lomba.CabangLomba;
import model.transaksi.Pendaftaran;
import model.user.PerwakilanRombel;
import payment.BayarDana;
import payment.BayarTunai;
import service.PendaftaranService;

import java.util.List;

/**
 * Mengisi data awal cabang lomba dan contoh pendaftaran tim.
 */
public class DataSeeder {

    public static int inisialisasi(List<CabangLomba> daftarLomba, PendaftaranService service, boolean pakaiSeedPeserta) {
        daftarLomba.add(new CabangLomba("L01", "Futsal (5 Pemain + 5 Cadangan)", 80000, 6));
        daftarLomba.add(new CabangLomba("L02", "Badminton (2 Putra + 2 Putri)", 40000, 6));
        daftarLomba.add(new CabangLomba("L03", "Mobile Legends (5 Pemain)", 50000, 6));
        daftarLomba.add(new CabangLomba("L04", "PlayStation / PS (1 Orang)", 20000, 6));
        daftarLomba.add(new CabangLomba("L05", "Hackathon (1-5 Orang)", 40000, 6));
        daftarLomba.add(new CabangLomba("L06", "Capture The Flag / CTF (3 Orang)", 20000, 6));
        daftarLomba.add(new CabangLomba("L07", "Crimping Kabel (1 Orang)", 10000, 6));

        if (!pakaiSeedPeserta) {
            return 1;
        }

        try {
            Object[][] dataAwal = {
                // {rombel, ketua, namaTim, indexLomba, pakaiDana, lunas}
                {"2024 - Rombel 1", "Bima", "Pak Imam Maaf Kami Izin PBO Mau Tampil di ISL 2026", 4, false, true},
                {"2025 - Rombel 1", "Raka", "PETIR kata ko franz jadi singa sirkus atau singa liar", 4, true, false},
                {"2026 - Rombel 1", "Dika", "daftar pas JarkoM", 4, false, false},
                {"2024 - Rombel 2", "Nadia", "404 Brain Not Found", 4, true, true},

                {"2024 - Rombel 2", "Nadia", "fahri bilang nama timnya stigmaboy aja dan kita setuju", 5, true, true},
                {"2025 - Rombel 2", "Salsa", "WiWokDeTokNotOnleTokDeTok", 5, true, false},
                {"2026 - Rombel 2", "Tari", "Bismillah ACC Skripsi", 5, true, true},

                {"2024 - Rombel 1", "Bima", "Garuda FC", 0, false, true},
                {"2025 - Rombel 1", "Raka", "Elang Futsal", 0, true, false},
                {"2025 - Rombel 1", "Dimas", "Rajawali Futsal R1", 0, false, false},

                {"2024 - Rombel 2", "Nadia", "Shuttlecock Terbang", 1, true, true},
                {"2025 - Rombel 2", "Salsa", "Bulu Tangkis Santuy", 1, false, false},

                {"2024 - Rombel 1", "Bima", "Dark System Enjoyer", 2, true, true},
                {"2025 - Rombel 1", "Raka", "Lord Dicuri Terus", 2, false, true},
                {"2026 - Rombel 2", "Tari", "Midlaner Nyasar", 2, true, false},

                {"2024 - Rombel 2", "Nadia", "Stick Rusak", 3, true, true},
                {"2026 - Rombel 1", "Dika", "Extra Time", 3, false, false},

                {"2024 - Rombel 1", "Bima", "RJ45 Anti Gagal", 6, false, true},
                {"2026 - Rombel 1", "Dika", "Tang Crimping Sakti", 6, true, false}
            };

            for (int i = 0; i < dataAwal.length; i++) {
                Object[] d = dataAwal[i];
                String idReg = String.format("REG-%03d", i + 1);
                PerwakilanRombel peserta = new PerwakilanRombel(
                        "P-" + (i + 1), (String) d[1], "123", (String) d[0], (String) d[2], "08123456789");
                Pendaftaran reg = new Pendaftaran(idReg, peserta, false, "12-11-2026");
                reg.tambahLomba(daftarLomba.get((int) d[3]));
                boolean pakaiDana = (boolean) d[4];
                service.daftarkanPeserta(reg, pakaiDana ? new BayarDana() : new BayarTunai(),
                        (pakaiDana ? "TRX-DANA-" : "CASH-") + (i + 1));
                if ((boolean) d[5]) {
                    service.verifikasiPembayaran(idReg, true);
                }
            }
            return dataAwal.length + 1;
        } catch (IslException e) {
            throw new IllegalStateException("Gagal inisialisasi data awal ISL 2026", e);
        }
    }
}
