# PRD & Cetak Biru Arsitektur PBO — GAGASIN.AJA LMS (`@gagasin.aja`)

> **Platform Web LMS Pendampingan & Manajemen Kompetisi Esai Ilmiah Berbasis Java OOP**
> Tagline Resmi: **"GAGAS. BAHAS. TUNTAS."** | Instagram: `@gagasin.aja` | Target Pengguna: **Pelajar & Mahasiswa**

---

## Bagian 0: Evaluasi PRD Lama, Kelayakan Bahasa Java & Pembaruan Sistem

### Apakah Memakai Bahasa Java Saja Aman?
**Sangat aman — bahkan jauh lebih tepat dibandingkan Python pada draf sebelumnya.**
Seluruh syarat mata kuliah yang ditentukan merupakan fitur bawaan (*native*) ekosistem **Java**:
1. **Keyword modifier ketat** (`private`, `protected`, `public`, *package-private*, `final`, `static`, `synchronized`, `abstract`, `interface`) dicek langsung oleh *compiler* Java (`javac`), sehingga penerapan PBO bersifat autentik dan terverifikasi saat kompilasi.
2. **Java Servlet (`@WebServlet`, `@MultipartConfig`) & `HttpSession`** menangani routing web, sesi login multi-peran, upload foto bukti transfer, serta operasi **Update / Delete** data.
3. **JDBC (`java.sql.*`)** menghubungkan aplikasi secara langsung ke **MySQL (XAMPP)** (`db_gagasin_aja`) dengan dukungan otomatis fallback **H2 Embedded**, transaksi (`commit`/`rollback`), dan `PreparedStatement`.
4. **Java Collections (`List`, `Map`, `Set`) & Custom Exception** terintegrasi di seluruh lapisan arsitektur.

### Ringkasan Rombakan (Draf PDF Lama vs Sistem Gagasin LMS Final)

| Aspek | Draf PDF Lama | Pembaruan Sistem Final (Gagasin.Aja LMS) |
| :--- | :--- | :--- |
| **Bahasa & Stack** | Python + SQLite | **Java (JDK 27, Java Servlet, JSP, JDBC MySQL XAMPP + H2 Fallback)** |
| **Paket Layanan** | Paket generik lama | Sesuai poster resmi: **01. Proofreading** (berdasarkan halaman), **02. Kelas Reguler / Batch (Rp20.000)**, **03. Kelas One on One (Individu Rp65.000 / Tim Rp80.000)** |
| **Checkout & Pembayaran** | 1 paket, input link teks | Bisa **pilih lebih dari 1 paket sekaligus** (`OrderItem`) dengan **penjumlahan otomatis** + **upload foto bukti transfer langsung** (`@MultipartConfig` + pratinjau & zoom Admin) |
| **Pembelajaran & Komunikasi** | Belum terpusat / wacana grup WA eksternal | **100% di dalam Gagasin LMS**: Ruang Materi/Modul, Ruang Esai & Revisi, Jadwal & Timeline, serta **Room Chat Mentor & Forum Kelas** (`ChatRoom` & `ChatMessage`) |
| **Validasi Akses LMS** | Terbuka statis | **Payment Gate**: Kelas LMS & Room Chat Mentor terkunci hingga **Admin memvalidasi foto bukti pembayaran** |
| **Desain & Animasi** | Antarmuka dasar | Palet warna resmi poster (`#0F52DB`, `#FFD233`, `#0D9488`, krem dot-grid), ilustrasi SVG, kalkulator halaman interaktif, & animasi CSS/JS |

---

## 1. Fitur Aplikasi dan Rinciannya

Aplikasi web **Gagasin.Aja LMS** dibangun menggunakan arsitektur berlapis (*Servlet -> Service -> JDBC DAO -> MySQL*) dengan **8 modul fitur utama**:

### Fitur 1: Guest Landing Page Berwarna Poster & Pemilih Multi-Paket
- **Tujuan**: Halaman depan publik yang interaktif dan informatif bagi pengunjung (*Guest*) sebelum mendaftar.
- **Rincian Fungsional**:
  - Menampilkan 3 kartu layanan resmi sesuai poster:
    1. **01. Proofreading** (fasilitas **1x revisi** + Room Chat Mentor Reviewer):
       - $\le 7$ halaman: **Rp20.000**
       - $8 - 12$ halaman: **Rp35.000**
       - $13 - 15$ halaman: **Rp40.000**
       - $\ge 16$ halaman: **Rp40.000 + Rp1.000/halaman tambahan** (berlaku mulai halaman ke-16).
    2. **02. Kelas Reguler (Mentoring / Batch)** — **Rp20.000 / orang (Online via LMS)**:
       - Pemaparan materi terstruktur, tugas praktik & submission, Forum Diskusi Kelas akses *lifetime* di LMS, & Lounge Pejuang LMS.
    3. **03. Kelas One on One** — **Individu Rp65.000** / **Tim Rp80.000**:
       - **Room Chat Privat bersama Mentor**, **3x pertemuan @1 jam**, pendampingan hingga submission, penyusunan timeline pengerjaan, dan **2x proofreading**.
  - **Multi-Paket & Penjumlahan Real-Time**: Pengunjung dapat mencentang 1, 2, atau 3 paket sekaligus; bar ringkasan melayang otomatis menjumlahkan total biaya (serta mendukung kode promo `PEJUANG10` / `GAGASIN5K`).
  - **Info Pendaftaran 4 Langkah & Radar Info Lomba di Awal**: Menampilkan alur masuk LMS dan daftar lomba esai terkini langsung di halaman awal.

### Fitur 2: Autentikasi Cepat, Profil Multi-Jenjang & `HttpSession`
- **Tujuan**: Mempermudah pendaftaran/login serta mengamankan hak akses peran.
- **Rincian Fungsional**:
  - Registrasi akun `Student` untuk **Pelajar (SMA/SMK/MA)** dan **Mahasiswa** lengkap dengan asal sekolah/universitas dan nomor WhatsApp.
  - **Seamless Checkout Redirect**: Paket yang sudah dicentang Guest di Landing Page disimpan sementara di `HttpSession` (`pendingCheckoutQuery`) sehingga setelah daftar/login langsung diarahkan ke halaman checkout dengan paket tersebut terpilih.
  - **Update & Nonaktifkan Akun**: Edit profil/password (*Update*) dan nonaktifkan/hapus akun (*Delete*), serta `session.invalidate()` saat Logout.

### Fitur 3: Checkout Multi-Paket, Upload Foto Bukti Transfer & Validasi Admin
- **Tujuan**: Memproses pesanan gabungan multi-paket dan memverifikasi pembayaran sebelum membuka akses LMS.
- **Rincian Fungsional**:
  - **Create Multi-Paket Order (`Order` + `OrderItem`)**: Sistem menghitung subtotal tiap paket melalui class turunan `ServicePackage` lalu menjumlahkannya menjadi satu invoice.
  - **Mode Tim (`EssayTeam`)**: Khusus One on One Tim (Rp80.000), ketua tim memasukkan nama tim dan daftar anggota (**Agregasi**).
  - **Upload Foto Bukti Transfer (`@MultipartConfig` + `MediaServlet`)**: Unggah file gambar (JPG/PNG/WEBP) dengan pratinjau langsung di browser sebelum dikirim; gambar disimpan ke `uploads/payments/` dan ditampilkan aman melalui `/media/payment`.
  - **Update Bukti / Batalkan Order**: Student dapat mengganti foto bukti transfer (*Update*) atau membatalkan order `PENDING` (*Delete*, otomatis menghapus `OrderItem` dan `Payment` via **Komposisi**).
  - **Validasi Admin**: Admin melihat foto bukti bayar (fitur zoom), memilih Mentor pendamping, dan klik **Validasi & Buka LMS** (`VERIFIED`).

### Fitur 4: Gerbang Akses Gagasin LMS (*Payment Gate*)
- **Tujuan**: Memastikan materi berbayar, ruang pengumpulan esai, jadwal mentoring, dan room chat hanya terbuka bagi peserta tervalidasi.
- **Rincian Fungsional**:
  - Sebelum Admin memvalidasi minimal 1 pesanan (`!lmsUnlocked`), halaman `/submissions`, `/mentorship`, dan `/chat` menampilkan kartu status *LMS Terkunci — Menunggu Validasi Pembayaran Admin*.
  - Begitu Admin klik **Validasi & Buka LMS**, seluruh hak kelas dan room chat otomatis terbuka sesuai paket yang dibeli.

### Fitur 5: Room Chat Mentor & Forum Kelas LMS (`/chat`)
- **Tujuan**: Menghubungkan Student/Tim secara langsung dengan Mentor pendamping dan sesama peserta di dalam aplikasi LMS (tanpa grup WA terpisah).
- **Rincian Fungsional**:
  - **3 Tipe Room (`ChatRoom`)**:
    1. `MENTOR_DIRECT`: Room chat privat antara Student/Tim dengan Mentor pendamping (otomatis dibuat saat order `ONE_ON_ONE` atau `PROOFREADING` divalidasi Admin).
    2. `BATCH_CLASS`: Forum Diskusi Kelas Reguler akses *lifetime*.
    3. `PEJUANG_LOUNGE`: Ruang berbagi gagasan & cari rekan tim antar peserta terverifikasi.
  - **CRUD Pesan & Auto-Refresh**: Kirim pesan (*Create*), edit pesan sendiri (*Update*), hapus pesan/room (*Delete*), serta *polling* ringan untuk pembaruan pesan.

### Fitur 6: Pusat Informasi Kompetisi (Competition Hub)
- **Tujuan**: Menyediakan katalog lomba esai Pelajar & Mahasiswa (Nasional–Internasional) sejak halaman awal.
- **Rincian Fungsional**:
  - **Pencarian & Filter (*Method Overloading*)**: `searchCompetitions(keyword)` dan `searchCompetitions(keyword, targetLevel, freeOnly)`.
  - **Bookmark Lomba** oleh Student dan **CRUD Penuh** (Tambah, Edit, Hapus) oleh Admin.

### Fitur 7: Pusat Sumber Belajar LMS (`LearningResource`)
- **Tujuan**: Menyediakan repositori `EssayModule` dan `EssayTemplate` siap unduh.
- **Rincian Fungsional**: Pembatasan akses materi premium khusus peserta aktif `Kelas Reguler` / `One on One`, serta operasi Create/Update/Delete oleh Admin & Mentor.

### Fitur 8: Ruang Kerja Esai, Proofreading (`synchronized`) & Mentoring Timeline
- **Tujuan**: Menangani unggah draf, review mentor, kuota revisi, 3x sesi @1 jam, dan timeline pengerjaan hingga submission.
- **Rincian Fungsional**:
  - **Kuota Revisi Thread-Safe (`synchronized`)**: 1x revisi pada Proofreading/Batch, 2x proofreading pada One on One; melempar `QuotaExceededException` jika kuota habis.
  - **3x Pertemuan @1 Jam (`synchronized`)** dan **Timeline Milestone** dengan *animated progress bar* serta operasi Create, Update, dan Delete lengkap.

---

## 2. Aktor Sistem dan Hak Akses

| Aktor | Peran | Hak Akses Utama |
| :--- | :--- | :--- |
| **1. Guest (Pengunjung)** | Publik (Belum Login) | Mengakses Landing Page beranimasi warna poster, menghitung harga paket/multi-paket, melihat Info Pendaftaran 4 langkah, melihat Info Lomba di awal, serta mendaftar/masuk. |
| **2. Student (Peserta)** | Pelajar (SMA/SMK) & Mahasiswa | Mendaftar/login, checkout 1 atau lebih paket, membuat tim (`EssayTeam`), mengunggah foto bukti bayar, lalu (setelah divalidasi Admin) mengakses LMS: Modul/Template, Ruang Esai & Revisi, Mentoring & Timeline, serta **Room Chat Mentor**. |
| **3. Mentor** | Pendamping & Reviewer | Melihat antrean draf peserta, memberi skor/feedback/file koreksi, mengatur jadwal 3x sesi @1 jam & timeline, menambah materi/template, serta membalas konsultasi di **Room Chat Mentor**. |
| **4. Admin (Tim Gagasin.Aja)** | Pengelola Operasional | Memeriksa foto bukti transfer (zoom), memvalidasi pembayaran & menugaskan Mentor (membuka akses LMS peserta), melakukan CRUD Pengguna, Info Lomba, Modul/Template, Order, dan Room Chat. |

---

## 3. Alur Utama Sistem

### Alur 1: Guest Landing, Multi-Paket Checkout, Upload Foto Bukti & Validasi Admin

#### A. Visualisasi Alur Panah
```text
[Guest] ──► (Pilih >= 1 Paket di Landing Page) ──► (Daftar / Login Cepat)
                                                            │
                                                            ▼
[Student] ──► [PackageOrderServlet (@MultipartConfig)] ──► (Simpan Order + OrderItem + Foto Bukti PENDING)
                    │
                    ▼ (Sementara LMS & Room Chat Mentor TERKUNCI)
[Admin] ──► (Lihat Foto Bukti Bayar via MediaServlet) ──► (Klik Validasi & Pilih Mentor)
                    │
                    ▼
[OrderService.verifyOrderPayment (synchronized)]
   ├── Update Payment = VERIFIED & Order = ACTIVE
   ├── Buat MentorshipProgram + Timeline Milestones (jika Reguler / One on One)
   └── Buka / Buat Room Chat Privat Student <-> Mentor & Forum LMS
```

#### B. Sequence Diagram (Checkout Multi-Paket, Upload Foto & Aktivasi LMS)
```mermaid
sequenceDiagram
    actor G as Guest / Student
    actor Adm as Admin
    participant OS as PackageOrderServlet
    participant Svc as OrderService
    participant DAO as PackageOrderDAO (JDBC)
    participant MS as MediaServlet
    participant Chat as ChatServlet

    G->>OS: POST /orders (selectedPackages[], proofPhoto multipart)
    OS->>OS: Simpan file gambar ke uploads/payments/
    OS->>Svc: createMultiPackageOrder(student, packages, photoName)
    Svc->>DAO: saveWithTeamAndPayment(order, items, payment) [Commit]
    DAO-->>OS: Order tersimpan (Status: PENDING, LMS masih terkunci)

    Adm->>MS: GET /media/payment?file=BUKTI-XXX.png
    MS-->>Adm: Tampilkan foto bukti transfer
    Adm->>OS: POST /orders (action=verify, decision=VERIFIED, mentorId)
    OS->>Svc: synchronized verifyOrderPayment(...)
    Svc->>DAO: updatePaymentVerification(VERIFIED, ACTIVE)
    Svc->>DAO: Buat MentorshipProgram & ChatRoom (MENTOR_DIRECT)
    DAO-->>OS: Akses LMS peserta aktif

    G->>Chat: GET /chat
    Chat-->>G: Room Chat Mentor terbuka siap digunakan
```

### Alur 2: Autentikasi & `HttpSession` Polimorfik

#### A. Visualisasi Alur Panah
```text
[Pengguna] ──► [AuthServlet.doPost] ──► [AuthService.login] ──► [UserDAO (JDBC)]
                                                                        │
[Simpan HttpSession] ◄── (Objek Student / Mentor / Admin) ◄─────────────┘
        │
        ├── Jika ada pendingCheckoutQuery ──► Redirect ke /orders?pkgs=...
        └── Jika tidak ──► Redirect ke Dashboard sesuai peran (user.getDashboardPath())
```

#### B. Sequence Diagram (`AuthServlet`)
```mermaid
sequenceDiagram
    actor U as Pengguna
    participant AS as AuthServlet
    participant Svc as AuthService
    participant DAO as UserDAO (JDBC)
    participant Sess as HttpSession

    U->>AS: POST /login (email, password)
    AS->>Svc: login(email, rawPassword)
    Svc->>DAO: findByEmail(email)
    DAO-->>Svc: Subclass User (Student / Mentor / Admin)
    Svc->>Svc: user.verifyPassword(rawPassword) [final method]
    AS->>Sess: session.setAttribute("currentUser", user)
    AS-->>U: Redirect ke /orders (jika ada pilihan paket) atau /dashboard
```

### Alur 3: Ruang Kerja Esai, Review Mentor & Kuota Revisi (`synchronized`)

#### A. Visualisasi Alur Panah
```text
[Student (LMS Terbuka)] ──► (Unggah Draf Esai) ──► [SubmissionDAO]
                                                          │
[Mentor] ◄── (Review, Beri Skor & Catatan) ◄──────────────┘
   │
   ▼
[Student Kirim Revisi] ──► [EssaySubmission.consumeRevisionQuota() (synchronized)]
                              ├── Kuota > 0  ──► Kuota -1, simpan RevisionLog
                              └── Kuota == 0 ──► Lempar QuotaExceededException
```

#### B. Sequence Diagram (`SubmissionServlet`)
```mermaid
sequenceDiagram
    actor St as Student
    actor Mt as Mentor
    participant SS as SubmissionServlet
    participant Sub as EssaySubmission
    participant DAO as SubmissionDAO (JDBC)

    St->>SS: POST /submissions (action=create)
    SS->>DAO: save(submission)
    Mt->>SS: POST /submissions (action=review, score, feedback)
    SS->>DAO: saveReviewAndUpdateStatus(review, PERLU_REVISI)
    St->>SS: POST /submissions (action=revise)
    SS->>Sub: synchronized consumeRevisionQuota()
    alt Kuota Tersedia
        Sub-->>SS: RevisionLog ditambahkan, sisa kuota berkurang 1
        SS->>DAO: update(submission)
    else Kuota Habis
        Sub-->>SS: Throw QuotaExceededException
    end
```

### Alur 4: Room Chat Mentor LMS & Update/Delete Data (`ChatServlet` & `MentorshipServlet`)

#### A. Visualisasi Alur Panah
```text
[Student / Mentor] ──► [ChatServlet.doGet] ──► (Cek isLmsUnlocked + hak akses room)
        │
        ├── Kirim Pesan ──► [ChatService.sendMessage (synchronized)] ──► [ChatDAO.insertMessage]
        ├── Edit Pesan  ──► [ChatDAO.updateMessage]
        └── Hapus Pesan ──► [ChatDAO.deleteMessage]
```

#### B. Sequence Diagram (`ChatServlet` & `MentorshipServlet`)
```mermaid
sequenceDiagram
    actor St as Student
    actor Mt as Mentor
    participant CS as ChatServlet
    participant Svc as ChatService
    participant DAO as ChatDAO (JDBC)

    St->>CS: POST /chat (action=send, roomId, content)
    CS->>Svc: synchronized sendMessage(student, roomId, content)
    Svc->>DAO: insertMessage(chatMessage)
    DAO-->>CS: Pesan tersimpan di chat_messages

    Mt->>CS: GET /chat?poll=json&roomId=...
    CS-->>Mt: Data pesan terbaru dari Student
    Mt->>CS: POST /chat (action=send, balasan bimbingan)
    CS->>DAO: insertMessage(reply)
```

---

## 4. Daftar Class, Deskripsi, dan Class Diagram

### Ringkasan Class per Lapisan
1. **Contract (Interface):** `CrudRepository<T, ID>`, `Payable`, `Reviewable`
2. **Exception:** `GagasinException` (superclass) + `AuthenticationException`, `UnauthorizedException`, `ValidationException`, `QuotaExceededException`, `DatabaseException`
3. **Util (`final class` + `static`):** `PasswordUtil`, `CurrencyUtil`, `ValidationUtil`
4. **Model (Domain PBO):**
   - Hierarki User: `User` (`abstract`), `Student`, `Mentor`, `Admin`
   - Hierarki Paket: `ServicePackage` (`abstract`), `ProofreadingPackage` (`static class PriceTier`), `RegularBatchPackage`, `OneOnOnePackage`
   - Transaksi & Tim: `Order`, `OrderItem`, `Payment` (`proofImagePath`), `EssayTeam` (`static class TeamMember`)
   - Kompetisi & Sumber Belajar: `Competition`, `LearningResource` (`abstract`), `EssayModule`, `EssayTemplate`
   - Ruang Esai: `EssaySubmission` (`static class RevisionLog`), `EssayReview`
   - Mentoring: `MentorshipProgram`, `MentorshipSession`, `TimelineMilestone`
   - Komunikasi LMS: `ChatRoom`, `ChatMessage`
5. **DAO (JDBC):** `DBConnectionManager` (`synchronized getInstance()`), `UserDAO`, `CompetitionDAO`, `ResourceDAO`, `PackageOrderDAO`, `SubmissionDAO`, `MentorshipDAO`, `ChatDAO`
6. **Service:** `AuthService`, `OrderService`, `CompetitionService`, `ResourceService`, `SubmissionService`, `MentorshipService`, `ChatService`
7. **Servlet & Runner:** `AppLauncher`, `BaseServlet`, `LandingServlet`, `AuthServlet`, `DashboardServlet`, `PackageOrderServlet` (`@MultipartConfig`), `MediaServlet`, `CompetitionServlet`, `ResourceServlet`, `SubmissionServlet`, `MentorshipServlet`, `ChatServlet`

### Class Diagram Domain Inti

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
        +verifyPassword(String raw) boolean
        +getDashboardPath()* String
        +getRoleName()* String
    }

    class Student {
        -String educationLevel
        -String institution
        -List~String~ bookmarkedCompetitionIds
    }

    class Mentor {
        -Set~String~ expertiseTags
        -String bio
    }

    class Admin {
        -String adminDivision
    }

    class ServicePackage {
        <<abstract>>
        #String packageCode
        #String packageName
        #double basePrice
        +calculatePrice(int qty)* double
    }

    class ProofreadingPackage {
        +double EXTRA_PAGE_FEE$
        +calculatePrice(int pages) double
        +calculatePrice(int pages, String promo) double
    }

    class RegularBatchPackage {
        +double PRICE_PER_PERSON$
        +calculatePrice(int persons) double
    }

    class OneOnOnePackage {
        -String participationMode
        +calculatePrice(String mode) double
    }

    class EssayTeam {
        -String teamId
        -String teamName
        -List~TeamMember~ members
    }

    class Order {
        -String orderId
        -double totalAmount
        -String orderStatus
        -List~OrderItem~ items
        -Payment payment
        +calculateTotal() double
    }

    class OrderItem {
        -String itemId
        -String packageCode
        -double subtotal
    }

    class Payment {
        -String paymentId
        -String proofImagePath
        -String paymentStatus
    }

    class ChatRoom {
        -String roomId
        -String roomType
        -List~String~ memberIds
        -List~ChatMessage~ messages
    }

    class ChatMessage {
        -String messageId
        -String content
    }

    class EssaySubmission {
        -String submissionId
        -int remainingRevisions
        +consumeRevisionQuota() void
        +addRevision(String url, String note) void
        +addRevision(String url, String note, int pages) void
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
    }

    class MentorshipSession {
        -String sessionId
        -int durationMinutes
    }

    class TimelineMilestone {
        -String milestoneId
        -boolean completed
    }

    class LearningResource {
        <<abstract>>
        #String resourceId
        #boolean premiumOnly
        +getResourceType()* String
    }

    class EssayModule
    class EssayTemplate
    class Competition

    User <|-- Student
    User <|-- Mentor
    User <|-- Admin
    ServicePackage <|-- ProofreadingPackage
    ServicePackage <|-- RegularBatchPackage
    ServicePackage <|-- OneOnOnePackage
    LearningResource <|-- EssayModule
    LearningResource <|-- EssayTemplate

    Payable <|.. ServicePackage
    Payable <|.. Order
    Reviewable <|.. EssaySubmission

    Order "1" *-- "1..*" OrderItem : memiliki
    Order "1" *-- "0..1" Payment : memiliki
    EssaySubmission "1" *-- "0..*" EssayReview : berisi
    MentorshipProgram "1" *-- "0..*" MentorshipSession : menjadwalkan
    MentorshipProgram "1" *-- "0..*" TimelineMilestone : menyusun
    ChatRoom "1" *-- "0..*" ChatMessage : memuat

    EssayTeam "1" o-- "1..*" Student : beranggotakan
    ChatRoom "1" o-- "0..*" User : menghimpun

    Student "1" --> "0..*" Order : membuat
    Student "1" --> "0..*" EssaySubmission : mengunggah
    Student "0..*" --> "0..*" Competition : bookmark
    Mentor "1" --> "0..*" MentorshipProgram : membimbing
    Mentor "1" --> "0..*" EssayReview : menilai
```

---

## 5. Relasi Antar Class pada Sistem Gagasin.Aja LMS

| Jenis Relasi | Simbol UML | Penerapan Nyata di Kode Java |
| :--- | :--- | :--- |
| **Generalisasi & Spesialisasi** *(Inheritance)* | `<\|--` | `User` $\leftarrow$ `Student`, `Mentor`, `Admin`; `ServicePackage` $\leftarrow$ `ProofreadingPackage`, `RegularBatchPackage`, `OneOnOnePackage`; `LearningResource` $\leftarrow$ `EssayModule`, `EssayTemplate`; `GagasinException` $\leftarrow$ 5 exception turunan; `BaseServlet` $\leftarrow$ seluruh Servlet. |
| **Realisasi** *(Interface)* | `<\|..` | `CrudRepository<T, ID>` $\leftarrow$ seluruh 7 kelas DAO; `Payable` $\leftarrow$ `ServicePackage` & `Order`; `Reviewable` $\leftarrow$ `EssaySubmission`. |
| **Asosiasi** | `-->` | `Student` $\rightarrow$ `Order`, `Student` $\rightarrow$ `EssaySubmission`, `Student` $\leftrightarrow$ `Competition` (`competition_bookmarks`), `Mentor` $\rightarrow$ `MentorshipProgram`. |
| **Agregasi** *(Keseluruhan-Bagian Independen)* | `o--` | • `EssayTeam o-- Student`: jika tim lomba dibubarkan (`deleteTeamById`), akun `Student` tetap hidup.<br>• `ChatRoom o-- User`: jika sebuah `ChatRoom` dihapus, akun `Student` & `Mentor` anggotanya tetap aman. |
| **Komposisi** *(Kepemilikan Mutlak)* | `*--` | • `Order *-- OrderItem` & `Order *-- Payment` (`ON DELETE CASCADE`)<br>• `ChatRoom *-- ChatMessage` (`ON DELETE CASCADE`)<br>• `EssaySubmission *-- EssayReview` (`ON DELETE CASCADE`)<br>• `MentorshipProgram *-- MentorshipSession` & `TimelineMilestone` (`ON DELETE CASCADE`) |
| **Dependency** | `..>` | Servlet memanggil Service & `CurrencyUtil`/`ValidationUtil`; DAO memakai `DBConnectionManager`. |

---

## 6. Penerapan Konsep OOP pada Sistem

1. **Enkapsulasi & Access Modifier**: `private` untuk atribut sensitif (`passwordHash`, `remainingRevisions`, `paymentStatus`), `protected` untuk atribut warisan (`userId`, `fullName`, `basePrice`, `resourceId`), `public` untuk kontrak API/Servlet, dan *package-private* untuk mapper internal DAO (`UserDAO.mapRowToUser`).
2. **Constructor & Overloading Constructor**: `protected User(...)` dipanggil via `super(...)`; `Student(...)` dan `Order(...)` memiliki 2 constructor (pembuatan objek baru vs pemuatan dari `ResultSet` JDBC).
3. **Inheritance & Method Overriding**: `User.getRoleName()`, `User.getRolePermissions()`, `ServicePackage.calculatePrice()`, dan `LearningResource.getResourceType()` menghasilkan perilaku polimorfik saat runtime.
4. **Method Overloading**: `ProofreadingPackage.calculatePrice(int)` vs `calculatePrice(int, String promo)`; `OneOnOnePackage.calculatePrice(int)` vs `calculatePrice(String mode)`; `CompetitionService.searchCompetitions(String)` vs `searchCompetitions(String, String, boolean)`; `EssaySubmission.addRevision(String, String)` vs `addRevision(String, String, int)`.
5. **Abstract Class vs Interface**: `User`, `ServicePackage`, `LearningResource` memakai `abstract class`; `CrudRepository`, `Payable`, `Reviewable` memakai `interface`.
6. **`static` Modifier & Static Nested Class**: `ProofreadingPackage.PriceTier`, `EssaySubmission.RevisionLog`, `EssayTeam.TeamMember`, method `static` di `CurrencyUtil`/`PasswordUtil`/`ValidationUtil`, dan konstanta tarif `static final`.
7. **`final` Modifier**: `final class` (`PasswordUtil`, `CurrencyUtil`, `ValidationUtil`), `final method` (`User.verifyPassword()`, `Order.calculateTotal()`), dan `final` field (`orderId`, `userId`, `roomId`).
8. **`synchronized` Modifier**: `DBConnectionManager.getInstance()`, `DBConnectionManager.ensureSchemaAndSeed()`, `OrderService.verifyOrderPayment()`, `EssaySubmission.consumeRevisionQuota()`, `MentorshipService.scheduleSession()`, dan `ChatService.sendMessage()`.
9. **Java Collections**: `List<T>` (`ArrayList` untuk items, chat messages, milestones, sessions), `Map<K, V>` (`HashMap` untuk dashboard metrics & accessMap), dan `Set<T>` (`HashSet` untuk `Mentor.expertiseTags` & `LinkedHashSet` untuk active packages).
10. **Exception Handling**: `GagasinException` beserta `try-catch` di lapisan Servlet dan `try-with-resources` di JDBC DAO.
11. **Java Servlet, `@MultipartConfig`, `HttpSession` & JDBC CRUD**: Penanganan HTTP GET/POST, unggah foto bukti bayar multipart, sesi pengguna + *redirect* pasca-login, serta transaksi `INSERT`, `SELECT`, `UPDATE`, dan `DELETE` ke MySQL XAMPP.
