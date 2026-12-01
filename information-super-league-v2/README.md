# Information Super League (ISL) 2026 — v2

Aplikasi CLI pendaftaran lomba antar-rombel berbasis **Java 25** dengan arsitektur OOP yang ringkas, rapi, dan mudah dipresentasikan.

---

## 1. Keunggulan Java 25 di Project Ini
Project ini sudah memanfaatkan fitur modern **Java 25 (JEP 512)**:
- **Instance `void main()`** — Tidak perlu menulis `public static void main(String[] args)` yang panjang.
  ```java
  void main() {
      regCounter = DataSeeder.inisialisasi(daftarLomba, service);
      ...
  }
  ```
- **`IO.println(...)` & `IO.print(...)`** — Menggunakan `java.lang.IO` bawaan Java 25, jauh lebih singkat daripada `System.out.println(...)`.
  ```java
  IO.println("Siap tanding di Information Super League?");
  ```

---

## 2. Fitur Utama Aplikasi
1. **Lihat Daftar 7 Cabang Lomba & Kuota** — Menampilkan daftar lomba, tarif satuan, sisa kuota, serta highlight **Paket Bundling Rombel (Rp250.000 untuk semua 7 lomba)**.
2. **Daftarkan Tim Perwakilan Rombel** — Input profil ketua, angkatan & rombel, nama tim, pilihan lomba satuan atau bundling, serta metode pembayaran (DANA / Tunai). Dilengkapi validasi anti-duplikasi rombel dan rollback kuota otomatis jika gagal.
3. **Verifikasi Pembayaran Panitia** — Login panitia (`panitia123`) untuk menyetujui (`LUNAS`) atau menolak (`DITOLAK`) transaksi yang masih `PENDING`. Menampilkan jumlah antrean `Pending` langsung di menu utama.
4. **Lihat Daftar Peserta per Cabang Lomba** — Menampilkan jumlah tim terisi (`Tim: x/6`) beserta daftar tim, rombel, dan status bayar di bawah masing-masing cabang.
5. **Ringkasan Transaksi & Total Kas Lunas** — Menampilkan ringkasan 1 baris per transaksi, rekap tim per cabang, total kas `LUNAS`, dan opsi memasukkan kode registrasi untuk melihat detail transaksi.

---

## 3. Konsep OOP yang Diterapkan

### A. Abstract Class (`Pengguna`) & Inheritance (`Panitia`, `PerwakilanRombel`)
`Pengguna` menjadi kelas induk abstrak yang menyimpan atribut dasar (`id`, `nama`, `password`) dan method abstrak `displayInfo()`.
```java
public abstract class Pengguna {
    private String id;
    private String nama;
    private String password;

    public abstract void displayInfo();
}
```
Turunan (*inheritance*) dari `Pengguna`:
- **`Panitia extends Pengguna`** — menambahkan `divisi` dan me-override `displayInfo()`, serta mewarisi `login(...)` dari `Pengguna`.
- **`PerwakilanRombel extends Pengguna`** — menambahkan `namaRombel`, `namaTim`, `kontak`, dan me-override `displayInfo()`.

### B. Interface (`Pembayaran`) & Polymorphism (`BayarDana`, `BayarTunai`)
`Pembayaran` adalah kontrak untuk metode pembayaran.
```java
public interface Pembayaran {
    boolean prosesBayar(int nominal);
    String getNamaMetode();
}
```
- `BayarDana implements Pembayaran`
- `BayarTunai implements Pembayaran`
Di `PendaftaranService`, keduanya dipanggil secara **polimorfik** lewat tipe `Pembayaran` tanpa peduli implementasi spesifiknya.

### C. Custom Exception (`IslException`)
Menangani error aturan bisnis (kuota penuh, duplikasi rombel di lomba yang sama, data tidak ditemukan) secara bersih.
```java
public class IslException extends Exception {
    public IslException(String pesan) {
        super(pesan);
    }
}
```

### D. Enkapsulasi (`private`, Getter, & Method Terkontrol)
- Pada `Pengguna`, `CabangLomba`, dan `Pendaftaran`, semua atribut penting dibuat **`private`** (misalnya `id`, `nama`, `password`, `kuota`, `statusBayar`) agar tidak bisa diubah sembarangan dari luar.
- Akses baca dilakukan lewat *getter* (`getId()`, `getNama()`, `getKuota()`), sedangkan perubahan status/kuota hanya lewat method terkontrol (`kurangiKuota()`, `pulihkanKuota()`, `verifikasi(...)`).

### E. Pemisahan Layer (`Main` → `Service` → `Repository` → `Model`)
- `Main.java` & `util/` (`MenuView`, `DataSeeder`) → Tampilan CLI & data awal.
- `service/PendaftaranService.java` → Aturan bisnis (validasi rombel, rollback kuota, hitung kas).
- `repository/PendaftaranRepository.java` → Penyimpanan data in-memory (`LinkedHashMap`).
- `model/` → Representasi data (`CabangLomba`, `Pendaftaran`, `Pengguna`).

### F. Alur Paket Bundling (Rp250.000)
Saat user memilih **2. Paket Bundling Rombel** di Menu 2:
1. Di `Main.isiPilihanLomba(...)`, karena `isBundling == true`, program otomatis me-loop semua 7 `CabangLomba` dan memanggil `pendaftaran.tambahLomba(l)` — sehingga **kuota ketujuh lomba berkurang 1**.
2. Di `Pendaftaran.hitungTotalBiaya()`, karena `paketBundling == true`, method langsung mengembalikan `HARGA_PAKET_BUNDLING` (`250_000`), bukan menjumlahkan tarif satuan ketujuh lomba.

---

## 4. Daftar Lengkap Class, Atribut, & Tipe Data

| Package | Class / Interface | Relasi / Jenis | Atribut & Tipe Data |
| :--- | :--- | :--- | :--- |
| `model.user` | `Pengguna` | `abstract class` | `private String id`, `private String nama`, `private String password` |
| `model.user` | `Panitia` | `extends Pengguna` | `private String divisi` |
| `model.user` | `PerwakilanRombel` | `extends Pengguna` | `private String namaRombel`, `private String namaTim`, `private String kontak` |
| `model.lomba` | `CabangLomba` | `class` | `private final String idLomba`, `private final String namaLomba`, `private final int biaya`, `private int kuota` |
| `model.transaksi` | `Pendaftaran` | `class` | `public static final int HARGA_PAKET_BUNDLING`, `private final String idPendaftaran`, `private final PerwakilanRombel peserta`, `private final Set<CabangLomba> daftarLombaDipilih`, `private final boolean paketBundling`, `private String metodeBayar`, `private String buktiBayar`, `private String statusBayar`, `private final String tanggalDaftar` |
| `payment` | `Pembayaran` | `interface` | *(hanya kontrak method: `prosesBayar(int)`, `getNamaMetode()`)* |
| `payment` | `BayarDana` | `implements Pembayaran` | `private String nomorTujuan`, `private String atasNama` |
| `payment` | `BayarTunai` | `implements Pembayaran` | `private String penerima` |
| `service` | `PendaftaranService` | `class` | `private final PendaftaranRepository repository` |
| `repository` | `PendaftaranRepository` | `class` | `private final Map<String, Pendaftaran> penyimpanan` |
| `exception` | `IslException` | `extends Exception` | `private static final long serialVersionUID` |
| `util` | `MenuView` | `class` (helper) | *(stateless: hanya method `static tampilkanMenu(long)`)* |
| `util` | `DataSeeder` | `class` (helper) | *(stateless: hanya method `static inisialisasi(...)`)* |
| *(default)* | `Main` | `class` (entry point) | `private static final ArrayList<CabangLomba> daftarLomba`, `private static final PendaftaranRepository repository`, `private static final PendaftaranService service`, `private static final Scanner scanner`, `private static int regCounter` |

---

## 5. Alur Enak Saat Presentasi
Kamu bisa menjelaskan dengan urutan **dari gambaran besar ke detail kode**:

1. **Buka dengan Cerita Masalah & Java 25 (30 detik)**
   - *"Ini adalah sistem pendaftaran Information Super League 2026 antar-rombel. Kami sudah pakai **Java 25** dengan `void main()` dan `IO.println()` supaya kodenya lebih ringkas."*
2. **Demo Singkat Aplikasi (1–2 menit)**
   - Tunjukkan **Menu 1** (daftar lomba & promo bundling Rp250.000).
   - Tunjukkan **Menu 4** (daftar tim per cabang dengan nama-nama tim unik).
   - Demo **Menu 2** (daftar tim baru) → lalu **Menu 3** (panitia verifikasi pembayaran dari `PENDING` ke `LUNAS`) → cek **Menu 5** (total kas bertambah & lihat detail 1 kode registrasi).
3. **Jelaskan Struktur OOP di Balik Layar (1–2 menit)**
   - **Model & Inheritance:** Tunjukkan `Pengguna` (abstract) → `Panitia` & `PerwakilanRombel`.
   - **Interface & Polymorphism:** Tunjukkan `Pembayaran` → `BayarDana` & `BayarTunai`.
   - **Service, Repository & Exception:** Jelaskan bahwa `Main` tidak langsung simpan data, tapi lewat `PendaftaranService` dan `PendaftaranRepository`, serta error bisnis ditangani oleh `IslException`.
