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
    <div class="card reveal" style="background:linear-gradient(135deg, var(--blue-poster), var(--navy-poster)); color:#fff; margin-bottom:1.5rem; border-color:var(--yellow-poster);">
        <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:1rem; align-items:center;">
            <div>
                <span class="badge" style="background:var(--yellow-poster); color:var(--navy-poster);">
                    GAGASIN LMS • <%= student.getEducationLevel() %>
                </span>
                <h2 style="margin:0.5rem 0 0.25rem;">Halo, <%= CurrencyUtil.escapeHtml(student.getFullName()) %>!</h2>
                <p style="color:#dbeafe;">
                    <%= CurrencyUtil.escapeHtml(student.getInstitution()) %> • Status LMS:
                    <strong><%= unlocked ? "AKTIF (Tervalidasi Admin)" : "TERKUNCI (Belum Tervalidasi)" %></strong>
                </p>
            </div>
            <div style="display:flex; gap:0.6rem; flex-wrap:wrap;">
                <a href="<%= ctx %>/orders" class="btn btn-yellow">Pesan / Cek Pembayaran</a>
                <% if (unlocked) { %>
                    <a href="<%= ctx %>/chat" class="btn btn-teal">Buka Chat Mentor (<%= chatRooms != null ? chatRooms.size() : 0 %>)</a>
                <% } %>
            </div>
        </div>
    </div>

    <% if (!unlocked) { %>
        <div class="lms-lock-card reveal" style="margin-bottom:1.75rem;">
            <span class="badge badge-yellow">VALIDASI PEMBAYARAN DIPERLUKAN</span>
            <h2 style="color:var(--navy-poster); margin:0.75rem 0 0.45rem;">Ruang Kelas Gagasin LMS Belum Terbuka</h2>
            <p style="color:var(--text-muted); max-width:560px; margin:0 auto 1.25rem;">
                Pilih paket layananmu, unggah <strong>foto bukti transfer</strong>, lalu tunggu Tim Admin melakukan validasi.
                Setelah divalidasi, semua kelas, materi premium, ruang revisi, dan <strong>Room Chat Mentor</strong> otomatis terbuka!
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Pesan Paket &amp; Upload Foto Bukti Bayar →</a>
        </div>
    <% } else { %>
        <div class="poster-banner-wrap" style="text-align:left; margin-bottom:1rem;">
            <span class="badge badge-green">KELAS &amp; RUANG BELAJAR AKTIFMU</span>
            <h3 style="color:var(--navy-poster); margin-top:0.3rem;">Masuk ke Ruang Gagasin LMS</h3>
        </div>
        <div class="grid-4" style="margin-bottom:1.75rem;">
            <a href="<%= ctx %>/resources" class="card card-hover" style="color:inherit;">
                <span class="badge badge-blue">MATERI &amp; TEMPLATE</span>
                <h4 style="margin:0.6rem 0 0.3rem; color:var(--navy-poster);">Kelas &amp; Modul Esai</h4>
                <p style="font-size:0.84rem; color:var(--text-muted);">Pemaparan materi terstruktur &amp; template siap unduh.</p>
            </a>
            <a href="<%= ctx %>/submissions" class="card card-hover" style="color:inherit;">
                <span class="badge badge-yellow">PROOFREADING &amp; TUGAS</span>
                <h4 style="margin:0.6rem 0 0.3rem; color:var(--navy-poster);">Ruang Esai (<%= metrics.get("submissionCount") %>)</h4>
                <p style="font-size:0.84rem; color:var(--text-muted);">Unggah draf, lihat skor mentor, &amp; kirim revisi.</p>
            </a>
            <a href="<%= ctx %>/mentorship" class="card card-hover" style="color:inherit;">
                <span class="badge badge-teal">MENTORING &amp; TIMELINE</span>
                <h4 style="margin:0.6rem 0 0.3rem; color:var(--navy-poster);">Program Kelas (<%= programs != null ? programs.size() : 0 %>)</h4>
                <p style="font-size:0.84rem; color:var(--text-muted);">Jadwal 3x pertemuan @1 jam &amp; timeline submission.</p>
            </a>
            <a href="<%= ctx %>/chat" class="card card-hover" style="color:inherit; border-color:var(--teal-poster);">
                <span class="badge badge-green">KONSULTASI LANGSUNG</span>
                <h4 style="margin:0.6rem 0 0.3rem; color:var(--teal-poster);">Room Chat Mentor (<%= chatRooms != null ? chatRooms.size() : 0 %>)</h4>
                <p style="font-size:0.84rem; color:var(--text-muted);">Chat privat dengan Mentor &amp; forum diskusi kelas LMS.</p>
            </a>
        </div>
    <% } %>

    <div class="card reveal">
        <h3 style="color:var(--navy-poster); margin-bottom:0.85rem;">Status Pesanan &amp; Validasi Pembayaran Saya</h3>
        <% if (orders == null || orders.isEmpty()) { %>
            <p style="color:var(--text-muted);">Kamu belum membuat pesanan paket apa pun.</p>
        <% } else { %>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>Invoice</th><th>Paket yang Dipilih</th><th>Total</th><th>Status</th></tr></thead>
                    <tbody>
                    <% for (Order o : orders) { %>
                        <tr>
                            <td><code><%= o.getOrderId() %></code></td>
                            <td>
                                <% if (!o.getItems().isEmpty()) {
                                       for (OrderItem it : o.getItems()) { %>
                                    <span class="badge badge-blue"><%= CurrencyUtil.escapeHtml(it.getPackageLabel()) %></span>
                                <%   }
                                   } else { %>
                                    <strong><%= o.getPackageCode() %></strong>
                                <% } %>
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
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
