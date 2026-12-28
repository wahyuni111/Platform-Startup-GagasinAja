package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.ChatMessage;
import com.gagasinaja.model.ChatRoom;
import com.gagasinaja.model.User;
import com.gagasinaja.service.ChatService;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet Room Chat Gagasin LMS (konsultasi langsung Student/Tim <-> Mentor
 * serta Forum Diskusi Kelas Reguler & Lounge Pejuang di dalam LMS).
 */
// [PBO - INHERITANCE (extends BaseServlet), PAYMENT GATE & REALTIME CHAT]:
// Ruang komunikasi internal LMS pengganti WhatsApp Group, hanya terbuka setelah isLmsUnlocked().
@WebServlet("/chat")
public class ChatServlet extends BaseServlet {

    private final ChatService chatService = new ChatService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            ensureDatabaseReady();
            boolean unlocked = isLmsUnlocked(user);
            req.setAttribute("lmsUnlocked", unlocked);

            if (!unlocked) {
                render(req, resp, "chat");
                return;
            }

            List<ChatRoom> rooms = chatService.getAccessibleRooms(user);
            req.setAttribute("rooms", rooms);

            String requestedRoomId = req.getParameter("roomId");
            ChatRoom activeRoom = null;
            if (!rooms.isEmpty()) {
                if (requestedRoomId != null && !requestedRoomId.trim().isEmpty()) {
                    for (ChatRoom r : rooms) {
                        if (r.getRoomId().equals(requestedRoomId)) {
                            activeRoom = chatService.getRoomIfAllowed(user, r.getRoomId());
                            break;
                        }
                    }
                }
                if (activeRoom == null) {
                    activeRoom = chatService.getRoomIfAllowed(user, rooms.get(0).getRoomId());
                }
            }

            // Endpoint polling ringan untuk refresh pesan real-time di Room Chat
            if ("json".equalsIgnoreCase(req.getParameter("poll")) && activeRoom != null) {
                writeMessagesJson(resp, activeRoom, user);
                return;
            }

            req.setAttribute("activeRoom", activeRoom);
            render(req, resp, "chat");
        } catch (UnauthorizedException | ValidationException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = requireUser(req, resp);
        if (user == null) return;

        String action = req.getParameter("action");
        String roomId = req.getParameter("roomId");
        try {
            if (!isLmsUnlocked(user)) {
                throw new UnauthorizedException("Akses Room Chat Mentor baru terbuka setelah pembayaranmu divalidasi Admin.");
            }
            if ("send".equalsIgnoreCase(action)) {
                chatService.sendMessage(user, roomId, req.getParameter("content"));
            } else if ("edit".equalsIgnoreCase(action)) {
                chatService.editMessage(user, req.getParameter("messageId"), req.getParameter("content"));
                setFlash(req, "success", "Pesan berhasil diperbarui.");
            } else if ("delete".equalsIgnoreCase(action)) {
                chatService.deleteMessage(user, req.getParameter("messageId"));
                setFlash(req, "success", "Pesan dihapus.");
            } else if ("delete_room".equalsIgnoreCase(action)) {
                chatService.deleteRoom(user, roomId);
                setFlash(req, "success", "Room chat dihapus.");
                resp.sendRedirect(req.getContextPath() + "/chat");
                return;
            }
        } catch (ValidationException | UnauthorizedException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/chat" + (roomId != null ? ("?roomId=" + roomId) : ""));
    }

    private void writeMessagesJson(HttpServletResponse resp, ChatRoom room, User currentUser) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        StringBuilder sb = new StringBuilder("[");
        List<ChatMessage> msgs = room.getMessages();
        for (int i = 0; i < msgs.size(); i++) {
            ChatMessage m = msgs.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"id\":\"").append(escapeJson(m.getMessageId())).append("\",")
              .append("\"senderId\":\"").append(escapeJson(m.getSenderId())).append("\",")
              .append("\"senderName\":\"").append(escapeJson(m.getSenderName())).append("\",")
              .append("\"senderRole\":\"").append(escapeJson(m.getSenderRole())).append("\",")
              .append("\"content\":\"").append(escapeJson(m.getContent())).append("\",")
              .append("\"sentAt\":\"").append(escapeJson(m.getSentAt())).append("\",")
              .append("\"mine\":").append(m.getSenderId().equals(currentUser.getUserId()))
              .append("}");
        }
        sb.append("]");
        out.print(sb.toString());
        out.flush();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
