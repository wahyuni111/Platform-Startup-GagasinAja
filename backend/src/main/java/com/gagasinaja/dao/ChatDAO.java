package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.ChatMessage;
import com.gagasinaja.model.ChatRoom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO untuk ChatRoom (Agregasi o-- User) dan ChatMessage (Komposisi *-- ChatMessage).
 */
// [PBO - INTERFACE REALIZATION & JDBC]: Kontrak CRUD untuk ChatRoom beserta relasi Agregasi anggota & Komposisi pesan.
public class ChatDAO implements CrudRepository<ChatRoom, String> {

    // [PBO - OVERRIDING & JDBC]: Menyimpan ruang diskusi LMS baru ke tabel chat_rooms.
    @Override
    public void save(ChatRoom room) throws DatabaseException {
        String sql = "INSERT INTO chat_rooms (room_id, room_name, room_type, required_package, student_id, mentor_id, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomId());
            ps.setString(2, room.getRoomName());
            ps.setString(3, room.getRoomType());
            ps.setString(4, room.getRequiredPackage());
            if (room.getStudentId() == null) ps.setNull(5, java.sql.Types.VARCHAR);
            else ps.setString(5, room.getStudentId());
            if (room.getMentorId() == null) ps.setNull(6, java.sql.Types.VARCHAR);
            else ps.setString(6, room.getMentorId());
            ps.setString(7, room.getDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuat ruang chat: " + e.getMessage(), e);
        }
    }

    @Override
    public ChatRoom findById(String roomId) throws DatabaseException {
        String sql = "SELECT * FROM chat_rooms WHERE room_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ChatRoom room = mapRoom(rs);
                    loadMembersAndMessages(conn, room);
                    return room;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari ruang chat: " + e.getMessage(), e);
        }
    }

    public ChatRoom findDirectRoom(String studentId, String mentorId) throws DatabaseException {
        String sql = "SELECT * FROM chat_rooms WHERE room_type = 'MENTOR_DIRECT' AND student_id = ? AND mentor_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, mentorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ChatRoom room = mapRoom(rs);
                    loadMembersAndMessages(conn, room);
                    return room;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari room chat mentor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ChatRoom> findAll() throws DatabaseException {
        String sql = "SELECT * FROM chat_rooms ORDER BY created_at DESC";
        List<ChatRoom> rooms = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ChatRoom room = mapRoom(rs);
                loadMembersAndMessages(conn, room);
                rooms.add(room);
            }
            return rooms;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar room chat: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(ChatRoom room) throws DatabaseException {
        String sql = "UPDATE chat_rooms SET room_name = ?, description = ? WHERE room_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomName());
            ps.setString(2, room.getDescription());
            ps.setString(3, room.getRoomId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui room chat: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String roomId) throws DatabaseException {
        String sql = "DELETE FROM chat_rooms WHERE room_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus room chat: " + e.getMessage(), e);
        }
    }

    public void addMember(String roomId, String userId) throws DatabaseException {
        String checkSql = "SELECT 1 FROM chat_room_members WHERE room_id = ? AND user_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, roomId);
            ps.setString(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    try (PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO chat_room_members (room_id, user_id) VALUES (?, ?)")) {
                        ins.setString(1, roomId);
                        ins.setString(2, userId);
                        ins.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan anggota room chat: " + e.getMessage(), e);
        }
    }

    public void insertMessage(ChatMessage msg) throws DatabaseException {
        String sql = "INSERT INTO chat_messages (message_id, room_id, sender_id, sender_name, sender_role, content) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, msg.getMessageId());
            ps.setString(2, msg.getRoomId());
            ps.setString(3, msg.getSenderId());
            ps.setString(4, msg.getSenderName());
            ps.setString(5, msg.getSenderRole());
            ps.setString(6, msg.getContent());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengirim pesan: " + e.getMessage(), e);
        }
    }

    public boolean updateMessage(String messageId, String senderId, String newContent) throws DatabaseException {
        String sql = "UPDATE chat_messages SET content = ? WHERE message_id = ? AND sender_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newContent);
            ps.setString(2, messageId);
            ps.setString(3, senderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengedit pesan: " + e.getMessage(), e);
        }
    }

    public boolean deleteMessage(String messageId, String requesterId, boolean isAdmin) throws DatabaseException {
        String sql = isAdmin
                ? "DELETE FROM chat_messages WHERE message_id = ?"
                : "DELETE FROM chat_messages WHERE message_id = ? AND sender_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, messageId);
            if (!isAdmin) {
                ps.setString(2, requesterId);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus pesan: " + e.getMessage(), e);
        }
    }

    private void loadMembersAndMessages(Connection conn, ChatRoom room) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT user_id FROM chat_room_members WHERE room_id = ?")) {
            ps.setString(1, room.getRoomId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    room.addMemberId(rs.getString("user_id"));
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM chat_messages WHERE room_id = ? ORDER BY sent_at ASC")) {
            ps.setString(1, room.getRoomId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    room.addMessage(new ChatMessage(
                            rs.getString("message_id"),
                            rs.getString("room_id"),
                            rs.getString("sender_id"),
                            rs.getString("sender_name"),
                            rs.getString("sender_role"),
                            rs.getString("content"),
                            rs.getString("sent_at")
                    ));
                }
            }
        }
    }

    private ChatRoom mapRoom(ResultSet rs) throws SQLException {
        return new ChatRoom(
                rs.getString("room_id"),
                rs.getString("room_name"),
                rs.getString("room_type"),
                rs.getString("required_package"),
                rs.getString("student_id"),
                rs.getString("mentor_id"),
                rs.getString("description")
        );
    }
}
