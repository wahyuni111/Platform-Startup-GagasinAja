<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    Mentor mentor = (Mentor) navUser;
    List<EssaySubmission> submissions = (List<EssaySubmission>) request.getAttribute("submissions");
    List<MentorshipProgram> programs = (List<MentorshipProgram>) request.getAttribute("programs");
    List<ChatRoom> chatRooms = (List<ChatRoom>) request.getAttribute("chatRooms");
    Map<String, Object> metrics = (Map<String, Object>) request.getAttribute("metrics");
%>

<div class="container">
    <section class="workspace-banner workspace-banner-teal dark-surface">
        <div>
            <span class="footer-slogan">MENTOR GAGASIN LMS</span>
            <h1>Selamat Bertugas, <%= CurrencyUtil.escapeHtml(mentor.getFullName()) %></h1>
            <p>Bidang keahlian: <%= CurrencyUtil.escapeHtml(mentor.getExpertiseCsv()) %></p>
        </div>
        <div style="display:flex; gap:0.65rem; flex-wrap:wrap;">
            <a href="<%= ctx %>/submissions" class="btn btn-yellow">Buka Antrean Review</a>
            <a href="<%= ctx %>/chat" class="btn btn-navy">Room Chat Bimbingan</a>
        </div>
    </section>

    <section class="metric-strip" aria-label="Ringkasan Tugas Mentor">
        <div class="metric-tile">
            <span class="metric-label">Antrean Draf &amp; Proofreading</span>
            <div class="metric-value" style="color:var(--cobalt);"><%= metrics.get("queueCount") %></div>
            <a href="<%= ctx %>/submissions" class="btn btn-outline btn-sm" style="align-self:flex-start;">Buka Ruang Review</a>
        </div>
        <div class="metric-tile">
            <span class="metric-label">Program Mentoring Aktif</span>
            <div class="metric-value" style="color:var(--teal-hover);"><%= metrics.get("programCount") %></div>
            <a href="<%= ctx %>/mentorship" class="btn btn-outline btn-sm" style="align-self:flex-start;">Kelola Sesi &amp; Timeline</a>
        </div>
        <div class="metric-tile">
            <span class="metric-label">Room Chat Bimbingan</span>
            <div class="metric-value"><%= metrics.get("roomCount") %></div>
            <a href="<%= ctx %>/chat" class="btn btn-outline btn-sm" style="align-self:flex-start;">Buka Room Chat</a>
        </div>
    </section>

    <section class="card">
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.75rem; margin-bottom:1rem;">
            <h2 style="font-size:1.25rem;">Antrean Naskah Peserta Terbaru</h2>
            <a href="<%= ctx %>/submissions" class="btn btn-sm btn-primary">Lihat Semua Naskah</a>
        </div>

        <% if (submissions == null || submissions.isEmpty()) { %>
            <div class="empty-state">
                <h3>Belum Ada Naskah Masuk</h3>
                <p>Naskah esai dari peserta yang ditugaskan kepadamu akan muncul di daftar ini.</p>
            </div>
        <% } else { %>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Judul Naskah</th>
                            <th>Peserta</th>
                            <th>Jenis Layanan</th>
                            <th>Status</th>
                            <th>Aksi</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (EssaySubmission s : submissions) { %>
                        <tr>
                            <td>
                                <strong><%= CurrencyUtil.escapeHtml(s.getTitle()) %></strong>
                                <div style="font-size:0.8rem; color:var(--text-muted);"><%= s.getPageCount() %> halaman</div>
                            </td>
                            <td><%= CurrencyUtil.escapeHtml(s.getStudentName()) %></td>
                            <td><span class="badge badge-teal"><%= s.getSubmissionType() %></span></td>
                            <td><span class="badge badge-blue"><%= s.getStatus() %></span></td>
                            <td><a href="<%= ctx %>/submissions" class="btn btn-sm btn-primary">Review Naskah</a></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </section>
</div>

<%@ include file="partials/footer.jspf" %>
