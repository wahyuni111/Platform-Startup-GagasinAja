<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    boolean unlocked = Boolean.TRUE.equals(request.getAttribute("lmsUnlocked"));
    List<MentorshipProgram> programs = (List<MentorshipProgram>) request.getAttribute("programs");
    boolean canManageSessions = "MENTOR".equals(navUser.getRoleName()) || "ADMIN".equals(navUser.getRoleName());
%>

<div class="container">
    <div class="page-header">
        <div>
            <h1>Kelas Mentoring &amp; Timeline Pengerjaan</h1>
            <p class="page-lead">Pantau jadwal sesi pertemuan 1 jam dan checklist tahapan esai hingga submission.</p>
        </div>
        <% if (unlocked) { %>
            <a href="<%= ctx %>/chat" class="btn btn-teal btn-sm">Buka Room Chat Mentor</a>
        <% } %>
    </div>

    <% if (!unlocked) { %>
        <section class="lms-lock-card">
            <span class="badge badge-yellow">Akses LMS Terkunci</span>
            <h2 style="font-size:1.4rem; margin:0.6rem 0 0.45rem;">Kelas Mentoring Belum Terbuka</h2>
            <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                Jadwal pertemuan One on One, timeline submission, dan kelas Reguler aktif otomatis setelah pembayaranmu divalidasi Admin.
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Pilih Paket &amp; Unggah Bukti Transfer</a>
        </section>
    <% } else if (programs == null || programs.isEmpty()) { %>
        <section class="empty-state">
            <h3>Belum Ada Program Mentoring Aktif</h3>
            <p>Program Mentoring terbentuk otomatis untuk pesanan Kelas Reguler atau Kelas One on One (Individu/Tim) yang sudah tervalidasi Admin.</p>
            <a href="<%= ctx %>/orders?pkgs=ONE_ON_ONE" class="btn btn-teal btn-sm">Daftar Kelas Mentoring</a>
        </section>
    <% } else {
           for (MentorshipProgram prog : programs) {
               int pct = prog.getCompletionPercentage(); %>
        <section class="card card-elevated" style="margin-bottom:1.75rem;">
            <div style="display:flex; justify-content:space-between; align-items:flex-start; flex-wrap:wrap; gap:1rem;">
                <div>
                    <div style="display:flex; gap:0.45rem; flex-wrap:wrap; margin-bottom:0.45rem;">
                        <span class="badge badge-blue"><%= prog.getProgramType() %></span>
                        <span class="badge badge-green">Sesi: <%= prog.getActiveSessionCount() %> / <%= prog.getMaxSessions() %></span>
                    </div>
                    <h2 style="font-size:1.3rem;">Peserta: <%= CurrencyUtil.escapeHtml(prog.getStudentName()) %></h2>
                    <p style="font-size:0.88rem; color:var(--text-muted); margin-top:0.15rem;">
                        Mentor pendamping: <strong style="color:var(--navy);"><%= CurrencyUtil.escapeHtml(prog.getMentorName()) %></strong>
                    </p>
                </div>
                <div style="display:flex; align-items:center; gap:0.85rem; flex-wrap:wrap;">
                    <div style="text-align:right;">
                        <span style="font-size:0.78rem; color:var(--text-muted); display:block;">Progres Timeline</span>
                        <strong style="font-family:var(--font-display); font-size:1.35rem; color:var(--teal-hover);"><%= pct %>% Selesai</strong>
                    </div>
                    <a href="<%= ctx %>/chat" class="btn btn-sm btn-teal">Chat Mentor</a>
                </div>
            </div>

            <div class="progress-track" role="progressbar" aria-valuenow="<%= pct %>" aria-valuemin="0" aria-valuemax="100" aria-label="Progres penyelesaian timeline">
                <div class="progress-fill" style="width:<%= pct %>%;"></div>
            </div>

            <div class="grid-2" style="padding-top:0.5rem;">
                <div>
                    <h3 style="font-size:1.05rem; margin-bottom:0.8rem;">Jadwal Pertemuan (60 Menit)</h3>
                    <% if (prog.getSessions().isEmpty()) { %>
                        <div class="surface-subtle" style="font-size:0.88rem; color:var(--text-muted);">
                            Belum ada sesi yang dijadwalkan oleh mentor.
                        </div>
                    <% } else { %>
                        <div style="display:flex; flex-direction:column; gap:0.65rem;">
                        <% for (MentorshipSession ses : prog.getSessions()) { %>
                            <div class="surface-subtle" style="border:1px solid var(--border-subtle);">
                                <div style="display:flex; justify-content:space-between; align-items:flex-start; gap:0.5rem;">
                                    <strong style="color:var(--navy);">Sesi #<%= ses.getSessionNumber() %>: <%= CurrencyUtil.escapeHtml(ses.getTopic()) %></strong>
                                    <span class="badge <%= "SELESAI".equals(ses.getStatus()) ? "badge-green" : ("DIBATALKAN".equals(ses.getStatus()) ? "badge-red" : "badge-blue") %>"><%= ses.getStatus() %></span>
                                </div>
                                <div style="font-size:0.84rem; color:var(--text-muted); margin-top:0.3rem;">
                                    <%= CurrencyUtil.escapeHtml(ses.getScheduledAt()) %> (60 menit) &middot;
                                    <a href="<%= CurrencyUtil.escapeHtml(ses.getMeetingLink()) %>" target="_blank" rel="noopener noreferrer"><strong>Buka Link Meeting</strong></a>
                                </div>
                                <% if (canManageSessions) { %>
                                <form method="post" action="<%= ctx %>/mentorship" style="display:flex; gap:0.4rem; flex-wrap:wrap; margin-top:0.65rem;">
                                    <input type="hidden" name="sessionId" value="<%= ses.getSessionId() %>">
                                    <input type="hidden" name="status" value="SELESAI">
                                    <button type="submit" name="action" value="update_session" onclick="this.form.status.value='SELESAI'" class="btn btn-sm btn-teal">Tandai Selesai</button>
                                    <button type="submit" name="action" value="update_session" onclick="this.form.status.value='DIBATALKAN'" class="btn btn-sm btn-outline">Batalkan</button>
                                    <button type="submit" name="action" value="delete_session" class="btn btn-sm btn-danger" onclick="return confirm('Hapus jadwal sesi ini?')">Hapus</button>
                                </form>
                                <% } %>
                            </div>
                        <% } %>
                        </div>
                    <% } %>

                    <% if (canManageSessions) { %>
                    <form method="post" action="<%= ctx %>/mentorship" style="margin-top:1rem; padding-top:1rem; border-top:1px solid var(--border-subtle);">
                        <input type="hidden" name="action" value="schedule_session">
                        <input type="hidden" name="programId" value="<%= prog.getProgramId() %>">
                        <div class="form-group">
                            <label for="sesTopic-<%= prog.getProgramId() %>">Tambah Jadwal Sesi (Maks <%= prog.getMaxSessions() %>x)</label>
                            <input id="sesTopic-<%= prog.getProgramId() %>" type="text" name="topic" class="form-control" placeholder="Topik sesi, misal: Bedah gagasan utama" required>
                        </div>
                        <div class="form-inline-row" style="margin-bottom:0.75rem;">
                            <div>
                                <label for="sesTime-<%= prog.getProgramId() %>" class="sr-only">Waktu Sesi</label>
                                <input id="sesTime-<%= prog.getProgramId() %>" type="text" name="scheduledAt" class="form-control" placeholder="2026-05-20 19:00 WIB" required>
                            </div>
                            <div>
                                <label for="sesLink-<%= prog.getProgramId() %>" class="sr-only">Link Meeting</label>
                                <input id="sesLink-<%= prog.getProgramId() %>" type="url" name="meetingLink" class="form-control" placeholder="https://meet.google.com/..." required>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm">Jadwalkan Sesi</button>
                    </form>
                    <% } %>
                </div>

                <div>
                    <h3 style="font-size:1.05rem; margin-bottom:0.8rem;">Timeline Pengerjaan Hingga Submission</h3>
                    <% if (prog.getMilestones().isEmpty()) { %>
                        <div class="surface-subtle" style="font-size:0.88rem; color:var(--text-muted);">
                            Belum ada tahapan timeline. Tambahkan target langkah di bawah ini.
                        </div>
                    <% } else { %>
                        <div style="display:flex; flex-direction:column; gap:0.55rem;">
                        <% for (TimelineMilestone ms : prog.getMilestones()) { %>
                            <div class="surface-subtle" style="display:flex; justify-content:space-between; align-items:center; gap:0.65rem; border:1px solid var(--border-subtle);">
                                <div style="min-width:0;">
                                    <div style="<%= ms.isCompleted() ? "text-decoration:line-through; color:var(--success); font-weight:600;" : "font-weight:700; color:var(--navy);" %>">
                                        <%= CurrencyUtil.escapeHtml(ms.getStepName()) %>
                                    </div>
                                    <div style="font-size:0.8rem; color:var(--text-muted);">Target: <%= ms.getTargetDate() %></div>
                                </div>
                                <div style="display:flex; gap:0.35rem; flex-shrink:0;">
                                    <form method="post" action="<%= ctx %>/mentorship">
                                        <input type="hidden" name="action" value="toggle_milestone">
                                        <input type="hidden" name="milestoneId" value="<%= ms.getMilestoneId() %>">
                                        <input type="hidden" name="completed" value="<%= !ms.isCompleted() %>">
                                        <button type="submit" class="btn btn-sm <%= ms.isCompleted() ? "btn-teal" : "btn-outline" %>">
                                            <%= ms.isCompleted() ? "Selesai" : "Tandai" %>
                                        </button>
                                    </form>
                                    <form method="post" action="<%= ctx %>/mentorship">
                                        <input type="hidden" name="action" value="delete_milestone">
                                        <input type="hidden" name="milestoneId" value="<%= ms.getMilestoneId() %>">
                                        <button type="submit" class="btn btn-sm btn-danger" aria-label="Hapus milestone <%= CurrencyUtil.escapeHtml(ms.getStepName()) %>">Hapus</button>
                                    </form>
                                </div>
                            </div>
                        <% } %>
                        </div>
                    <% } %>

                    <form method="post" action="<%= ctx %>/mentorship" style="margin-top:1rem; padding-top:1rem; border-top:1px solid var(--border-subtle); display:flex; gap:0.5rem; flex-wrap:wrap; align-items:flex-end;">
                        <input type="hidden" name="action" value="add_milestone">
                        <input type="hidden" name="programId" value="<%= prog.getProgramId() %>">
                        <div style="flex:2 1 160px;">
                            <label for="msStep-<%= prog.getProgramId() %>" style="display:block; font-size:0.82rem; font-weight:700; color:var(--navy); margin-bottom:0.3rem;">Langkah Baru</label>
                            <input id="msStep-<%= prog.getProgramId() %>" type="text" name="stepName" class="form-control" placeholder="Contoh: Finalisasi daftar pustaka" required>
                        </div>
                        <div style="flex:1 1 140px;">
                            <label for="msDate-<%= prog.getProgramId() %>" style="display:block; font-size:0.82rem; font-weight:700; color:var(--navy); margin-bottom:0.3rem;">Target Tanggal</label>
                            <input id="msDate-<%= prog.getProgramId() %>" type="date" name="targetDate" class="form-control" required>
                        </div>
                        <button type="submit" class="btn btn-teal">Tambah</button>
                    </form>
                </div>
            </div>
        </section>
    <%   }
       } %>
</div>

<%@ include file="partials/footer.jspf" %>
