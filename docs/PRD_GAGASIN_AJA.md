# PRD & Cetak Biru Arsitektur PBO — GAGASIN.AJA (`@gagasin.aja`)

> **Platform Web Pendampingan & Manajemen Kompetisi Esai Ilmiah Berbasis Java OOP**
> Tagline Resmi: **"GAGAS. BAHAS. TUNTAS."** | Instagram: `@gagasin.aja` | Target Pengguna: **Pelajar & Mahasiswa**

---

## Bagian 0: Evaluasi PRD Lama, Kelayakan Bahasa Java & Rencana Perombakan

### Apakah Memakai Bahasa Java Saja Aman?
**Sangat aman — bahkan jauh lebih tepat dibandingkan Python pada draf sebelumnya.**
Seluruh syarat mata kuliah yang ditentukan merupakan fitur bawaan (*native*) ekosistem **Java**:
1. **Keyword modifier ketat** (`private`, `protected`, `public`, *package-private*, `final`, `static`, `synchronized`, `abstract`, `interface`) dicek langsung oleh *compiler* Java (`javac`), sehingga bukti penerapan PBO-nya autentik dan tidak sekadar konvensi penamaan seperti di Python.
2. **Java Servlet & `HttpSession`** adalah standar web native Java untuk menangani request HTTP (`doGet`, `doPost`), autentikasi sesi, dan operasi **Update / Delete** data.
3. **JDBC (`java.sql.*`)** adalah API standar Java untuk koneksi database relasional, *prepared statement*, transaksi (`commit`/`rollback`), serta operasi CRUD.
4. **Java Collections (`List`, `Map`, `Set`) & Custom Exception** terintegrasi langsung di seluruh lapisan aplikasi.

### Hasil Audit & Perombakan (PRD Lama vs Kebutuhan Baru)

| Aspek | Kondisi di Draf PDF Lama | Masalah / Celah yang Ditemukan | Solusi di PRD Baru (Hasil Rombak) |
| :--- | :--- | :--- | :--- |
| **Bahasa & Stack** | Python + SQLite | Tidak memenuhi syarat **Java Servlet**, **JDBC**, **`HttpSession`**, `synchronized`, `final`, dan `static class`. | Dirombak penuh ke **Java (Servlet + JSP/HTML-CSS-JS + JDBC + MySQL/H2)** dengan animasi web modern. |
| **Paket Layanan** | *Free Individual, Gagas Basic, Gagas Review Team, Gagas Tuntas Team* | Tidak sesuai dengan poster resmi **Paket Layanan Gagasin.Aja**. | Disamakan 100% dengan poster: **01. Proofreading** (berdasarkan halaman), **02. Kelas Reguler / Batch (Rp20.000)**, **03. Kelas One on One (Individu Rp65.000 / Tim Rp80.000)** + akun dasar gratis. |
| **Target Peserta** | Hanya mahasiswa | Startup menargetkan **pelajar** dan **mahasiswa**. | Class `Student` memiliki atribut `educationLevel` (`PELAJAR` / `MAHASISWA`) dan `institution` (Sekolah/Kampus). |
| **Integrasi WhatsApp** | Belum ada | Kebutuhan bisnis memiliki **Grup Pejuang**, **Grup Hunting Lomba**, **Grup Diskusi Lifetime**, dan **Grup WA Eksklusif**. | Ditambahkan modul **WhatsApp Community & Group Hub** dengan validasi hak akses berbasis paket di backend. |
| **Konsep OOP Hilang** | Belum ada Overloading, Agregasi, `final`, `static class`, `synchronized`, Exception, CRUD Update/Delete | Berisiko tidak lulus rubrik kelengkapan konsep PBO. | Setiap konsep dipasang pada kasus bisnis nyata (misal `synchronized` untuk cegah *race condition* kuota revisi & jadwal sesi mentor). |
| **Tampilan & Animasi** | Hanya konsep antarmuka dasar | Kebutuhan adanya animasi di website. | Ditambahkan spesifikasi micro-animation CSS/JS, kalkulator harga interaktif, *scroll reveal*, dan progress timeline. |

### Rekomendasi Fitur Tambahan (Nilai Plus Startup & Nilai Plus PBO)
1. **Kalkulator Harga Proofreading Real-Time**: Menghitung tarif otomatis berdasarkan jumlah halaman (termasuk logika biaya tambahan mulai halaman ke-16 sebesar Rp1.000/halaman) dengan animasi transisi di frontend dan validasi ulang di backend Java.
2. **Manajemen Kuota Revisi & Pertemuan Anti-Bentrok (`synchronized`)**: Mengunci jatah revisi (1x pada Proofreading, 2x pada One on One) dan kuota 3x pertemuan @1 jam agar tidak bisa ditembus meskipun tombol diklik bersamaan.
3. **Timeline Pengerjaan Submission Tracker**: Fitur khusus dari paket One on One untuk menyusun milestone dari ide, outline, draf, proofreading, hingga final submission lomba.
4. **Mode Pendaftaran Tim (`EssayTeam`)**: Khusus paket One on One Tim (Rp80.000), ketua tim dapat menambahkan dan mengelola anggota tim (contoh ideal **Agregasi**).
5. **Validasi Akses Grup WhatsApp Otomatis**: Tautan invite **Grup Diskusi Lifetime** atau **Grup WA Eksklusif Pendampingan** hanya terbuka setelah pembayaran order berstatus `VERIFIED`.

---

## 1. Fitur Aplikasi dan Rinciannya

Aplikasi web **Gagasin Aja** dirancang menggunakan arsitektur berlapis (*Servlet Controller -> Service -> JDBC DAO -> Database*) dengan **8 modul fitur utama**:

### Fitur 1: Landing Page Beranimasi & Katalog Paket Layanan
- **Tujuan**: Halaman depan publik untuk memperkenalkan layanan `@gagasin.aja`, keunggulan pendampingan esai ilmiah nasional–internasional, dan pilihan paket.
- **Rincian Fungsional**:
  - Menampilkan 3 paket utama sesuai poster + opsi **Akun Dasar (Gratis)** untuk mengakses katalog lomba publik:
    1. **01. Proofreading** (pemeriksaan & penyempurnaan naskah, fasilitas **1x revisi**):
       - <= 7 halaman: **Rp20.000**
       - 8 - 12 halaman: **Rp35.000**
       - 13 - 15 halaman: **Rp40.000**
       - >= 16 halaman: **Rp40.000 + Rp1.000/halaman tambahan** (berlaku mulai halaman ke-16; contoh 18 halaman = Rp40.000 + (18 - 15) x Rp1.000 = Rp43.000).
    2. **02. Kelas Reguler (Mentoring / Batch)** — **Rp20.000 / orang (Online)**:
       - Pemaparan materi terstruktur, tugas praktik & submission, akses **Grup Diskusi Lifetime**, dan **Grup Pejuang**.
    3. **03. Kelas One on One** — **Individu Rp65.000** / **Tim Rp80.000**:
       - Group WhatsApp Eksklusif Pendampingan, **3x pertemuan @1 jam**, pendampingan hingga submission, penyusunan timeline pengerjaan, dan **2x proofreading**.
  - **Kalkulator Harga Proofreading Interaktif**: Slider/input jumlah halaman yang otomatis menghitung total biaya dan langsung meneruskan nilai tersebut ke halaman checkout.
  - **Animasi Web**: *Fade-up scroll reveal*, *floating hero illustration*, animasi kartu paket saat di-hover, transisi tab kategori Individu/Tim, dan *animated counter*.

### Fitur 2: Autentikasi, Profil Multi-Jenjang & Session Management
- **Tujuan**: Mengamankan akses berdasarkan peran serta mengelola sesi pengguna dengan `HttpSession`.
- **Rincian Fungsional**:
  - **Registrasi (`Register`)**: Pendaftaran akun `Student` dengan pilihan jenjang **Pelajar** (SMA/SMK/MA) atau **Mahasiswa**, nama institusi, email, nomor WhatsApp, dan password yang di-hash.
  - **Login & Session (`AuthServlet`)**: Validasi kredensial; jika berhasil, sistem membuat `HttpSession` berisi objek pengguna, `role` (`STUDENT`, `MENTOR`, `ADMIN`), dan mengarahkan ke dashboard sesuai peran secara polimorfik.
  - **Update Profil & Hapus/Nonaktifkan Akun**: Pengguna dapat memperbarui nama, institusi, nomor WhatsApp, dan password (*Update*), atau Admin/user menonaktifkan/menghapus akun (*Delete*) dengan konfirmasi modal.
  - **Logout**: Menghapus seluruh atribut dan memanggil `session.invalidate()`.

### Fitur 3: Pemesanan Paket, Pembayaran & Manajemen Tim (`EssayTeam`)
- **Tujuan**: Memproses pendaftaran paket, pembentukan tim untuk One on One Tim, dan pencatatan transaksi.
- **Rincian Fungsional**:
  - **Buat Order (`Create`)**: Student memilih paket -> sistem menghitung harga melalui method polimorfik `calculatePrice(...)`. Untuk One on One Tim, Student membentuk objek `EssayTeam` berisi daftar anggota.
  - **Simulasi Pembayaran & Upload Bukti**: Membuat entitas `Payment` yang terikat komposisi dengan `Order`, memilih metode transfer/QRIS, dan mengirim bukti/referensi pembayaran.
  - **Update & Verifikasi Admin**: Admin meninjau order masuk, memverifikasi pembayaran (`PENDING -> VERIFIED` atau `REJECTED`), serta menugaskan `Mentor` pendamping.
  - **Batalkan / Hapus Order (`Update / Delete`)**: Student dapat membatalkan atau menghapus order yang masih berstatus `PENDING` (menghapus `Order` sekaligus menghapus `Payment` terkait melalui relasi komposisi).

### Fitur 4: Pusat Informasi Kompetisi (Competition Hub)
- **Tujuan**: Mengumpulkan informasi lomba esai ilmiah tingkat Pelajar dan Mahasiswa (Nasional & Internasional) secara terpusat.
- **Rincian Fungsional**:
  - Menampilkan nama lomba, penyelenggara, tema, kategori jenjang (`PELAJAR`, `MAHASISWA`, `UMUM`), biaya pendaftaran, batas waktu (*deadline*), dan tautan pendaftaran resmi.
  - **Pencarian & Filter (*Method Overloading*)**: Cari berdasarkan kata kunci saja, atau kombinasi kata kunci + jenjang + status biaya.
  - **Bookmark Lomba**: Student dapat menyimpan lomba target agar terhubung dengan penyusunan draf dan timeline.
  - **CRUD Penuh oleh Admin**: Tambah lomba baru (*Create*), ubah jadwal/detail lomba (*Update*), dan hapus lomba yang sudah selesai/kadaluarsa (*Delete*).

### Fitur 5: Pusat Sumber Belajar (Learning Resources)
- **Tujuan**: Menyediakan modul pembelajaran penulisan esai ilmiah dan template naskah terstandar.
- **Rincian Fungsional**:
  - Memisahkan tipe konten menjadi `EssayModule` (materi pembahasan & strategi juara) dan `EssayTemplate` (format kerangka esai siap pakai).
  - **Pembatasan Hak Akses**: Materi gratis dapat diakses semua akun terdaftar, sedangkan modul/template lanjutan terkunci untuk peserta yang sudah memiliki paket aktif (`Kelas Reguler` / `One on One`).
  - **CRUD oleh Admin/Mentor**: Tambah materi/template baru (*Create*), perbarui link/deskripsi file (*Update*), dan hapus materi (*Delete*).

### Fitur 6: Ruang Kerja Esai, Proofreading & Review Naskah
- **Tujuan**: Mengelola pengumpulan draf esai, tugas praktik Kelas Reguler, layanan Proofreading, serta riwayat perbaikan naskah.
- **Rincian Fungsional**:
  - **Unggah Draf (`Create`)**: Student mengunggah judul, tautan/berkas draf, jumlah halaman, dan jenis pengumpulan (Tugas Batch / Proofreading / Pendampingan 1-on-1).
  - **Update & Delete Draf**: Student dapat memperbarui judul/catatan draf (*Update*) atau menghapus draf (*Delete*) selama belum masuk tahap review final; penghapusan draf otomatis menghapus riwayat review di dalamnya (komposisi).
  - **Review Mentor & Konsumsi Kuota (`synchronized`)**: Mentor membuka antrean naskah, memberikan skor, catatan koreksi, dan tautan hasil proofreading.
  - **Unggah Revisi**: Student dapat mengirim revisi selama kuota belum habis (1x untuk Proofreading, 2x proofreading untuk One on One). Jika kuota habis, sistem melempar `QuotaExceededException`.

### Fitur 7: Manajemen Program Mentoring & Timeline Pengerjaan
- **Tujuan**: Menjalankan jadwal bimbingan tatap muka daring dan memantau progres penyelesaian karya hingga submission.
- **Rincian Fungsional**:
  - Otomatis terbentuk setelah order `Kelas Reguler` atau `One on One` terverifikasi Admin.
  - **Penjadwalan 3x Pertemuan @1 Jam**: Mentor/Student mengajukan jadwal (`MentorshipSession`), mengubah status (`TERJADWAL`, `SELESAI`, `DIBATALKAN`) (*Update*), atau menghapus sesi yang dibatalkan (*Delete*).
  - **Timeline Pengerjaan hingga Submission**: Khusus One on One, Mentor & Student menyusun daftar `TimelineMilestone` (misal: *Brainstorming Ide*, *Outline*, *Draf Bab 1-3*, *Proofreading 1*, *Revisi*, *Final Submission*). Progres divisualisasikan dengan *animated progress bar*.

### Fitur 8: Integrasi Grup WhatsApp & Komunitas (`WhatsApp Group Hub`)
- **Tujuan**: Menghubungkan aplikasi web dengan ekosistem komunitas WhatsApp resmi Gagasin Aja sesuai hak akses paket masing-masing peserta.
- **Rincian Fungsional**:
  - Mengelola 4 kategori grup WhatsApp:
    1. **Grup Hunting Lomba**: Terbuka untuk seluruh pengguna terdaftar (Pelajar & Mahasiswa).
    2. **Grup Pejuang**: Wadah berbagi informasi & pengalaman lomba (terbuka untuk peserta terdaftar / Kelas Reguler).
    3. **Grup Diskusi Lifetime**: Khusus peserta paket **Kelas Reguler**.
    4. **Grup WA Eksklusif Pendampingan**: Khusus peserta **Kelas One on One** (Individu maupun Tim) bersama mentor pendamping.
  - Sistem memvalidasi paket aktif pengguna di `HttpSession` + database sebelum menampilkan tautan undangan (`https://chat.whatsapp.com/...` atau `https://wa.me/...`).
  - Admin dapat menambah, memperbarui link invite yang kadaluarsa (*Update*), dan menghapus grup lama (*Delete*).

---

## 2. Aktor Sistem dan Hak Akses

Meskipun terdapat **3 peran utama yang login ke sistem**, secara utuh sistem melayani **4 aktor**:

| Aktor | Kategori | Deskripsi & Kebutuhan Utama |
| :--- | :--- | :--- |
| **1. Guest (Pengunjung)** | Publik (Belum Login) | Calon peserta (pelajar/mahasiswa/orang tua) yang mengunjungi landing page `@gagasin.aja`, melihat animasi & deskripsi 3 paket layanan, mencoba kalkulator harga proofreading, melihat cuplikan lomba, lalu melakukan registrasi/login. |
| **2. Student (Peserta)** | Pelajar & Mahasiswa (Login) | Pengguna utama yang membeli paket layanan (Proofreading, Reguler, atau One on One Individu/Tim), mengelola anggota tim, mengunggah draf & revisi esai, mengunduh materi/template, mengikuti jadwal mentoring & timeline, mem-bookmark lomba, serta masuk ke grup WhatsApp sesuai paketnya. |
| **3. Mentor** | Pendamping & Reviewer (Login) | Pengajar/juara esai yang ditugaskan Admin untuk mendampingi peserta/tim. Mengakses antrean naskah, memberikan feedback/skor/hasil proofreading, menyusun timeline One on One, mengelola jadwal 3x sesi pertemuan, serta mengunggah materi pendukung. |
| **4. Admin (Tim Gagasin Aja)** | Pengelola Operasional (Login) | Pemilik/tim inti startup yang mengelola seluruh master data: memverifikasi bukti pembayaran, menugaskan Mentor ke peserta/tim, melakukan CRUD data Lomba, Paket, Modul/Template, Pengguna, serta memperbarui tautan Grup WhatsApp. |

### Matriks Hak Akses (CRUD) per Aktor

| Modul / Data | Guest | Student | Mentor | Admin |
| :--- | :---: | :---: | :---: | :---: |
| Katalog Paket & Kalkulator Harga | Read | Read | Read | Read, Update |
| Akun & Profil Sendiri | Create (Register) | Read, Update, Delete (Deactivate) | Read, Update | Full CRUD All Users |
| Order & Pembayaran | — | Create, Read, Delete (Cancel Pending) | — | Read, Update (Verify), Delete |
| Tim Esai (`EssayTeam`) | — | Create, Read, Update, Delete | Read | Read, Delete |
| Info Kompetisi | Read (Ringkas) | Read, Bookmark | Read | Full CRUD |
| Modul & Template Belajar | — | Read (Sesuai Paket) | Create, Read, Update | Full CRUD |
| Draf Esai & Review | — | Create, Read, Update, Delete (Milik Sendiri) | Read, Create/Update Review | Read, Delete |
| Sesi Mentoring & Timeline | — | Read, Update (Request Jadwal/Centang Progres) | Create, Read, Update, Delete | Read, Assign Mentor, Delete |
| Grup WhatsApp Hub | — | Read & Join (Tergantung Paket) | Read & Join (Grup Bimbingan) | Full CRUD |

---

## 3. Alur Utama Sistem

Setiap alur inti disajikan dalam **dua bentuk**: visualisasi alur panah sederhana agar cepat dipahami, diikuti **Sequence Diagram** yang menunjukkan komunikasi antara User, Browser, **Java Servlet**, **`HttpSession`**, **Service (OOP)**, dan **JDBC DAO**.

### Alur 1: Autentikasi, Session & Pengalihan Dashboard Polimorfik

#### A. Visualisasi Alur Panah
```text
[Pengunjung / User] ──► (Isi Form Login / Daftar di JSP)
        │
        ▼
[AuthServlet.doPost] ──► [AuthService.authenticate] ──► [UserDAO (JDBC Query)]
        │                                                       │
        │◄────────────── (Valid? Ambil Objek Student/Mentor/Admin)
        ▼
[Buat HttpSession] ──► (Simpan user & role di session)
        │
        ▼
[Polymorphism: user.getDashboardPath()]
   ├── Jika Student ──► Redirect ke /dashboard/student.jsp
   ├── Jika Mentor  ──► Redirect ke /dashboard/mentor.jsp
   └── Jika Admin   ──► Redirect ke /dashboard/admin.jsp
```

#### B. Sequence Diagram (`AuthServlet` & Polimorfisme `User`)
```mermaid
sequenceDiagram
    actor U as Pengguna (Student/Mentor/Admin)
    participant UI as Halaman Login (JSP)
    participant AS as AuthServlet
    participant Svc as AuthService
    participant DAO as UserDAO (JDBC)
    participant Sess as HttpSession

    U->>UI: Input email & password, klik Masuk
    UI->>AS: POST /login (email, password)
    AS->>Svc: login(email, rawPassword)
    Svc->>DAO: findByEmail(email)
    DAO-->>Svc: Mengembalikan objek User (Student/Mentor/Admin)
    Svc->>Svc: user.verifyPassword(rawPassword)
    alt Kredensial Salah
        Svc-->>AS: Throw AuthenticationException
        AS-->>UI: Tampilkan pesan error validasi
    else Kredensial Benar
        Svc-->>AS: Kembalikan objek User terautentikasi
        AS->>Sess: session.setAttribute("currentUser", user)
        AS->>Sess: session.setAttribute("userRole", user.getRoleName())
        AS->>AS: target = user.getDashboardPath()
        AS-->>UI: Redirect ke dashboard sesuai subclass User
    end
```

---

### Alur 2: Pemesanan Paket, Kalkulator Proofreading, Verifikasi Pembayaran & Akses Grup WhatsApp

#### A. Visualisasi Alur Panah
```text
[Student] ──► (Pilih Paket: Proofreading / Reguler / One on One)
                 ├── Proofreading: Input jml halaman ──► Hitung tarif otomatis
                 ├── Reguler     : Tarif Rp20.000/orang
                 └── One on One  : Pilih Individu (Rp65rb) / Tim (Rp80rb + isi anggota)
        │
        ▼
[OrderServlet] ──► [OrderService.createOrder()] ──► (Simpan Order + Payment via JDBC Transaction)
        │
        ▼
[Admin Verifikasi Bayar] ──► (Status Payment: PENDING ──► VERIFIED)
        │
        ▼
[Otomatis Aktifkan Hak Paket]
   ├── Proofreading: Kuota 1x Revisi terbuka
   ├── Reguler     : Akses Modul + Grup Pejuang + Grup Diskusi Lifetime
   └── One on One  : Terbentuk MentorshipProgram (3x Sesi + Timeline + 2x Proofreading + Grup WA Eksklusif)
```

#### B. Sequence Diagram (`PackageOrderServlet`, Transaksi JDBC & `WhatsAppHubServlet`)
```mermaid
sequenceDiagram
    actor St as Student
    actor Adm as Admin
    participant UI as Halaman Paket & Checkout
    participant OS as PackageOrderServlet
    participant Svc as OrderService
    participant Pkg as ServicePackage (Polymorphic)
    participant DAO as PackageOrderDAO (JDBC)
    participant WH as WhatsAppHubServlet

    St->>UI: Pilih paket (misal Proofreading 18 hal / One on One Tim)
    UI->>OS: POST /order/create
    OS->>Svc: createOrder(student, packageType, params)
    Svc->>Pkg: pkg.calculatePrice(params)
    Pkg-->>Svc: Harga terhitung (Rp43.000 / Rp80.000)
    Svc->>DAO: saveOrderWithPayment(order, payment) [JDBC Commit]
    DAO-->>OS: Order tersimpan (Status: PENDING)
    OS-->>UI: Tampilkan invoice & instruksi upload bukti bayar

    Adm->>OS: POST /admin/order/verify (orderId, VERIFIED)
    OS->>Svc: verifyPaymentAndActivate(orderId, mentorId)
    Svc->>DAO: updatePaymentStatus & createMentorshipIfNeeded()
    DAO-->>OS: Sukses aktivasi paket

    St->>WH: GET /community (Buka Hub Grup WhatsApp)
    WH->>DAO: findAccessibleGroups(student.getUserId())
    DAO-->>WH: List Grup (Hunting Lomba, Pejuang, Diskusi/Eksklusif)
    WH-->>St: Tampilkan tombol gabung grup WA sesuai paket aktif
```

---

### Alur 3: Unggah Draf Esai, Review Mentor & Penggunaan Kuota Revisi (`synchronized`)

#### A. Visualisasi Alur Panah
```text
[Student] ──► (Upload Draf Esai + Jml Halaman) ──► [SubmissionServlet] ──► [Simpan ke DB]
                                                                                  │
[Mentor]  ◄── (Lihat Antrean Naskah Ditugaskan) ◄─────────────────────────────────┘
   │
   ▼
(Input Skor, Feedback & File Koreksi) ──► [EssaySubmission + EssayReview (Komposisi)]
   │
   ▼
[Student Upload Revisi] ──► [synchronized consumeRevisionQuota()]
                               ├── Jika sisaKuota > 0 ──► Kurangi kuota (-1), simpan Revisi baru
                               └── Jika sisaKuota == 0 ─► Lempar QuotaExceededException (Ditolak)
```

#### B. Sequence Diagram (`SubmissionServlet` & Proteksi `synchronized`)
```mermaid
sequenceDiagram
    actor St as Student
    actor Mt as Mentor
    participant SS as SubmissionServlet
    participant Svc as SubmissionService
    participant Sub as EssaySubmission
    participant DAO as SubmissionDAO (JDBC)

    St->>SS: POST /submissions/upload (judul, fileUrl, halaman)
    SS->>Svc: submitNewEssay(student, data)
    Svc->>DAO: save(essaySubmission)
    DAO-->>SS: Tersimpan (Status: MENUNGGU_REVIEW)

    Mt->>SS: POST /submissions/review (submissionId, skor, feedback)
    SS->>Svc: addReview(mentor, submissionId, skor, feedback)
    Svc->>DAO: saveReviewAndUpdateStatus(review)
    DAO-->>SS: Status berubah menjadi PERLU_REVISI

    St->>SS: POST /submissions/revise (submissionId, fileRevisiUrl)
    SS->>Svc: submitRevision(student, submissionId, fileRevisiUrl)
    Svc->>Sub: synchronized consumeRevisionQuota()
    alt Kuota Revisi Masih Ada
        Sub-->>Svc: Kuota berkurang 1, RevisionLog ditambahkan
        Svc->>DAO: update(essaySubmission)
        DAO-->>SS: Revisi berhasil disimpan
    else Kuota Revisi Habis (0)
        Sub-->>Svc: Throw QuotaExceededException
        SS-->>St: Tampilkan alert jatah revisi paket sudah habis
    end
```

---

### Alur 4: Manajemen Mentoring, Update Timeline & Delete Data

#### A. Visualisasi Alur Panah
```text
[Mentor / Student] ──► (Buka Program Mentoring One on One)
        │
        ├── Tambah / Update Milestone Timeline ──► [MentorshipServlet.doPost] ──► [Update DB & Progress Bar]
        ├── Jadwalkan Pertemuan (Maks 3x @1 Jam) ──► [MentorshipService (synchronized cek kuota 3 sesi)]
        └── Hapus Jadwal Batal / Hapus Draf / Hapus Lomba (Admin) ──► [Servlet action=delete] ──► [JDBC DELETE]
```

#### B. Sequence Diagram (`MentorshipServlet` — Update & Delete Data)
```mermaid
sequenceDiagram
    actor Mt as Mentor
    participant UI as Dashboard Mentoring
    participant MS as MentorshipServlet
    participant Svc as MentorshipService
    participant DAO as MentorshipDAO (JDBC)

    Mt->>UI: Tambah jadwal pertemuan ke-1 (1 jam) & milestone timeline
    UI->>MS: POST /mentorship/session/add
    MS->>Svc: synchronized scheduleSession(programId, scheduleTime)
    Svc->>DAO: countActiveSessions(programId)
    alt Sesi Kurang dari 3
        Svc->>DAO: insertSession(session)
        DAO-->>MS: Sesi 1 TERJADWAL
    else Sudah Mencapai 3 Sesi
        Svc-->>MS: Throw QuotaExceededException
    end

    Mt->>UI: Klik selesai sesi / ubah progres milestone
    UI->>MS: POST /mentorship/milestone/update (status=DONE)
    MS->>DAO: updateMilestoneStatus(milestoneId, "DONE")
    DAO-->>UI: Animasi progress bar meningkat

    Mt->>UI: Klik hapus sesi yang dibatalkan
    UI->>MS: POST /mentorship/session/delete (sessionId)
    MS->>DAO: deleteById(sessionId)
    DAO-->>UI: Data sesi terhapus permanen dari DB
```

---

## 4. Daftar Class, Deskripsi, dan Class Diagram

Sistem dibagi menjadi **5 lapisan (*package*)** yang terstruktur rapi:

### A. Lapisan `model` (Domain & Entitas PBO)

| Nama Class | Jenis | Modifier & Atribut Utama | Method Utama | Deskripsi & Peran Bisnis |
| :--- | :--- | :--- | :--- | :--- |
| `User` | `abstract class` | `#userId`, `#fullName`, `#email`, `-passwordHash`, `#phoneWhatsApp`, `#isActive` | `+verifyPassword()` (`final`), `+getDashboardPath()` (`abstract`), `+getRoleName()` (`abstract`) | Induk seluruh aktor yang login; menerapkan enkapsulasi password & kontrak dashboard polimorfik. |
| `Student` | Concrete (`extends User`) | `-educationLevel` (`PELAJAR`/`MAHASISWA`), `-institution`, `-bookmarkedCompetitions` (`List`) | `+getDashboardPath()`, `+getRoleName()`, `+addBookmark()` | Merepresentasikan peserta pelajar/mahasiswa yang mengikuti kelas atau memesan proofreading. |
| `Mentor` | Concrete (`extends User`) | `-expertiseTags` (`Set`), `-bio`, `-maxActiveMentees` | `+getDashboardPath()`, `+getRoleName()`, `+hasExpertise()` | Pendamping penulisan esai & reviewer naskah dengan himpunan keahlian unik (`Set`). |
| `Admin` | Concrete (`extends User`) | `-adminDivision`, `-accessLevel` | `+getDashboardPath()`, `+getRoleName()` | Tim internal Gagasin Aja yang memverifikasi pembayaran, assign mentor, dan CRUD master data. |
| `ServicePackage` | `abstract class` (`implements Payable`) | `#packageCode`, `#packageName`, `#basePrice`, `#description`, `#facilities` (`List`) | `+calculatePrice()` (`abstract`), `+getPackageType()` (`abstract`), `+getInvoiceSummary()` | Induk seluruh produk layanan di poster Gagasin Aja. |
| `ProofreadingPackage` | Concrete (`extends ServicePackage`) | `-includedRevisions` (`final = 1`), `+EXTRA_PAGE_FEE` (`static final = 1000`) | `+calculatePrice(int pages)` (Overload), `+calculatePrice(int pages, String promo)` (Overload) | Menghitung tarif proofreading bertingkat (<= 7, 8-12, 13-15, >= 16 halaman) dan menyimpan `PriceTier`. |
| `ProofreadingPackage.PriceTier` | `public static class` (Nested) | `-minPage`, `-maxPage`, `-price` | `+matches(int pages)`, `+getPrice()` | *Static nested class* penyimpan aturan rentang harga halaman proofreading. |
| `RegularBatchPackage` | Concrete (`extends ServicePackage`) | `-batchName`, `-includeLifetimeGroup` (`final = true`) | `+calculatePrice(int participantCount)` | Paket Kelas Reguler Rp20.000/orang dengan fasilitas materi, tugas, Grup Pejuang, & Grup Diskusi Lifetime. |
| `OneOnOnePackage` | Concrete (`extends ServicePackage`) | `-mode` (`INDIVIDU`/`TIM`), `-meetingQuota` (`final = 3`), `-proofreadingQuota` (`final = 2`) | `+calculatePrice(String mode)`, `+getMeetingQuota()` | Paket intensif One on One: Individu Rp65.000 atau Tim Rp80.000 beserta 3x pertemuan, timeline, & 2x proofreading. |
| `EssayTeam` | Concrete | `-teamId`, `-teamName`, `-leader` (`Student`), `-members` (`List<Student>`) | `+addMember()`, `+removeMember()`, `+getTeamSize()` | Wadah tim lomba untuk paket One on One Tim (**Agregasi** dengan `Student`). |
| `Order` | Concrete (`implements Payable`) | `-orderId` (`final`), `-student`, `-servicePackage`, `-team` (opsional), `-totalAmount`, `-orderStatus`, `-payment` | `+attachPayment()`, `+calculateTotal()`, `+canBeCancelled()` | Mencatat pemesanan paket oleh peserta; memiliki **komposisi** ke `Payment`. |
| `Payment` | Concrete | `-paymentId`, `-orderId`, `-amountPaid`, `-method`, `-proofUrl`, `-paymentStatus`, `-verifiedBy` | `+markVerified()`, `+markRejected()` | Bukti dan status pembayaran yang tidak dapat hidup tanpa `Order`. |
| `Competition` | Concrete | `-competitionId`, `-title`, `-organizer`, `-theme`, `-targetLevel`, `-fee`, `-deadline`, `-officialUrl` | `+isOpenForRegistration()`, `+matchesFilter()` | Katalog informasi lomba esai Pelajar & Mahasiswa di Competition Hub. |
| `LearningResource` | `abstract class` | `#resourceId`, `#title`, `#category`, `#premiumOnly`, `#fileUrl` | `+getResourceType()` (`abstract`), `+canAccess(boolean hasActiveClass)` | Induk konten pembelajaran di Pusat Sumber Belajar. |
| `EssayModule` | Concrete (`extends LearningResource`) | `-moduleOrder`, `-durationMinutes` | `+getResourceType()` | Modul pemaparan materi & strategi juara esai. |
| `EssayTemplate` | Concrete (`extends LearningResource`) | `-formatType` (`DOCX`/`PDF`), `-essayStyle` | `+getResourceType()` | Berkas template struktur penulisan esai ilmiah siap unduh. |
| `EssaySubmission` | Concrete (`implements Reviewable`) | `-submissionId`, `-student`, `-title`, `-draftUrl`, `-pageCount`, `-remainingRevisions`, `-reviews` (`List`), `-revisions` (`List`) | `+consumeRevisionQuota()` (`synchronized`), `+addRevision(...)` (Overload), `+addReview()` | Naskah esai peserta beserta riwayat revisi dan kumpulan ulasan mentor (komposisi). |
| `EssaySubmission.RevisionLog` | `public static class` (Nested) | `-versionNumber`, `-fileUrl`, `-note`, `-uploadedAt` | `+getFormattedSummary()` | *Static nested class* pencatat riwayat setiap versi revisi naskah. |
| `EssayReview` | Concrete | `-reviewId`, `-submissionId`, `-mentor`, `-score`, `-feedbackNotes`, `-reviewedFileUrl` | `+updateFeedback()` | Hasil peninjauan/proofreading dari Mentor yang melekat pada satu `EssaySubmission`. |
| `MentorshipProgram` | Concrete | `-programId`, `-order`, `-mentor`, `-sessions` (`List`), `-milestones` (`List`) | `+addSession()`, `+addMilestone()`, `+getCompletionPercentage()` | Program bimbingan aktif yang menaungi sesi pertemuan dan timeline pengerjaan. |
| `MentorshipSession` | Concrete | `-sessionId`, `-sessionNumber`, `-scheduledAt`, `-durationMinutes` (`60`), `-meetingLink`, `-status` | `+reschedule()`, `+markCompleted()`, `+cancel()` | Sesi pertemuan mentoring @1 jam (komposisi di dalam `MentorshipProgram`). |
| `TimelineMilestone` | Concrete | `-milestoneId`, `-stepName`, `-targetDate`, `-isCompleted` | `+toggleCompleted()`, `+updateTargetDate()` | Langkah penyusunan karya hingga submission pada paket One on One (komposisi di dalam `MentorshipProgram`). |
| `WhatsAppGroup` | Concrete | `-groupId`, `-groupName`, `-groupType` (`HUNTING_LOMBA`/`PEJUANG`/`DISKUSI_LIFETIME`/`EKSKLUSIF`), `-inviteLink`, `-members` (`List<User>`) | `+isEligible(List activePackages)`, `+addMember()` | Direktori grup WhatsApp resmi yang terhubung ke peserta & mentor (**Agregasi** dengan `User`). |

### B. Lapisan `contract` (Interface), `exception`, `dao` (JDBC), `service`, `servlet` & `util`

| Lapisan | Nama Class / Interface | Peran Utama |
| :--- | :--- | :--- |
| **`contract`** | `CrudRepository<T, ID>` | Kontrak generik CRUD JDBC: `save()`, `findById()`, `findAll()`, `update()`, `deleteById()`. |
| **`contract`** | `Payable`, `Reviewable` | Kontrak perhitungan invoice (`calculateTotal()`, `getInvoiceSummary()`) & status review naskah. |
| **`exception`** | `GagasinException` (base) + `AuthenticationException`, `UnauthorizedException`, `ValidationException`, `QuotaExceededException`, `DatabaseException` | Hierarki custom exception untuk menangani error bisnis dan error JDBC secara rapi tanpa aplikasi crash. |
| **`dao` (JDBC)** | `DBConnectionManager` | Pengelola koneksi JDBC dengan `synchronized` dan *try-with-resources*. |
| **`dao` (JDBC)** | `UserDAO`, `PackageOrderDAO`, `CompetitionDAO`, `ResourceDAO`, `SubmissionDAO`, `MentorshipDAO`, `WhatsAppGroupDAO` | Implementasi `CrudRepository` menggunakan `PreparedStatement`, `ResultSet`, `UPDATE`, `DELETE`, dan `conn.commit()`/`rollback()`. |
| **`service`** | `AuthService`, `OrderService`, `CompetitionService`, `ResourceService`, `SubmissionService`, `MentorshipService`, `WhatsAppHubService` | Logika bisnis inti, validasi role, *method overloading* pencarian, dan proteksi `synchronized` untuk operasi paralel. |
| **`servlet`** | `AuthServlet`, `DashboardServlet`, `PackageOrderServlet`, `CompetitionServlet`, `ResourceServlet`, `SubmissionServlet`, `MentorshipServlet`, `WhatsAppHubServlet` | Pengendali HTTP (`doGet`, `doPost`), pengelola `HttpSession`, pengatur akses rute, dan penerus data ke halaman JSP. |
| **`util`** | `PasswordUtil` (`final class`), `CurrencyUtil` (`final class`) | Kelas utilitas `final` dengan method `static` untuk hashing SHA-256/BCrypt dan format mata uang Rupiah (`Rp20.000`). |

---

### C. Class Diagram (Domain Inti, Atribut, Modifier & Relasi Lengkap)

```mermaid
classDiagram
    direction TB

    class Payable {
        <<interface>>
        +calculateTotal() double
        +getInvoiceSummary() String
    }

    class Reviewable {
        <<interface>>
        +submitForReview() void
        +getReviewStatus() String
    }

    class User {
        <<abstract>>
        #String userId
        #String fullName
        #String email
        -String passwordHash
        #String phoneWhatsApp
        +verifyPassword(String raw) boolean
        +getDashboardPath()* String
        +getRoleName()* String
    }

    class Student {
        -String educationLevel
        -String institution
        -List~Competition~ bookmarkedCompetitions
        +getDashboardPath() String
        +getRoleName() String
        +addBookmark(Competition c) void
    }

    class Mentor {
        -Set~String~ expertiseTags
        -String bio
        +getDashboardPath() String
        +getRoleName() String
        +hasExpertise(String tag) boolean
    }

    class Admin {
        -String adminDivision
        +getDashboardPath() String
        +getRoleName() String
    }

    class ServicePackage {
        <<abstract>>
        #String packageCode
        #String packageName
        #double basePrice
        #List~String~ facilities
        +calculatePrice(int qty)* double
        +getInvoiceSummary() String
    }

    class ProofreadingPackage {
        -int includedRevisions
        +double EXTRA_PAGE_FEE$
        +calculatePrice(int pages) double
        +calculatePrice(int pages, String promo) double
    }

    class PriceTier {
        <<static>>
        -int minPage
        -int maxPage
        -double price
        +matches(int pages) boolean
    }

    class RegularBatchPackage {
        -String batchName
        -boolean lifetimeGroup
        +calculatePrice(int persons) double
    }

    class OneOnOnePackage {
        -String participationMode
        -int meetingQuota
        -int proofreadingQuota
        +calculatePrice(int teamQty) double
    }

    class EssayTeam {
        -String teamId
        -String teamName
        -Student leader
        -List~Student~ members
        +addMember(Student s) void
        +removeMember(String id) void
    }

    class Order {
        -String orderId
        -double totalAmount
        -String orderStatus
        -Payment payment
        +attachPayment(Payment p) void
        +calculateTotal() double
    }

    class Payment {
        -String paymentId
        -double amountPaid
        -String paymentStatus
        -String proofUrl
        +markVerified(Admin admin) void
    }

    class Competition {
        -String competitionId
        -String title
        -String targetLevel
        -double fee
        -LocalDate deadline
        +isOpen() boolean
    }

    class LearningResource {
        <<abstract>>
        #String resourceId
        #String title
        #boolean premiumOnly
        +getResourceType()* String
    }

    class EssayModule {
        -int moduleOrder
        +getResourceType() String
    }

    class EssayTemplate {
        -String formatType
        +getResourceType() String
    }

    class EssaySubmission {
        -String submissionId
        -String title
        -int pageCount
        -int remainingRevisions
        +consumeRevisionQuota() void
        +addRevision(String url, String note) void
        +addRevision(String url, String note, int pages) void
        +submitForReview() void
        +getReviewStatus() String
    }

    class EssayReview {
        -String reviewId
        -int score
        -String feedbackNotes
    }

    class MentorshipProgram {
        -String programId
        -List~MentorshipSession~ sessions
        -List~TimelineMilestone~ milestones
        +getCompletionPercentage() double
    }

    class MentorshipSession {
        -String sessionId
        -int sessionNumber
        -int durationMinutes
        -String status
    }

    class TimelineMilestone {
        -String milestoneId
        -String stepName
        -boolean isCompleted
    }

    class WhatsAppGroup {
        -String groupId
        -String groupName
        -String groupType
        -String inviteLink
        -List~User~ members
    }

    %% Generalization / Specialization
    User <|-- Student
    User <|-- Mentor
    User <|-- Admin
    ServicePackage <|-- ProofreadingPackage
    ServicePackage <|-- RegularBatchPackage
    ServicePackage <|-- OneOnOnePackage
    LearningResource <|-- EssayModule
    LearningResource <|-- EssayTemplate

    %% Realization
    Payable <|.. ServicePackage
    Payable <|.. Order
    Reviewable <|.. EssaySubmission

    %% Composition (Kepemilikan Mutlak)
    Order "1" *-- "0..1" Payment : memiliki
    EssaySubmission "1" *-- "0..*" EssayReview : berisi
    MentorshipProgram "1" *-- "0..*" MentorshipSession : menjadwalkan
    MentorshipProgram "1" *-- "0..*" TimelineMilestone : menyusun
    ProofreadingPackage "1" *-- "1..*" PriceTier : mendefinisikan

    %% Aggregation (Keseluruhan-Bagian Independen)
    EssayTeam "1" o-- "1..*" Student : beranggotakan
    WhatsAppGroup "1" o-- "0..*" User : menghimpun

    %% Association
    Student "1" --> "0..*" Order : membuat
    Order "0..*" --> "1" ServicePackage : memilih
    Order "0..1" --> "0..1" EssayTeam : untuk tim
    Student "1" --> "0..*" EssaySubmission : mengunggah
    Student "0..*" --> "0..*" Competition : bookmark
    Mentor "1" --> "0..*" EssayReview : menulis
    Mentor "1" --> "0..*" MentorshipProgram : membimbing
    Admin "1" --> "0..*" Competition : mengelola
    Admin "1" --> "0..*" LearningResource : mengelola
```

### D. Class Diagram Arsitektur Web (Servlet -> Service -> JDBC DAO)

```mermaid
classDiagram
    direction LR

    class CrudRepository~T, ID~ {
        <<interface>>
        +save(T entity) void
        +findById(ID id) T
        +findAll() List~T~
        +update(T entity) boolean
        +deleteById(ID id) boolean
    }

    class DBConnectionManager {
        -DBConnectionManager instance$
        +getInstance()$ DBConnectionManager
        +getConnection() Connection
    }

    class PackageOrderDAO {
        +save(Order o) void
        +findById(String id) Order
        +findAll() List~Order~
        +update(Order o) boolean
        +deleteById(String id) boolean
    }

    class SubmissionDAO {
        +save(EssaySubmission s) void
        +findById(String id) EssaySubmission
        +findAll() List~EssaySubmission~
        +update(EssaySubmission s) boolean
        +deleteById(String id) boolean
    }

    class OrderService {
        -PackageOrderDAO orderDAO
        +createOrder(...) Order
        +verifyPayment(...) void
    }

    class SubmissionService {
        -SubmissionDAO submissionDAO
        +submitRevision(...) void
    }

    class PackageOrderServlet {
        +doGet(req, resp) void
        +doPost(req, resp) void
    }

    class SubmissionServlet {
        +doGet(req, resp) void
        +doPost(req, resp) void
    }

    class CurrencyUtil {
        <<final>>
        +formatIDR(double amount)$ String
    }

    CrudRepository <|.. PackageOrderDAO
    CrudRepository <|.. SubmissionDAO
    PackageOrderDAO ..> DBConnectionManager : uses
    SubmissionDAO ..> DBConnectionManager : uses
    OrderService --> PackageOrderDAO : uses
    SubmissionService --> SubmissionDAO : uses
    PackageOrderServlet ..> OrderService : delegates
    PackageOrderServlet ..> CurrencyUtil : formats
    SubmissionServlet ..> SubmissionService : delegates
```

---

## 5. Relasi Antar Class pada Sistem Gagasin Aja

| Jenis Relasi | Simbol UML | Makna Singkat | Penerapan Nyata di Gagasin Aja |
| :--- | :--- | :--- | :--- |
| **1. Generalisasi & Spesialisasi** *(Inheritance)* | Garis lurus, panah segitiga kopong (`<\|--`) | Hubungan **"adalah sebuah"** (*is-a*). Dari konsep umum (superclass) diturunkan menjadi bentuk khusus (subclass). | • `User` <- `Student`, `Mentor`, `Admin`<br>• `ServicePackage` <- `ProofreadingPackage`, `RegularBatchPackage`, `OneOnOnePackage`<br>• `LearningResource` <- `EssayModule`, `EssayTemplate`<br>• `GagasinException` <- 5 exception turunan |
| **2. Realisasi** *(Interface)* | Garis putus-putus, panah segitiga kopong (`<\|..`) | Hubungan **kontrak kemampuan** (*can-do*). Kelas berjanji mengimplementasikan seluruh method pada interface. | • `CrudRepository` <- seluruh kelas DAO (`UserDAO`, `PackageOrderDAO`, `SubmissionDAO`, dll.)<br>• `Payable` <- `ServicePackage` & `Order`<br>• `Reviewable` <- `EssaySubmission` |
| **3. Asosiasi** *(Association)* | Garis lurus berpanah (`-->`) | Dua objek **saling terhubung / berinteraksi**, tetapi **keduanya tetap bisa hidup terpisah** jika salah satu dihapus. | • `Student` -> `Order` (`1 : 0..*`)<br>• `Student` -> `Competition` (`0..* : 0..*`)<br>• `Mentor` -> `MentorshipProgram` (`1 : 0..*`)<br>• `Admin` -> `Competition` (`1 : 0..*`) |
| **4. Agregasi** *(Aggregation)* | Garis lurus + belah ketupat **putih/kopong** (`o--`) | Hubungan **"memiliki bagian"** (*has-a* lemah). Wadah mengumpulkan banyak anggota, tetapi **jika wadah bubar, anggotanya tetap ada di sistem**. | • `EssayTeam o-- Student`: Tim lomba One on One beranggotakan para pelajar/mahasiswa. Jika tim dibubarkan, akun `Student`-nya tetap hidup.<br>• `WhatsAppGroup o-- User`: Grup Pejuang/Hunting Lomba menghimpun peserta & mentor. Jika grup dihapus/diarsipkan, akun user tidak ikut terhapus. |
| **5. Komposisi** *(Composition)* | Garis lurus + belah ketupat **hitam pekat** (`*--`) | Hubungan **"bagian mutlak dari"** (*part-of* kuat). **Jika induk dihapus, anak ikut terhapus** dan tidak bermakna sendirian. | • `Order *-- Payment`: Pembayaran tidak ada tanpa pesanan (`ON DELETE CASCADE` di JDBC).<br>• `MentorshipProgram *-- MentorshipSession` & `TimelineMilestone`: Jadwal 3x pertemuan dan milestone hanya ada di dalam program mentoring.<br>• `EssaySubmission *-- EssayReview`: Review mentor melekat pada naskah; jika naskah dihapus, review-nya ikut hilang. |
| **6. Dependency** *(Ketergantungan)* | Garis putus-putus berpanah (`..>`) | Kelas A sementara memakai layanan/parameter kelas B di dalam method tanpa menyimpannya permanen sebagai pemilik utama. | • `PackageOrderServlet ..> CurrencyUtil` (memformat Rp)<br>• `SubmissionDAO ..> DBConnectionManager` (meminjam koneksi JDBC)<br>• `OrderService ..> ValidationException` (melempar error validasi) |

---

## 6. Penerapan Konsep OOP & Panduan Belajar Lengkap

### 1. Enkapsulasi (*Encapsulation*) & Access Modifier
- **Konsep**: Membungkus data penting di dalam class dan melindunginya agar tidak diubah sembarangan dari luar.
- **4 Access Modifier di Java**:
  - `private` (`-`): Hanya di dalam class sendiri (misal `passwordHash`, `remainingRevisions`, `paymentStatus`).
  - `protected` (`#`): Class sendiri + seluruh subclass-nya (misal `userId`, `fullName`, `basePrice`).
  - `public` (`+`): Terbuka untuk semua class (misal method Servlet `doGet`, `doPost`, `calculatePrice`).
  - *Default / Package-private* (tanpa keyword): Hanya class dalam package yang sama (misal helper mapping JDBC `ResultSet` di package `dao`).

### 2. Constructor & Constructor Overloading (`super` dan `this`)
- `User` memiliki `protected User(...)` yang dipanggil oleh subclass lewat `super(...)`.
- Class model seperti `Order` dan `Student` menerapkan **Constructor Overloading** (constructor untuk pembuatan objek baru vs constructor lengkap untuk membaca hasil query database JDBC).

### 3. Inheritance (Pewarisan — Generalisasi & Spesialisasi)
- `Student`, `Mentor`, `Admin` mewarisi `User`; `ProofreadingPackage`, `RegularBatchPackage`, `OneOnOnePackage` mewarisi `ServicePackage`; `EssayModule` dan `EssayTemplate` mewarisi `LearningResource`.

### 4. Abstract Class vs Interface
- `abstract class` (`User`, `ServicePackage`, `LearningResource`) dipakai untuk class sekeluarga yang punya state dan constructor bersama.
- `interface` (`CrudRepository<T, ID>`, `Payable`, `Reviewable`) dipakai sebagai kontrak perilaku lintas hierarki class.

### 5. Method Overriding (*Runtime Polymorphism*)
- `user.getDashboardPath()` dan `servicePackage.calculatePrice(...)` memiliki deklarasi yang sama di induk, namun menghasilkan perilaku berbeda sesuai tipe objek asli saat dijalankan (*runtime*).

### 6. Method Overloading (*Compile-time Polymorphism*)
- Di `ProofreadingPackage`: `calculatePrice(int pageCount)` vs `calculatePrice(int pageCount, String promoCode)`.
- Di `CompetitionService`: `searchCompetitions(String keyword)` vs `searchCompetitions(String keyword, String targetLevel, boolean freeOnly)`.
- Di `EssaySubmission`: `addRevision(String url, String note)` vs `addRevision(String url, String note, int newPageCount)`.

### 7. `static` Modifier & `static` Nested Class
- Static constant: `ProofreadingPackage.EXTRA_PAGE_FEE = 1000.0`.
- Static method: `CurrencyUtil.formatIDR(...)` dan `PasswordUtil.hash(...)`.
- **Static Nested Class**: `ProofreadingPackage.PriceTier` dan `EssaySubmission.RevisionLog`.

### 8. `final` Modifier (`final class`, `final method`, `final variable`)
- `final class`: `PasswordUtil`, `CurrencyUtil` (tidak dapat diwariskan).
- `final method`: `User.verifyPassword(String raw)` dan `Order.getTotalWithFee()` (tidak dapat di-override).
- `final variable`: `private final String orderId` dan konstanta tarif paket.

### 9. `synchronized` Modifier
- Mencegah *race condition* pada thread paralel Java Servlet:
  1. `EssaySubmission.consumeRevisionQuota()` (`synchronized`) agar sisa kuota revisi 1x/2x tidak bisa tembus minus.
  2. `MentorshipService.bookSession(...)` (`synchronized`) agar slot 3x pertemuan tidak terpesan ganda.
  3. `DBConnectionManager.getInstance()` (`synchronized`) untuk inisialisasi aman.

### 10. Java Collections (`List`, `Map`, `Set`)
- `List<T>`: daftar lomba, sesi pertemuan, riwayat revisi, anggota tim.
- `Map<K, V>`: statistik dashboard dan pesan validasi form.
- `Set<T>`: tag keahlian `Mentor` (`Set<String> expertiseTags`) agar bebas duplikat.

### 11. Exception Handling
- Hierarki `GagasinException` (`ValidationException`, `QuotaExceededException`, `AuthenticationException`, `UnauthorizedException`, `DatabaseException`) ditangani menggunakan `try-catch-finally` dan `try-with-resources`.

### 12. Java Servlet, `HttpSession`, JDBC & Operasi Update/Delete
- `AuthServlet`, `DashboardServlet`, `PackageOrderServlet`, `CompetitionServlet`, `ResourceServlet`, `SubmissionServlet`, `MentorshipServlet`, `WhatsAppHubServlet`.
- `HttpSession` menjaga identitas login, role, dan mencegah akses lintas peran.
- JDBC dengan `PreparedStatement`, transaksi `commit`/`rollback`, serta operasi lengkap **Insert, Read, Update, Delete**.

---

## Lampiran: Saran Pembagian Tugas Kelompok (5 Anggota)

| No | Anggota | Modul Tanggung Jawab | Fokus Kelas Java & Konsep PBO Utama |
| :-: | :--- | :--- | :--- |
| 1 | **Wahyuni Salsabila** | Autentikasi, Session & Profil Multi-Jenjang | `User` (abstract), `Student`, `Mentor`, `Admin`, `PasswordUtil` (`final`), `AuthService`, `UserDAO`, `AuthServlet`, `HttpSession`. |
| 2 | **Geugeut Nyarikawanti S.** | Pusat Sumber Belajar & WhatsApp Community Hub | `LearningResource` (abstract), `EssayModule`, `EssayTemplate`, `WhatsAppGroup` (**Agregasi**), `ResourceDAO`, `WhatsAppGroupDAO`, `ResourceServlet`, `WhatsAppHubServlet`. |
| 3 | **Azizatul Ainy** | Ruang Kerja Esai, Proofreading & Review Naskah | `EssaySubmission`, `RevisionLog` (`static class`), `EssayReview` (**Komposisi**), `Reviewable`, `QuotaExceededException`, `consumeRevisionQuota` (`synchronized`), `SubmissionDAO`, `SubmissionServlet`. |
| 4 | **Fembiana Dika Saputri** | Manajemen Program Mentoring & Timeline Submission | `MentorshipProgram`, `MentorshipSession`, `TimelineMilestone` (**Komposisi**), `MentorshipService` (`synchronized`), `MentorshipDAO`, `MentorshipServlet` (Update & Delete). |
| 5 | **Ruhfaidah Shirotul A.** | Katalog Paket, Transaksi & Competition Hub | `ServicePackage` (abstract), `ProofreadingPackage` + `PriceTier` (`static class`), `RegularBatchPackage`, `OneOnOnePackage`, `EssayTeam` (**Agregasi**), `Order`, `Payment` (**Komposisi**), `Competition` (Overloading filter), `PackageOrderDAO`, `CompetitionDAO`, `PackageOrderServlet`, `CompetitionServlet`. |
