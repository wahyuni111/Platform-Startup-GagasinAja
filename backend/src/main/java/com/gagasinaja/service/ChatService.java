package com.gagasinaja.service;

import com.gagasinaja.dao.ChatDAO;
import com.gagasinaja.dao.PackageOrderDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.ChatMessage;
import com.gagasinaja.model.ChatRoom;
import com.gagasinaja.model.User;
import com.gagasinaja.util.ValidationUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Service Room Chat internal Gagasin LMS (konsultasi Student <-> Mentor & Forum Kelas).
 */
// [PBO - SYNCHRONIZED, EXCEPTION & CRUD CHAT]: Mengatur izin room chat LMS serta kirim/edit/hapus pesan secara thread-safe.
public class ChatService {

    private final ChatDAO chatDAO = new ChatDAO();
    private final PackageOrderDAO orderDAO = new PackageOrderDAO();

    // [PBO - COLLECTION (List<ChatRoom>)]: Menyaring hanya room yang boleh dibuka oleh user terkait.
    public List<ChatRoom> getAccessibleRooms(User user) throws DatabaseException {
        List<ChatRoom> all = chatDAO.findAll();
        List<String> activePackages = "STUDENT".equalsIgnoreCase(user.getRoleName())
                ? orderDAO.findActivePackagesByStudent(user.getUserId())
                : new ArrayList<>();

        List<ChatRoom> result = new ArrayList<>();
        for (ChatRoom r : all) {
            if (r.canUserAccess(user, activePackages)) {
                result.add(r);
            }
        }
        return result;
    }

    public ChatRoom getRoomIfAllowed(User user, String roomId)
            throws ValidationException, UnauthorizedException, DatabaseException {
        ChatRoom room = chatDAO.findById(roomId);
        if (room == null) {
            throw new ValidationException("Room chat tidak ditemukan.");
        }
        List<String> activePackages = "STUDENT".equalsIgnoreCase(user.getRoleName())
                ? orderDAO.findActivePackagesByStudent(user.getUserId())
                : new ArrayList<>();
        if (!room.canUserAccess(user, activePackages)) {
            throw new UnauthorizedException("Akses LMS belum terbuka untuk room chat ini.");
        }
        return room;
    }

    // [PBO - SYNCHRONIZED]: Mengamankan pengiriman pesan agar urutan pesan di Room Chat tetap konsisten.
    public synchronized void sendMessage(User sender, String roomId, String content)
            throws ValidationException, UnauthorizedException, DatabaseException {
        String cleanContent = ValidationUtil.requireNonBlank(content, "Isi pesan");
        getRoomIfAllowed(sender, roomId);
        ChatMessage msg = new ChatMessage(
                ValidationUtil.generateId("MSG"),
                roomId,
                sender.getUserId(),
                sender.getFullName(),
                sender.getRoleName(),
                cleanContent,
                null
        );
        chatDAO.insertMessage(msg);
    }

    public void editMessage(User user, String messageId, String newContent)
            throws ValidationException, DatabaseException {
        String clean = ValidationUtil.requireNonBlank(newContent, "Isi pesan baru");
        chatDAO.updateMessage(messageId, user.getUserId(), clean);
    }

    public void deleteMessage(User user, String messageId) throws DatabaseException {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRoleName());
        chatDAO.deleteMessage(messageId, user.getUserId(), isAdmin);
    }

    public void deleteRoom(User admin, String roomId) throws UnauthorizedException, DatabaseException {
        if (!"ADMIN".equalsIgnoreCase(admin.getRoleName())) {
            throw new UnauthorizedException("Hanya Admin yang dapat menghapus room chat.");
        }
        chatDAO.deleteById(roomId);
    }
}
