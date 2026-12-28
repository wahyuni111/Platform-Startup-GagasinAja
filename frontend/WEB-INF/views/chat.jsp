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
    <div class="page-header">
        <div>
            <h1>Room Chat Mentor &amp; Forum Kelas</h1>
            <p class="page-lead">Ruang komunikasi bimbingan esai bersama mentor serta diskusi sesama peserta LMS.</p>
        </div>
    </div>

    <% if (!unlocked) { %>
        <section class="lms-lock-card">
            <span class="badge badge-yellow">Akses LMS Belum Terbuka</span>
            <h2 style="font-size:1.4rem; margin:0.6rem 0 0.45rem;">Room Chat Mentor Masih Terkunci</h2>
            <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                Room Chat bersama Mentor dan Forum Diskusi Kelas otomatis terbuka setelah Admin memvalidasi foto bukti pembayaranmu.
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Pesan Paket atau Cek Status Validasi</a>
        </section>
    <% } else { %>
        <div class="chat-shell">
            <aside class="chat-sidebar" aria-label="Daftar Room LMS">
                <strong style="color:var(--navy); font-size:0.9rem; padding:0.35rem 0.5rem;">Daftar Room LMS</strong>
                <% if (rooms != null && !rooms.isEmpty()) {
                       for (ChatRoom r : rooms) {
                           boolean isActive = activeRoom != null && r.getRoomId().equals(activeRoom.getRoomId()); %>
                    <a href="<%= ctx %>/chat?roomId=<%= r.getRoomId() %>"
                       class="chat-room-item <%= isActive ? "active" : "" %>"
                       <%= isActive ? "aria-current=\"page\"" : "" %>>
                        <span class="chat-room-type"><%= r.getRoomType() %></span>
                        <span class="chat-room-name"><%= CurrencyUtil.escapeHtml(r.getRoomName()) %></span>
                    </a>
                <%   }
                   } else { %>
                    <p style="font-size:0.88rem; color:var(--text-muted); padding:0.5rem;">Belum ada room chat tersedia.</p>
                <% } %>
            </aside>

            <section class="chat-main" aria-label="Percakapan Room Aktif">
                <% if (activeRoom == null) { %>
                    <div class="empty-state" style="border:none; margin:auto;">
                        <h3>Pilih Room Percakapan</h3>
                        <p>Pilih salah satu room di daftar samping untuk mulai berdiskusi bersama mentor atau peserta lain.</p>
                    </div>
                <% } else { %>
                    <div class="chat-header">
                        <div>
                            <h2 style="font-size:1.15rem;"><%= CurrencyUtil.escapeHtml(activeRoom.getRoomName()) %></h2>
                            <p style="font-size:0.84rem; color:var(--text-muted); margin-top:0.1rem;"><%= CurrencyUtil.escapeHtml(activeRoom.getDescription()) %></p>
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
                            <p style="text-align:center; color:var(--text-muted); margin:auto;">Belum ada pesan di room ini. Mulailah percakapan dengan mentor atau peserta lain.</p>
                        <% } else {
                               for (ChatMessage msg : activeRoom.getMessages()) {
                                   boolean mine = msg.getSenderId().equals(navUser.getUserId());
                                   boolean isMentorMsg = "MENTOR".equalsIgnoreCase(msg.getSenderRole()); %>
                            <div class="chat-bubble <%= mine ? "mine" : ("other" + (isMentorMsg ? " mentor-msg" : "")) %>">
                                <% String rawTime = msg.getSentAt() != null ? msg.getSentAt().toString().replace("T", " ") : "";
                                   String cleanTime = rawTime.length() >= 16 ? rawTime.substring(0, 16) : rawTime; %>
                                <div class="chat-bubble-meta">
                                    <strong><%= CurrencyUtil.escapeHtml(msg.getSenderName()) %> (<%= msg.getSenderRole() %>)</strong>
                                    <span><%= cleanTime %></span>
                                </div>
                                <div style="font-size:0.93rem; white-space:pre-wrap;"><%= CurrencyUtil.escapeHtml(msg.getContent()) %></div>
                                <% if (mine || isAdmin) { %>
                                <div style="display:flex; gap:0.4rem; margin-top:0.5rem;">
                                    <% if (mine) { %>
                                        <button type="button" class="btn btn-sm btn-outline" style="min-height:32px; padding:0.2rem 0.6rem; font-size:0.76rem;" onclick="openModal('editMsg-<%= msg.getMessageId() %>')">Edit</button>
                                    <% } %>
                                    <form method="post" action="<%= ctx %>/chat" style="display:inline;">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="roomId" value="<%= activeRoom.getRoomId() %>">
                                        <input type="hidden" name="messageId" value="<%= msg.getMessageId() %>">
                                        <button type="submit" class="btn btn-sm btn-danger" style="min-height:32px; padding:0.2rem 0.6rem; font-size:0.76rem;">Hapus</button>
                                    </form>
                                </div>
                                <% } %>
                            </div>

                            <% if (mine) { %>
                            <div id="editMsg-<%= msg.getMessageId() %>" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="editMsgTitle-<%= msg.getMessageId() %>">
                                <div class="modal-box">
                                    <div class="modal-header">
                                        <h3 id="editMsgTitle-<%= msg.getMessageId() %>">Edit Pesan</h3>
                                        <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('editMsg-<%= msg.getMessageId() %>')">Tutup</button>
                                    </div>
                                    <form method="post" action="<%= ctx %>/chat">
                                        <input type="hidden" name="action" value="edit">
                                        <input type="hidden" name="roomId" value="<%= activeRoom.getRoomId() %>">
                                        <input type="hidden" name="messageId" value="<%= msg.getMessageId() %>">
                                        <label for="editMsgInput-<%= msg.getMessageId() %>" class="sr-only">Isi pesan</label>
                                        <textarea id="editMsgInput-<%= msg.getMessageId() %>" name="content" class="form-control" rows="3" required><%= CurrencyUtil.escapeHtml(msg.getContent()) %></textarea>
                                        <div class="modal-actions">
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
                        <label for="chatComposerInput" class="sr-only">Tulis pesan</label>
                        <input id="chatComposerInput" type="text" name="content" class="form-control" placeholder="Tulis pesan untuk mentor atau forum kelas..." required>
                        <button type="submit" class="btn btn-primary">Kirim</button>
                    </form>
                <% } %>
            </section>
        </div>
    <% } %>
</div>

<%@ include file="partials/footer.jspf" %>
