# Gagasin.Aja LMS

Platform web Learning Management System (LMS) untuk pelatihan, proofreading, dan pendampingan kompetisi esai ilmiah bagi pelajar (SMA/SMK/MA) serta mahasiswa di Indonesia.

Tagline: `GAGAS. BAHAS. TUNTAS.`

Aplikasi ini dibangun menggunakan Java Servlet, JSP, JDBC, Apache Tomcat Embedded, Pure CSS, dan Vanilla JavaScript tanpa framework eksternal.

## Paket Layanan

Seluruh perhitungan harga diproses di sisi server melalui turunan `ServicePackage` (`ProofreadingPackage`, `RegularBatchPackage`, `OneOnOnePackage`) dan disinkronkan dengan kalkulator di halaman depan serta halaman checkout.

| Kode Paket | Nama Layanan | Tarif | Fasilitas Utama |
| :--- | :--- | :--- | :--- |
| `PROOFREADING` | 01. Proofreading | <= 7 halaman: Rp20.000<br>8 sampai 12 halaman: Rp35.000<br>13 sampai 15 halaman: Rp40.000<br>>= 16 halaman: Rp40.000 + Rp1.000/halaman tambahan | Pemeriksaan tata bahasa dan EYD/EYI, 1x revisi naskah, akses room chat mentor setelah validasi |
| `REGULER_BATCH` | 02. Kelas Reguler (Mentoring / Batch) | Rp20.000 / orang | Materi terstruktur di LMS, tugas praktik dan submission, forum diskusi kelas akses lifetime, Lounge Pejuang |
| `ONE_ON_ONE` | 03. Kelas One on One | Individu: Rp65.000<br>Tim: Rp80.000 | Room chat privat bersama mentor, 3x pertemuan (masing-masing 1 jam), pendampingan hingga submission, timeline pengerjaan, 2x proofreading |

Pengguna dapat memilih lebih dari satu paket sekaligus dalam satu pesanan (`MULTI_PAKET`). Dua kode promo tersedia di `OrderService` dan `ProofreadingPackage`:
- `PEJUANG10` untuk potongan 10% dari total pesanan
- `GAGASIN5K` untuk potongan langsung Rp5.000

## Peran Pengguna dan Hak Akses

| Peran | Akses Utama |
| :--- | :--- |
| Guest | Membuka landing page, mencoba kalkulator harga multi-paket, melihat alur pendaftaran LMS, membaca info lomba, lalu daftar atau masuk |
| Student | Melakukan checkout multi-paket, membentuk tim untuk paket One on One Tim, mengunggah foto bukti transfer, mem-bookmark lomba, serta membuka materi premium, ruang pengumpulan esai, jadwal mentoring, timeline, dan room chat setelah pembayaran divalidasi Admin |
| Mentor | Melihat antrean draf esai peserta, memberi skor dan catatan revisi, menjadwalkan sesi mentoring serta timeline milestone, mengelola materi/template belajar, dan membalas pesan di room chat |
| Admin | Memeriksa foto bukti pembayaran (termasuk pratinjau zoom), memvalidasi pembayaran sambil menugaskan mentor, mengelola akun pengguna, kompetisi, sumber belajar, pesanan, serta room chat |

## Fitur Utama

1. **Landing page dan kalkulator multi-paket**
   Pengunjung dapat memilih 1 hingga 3 paket sekaligus dengan penjumlahan otomatis. Pilihan paket disimpan di `HttpSession` (`pendingCheckoutQuery`) agar setelah login atau registrasi pengguna langsung diarahkan ke halaman checkout dengan paket yang sama.
2. **Checkout multi-paket, upload bukti bayar, dan Payment Gate**
   `PackageOrderServlet` (`@MultipartConfig`) menerima unggahan gambar JPG, PNG, WEBP, atau GIF hingga 6 MB ke folder `uploads/payments/` dan menampilkannya lewat `MediaServlet`. Fitur LMS berbayar (`/submissions`, `/mentorship`, `/chat`, dan materi premium di `/resources`) tetap terkunci bagi `Student` hingga Admin memvalidasi pembayaran.
3. **Room chat internal LMS**
   Menggantikan grup eksternal dengan tiga tipe room (`MENTOR_DIRECT`, `BATCH_CLASS`, `PEJUANG_LOUNGE`). Saat Admin memvalidasi pesanan `ONE_ON_ONE` atau `PROOFREADING`, sistem otomatis membuat room privat antara peserta dan mentor. Pesan mendukung kirim, edit, hapus, serta polling tiap 5 detik.
4. **Ruang esai dan kuota revisi**
   Peserta mengunggah tautan draf esai, mentor menilai dan memberi umpan balik, lalu peserta dapat mengirim revisi selama kuota masih tersedia. Pengurangan kuota dikunci dengan `synchronized` di `EssaySubmission.consumeRevisionQuota()` dan melempar `QuotaExceededException` jika habis.
5. **Mentoring dan timeline milestone**
   Menyimpan jadwal pertemuan mentoring (hingga 3 sesi untuk One on One) dan daftar target pengerjaan (`TimelineMilestone`) dengan status penyelesaian yang dapat diperbarui.
6. **Pusat informasi kompetisi dan sumber belajar**
   Menyediakan katalog lomba esai (pencarian kata kunci, filter jenjang Pelajar/Mahasiswa/Umum, filter lomba gratis, dan bookmark) serta repositori modul (`EssayModule`) dan template (`EssayTemplate`).

## Arsitektur dan Struktur Direktori

Aplikasi menerapkan arsitektur berlapis (`Servlet -> Service -> JDBC DAO -> MySQL/H2`) dengan 62 file sumber Java, 13 halaman JSP (ditambah 2 partial), dan 15 tabel database.

```text
Platform-Startup-GagasinAja/
├── backend/
│   ├── config/
│   │   └── db.properties              # Konfigurasi koneksi dual-mode JDBC (auto / mysql / h2)
│   ├── lib/                           # JAR Tomcat Embedded 9, ECJ, MySQL Connector/J, H2
│   └── src/main/java/com/gagasinaja/
│       ├── contract/                  # Interface: CrudRepository, Payable, Reviewable (3 file)
│       ├── dao/                       # DBConnectionManager + 7 JDBC DAO (8 file)
│       ├── exception/                 # GagasinException + 5 custom exception (6 file)
│       ├── model/                     # Entitas domain OOP (23 file)
│       ├── service/                   # Logika bisnis & transaksi (7 file)
│       ├── servlet/                   # AppLauncher, BaseServlet + 10 web servlet (12 file)
│       └── util/                      # PasswordUtil, CurrencyUtil, ValidationUtil (3 file)
├── database/
│   ├── schema_mysql.sql               # DDL 15 tabel lengkap dengan Foreign Key & CASCADE
│   ├── seed_data.sql                  # Data awal akun demo, lomba, modul, template, dan chat room
│   └── PANDUAN_DATABASE.md            # Panduan integrasi MySQL XAMPP & H2
├── docs/                              # Dokumen PRD dan materi presentasi
├── frontend/
│   ├── WEB-INF/
│   │   ├── web.xml                    # Konfigurasi Servlet 3.1 & session timeout 30 menit
│   │   └── views/                     # 13 file JSP + partials/header.jspf & footer.jspf
│   ├── assets/
│   │   ├── css/                       # style.css, sidebar.css, island-nav.css
│   │   ├── img/                       # Aset visual halaman autentikasi
│   │   └── js/                        # app.js (kalkulator, sidebar, modal, polling chat)
│   └── index.jsp                      # Forward awal ke /home
├── uploads/payments/                  # Lokasi penyimpanan foto bukti transfer
├── DESIGN.md                          # Token desain, palet warna WCAG AA, dan tipografi
└── run.bat                            # Skrip kompilasi dan jalankan server untuk Windows
```

## Daftar Endpoint Web

| Endpoint | Servlet | Fungsi |
| :--- | :--- | :--- |
| `/`, `/home`, `/landing` | `LandingServlet` | Halaman depan publik, katalog paket, kalkulator harga, dan daftar lomba |
| `/login`, `/register`, `/logout`, `/profile` | `AuthServlet` | Autentikasi, registrasi Pelajar/Mahasiswa, pengelolaan `HttpSession`, dan pengaturan profil |
| `/dashboard` | `DashboardServlet` | Dashboard LMS sesuai peran (`student-dashboard`, `mentor-dashboard`, `admin-dashboard`) |
| `/orders` | `PackageOrderServlet` | Checkout multi-paket, upload foto bukti transfer, verifikasi Admin, dan manajemen tim |
| `/media/payment` | `MediaServlet` | Menyajikan file foto bukti pembayaran dari `uploads/payments/` dengan cek path traversal |
| `/competitions` | `CompetitionServlet` | Katalog, pencarian, filter, bookmark, dan CRUD lomba esai |
| `/resources` | `ResourceServlet` | Modul belajar dan template esai (termasuk pembatasan materi premium) |
| `/submissions` | `SubmissionServlet` | Unggah draf esai, review mentor, dan pengajuan revisi |
| `/mentorship` | `MentorshipServlet` | Jadwal sesi mentoring dan pengelolaan timeline milestone |
| `/chat` | `ChatServlet` | Room chat privat mentor, forum kelas reguler, Lounge Pejuang, dan endpoint polling `?poll=json` |

## Teknologi yang Digunakan

| Komponen | Detail |
| :--- | :--- |
| Bahasa Backend | Java (terverifikasi kompilasi pada JDK 17; `run.bat` mendukung JDK 27 atau `javac`/`java` di `PATH`) |
| Server Web | Apache Tomcat Embedded `9.0.125` + Eclipse Compiler for Java (`ecj-3.47.0.jar`) |
| Database & Driver | MySQL (`mysql-connector-j-26.10.0.jar`) dan H2 Embedded (`h2-2.6.260.jar`) |
| Template & Antarmuka | JSP 3.1, Pure CSS (`Outfit` dan `Plus Jakarta Sans`), Vanilla JavaScript |

## Konfigurasi Database (Dual-Mode JDBC)

Pengaturan koneksi berada di `backend/config/db.properties` dengan tiga pilihan `db.mode`:
- `auto` (bawaan): mengecek MySQL di `127.0.0.1:3306`; jika aktif, aplikasi membuat database `db_gagasin_aja` dan memakai MySQL. Jika MySQL belum menyala, aplikasi otomatis beralih ke H2 Embedded di `./database/gagasin_local`.
- `mysql`: mewajibkan koneksi ke server MySQL lokal.
- `h2`: langsung memakai database file H2 lokal tanpa MySQL/XAMPP.

Saat server pertama kali menyala, `DBConnectionManager.ensureSchemaAndSeed()` otomatis membuat 15 tabel dan mengisi data awal apabila tabel `users` masih kosong. Jika memakai MySQL lokal, sesuaikan `db.mysql.user` dan `db.mysql.password` di `backend/config/db.properties` dengan kredensial MySQL Anda (hindari meng-commit password asli ke repositori publik). Untuk import manual lewat phpMyAdmin, jalankan `database/schema_mysql.sql` lalu `database/seed_data.sql`.

## Cara Menjalankan

### Prasyarat
- Java Development Kit (JDK) 17 atau lebih baru dengan `javac` dan `java` tersedia di terminal.
- MySQL / XAMPP opsional (jika tidak aktif, H2 Embedded berjalan otomatis pada mode `auto`).

### Windows

Jalankan skrip bawaan dari root proyek:

```bat
run.bat
```

### macOS dan Linux

Kompilasi seluruh kode Java lalu jalankan `AppLauncher` (gunakan tanda titik dua `:` sebagai pemisah classpath):

```bash
mkdir -p build/classes
find backend/src/main/java -name "*.java" > build/sources.txt
javac -encoding UTF-8 -cp "backend/lib/*" -d build/classes @build/sources.txt
java -cp "build/classes:backend/lib/*" com.gagasinaja.servlet.AppLauncher 8080
```

Ganti angka `8080` dengan port lain jika port bawaan sedang dipakai. Setelah muncul pesan `TOMCAT_READY`, buka `http://localhost:8080/` di browser.

## Akun Demo

Semua akun bawaan hasil seeding menggunakan password `gagasin123`.

| Peran | Nama | Email | Keterangan |
| :--- | :--- | :--- | :--- |
| Admin | Tim Admin Gagasin Aja | `admin@gagasin.aja` | Verifikasi pembayaran, penugasan mentor, CRUD penuh |
| Mentor | Kak Nadia Juara Esai | `mentor@gagasin.aja` | Review esai, jadwal mentoring, forum Kelas Reguler |
| Mentor | Kak Bagas Riset | `bagas.mentor@gagasin.aja` | Review esai, jadwal mentoring, Lounge Pejuang |
| Student (Mahasiswa) | Wahyuni Salsabila | `student@gagasin.aja` | Universitas Telkom |
| Student (Pelajar) | Raka Pratama | `pelajar@gagasin.aja` | SMAN 1 Bandung |

## Penerapan Konsep PBO (OOP)

| Konsep | Implementasi pada Kode |
| :--- | :--- |
| Enkapsulasi & Access Modifier | Atribut sensitif `private` (`passwordHash`, `remainingRevisions`), atribut warisan `protected` (`userId`, `basePrice`), serta mapper internal package-private di DAO |
| Inheritance & Abstract Class | `User` (`Student`, `Mentor`, `Admin`), `ServicePackage` (3 kelas paket), `LearningResource` (`EssayModule`, `EssayTemplate`), `BaseServlet` |
| Interface & Polymorphism | `CrudRepository<T, ID>` di 7 DAO, `Payable` di `ServicePackage` dan `Order`, `Reviewable` di `EssaySubmission` |
| Method & Constructor Overloading | `ProofreadingPackage.calculatePrice(int)` vs `(int, String)`, `OneOnOnePackage.calculatePrice(int)` vs `(String)`, `CompetitionService.searchCompetitions(...)` |
| Static Nested Class | `ProofreadingPackage.PriceTier`, `EssaySubmission.RevisionLog`, `EssayTeam.TeamMember` |
| `final` & `synchronized` | Utility `final class` (`PasswordUtil`, `CurrencyUtil`, `ValidationUtil`), `final` method `User.verifyPassword()`, serta `synchronized` pada `DBConnectionManager`, `OrderService.verifyOrderPayment()`, `EssaySubmission.consumeRevisionQuota()`, `MentorshipService.scheduleSession()`, dan `ChatService.sendMessage()` |
| Agregasi & Komposisi | Agregasi: `EssayTeam` terhadap `Student` dan `ChatRoom` terhadap `User`. Komposisi (`ON DELETE CASCADE`): `Order` dengan `OrderItem`/`Payment`, `ChatRoom` dengan `ChatMessage`, `EssaySubmission` dengan `EssayReview`, dan `MentorshipProgram` dengan `MentorshipSession`/`TimelineMilestone` |

## Dokumentasi Terkait

- [DESIGN.md](DESIGN.md): panduan sistem desain, token warna, tipografi, dan aturan antarmuka
- [database/PANDUAN_DATABASE.md](database/PANDUAN_DATABASE.md): langkah integrasi database MySQL XAMPP dan H2
- [docs/PRD_GAGASIN_AJA.md](docs/PRD_GAGASIN_AJA.md): dokumen kebutuhan produk, diagram alur, dan diagram kelas
