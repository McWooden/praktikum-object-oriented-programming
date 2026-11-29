# Final V4 Eksperimen — Sistem Pendaftaran ISL 2026 (Java CLI)

Versi eksperimen yang menyederhanakan struktur kode agar seringkas proyek praktikum (`information-super-league`, tanpa Maven/JUnit JAR eksternal), namun tetap mempertahankan logika bisnis, struktur data, dan keluaran **Final v4** (`package isl2026`).

## Cara Menjalankan (Target Java 25 / JDK 25)

1. Kompilasi seluruh berkas dengan target Java 25 dan pemeriksaan ketat `-Xlint:all`:
   ```bash
   javac --release 25 -Xlint:all -encoding UTF-8 -d out src/isl2026/*.java
   ```
   *(Jika sudah menggunakan JDK 25 sebagai `javac` default, `--release 25` bersifat opsional.)*
2. Jalankan aplikasi CLI interaktif:
   ```bash
   java -cp out isl2026.Main
   ```
3. Jalankan seluruh pengujian otomatis (4 uji fitur + 16 skenario `U01`–`U16`):
   ```bash
   java -cp out isl2026.PendaftaranServiceTest
   ```

## Daftar Berkas (`src/isl2026/` — 14 berkas)

- `Pengguna.java`, `PerwakilanRombel.java`, `Panitia.java`
- `CabangLomba.java`, `Pendaftaran.java`, `IslException.java`
- `Pembayaran.java`, `BayarDana.java`, `BayarTunai.java`
- `PendaftaranRepository.java`, `MemoryPendaftaranRepository.java`, `PendaftaranService.java`
- `Main.java`, `PendaftaranServiceTest.java`

Laporan lengkap tersedia di [Laporan_Final_V4_Eksperimen.md](file:///home/hans/Documents/Kuliah/PBO/Final-V4-Eksperimen/Laporan_Final_V4_Eksperimen.md).
