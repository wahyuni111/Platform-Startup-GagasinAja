<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    List<LearningResource> resources = (List<LearningResource>) request.getAttribute("resources");
    Map<String, Boolean> accessMap = (Map<String, Boolean>) request.getAttribute("accessMap");
    boolean canManage = "ADMIN".equals(navUser.getRoleName()) || "MENTOR".equals(navUser.getRoleName());
%>

<div class="container">
    <div class="page-header">
        <div>
            <h1>Kelas, Modul &amp; Template Esai</h1>
            <p class="page-lead">Akses modul penulisan ilmiah dan template struktur esai dari tim mentor Gagasin.Aja.</p>
        </div>
        <% if (canManage) { %>
            <button type="button" class="btn btn-primary" onclick="openModal('modalAddRes')">Tambah Materi / Template</button>
        <% } %>
    </div>

    <% if (resources != null && !resources.isEmpty()) { %>
    <div class="grid-2">
        <% for (LearningResource r : resources) {
               boolean unlocked = accessMap != null && Boolean.TRUE.equals(accessMap.get(r.getResourceId())); %>
            <article class="card card-hover" style="display:flex; flex-direction:column; justify-content:space-between; gap:1rem;">
                <div>
                    <div style="display:flex; gap:0.45rem; flex-wrap:wrap; margin-bottom:0.65rem;">
                        <span class="badge <%= "MODULE".equals(r.getResourceType()) ? "badge-blue" : "badge-yellow" %>"><%= "MODULE".equals(r.getResourceType()) ? "Modul Materi" : "Template Esai" %></span>
                        <span class="badge <%= r.isPremiumOnly() ? "badge-red" : "badge-green" %>">
                            <%= r.isPremiumOnly() ? "Peserta Kelas" : "Akses Gratis" %>
                        </span>
                    </div>
                    <h2 style="font-size:1.2rem; margin-bottom:0.25rem;"><%= CurrencyUtil.escapeHtml(r.getTitle()) %></h2>
                    <div style="font-size:0.84rem; font-weight:700; color:var(--teal-hover);">
                        <%= CurrencyUtil.escapeHtml(r.getDetailSummary()) %> &middot; <%= CurrencyUtil.escapeHtml(r.getCategory()) %>
                    </div>
                    <p style="font-size:0.9rem; color:var(--text-muted); margin-top:0.6rem;"><%= CurrencyUtil.escapeHtml(r.getDescription()) %></p>
                </div>

                <div style="display:flex; gap:0.5rem; flex-wrap:wrap; padding-top:0.85rem; border-top:1px solid var(--border-subtle);">
                    <% if (unlocked) { %>
                        <a href="<%= CurrencyUtil.escapeHtml(r.getFileUrl()) %>" target="_blank" rel="noopener noreferrer" class="btn btn-sm btn-primary">Buka / Unduh Berkas</a>
                    <% } else { %>
                        <a href="<%= ctx %>/orders?pkgs=REGULER_BATCH" class="btn btn-sm btn-yellow">Terkunci: Ikut Kelas Reguler / One on One</a>
                    <% } %>

                    <% if (canManage) { %>
                        <button type="button" class="btn btn-sm btn-outline" onclick="openModal('editRes-<%= r.getResourceId() %>')">Edit</button>
                        <form method="post" action="<%= ctx %>/resources" onsubmit="return confirm('Hapus sumber belajar ini?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="resourceId" value="<%= r.getResourceId() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Hapus</button>
                        </form>
                    <% } %>
                </div>
            </article>

            <% if (canManage) { %>
            <div id="editRes-<%= r.getResourceId() %>" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="editResTitle-<%= r.getResourceId() %>">
                <div class="modal-box">
                    <div class="modal-header">
                        <h3 id="editResTitle-<%= r.getResourceId() %>">Perbarui Sumber Belajar</h3>
                        <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('editRes-<%= r.getResourceId() %>')">Tutup</button>
                    </div>
                    <form method="post" action="<%= ctx %>/resources">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="resourceId" value="<%= r.getResourceId() %>">
                        <div class="form-group"><label for="erTitle-<%= r.getResourceId() %>">Judul</label><input id="erTitle-<%= r.getResourceId() %>" type="text" name="title" class="form-control" value="<%= CurrencyUtil.escapeHtml(r.getTitle()) %>" required></div>
                        <div class="form-group"><label for="erCat-<%= r.getResourceId() %>">Kategori</label><input id="erCat-<%= r.getResourceId() %>" type="text" name="category" class="form-control" value="<%= CurrencyUtil.escapeHtml(r.getCategory()) %>" required></div>
                        <div class="form-group"><label for="erUrl-<%= r.getResourceId() %>">Tautan Berkas</label><input id="erUrl-<%= r.getResourceId() %>" type="url" name="fileUrl" class="form-control" value="<%= CurrencyUtil.escapeHtml(r.getFileUrl()) %>" required></div>
                        <div class="form-group"><label for="erDesc-<%= r.getResourceId() %>">Deskripsi</label><textarea id="erDesc-<%= r.getResourceId() %>" name="description" class="form-control" rows="2"><%= CurrencyUtil.escapeHtml(r.getDescription()) %></textarea></div>
                        <div class="form-group">
                            <label style="display:flex; align-items:center; gap:0.5rem;">
                                <input type="checkbox" name="premiumOnly" <%= r.isPremiumOnly() ? "checked" : "" %> style="width:18px; height:18px; accent-color:var(--cobalt);">
                                <span>Khusus peserta berbayar (Kelas Reguler / One on One)</span>
                            </label>
                        </div>
                        <div class="modal-actions">
                            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editRes-<%= r.getResourceId() %>')">Batal</button>
                            <button type="submit" class="btn btn-primary btn-sm">Simpan Perubahan</button>
                        </div>
                    </form>
                </div>
            </div>
            <% } %>
        <% } %>
    </div>
    <% } else { %>
        <section class="empty-state">
            <h3>Belum Ada Materi Tersedia</h3>
            <p>Modul pembelajaran dan template esai akan ditampilkan di sini setelah ditambahkan oleh mentor atau admin.</p>
        </section>
    <% } %>
</div>

<% if (canManage) { %>
<div id="modalAddRes" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="addResTitle">
    <div class="modal-box">
        <div class="modal-header">
            <h3 id="addResTitle">Tambah Modul atau Template</h3>
            <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('modalAddRes')">Tutup</button>
        </div>
        <form method="post" action="<%= ctx %>/resources">
            <input type="hidden" name="action" value="create">
            <div class="form-group">
                <label for="arType">Jenis Sumber Belajar</label>
                <select id="arType" name="resourceType" class="form-control">
                    <option value="MODULE">Modul Materi</option>
                    <option value="TEMPLATE">Template Esai</option>
                </select>
            </div>
            <div class="form-group"><label for="arTitle">Judul</label><input id="arTitle" type="text" name="title" class="form-control" required></div>
            <div class="form-group"><label for="arCat">Kategori</label><input id="arCat" type="text" name="category" class="form-control" value="Penulisan Ilmiah" required></div>
            <div class="form-group"><label for="arUrl">Tautan Berkas (Drive / Docs / PDF)</label><input id="arUrl" type="url" name="fileUrl" class="form-control" placeholder="https://" required></div>
            <div class="form-inline-row">
                <div class="form-group"><label for="arOrder">Urutan Modul</label><input id="arOrder" type="number" name="moduleOrder" inputmode="numeric" class="form-control" value="3"></div>
                <div class="form-group"><label for="arDur">Durasi (Menit)</label><input id="arDur" type="number" name="durationMinutes" inputmode="numeric" class="form-control" value="30"></div>
            </div>
            <input type="hidden" name="formatType" value="DOCX">
            <input type="hidden" name="essayStyle" value="Ilmiah Nasional">
            <div class="form-group"><label for="arDesc">Deskripsi</label><textarea id="arDesc" name="description" class="form-control" rows="2"></textarea></div>
            <div class="form-group">
                <label style="display:flex; align-items:center; gap:0.5rem;">
                    <input type="checkbox" name="premiumOnly" style="width:18px; height:18px; accent-color:var(--cobalt);">
                    <span>Khusus peserta Kelas Reguler / One on One</span>
                </label>
            </div>
            <div class="modal-actions">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('modalAddRes')">Batal</button>
                <button type="submit" class="btn btn-primary btn-sm">Tambahkan</button>
            </div>
        </form>
    </div>
</div>
<% } %>

<%@ include file="partials/footer.jspf" %>
