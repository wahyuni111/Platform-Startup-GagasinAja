package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.Admin;
import com.gagasinaja.model.Mentor;
import com.gagasinaja.model.Student;
import com.gagasinaja.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * JDBC DAO untuk entitas User (Student, Mentor, Admin).
 * Mengimplementasikan CrudRepository<User, String> dan memetakan baris SQL ke subclass User secara polimorfik.
 */
// [PBO - INTERFACE REALIZATION (implements CrudRepository) & POLYMORPHISM]:
// Mengisi kontrak generik CRUD untuk entitas User dan menyimpan/memetakan subclass Student, Mentor, & Admin secara polimorfik.
public class UserDAO implements CrudRepository<User, String> {

    // [PBO - METHOD OVERRIDING & JDBC PreparedStatement]: Mengisi method save() dari interface + cegah SQL Injection lewat '?'.
    @Override
    public void save(User user) throws DatabaseException {
        String sql = "INSERT INTO users (user_id, full_name, email, password_hash, phone_whatsapp, role, "
                + "education_level, institution, expertise_tags, bio, admin_division, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection(); // [PBO - DEPENDENCY]: Meminta koneksi ke Singleton DBConnectionManager.
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUserId());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getPhoneWhatsApp());
            ps.setString(6, user.getRoleName()); // [PBO - DYNAMIC POLYMORPHISM]: Otomatis memanggil getRoleName() milik Student/Mentor/Admin.

            // [PBO - DOWNCASTING POLYMORPHISM (instanceof)]: Cek tipe objek asli untuk mengambil atribut khusus tiap subclass.
            if (user instanceof Student) {
                Student s = (Student) user;
                ps.setString(7, s.getEducationLevel());
                ps.setString(8, s.getInstitution());
                ps.setNull(9, java.sql.Types.VARCHAR);
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setNull(11, java.sql.Types.VARCHAR);
            } else if (user instanceof Mentor) {
                Mentor m = (Mentor) user;
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setString(9, m.getExpertiseCsv());
                ps.setString(10, m.getBio());
                ps.setNull(11, java.sql.Types.VARCHAR);
            } else if (user instanceof Admin) {
                Admin a = (Admin) user;
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setString(11, a.getAdminDivision());
            }
            ps.setBoolean(12, user.isActive());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan user: " + e.getMessage(), e);
        }
    }

    @Override
    public User findById(String userId) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(conn, rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari user by ID: " + e.getMessage(), e);
        }
    }

    public User findByEmail(String email) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(conn, rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari user berdasarkan email: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() throws DatabaseException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToUser(conn, rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar user: " + e.getMessage(), e);
        }
    }

    public List<Mentor> findAllMentors() throws DatabaseException {
        String sql = "SELECT * FROM users WHERE role = 'MENTOR' AND is_active = TRUE ORDER BY full_name ASC";
        List<Mentor> mentors = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = mapRowToUser(conn, rs);
                if (u instanceof Mentor) {
                    mentors.add((Mentor) u);
                }
            }
            return mentors;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar mentor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(User user) throws DatabaseException {
        String sql = "UPDATE users SET full_name = ?, phone_whatsapp = ?, education_level = ?, "
                + "institution = ?, expertise_tags = ?, bio = ?, admin_division = ?, is_active = ?, password_hash = ? "
                + "WHERE user_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhoneWhatsApp());
            if (user instanceof Student) {
                Student s = (Student) user;
                ps.setString(3, s.getEducationLevel());
                ps.setString(4, s.getInstitution());
                ps.setNull(5, java.sql.Types.VARCHAR);
                ps.setNull(6, java.sql.Types.VARCHAR);
                ps.setNull(7, java.sql.Types.VARCHAR);
            } else if (user instanceof Mentor) {
                Mentor m = (Mentor) user;
                ps.setNull(3, java.sql.Types.VARCHAR);
                ps.setNull(4, java.sql.Types.VARCHAR);
                ps.setString(5, m.getExpertiseCsv());
                ps.setString(6, m.getBio());
                ps.setNull(7, java.sql.Types.VARCHAR);
            } else {
                Admin a = (Admin) user;
                ps.setNull(3, java.sql.Types.VARCHAR);
                ps.setNull(4, java.sql.Types.VARCHAR);
                ps.setNull(5, java.sql.Types.VARCHAR);
                ps.setNull(6, java.sql.Types.VARCHAR);
                ps.setString(7, a.getAdminDivision());
            }
            ps.setBoolean(8, user.isActive());
            ps.setString(9, user.getPasswordHash());
            ps.setString(10, user.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data user: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String userId) throws DatabaseException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus user: " + e.getMessage(), e);
        }
    }

    public boolean toggleBookmark(String studentId, String competitionId) throws DatabaseException {
        String checkSql = "SELECT 1 FROM competition_bookmarks WHERE student_id = ? AND competition_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, studentId);
            checkPs.setString(2, competitionId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement delPs = conn.prepareStatement(
                            "DELETE FROM competition_bookmarks WHERE student_id = ? AND competition_id = ?")) {
                        delPs.setString(1, studentId);
                        delPs.setString(2, competitionId);
                        delPs.executeUpdate();
                        return false;
                    }
                } else {
                    try (PreparedStatement insPs = conn.prepareStatement(
                            "INSERT INTO competition_bookmarks (student_id, competition_id) VALUES (?, ?)")) {
                        insPs.setString(1, studentId);
                        insPs.setString(2, competitionId);
                        insPs.executeUpdate();
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah bookmark lomba: " + e.getMessage(), e);
        }
    }

    private List<String> loadBookmarks(Connection conn, String studentId) throws SQLException {
        List<String> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT competition_id FROM competition_bookmarks WHERE student_id = ?")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getString("competition_id"));
                }
            }
        }
        return ids;
    }

    User mapRowToUser(Connection conn, ResultSet rs) throws SQLException {
        String userId = rs.getString("user_id");
        String fullName = rs.getString("full_name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        String wa = rs.getString("phone_whatsapp");
        String role = rs.getString("role");
        boolean active = rs.getBoolean("is_active");

        if ("MENTOR".equalsIgnoreCase(role)) {
            String tagsRaw = rs.getString("expertise_tags");
            Set<String> tags = new HashSet<>();
            if (tagsRaw != null && !tagsRaw.trim().isEmpty()) {
                tags.addAll(Arrays.asList(tagsRaw.split(",")));
            }
            return new Mentor(userId, fullName, email, passwordHash, wa, active, tags, rs.getString("bio"));
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            return new Admin(userId, fullName, email, passwordHash, wa, active, rs.getString("admin_division"));
        }
        return new Student(
                userId, fullName, email, passwordHash, wa, active,
                rs.getString("education_level"), rs.getString("institution"), loadBookmarks(conn, userId)
        );
    }
}
