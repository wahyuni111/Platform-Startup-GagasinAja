<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    List<Competition> competitions = (List<Competition>) request.getAttribute("competitions");
    String q = request.getAttribute("q") != null ? (String) request.getAttribute("q") : "";
    String level = request.getAttribute("level") != null ? (String) request.getAttribute("level") : "ALL";
    boolean freeOnly = Boolean.TRUE.equals(request.getAttribute("freeOnly"));
    boolean hasFilter = !q.trim().isEmpty() || !"ALL".equals(level) || freeOnly;
    Student studentUser = (navUser instanceof Student) ? (Student) navUser : null;
    boolean isAdmin = navUser != null && "ADMIN".equals(navUser.getRoleName());
%>

<div class="container">
    <div class="page-header">
        <div>
            <h1>Pusat Informasi Lomba Esai</h1>
            <p class="page-lead">Cari kompetisi ilmiah nasional dan internasional sesuai jenjang dan anggaranmu.</p>
        </div>
        <% if (isAdmin) { %>
            <button type="button" class="btn btn-primary" onclick="openModal('modalAddComp')">Tambah Lomba Baru</button>
        <% } %>
    </div>

    <form method="get" action="<%= ctx %>/competitions" class="card" style="margin-bottom:1.75rem; display:flex; gap:1rem; flex-wrap:wrap; align-items:flex-end;">
        <div style="flex:2 1 220px;">
            <label for="compSearchQ" style="display:block; font-size:0.86rem; font-weight:700; color:var(--navy); margin-bottom:0.35rem;">Kata Kunci</label>
            <input type="search" id="compSearchQ" name="q" class="form-control" value="<%= CurrencyUtil.escapeHtml(q) %>" placeholder="Judul, tema, atau penyelenggara...">
        </div>
        <div style="flex:1 1 180px;">
            <label for="compSearchLevel" style="display:block; font-size:0.86rem; font-weight:700; color:var(--navy); margin-bottom:0.35rem;">Jenjang Peserta</label>
            <select id="compSearchLevel" name="level" class="form-control">
                <option value="ALL" <%= "ALL".equals(level) ? "selected" : "" %>>Semua Jenjang</option>
                <option value="PELAJAR" <%= "PELAJAR".equals(level) ? "selected" : "" %>>Pelajar (SMA/SMK/MA)</option>
                <option value="MAHASISWA" <%= "MAHASISWA".equals(level) ? "selected" : "" %>>Mahasiswa</option>
            </select>
        </div>
        <div style="display:flex; align-items:center; gap:0.5rem; min-height:44px;">
            <input type="checkbox" id="freeOnly" name="freeOnly" value="true" <%= freeOnly ? "checked" : "" %> style="width:18px; height:18px; accent-color:var(--cobalt);">
            <label for="freeOnly" style="font-size:0.9rem; font-weight:700; color:var(--navy);">Gratis saja</label>
        </div>
        <div style="display:flex; gap:0.5rem; flex-wrap:wrap;">
            <button type="submit" class="btn btn-primary">Terapkan Filter</button>
            <% if (hasFilter) { %>
                <a href="<%= ctx %>/competitions" class="btn btn-outline">Reset</a>
            <% } %>
        </div>
    </form>

    <% if (competitions != null && !competitions.isEmpty()) { %>
    <div class="grid-3">
        <% for (Competition c : competitions) {
               boolean bookmarked = studentUser != null && studentUser.getBookmarkedCompetitionIds().contains(c.getCompetitionId()); %>
            <article class="card card-hover" style="display:flex; flex-direction:column; justify-content:space-between; gap:1rem;">
                <div>
                    <div style="display:flex; gap:0.45rem; flex-wrap:wrap; margin-bottom:0.65rem;">
                        <span class="badge badge-blue"><%= c.getTargetLevel() %></span>
                        <span class="badge badge-teal"><%= c.getScopeLevel() %></span>
                        <% if (c.getFee() <= 0) { %>
                            <span class="badge badge-green">Gratis</span>
                        <% } %>
                    </div>
                    <h2 style="font-size:1.15rem; margin-bottom:0.55rem;"><%= CurrencyUtil.escapeHtml(c.getTitle()) %></h2>
                    <dl style="display:grid; grid-template-columns:auto 1fr; gap:0.25rem 0.65rem; font-size:0.86rem; color:var(--text-muted); margin:0 0 0.75rem;">
                        <dt style="font-weight:700; color:var(--navy);">Penyelenggara</dt>
                        <dd style="margin:0;"><%= CurrencyUtil.escapeHtml(c.getOrganizer()) %></dd>
                        <dt style="font-weight:700; color:var(--navy);">Tema</dt>
                        <dd style="margin:0;"><%= CurrencyUtil.escapeHtml(c.getTheme()) %></dd>
                        <dt style="font-weight:700; color:var(--navy);">Biaya</dt>
                        <dd style="margin:0;"><%= c.getFee() <= 0 ? "Gratis" : CurrencyUtil.formatIDR(c.getFee()) %></dd>
                        <dt style="font-weight:700; color:var(--navy);">Deadline</dt>
                        <dd style="margin:0;"><%= c.getDeadline() %></dd>
                    </dl>
                    <p style="font-size:0.88rem; color:var(--text-body);"><%= CurrencyUtil.escapeHtml(c.getDescription()) %></p>
                </div>

                <div style="display:flex; gap:0.5rem; flex-wrap:wrap; padding-top:0.85rem; border-top:1px solid var(--border-subtle);">
                    <a href="<%= CurrencyUtil.escapeHtml(c.getOfficialUrl()) %>" target="_blank" rel="noopener noreferrer" class="btn btn-sm btn-primary">Link Resmi</a>
                    <% if (studentUser != null) { %>
                    <form method="post" action="<%= ctx %>/competitions">
                        <input type="hidden" name="action" value="bookmark">
                        <input type="hidden" name="competitionId" value="<%= c.getCompetitionId() %>">
                        <button type="submit" class="btn btn-sm <%= bookmarked ? "btn-yellow" : "btn-outline" %>">
                            <%= bookmarked ? "Tersimpan" : "Simpan" %>
                        </button>
                    </form>
                    <% } %>
                    <% if (isAdmin) { %>
                        <button type="button" class="btn btn-sm btn-outline" onclick="openModal('edit-<%= c.getCompetitionId() %>')">Edit</button>
                        <form method="post" action="<%= ctx %>/competitions" onsubmit="return confirm('Hapus kompetisi ini?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="competitionId" value="<%= c.getCompetitionId() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Hapus</button>
                        </form>
                    <% } %>
                </div>
            </article>

            <% if (isAdmin) { %>
            <div id="edit-<%= c.getCompetitionId() %>" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="editCompTitle-<%= c.getCompetitionId() %>">
                <div class="modal-box">
                    <div class="modal-header">
                        <h3 id="editCompTitle-<%= c.getCompetitionId() %>">Perbarui Kompetisi</h3>
                        <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('edit-<%= c.getCompetitionId() %>')" aria-label="Tutup dialog">Tutup</button>
                    </div>
                    <form method="post" action="<%= ctx %>/competitions">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="competitionId" value="<%= c.getCompetitionId() %>">
                        <div class="form-group"><label for="editTitle-<%= c.getCompetitionId() %>">Judul</label><input id="editTitle-<%= c.getCompetitionId() %>" type="text" name="title" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getTitle()) %>" required></div>
                        <div class="form-inline-row">
                            <div class="form-group"><label for="editOrg-<%= c.getCompetitionId() %>">Penyelenggara</label><input id="editOrg-<%= c.getCompetitionId() %>" type="text" name="organizer" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getOrganizer()) %>" required></div>
                            <div class="form-group"><label for="editTheme-<%= c.getCompetitionId() %>">Tema</label><input id="editTheme-<%= c.getCompetitionId() %>" type="text" name="theme" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getTheme()) %>" required></div>
                        </div>
                        <div class="form-inline-row">
                            <div class="form-group"><label for="editTarget-<%= c.getCompetitionId() %>">Target</label>
                                <select id="editTarget-<%= c.getCompetitionId() %>" name="targetLevel" class="form-control">
                                    <option value="MAHASISWA" <%= "MAHASISWA".equals(c.getTargetLevel()) ? "selected" : "" %>>MAHASISWA</option>
                                    <option value="PELAJAR" <%= "PELAJAR".equals(c.getTargetLevel()) ? "selected" : "" %>>PELAJAR</option>
                                    <option value="UMUM" <%= "UMUM".equals(c.getTargetLevel()) ? "selected" : "" %>>UMUM</option>
                                </select>
                            </div>
                            <div class="form-group"><label for="editScope-<%= c.getCompetitionId() %>">Cakupan</label>
                                <select id="editScope-<%= c.getCompetitionId() %>" name="scopeLevel" class="form-control">
                                    <option value="NASIONAL" <%= "NASIONAL".equals(c.getScopeLevel()) ? "selected" : "" %>>NASIONAL</option>
                                    <option value="INTERNASIONAL" <%= "INTERNASIONAL".equals(c.getScopeLevel()) ? "selected" : "" %>>INTERNASIONAL</option>
                                </select>
                            </div>
                        </div>
                        <div class="form-inline-row">
                            <div class="form-group"><label for="editFee-<%= c.getCompetitionId() %>">Biaya (Rp)</label><input id="editFee-<%= c.getCompetitionId() %>" type="number" name="fee" inputmode="numeric" class="form-control" value="<%= Math.round(c.getFee()) %>" required></div>
                            <div class="form-group"><label for="editDeadline-<%= c.getCompetitionId() %>">Deadline</label><input id="editDeadline-<%= c.getCompetitionId() %>" type="date" name="deadline" class="form-control" value="<%= c.getDeadline() %>" required></div>
                        </div>
                        <div class="form-group"><label for="editUrl-<%= c.getCompetitionId() %>">URL Resmi</label><input id="editUrl-<%= c.getCompetitionId() %>" type="url" name="officialUrl" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getOfficialUrl()) %>" required></div>
                        <div class="form-group"><label for="editDesc-<%= c.getCompetitionId() %>">Deskripsi</label><textarea id="editDesc-<%= c.getCompetitionId() %>" name="description" class="form-control" rows="2"><%= CurrencyUtil.escapeHtml(c.getDescription()) %></textarea></div>
                        <div class="modal-actions">
                            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('edit-<%= c.getCompetitionId() %>')">Batal</button>
                            <button type="submit" class="btn btn-primary btn-sm">Simpan Perubahan</button>
                        </div>
                    </form>
                </div>
            </div>
            <% } %>
        <% } %>
    </div>
    <% } else { %>
        <div class="empty-state">
            <h3>Tidak Ada Lomba yang Cocok</h3>
            <p>Coba ubah kata kunci atau reset filter jenjang dan biaya untuk melihat semua kompetisi aktif.</p>
            <a href="<%= ctx %>/competitions" class="btn btn-primary btn-sm">Tampilkan Semua Lomba</a>
        </div>
    <% } %>
</div>

<% if (isAdmin) { %>
<div id="modalAddComp" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="addCompTitle">
    <div class="modal-box">
        <div class="modal-header">
            <h3 id="addCompTitle">Tambah Lomba Baru</h3>
            <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('modalAddComp')" aria-label="Tutup dialog">Tutup</button>
        </div>
        <form method="post" action="<%= ctx %>/competitions">
            <input type="hidden" name="action" value="create">
            <div class="form-group"><label for="addCompName">Judul Lomba</label><input id="addCompName" type="text" name="title" class="form-control" required></div>
            <div class="form-inline-row">
                <div class="form-group"><label for="addCompOrg">Penyelenggara</label><input id="addCompOrg" type="text" name="organizer" class="form-control" required></div>
                <div class="form-group"><label for="addCompTheme">Tema</label><input id="addCompTheme" type="text" name="theme" class="form-control" required></div>
            </div>
            <div class="form-inline-row">
                <div class="form-group"><label for="addCompTarget">Target</label>
                    <select id="addCompTarget" name="targetLevel" class="form-control">
                        <option value="MAHASISWA">MAHASISWA</option>
                        <option value="PELAJAR">PELAJAR</option>
                        <option value="UMUM">UMUM</option>
                    </select>
                </div>
                <div class="form-group"><label for="addCompScope">Cakupan</label>
                    <select id="addCompScope" name="scopeLevel" class="form-control">
                        <option value="NASIONAL">NASIONAL</option>
                        <option value="INTERNASIONAL">INTERNASIONAL</option>
                    </select>
                </div>
            </div>
            <div class="form-inline-row">
                <div class="form-group"><label for="addCompFee">Biaya (0 = Gratis)</label><input id="addCompFee" type="number" name="fee" inputmode="numeric" class="form-control" value="0" required></div>
                <div class="form-group"><label for="addCompDeadline">Deadline</label><input id="addCompDeadline" type="date" name="deadline" class="form-control" required></div>
            </div>
            <div class="form-group"><label for="addCompUrl">URL Resmi</label><input id="addCompUrl" type="url" name="officialUrl" class="form-control" placeholder="https://" required></div>
            <div class="form-group"><label for="addCompDesc">Deskripsi</label><textarea id="addCompDesc" name="description" class="form-control" rows="2"></textarea></div>
            <div class="modal-actions">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('modalAddComp')">Batal</button>
                <button type="submit" class="btn btn-primary btn-sm">Simpan Lomba</button>
            </div>
        </form>
    </div>
</div>
<% } %>

<%@ include file="partials/footer.jspf" %>
