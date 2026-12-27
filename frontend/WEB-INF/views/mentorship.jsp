<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    boolean unlocked = Boolean.TRUE.equals(request.getAttribute("lmsUnlocked"));
    List<MentorshipProgram> programs = (List<MentorshipProgram>) request.getAttribute("programs");
    boolean canManageSessions = "MENTOR".equals(navUser.getRoleName()) || "ADMIN".equals(navUser.getRoleName());
%>

<div class="container">
    <span class="badge badge-teal">GAGASIN LMS &bull; 3x PERTEMUAN @1 JAM &bull; TIMELINE SUBMISSION</span>
    <h2 style="color:var(--navy-poster); margin:0.4rem 0 1.25rem;">Kelas Mentoring &amp; Timeline Pengerjaan</h2>

    <% if (!unlocked) { %>
        <div class="lms-lock-card reveal">
            <span class="badge badge-yellow">AKSES LMS TERKUNCI</span>
            <h2 style="color:var(--navy-poster); margin:0.75rem 0 0.45rem;">Kelas Mentoring Belum Terbuka</h2>
            <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                Jadwal pertemuan 1-on-1, timeline submission, dan kelas Reguler Batch aktif otomatis setelah pembayaranmu divalidasi Admin.
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Pilih Paket &amp; Upload Foto Bukti Bayar →</a>
        </div>
    <% } else if (programs == null || programs.isEmpty()) { %>
        <div class="card reveal">
            <h3 style="color:var(--navy-poster);">Belum Ada Jadwal Kelas Mentoring</h3>
            <p style="color:var(--text-muted); margin:0.5rem 0 1rem;">
                Program Mentoring terbentuk otomatis untuk pesanan <strong>Kelas Reguler</strong> atau <strong>Kelas One on One (Individu/Tim)</strong> yang tervalidasi Admin.
            </p>
            <a href="<%= ctx %>/orders?pkgs=ONE_ON_ONE" class="btn btn-teal">Daftar Kelas Mentoring →</a>
        </div>
    <% } else {
           for (MentorshipProgram prog : programs) {
               int pct = prog.getCompletionPercentage(); %>
        <div class="card reveal" style="margin-bottom:1.5rem;">
            <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:0.75rem;">
                <div>
                    <span class="badge badge-blue"><%= prog.getProgramType() %></span>
                    <span class="badge badge-green">Sesi Aktif: <%= prog.getActiveSessionCount() %> / <%= prog.getMaxSessions() %></span>
                    <h3 style="color:var(--navy-poster); margin-top:0.45rem;">
                        Peserta: <%= CurrencyUtil.escapeHtml(prog.getStudentName()) %>
                    </h3>
                    <small style="color:var(--text-muted);">Mentor: <strong><%= CurrencyUtil.escapeHtml(prog.getMentorName()) %></strong></small>
                </div>
                <div style="display:flex; align-items:center; gap:0.75rem;">
                    <a href="<%= ctx %>/chat" class="btn btn-sm btn-teal">Buka Room Chat Mentor</a>
                    <strong style="font-size:1.25rem; color:var(--teal-poster);"><%= pct %>% Selesai</strong>
                </div>
            </div>

            <div class="progress-track">
                <div class="progress-fill" style="width:<%= pct %>%;"></div>
            </div>

            <div class="grid-2" style="margin-top:1rem;">
                <div style="background:var(--bg-cream); padding:1rem; border-radius:14px; border:1.5px solid var(--border-card);">
                    <h4 style="color:var(--navy-poster); margin-bottom:0.65rem;">Jadwal Pertemuan (@ 1 Jam)</h4>
                    <% if (prog.getSessions().isEmpty()) { %>
                        <p style="font-size:0.86rem; color:var(--text-muted);">Belum ada sesi dijadwalkan.</p>
                    <% } else {
                           for (MentorshipSession ses : prog.getSessions()) { %>
                        <div style="padding:0.65rem; background:#fff; border-radius:10px; border:1.5px solid var(--border-card); margin-bottom:0.6rem;">
                            <div style="display:flex; justify-content:space-between; gap:0.4rem;">
                                <strong>Sesi #<%= ses.getSessionNumber() %>: <%= CurrencyUtil.escapeHtml(ses.getTopic()) %></strong>
                                <span class="badge badge-blue"><%= ses.getStatus() %></span>
                            </div>
                            <small style="color:var(--text-muted);">
                                <%= CurrencyUtil.escapeHtml(ses.getScheduledAt()) %> (60 menit) •
                                <a href="<%= CurrencyUtil.escapeHtml(ses.getMeetingLink()) %>" target="_blank">Link Meeting ↗</a>
                            </small>
                            <% if (canManageSessions) { %>
                            <form method="post" action="<%= ctx %>/mentorship" style="display:flex; gap:0.4rem; margin-top:0.5rem;">
                                <input type="hidden" name="sessionId" value="<%= ses.getSessionId() %>">
                                <button type="submit" name="action" value="update_session" onclick="this.form.status.value='SELESAI'" class="btn btn-sm btn-teal">Selesai</button>
                                <button type="submit" name="action" value="update_session" onclick="this.form.status.value='DIBATALKAN'" class="btn btn-sm btn-outline">Batalkan</button>
                                <button type="submit" name="action" value="delete_session" class="btn btn-sm btn-danger" onclick="return confirm('Hapus sesi ini?')">Hapus</button>
                                <input type="hidden" name="status" value="SELESAI">
                            </form>
                            <% } %>
                        </div>
                    <%   }
                       } %>

                    <% if (canManageSessions) { %>
                    <form method="post" action="<%= ctx %>/mentorship" style="margin-top:0.8rem;">
                        <input type="hidden" name="action" value="schedule_session">
                        <input type="hidden" name="programId" value="<%= prog.getProgramId() %>">
                        <div class="form-group"><input type="text" name="topic" class="form-control" placeholder="Topik sesi (misal: Bedah Gagasan)" required></div>
                        <div class="grid-2" style="gap:0.5rem;">
                            <input type="text" name="scheduledAt" class="form-control" placeholder="2026-05-20 19:00 WIB" required>
                            <input type="text" name="meetingLink" class="form-control" placeholder="https://meet.google.com/..." required>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm" style="margin-top:0.5rem;">+ Jadwalkan Sesi (Maks <%= prog.getMaxSessions() %>x)</button>
                    </form>
                    <% } %>
                </div>

                <div style="background:var(--bg-cream); padding:1rem; border-radius:14px; border:1.5px solid var(--border-card);">
                    <h4 style="color:var(--navy-poster); margin-bottom:0.65rem;">Timeline Pengerjaan Hingga Submission</h4>
                    <% if (prog.getMilestones().isEmpty()) { %>
                        <p style="font-size:0.86rem; color:var(--text-muted);">Belum ada milestone timeline.</p>
                    <% } else {
                           for (TimelineMilestone ms : prog.getMilestones()) { %>
                        <div style="display:flex; justify-content:space-between; align-items:center; gap:0.5rem; padding:0.55rem 0.7rem; background:#fff; border-radius:10px; border:1.5px solid var(--border-card); margin-bottom:0.5rem;">
                            <div>
                                <span style="<%= ms.isCompleted() ? "text-decoration:line-through; color:var(--success);" : "font-weight:700;" %>">
                                    <%= CurrencyUtil.escapeHtml(ms.getStepName()) %>
                                </span>
                                <br><small style="color:var(--text-muted);">Target: <%= ms.getTargetDate() %></small>
                            </div>
                            <div style="display:flex; gap:0.35rem;">
                                <form method="post" action="<%= ctx %>/mentorship">
                                    <input type="hidden" name="action" value="toggle_milestone">
                                    <input type="hidden" name="milestoneId" value="<%= ms.getMilestoneId() %>">
                                    <input type="hidden" name="completed" value="<%= !ms.isCompleted() %>">
                                    <button type="submit" class="btn btn-sm <%= ms.isCompleted() ? "btn-teal" : "btn-outline" %>">
                                        <%= ms.isCompleted() ? "✔ Selesai" : "Tandai" %>
                                    </button>
                                </form>
                                <form method="post" action="<%= ctx %>/mentorship">
                                    <input type="hidden" name="action" value="delete_milestone">
                                    <input type="hidden" name="milestoneId" value="<%= ms.getMilestoneId() %>">
                                    <button type="submit" class="btn btn-sm btn-danger">×</button>
                                </form>
                            </div>
                        </div>
                    <%   }
                       } %>

                    <form method="post" action="<%= ctx %>/mentorship" style="margin-top:0.8rem; display:flex; gap:0.45rem; flex-wrap:wrap;">
                        <input type="hidden" name="action" value="add_milestone">
                        <input type="hidden" name="programId" value="<%= prog.getProgramId() %>">
                        <input type="text" name="stepName" class="form-control" style="flex:2; min-width:150px;" placeholder="Tambah langkah timeline..." required>
                        <input type="date" name="targetDate" class="form-control" style="flex:1; min-width:130px;" required>
                        <button type="submit" class="btn btn-teal btn-sm">+ Tambah</button>
                    </form>
                </div>
            </div>
        </div>
    <%   }
       } %>
</div>

<%@ include file="partials/footer.jspf" %>
