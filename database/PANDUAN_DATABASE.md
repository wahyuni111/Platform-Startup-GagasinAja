# Panduan Integrasi Database JDBC — Gagasin.Aja

Proyek ini sudah dilengkapi skema database relasional dan dukungan **dual-mode JDBC**:
1. **Mode Utama: MySQL (XAMPP)** — Terhubung ke server MySQL XAMPP (`localhost:3306/db_gagasin_aja`).
2. **Mode Cadangan (H2 Embedded)** — Database lokal berbasis file di folder `database/` yang otomatis aktif tanpa perlu menyalakan XAMPP (cukup ubah `db.mode=h2` di `backend/config/db.properties`).

---

## Langkah Integrasi MySQL XAMPP

1. Buka **XAMPP Control Panel**, lalu klik **Start** pada layanan **Apache** dan **MySQL** (pastikan port `3306` aktif).
2. Buka browser ke `http://localhost/phpmyadmin`.
3. Buat database baru atau langsung klik tab **Import**, lalu pilih file:
   - `database/schema_mysql.sql` (membuat database `db_gagasin_aja` dan seluruh 15 tabel lengkap dengan *Foreign Key* & `ON DELETE CASCADE` untuk relasi Komposisi).
   - `database/seed_data.sql` (mengisi data akun demo Student/Mentor/Admin, Lomba, Modul, Template, dan 4 Grup WhatsApp).
   > **Catatan:** Aplikasi Java Servlet (`DBConnectionManager.ensureSchemaAndSeed()`) juga otomatis membuat tabel dan data demo jika database masih kosong saat pertama kali dibuka!
4. Pastikan pengaturan di `backend/config/db.properties` sesuai dengan MySQL kamu:
   ```properties
   db.mode=mysql
   db.mysql.url=jdbc:mysql://localhost:3306/db_gagasin_aja?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
   db.mysql.user=root
   db.mysql.password=
   ```

## Akun Demo Siap Pakai (Password: `gagasin123`)

| Peran | Email | Keterangan |
| :--- | :--- | :--- |
| **Student (Mahasiswa)** | `student@gagasin.aja` | Universitas Telkom |
| **Student (Pelajar)** | `pelajar@gagasin.aja` | SMAN 1 Bandung |
| **Mentor** | `mentor@gagasin.aja` | Review naskah & jadwal sesi |
| **Admin / Tim** | `admin@gagasin.aja` | Verifikasi pembayaran & CRUD penuh |
