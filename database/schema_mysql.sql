-- ============================================================================
-- GAGASIN.AJA LMS - Skema Database MySQL (JDBC Ready)
-- Tagline: GAGAS. BAHAS. TUNTAS. | @gagasin.aja
-- Mendukung Multi-Paket Order, Upload Foto Bukti Bayar, LMS Kelas, & Room Chat Mentor
-- ============================================================================

CREATE DATABASE IF NOT EXISTS db_gagasin_aja
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_gagasin_aja;

-- 1. Tabel Users (Abstract: User -> Student, Mentor, Admin)
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone_whatsapp VARCHAR(30) NOT NULL,
    role VARCHAR(20) NOT NULL,
    education_level VARCHAR(20) NULL,
    institution VARCHAR(150) NULL,
    expertise_tags VARCHAR(255) NULL,
    bio TEXT NULL,
    admin_division VARCHAR(80) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabel Competitions (Pusat Informasi Kompetisi Pelajar & Mahasiswa)
CREATE TABLE IF NOT EXISTS competitions (
    competition_id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    organizer VARCHAR(150) NOT NULL,
    theme VARCHAR(180) NOT NULL,
    target_level VARCHAR(20) NOT NULL,
    scope_level VARCHAR(30) NOT NULL DEFAULT 'NASIONAL',
    fee DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    deadline DATE NOT NULL,
    official_url VARCHAR(255) NOT NULL,
    description TEXT NULL,
    created_by VARCHAR(36) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comp_admin FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 3. Tabel Bookmarks Lomba (Asosiasi Student <-> Competition)
CREATE TABLE IF NOT EXISTS competition_bookmarks (
    student_id VARCHAR(36) NOT NULL,
    competition_id VARCHAR(36) NOT NULL,
    PRIMARY KEY (student_id, competition_id),
    CONSTRAINT fk_bm_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_bm_comp FOREIGN KEY (competition_id) REFERENCES competitions(competition_id) ON DELETE CASCADE
);

-- 4. Tabel Learning Resources LMS (Abstract: LearningResource -> EssayModule / EssayTemplate)
CREATE TABLE IF NOT EXISTS learning_resources (
    resource_id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    resource_type VARCHAR(20) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT NULL,
    file_url VARCHAR(255) NOT NULL,
    premium_only BOOLEAN NOT NULL DEFAULT FALSE,
    module_order INT NULL,
    duration_minutes INT NULL,
    format_type VARCHAR(20) NULL,
    essay_style VARCHAR(80) NULL,
    created_by VARCHAR(36) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_res_creator FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 5. Tabel Essay Teams (Agregasi EssayTeam o-- Student)
CREATE TABLE IF NOT EXISTS essay_teams (
    team_id VARCHAR(36) PRIMARY KEY,
    team_name VARCHAR(120) NOT NULL,
    leader_id VARCHAR(36) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_team_leader FOREIGN KEY (leader_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS essay_team_members (
    member_entry_id INT AUTO_INCREMENT PRIMARY KEY,
    team_id VARCHAR(36) NOT NULL,
    student_id VARCHAR(36) NULL,
    member_name VARCHAR(120) NOT NULL,
    member_institution VARCHAR(150) NULL,
    CONSTRAINT fk_tm_team FOREIGN KEY (team_id) REFERENCES essay_teams(team_id) ON DELETE CASCADE,
    CONSTRAINT fk_tm_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 6. Tabel Orders, Order Items, & Payments (Komposisi Order *-- OrderItem & Order *-- Payment)
CREATE TABLE IF NOT EXISTS orders (
    order_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    team_id VARCHAR(36) NULL,
    package_code VARCHAR(30) NOT NULL,
    participation_mode VARCHAR(20) NOT NULL DEFAULT 'INDIVIDU',
    page_count INT NOT NULL DEFAULT 0,
    promo_code VARCHAR(40) NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ord_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_ord_team FOREIGN KEY (team_id) REFERENCES essay_teams(team_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS order_items (
    item_id VARCHAR(36) PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    package_code VARCHAR(30) NOT NULL,
    package_label VARCHAR(120) NOT NULL,
    participation_mode VARCHAR(20) NOT NULL DEFAULT 'INDIVIDU',
    page_count INT NOT NULL DEFAULT 0,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id VARCHAR(36) PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL UNIQUE,
    amount_paid DECIMAL(12,2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    proof_url VARCHAR(255) NULL,
    proof_image_path VARCHAR(255) NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verified_by VARCHAR(36) NULL,
    verified_at TIMESTAMP NULL,
    CONSTRAINT fk_pay_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_pay_admin FOREIGN KEY (verified_by) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 7. Tabel Essay Submissions & Reviews (Komposisi EssaySubmission *-- EssayReview)
CREATE TABLE IF NOT EXISTS essay_submissions (
    submission_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    order_id VARCHAR(36) NULL,
    competition_id VARCHAR(36) NULL,
    mentor_id VARCHAR(36) NULL,
    title VARCHAR(200) NOT NULL,
    draft_url VARCHAR(255) NOT NULL,
    page_count INT NOT NULL DEFAULT 5,
    submission_type VARCHAR(30) NOT NULL,
    remaining_revisions INT NOT NULL DEFAULT 1,
    status VARCHAR(30) NOT NULL DEFAULT 'MENUNGGU_REVIEW',
    revision_history TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sub_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_sub_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE SET NULL,
    CONSTRAINT fk_sub_comp FOREIGN KEY (competition_id) REFERENCES competitions(competition_id) ON DELETE SET NULL,
    CONSTRAINT fk_sub_mentor FOREIGN KEY (mentor_id) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS essay_reviews (
    review_id VARCHAR(36) PRIMARY KEY,
    submission_id VARCHAR(36) NOT NULL,
    mentor_id VARCHAR(36) NULL,
    score INT NOT NULL DEFAULT 0,
    feedback_notes TEXT NOT NULL,
    reviewed_file_url VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rev_sub FOREIGN KEY (submission_id) REFERENCES essay_submissions(submission_id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_mentor FOREIGN KEY (mentor_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 8. Tabel Mentorship Programs, Sessions & Milestones (Komposisi Program *-- Session/Milestone)
CREATE TABLE IF NOT EXISTS mentorship_programs (
    program_id VARCHAR(36) PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL UNIQUE,
    student_id VARCHAR(36) NOT NULL,
    mentor_id VARCHAR(36) NULL,
    program_type VARCHAR(30) NOT NULL,
    max_sessions INT NOT NULL DEFAULT 3,
    status VARCHAR(20) NOT NULL DEFAULT 'AKTIF',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mp_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_mp_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_mp_mentor FOREIGN KEY (mentor_id) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS mentorship_sessions (
    session_id VARCHAR(36) PRIMARY KEY,
    program_id VARCHAR(36) NOT NULL,
    session_number INT NOT NULL,
    topic VARCHAR(160) NOT NULL,
    scheduled_at VARCHAR(60) NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 60,
    meeting_link VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'TERJADWAL',
    CONSTRAINT fk_ms_prog FOREIGN KEY (program_id) REFERENCES mentorship_programs(program_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS timeline_milestones (
    milestone_id VARCHAR(36) PRIMARY KEY,
    program_id VARCHAR(36) NOT NULL,
    step_name VARCHAR(160) NOT NULL,
    target_date DATE NOT NULL,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_tm_prog FOREIGN KEY (program_id) REFERENCES mentorship_programs(program_id) ON DELETE CASCADE
);

-- 9. Tabel LMS Chat Rooms, Members (Agregasi o-- User) & Messages (Komposisi *-- ChatMessage)
CREATE TABLE IF NOT EXISTS chat_rooms (
    room_id VARCHAR(36) PRIMARY KEY,
    room_name VARCHAR(150) NOT NULL,
    room_type VARCHAR(30) NOT NULL,
    required_package VARCHAR(30) NOT NULL DEFAULT 'REGULER_BATCH',
    student_id VARCHAR(36) NULL,
    mentor_id VARCHAR(36) NULL,
    description TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cr_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_cr_mentor FOREIGN KEY (mentor_id) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS chat_room_members (
    room_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (room_id, user_id),
    CONSTRAINT fk_crm_room FOREIGN KEY (room_id) REFERENCES chat_rooms(room_id) ON DELETE CASCADE,
    CONSTRAINT fk_crm_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS chat_messages (
    message_id VARCHAR(36) PRIMARY KEY,
    room_id VARCHAR(36) NOT NULL,
    sender_id VARCHAR(36) NOT NULL,
    sender_name VARCHAR(120) NOT NULL,
    sender_role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cm_room FOREIGN KEY (room_id) REFERENCES chat_rooms(room_id) ON DELETE CASCADE,
    CONSTRAINT fk_cm_sender FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE
);
