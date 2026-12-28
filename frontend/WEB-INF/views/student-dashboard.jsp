<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    Student student = (Student) navUser;
    List<Order> orders = (List<Order>) request.getAttribute("orders");
    List<String> activePackages = (List<String>) request.getAttribute("activePackages");
    List<MentorshipProgram> programs = (List<MentorshipProgram>) request.getAttribute("programs");
    List<ChatRoom> chatRooms = (List<ChatRoom>) request.getAttribute("chatRooms");
    Map<String, Object> metrics = (Map<String, Object>) request.getAttribute("metrics");
    boolean unlocked = Boolean.TRUE.equals(request.getAttribute("lmsUnlocked"));
%>

<div class="container">
    <section class="workspace-banner dark-surface">
        <div>
            <span class="footer-slogan"><%= student.getEducationLevel() %></span>
            <h1>Halo, <%= CurrencyUtil.escapeHtml(student.getFullName()) %></h1>
            <p>
                <%= CurrencyUtil.escapeHtml(student.getInstitution()) %> &middot; Status LMS:
                <strong><%= unlocked ? "Aktif (Tervalidasi Admin)" : "Menunggu Validasi Pembayaran" %></strong>
            </p>
        </div>
        <div style="display:flex; gap:0.65rem; flex-wrap:wrap;">
            <a href="<%= ctx %>/orders" class="btn btn-yellow">Kelola Pesanan</a>
            <% if (unlocked) { %>
                <a href="<%= ctx %>/chat" class="btn btn-teal">Chat Mentor (<%= chatRooms != null ? chatRooms.size() : 0 %>)</a>
            <% } %>
        </div>
    </section>

    <% if (!unlocked) { %>
        <section class="lms-lock-card">
            <span class="badge badge-yellow">Akses LMS Belum Aktif</span>
            <h2 style="font-size:1.45rem; margin:0.6rem 0 0.45rem;">Selesaikan Pembayaran untuk Membuka Ruang Belajar</h2>
            <p style="color:var(--text-muted); max-width:58ch;">
                Materi kelas, ruang proofreading, jadwal mentoring, dan Room Chat Mentor terbuka otomatis setelah tim admin memvalidasi bukti transfermu.
            </p>
            <div class="lms-lock-steps">
                <div class="lms-lock-step">
                    <strong>1. Pilih Paket</strong>
                    <span>Centang satu atau gabungan layanan sesuai kebutuhan.</span>
                </div>
                <div class="lms-lock-step">
                    <strong>2. Unggah Bukti</strong>
                    <span>Kirim foto bukti transfer melalui halaman pemesanan.</span>
                </div>
                <div class="lms-lock-step">
                    <strong>3. Mulai Belajar</strong>
                    <span>Akses seluruh modul dan chat mentor setelah disetujui.</span>
                </div>
            </div>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Pesan Paket &amp; Unggah Bukti Transfer</a>
        </section>
    <% } else { %>
        <section style="margin-bottom:2rem;">
            <div class="section-header" style="margin-bottom:1.15rem;">
                <h2 style="font-size:1.35rem;">Ruang Belajar Gagasin LMS</h2>
                <p style="color:var(--text-muted); font-size:0.92rem; margin-top:0.2rem;">Pilih ruang kerja yang ingin kamu lanjutkan hari ini.</p>
            </div>
            <div class="grid-4">
                <a href="<%= ctx %>/resources" class="workspace-tile">
                    <div>
                        <span class="badge badge-blue">Materi &amp; Template</span>
                        <h3>Kelas &amp; Modul Esai</h3>
                        <p>Pemaparan materi terstruktur dan template penulisan siap unduh.</p>
                    </div>
                    <span style="font-size:0.84rem; font-weight:700; color:var(--cobalt);">Buka Materi</span>
                </a>
                <a href="<%= ctx %>/submissions" class="workspace-tile">
                    <div>
                        <span class="badge badge-yellow">Proofreading &amp; Tugas</span>
                        <h3>Ruang Esai (<%= metrics != null && metrics.get("submissionCount") != null ? metrics.get("submissionCount") : 0 %>)</h3>
                        <p>Unggah draf, baca masukan mentor, dan kirim revisi naskah.</p>
                    </div>
                    <span style="font-size:0.84rem; font-weight:700; color:var(--cobalt);">Kelola Draf</span>
                </a>
                <a href="<%= ctx %>/mentorship" class="workspace-tile">
                    <div>
                        <span class="badge badge-teal">Mentoring &amp; Timeline</span>
                        <h3>Program Kelas (<%= programs != null ? programs.size() : 0 %>)</h3>
                        <p>Jadwal pertemuan 1 jam dan checklist timeline hingga submission.</p>
                    </div>
                    <span style="font-size:0.84rem; font-weight:700; color:var(--teal-hover);">Lihat Jadwal</span>
                </a>
                <a href="<%= ctx %>/chat" class="workspace-tile">
                    <div>
                        <span class="badge badge-green">Konsultasi Langsung</span>
                        <h3>Room Chat Mentor (<%= chatRooms != null ? chatRooms.size() : 0 %>)</h3>
                        <p>Diskusi privat bersama mentor serta forum kelas LMS.</p>
                    </div>
                    <span style="font-size:0.84rem; font-weight:700; color:var(--teal-hover);">Buka Percakapan</span>
                </a>
            </div>
        </section>
    <% } %>

    <section class="card">
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.75rem; margin-bottom:1rem;">
            <h2 style="font-size:1.25rem;">Status Pesanan &amp; Validasi Pembayaran</h2>
            <a href="<%= ctx %>/orders" class="btn btn-sm btn-outline">Buat Pesanan Baru</a>
        </div>
        <% if (orders == null || orders.isEmpty()) { %>
            <div class="empty-state">
                <h3>Belum Ada Pesanan Paket</h3>
                <p>Kamu belum mendaftar paket layanan apa pun. Mulai dari Rp20.000 untuk Proofreading atau Kelas Reguler.</p>
                <a href="<%= ctx %>/orders" class="btn btn-primary btn-sm">Pilih Paket Sekarang</a>
            </div>
        <% } else { %>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Invoice</th>
                            <th>Paket yang Dipilih</th>
                            <th>Total</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (Order o : orders) { %>
                        <tr>
                            <td><code><%= o.getOrderId() %></code></td>
                            <td>
                                <div style="display:flex; gap:0.35rem; flex-wrap:wrap;">
                                <% if (!o.getItems().isEmpty()) {
                                       for (OrderItem it : o.getItems()) { %>
                                    <span class="badge badge-blue"><%= CurrencyUtil.escapeHtml(it.getPackageLabel()) %></span>
                                <%   }
                                   } else { %>
                                    <strong><%= o.getPackageCode() %></strong>
                                <% } %>
                                </div>
                            </td>
                            <td><strong><%= CurrencyUtil.formatIDR(o.getTotalAmount()) %></strong></td>
                            <td>
                                <span class="badge <%= "ACTIVE".equals(o.getOrderStatus()) ? "badge-green" : ("CANCELLED".equals(o.getOrderStatus()) ? "badge-red" : "badge-yellow") %>">
                                    <%= o.getOrderStatus() %>
                                </span>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </section>
</div>

<%@ include file="partials/footer.jspf" %>
