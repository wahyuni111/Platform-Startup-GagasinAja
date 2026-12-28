package com.gagasinaja.dao;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.util.PasswordUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Pengelola koneksi JDBC dengan pola Thread-Safe Singleton (synchronized).
 * Mendukung mode "auto" (prioritas MySQL XAMPP, fallback H2 Embedded),
 * serta migrasi otomatis ke skema LMS & Chat Room terbaru.
 */
// [PBO - SINGLETON PATTERN]: Menjamin hanya ada tepat 1 objek pengelola koneksi JDBC di seluruh aplikasi.
public class DBConnectionManager {

    // [PBO - STATIC & PRIVATE ENKAPSULASI]: instance disimpan milik class (static) dan final untuk URL/user yang tetap.
    private static DBConnectionManager instance;
    private final String activeMode;
    private final String jdbcUrl;
    private final String username;
    private final String password;
    private boolean initialized = false;

    // [PBO - PRIVATE CONSTRUCTOR]: Mencegah class luar membuat objek lewat 'new DBConnectionManager()', wajib lewat getInstance().
    private DBConnectionManager() throws DatabaseException {
        Properties props = loadProperties();
        String configuredMode = props.getProperty("db.mode", "auto").trim().toLowerCase();

        String mysqlHostUrl = props.getProperty("db.mysql.hostUrl",
                "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
        String mysqlDbName = props.getProperty("db.mysql.dbName", "db_gagasin_aja");
        String mysqlUrl = props.getProperty("db.mysql.url",
                "jdbc:mysql://localhost:3306/db_gagasin_aja?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
        String mysqlUser = props.getProperty("db.mysql.user", "root");
        String mysqlPass = props.getProperty("db.mysql.password", "");

        String h2Url = props.getProperty("db.h2.url",
                "jdbc:h2:file:./database/gagasin_local;MODE=MySQL;DATABASE_TO_UPPER=false");
        String h2User = props.getProperty("db.h2.user", "sa");
        String h2Pass = props.getProperty("db.h2.password", "");

        if ("mysql".equals(configuredMode)) {
            loadDriver("com.mysql.cj.jdbc.Driver");
            ensureMysqlDatabaseExists(mysqlHostUrl, mysqlDbName, mysqlUser, mysqlPass);
            this.activeMode = "mysql";
            this.jdbcUrl = mysqlUrl;
            this.username = mysqlUser;
            this.password = mysqlPass;
        } else if ("h2".equals(configuredMode)) {
            loadDriver("org.h2.Driver");
            this.activeMode = "h2";
            this.jdbcUrl = h2Url;
            this.username = h2User;
            this.password = h2Pass;
        } else {
            if (tryInitMysql(mysqlHostUrl, mysqlDbName, mysqlUser, mysqlPass)) {
                this.activeMode = "mysql";
                this.jdbcUrl = mysqlUrl;
                this.username = mysqlUser;
                this.password = mysqlPass;
            } else {
                loadDriver("org.h2.Driver");
                this.activeMode = "h2 (fallback - MySQL XAMPP belum aktif)";
                this.jdbcUrl = h2Url;
                this.username = h2User;
                this.password = h2Pass;
            }
        }
    }

    // [PBO - STATIC + SYNCHRONIZED]: Bisa dipanggil langsung lewat DBConnectionManager.getInstance()
    // dan dikunci synchronized agar aman jika 2 thread memanggil secara bersamaan.
    public static synchronized DBConnectionManager getInstance() throws DatabaseException {
        if (instance == null) {
            instance = new DBConnectionManager();
        }
        return instance;
    }

    private boolean tryInitMysql(String hostUrl, String dbName, String user, String pass) {
        try (java.net.Socket probe = new java.net.Socket()) {
            probe.connect(new java.net.InetSocketAddress("127.0.0.1", 3306), 400);
        } catch (Exception e) {
            return false;
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            ensureMysqlDatabaseExists(hostUrl, dbName, user, pass);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void ensureMysqlDatabaseExists(String hostUrl, String dbName, String user, String pass) throws DatabaseException {
        try (Connection conn = DriverManager.getConnection(hostUrl, user, pass);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE DATABASE IF NOT EXISTS `" + dbName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal terhubung ke server MySQL XAMPP: " + e.getMessage(), e);
        }
    }

    private void loadDriver(String driverClassName) throws DatabaseException {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("Driver JDBC tidak ditemukan (" + driverClassName + ").", e);
        }
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        String[] candidatePaths = {
                "backend/config/db.properties",
                "../backend/config/db.properties",
                "db.properties"
        };
        for (String path : candidatePaths) {
            File file = new File(path);
            if (file.exists() && file.isFile()) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    props.load(fis);
                    return props;
                } catch (IOException ignored) {
                }
            }
        }
        try (InputStream is = DBConnectionManager.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {
        }
        return props;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(jdbcUrl, username, password);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuka koneksi database (" + activeMode + "): " + e.getMessage(), e);
        }
    }

    // [PBO - SYNCHRONIZED INITIALIZER]: Mencegah 2 request membuat tabel database ganda secara bersamaan.
    public synchronized void ensureSchemaAndSeed() throws DatabaseException {
        if (initialized) {
            return;
        }
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Hapus tabel WA Group versi lama jika ada
            stmt.execute("DROP TABLE IF EXISTS whatsapp_group_members");
            stmt.execute("DROP TABLE IF EXISTS whatsapp_groups");

            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "user_id VARCHAR(36) PRIMARY KEY, "
                    + "full_name VARCHAR(120) NOT NULL, "
                    + "email VARCHAR(120) NOT NULL UNIQUE, "
                    + "password_hash VARCHAR(255) NOT NULL, "
                    + "phone_whatsapp VARCHAR(30) NOT NULL, "
                    + "role VARCHAR(20) NOT NULL, "
                    + "education_level VARCHAR(20), "
                    + "institution VARCHAR(150), "
                    + "expertise_tags VARCHAR(255), "
                    + "bio TEXT, "
                    + "admin_division VARCHAR(80), "
                    + "is_active BOOLEAN NOT NULL DEFAULT TRUE, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS competitions ("
                    + "competition_id VARCHAR(36) PRIMARY KEY, "
                    + "title VARCHAR(180) NOT NULL, "
                    + "organizer VARCHAR(150) NOT NULL, "
                    + "theme VARCHAR(180) NOT NULL, "
                    + "target_level VARCHAR(20) NOT NULL, "
                    + "scope_level VARCHAR(30) NOT NULL DEFAULT 'NASIONAL', "
                    + "fee DECIMAL(12,2) NOT NULL DEFAULT 0.00, "
                    + "deadline DATE NOT NULL, "
                    + "official_url VARCHAR(255) NOT NULL, "
                    + "description TEXT, "
                    + "created_by VARCHAR(36), "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS competition_bookmarks ("
                    + "student_id VARCHAR(36) NOT NULL, "
                    + "competition_id VARCHAR(36) NOT NULL, "
                    + "PRIMARY KEY (student_id, competition_id), "
                    + "FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (competition_id) REFERENCES competitions(competition_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS learning_resources ("
                    + "resource_id VARCHAR(36) PRIMARY KEY, "
                    + "title VARCHAR(180) NOT NULL, "
                    + "resource_type VARCHAR(20) NOT NULL, "
                    + "category VARCHAR(80) NOT NULL, "
                    + "description TEXT, "
                    + "file_url VARCHAR(255) NOT NULL, "
                    + "premium_only BOOLEAN NOT NULL DEFAULT FALSE, "
                    + "module_order INT, "
                    + "duration_minutes INT, "
                    + "format_type VARCHAR(20), "
                    + "essay_style VARCHAR(80), "
                    + "created_by VARCHAR(36), "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS essay_teams ("
                    + "team_id VARCHAR(36) PRIMARY KEY, "
                    + "team_name VARCHAR(120) NOT NULL, "
                    + "leader_id VARCHAR(36) NOT NULL, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (leader_id) REFERENCES users(user_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS essay_team_members ("
                    + "member_entry_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "team_id VARCHAR(36) NOT NULL, "
                    + "student_id VARCHAR(36), "
                    + "member_name VARCHAR(120) NOT NULL, "
                    + "member_institution VARCHAR(150), "
                    + "FOREIGN KEY (team_id) REFERENCES essay_teams(team_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS orders ("
                    + "order_id VARCHAR(36) PRIMARY KEY, "
                    + "student_id VARCHAR(36) NOT NULL, "
                    + "team_id VARCHAR(36), "
                    + "package_code VARCHAR(30) NOT NULL, "
                    + "participation_mode VARCHAR(20) NOT NULL DEFAULT 'INDIVIDU', "
                    + "page_count INT NOT NULL DEFAULT 0, "
                    + "promo_code VARCHAR(40), "
                    + "total_amount DECIMAL(12,2) NOT NULL, "
                    + "order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING', "
                    + "notes TEXT, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS order_items ("
                    + "item_id VARCHAR(36) PRIMARY KEY, "
                    + "order_id VARCHAR(36) NOT NULL, "
                    + "package_code VARCHAR(30) NOT NULL, "
                    + "package_label VARCHAR(120) NOT NULL, "
                    + "participation_mode VARCHAR(20) NOT NULL DEFAULT 'INDIVIDU', "
                    + "page_count INT NOT NULL DEFAULT 0, "
                    + "subtotal DECIMAL(12,2) NOT NULL, "
                    + "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS payments ("
                    + "payment_id VARCHAR(36) PRIMARY KEY, "
                    + "order_id VARCHAR(36) NOT NULL UNIQUE, "
                    + "amount_paid DECIMAL(12,2) NOT NULL, "
                    + "payment_method VARCHAR(50) NOT NULL, "
                    + "proof_url VARCHAR(255), "
                    + "proof_image_path VARCHAR(255), "
                    + "payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING', "
                    + "verified_by VARCHAR(36), "
                    + "verified_at TIMESTAMP NULL, "
                    + "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE)");

            ensureColumnExists(conn, stmt, "payments", "proof_image_path", "VARCHAR(255)");

            stmt.execute("CREATE TABLE IF NOT EXISTS essay_submissions ("
                    + "submission_id VARCHAR(36) PRIMARY KEY, "
                    + "student_id VARCHAR(36) NOT NULL, "
                    + "order_id VARCHAR(36), "
                    + "competition_id VARCHAR(36), "
                    + "mentor_id VARCHAR(36), "
                    + "title VARCHAR(200) NOT NULL, "
                    + "draft_url VARCHAR(255) NOT NULL, "
                    + "page_count INT NOT NULL DEFAULT 5, "
                    + "submission_type VARCHAR(30) NOT NULL, "
                    + "remaining_revisions INT NOT NULL DEFAULT 1, "
                    + "status VARCHAR(30) NOT NULL DEFAULT 'MENUNGGU_REVIEW', "
                    + "revision_history TEXT, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS essay_reviews ("
                    + "review_id VARCHAR(36) PRIMARY KEY, "
                    + "submission_id VARCHAR(36) NOT NULL, "
                    + "mentor_id VARCHAR(36), "
                    + "score INT NOT NULL DEFAULT 0, "
                    + "feedback_notes TEXT NOT NULL, "
                    + "reviewed_file_url VARCHAR(255), "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (submission_id) REFERENCES essay_submissions(submission_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS mentorship_programs ("
                    + "program_id VARCHAR(36) PRIMARY KEY, "
                    + "order_id VARCHAR(36) NOT NULL UNIQUE, "
                    + "student_id VARCHAR(36) NOT NULL, "
                    + "mentor_id VARCHAR(36), "
                    + "program_type VARCHAR(30) NOT NULL, "
                    + "max_sessions INT NOT NULL DEFAULT 3, "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'AKTIF', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS mentorship_sessions ("
                    + "session_id VARCHAR(36) PRIMARY KEY, "
                    + "program_id VARCHAR(36) NOT NULL, "
                    + "session_number INT NOT NULL, "
                    + "topic VARCHAR(160) NOT NULL, "
                    + "scheduled_at VARCHAR(60) NOT NULL, "
                    + "duration_minutes INT NOT NULL DEFAULT 60, "
                    + "meeting_link VARCHAR(255) NOT NULL, "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'TERJADWAL', "
                    + "FOREIGN KEY (program_id) REFERENCES mentorship_programs(program_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS timeline_milestones ("
                    + "milestone_id VARCHAR(36) PRIMARY KEY, "
                    + "program_id VARCHAR(36) NOT NULL, "
                    + "step_name VARCHAR(160) NOT NULL, "
                    + "target_date DATE NOT NULL, "
                    + "is_completed BOOLEAN NOT NULL DEFAULT FALSE, "
                    + "FOREIGN KEY (program_id) REFERENCES mentorship_programs(program_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS chat_rooms ("
                    + "room_id VARCHAR(36) PRIMARY KEY, "
                    + "room_name VARCHAR(150) NOT NULL, "
                    + "room_type VARCHAR(30) NOT NULL, "
                    + "required_package VARCHAR(30) NOT NULL DEFAULT 'REGULER_BATCH', "
                    + "student_id VARCHAR(36), "
                    + "mentor_id VARCHAR(36), "
                    + "description TEXT, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS chat_room_members ("
                    + "room_id VARCHAR(36) NOT NULL, "
                    + "user_id VARCHAR(36) NOT NULL, "
                    + "joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "PRIMARY KEY (room_id, user_id), "
                    + "FOREIGN KEY (room_id) REFERENCES chat_rooms(room_id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS chat_messages ("
                    + "message_id VARCHAR(36) PRIMARY KEY, "
                    + "room_id VARCHAR(36) NOT NULL, "
                    + "sender_id VARCHAR(36) NOT NULL, "
                    + "sender_name VARCHAR(120) NOT NULL, "
                    + "sender_role VARCHAR(20) NOT NULL, "
                    + "content TEXT NOT NULL, "
                    + "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (room_id) REFERENCES chat_rooms(room_id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE)");

            seedDefaultData(conn);
            this.initialized = true;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal inisialisasi skema database: " + e.getMessage(), e);
        }
    }

    private void ensureColumnExists(Connection conn, Statement stmt, String table, String column, String definition) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet cols = meta.getColumns(null, null, table, column)) {
            if (!cols.next()) {
                stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    private void seedDefaultData(Connection conn) throws SQLException {
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String demoHash = PasswordUtil.hashPassword("gagasin123");
                String userSql = "INSERT INTO users (user_id, full_name, email, password_hash, phone_whatsapp, role, education_level, institution, expertise_tags, bio, admin_division, is_active) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(userSql)) {
                    insertUserRow(ps, "USR-ADM-01", "Tim Admin Gagasin Aja", "admin@gagasin.aja", demoHash, "081234567890", "ADMIN", null, null, null, null, "Operasional & Verifikasi");
                    insertUserRow(ps, "USR-MNT-01", "Kak Nadia Juara Esai", "mentor@gagasin.aja", demoHash, "081298765432", "MENTOR", null, null, "Teknologi,Lingkungan,Kesehatan,Proofreading", "Juara 1 Esai Nasional & Internasional, membimbing 120+ finalis.", null);
                    insertUserRow(ps, "USR-MNT-02", "Kak Bagas Riset", "bagas.mentor@gagasin.aja", demoHash, "081355556666", "MENTOR", null, null, "Ekonomi,Pendidikan,Kebijakan Publik", "Finalis PIMNAS & Best Paper Esai Ilmiah.", null);
                    insertUserRow(ps, "USR-STD-01", "Wahyuni Salsabila", "student@gagasin.aja", demoHash, "085711112222", "STUDENT", "MAHASISWA", "Universitas Telkom", null, null, null);
                    insertUserRow(ps, "USR-STD-02", "Raka Pratama", "pelajar@gagasin.aja", demoHash, "085733334444", "STUDENT", "PELAJAR", "SMAN 1 Bandung", null, null, null);
                }

                String compSql = "INSERT INTO competitions (competition_id, title, organizer, theme, target_level, scope_level, fee, deadline, official_url, description, created_by) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(compSql)) {
                    insertCompRow(ps, "CMP-001", "Lomba Esai Ilmiah Nusantara 2026", "BEM KM Universitas Gadjah Mada", "Transformasi Digital & Ekonomi Hijau Berkelanjutan", "MAHASISWA", "NASIONAL", 35000, "2026-06-30", "https://gagasinaja.id/lomba/nusantara-2026", "Kompetisi esai ilmiah tingkat mahasiswa S1/D3/D4 seluruh Indonesia.", "USR-ADM-01");
                    insertCompRow(ps, "CMP-002", "National Youth Essay Olympiad (NYEO)", "Kementerian Pemuda & Pendidikan", "Inovasi Pelajar untuk Indonesia Emas 2045", "PELAJAR", "NASIONAL", 0, "2026-07-15", "https://gagasinaja.id/lomba/nyeo-2026", "Kompetisi esai gratis khusus siswa SMA/SMK/MA sederajat tingkat nasional.", "USR-ADM-01");
                    insertCompRow(ps, "CMP-003", "ASEAN Sustainable Innovation Essay", "ASEAN Youth Research Council", "Green Energy & Smart Community", "UMUM", "INTERNASIONAL", 75000, "2026-08-20", "https://gagasinaja.id/lomba/asean-essay", "Ajang esai berbahasa Inggris untuk pelajar dan mahasiswa se-Asia Tenggara.", "USR-ADM-01");
                }

                String resSql = "INSERT INTO learning_resources (resource_id, title, resource_type, category, description, file_url, premium_only, module_order, duration_minutes, format_type, essay_style, created_by) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(resSql)) {
                    insertResRow(ps, "RES-001", "Modul 1: Bongkar Strategi Juara Esai Nasional-Internasional", "MODULE", "Strategi & Ideasi", "Cara mencari gagasan inovatif yang unik, relevan dengan tema, dan memikat juri.", "https://drive.google.com/file/d/demo-modul-1", false, 1, 35, null, null, "USR-MNT-01");
                    insertResRow(ps, "RES-002", "Modul 2: Merancang Latar Belakang Tajam & Data Kredibel", "MODULE", "Penulisan Ilmiah", "Teknik menyusun urgensi masalah berbasis data BPS dan jurnal bereputasi.", "https://drive.google.com/file/d/demo-modul-2", true, 2, 45, null, null, "USR-MNT-01");
                    insertResRow(ps, "RES-003", "Modul 3: Teknik Proofreading Mandiri & Sitasi Ilmiah", "MODULE", "Penyuntingan", "Checklist keutuhan paragraf, EYD V, serta konsistensi daftar pustaka.", "https://drive.google.com/file/d/demo-modul-3", true, 3, 30, null, null, "USR-MNT-02");
                    insertResRow(ps, "RES-004", "Template Kerangka Esai Ilmiah Standar Nasional", "TEMPLATE", "Template Naskah", "Template siap pakai dengan struktur judul, pendahuluan, solusi, dan daftar pustaka.", "https://docs.google.com/document/d/demo-template-1", false, null, null, "DOCX", "Ilmiah Nasional", "USR-MNT-01");
                    insertResRow(ps, "RES-005", "Template Esai Bahasa Inggris (International Standard)", "TEMPLATE", "Template Naskah", "Struktur esai argumentatif untuk kompetisi esai tingkat internasional.", "https://docs.google.com/document/d/demo-template-2", true, null, null, "DOCX", "Academic International", "USR-MNT-02");
                }
            }
        }

        // Pastikan Chat Room LMS default tersedia
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM chat_rooms")) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO chat_rooms (room_id, room_name, room_type, required_package, student_id, mentor_id, description) VALUES (?,?,?,?,?,?,?)")) {
                    ps.setString(1, "CRM-BATCH-01");
                    ps.setString(2, "Ruang Diskusi Kelas Reguler (Lifetime)");
                    ps.setString(3, "BATCH_CLASS");
                    ps.setString(4, "REGULER_BATCH");
                    ps.setNull(5, java.sql.Types.VARCHAR);
                    ps.setString(6, "USR-MNT-01");
                    ps.setString(7, "Forum diskusi terstruktur bersama Kak Nadia & peserta Kelas Reguler Mentoring.");
                    ps.executeUpdate();

                    ps.setString(1, "CRM-PEJUANG-01");
                    ps.setString(2, "Lounge Pejuang Esai Gagasin LMS");
                    ps.setString(3, "PEJUANG_LOUNGE");
                    ps.setString(4, "ANY_PAID");
                    ps.setNull(5, java.sql.Types.VARCHAR);
                    ps.setString(6, "USR-MNT-02");
                    ps.setString(7, "Ruang komunitas pejuang esai di dalam LMS untuk berbagi pengalaman dan mencari rekan tim.");
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO chat_messages (message_id, room_id, sender_id, sender_name, sender_role, content) VALUES (?,?,?,?,?,?)")) {
                    ps.setString(1, "MSG-001");
                    ps.setString(2, "CRM-BATCH-01");
                    ps.setString(3, "USR-MNT-01");
                    ps.setString(4, "Kak Nadia Juara Esai");
                    ps.setString(5, "MENTOR");
                    ps.setString(6, "Halo pejuang esai Kelas Reguler! Selamat datang di Gagasin LMS. Silakan diskusikan tema lomba kalian di sini ya!");
                    ps.executeUpdate();

                    ps.setString(1, "MSG-002");
                    ps.setString(2, "CRM-PEJUANG-01");
                    ps.setString(3, "USR-MNT-02");
                    ps.setString(4, "Kak Bagas Riset");
                    ps.setString(5, "MENTOR");
                    ps.setString(6, "Selamat datang di Lounge Pejuang Gagasin LMS! Semua pembelajaran & konsultasi kini terpusat langsung di LMS ini.");
                    ps.executeUpdate();
                }
            }
        }
    }

    private void insertUserRow(PreparedStatement ps, String id, String name, String email, String hash,
                               String wa, String role, String edu, String inst, String tags, String bio, String div) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, email);
        ps.setString(4, hash);
        ps.setString(5, wa);
        ps.setString(6, role);
        ps.setString(7, edu);
        ps.setString(8, inst);
        ps.setString(9, tags);
        ps.setString(10, bio);
        ps.setString(11, div);
        ps.setBoolean(12, true);
        ps.executeUpdate();
    }

    private void insertCompRow(PreparedStatement ps, String id, String title, String org, String theme,
                               String target, String scope, double fee, String deadline, String url, String desc, String adminId) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, title);
        ps.setString(3, org);
        ps.setString(4, theme);
        ps.setString(5, target);
        ps.setString(6, scope);
        ps.setDouble(7, fee);
        ps.setDate(8, java.sql.Date.valueOf(deadline));
        ps.setString(9, url);
        ps.setString(10, desc);
        ps.setString(11, adminId);
        ps.executeUpdate();
    }

    private void insertResRow(PreparedStatement ps, String id, String title, String type, String cat, String desc,
                              String url, boolean prem, Integer order, Integer dur, String fmt, String style, String by) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, title);
        ps.setString(3, type);
        ps.setString(4, cat);
        ps.setString(5, desc);
        ps.setString(6, url);
        ps.setBoolean(7, prem);
        if (order == null) ps.setNull(8, java.sql.Types.INTEGER); else ps.setInt(8, order);
        if (dur == null) ps.setNull(9, java.sql.Types.INTEGER); else ps.setInt(9, dur);
        ps.setString(10, fmt);
        ps.setString(11, style);
        ps.setString(12, by);
        ps.executeUpdate();
    }

    public String getMode() {
        return activeMode;
    }
}
