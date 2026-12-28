package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.EssayTeam;
import com.gagasinaja.model.Order;
import com.gagasinaja.model.OrderItem;
import com.gagasinaja.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * JDBC DAO untuk Order, OrderItem (Multi-Paket), Payment (Foto Bukti Transfer), dan EssayTeam.
 */
// [PBO - INTERFACE REALIZATION & TRANSAKSI KOMPOSISI JDBC]:
// Mengelola simpan/baca/hapus Order beserta anak komposisinya (OrderItem & Payment) serta agregasi EssayTeam.
public class PackageOrderDAO implements CrudRepository<Order, String> {

    // [PBO - DEPENDENCY & TRANSACTION ATOMIC]: Menyimpan Tim (opsional), Order, Item Paket, dan Foto Bukti Bayar dalam 1 transaksi SQL.
    public void saveWithTeamAndPayment(Order order, EssayTeam team, Payment payment) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnectionManager.getInstance().getConnection();
            conn.setAutoCommit(false);

            if (team != null) {
                try (PreparedStatement psTeam = conn.prepareStatement(
                        "INSERT INTO essay_teams (team_id, team_name, leader_id) VALUES (?, ?, ?)")) {
                    psTeam.setString(1, team.getTeamId());
                    psTeam.setString(2, team.getTeamName());
                    psTeam.setString(3, team.getLeaderId());
                    psTeam.executeUpdate();
                }
                try (PreparedStatement psMember = conn.prepareStatement(
                        "INSERT INTO essay_team_members (team_id, student_id, member_name, member_institution) VALUES (?, ?, ?, ?)")) {
                    for (EssayTeam.TeamMember m : team.getMembers()) {
                        psMember.setString(1, team.getTeamId());
                        if (m.getStudentId() == null) psMember.setNull(2, java.sql.Types.VARCHAR);
                        else psMember.setString(2, m.getStudentId());
                        psMember.setString(3, m.getMemberName());
                        psMember.setString(4, m.getMemberInstitution());
                        psMember.addBatch();
                    }
                    psMember.executeBatch();
                }
                order.setTeamId(team.getTeamId());
            }

            try (PreparedStatement psOrder = conn.prepareStatement(
                    "INSERT INTO orders (order_id, student_id, team_id, package_code, participation_mode, "
                            + "page_count, promo_code, total_amount, order_status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                psOrder.setString(1, order.getOrderId());
                psOrder.setString(2, order.getStudentId());
                if (order.getTeamId() == null) psOrder.setNull(3, java.sql.Types.VARCHAR);
                else psOrder.setString(3, order.getTeamId());
                psOrder.setString(4, order.getPackageCode());
                psOrder.setString(5, order.getParticipationMode());
                psOrder.setInt(6, order.getPageCount());
                psOrder.setString(7, order.getPromoCode());
                psOrder.setDouble(8, order.getTotalAmount());
                psOrder.setString(9, order.getOrderStatus());
                psOrder.setString(10, order.getNotes());
                psOrder.executeUpdate();
            }

            if (!order.getItems().isEmpty()) {
                try (PreparedStatement psItem = conn.prepareStatement(
                        "INSERT INTO order_items (item_id, order_id, package_code, package_label, participation_mode, page_count, subtotal) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    for (OrderItem item : order.getItems()) {
                        psItem.setString(1, item.getItemId());
                        psItem.setString(2, order.getOrderId());
                        psItem.setString(3, item.getPackageCode());
                        psItem.setString(4, item.getPackageLabel());
                        psItem.setString(5, item.getParticipationMode());
                        psItem.setInt(6, item.getPageCount());
                        psItem.setDouble(7, item.getSubtotal());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }
            }

            if (payment != null) {
                try (PreparedStatement psPay = conn.prepareStatement(
                        "INSERT INTO payments (payment_id, order_id, amount_paid, payment_method, proof_url, proof_image_path, payment_status) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    psPay.setString(1, payment.getPaymentId());
                    psPay.setString(2, order.getOrderId());
                    psPay.setDouble(3, payment.getAmountPaid());
                    psPay.setString(4, payment.getPaymentMethod());
                    psPay.setString(5, payment.getProofUrl());
                    psPay.setString(6, payment.getProofImagePath());
                    psPay.setString(7, payment.getPaymentStatus());
                    psPay.executeUpdate();
                }
                order.attachPayment(payment);
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Transaksi pemesanan gagal: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void save(Order order) throws DatabaseException {
        saveWithTeamAndPayment(order, null, order.getPayment());
    }

    @Override
    public Order findById(String orderId) throws DatabaseException {
        String sql = "SELECT o.*, u.full_name AS student_name, t.team_name, "
                + "p.payment_id, p.amount_paid, p.payment_method, p.proof_url, p.proof_image_path, p.payment_status, p.verified_by, p.verified_at "
                + "FROM orders o "
                + "JOIN users u ON o.student_id = u.user_id "
                + "LEFT JOIN essay_teams t ON o.team_id = t.team_id "
                + "LEFT JOIN payments p ON o.order_id = p.order_id "
                + "WHERE o.order_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrder(rs);
                    loadOrderItems(conn, order);
                    return order;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> findAll() throws DatabaseException {
        String sql = "SELECT o.*, u.full_name AS student_name, t.team_name, "
                + "p.payment_id, p.amount_paid, p.payment_method, p.proof_url, p.proof_image_path, p.payment_status, p.verified_by, p.verified_at "
                + "FROM orders o "
                + "JOIN users u ON o.student_id = u.user_id "
                + "LEFT JOIN essay_teams t ON o.team_id = t.team_id "
                + "LEFT JOIN payments p ON o.order_id = p.order_id "
                + "ORDER BY o.created_at DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = mapOrder(rs);
                loadOrderItems(conn, order);
                orders.add(order);
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat seluruh order: " + e.getMessage(), e);
        }
    }

    public List<Order> findByStudentId(String studentId) throws DatabaseException {
        String sql = "SELECT o.*, u.full_name AS student_name, t.team_name, "
                + "p.payment_id, p.amount_paid, p.payment_method, p.proof_url, p.proof_image_path, p.payment_status, p.verified_by, p.verified_at "
                + "FROM orders o "
                + "JOIN users u ON o.student_id = u.user_id "
                + "LEFT JOIN essay_teams t ON o.team_id = t.team_id "
                + "LEFT JOIN payments p ON o.order_id = p.order_id "
                + "WHERE o.student_id = ? ORDER BY o.created_at DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    loadOrderItems(conn, order);
                    orders.add(order);
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat order peserta: " + e.getMessage(), e);
        }
    }

    public List<String> findActivePackagesByStudent(String studentId) throws DatabaseException {
        Set<String> packages = new LinkedHashSet<>();
        String itemSql = "SELECT DISTINCT oi.package_code FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.order_id "
                + "WHERE o.student_id = ? AND o.order_status IN ('ACTIVE', 'COMPLETED')";
        String orderSql = "SELECT DISTINCT package_code FROM orders "
                + "WHERE student_id = ? AND order_status IN ('ACTIVE', 'COMPLETED') AND package_code <> 'MULTI_PAKET'";
        try (Connection conn = DBConnectionManager.getInstance().getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                ps.setString(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        packages.add(rs.getString("package_code"));
                    }
                }
            }
            try (PreparedStatement ps2 = conn.prepareStatement(orderSql)) {
                ps2.setString(1, studentId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    while (rs2.next()) {
                        packages.add(rs2.getString("package_code"));
                    }
                }
            }
            return new ArrayList<>(packages);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengecek paket aktif student: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Order order) throws DatabaseException {
        String sql = "UPDATE orders SET notes = ?, order_status = ? WHERE order_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, order.getNotes());
            ps.setString(2, order.getOrderStatus());
            ps.setString(3, order.getOrderId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui order: " + e.getMessage(), e);
        }
    }

    public boolean updatePaymentProof(String orderId, String method, String imageFileName) throws DatabaseException {
        String sql = "UPDATE payments SET payment_method = ?, proof_url = ?, proof_image_path = ?, payment_status = 'PENDING' WHERE order_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, method);
            ps.setString(2, imageFileName);
            ps.setString(3, imageFileName);
            ps.setString(4, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengunggah ulang foto bukti pembayaran: " + e.getMessage(), e);
        }
    }

    public void updatePaymentVerification(String orderId, String paymentStatus, String orderStatus, String adminId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnectionManager.getInstance().getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psPay = conn.prepareStatement(
                    "UPDATE payments SET payment_status = ?, verified_by = ?, verified_at = ? WHERE order_id = ?")) {
                psPay.setString(1, paymentStatus);
                psPay.setString(2, adminId);
                psPay.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                psPay.setString(4, orderId);
                psPay.executeUpdate();
            }

            try (PreparedStatement psOrd = conn.prepareStatement(
                    "UPDATE orders SET order_status = ? WHERE order_id = ?")) {
                psOrd.setString(1, orderStatus);
                psOrd.setString(2, orderId);
                psOrd.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Gagal memverifikasi pembayaran: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean deleteById(String orderId) throws DatabaseException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus order: " + e.getMessage(), e);
        }
    }

    public List<EssayTeam> findTeamsByLeader(String leaderId) throws DatabaseException {
        String sql = "SELECT * FROM essay_teams WHERE leader_id = ? ORDER BY created_at DESC";
        List<EssayTeam> teams = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, leaderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EssayTeam team = new EssayTeam(rs.getString("team_id"), rs.getString("team_name"), rs.getString("leader_id"));
                    loadTeamMembers(conn, team);
                    teams.add(team);
                }
            }
            return teams;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat tim esai: " + e.getMessage(), e);
        }
    }

    public boolean deleteTeamById(String teamId) throws DatabaseException {
        String sql = "DELETE FROM essay_teams WHERE team_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teamId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membubarkan tim: " + e.getMessage(), e);
        }
    }

    private void loadTeamMembers(Connection conn, EssayTeam team) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM essay_team_members WHERE team_id = ? ORDER BY member_entry_id ASC")) {
            ps.setString(1, team.getTeamId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    team.addMember(rs.getString("member_name"), rs.getString("member_institution"));
                }
            }
        }
    }

    private void loadOrderItems(Connection conn, Order order) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM order_items WHERE order_id = ?")) {
            ps.setString(1, order.getOrderId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    order.addItem(new OrderItem(
                            rs.getString("item_id"),
                            rs.getString("order_id"),
                            rs.getString("package_code"),
                            rs.getString("package_label"),
                            rs.getString("participation_mode"),
                            rs.getInt("page_count"),
                            rs.getDouble("subtotal")
                    ));
                }
            }
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order(
                rs.getString("order_id"),
                rs.getString("student_id"),
                rs.getString("student_name"),
                rs.getString("team_id"),
                rs.getString("team_name"),
                rs.getString("package_code"),
                rs.getString("participation_mode"),
                rs.getInt("page_count"),
                rs.getString("promo_code"),
                rs.getDouble("total_amount"),
                rs.getString("order_status"),
                rs.getString("notes"),
                rs.getString("created_at")
        );
        String paymentId = rs.getString("payment_id");
        if (paymentId != null) {
            Payment payment = new Payment(
                    paymentId,
                    order.getOrderId(),
                    rs.getDouble("amount_paid"),
                    rs.getString("payment_method"),
                    rs.getString("proof_url"),
                    rs.getString("proof_image_path"),
                    rs.getString("payment_status"),
                    rs.getString("verified_by"),
                    rs.getString("verified_at")
            );
            order.attachPayment(payment);
        }
        return order;
    }
}
