# APLIKASI PENDAFTARAN INFORMATION SUPER LEAGUE (ISL) 2026 BERBASIS JAVA CLI

**Laporan Lengkap (Edisi Final v4 Eksperimen Ringkas):** Proposal Awal (v1), Audit SOLID & Arsitektur Berlapis (v2), Implementasi Kolaboratif (v3), serta Pengujian, Penanganan Kesalahan, & Penyederhanaan Kode (Final v4 Eksperimen)

| Atribut Dokumen | Keterangan |
| :--- | :--- |
| **Mata Kuliah** | Praktikum Pemrograman Berorientasi Objek (PBO) |
| **Program Studi / Fakultas** | S1 Teknologi Informasi – Fakultas Teknik, Universitas Tidar |
| **Tahun Akademik** | 2026/2027 |
| **Nama Tim Pengembang** | Hidup Bersama Jawa |
| **Repositori GitHub Rujukan** | https://github.com/McWooden/praktikum-object-oriented-programming.git |
| **Package Kode Final (Eksperimen)** | `isl2026` (14 Berkas Sumber Java murni JDK tanpa dependensi eksternal: 12 kelas/interface domain-service + `Main.java` + `PendaftaranServiceTest.java`) |

### Susunan Anggota Tim, Peran, dan Kontribusi

| No | Nama Lengkap | NIM | Peran & Kontribusi Lintas Versi (v1–v4) |
| :---: | :--- | :---: | :--- |
| 1 | Fachri Azizul Akbar | 2505060077 | Ketua / Manajer Proyek & Dokumentasi |
| 2 | Muhammad Raka Mushaddaq | 2505060072 | Analis Kebutuhan & Service Layer |
| 3 | Sholahuddin Ahmad | 2505060070 | Perancang dan Pengembang Core Model & Repository |
| 4 | Ahmad Zuhdan Sani | 2340506069 | Penguji, UI CLI, dan Dokumentasi |

---

## BAB I. ANALISIS DAN RANCANGAN AWAL (PROPOSAL v1)

### 1. Latar Belakang
*Information Super League* (ISL) 2026 merupakan ajang kompetisi tahunan antar-rombongan belajar (rombel) di lingkungan Program Studi S1 Teknologi Informasi Universitas Tidar yang diselenggarakan pada 14–15 November 2026 (dengan batas pendaftaran hingga 04 November 2026). Kegiatan ini mencakup tujuh cabang perlombaan di bidang olahraga, *e-sports*, dan akademik/teknologi, yaitu: **Futsal (Rp80.000)**, **Badminton Ganda Putra & Putri (Rp40.000)**, **Mobile Legends (Rp50.000)**, **PlayStation / PS (Rp20.000)**, **Hackathon (Rp40.000)**, **Capture The Flag / CTF (Rp20.000)**, dan **Crimping Kabel (Rp10.000)**, serta menyediakan **Paket Bundling Rombel** seharga **Rp250.000** untuk mengikuti seluruh cabang lomba.

**Kondisi Saat Ini dan Bukti Pendukung:** Berdasarkan evaluasi pelaksanaan kepanitiaan sebelumnya, alur pendaftaran dan verifikasi pembayaran peserta masih dilakukan secara semi-manual menggunakan borang survei daring (Google Form) yang terpisah dari lembar kerja rekapitulasi (Google Sheets). Pendekatan ini menimbulkan tiga kendala operasional utama:
- **Duplikasi Data Rombel:** Pendaftaran ganda oleh perwakilan rombel yang sama pada satu cabang lomba yang sama akibat tidak adanya validasi keunikan entitas secara otomatis.
- **Kesalahan Kalkulasi Biaya:** Kekeliruan menghitung selisih biaya antara akumulasi cabang lomba satuan dengan tarif tetap Paket Bundling Rombel (Rp250.000).
- **Keterlambatan Proses Verifikasi:** Pencocokan manual mutasi pembayaran transfer DANA (`085809128734` a.n. Nabila) maupun pembayaran tunai (melalui Fauzan) dengan baris spreadsheet satu per satu.

Oleh karena itu, dibangun aplikasi sistem informasi pendaftaran berbasis *Command Line Interface* (CLI) menggunakan bahasa pemrograman Java (kompatibel JDK 21+) dengan paradigma Pemrograman Berorientasi Objek (PBO).

### 2. Identifikasi Masalah & Batasan Sistem

#### 2.1 Analisis 5 Whys
- **Gejala (Symptom):** Proses rekapitulasi data peserta, perhitungan tarif lomba, dan verifikasi pembayaran pada ajang ISL 2026 berjalan lambat, rawan input ganda oleh perwakilan rombel, dan membebani panitia.
- **Mengapa 1:** Panitia harus memeriksa kelengkapan data tim serta mencocokkan nominal pembayaran (transfer DANA atau tunai) secara manual satu per satu dari formulir daring yang terpisah.
- **Mengapa 2:** Google Form tidak memiliki logika bisnis untuk menghitung total biaya otomatis (satuan vs Paket Bundling), membatasi kuota tiap cabang, maupun menolak pendaftaran ganda secara *real-time*.
- **Mengapa 3:** Data peserta hanya tersimpan sebagai baris teks pasif di spreadsheet tanpa keterikatan model objek terstruktur.
- **Mengapa 4:** Belum tersedianya perangkat lunak terpusat berbasis Java CLI yang mengintegrasikan pendaftaran, kalkulasi biaya, pencatatan bukti bayar, dan manajemen data *in-memory*.
- **Mengapa 5 (Akar Masalah):** Panitia mengandalkan alat survei umum tanpa merancang arsitektur sistem informasi pendaftaran berbasis objek yang disesuaikan dengan aturan bisnis ISL 2026.

#### 2.2 Problem Statement
> *"Masalah pengelolaan pendaftaran peserta, perhitungan biaya lomba, dan verifikasi pembayaran pada kegiatan Information Super League (ISL) 2026 masih dilakukan secara semi-manual menggunakan Google Form dan lembar kerja spreadsheet terpisah, yang berdampak pada perwakilan rombel selaku pendaftar serta panitia pelaksana, akibatnya rentan terjadi duplikasi pendaftaran rombel, kesalahan perhitungan tarif satuan maupun paket bundling, lambatnya proses verifikasi pembayaran DANA dan tunai, serta sulitnya rekapitulasi kuota dan peserta per cabang lomba secara cepat. Solusi dinilai berhasil apabila aplikasi berbasis Java CLI yang dikembangkan mampu memvalidasi keunikan pendaftaran per rombel secara otomatis, menghitung total biaya satuan maupun paket bundling Rp250.000 secara presisi, mengelola status verifikasi pembayaran, serta menyajikan rekapitulasi peserta dan pemasukan per cabang lomba secara akurat."*

### 3. Tujuan & Manfaat
- **Bagi Perwakilan Rombel (Peserta):** Alur pendaftaran tim satu pintu berbasis CLI dengan pemilihan cabang lomba satuan atau Paket Bundling Rombel serta rincian total biaya otomatis.
- **Bagi Panitia Pelaksana (Panitia):** Otomatisasi pencegahan pendaftaran ganda per rombel, pengelolaan kuota otomatis, percepatan verifikasi pembayaran DANA/tunai, dan rekapitulasi kas *real-time*.
- **Bagi Tim Pengembang (Akademik):** Penerapan *Encapsulation, Inheritance, Polymorphism, Abstraction*, serta prinsip SOLID dalam rancangan yang tetap ringkas dan mudah dipelihara.

### 4. Ruang Lingkup
- **In-Scope:** (1) Pemodelan Peran & Otentikasi Panitia, (2) Katalog 7 Cabang Lomba + Paket Bundling Rp250.000, (3) Pendaftaran Tim dengan validasi keunikan rombel, (4) Kalkulasi biaya otomatis, (5) Pencatatan kanal DANA & Tunai, (6) Verifikasi pembayaran (`PENDING`, `LUNAS`, `DITOLAK`) & Rekapitulasi Kas.
- **Out-of-Scope:** Integrasi API Payment Gateway otomatis, antarmuka GUI/Web/Mobile, penjadwalan bagan pertandingan (*bracket*), dan DBMS eksternal (*in-memory storage* menggunakan koleksi Java standar).

### 5. Analisis Kebutuhan

#### 5.1 Kebutuhan Fungsional (KF)
| Kode | Kebutuhan Fungsional (Sistem Harus Mampu...) | Aktor Terkait |
| :---: | :--- | :--- |
| **KF-01** | Menampilkan daftar 7 cabang lomba resmi ISL 2026 beserta sisa kuota, tarif satuan, dan informasi Paket Bundling Rombel. | Perwakilan Rombel, Panitia |
| **KF-02** | Memfasilitasi perwakilan rombel melakukan pendaftaran tim dengan memilih skema satuan maupun Paket Bundling Rombel. | Perwakilan Rombel |
| **KF-03** | Memvalidasi keunikan pendaftaran rombel sehingga satu rombel tidak dapat mendaftar lebih dari satu kali pada cabang lomba yang sama. | Sistem |
| **KF-04** | Menghitung total tagihan otomatis berdasarkan akumulasi tarif satuan atau harga tetap Paket Bundling Rp250.000. | Sistem |
| **KF-05** | Memproses pemilihan metode pembayaran (Transfer DANA atau Tunai Panitia) beserta referensi/bukti pembayaran. | Perwakilan Rombel |
| **KF-06** | Memungkinkan panitia memeriksa detail pendaftaran dan mengubah status transaksi (`PENDING`, `LUNAS`, atau `DITOLAK`). | Panitia |
| **KF-07** | Memvalidasi ketersediaan kuota cabang lomba dan mengurangi/memulihkan kuota secara konsisten. | Sistem |
| **KF-08** | Menampilkan rekapitulasi daftar peserta per cabang lomba beserta total pemasukan kas berstatus `LUNAS`. | Panitia |

#### 5.2 Kebutuhan Non-Fungsional (KNF)
| Kode | Kategori | Spesifikasi Terukur |
| :---: | :--- | :--- |
| **KNF-01** | *Usability* | Antarmuka CLI disusun berurutan dan informatif sehingga pendaftaran dapat diselesaikan dalam waktu `<= 3 menit`. |
| **KNF-02** | *Performance* | Pengecekan keunikan rombel, kuota, dan kalkulasi biaya *in-memory* merespons dalam waktu `<= 1 detik`. |
| **KNF-03** | *Security & Access Control* | Menu verifikasi pembayaran (Menu 3) hanya dapat diakses setelah lolos otentikasi `Panitia.login()`. |
| **KNF-04** | *Maintainability* | Penambahan kanal pembayaran baru atau perubahan media penyimpanan tidak mengubah logika inti transaksi pada `PendaftaranService`. |

### 6. Pemetaan Aktor & Use Case
| Aktor | Deskripsi Peran | Tujuan Utama | Use Case |
| :--- | :--- | :--- | :--- |
| **Perwakilan Rombel** | Perwakilan kelas/rombel yang mendaftarkan tim. | Melihat lomba & kuota, mendaftarkan tim, memilih metode bayar, melihat status. | UC-01 s.d. UC-04 |
| **Panitia** | Admin/bendahara pelaksana ISL 2026. | Otentikasi panitia, verifikasi bukti DANA/Tunai, rekapitulasi peserta & kas. | UC-01, UC-05, UC-06 |
| **Sistem** | Logika internal aplikasi PBO. | Validasi keunikan rombel, kurangi/rollback kuota, hitung total biaya. | UC-07, UC-08 |

### 7. Objek & Kelas (Analisis Awal v1)
Berdasarkan metode kata benda–kata kerja (*Abbott Method*), kandidat kelas awal: `Pengguna` (Abstract), `PerwakilanRombel`, `Panitia`, `CabangLomba`, `Pendaftaran`, `Pembayaran` (Interface), `BayarDana`, dan `BayarTunai`.

---

## BAB II. RANCANGAN APLIKASI v2 (AUDIT SOLID & ARSITEKTUR BERLAPIS)

### 1. Hasil Audit Rancangan v1
| No | Temuan Masalah pada Rancangan v1 | Prinsip / Aturan yang Dilanggar |
| :---: | :--- | :--- |
| 1 | Kelas utama menumpuk input CLI, validasi kuota, kalkulasi bundling, dan penyimpanan data sekaligus. | *Single Responsibility Principle* (SRP) |
| 2 | Pemilihan pembayaran DANA dan Tunai memakai `if-else` di alur transaksi utama. | *Open/Closed Principle* (OCP) |
| 3 | Logika bisnis membuat sendiri `new ArrayList<>()` di dalam kelasnya sehingga terikat satu implementasi penyimpanan. | *Dependency Inversion Principle* (DIP) |
| 4 | Belum dibedakan secara tegas antara komposisi/agregasi transaksi dan master lomba. | Notasi Relasi UML |
| 5 | Atribut masih berisiko terbuka tanpa validasi aturan bisnis terkontrol. | Enkapsulasi |

### 2. Hubungan Antarkelas & Penerapan Prinsip SOLID
| Prinsip SOLID | Perbaikan pada Rancangan v2–v4 (Eksperimen) |
| :--- | :--- |
| **SRP** | Dipisah menjadi Model (`Pengguna`, `PerwakilanRombel`, `Panitia`, `CabangLomba`, `Pendaftaran`), Service (`PendaftaranService`), Repository (`PendaftaranRepository`, `MemoryPendaftaranRepository`), dan CLI (`Main`). |
| **OCP** | Kontrak interface `Pembayaran` diimplementasikan oleh `BayarDana` dan `BayarTunai`; penambahan kanal baru (misal QRIS) tidak perlu mengubah `PendaftaranService`. |
| **DIP** | `PendaftaranService` hanya bergantung pada interface `PendaftaranRepository` yang disuntikkan via *Constructor Injection* dari `Main`. |

---

## BAB III. IMPLEMENTASI FITUR APLIKASI BERBASIS OBJEK (VERSI EKSPERIMEN RINGKAS)

### 1. Identitas Versi Eksperimen & Cara Menjalankan
Pada versi **"Final v4 Eksperimen"** ini, arsitektur diringkas mengikuti kesederhanaan struktur proyek praktikum (`information-super-league`, tanpa Maven/JUnit JAR eksternal) namun tetap mempertahankan seluruh logika bisnis, struktur data, *rollback* kuota, dan keluaran konsol **Final v4**.

- **Direktori Proyek:** `Final-V4-Eksperimen/`
- **Lingkungan Kompilasi & Eksekusi:** Java 25 (JDK 25 / target bytecode `--release 25`, terverifikasi 0 warning pada JDK 27 dengan `--release 25`)
- **Cara Menjalankan Aplikasi (CLI & Pengujian Otomatis):**
  1. Kompilasi seluruh berkas pada `package isl2026` dengan target Java 25 dan pemeriksaan `-Xlint:all`:
     ```bash
     javac --release 25 -Xlint:all -encoding UTF-8 -d out src/isl2026/*.java
     ```
  2. Jalankan aplikasi CLI interaktif:
     ```bash
     java -cp out isl2026.Main
     ```
  3. Jalankan seluruh pengujian otomatis (4 uji fitur + 16 skenario `U01`–`U16`):
     ```bash
     java -cp out isl2026.PendaftaranServiceTest
     ```

### 2. Pemetaan Berkas Kode Java (`package isl2026` — 14 Berkas)
Seluruh komponen dikonsolidasikan ke dalam satu *package* bersih `isl2026` tanpa *boilerplate* berlebih:

| No | Nama Kelas / Interface | Jenis Komponen PBO | Lokasi Berkas | Tanggung Jawab Utama |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `Pengguna` | Abstract Class | `isl2026/Pengguna.java` | Superclass abstrak pengguna (`id`, `nama`, `password`, `login()`, `abstract displayInfo()`). |
| 2 | `PerwakilanRombel` | Concrete Class (`extends Pengguna`) | `isl2026/PerwakilanRombel.java` | Menyimpan `namaRombel` (uppercase), `namaTim`, `kontak`, serta override `displayInfo()`. |
| 3 | `Panitia` | Concrete Class (`extends Pengguna`) | `isl2026/Panitia.java` | Menyimpan `divisi` panitia dan hak otentikasi verifikasi pembayaran. |
| 4 | `CabangLomba` | Concrete Class | `isl2026/CabangLomba.java` | Master cabang lomba, `kurangiKuota()`, `pulihkanKuota()`, serta `equals()` & `hashCode()`. |
| 5 | `Pembayaran` | Interface | `isl2026/Pembayaran.java` | Kontrak polimorfik `prosesBayar(int nominal)` dan `getNamaMetode()`. |
| 6 | `BayarDana` | Concrete Class (`implements Pembayaran`) | `isl2026/BayarDana.java` | Implementasi Transfer DANA (`085809128734` a.n. Nabila). |
| 7 | `BayarTunai` | Concrete Class (`implements Pembayaran`) | `isl2026/BayarTunai.java` | Implementasi pembayaran Tunai/Cash (Panitia: Fauzan). |
| 8 | `IslException` | Checked Exception (`extends Exception`) | `isl2026/IslException.java` | Exception bisnis tunggal dengan `enum Kode` (`KUOTA_PENUH`, `DUPLIKASI_ROMBEL`, `DATA_TIDAK_DITEMUKAN`). |
| 9 | `Pendaftaran` | Concrete Class | `isl2026/Pendaftaran.java` | Transaksi pendaftaran memakai `Set<CabangLomba>` (`LinkedHashSet`), flag `paketBundling`, kalkulasi biaya, bukti & status bayar. |
| 10 | `PendaftaranRepository` | Interface | `isl2026/PendaftaranRepository.java` | Abstraksi penyimpanan (`simpan`, `cariById` `Optional`, `ambilById`, `ambilSemua`, `sudahTerdaftarRombelPadaLomba`). |
| 11 | `MemoryPendaftaranRepository` | Concrete Class (`implements PendaftaranRepository`) | `isl2026/MemoryPendaftaranRepository.java` | Penyimpanan *in-memory* berbasis `LinkedHashMap<String, Pendaftaran>` + `Optional<Pendaftaran>`. |
| 12 | `PendaftaranService` | Concrete Class | `isl2026/PendaftaranService.java` | Orkestrasi Fitur 1 (`daftarkanPeserta` + rollback kuota), Fitur 2 (`verifikasiPembayaran`, `hitungTotalKasLunas`), dan `rekapJumlahTimPerLomba()`. |
| 13 | `Main` | Main Class (CLI) | `isl2026/Main.java` | Antarmuka konsol interaktif (menu 0–5) dengan *method* terpecah rapi dan inisialisasi 7 cabang lomba + `REG-001`. |
| 14 | `PendaftaranServiceTest` | Test Runner Class | `isl2026/PendaftaranServiceTest.java` | Pengujian otomatis tanpa library eksternal untuk 4 uji cepat fitur & 16 skenario `U01`–`U16`. |

### 3. Implementasi Pilar PBO & Potongan Kode Utama (Dari Kode Eksperimen)

#### 3.1 Encapsulation, Deduplikasi `Set`, & Validasi Aturan Bisnis (`CabangLomba.java` & `Pendaftaran.java`)
```java
public void kurangiKuota() throws IslException {
    if (this.kuota <= 0) {
        throw new IslException(
                IslException.Kode.KUOTA_PENUH,
                "Kuota lomba '" + namaLomba + "' (" + idLomba + ") sudah penuh! Sisa kuota: " + kuota,
                idLomba
        );
    }
    this.kuota--;
}

public boolean tambahLomba(CabangLomba lomba) throws IslException {
    if (lomba == null) {
        throw new IllegalArgumentException("Cabang lomba tidak boleh null!");
    }
    if (daftarLombaDipilih.contains(lomba)) {
        return false;
    }
    lomba.kurangiKuota();
    daftarLombaDipilih.add(lomba);
    return true;
}
```

#### 3.2 Inheritance & Abstraction (`Pengguna.java` & `PerwakilanRombel.java`)
```java
public abstract class Pengguna {
    private final String id;
    private final String nama;
    private final String password;

    public Pengguna(String id, String nama, String password) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID tidak boleh kosong!");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong!");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password tidak boleh kosong!");
        this.id = id.trim();
        this.nama = nama.trim();
        this.password = password;
    }

    public boolean login(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public abstract void displayInfo();
}
```

#### 3.3 Polymorphism & Interface (`Pembayaran.java`, `BayarDana.java`, `BayarTunai.java`)
```java
public interface Pembayaran {
    boolean prosesBayar(int nominal);
    String getNamaMetode();
}

public class BayarDana implements Pembayaran {
    private final String nomorTujuan = "085809128734";
    private final String atasNama = "Nabila";

    @Override
    public boolean prosesBayar(int nominal) { return nominal > 0; }

    @Override
    public String getNamaMetode() {
        return "Transfer DANA (" + nomorTujuan + " a.n. " + atasNama + ")";
    }
}
```

#### 3.4 Repository & Dependency Injection (`MemoryPendaftaranRepository.java` & `Main.java`)
```java
public class MemoryPendaftaranRepository implements PendaftaranRepository {
    private final Map<String, Pendaftaran> penyimpanan = new LinkedHashMap<>();

    @Override
    public Optional<Pendaftaran> cariById(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        return Optional.ofNullable(penyimpanan.get(id.trim().toUpperCase()));
    }

    @Override
    public Pendaftaran ambilById(String id) throws IslException {
        return cariById(id).orElseThrow(() -> new IslException(
                IslException.Kode.DATA_TIDAK_DITEMUKAN,
                "Pendaftaran dengan ID '" + id + "' tidak ditemukan!",
                String.valueOf(id)
        ));
    }
}
// Pada Main.java (Dependency Injection):
private static final PendaftaranRepository repository = new MemoryPendaftaranRepository();
private static final PendaftaranService service = new PendaftaranService(repository);
```

### 4. Keluaran Program & Hasil Pengujian Aktual
Hasil eksekusi langsung program eksperimen (`java -cp out isl2026.Main`) untuk skenario yang sama dengan laporan Final v4 (pendaftaran `TI-25-B` / `Berkah Abadi` Paket Bundling Rp250.000, verifikasi panitia `REG-002` menjadi `LUNAS`, dan rekapitulasi kas):

```text
--- [PENDAFTARAN TIM PERWAKILAN ROMBEL] ---
Nama Ketua Tim : Huddin
Asal Rombel    : TI-25-B
Nama Tim       : Berkah Abadi
Kontak (WA)    : 081272876728

Pilih Skema Pendaftaran:
1. Cabang Lomba Satuan
2. Paket Bundling Rombel (Rp250.000 - Semua Lomba)
Pilihan (1/2): 2
[Info] Seluruh 7 cabang lomba otomatis dimasukkan ke Paket Bundling.

Total Tagihan: Rp250.000
Metode Pembayaran:
1. Transfer DANA (085809128734 a.n. Nabila)
2. Tunai / Cash (Panitia: Fauzan)
Pilih metode (1/2): 2
Masukkan Nomor Referensi / Bukti Bayar: 250503

[Sukses] Pendaftaran berhasil dicatat!
ID Registrasi : REG-002 | Tanggal: 29-11-2026
Skema         : Paket Bundling Rombel (Rp250.000)
Total Biaya   : Rp250.000
Metode & Bukti : Tunai / Cash (Panitia: Fauzan) [Ref: 250503]
Status Bayar  : PENDING
Cabang Diikuti : Futsal, Badminton (Ganda Putra/Putri), Mobile Legends, PlayStation (PS), Hackathon, Capture The Flag (CTF), Crimping Kabel
ID Peserta  : P-REG-002
Nama Tim    : Berkah Abadi (Ketua: Huddin)
Asal Rombel : TI-25-B
Kontak      : 081272876728
-------------------------------------------------------------
```

Menu Verifikasi Panitia & Rekapitulasi Kas (Menu 3 & Menu 5):
```text
--- [VERIFIKASI PEMBAYARAN PANITIA] ---
Masukkan Password Panitia (default: panitia123): panitia123
- REG-001 | Rombel: TI-25-A (Garuda TI) | Total: Rp80.000 | Status: PENDING
- REG-002 | Rombel: TI-25-B (Berkah Abadi) | Total: Rp250.000 | Status: PENDING

Masukkan ID Registrasi yang diverifikasi (contoh: REG-001): REG-002
Setujui pembayaran menjadi LUNAS? (y/n): y
[Sukses] Status registrasi REG-002 diperbarui!

=============================================================
            REKAPITULASI PENDAFTARAN & KAS ISL 2026
=============================================================
ID Registrasi : REG-001 | Tanggal: 11-11-2026
Skema         : Cabang Lomba Satuan
Total Biaya   : Rp80.000
Metode & Bukti : Transfer DANA (085809128734 a.n. Nabila) [Ref: TRX-DANA-001]
Status Bayar  : PENDING
Cabang Diikuti : Futsal
ID Peserta  : P-001
Nama Tim    : Garuda TI (Ketua: Raka)
Asal Rombel : TI-25-A
Kontak      : 08123456789
-------------------------------------------------------------
ID Registrasi : REG-002 | Tanggal: 29-11-2026
Skema         : Paket Bundling Rombel (Rp250.000)
Total Biaya   : Rp250.000
Metode & Bukti : Tunai / Cash (Panitia: Fauzan) [Ref: 250503]
Status Bayar  : LUNAS
Cabang Diikuti : Futsal, Badminton (Ganda Putra/Putri), Mobile Legends, PlayStation (PS), Hackathon, Capture The Flag (CTF), Crimping Kabel
ID Peserta  : P-REG-002
Nama Tim    : Berkah Abadi (Ketua: Huddin)
Asal Rombel : TI-25-B
Kontak      : 081272876728
-------------------------------------------------------------
REKAP TIM PER CABANG LOMBA (TERURUT):
- Badminton (Ganda Putra/Putri): 1 tim
- Capture The Flag (CTF): 1 tim
- Crimping Kabel: 1 tim
- Futsal: 2 tim
- Hackathon: 1 tim
- Mobile Legends: 1 tim
- PlayStation (PS): 1 tim
TOTAL PEMASUKAN KAS (STATUS LUNAS): Rp250.000
```

---

## BAB IV. PENGUJIAN, PENANGANAN KESALAHAN, DAN PENINGKATAN KUALITAS APLIKASI (FINAL v4 EKSPERIMEN)

### 1. Arsitektur Ringkas Final v4 Eksperimen
Versi eksperimen menjaga seluruh kemampuan inti Final v4 (checked exception bisnis, rollback kuota, `LinkedHashMap` + `Optional`, `Set<CabangLomba>` dengan `equals`/`hashCode`, Stream `TreeMap`, dan 16 skenario uji otomatis), sambil memangkas kompleksitas *boilerplate* menjadi **14 berkas Java** tanpa ketergantungan Maven/JUnit eksternal:

```mermaid
classDiagram
    class Pengguna {
        <<abstract>>
        -id: String
        -nama: String
        -password: String
        +login(inputPassword: String) boolean
        +displayInfo()* void
    }
    class PerwakilanRombel {
        -namaRombel: String
        -namaTim: String
        -kontak: String
        +displayInfo() void
    }
    class Panitia {
        -divisi: String
        +displayInfo() void
    }
    class CabangLomba {
        -idLomba: String
        -namaLomba: String
        -biaya: int
        -kuota: int
        +kurangiKuota() void
        +pulihkanKuota() void
        +equals(o: Object) boolean
        +hashCode() int
    }
    class Pembayaran {
        <<interface>>
        +prosesBayar(nominal: int) boolean
        +getNamaMetode() String
    }
    class BayarDana
    class BayarTunai
    class Pendaftaran {
        -idPendaftaran: String
        -peserta: PerwakilanRombel
        -daftarLombaDipilih: Set~CabangLomba~
        -paketBundling: boolean
        -statusBayar: String
        +tambahLomba(lomba: CabangLomba) boolean
        +hitungTotalBiaya() int
        +setPembayaran(metode: String, bukti: String) void
        +verifikasi(setuju: boolean) void
    }
    class PendaftaranRepository {
        <<interface>>
        +simpan(p: Pendaftaran) void
        +cariById(id: String) Optional~Pendaftaran~
        +ambilById(id: String) Pendaftaran
        +ambilSemua() List~Pendaftaran~
        +sudahTerdaftarRombelPadaLomba(rombel: String, idLomba: String) boolean
    }
    class MemoryPendaftaranRepository {
        -penyimpanan: Map~String, Pendaftaran~
    }
    class PendaftaranService {
        -repository: PendaftaranRepository
        +daftarkanPeserta(p: Pendaftaran, m: Pembayaran, bukti: String) boolean
        +verifikasiPembayaran(id: String, setuju: boolean) void
        +hitungTotalKasLunas() int
        +rekapJumlahTimPerLomba() Map~String, Long~
    }
    class IslException {
        -kode: Kode
        -konteks: String
    }

    Pengguna <|-- PerwakilanRombel
    Pengguna <|-- Panitia
    Pembayaran <|.. BayarDana
    Pembayaran <|.. BayarTunai
    PendaftaranRepository <|.. MemoryPendaftaranRepository
    PerwakilanRombel "1" --> "0..*" Pendaftaran
    Pendaftaran "0..*" o-- "1..*" CabangLomba
    PendaftaranService --> "1" PendaftaranRepository
    PendaftaranService ..> Pendaftaran
    PendaftaranService ..> Pembayaran
    PendaftaranService ..> IslException
    CabangLomba ..> IslException
```

### 2. Perancangan Exception Handling Bisnis (`IslException` & Rollback Kuota)
Alih-alih membuat 4 berkas exception terpisah, seluruh pelanggaran aturan bisnis domain dikonsolidasikan dalam satu checked exception `IslException` (`extends Exception`, `serialVersionUID = 1L`) dengan `enum Kode`:

| Kode `IslException` | Kapan Dilempar |
| :--- | :--- |
| `KUOTA_PENUH` | Dilempar oleh `CabangLomba.kurangiKuota()` ketika `kuota <= 0`. |
| `DUPLIKASI_ROMBEL` | Dilempar oleh `PendaftaranService.daftarkanPeserta()` bila `namaRombel` sudah terdaftar pada `idLomba` yang sama. |
| `DATA_TIDAK_DITEMUKAN` | Dilempar oleh `MemoryPendaftaranRepository.ambilById()` atau `Main.cariLombaById()` saat ID tidak ditemukan. |

Sedangkan kesalahan argumen/pemrograman (`id` kosong, `biaya < 0`, `kuota < 0`, bukti pembayaran kosong) tetap melempar `IllegalArgumentException` (unchecked). Pada `PendaftaranService.daftarkanPeserta()`, blok `try-catch` memanggil `pulihkanKuotaLomba(pendaftaran)` setiap kali terjadi `IslException` atau `RuntimeException` agar kuota tidak bocor:

```java
try {
    validasiKeunikanRombel(pendaftaran);
    int total = pendaftaran.hitungTotalBiaya();
    if (!metode.prosesBayar(total)) {
        pulihkanKuotaLomba(pendaftaran);
        return false;
    }
    pendaftaran.setPembayaran(metode.getNamaMetode(), buktiBayar);
    repository.simpan(pendaftaran);
    return true;
} catch (IslException | RuntimeException e) {
    pulihkanKuotaLomba(pendaftaran);
    throw e;
}
```

### 3. Analisis Pemilihan Collection
| Komponen / Atribut | Collection Dipilih | Alasan Teknis Pemilihan |
| :--- | :--- | :--- |
| `MemoryPendaftaranRepository.penyimpanan` | `Map<String, Pendaftaran>` (`LinkedHashMap`) | Akses `cariById` dan `ambilById` berlangsung `O(1)` sekaligus mempertahankan urutan penyisipan data. |
| `PendaftaranRepository.cariById(String)` | `Optional<Pendaftaran>` | Menghilangkan risiko `NullPointerException` dan memaksa penanganan kasus data kosong secara eksplisit. |
| `Pendaftaran.daftarLombaDipilih` | `Set<CabangLomba>` (`LinkedHashSet`) + `equals`/`hashCode` | Mencegah cabang lomba dengan `idLomba` sama masuk ganda dalam satu pendaftaran sambil menjaga urutan pilihan. |
| `PendaftaranService.rekapJumlahTimPerLomba()` | `TreeMap<String, Long>` (`Collectors.groupingBy`) | Menghitung jumlah tim tiap cabang via Java Stream dan mengurutkan nama cabang secara alfabetis otomatis. |

### 4. Rancangan & Hasil Kasus Uji Otomatis (`PendaftaranServiceTest.java` — U01 s.d. U16)
Seluruh 16 kasus uji *Equivalence Partitioning* & *Boundary Value Analysis* beserta 4 uji ringkas fitur dijalankan melalui `java -cp out isl2026.PendaftaranServiceTest`:

| ID | Skenario Uji | Input | Diharapkan | Aktual | Status |
| :---: | :--- | :--- | :--- | :--- | :---: |
| U01 | Batas kuota valid (`1 -> 0`) | `kuota=1`, `kurangiKuota()` | Kuota menjadi `0` tanpa error | `kuota == 0` | PASS |
| U02 | Batas kuota habis (`0`) | `kuota=0`, `kurangiKuota()` | Lempar `IslException(KUOTA_PENUH)` | `KUOTA_PENUH` | PASS |
| U03 | Partisi kuota negatif | `kuota=-1` | `IllegalArgumentException` | `IllegalArgumentException` | PASS |
| U04 | Partisi biaya negatif | `biaya=-40000` | `IllegalArgumentException` | `IllegalArgumentException` | PASS |
| U05 | Partisi ID lomba kosong | `id=""` | `IllegalArgumentException` | `IllegalArgumentException` | PASS |
| U06 | Kontrak `equals` & `hashCode` | ID `'L01'` & `'l01'` ke `LinkedHashSet` | `Set.size()==1`, `equals==true` | `size==1`, `hashCode` sama | PASS |
| U07 | Tambah lomba sama 2x | `tambahLomba(futsal)` 2x | `false` ke-2, kuota turun 1x | `size==1`, kuota `10->9` | PASS |
| U08 | Hitung tarif satuan | Futsal (`80rb`) + Crimping (`10rb`) | Total = `90000` | `90000` | PASS |
| U09 | Hitung Paket Bundling | `paketBundling=true`, 3 lomba | Total tetap `250000` | `250000` | PASS |
| U10 | Bukti bayar kosong | `setPembayaran(..., "   ")` | `IllegalArgumentException` | `IllegalArgumentException` | PASS |
| U11 | Integrasi daftar sukses | `REG-001` `TI-25-A` DANA | `true`, `PENDING`, kuota `7` | Tersimpan, `kuota==7` | PASS |
| U12 | Integrasi duplikasi + rollback | `TI-25-A` daftar Futsal 2x | `DUPLIKASI_ROMBEL`, kuota `7` | Rollback kuota `6->7` | PASS |
| U13 | Integrasi bukti kosong + rollback | `daftarkanPeserta` bukti `" "` | `IllegalArgumentException`, kuota `12` | Rollback kuota `11->12` | PASS |
| U14 | Integrasi verifikasi LUNAS/TOLAK | `REG-001` `true`, `REG-004` `false` | Kas=`80000`, kuota `REG-004` pulih | Kas=`80000`, `kuota==12` | PASS |
| U15 | Integrasi ID fiktif | `verifikasiPembayaran("REG-999", true)` | `DATA_TIDAK_DITEMUKAN` | `DATA_TIDAK_DITEMUKAN` | PASS |
| U16 | Integrasi rekap `TreeMap` | 2 pendaftaran (Futsal, Badminton) | `TreeMap` terurut abjad | `Badminton=1`, `Futsal=2` | PASS |

**Hasil Eksekusi Aktual (`java -cp out isl2026.PendaftaranServiceTest`):**
```text
[PASS] Uji 1A Berhasil: Pendaftaran Rombel TI-25-A sukses.
[PASS] Uji 1B Berhasil: Duplikasi rombel ditolak & kuota di-rollback.
[PASS] Uji 2A Berhasil: Verifikasi LUNAS & kas Rp80.000 sesuai.
[PASS] Uji 2B Berhasil: ID pendaftaran fiktif ditolak.

=== SEMUA PENGUJIAN FITUR 1 & FITUR 2 LULUS ===

-------------------------------------------------------
 T E S T S  (U01 - U16)
-------------------------------------------------------
[PASS] U01 ... [PASS] U16
-------------------------------------------------------
Results:
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
```

### 5. Laporan Debugging (2 Bug Nyata v3 → v4)
- **BUG-01 — Kuota Lomba Bocor Saat Pendaftaran Gagal Validasi:** Ketika `daftarkanPeserta()` melempar exception karena duplikasi rombel atau bukti bayar kosong, kuota yang sudah berkurang saat `tambahLomba()` tidak kembali. Diperbaiki dengan menambahkan `CabangLomba.pulihkanKuota()` dan blok `try-catch` rollback kuota di `PendaftaranService.daftarkanPeserta()`.
- **BUG-02 — Cabang Lomba Sama Masuk Ganda dalam Satu Transaksi:** Pada `ArrayList<CabangLomba>`, objek dengan `idLomba` sama bisa masuk dua kali dan memotong kuota dua kali. Diperbaiki dengan mengganti `daftarLombaDipilih` menjadi `Set<CabangLomba>` (`LinkedHashSet`), meng-override `equals()` & `hashCode()` di `CabangLomba`, serta mengecek `contains(lomba)` sebelum memanggil `kurangiKuota()`.

### 6. Catatan Penyederhanaan & Perbandingan Metrik Kualitas Kode
Versi **Final v4 Eksperimen** menggabungkan keringkasan kode ala `information-super-league` dengan kelengkapan logika & pengujian Final v4:

| Metrik Kualitas Kode | `information-super-league` (Praktikum Awal) | Rancangan v4 Penuh (Dokumen Laporan) | **Final v4 Eksperimen (Direalisasikan)** |
| :--- | :--- | :--- | :--- |
| **Jumlah Berkas Java** | 11 berkas | 22 berkas (19 src + 3 test) | **14 berkas** (`src/isl2026/*.java`) |
| **Ketergantungan Eksternal** | Tidak ada (JDK murni) | Maven + JUnit 5 JAR | **Tidak ada (JDK murni)** |
| **Kompilasi `-Xlint:all`** | 1 error duplikat `package` di `Pembayaran.java` | Diklaim 0 warning | **0 warning (`--release 25`)** |
| **Pengujian Otomatis** | 0 skenario | 16 JUnit 5 + 4 manual | **16 skenario (`U01`–`U16`) + 4 uji fitur (100% PASS)** |
| **Penerapan Arsitektur** | Semua logika & data di `Main.java` | Lapisan Repository generik ganda + 4 kelas Exception | **Repository + Service (DIP), 1 `IslException`, Rollback Kuota, `Set`, `LinkedHashMap`, `Optional`, Stream `TreeMap`** |

---

## LAMPIRAN-LAMPIRAN

### LAMPIRAN 1: TEAM CHARTER & LEMBAR PENGESAHAN KOMITMEN TIM
1. **Tujuan Tim:** Menghasilkan aplikasi pendaftaran ISL 2026 berbasis Java CLI yang fungsional, menerapkan PBO dan SOLID, serta ringkas dipelajari.
2. **Alat Kerja:** JDK 21+, Apache NetBeans / VS Code / Terminal, GitHub (`https://github.com/McWooden/praktikum-object-oriented-programming.git`).

| No | Nama Lengkap | NIM | Peran Tim | Status |
| :---: | :--- | :---: | :--- | :--- |
| 1 | Muhammad Raka Mushaddaq | 2505060072 | Project Advisor | Setuju (Komit) |
| 2 | Sholahuddin Ahmad | 2505060070 | Lead Developer | Setuju (Komit) |
| 3 | Fachri Azizul Akbar | 2505060077 | Technical Secretary | Setuju (Komit) |
| 4 | Ahmad Zuhdan Sani | 2340506069 | Tester & UI Designer | Setuju (Komit) |

### LAMPIRAN 2: NOTULEN RAPAT KOORDINASI TIM
- **Rapat 01 — Penyusunan Proposal Awal (Pertemuan 9):** Menyepakati sistem pendaftaran ISL 2026 berbasis Java CLI dengan 7 cabang lomba satuan dan Paket Bundling Rombel Rp250.000.
- **Rapat 02 — Audit Rancangan v1 & Refactoring SOLID (Pertemuan 10):** Memecah tanggung jawab ke interface `Pembayaran` dan `PendaftaranRepository` dengan *Constructor Injection* pada `PendaftaranService`.
- **Rapat 03 — Finalisasi Fitur, Pengujian, & Penyederhanaan Eksperimen:** Konsolidasi kode bersih pada `package isl2026`, verifikasi kompilasi `-Xlint:all` (0 warning), serta eksekusi penuh CLI dan 20 pengujian otomatis (`U01`–`U16` + 4 uji fitur).
