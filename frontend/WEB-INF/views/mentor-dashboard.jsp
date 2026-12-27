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
    <div class="card reveal" style="background:linear-gradient(135deg, var(--teal-poster), #095d56); color:#fff; margin-bottom:1.5rem;">
        <span class="badge" style="background:var(--yellow-poster); color:var(--navy-poster);">DASHBOARD MENTOR GAGASIN LMS</span>
        <h2 style="margin:0.5rem 0 0.25rem;">Selamat Bertugas, <%= CurrencyUtil.escapeHtml(mentor.getFullName()) %>!</h2>
        <p style="opacity:0.9;">Keahlian: <%= CurrencyUtil.escapeHtml(mentor.getExpertiseCsv()) %></p>
    </div>

    <div class="grid-3" style="margin-bottom:1.5rem;">
        <div class="card">
            <small style="color:var(--text-muted);">Antrean Draf &amp; Proofreading</small>
            <h2 style="color:var(--blue-poster);"><%= metrics.get("queueCount") %></h2>
            <a href="<%= ctx %>/submissions" class="btn btn-primary btn-sm" style="margin-top:0.5rem;">Buka Ruang Review</a>
        </div>
        <div class="card">
            <small style="color:var(--text-muted);">Program Mentoring Aktif</small>
            <h2 style="color:var(--teal-poster);"><%= metrics.get("programCount") %></h2>
            <a href="<%= ctx %>/mentorship" class="btn btn-teal btn-sm" style="margin-top:0.5rem;">Kelola Sesi &amp; Timeline</a>
        </div>
        <div class="card">
            <small style="color:var(--text-muted);">Room Chat Bimbingan</small>
            <h2 style="color:#b45309;"><%= metrics.get("roomCount") %></h2>
            <a href="<%= ctx %>/chat" class="btn btn-yellow btn-sm" style="margin-top:0.5rem;">Buka Room Chat LMS</a>
        </div>
    </div>

    <div class="card reveal">
        <h3 style="color:var(--navy-poster); margin-bottom:0.85rem;">Antrean Naskah Terbaru</h3>
        <% if (submissions == null || submissions.isEmpty()) { %>
            <p style="color:var(--text-muted);">Belum ada naskah masuk saat ini.</p>
        <% } else { %>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>Judul Naskah</th><th>Peserta</th><th>Tipe</th><th>Status</th><th>Aksi</th></tr></thead>
                    <tbody>
                    <% for (EssaySubmission s : submissions) { %>
                        <tr>
                            <td><strong><%= CurrencyUtil.escapeHtml(s.getTitle()) %></strong> (<%= s.getPageCount() %> hal)</td>
                            <td><%= CurrencyUtil.escapeHtml(s.getStudentName()) %></td>
                            <td><%= s.getSubmissionType() %></td>
                            <td><span class="badge badge-blue"><%= s.getStatus() %></span></td>
                            <td><a href="<%= ctx %>/submissions" class="btn btn-sm btn-primary">Review Sekarang</a></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
