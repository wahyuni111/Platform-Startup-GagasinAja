<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    boolean unlocked = Boolean.TRUE.equals(request.getAttribute("lmsUnlocked"));
    List<ChatRoom> rooms = (List<ChatRoom>) request.getAttribute("rooms");
    ChatRoom activeRoom = (ChatRoom) request.getAttribute("activeRoom");
    boolean isAdmin = "ADMIN".equals(navUser.getRoleName());
%>

<div class="container">
    <div style="margin-bottom:1.25rem;">
        <span class="badge badge-teal">GAGASIN LMS &bull; ROOM CHAT MENTOR &amp; FORUM KELAS</span>
        <h2 style="color:var(--navy-poster); margin-top:0.35rem;">Ruang Komunikasi &amp; Bimbingan LMS</h2>
    </div>

    <% if (!unlocked) { %>
        <div class="lms-lock-card reveal">
            <span class="badge badge-yellow">AKSES LMS BELUM TERBUKA</span>
            <h2 style="color:var(--navy-poster); margin:0.75rem 0 0.5rem;">Room Chat Mentor Masih Terkunci</h2>
            <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                Room Chat bersama Mentor dan Forum Diskusi Kelas di Gagasin LMS otomatis terbuka setelah
                <strong>Admin memvalidasi foto bukti pembayaranmu</strong>.
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Pesan Paket / Cek Status Validasi →</a>
        </div>
    <% } else { %>
        <div class="chat-shell reveal">
            <!-- SIDEBAR DAFTAR ROOM -->
            <aside class="chat-sidebar">
                <strong style="color:var(--navy-poster); font-size:0.9rem; padding:0.3rem 0.5rem;">Daftar Room LMS</strong>
                <% if (rooms != null && !rooms.isEmpty()) {
                       for (ChatRoom r : rooms) {
                           boolean isActive = activeRoom != null && r.getRoomId().equals(activeRoom.getRoomId()); %>
                    <a href="<%= ctx %>/chat?roomId=<%= r.getRoomId() %>" class="chat-room-item <%= isActive ? "active" : "" %>">
                        <div style="font-size:0.72rem; opacity:0.85; font-weight:800;"><%= r.getRoomType() %></div>
                        <div style="font-weight:800; font-size:0.92rem;"><%= CurrencyUtil.escapeHtml(r.getRoomName()) %></div>
                    </a>
                <%   }
                   } else { %>
                    <p style="font-size:0.86rem; color:var(--text-muted); padding:0.5rem;">Belum ada room chat tersedia.</p>
                <% } %>
            </aside>

            <!-- PANEL CHAT UTAMA -->
            <section class="chat-main">
                <% if (activeRoom == null) { %>
                    <div style="padding:2rem; text-align:center; color:var(--text-muted);">
                        Pilih salah satu room di sebelah kiri untuk mulai berkonsultasi dengan Mentor.
                    </div>
                <% } else { %>
                    <div class="chat-header" style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.5rem;">
                        <div>
                            <h3 style="color:var(--navy-poster); margin-bottom:0.15rem;"><%= CurrencyUtil.escapeHtml(activeRoom.getRoomName()) %></h3>
                            <small style="color:var(--text-muted);"><%= CurrencyUtil.escapeHtml(activeRoom.getDescription()) %></small>
                        </div>
                        <% if (isAdmin) { %>
                            <form method="post" action="<%= ctx %>/chat" onsubmit="return confirm('Hapus room ini beserta seluruh pesannya?');">
                                <input type="hidden" name="action" value="delete_room">
                                <input type="hidden" name="roomId" value="<%= activeRoom.getRoomId() %>">
                                <button type="submit" class="btn btn-sm btn-danger">Hapus Room</button>
                            </form>
                        <% } %>
                    </div>

                    <div id="chatMessagesBox" class="chat-messages-box"
                         data-poll-url="<%= ctx %>/chat?poll=json&roomId=<%= activeRoom.getRoomId() %>"
                         data-msg-count="<%= activeRoom.getMessages().size() %>">
                        <% if (activeRoom.getMessages().isEmpty()) { %>
                            <p style="text-align:center; color:var(--text-muted); margin:auto;">Belum ada percakapan. Sapa Mentor atau peserta lain sekarang!</p>
                        <% } else {
                               for (ChatMessage msg : activeRoom.getMessages()) {
                                   boolean mine = msg.getSenderId().equals(navUser.getUserId());
                                   boolean isMentorMsg = "MENTOR".equalsIgnoreCase(msg.getSenderRole()); %>
                            <div class="chat-bubble <%= mine ? "mine" : ("other" + (isMentorMsg ? " mentor-msg" : "")) %>">
                                <div style="display:flex; justify-content:space-between; gap:0.75rem; font-size:0.74rem; margin-bottom:0.25rem; opacity:0.88;">
                                    <strong><%= CurrencyUtil.escapeHtml(msg.getSenderName()) %> (<%= msg.getSenderRole() %>)</strong>
                                    <span><%= msg.getSentAt() != null ? msg.getSentAt() : "" %></span>
                                </div>
                                <div style="font-size:0.92rem; white-space:pre-wrap;"><%= CurrencyUtil.escapeHtml(msg.getContent()) %></div>
                                <% if (mine || isAdmin) { %>
                                <div style="display:flex; gap:0.4rem; margin-top:0.4rem; font-size:0.72rem;">
                                    <% if (mine) { %>
                                        <button type="button" class="btn btn-sm btn-outline" style="padding:0.15rem 0.45rem; font-size:0.72rem;" onclick="openModal('editMsg-<%= msg.getMessageId() %>')">Edit</button>
                                    <% } %>
                                    <form method="post" action="<%= ctx %>/chat" style="display:inline;">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="roomId" value="<%= activeRoom.getRoomId() %>">
                                        <input type="hidden" name="messageId" value="<%= msg.getMessageId() %>">
                                        <button type="submit" class="btn btn-sm btn-danger" style="padding:0.15rem 0.45rem; font-size:0.72rem;">Hapus</button>
                                    </form>
                                </div>
                                <% } %>
                            </div>

                            <% if (mine) { %>
                            <div id="editMsg-<%= msg.getMessageId() %>" class="modal-backdrop">
                                <div class="modal-box">
                                    <h4 style="margin-bottom:0.65rem;">Edit Pesan</h4>
                                    <form method="post" action="<%= ctx %>/chat">
                                        <input type="hidden" name="action" value="edit">
                                        <input type="hidden" name="roomId" value="<%= activeRoom.getRoomId() %>">
                                        <input type="hidden" name="messageId" value="<%= msg.getMessageId() %>">
                                        <textarea name="content" class="form-control" rows="3" required><%= CurrencyUtil.escapeHtml(msg.getContent()) %></textarea>
                                        <div style="display:flex; gap:0.5rem; justify-content:end; margin-top:0.75rem;">
                                            <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('editMsg-<%= msg.getMessageId() %>')">Batal</button>
                                            <button type="submit" class="btn btn-sm btn-primary">Simpan</button>
                                        </div>
                                    </form>
                                </div>
                            </div>
                            <% } %>
                        <%   }
                           } %>
                    </div>

                    <form method="post" action="<%= ctx %>/chat" class="chat-composer">
                        <input type="hidden" name="action" value="send">
                        <input type="hidden" name="roomId" value="<%= activeRoom.getRoomId() %>">
                        <input type="text" name="content" class="form-control" placeholder="Tulis pesan untuk Mentor / forum kelas..." required autofocus>
                        <button type="submit" class="btn btn-primary">Kirim →</button>
                    </form>
                <% } %>
            </section>
        </div>
    <% } %>
</div>

<%@ include file="partials/footer.jspf" %>
