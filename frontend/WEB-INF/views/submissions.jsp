<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    boolean unlocked = Boolean.TRUE.equals(request.getAttribute("lmsUnlocked"));
    List<EssaySubmission> submissions = (List<EssaySubmission>) request.getAttribute("submissions");
    List<Competition> competitions = (List<Competition>) request.getAttribute("competitions");
    boolean isMentorOrAdmin = "MENTOR".equals(navUser.getRoleName()) || "ADMIN".equals(navUser.getRoleName());
%>

<div class="container">
    <span class="badge badge-blue">GAGASIN LMS &bull; RUANG ESAI, PROOFREADING &amp; REVISI SYNCHRONIZED</span>
    <h2 style="color:var(--navy-poster); margin:0.4rem 0 1.25rem;">Ruang Kerja Esai &amp; Review Mentor</h2>

    <% if (!unlocked) { %>
        <div class="lms-lock-card reveal">
            <span class="badge badge-yellow">AKSES LMS TERKUNCI</span>
            <h2 style="color:var(--navy-poster); margin:0.75rem 0 0.45rem;">Selesaikan Pembayaran untuk Mengunggah Esai</h2>
            <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                Ruang unggah naskah, proofreading, dan revisi terbuka otomatis setelah pembayaranmu divalidasi oleh Admin.
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Upload Foto Bukti Transfer / Cek Order →</a>
        </div>
    <% } else { %>
        <% if ("STUDENT".equals(navUser.getRoleName())) { %>
        <div class="card reveal" style="margin-bottom:1.5rem;">
            <h3 style="color:var(--navy-poster); margin-bottom:0.8rem;">Unggah Draf Baru / Tugas Praktik</h3>
            <form method="post" action="<%= ctx %>/submissions" class="grid-2" style="gap:0.9rem;">
                <input type="hidden" name="action" value="create">
                <div class="form-group">
                    <label>Judul Esai</label>
                    <input type="text" name="title" class="form-control" placeholder="Judul karya esai kamu" required>
                </div>
                <div class="form-group">
                    <label>Tautan Draf (Google Docs / PDF)</label>
                    <input type="text" name="draftUrl" class="form-control" placeholder="https://docs.google.com/..." required>
                </div>
                <div class="form-group">
                    <label>Jumlah Halaman</label>
                    <input type="number" name="pageCount" class="form-control" min="1" value="7" required>
                </div>
                <div class="form-group">
                    <label>Jenis Pengumpulan</label>
                    <select name="submissionType" class="form-control">
                        <option value="PROOFREADING">Layanan Proofreading (1x Revisi)</option>
                        <option value="BATCH_TASK">Tugas Praktik Kelas Reguler</option>
                        <option value="ONE_ON_ONE">Pendampingan One on One (2x Proofreading)</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Target Kompetisi (Opsional)</label>
                    <select name="competitionId" class="form-control">
                        <option value="">-- Umum / Latihan --</option>
                        <% if (competitions != null) { for (Competition c : competitions) { %>
                            <option value="<%= c.getCompetitionId() %>"><%= CurrencyUtil.escapeHtml(c.getTitle()) %></option>
                        <% } } %>
                    </select>
                </div>
                <div style="display:flex; align-items:end; padding-bottom:1rem;">
                    <button type="submit" class="btn btn-primary" style="width:100%;">Kumpulkan Draf ke Mentor</button>
                </div>
            </form>
        </div>
        <% } %>

        <% if (submissions != null && !submissions.isEmpty()) {
               for (EssaySubmission s : submissions) { %>
            <div class="card reveal" style="margin-bottom:1.25rem;">
                <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:0.75rem; align-items:start;">
                    <div>
                        <span class="badge badge-teal"><%= s.getSubmissionType() %></span>
                        <span class="badge badge-blue"><%= s.getStatus() %></span>
                        <span class="badge badge-yellow">Sisa Kuota Revisi: <%= s.getRemainingRevisions() %>x</span>
                        <h3 style="color:var(--navy-poster); margin-top:0.5rem;"><%= CurrencyUtil.escapeHtml(s.getTitle()) %></h3>
                        <small style="color:var(--text-muted);">
                            Peserta: <strong><%= CurrencyUtil.escapeHtml(s.getStudentName()) %></strong> • <%= s.getPageCount() %> halaman •
                            <a href="<%= CurrencyUtil.escapeHtml(s.getDraftUrl()) %>" target="_blank">Buka Draf Saat Ini ↗</a>
                        </small>
                    </div>
                    <div style="display:flex; gap:0.45rem;">
                        <a href="<%= ctx %>/chat" class="btn btn-sm btn-teal">Chat Mentor</a>
                        <% if ("STUDENT".equals(navUser.getRoleName())) { %>
                            <button type="button" class="btn btn-sm btn-outline" onclick="openModal('editSub-<%= s.getSubmissionId() %>')">Edit</button>
                        <% } %>
                        <form method="post" action="<%= ctx %>/submissions" onsubmit="return confirm('Hapus draf ini beserta seluruh review mentor di dalamnya?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Hapus</button>
                        </form>
                    </div>
                </div>

                <% if (!s.getRevisions().isEmpty()) { %>
                    <div style="margin-top:0.85rem; background:var(--blue-tint); padding:0.8rem; border-radius:12px;">
                        <strong style="font-size:0.85rem;">Riwayat Versi Revisi:</strong>
                        <ul class="facility-list" style="margin:0.35rem 0 0;">
                            <% for (EssaySubmission.RevisionLog log : s.getRevisions()) { %>
                                <li>Versi <%= log.getVersionNumber() %> (<%= log.getUploadedAt() %>) —
                                    <a href="<%= CurrencyUtil.escapeHtml(log.getFileUrl()) %>" target="_blank">Lihat File</a>
                                    • <%= CurrencyUtil.escapeHtml(log.getNote()) %>
                                </li>
                            <% } %>
                        </ul>
                    </div>
                <% } %>

                <% if (!s.getReviews().isEmpty()) { %>
                    <div style="margin-top:0.85rem; background:var(--teal-soft); padding:0.85rem; border-radius:12px;">
                        <strong style="font-size:0.86rem; color:var(--teal-poster);">Feedback &amp; Penilaian Mentor:</strong>
                        <% for (EssayReview rev : s.getReviews()) { %>
                            <div style="margin-top:0.45rem; padding-top:0.45rem; border-top:1px solid rgba(13,148,136,0.2);">
                                <strong>Skor: <%= rev.getScore() %>/100</strong> oleh <%= CurrencyUtil.escapeHtml(rev.getMentorName()) %>
                                <p style="font-size:0.88rem;"><%= CurrencyUtil.escapeHtml(rev.getFeedbackNotes()) %></p>
                                <% if (rev.getReviewedFileUrl() != null && !rev.getReviewedFileUrl().isEmpty()) { %>
                                    <a href="<%= CurrencyUtil.escapeHtml(rev.getReviewedFileUrl()) %>" target="_blank" style="font-size:0.84rem;">Unduh File Koreksi Mentor ↗</a>
                                <% } %>
                            </div>
                        <% } %>
                    </div>
                <% } %>

                <% if ("STUDENT".equals(navUser.getRoleName())) { %>
                    <form method="post" action="<%= ctx %>/submissions" style="margin-top:1rem; display:flex; gap:0.5rem; flex-wrap:wrap; align-items:center;">
                        <input type="hidden" name="action" value="revise">
                        <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                        <input type="text" name="newDraftUrl" class="form-control" style="flex:2; min-width:200px;" placeholder="Link file hasil revisi..." required>
                        <input type="text" name="note" class="form-control" style="flex:1.5; min-width:160px;" placeholder="Catatan perubahan">
                        <input type="number" name="newPageCount" class="form-control" style="width:95px;" placeholder="Hal">
                        <button type="submit" class="btn btn-sm btn-teal">Kirim Revisi (-1 Kuota)</button>
                    </form>

                    <div id="editSub-<%= s.getSubmissionId() %>" class="modal-backdrop">
                        <div class="modal-box">
                            <h3 style="margin-bottom:0.8rem;">Update Detail Naskah</h3>
                            <form method="post" action="<%= ctx %>/submissions">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                                <div class="form-group"><label>Judul</label><input type="text" name="title" class="form-control" value="<%= CurrencyUtil.escapeHtml(s.getTitle()) %>" required></div>
                                <div class="form-group"><label>Tautan Draf</label><input type="text" name="draftUrl" class="form-control" value="<%= CurrencyUtil.escapeHtml(s.getDraftUrl()) %>" required></div>
                                <div class="form-group"><label>Jumlah Halaman</label><input type="number" name="pageCount" class="form-control" value="<%= s.getPageCount() %>" required></div>
                                <div style="display:flex; gap:0.5rem; justify-content:end;">
                                    <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editSub-<%= s.getSubmissionId() %>')">Batal</button>
                                    <button type="submit" class="btn btn-primary btn-sm">Simpan Update</button>
                                </div>
                            </form>
                        </div>
                    </div>
                <% } %>

                <% if (isMentorOrAdmin) { %>
                    <form method="post" action="<%= ctx %>/submissions" style="margin-top:1rem; padding-top:1rem; border-top:1px dashed var(--border-card);">
                        <input type="hidden" name="action" value="review">
                        <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                        <strong style="font-size:0.86rem; display:block; margin-bottom:0.5rem;">Berikan Review &amp; Penilaian Mentor:</strong>
                        <div class="grid-3" style="gap:0.65rem;">
                            <input type="number" name="score" class="form-control" min="0" max="100" placeholder="Skor (0-100)" required>
                            <input type="text" name="reviewedFileUrl" class="form-control" placeholder="Link file koreksi (opsional)">
                            <select name="nextStatus" class="form-control">
                                <option value="PERLU_REVISI">Perlu Revisi Peserta</option>
                                <option value="SELESAI">Selesai / Siap Submit</option>
                            </select>
                        </div>
                        <div style="display:flex; gap:0.65rem; margin-top:0.65rem;">
                            <input type="text" name="feedbackNotes" class="form-control" placeholder="Tulis masukan substantif, struktur kalimat, & catatan EYD..." required>
                            <button type="submit" class="btn btn-primary btn-sm">Kirim Review</button>
                        </div>
                    </form>
                <% } %>
            </div>
        <%   }
           } else { %>
            <div class="card"><p style="color:var(--text-muted);">Belum ada draf esai yang dikumpulkan.</p></div>
        <% } %>
    <% } %>
</div>

<%@ include file="partials/footer.jspf" %>
