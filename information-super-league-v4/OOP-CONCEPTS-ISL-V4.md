# Ringkasan Konsep OOP — Information Super League (ISL) v4

Dokumentasi inventaris lengkap penerapan konsep Pemrograman Berorientasi Objek (OOP) pada `information-super-league-v4/src`, beserta jumlah dan contoh kode masing-masing.

---

## Ringkasan Jumlah

| Konsep OOP | Jumlah | Lokasi |
| :--- | :--- | :--- |
| **Abstract Class** | **1** class (`1` abstract method) | `Pengguna` |
| **Interface** | **1** interface (`2` kontrak method) | `Pembayaran` |
| **Method Overriding (`@Override`)** | **8** method di **5** class | `Panitia` (1), `PerwakilanRombel` (1), `CabangLomba` (2), `BayarDana` (2), `BayarTunai` (2) |
| **Overloading** | **1** pasang constructor overloading (`2` variasi) | `IslException` (belum ada method overloading di class lain) |
| **Polymorphism** | **2** hierarki | Interface `Pembayaran` (`BayarDana`, `BayarTunai`) & Inheritance `Pengguna` (`Panitia`, `PerwakilanRombel`) |
| **Enkapsulasi** | Diterapkan di **seluruh** class model, payment, service & repository | Atribut `private`, validasi di constructor/setter, getter & mutator terkontrol |

---

## Daftar Lengkap Class & Interface (14 File: 13 Class + 1 Interface)

| No | Class / Interface | Jenis / Package | Hubungan dengan Class Lain |
| :-: | :--- | :--- | :--- |
| 1 | `Main` | `class` *(default)* | Entry point CLI yang mengoordinasikan `MenuView`, `DataSeeder`, `PendaftaranService`, dan `PendaftaranRepository`. |
| 2 | `MenuView` | `class` (`util`) | Helper stateless yang dipanggil `Main` untuk menampilkan header dan daftar menu utama. |
| 3 | `DataSeeder` | `class` (`util`) | Helper yang dipanggil `Main` untuk mengisi 7 `CabangLomba` dan data awal `Pendaftaran` lewat `PendaftaranService`. |
| 4 | `Pengguna` | `abstract class` (`model.user`) | Kelas induk abstrak yang diwarisi oleh `Panitia` dan `PerwakilanRombel` untuk menyatukan atribut akun dan kontrak `displayInfo()`. |
| 5 | `Panitia` | `class` (`model.user`) | Subclass `Pengguna` yang dipakai `Main` untuk autentikasi verifikasi pembayaran. |
| 6 | `PerwakilanRombel` | `class` (`model.user`) | Subclass `Pengguna` yang dimiliki oleh `Pendaftaran` (komposisi 1:1) sebagai identitas tim peserta. |
| 7 | `CabangLomba` | `class` (`model.lomba`) | Merepresentasikan cabang lomba beserta kuotanya yang diagregasi oleh `Pendaftaran` (`1..7`) dan melempar `IslException` saat kuota habis. |
| 8 | `Pendaftaran` | `class` (`model.transaksi`) | Entitas transaksi yang menghubungkan `PerwakilanRombel`, `Set<CabangLomba>`, dan status pembayaran sebelum disimpan ke `PendaftaranRepository`. |
| 9 | `Pembayaran` | `interface` (`payment`) | Kontrak metode pembayaran yang diimplementasikan oleh `BayarDana` dan `BayarTunai` serta dipanggil secara polimorfik oleh `PendaftaranService`. |
| 10 | `BayarDana` | `class` (`payment`) | Implementasi `Pembayaran` untuk skema transfer DANA. |
| 11 | `BayarTunai` | `class` (`payment`) | Implementasi `Pembayaran` untuk skema pembayaran tunai. |
| 12 | `PendaftaranService` | `class` (`service`) | Layer logika bisnis yang memvalidasi `Pendaftaran`, memanggil `Pembayaran`, memulihkan kuota `CabangLomba`, dan menyimpan data ke `PendaftaranRepository`. |
| 13 | `PendaftaranRepository` | `class` (`repository`) | Layer penyimpanan in-memory (`LinkedHashMap`) yang menyimpan dan mencari objek `Pendaftaran` untuk `PendaftaranService` dan `Main`. |
| 14 | `IslException` | `class` (`exception`) | Turunan `Exception` untuk menangani error aturan bisnis yang dilempar oleh `CabangLomba`, `PendaftaranService`, dan `PendaftaranRepository`. |

---

## 1. Abstract Class (1 Class)

Hanya ada **1 abstract class**, yaitu `Pengguna` di `src/model/user/Pengguna.java`, dengan **1 abstract method** `displayInfo()` dan method konkret `login(String)`.

```java
// src/model/user/Pengguna.java
public abstract class Pengguna {
    private String id;
    private String nama;
    private String password;

    public Pengguna(String id, String nama, String password) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID tidak boleh kosong!");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong!");
        this.id = id;
        this.nama = nama;
        this.password = password;
    }

    public boolean login(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public abstract void displayInfo();
}
```

---

## 2. Interface (1 Interface)

Hanya ada **1 interface**, yaitu `Pembayaran` di `src/payment/Pembayaran.java`, yang mendefinisikan **2 kontrak method**.

```java
// src/payment/Pembayaran.java
package payment;

public interface Pembayaran {
    boolean prosesBayar(int nominal);
    String getNamaMetode();
}
```

---

## 3. Method Overriding (`@Override`) — Total 8 Method di 5 Class

| Class | Jumlah `@Override` | Method yang Di-override | Sumber Induk / Interface |
| :--- | :---: | :--- | :--- |
| `Panitia` | 1 | `displayInfo()` | `Pengguna` |
| `PerwakilanRombel` | 1 | `displayInfo()` | `Pengguna` |
| `CabangLomba` | 2 | `equals(Object)`, `hashCode()` | `java.lang.Object` |
| `BayarDana` | 2 | `prosesBayar(int)`, `getNamaMetode()` | `Pembayaran` |
| `BayarTunai` | 2 | `prosesBayar(int)`, `getNamaMetode()` | `Pembayaran` |

### Contoh Kode Overriding

**a. Override dari Abstract Class (`Panitia` & `PerwakilanRombel`):**
```java
// src/model/user/Panitia.java
@Override
public void displayInfo() {
    IO.println("Panitia     : " + getNama() + " (Divisi " + divisi + ")");
}

// src/model/user/PerwakilanRombel.java
@Override
public void displayInfo() {
    IO.println("ID Peserta  : " + getId());
    IO.println("Nama Tim    : " + namaTim + " (Ketua: " + getNama() + ")");
    IO.println("Asal Rombel : " + namaRombel);
    IO.println("Kontak      : " + kontak);
}
```

**b. Override dari Interface (`BayarDana` & `BayarTunai`):**
```java
// src/payment/BayarDana.java
@Override
public boolean prosesBayar(int nominal) {
    return nominal > 0;
}

@Override
public String getNamaMetode() {
    return "Transfer DANA (" + nomorTujuan + " a.n. " + atasNama + ")";
}
```

**c. Override dari `Object` (`CabangLomba` untuk keunikan `Set<CabangLomba>`):**
```java
// src/model/lomba/CabangLomba.java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof CabangLomba)) return false;
    CabangLomba other = (CabangLomba) o;
    return Objects.equals(idLomba, other.idLomba);
}

@Override
public int hashCode() {
    return Objects.hashCode(idLomba);
}
```

---

## 4. Overloading (1 Pasang Constructor Overloading)

Saat ini hanya terdapat **1 pasang overloading** (constructor overloading) pada class `IslException` di `src/exception/IslException.java`. Belum ada method overloading pada class lainnya.

```java
// src/exception/IslException.java
public class IslException extends Exception {
    private static final long serialVersionUID = 1L;

    // Constructor 1: hanya pesan error
    public IslException(String pesan) {
        super(pesan);
    }

    // Constructor 2 (Overloading): pesan error + penyebab asli (Throwable)
    public IslException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
```

---

## 5. Polymorphism (Polimorfisme)

Diterapkan pada **2 hierarki** (runtime/subtype polymorphism):

### A. Polimorfisme via Interface `Pembayaran`
Di `Main.prosesPembayaranDanSimpan()`, objek `BayarDana` maupun `BayarTunai` ditampung ke variabel bertipe `Pembayaran`, lalu diproses seragam oleh `PendaftaranService` tanpa perlu `if/else` pengecekan kelas aslinya:

```java
// src/Main.java
Pembayaran metode = pilihDuaOpsi(
        "Pilih metode (1/2): ", "1", "2", "Metode tidak valid! Pilih 1 (DANA) atau 2 (Tunai).")
        ? new BayarDana()
        : new BayarTunai();

// src/service/PendaftaranService.java
public boolean daftarkanPeserta(Pendaftaran pendaftaran, Pembayaran metode, String buktiBayar)
        throws IslException {
    ...
    if (!metode.prosesBayar(total)) { // memanggil implementasi BayarDana atau BayarTunai
        pulihkanKuotaLomba(pendaftaran);
        return false;
    }
    pendaftaran.setPembayaran(metode.getNamaMetode(), buktiBayar);
    ...
}
```

### B. Polimorfisme via Inheritance `Pengguna`
`Panitia` dan `PerwakilanRombel` sama-sama merupakan turunan `Pengguna`, sehingga keduanya bisa diperlakukan sebagai `Pengguna` dengan perilaku `displayInfo()` masing-masing saat runtime.

---

## 6. Enkapsulasi

Enkapsulasi diterapkan untuk menjaga agar data sensitif dan aturan bisnis tidak bisa diubah sembarangan dari luar class:

1. **Seluruh atribut dibuat `private`** (sebagian `final` agar immutable setelah dibuat, misalnya `idLomba`, `idPendaftaran`, `peserta`).
2. **Akses baca hanya lewat getter & unmodifiable view:**
   ```java
   // src/model/transaksi/Pendaftaran.java
   public Set<CabangLomba> getDaftarLombaDipilih() {
       return Collections.unmodifiableSet(daftarLombaDipilih);
   }
   ```
3. **Perubahan state dikontrol lewat method bervalidasi (bukan setter bebas):**
   ```java
   // src/model/lomba/CabangLomba.java
   public void kurangiKuota() throws IslException {
       if (this.kuota <= 0) {
           throw new IslException("Kuota lomba '" + namaLomba + "' (" + idLomba + ") sudah penuh (sisa: " + kuota + ").");
       }
       this.kuota--;
   }

   public void pulihkanKuota() {
       this.kuota++;
   }

   // src/model/transaksi/Pendaftaran.java
   public void verifikasi(boolean setuju) {
       this.statusBayar = setuju ? "LUNAS" : "DITOLAK";
   }
   ```
