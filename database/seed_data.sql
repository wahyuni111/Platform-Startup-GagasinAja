-- ============================================================================
-- GAGASIN.AJA LMS - Data Awal (Seed Data)
-- Password semua akun demo: gagasin123
-- ============================================================================

USE db_gagasin_aja;

INSERT IGNORE INTO users (user_id, full_name, email, password_hash, phone_whatsapp, role, education_level, institution, expertise_tags, bio, admin_division, is_active) VALUES
('USR-ADM-01', 'Tim Admin Gagasin Aja', 'admin@gagasin.aja', '3af794c0173fae63522a1f90fd89959bf616d154f72c8e9d1957fd3731bcc491', '081234567890', 'ADMIN', NULL, NULL, NULL, NULL, 'Operasional & Verifikasi', TRUE),
('USR-MNT-01', 'Kak Nadia Juara Esai', 'mentor@gagasin.aja', '3af794c0173fae63522a1f90fd89959bf616d154f72c8e9d1957fd3731bcc491', '081298765432', 'MENTOR', NULL, NULL, 'Teknologi,Lingkungan,Kesehatan,Proofreading', 'Juara 1 Esai Nasional & Internasional, membimbing 120+ finalis.', NULL, TRUE),
('USR-MNT-02', 'Kak Bagas Riset', 'bagas.mentor@gagasin.aja', '3af794c0173fae63522a1f90fd89959bf616d154f72c8e9d1957fd3731bcc491', '081355556666', 'MENTOR', NULL, NULL, 'Ekonomi,Pendidikan,Kebijakan Publik', 'Finalis PIMNAS & Best Paper Esai Ilmiah.', NULL, TRUE),
('USR-STD-01', 'Wahyuni Salsabila', 'student@gagasin.aja', '3af794c0173fae63522a1f90fd89959bf616d154f72c8e9d1957fd3731bcc491', '085711112222', 'STUDENT', 'MAHASISWA', 'Universitas Telkom', NULL, NULL, NULL, TRUE),
('USR-STD-02', 'Raka Pratama', 'pelajar@gagasin.aja', '3af794c0173fae63522a1f90fd89959bf616d154f72c8e9d1957fd3731bcc491', '085733334444', 'STUDENT', 'PELAJAR', 'SMAN 1 Bandung', NULL, NULL, NULL, TRUE);

INSERT IGNORE INTO competitions (competition_id, title, organizer, theme, target_level, scope_level, fee, deadline, official_url, description, created_by) VALUES
('CMP-001', 'Lomba Esai Ilmiah Nusantara 2026', 'BEM KM Universitas Gadjah Mada', 'Transformasi Digital & Ekonomi Hijau Berkelanjutan', 'MAHASISWA', 'NASIONAL', 35000.00, '2026-06-30', 'https://gagasinaja.id/lomba/nusantara-2026', 'Kompetisi esai ilmiah tingkat mahasiswa S1/D3/D4 seluruh Indonesia dengan total hadiah jutaan rupiah.', 'USR-ADM-01'),
('CMP-002', 'National Youth Essay Olympiad (NYEO)', 'Kementerian Pemuda & Pendidikan', 'Inovasi Pelajar untuk Indonesia Emas 2045', 'PELAJAR', 'NASIONAL', 0.00, '2026-07-15', 'https://gagasinaja.id/lomba/nyeo-2026', 'Kompetisi esai gratis khusus siswa SMA/SMK/MA sederajat tingkat nasional.', 'USR-ADM-01'),
('CMP-003', 'ASEAN Sustainable Innovation Essay', 'ASEAN Youth Research Council', 'Green Energy & Smart Community', 'UMUM', 'INTERNASIONAL', 75000.00, '2026-08-20', 'https://gagasinaja.id/lomba/asean-essay', 'Ajang esai berbahasa Inggris untuk pelajar dan mahasiswa se-Asia Tenggara.', 'USR-ADM-01');

INSERT IGNORE INTO learning_resources (resource_id, title, resource_type, category, description, file_url, premium_only, module_order, duration_minutes, format_type, essay_style, created_by) VALUES
('RES-001', 'Modul 1: Bongkar Strategi Juara Esai Nasional-Internasional', 'MODULE', 'Strategi & Ideasi', 'Cara mencari gagasan inovatif yang unik, relevan dengan tema, dan memikat dewan juri.', 'https://drive.google.com/file/d/demo-modul-1', FALSE, 1, 35, NULL, NULL, 'USR-MNT-01'),
('RES-002', 'Modul 2: Merancang Latar Belakang Tajam & Data Kredibel', 'MODULE', 'Penulisan Ilmiah', 'Teknik menyusun urgensi masalah berbasis data BPS dan jurnal bereputasi.', 'https://drive.google.com/file/d/demo-modul-2', TRUE, 2, 45, NULL, NULL, 'USR-MNT-01'),
('RES-003', 'Modul 3: Teknik Proofreading Mandiri & Sitasi Ilmiah', 'MODULE', 'Penyuntingan', 'Checklist keutuhan paragraf, PUEBI/EYD V, serta konsistensi daftar pustaka.', 'https://drive.google.com/file/d/demo-modul-3', TRUE, 3, 30, NULL, NULL, 'USR-MNT-02'),
('RES-004', 'Template Kerangka Esai Ilmiah Standar Nasional', 'TEMPLATE', 'Template Naskah', 'Template siap pakai lengkap dengan struktur judul, pendahuluan, solusi, dan daftar pustaka.', 'https://docs.google.com/document/d/demo-template-1', FALSE, NULL, NULL, 'DOCX', 'Ilmiah Nasional', 'USR-MNT-01'),
('RES-005', 'Template Esai Bahasa Inggris (International Standard)', 'TEMPLATE', 'Template Naskah', 'Struktur esai argumentatif dan akademik untuk kompetisi esai internasional.', 'https://docs.google.com/document/d/demo-template-2', TRUE, NULL, NULL, 'DOCX', 'Academic International', 'USR-MNT-02');

INSERT IGNORE INTO chat_rooms (room_id, room_name, room_type, required_package, student_id, mentor_id, description) VALUES
('CRM-BATCH-01', 'Ruang Diskusi Kelas Reguler (Akses Lifetime)', 'BATCH_CLASS', 'REGULER_BATCH', NULL, 'USR-MNT-01', 'Forum diskusi kelas berkelompok bersama Kak Nadia & sesama peserta Kelas Reguler Mentoring.'),
('CRM-PEJUANG-01', 'Lounge Pejuang Esai LMS Gagasin.Aja', 'PEJUANG_LOUNGE', 'ANY_PAID', NULL, 'USR-MNT-02', 'Ruang berbagi gagasan, cari partner tim lomba, dan tanya jawab antar pejuang esai terverifikasi.');

INSERT IGNORE INTO chat_messages (message_id, room_id, sender_id, sender_name, sender_role, content) VALUES
('MSG-001', 'CRM-BATCH-01', 'USR-MNT-01', 'Kak Nadia Juara Esai', 'MENTOR', 'Halo pejuang esai Kelas Reguler! Selamat datang di Gagasin LMS. Silakan perkenalkan diri dan tema lomba yang sedang diincar ya!'),
('MSG-002', 'CRM-PEJUANG-01', 'USR-MNT-02', 'Kak Bagas Riset', 'MENTOR', 'Selamat datang di Lounge Pejuang Gagasin LMS! Di sini kamu bisa berdiskusi langsung seputar ide lomba dan mencari partner tim.');
