package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.MentorshipProgram;
import com.gagasinaja.model.MentorshipSession;
import com.gagasinaja.model.TimelineMilestone;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO untuk MentorshipProgram, MentorshipSession, dan TimelineMilestone (Komposisi).
 */
// [PBO - INTERFACE REALIZATION & JDBC]: Kontrak CRUD untuk MentorshipProgram serta anak komposisinya (Session & Milestone).
public class MentorshipDAO implements CrudRepository<MentorshipProgram, String> {

    // [PBO - OVERRIDING & PREPARED STATEMENT]: Memasukkan data program mentoring baru ke database.
    @Override
    public void save(MentorshipProgram prog) throws DatabaseException {
        String sql = "INSERT INTO mentorship_programs (program_id, order_id, student_id, mentor_id, program_type, max_sessions, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prog.getProgramId());
            ps.setString(2, prog.getOrderId());
            ps.setString(3, prog.getStudentId());
            ps.setString(4, prog.getMentorId());
            ps.setString(5, prog.getProgramType());
            ps.setInt(6, prog.getMaxSessions());
            ps.setString(7, prog.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuat program mentoring: " + e.getMessage(), e);
        }
    }

    @Override
    public MentorshipProgram findById(String programId) throws DatabaseException {
        String sql = "SELECT mp.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM mentorship_programs mp "
                + "JOIN users st ON mp.student_id = st.user_id "
                + "LEFT JOIN users mn ON mp.mentor_id = mn.user_id "
                + "WHERE mp.program_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MentorshipProgram mp = mapProgram(rs);
                    loadChildren(conn, mp);
                    return mp;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari program mentoring: " + e.getMessage(), e);
        }
    }

    public MentorshipProgram findByOrderId(String orderId) throws DatabaseException {
        String sql = "SELECT mp.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM mentorship_programs mp "
                + "JOIN users st ON mp.student_id = st.user_id "
                + "LEFT JOIN users mn ON mp.mentor_id = mn.user_id "
                + "WHERE mp.order_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MentorshipProgram mp = mapProgram(rs);
                    loadChildren(conn, mp);
                    return mp;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari program berdasarkan order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MentorshipProgram> findAll() throws DatabaseException {
        String sql = "SELECT mp.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM mentorship_programs mp "
                + "JOIN users st ON mp.student_id = st.user_id "
                + "LEFT JOIN users mn ON mp.mentor_id = mn.user_id "
                + "ORDER BY mp.created_at DESC";
        return queryPrograms(sql, null);
    }

    public List<MentorshipProgram> findByStudentId(String studentId) throws DatabaseException {
        String sql = "SELECT mp.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM mentorship_programs mp "
                + "JOIN users st ON mp.student_id = st.user_id "
                + "LEFT JOIN users mn ON mp.mentor_id = mn.user_id "
                + "WHERE mp.student_id = ? ORDER BY mp.created_at DESC";
        return queryPrograms(sql, studentId);
    }

    public List<MentorshipProgram> findByMentorId(String mentorId) throws DatabaseException {
        String sql = "SELECT mp.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM mentorship_programs mp "
                + "JOIN users st ON mp.student_id = st.user_id "
                + "LEFT JOIN users mn ON mp.mentor_id = mn.user_id "
                + "WHERE mp.mentor_id = ? OR mp.mentor_id IS NULL ORDER BY mp.created_at DESC";
        return queryPrograms(sql, mentorId);
    }

    private List<MentorshipProgram> queryPrograms(String sql, String param) throws DatabaseException {
        List<MentorshipProgram> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MentorshipProgram mp = mapProgram(rs);
                    loadChildren(conn, mp);
                    list.add(mp);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat program mentoring: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(MentorshipProgram prog) throws DatabaseException {
        String sql = "UPDATE mentorship_programs SET mentor_id = ?, status = ? WHERE program_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prog.getMentorId());
            ps.setString(2, prog.getStatus());
            ps.setString(3, prog.getProgramId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui program mentoring: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String programId) throws DatabaseException {
        String sql = "DELETE FROM mentorship_programs WHERE program_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, programId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus program mentoring: " + e.getMessage(), e);
        }
    }

    public void insertSession(MentorshipSession s) throws DatabaseException {
        String sql = "INSERT INTO mentorship_sessions (session_id, program_id, session_number, topic, scheduled_at, duration_minutes, meeting_link, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getSessionId());
            ps.setString(2, s.getProgramId());
            ps.setInt(3, s.getSessionNumber());
            ps.setString(4, s.getTopic());
            ps.setString(5, s.getScheduledAt());
            ps.setInt(6, s.getDurationMinutes());
            ps.setString(7, s.getMeetingLink());
            ps.setString(8, s.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah sesi mentoring: " + e.getMessage(), e);
        }
    }

    public boolean updateSessionStatus(String sessionId, String status) throws DatabaseException {
        String sql = "UPDATE mentorship_sessions SET status = ? WHERE session_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui status sesi: " + e.getMessage(), e);
        }
    }

    public boolean deleteSessionById(String sessionId) throws DatabaseException {
        String sql = "DELETE FROM mentorship_sessions WHERE session_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus sesi mentoring: " + e.getMessage(), e);
        }
    }

    public void insertMilestone(TimelineMilestone m) throws DatabaseException {
        String sql = "INSERT INTO timeline_milestones (milestone_id, program_id, step_name, target_date, is_completed) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getMilestoneId());
            ps.setString(2, m.getProgramId());
            ps.setString(3, m.getStepName());
            ps.setDate(4, Date.valueOf(m.getTargetDate()));
            ps.setBoolean(5, m.isCompleted());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah milestone timeline: " + e.getMessage(), e);
        }
    }

    public boolean toggleMilestone(String milestoneId, boolean completed) throws DatabaseException {
        String sql = "UPDATE timeline_milestones SET is_completed = ? WHERE milestone_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, completed);
            ps.setString(2, milestoneId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui milestone: " + e.getMessage(), e);
        }
    }

    public boolean deleteMilestoneById(String milestoneId) throws DatabaseException {
        String sql = "DELETE FROM timeline_milestones WHERE milestone_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, milestoneId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus milestone: " + e.getMessage(), e);
        }
    }

    private void loadChildren(Connection conn, MentorshipProgram mp) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM mentorship_sessions WHERE program_id = ? ORDER BY session_number ASC")) {
            ps.setString(1, mp.getProgramId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mp.addSession(new MentorshipSession(
                            rs.getString("session_id"),
                            rs.getString("program_id"),
                            rs.getInt("session_number"),
                            rs.getString("topic"),
                            rs.getString("scheduled_at"),
                            rs.getInt("duration_minutes"),
                            rs.getString("meeting_link"),
                            rs.getString("status")
                    ));
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM timeline_milestones WHERE program_id = ? ORDER BY target_date ASC")) {
            ps.setString(1, mp.getProgramId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date td = rs.getDate("target_date");
                    mp.addMilestone(new TimelineMilestone(
                            rs.getString("milestone_id"),
                            rs.getString("program_id"),
                            rs.getString("step_name"),
                            td != null ? td.toLocalDate() : java.time.LocalDate.now(),
                            rs.getBoolean("is_completed")
                    ));
                }
            }
        }
    }

    private MentorshipProgram mapProgram(ResultSet rs) throws SQLException {
        return new MentorshipProgram(
                rs.getString("program_id"),
                rs.getString("order_id"),
                rs.getString("student_id"),
                rs.getString("student_name"),
                rs.getString("mentor_id"),
                rs.getString("mentor_name"),
                rs.getString("program_type"),
                rs.getInt("max_sessions"),
                rs.getString("status")
        );
    }
}
