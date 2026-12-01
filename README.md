# BOOLBET88 - Back-Office Database Management System

> **Aplikasi Desktop Java OOP + Swing (Pure-Coded GUI) + MySQL (JDBC)**  
> Tugas Akhir Mata Kuliah Pemrograman Berorientasi Objek (PBO)

![Poster BOOLBET88](boolbet88.jpg)

---

## 1. Filosofi & Gambaran Umum
**BOOLBET88** adalah simulasi sistem manajemen basis data (*back-office*) situs *online gaming/casino* dari sudut pandang **Admin Database**.
- Nama **BOOLBET88** berasal dari gabungan:
  - **BOOL**: Tipe data fundamental `boolean` (`true` atau `false`) dalam Java, merepresentasikan dua hasil taruhan: menang (*true*) atau kalah (*false*).
  - **BET**: Istilah taruhan pada sistem permainan.
  - **88**: Simbol angka keberuntungan.
- Aplikasi berfokus murni pada operasional *back-office* data: autentikasi admin, manajemen data pemain (*Player*), katalog permainan (*Game*), dan audit transaksi (*Transaction*) dengan sinkronisasi saldo otomatis (tanpa logika atau animasi permainan judi).

---

## 2. Struktur Proyek
Proyek disusun dengan tepat **15 file `.java`** tanpa penggunaan *Java Generics* pada interface CRUD, tanpa DAO/Repository terpisah, dan tanpa *GUI Builder XML* NetBeans:

```text
boolbet88/
├── database/
│   └── boolbet88_db.sql            # Script skema database & seed data
├── lib/
│   └── mysql-connector-j.jar       # MySQL JDBC Driver Connector
├── src/
│   └── boolbet88/
│       ├── util/
│       │   ├── Koneksi.java        # Pengelola koneksi JDBC MySQL
│       │   └── DataException.java  # Custom checked exception untuk validasi & SQL
│       ├── model/
│       │   ├── Crud.java           # Interface kontrak CRUD non-generic
│       │   ├── Person.java         # Abstract superclass pengguna
│       │   ├── Admin.java          # Subclass Admin dengan autentikasi
│       │   ├── Player.java         # Subclass Player + implementasi CRUD
│       │   ├── Game.java           # Abstract superclass Game + implementasi CRUD
│       │   ├── SlotGame.java       # Subclass Game Slot (Reel)
│       │   ├── TableGame.java      # Subclass Game Meja Casino
│       │   └── Transaction.java    # Model transaksi ACID (Deposit/Withdraw)
│       └── view/
│           ├── LoginForm.java      # GUI Login Admin (Entry point main())
│           ├── MainMenu.java       # GUI Dashboard navigasi modul
│           ├── PlayerForm.java     # GUI CRUD Master Player
│           ├── GameForm.java       # GUI CRUD Master Game
│           └── TransactionForm.java# GUI CRUD Master Transaksi
├── run.bat                         # Runner script untuk Windows
├── run.sh                          # Runner script untuk Linux / macOS
└── README.md                       # Dokumentasi resmi proyek
```

---

## 3. Penerapan Konsep OOP (Pemrograman Berorientasi Objek)

1. **Encapsulation (Enkapsulasi):**
   - Seluruh atribut model dideklarasikan `protected` atau `private`.
   - Akses atribut dimediasi melalui *getter* dan *setter* serta validasi sebelum dieksekusi ke database.
2. **Inheritance (Pewarisan):**
   - `Person` (Superclass) diturunkan ke `Admin` dan `Player`.
   - `Game` (Superclass) diturunkan ke `SlotGame` dan `TableGame`.
3. **Polymorphism (Polimorfisme):**
   - Pemanggilan `getRole()` pada referensi `Person`:
     - Objek `Admin` menghasilkan `"Admin Database (<divisi>)"`.
     - Objek `Player` menghasilkan `"Player - <statusAkun>"`.
   - Pemanggilan `getAturan()` pada referensi `Game`:
     - Objek `SlotGame` menghasilkan aturan berbasis jumlah reel dan minimum bet.
     - Objek `TableGame` menghasilkan aturan jenis meja dan minimum bet.
4. **Abstraction (Abstraksi) & Interface:**
   - `Person` dan `Game` merupakan `abstract class`.
   - `Crud` adalah antarmuka (*interface*) tanpa generic type yang mewajibkan method `tambah()`, `ubah()`, `hapus()`, dan `tampil(DefaultTableModel model)`.
5. **Database Transaction & Data Integrity (ACID):**
   - Pada `Transaction.java`, transaksi menggunakan `conn.setAutoCommit(false)`, `conn.commit()`, dan `conn.rollback()`.
   - Penarikan dana (*Withdraw*) memeriksa saldo terlebih dahulu; jika saldo kurang, transaksi otomatis dibatalkan (*rollback*).
   - Penghapusan data `Player` dan `Game` memvalidasi riwayat transaksi; jika masih terdapat riwayat, penghapusan ditolak dengan melempar `DataException`.

---

## 4. Persiapan Lingkungan & Database

### A. Persiapan Database MySQL
1. Pastikan servis **MySQL** (misalnya via XAMPP, Laragon, Docker, atau MySQL Server langsung) telah aktif pada port default `3306`.
2. Buka phpMyAdmin, DBeaver, HeidiSQL, atau Terminal MySQL.
3. Import file:
   ```text
   database/boolbet88_db.sql
   ```
   Atau jalankan query berikut:
   ```bash
   mysql -u root -p < database/boolbet88_db.sql
   ```

### B. Kredensial Database Default
Konfigurasi koneksi pada `src/boolbet88/util/Koneksi.java`:
- **Host:** `localhost:3306`
- **Database:** `boolbet88_db`
- **User:** `root`
- **Password:** `""` (kosong)

### C. Akun Login Default
- **Username:** `admin`
- **Password:** `admin123`
- **Divisi:** `Database & Risk`

---

## 5. Cara Menjalankan Aplikasi

### Opsi 1: Menggunakan Script Otomatis
- **Windows:** Cukup klik ganda file `run.bat` atau jalankan via Command Prompt / PowerShell:
  ```cmd
  run.bat
  ```
- **Linux / macOS:**
  ```bash
  chmod +x run.sh
  ./run.sh
  ```

### Opsi 2: Manual via Terminal
1. Buka terminal di direktori proyek `boolbet88`.
2. Buat direktori output:
   ```cmd
   mkdir bin
   ```
3. Kompilasi source code:
   - **Windows:**
     ```cmd
     javac -encoding UTF-8 -cp "lib/*" -d bin src/boolbet88/util/*.java src/boolbet88/model/*.java src/boolbet88/view/*.java
     ```
   - **Linux / macOS:**
     ```bash
     javac -encoding UTF-8 -cp "lib/*" -d bin src/boolbet88/util/*.java src/boolbet88/model/*.java src/boolbet88/view/*.java
     ```
4. Jalankan aplikasi:
   - **Windows:**
     ```cmd
     java -cp "bin;lib/*" boolbet88.view.LoginForm
     ```
   - **Linux / macOS:**
     ```bash
     java -cp "bin:lib/*" boolbet88.view.LoginForm
     ```
