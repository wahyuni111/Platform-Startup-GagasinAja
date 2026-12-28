package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.EssayReview;
import com.gagasinaja.model.EssaySubmission;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO untuk EssaySubmission & EssayReview (Komposisi).
 */
// [PBO - INTERFACE REALIZATION & JDBC]: Mengimplementasikan kontrak CRUD untuk EssaySubmission beserta daftar EssayReview-nya.
public class SubmissionDAO implements CrudRepository<EssaySubmission, String> {

    // [PBO - OVERRIDING & DEPENDENCY]: Simpan pengumpulan draf esai memakai koneksi JDBC Singleton.
    @Override
    public void save(EssaySubmission sub) throws DatabaseException {
        String sql = "INSERT INTO essay_submissions (submission_id, student_id, order_id, competition_id, mentor_id, "
                + "title, draft_url, page_count, submission_type, remaining_revisions, status, revision_history) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sub.getSubmissionId());
            ps.setString(2, sub.getStudentId());
            ps.setString(3, sub.getOrderId());
            ps.setString(4, sub.getCompetitionId());
            ps.setString(5, sub.getMentorId());
            ps.setString(6, sub.getTitle());
            ps.setString(7, sub.getDraftUrl());
            ps.setInt(8, sub.getPageCount());
            ps.setString(9, sub.getSubmissionType());
            ps.setInt(10, sub.getRemainingRevisions());
            ps.setString(11, sub.getStatus());
            ps.setString(12, sub.serializeRevisionHistory());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan pengumpulan esai: " + e.getMessage(), e);
        }
    }

    @Override
    public EssaySubmission findById(String submissionId) throws DatabaseException {
        String sql = "SELECT s.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM essay_submissions s "
                + "JOIN users st ON s.student_id = st.user_id "
                + "LEFT JOIN users mn ON s.mentor_id = mn.user_id "
                + "WHERE s.submission_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, submissionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EssaySubmission sub = mapRow(rs);
                    loadReviews(conn, sub);
                    return sub;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari draf esai: " + e.getMessage(), e);
        }
    }

    @Override
    public List<EssaySubmission> findAll() throws DatabaseException {
        String sql = "SELECT s.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM essay_submissions s "
                + "JOIN users st ON s.student_id = st.user_id "
                + "LEFT JOIN users mn ON s.mentor_id = mn.user_id "
                + "ORDER BY s.created_at DESC";
        return queryList(sql, null);
    }

    public List<EssaySubmission> findByStudentId(String studentId) throws DatabaseException {
        String sql = "SELECT s.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM essay_submissions s "
                + "JOIN users st ON s.student_id = st.user_id "
                + "LEFT JOIN users mn ON s.mentor_id = mn.user_id "
                + "WHERE s.student_id = ? ORDER BY s.created_at DESC";
        return queryList(sql, studentId);
    }

    public List<EssaySubmission> findByMentorOrUnassigned(String mentorId) throws DatabaseException {
        String sql = "SELECT s.*, st.full_name AS student_name, mn.full_name AS mentor_name "
                + "FROM essay_submissions s "
                + "JOIN users st ON s.student_id = st.user_id "
                + "LEFT JOIN users mn ON s.mentor_id = mn.user_id "
                + "WHERE s.mentor_id = ? OR s.mentor_id IS NULL ORDER BY s.created_at DESC";
        return queryList(sql, mentorId);
    }

    private List<EssaySubmission> queryList(String sql, String param) throws DatabaseException {
        List<EssaySubmission> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EssaySubmission sub = mapRow(rs);
                    loadReviews(conn, sub);
                    list.add(sub);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar pengumpulan esai: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(EssaySubmission sub) throws DatabaseException {
        String sql = "UPDATE essay_submissions SET title = ?, draft_url = ?, page_count = ?, "
                + "remaining_revisions = ?, status = ?, mentor_id = ?, revision_history = ? "
                + "WHERE submission_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sub.getTitle());
            ps.setString(2, sub.getDraftUrl());
            ps.setInt(3, sub.getPageCount());
            ps.setInt(4, sub.getRemainingRevisions());
            ps.setString(5, sub.getStatus());
            ps.setString(6, sub.getMentorId());
            ps.setString(7, sub.serializeRevisionHistory());
            ps.setString(8, sub.getSubmissionId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui draf esai: " + e.getMessage(), e);
        }
    }

    public void saveReviewAndUpdateStatus(EssayReview review, String nextStatus) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnectionManager.getInstance().getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psRev = conn.prepareStatement(
                    "INSERT INTO essay_reviews (review_id, submission_id, mentor_id, score, feedback_notes, reviewed_file_url) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {
                psRev.setString(1, review.getReviewId());
                psRev.setString(2, review.getSubmissionId());
                psRev.setString(3, review.getMentorId());
                psRev.setInt(4, review.getScore());
                psRev.setString(5, review.getFeedbackNotes());
                psRev.setString(6, review.getReviewedFileUrl());
                psRev.executeUpdate();
            }

            try (PreparedStatement psSub = conn.prepareStatement(
                    "UPDATE essay_submissions SET status = ?, mentor_id = ? WHERE submission_id = ?")) {
                psSub.setString(1, nextStatus);
                psSub.setString(2, review.getMentorId());
                psSub.setString(3, review.getSubmissionId());
                psSub.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new DatabaseException("Gagal menyimpan review esai: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public boolean deleteById(String submissionId) throws DatabaseException {
        // Komposisi: menghapus submission otomatis menghapus review di dalamnya
        String sql = "DELETE FROM essay_submissions WHERE submission_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, submissionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus draf esai: " + e.getMessage(), e);
        }
    }

    private void loadReviews(Connection conn, EssaySubmission sub) throws SQLException {
        String sql = "SELECT r.*, u.full_name AS mentor_name FROM essay_reviews r "
                + "LEFT JOIN users u ON r.mentor_id = u.user_id "
                + "WHERE r.submission_id = ? ORDER BY r.created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sub.getSubmissionId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sub.addReview(new EssayReview(
                            rs.getString("review_id"),
                            rs.getString("submission_id"),
                            rs.getString("mentor_id"),
                            rs.getString("mentor_name"),
                            rs.getInt("score"),
                            rs.getString("feedback_notes"),
                            rs.getString("reviewed_file_url"),
                            rs.getString("created_at")
                    ));
                }
            }
        }
    }

    private EssaySubmission mapRow(ResultSet rs) throws SQLException {
        EssaySubmission sub = new EssaySubmission(
                rs.getString("submission_id"),
                rs.getString("student_id"),
                rs.getString("student_name"),
                rs.getString("order_id"),
                rs.getString("competition_id"),
                rs.getString("mentor_id"),
                rs.getString("mentor_name"),
                rs.getString("title"),
                rs.getString("draft_url"),
                rs.getInt("page_count"),
                rs.getString("submission_type"),
                rs.getInt("remaining_revisions"),
                rs.getString("status"),
                rs.getString("created_at")
        );
        String hist = rs.getString("revision_history");
        if (hist != null && !hist.trim().isEmpty()) {
            for (String line : hist.split("\n")) {
                String[] parts = line.split("\\|", 4);
                if (parts.length == 4) {
                    sub.loadRevisionFromStorage(new EssaySubmission.RevisionLog(
                            Integer.parseInt(parts[0]), parts[1], parts[2], parts[3]));
                }
            }
        }
        return sub;
    }
}
