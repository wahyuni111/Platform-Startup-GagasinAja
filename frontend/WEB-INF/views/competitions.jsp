<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    List<Competition> competitions = (List<Competition>) request.getAttribute("competitions");
    String q = request.getAttribute("q") != null ? (String) request.getAttribute("q") : "";
    String level = request.getAttribute("level") != null ? (String) request.getAttribute("level") : "ALL";
    boolean freeOnly = Boolean.TRUE.equals(request.getAttribute("freeOnly"));
    Student studentUser = (navUser instanceof Student) ? (Student) navUser : null;
    boolean isAdmin = navUser != null && "ADMIN".equals(navUser.getRoleName());
%>

<div class="container">
    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem; margin-bottom:1.25rem;">
        <div>
            <span class="badge badge-gold">COMPETITION HUB</span>
            <h2 style="color:var(--blue-dark); margin-top:0.35rem;">Pusat Informasi Kompetisi Esai</h2>
        </div>
        <% if (isAdmin) { %>
            <button type="button" class="btn btn-primary" onclick="openModal('modalAddComp')">+ Tambah Lomba Baru</button>
        <% } %>
    </div>

    <!-- Form Pencarian & Filter (Method Overloading di CompetitionService) -->
    <form method="get" action="<%= ctx %>/competitions" class="card reveal" style="margin-bottom:1.5rem; display:flex; gap:0.85rem; flex-wrap:wrap; align-items:end;">
        <div style="flex:2; min-width:200px;">
            <label style="font-size:0.82rem; font-weight:700;">Kata Kunci (Judul / Tema / Penyelenggara)</label>
            <input type="text" name="q" class="form-control" value="<%= CurrencyUtil.escapeHtml(q) %>" placeholder="Cari kompetisi...">
        </div>
        <div style="flex:1; min-width:150px;">
            <label style="font-size:0.82rem; font-weight:700;">Jenjang Peserta</label>
            <select name="level" class="form-control">
                <option value="ALL" <%= "ALL".equals(level) ? "selected" : "" %>>Semua Jenjang</option>
                <option value="PELAJAR" <%= "PELAJAR".equals(level) ? "selected" : "" %>>Pelajar (SMA/SMK)</option>
                <option value="MAHASISWA" <%= "MAHASISWA".equals(level) ? "selected" : "" %>>Mahasiswa</option>
            </select>
        </div>
        <div style="display:flex; align-items:center; gap:0.45rem; padding-bottom:0.5rem;">
            <input type="checkbox" id="freeOnly" name="freeOnly" value="true" <%= freeOnly ? "checked" : "" %>>
            <label for="freeOnly" style="font-size:0.88rem; font-weight:700;">Gratis Saja</label>
        </div>
        <button type="submit" class="btn btn-primary">Cari Lomba</button>
    </form>

    <div class="grid-3">
        <% if (competitions != null && !competitions.isEmpty()) {
               for (Competition c : competitions) {
                   boolean bookmarked = studentUser != null && studentUser.getBookmarkedCompetitionIds().contains(c.getCompetitionId()); %>
            <div class="card card-hover reveal" style="display:flex; flex-direction:column; justify-content:space-between;">
                <div>
                    <div style="display:flex; justify-content:space-between; gap:0.4rem; margin-bottom:0.6rem;">
                        <span class="badge badge-blue"><%= c.getTargetLevel() %></span>
                        <span class="badge badge-teal"><%= c.getScopeLevel() %></span>
                    </div>
                    <h3 style="color:var(--blue-dark); margin-bottom:0.4rem;"><%= CurrencyUtil.escapeHtml(c.getTitle()) %></h3>
                    <p style="font-size:0.86rem; color:var(--text-muted); margin-bottom:0.6rem;">
                        <strong>Penyelenggara:</strong> <%= CurrencyUtil.escapeHtml(c.getOrganizer()) %><br>
                        <strong>Tema:</strong> <%= CurrencyUtil.escapeHtml(c.getTheme()) %><br>
                        <strong>Biaya:</strong> <%= c.getFee() <= 0 ? "GRATIS" : CurrencyUtil.formatIDR(c.getFee()) %><br>
                        <strong>Deadline:</strong> <%= c.getDeadline() %>
                    </p>
                    <p style="font-size:0.85rem; color:var(--text-main); margin-bottom:1rem;"><%= CurrencyUtil.escapeHtml(c.getDescription()) %></p>
                </div>

                <div>
                    <div style="display:flex; gap:0.5rem; flex-wrap:wrap;">
                        <a href="<%= CurrencyUtil.escapeHtml(c.getOfficialUrl()) %>" target="_blank" class="btn btn-sm btn-primary">Link Resmi</a>
                        <% if (studentUser != null) { %>
                        <form method="post" action="<%= ctx %>/competitions">
                            <input type="hidden" name="action" value="bookmark">
                            <input type="hidden" name="competitionId" value="<%= c.getCompetitionId() %>">
                            <button type="submit" class="btn btn-sm <%= bookmarked ? "btn-gold" : "btn-outline" %>">
                                <%= bookmarked ? "★ Tersimpan" : "☆ Simpan" %>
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
                </div>
            </div>

            <% if (isAdmin) { %>
            <div id="edit-<%= c.getCompetitionId() %>" class="modal-backdrop">
                <div class="modal-box" style="max-width:540px;">
                    <h3 style="margin-bottom:0.8rem;">Update Kompetisi</h3>
                    <form method="post" action="<%= ctx %>/competitions">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="competitionId" value="<%= c.getCompetitionId() %>">
                        <div class="form-group"><label>Judul</label><input type="text" name="title" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getTitle()) %>" required></div>
                        <div class="form-group"><label>Penyelenggara</label><input type="text" name="organizer" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getOrganizer()) %>" required></div>
                        <div class="form-group"><label>Tema</label><input type="text" name="theme" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getTheme()) %>" required></div>
                        <div class="grid-2" style="gap:0.75rem;">
                            <div class="form-group"><label>Target</label>
                                <select name="targetLevel" class="form-control">
                                    <option value="MAHASISWA" <%= "MAHASISWA".equals(c.getTargetLevel()) ? "selected" : "" %>>MAHASISWA</option>
                                    <option value="PELAJAR" <%= "PELAJAR".equals(c.getTargetLevel()) ? "selected" : "" %>>PELAJAR</option>
                                    <option value="UMUM" <%= "UMUM".equals(c.getTargetLevel()) ? "selected" : "" %>>UMUM</option>
                                </select>
                            </div>
                            <div class="form-group"><label>Cakupan</label>
                                <select name="scopeLevel" class="form-control">
                                    <option value="NASIONAL" <%= "NASIONAL".equals(c.getScopeLevel()) ? "selected" : "" %>>NASIONAL</option>
                                    <option value="INTERNASIONAL" <%= "INTERNASIONAL".equals(c.getScopeLevel()) ? "selected" : "" %>>INTERNASIONAL</option>
                                </select>
                            </div>
                        </div>
                        <div class="grid-2" style="gap:0.75rem;">
                            <div class="form-group"><label>Biaya (Rp)</label><input type="number" name="fee" class="form-control" value="<%= Math.round(c.getFee()) %>" required></div>
                            <div class="form-group"><label>Deadline</label><input type="date" name="deadline" class="form-control" value="<%= c.getDeadline() %>" required></div>
                        </div>
                        <div class="form-group"><label>URL Resmi</label><input type="text" name="officialUrl" class="form-control" value="<%= CurrencyUtil.escapeHtml(c.getOfficialUrl()) %>" required></div>
                        <div class="form-group"><label>Deskripsi</label><textarea name="description" class="form-control" rows="2"><%= CurrencyUtil.escapeHtml(c.getDescription()) %></textarea></div>
                        <div style="display:flex; gap:0.5rem; justify-content:end;">
                            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('edit-<%= c.getCompetitionId() %>')">Batal</button>
                            <button type="submit" class="btn btn-primary btn-sm">Simpan Update</button>
                        </div>
                    </form>
                </div>
            </div>
            <% } %>
        <%   }
           } else { %>
            <div class="card"><p>Tidak ada lomba yang cocok dengan pencarianmu.</p></div>
        <% } %>
    </div>
</div>

<% if (isAdmin) { %>
<div id="modalAddComp" class="modal-backdrop">
    <div class="modal-box" style="max-width:540px;">
        <h3 style="margin-bottom:0.8rem;">Tambah Lomba Baru</h3>
        <form method="post" action="<%= ctx %>/competitions">
            <input type="hidden" name="action" value="create">
            <div class="form-group"><label>Judul Lomba</label><input type="text" name="title" class="form-control" required></div>
            <div class="form-group"><label>Penyelenggara</label><input type="text" name="organizer" class="form-control" required></div>
            <div class="form-group"><label>Tema</label><input type="text" name="theme" class="form-control" required></div>
            <div class="grid-2" style="gap:0.75rem;">
                <div class="form-group"><label>Target</label>
                    <select name="targetLevel" class="form-control">
                        <option value="MAHASISWA">MAHASISWA</option>
                        <option value="PELAJAR">PELAJAR</option>
                        <option value="UMUM">UMUM</option>
                    </select>
                </div>
                <div class="form-group"><label>Cakupan</label>
                    <select name="scopeLevel" class="form-control">
                        <option value="NASIONAL">NASIONAL</option>
                        <option value="INTERNASIONAL">INTERNASIONAL</option>
                    </select>
                </div>
            </div>
            <div class="grid-2" style="gap:0.75rem;">
                <div class="form-group"><label>Biaya (0 = Gratis)</label><input type="number" name="fee" class="form-control" value="0" required></div>
                <div class="form-group"><label>Deadline</label><input type="date" name="deadline" class="form-control" required></div>
            </div>
            <div class="form-group"><label>URL Resmi</label><input type="text" name="officialUrl" class="form-control" value="https://" required></div>
            <div class="form-group"><label>Deskripsi</label><textarea name="description" class="form-control" rows="2"></textarea></div>
            <div style="display:flex; gap:0.5rem; justify-content:end;">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('modalAddComp')">Batal</button>
                <button type="submit" class="btn btn-primary btn-sm">Simpan Lomba</button>
            </div>
        </form>
    </div>
</div>
<% } %>

<%@ include file="partials/footer.jspf" %>
