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
    <div class="page-header">
        <div>
            <h1>Ruang Kerja Esai &amp; Review Mentor</h1>
            <p class="page-lead">Kumpulkan draf naskah, pantau riwayat revisi, dan baca penilaian langsung dari mentor.</p>
        </div>
        <% if (unlocked) { %>
            <a href="<%= ctx %>/chat" class="btn btn-teal btn-sm">Diskusi di Chat Mentor</a>
        <% } %>
    </div>

    <% if (!unlocked) { %>
        <section class="lms-lock-card">
            <span class="badge badge-yellow">Akses LMS Terkunci</span>
            <h2 style="font-size:1.4rem; margin:0.6rem 0 0.45rem;">Selesaikan Pembayaran untuk Mengunggah Esai</h2>
            <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                Ruang unggah naskah, proofreading, dan revisi terbuka otomatis setelah pembayaranmu divalidasi oleh Admin.
            </p>
            <a href="<%= ctx %>/orders" class="btn btn-primary">Unggah Bukti Transfer / Cek Pesanan</a>
        </section>
    <% } else { %>
        <% if ("STUDENT".equals(navUser.getRoleName())) { %>
        <section class="card card-elevated" style="margin-bottom:1.75rem;">
            <h2 style="font-size:1.2rem; margin-bottom:1rem;">Unggah Draf Baru atau Tugas Praktik</h2>
            <form method="post" action="<%= ctx %>/submissions" class="grid-2" style="gap:0.95rem;">
                <input type="hidden" name="action" value="create">
                <div class="form-group" style="margin-bottom:0;">
                    <label for="subTitle">Judul Esai</label>
                    <input id="subTitle" type="text" name="title" class="form-control" placeholder="Judul karya esai kamu" required>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label for="subUrl">Tautan Draf (Google Docs / PDF)</label>
                    <input id="subUrl" type="url" name="draftUrl" class="form-control" placeholder="https://docs.google.com/..." required>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label for="subPages">Jumlah Halaman</label>
                    <input id="subPages" type="number" name="pageCount" inputmode="numeric" class="form-control" min="1" value="7" required>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label for="subType">Jenis Pengumpulan</label>
                    <select id="subType" name="submissionType" class="form-control">
                        <option value="PROOFREADING">Layanan Proofreading (1x Revisi)</option>
                        <option value="BATCH_TASK">Tugas Praktik Kelas Reguler</option>
                        <option value="ONE_ON_ONE">Pendampingan One on One (2x Proofreading)</option>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label for="subComp">Target Kompetisi (Opsional)</label>
                    <select id="subComp" name="competitionId" class="form-control">
                        <option value="">Umum / Latihan</option>
                        <% if (competitions != null) { for (Competition c : competitions) { %>
                            <option value="<%= c.getCompetitionId() %>"><%= CurrencyUtil.escapeHtml(c.getTitle()) %></option>
                        <% } } %>
                    </select>
                </div>
                <div style="display:flex; align-items:flex-end;">
                    <button type="submit" class="btn btn-primary" style="width:100%;">Kumpulkan Draf ke Mentor</button>
                </div>
            </form>
        </section>
        <% } %>

        <% if (submissions != null && !submissions.isEmpty()) {
               for (EssaySubmission s : submissions) { %>
            <article class="card" style="margin-bottom:1.25rem;">
                <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:0.85rem; align-items:flex-start;">
                    <div>
                        <div style="display:flex; gap:0.45rem; flex-wrap:wrap; margin-bottom:0.45rem;">
                            <span class="badge badge-teal"><%= s.getSubmissionType() %></span>
                            <span class="badge badge-blue"><%= s.getStatus() %></span>
                            <span class="badge badge-yellow">Sisa Kuota Revisi: <%= s.getRemainingRevisions() %>x</span>
                        </div>
                        <h2 style="font-size:1.22rem;"><%= CurrencyUtil.escapeHtml(s.getTitle()) %></h2>
                        <p style="font-size:0.88rem; color:var(--text-muted); margin-top:0.2rem;">
                            Peserta: <strong style="color:var(--navy);"><%= CurrencyUtil.escapeHtml(s.getStudentName()) %></strong> &middot; <%= s.getPageCount() %> halaman &middot;
                            <a href="<%= CurrencyUtil.escapeHtml(s.getDraftUrl()) %>" target="_blank" rel="noopener noreferrer"><strong>Buka Draf Saat Ini</strong></a>
                        </p>
                    </div>
                    <div style="display:flex; gap:0.45rem; flex-wrap:wrap;">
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
                    <div class="surface-subtle" style="margin-top:1rem;">
                        <strong style="font-size:0.88rem; color:var(--navy);">Riwayat Versi Revisi</strong>
                        <ul class="facility-list" style="margin:0.45rem 0 0;">
                            <% for (EssaySubmission.RevisionLog log : s.getRevisions()) { %>
                                <li>
                                    <strong>Versi <%= log.getVersionNumber() %></strong> (<%= log.getUploadedAt() %>):
                                    <a href="<%= CurrencyUtil.escapeHtml(log.getFileUrl()) %>" target="_blank" rel="noopener noreferrer">Lihat File</a>
                                    &middot; <%= CurrencyUtil.escapeHtml(log.getNote()) %>
                                </li>
                            <% } %>
                        </ul>
                    </div>
                <% } %>

                <% if (!s.getReviews().isEmpty()) { %>
                    <div style="margin-top:1rem; background:var(--teal-tint); padding:1rem; border-radius:var(--radius-md); border-left:3px solid var(--teal);">
                        <strong style="font-size:0.9rem; color:var(--teal-hover);">Feedback &amp; Penilaian Mentor</strong>
                        <% for (EssayReview rev : s.getReviews()) { %>
                            <div style="margin-top:0.55rem; padding-top:0.55rem; border-top:1px solid rgba(11,122,107,0.18);">
                                <div style="display:flex; gap:0.65rem; align-items:center; flex-wrap:wrap; margin-bottom:0.25rem;">
                                    <span class="badge badge-navy">Skor <%= rev.getScore() %>/100</span>
                                    <strong style="font-size:0.88rem; color:var(--navy);"><%= CurrencyUtil.escapeHtml(rev.getMentorName()) %></strong>
                                </div>
                                <p style="font-size:0.9rem; color:var(--text-body);"><%= CurrencyUtil.escapeHtml(rev.getFeedbackNotes()) %></p>
                                <% if (rev.getReviewedFileUrl() != null && !rev.getReviewedFileUrl().isEmpty()) { %>
                                    <a href="<%= CurrencyUtil.escapeHtml(rev.getReviewedFileUrl()) %>" target="_blank" rel="noopener noreferrer" style="display:inline-block; margin-top:0.35rem; font-size:0.86rem; font-weight:700;">Unduh File Koreksi Mentor</a>
                                <% } %>
                            </div>
                        <% } %>
                    </div>
                <% } %>

                <% if ("STUDENT".equals(navUser.getRoleName())) { %>
                    <form method="post" action="<%= ctx %>/submissions" style="margin-top:1.1rem; padding-top:1rem; border-top:1px solid var(--border-subtle); display:flex; gap:0.55rem; flex-wrap:wrap; align-items:center;">
                        <input type="hidden" name="action" value="revise">
                        <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                        <label for="revUrl-<%= s.getSubmissionId() %>" class="sr-only">Link file hasil revisi</label>
                        <input id="revUrl-<%= s.getSubmissionId() %>" type="url" name="newDraftUrl" class="form-control" style="flex:2 1 200px;" placeholder="Link file hasil revisi..." required>
                        <label for="revNote-<%= s.getSubmissionId() %>" class="sr-only">Catatan perubahan</label>
                        <input id="revNote-<%= s.getSubmissionId() %>" type="text" name="note" class="form-control" style="flex:1.5 1 160px;" placeholder="Catatan perubahan">
                        <label for="revPages-<%= s.getSubmissionId() %>" class="sr-only">Jumlah halaman baru</label>
                        <input id="revPages-<%= s.getSubmissionId() %>" type="number" name="newPageCount" inputmode="numeric" class="form-control" style="width:92px;" placeholder="Hal">
                        <button type="submit" class="btn btn-teal">Kirim Revisi (-1 Kuota)</button>
                    </form>

                    <div id="editSub-<%= s.getSubmissionId() %>" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="editSubTitle-<%= s.getSubmissionId() %>">
                        <div class="modal-box">
                            <div class="modal-header">
                                <h3 id="editSubTitle-<%= s.getSubmissionId() %>">Perbarui Detail Naskah</h3>
                                <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('editSub-<%= s.getSubmissionId() %>')">Tutup</button>
                            </div>
                            <form method="post" action="<%= ctx %>/submissions">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                                <div class="form-group"><label for="esTitle-<%= s.getSubmissionId() %>">Judul</label><input id="esTitle-<%= s.getSubmissionId() %>" type="text" name="title" class="form-control" value="<%= CurrencyUtil.escapeHtml(s.getTitle()) %>" required></div>
                                <div class="form-group"><label for="esUrl-<%= s.getSubmissionId() %>">Tautan Draf</label><input id="esUrl-<%= s.getSubmissionId() %>" type="url" name="draftUrl" class="form-control" value="<%= CurrencyUtil.escapeHtml(s.getDraftUrl()) %>" required></div>
                                <div class="form-group"><label for="esPages-<%= s.getSubmissionId() %>">Jumlah Halaman</label><input id="esPages-<%= s.getSubmissionId() %>" type="number" name="pageCount" inputmode="numeric" class="form-control" value="<%= s.getPageCount() %>" required></div>
                                <div class="modal-actions">
                                    <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editSub-<%= s.getSubmissionId() %>')">Batal</button>
                                    <button type="submit" class="btn btn-primary btn-sm">Simpan Perubahan</button>
                                </div>
                            </form>
                        </div>
                    </div>
                <% } %>

                <% if (isMentorOrAdmin) { %>
                    <form method="post" action="<%= ctx %>/submissions" style="margin-top:1.1rem; padding-top:1rem; border-top:1px solid var(--border-subtle);">
                        <input type="hidden" name="action" value="review">
                        <input type="hidden" name="submissionId" value="<%= s.getSubmissionId() %>">
                        <strong style="font-size:0.9rem; color:var(--navy); display:block; margin-bottom:0.65rem;">Berikan Review &amp; Penilaian Mentor</strong>
                        <div class="grid-3" style="gap:0.65rem;">
                            <div>
                                <label for="revScore-<%= s.getSubmissionId() %>" class="sr-only">Skor (0 sampai 100)</label>
                                <input id="revScore-<%= s.getSubmissionId() %>" type="number" name="score" inputmode="numeric" class="form-control" min="0" max="100" placeholder="Skor (0-100)" required>
                            </div>
                            <div>
                                <label for="revFile-<%= s.getSubmissionId() %>" class="sr-only">Link file koreksi</label>
                                <input id="revFile-<%= s.getSubmissionId() %>" type="url" name="reviewedFileUrl" class="form-control" placeholder="Link file koreksi (opsional)">
                            </div>
                            <div>
                                <label for="revStatus-<%= s.getSubmissionId() %>" class="sr-only">Status berikutnya</label>
                                <select id="revStatus-<%= s.getSubmissionId() %>" name="nextStatus" class="form-control">
                                    <option value="PERLU_REVISI">Perlu Revisi Peserta</option>
                                    <option value="SELESAI">Selesai / Siap Submit</option>
                                </select>
                            </div>
                        </div>
                        <div style="display:flex; gap:0.65rem; margin-top:0.65rem; flex-wrap:wrap;">
                            <label for="revNotes-<%= s.getSubmissionId() %>" class="sr-only">Catatan masukan mentor</label>
                            <input id="revNotes-<%= s.getSubmissionId() %>" type="text" name="feedbackNotes" class="form-control" style="flex:1 1 260px;" placeholder="Tulis masukan substantif, struktur kalimat, dan catatan EYD..." required>
                            <button type="submit" class="btn btn-primary">Kirim Review</button>
                        </div>
                    </form>
                <% } %>
            </article>
        <%   }
           } else { %>
            <section class="empty-state">
                <h3>Belum Ada Draf Esai</h3>
                <p>Unggah tautan draf pertamamu menggunakan formulir di atas agar mentor dapat mulai memberikan review.</p>
            </section>
        <% } %>
    <% } %>
</div>

<%@ include file="partials/footer.jspf" %>
