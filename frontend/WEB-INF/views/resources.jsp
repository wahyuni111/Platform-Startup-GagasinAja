<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    List<LearningResource> resources = (List<LearningResource>) request.getAttribute("resources");
    Map<String, Boolean> accessMap = (Map<String, Boolean>) request.getAttribute("accessMap");
    boolean canManage = "ADMIN".equals(navUser.getRoleName()) || "MENTOR".equals(navUser.getRoleName());
%>

<div class="container">
    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem; margin-bottom:1.25rem;">
        <div>
            <span class="badge badge-teal">LEARNING RESOURCES (ABSTRACT &amp; INHERITANCE)</span>
            <h2 style="color:var(--blue-dark); margin-top:0.35rem;">Pusat Sumber Belajar &amp; Template Esai</h2>
        </div>
        <% if (canManage) { %>
            <button type="button" class="btn btn-primary" onclick="openModal('modalAddRes')">+ Tambah Materi / Template</button>
        <% } %>
    </div>

    <div class="grid-2">
        <% if (resources != null && !resources.isEmpty()) {
               for (LearningResource r : resources) {
                   boolean unlocked = accessMap != null && Boolean.TRUE.equals(accessMap.get(r.getResourceId())); %>
            <div class="card card-hover reveal">
                <div style="display:flex; justify-content:space-between; gap:0.5rem; margin-bottom:0.55rem;">
                    <span class="badge <%= "MODULE".equals(r.getResourceType()) ? "badge-blue" : "badge-gold" %>"><%= r.getResourceType() %></span>
                    <span class="badge <%= r.isPremiumOnly() ? "badge-red" : "badge-green" %>">
                        <%= r.isPremiumOnly() ? "Khusus Peserta Kelas" : "Gratis Semua Akun" %>
                    </span>
                </div>
                <h3 style="color:var(--blue-dark);"><%= CurrencyUtil.escapeHtml(r.getTitle()) %></h3>
                <small style="color:var(--teal); font-weight:700;"><%= CurrencyUtil.escapeHtml(r.getDetailSummary()) %> • <%= CurrencyUtil.escapeHtml(r.getCategory()) %></small>
                <p style="font-size:0.9rem; color:var(--text-muted); margin:0.65rem 0 1rem;"><%= CurrencyUtil.escapeHtml(r.getDescription()) %></p>

                <div style="display:flex; gap:0.5rem; flex-wrap:wrap;">
                    <% if (unlocked) { %>
                        <a href="<%= CurrencyUtil.escapeHtml(r.getFileUrl()) %>" target="_blank" class="btn btn-sm btn-primary">Buka / Unduh Berkas</a>
                    <% } else { %>
                        <a href="<%= ctx %>/orders?pkgs=REGULER_BATCH" class="btn btn-sm btn-yellow">Terkunci — Ikut Kelas Reguler / One on One</a>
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
            </div>

            <% if (canManage) { %>
            <div id="editRes-<%= r.getResourceId() %>" class="modal-backdrop">
                <div class="modal-box">
                    <h3 style="margin-bottom:0.8rem;">Update Sumber Belajar</h3>
                    <form method="post" action="<%= ctx %>/resources">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="resourceId" value="<%= r.getResourceId() %>">
                        <div class="form-group"><label>Judul</label><input type="text" name="title" class="form-control" value="<%= CurrencyUtil.escapeHtml(r.getTitle()) %>" required></div>
                        <div class="form-group"><label>Kategori</label><input type="text" name="category" class="form-control" value="<%= CurrencyUtil.escapeHtml(r.getCategory()) %>" required></div>
                        <div class="form-group"><label>Tautan Berkas</label><input type="text" name="fileUrl" class="form-control" value="<%= CurrencyUtil.escapeHtml(r.getFileUrl()) %>" required></div>
                        <div class="form-group"><label>Deskripsi</label><textarea name="description" class="form-control" rows="2"><%= CurrencyUtil.escapeHtml(r.getDescription()) %></textarea></div>
                        <div class="form-group">
                            <label><input type="checkbox" name="premiumOnly" <%= r.isPremiumOnly() ? "checked" : "" %>> Khusus peserta berbayar (Kelas Reguler / One on One)</label>
                        </div>
                        <div style="display:flex; gap:0.5rem; justify-content:end;">
                            <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editRes-<%= r.getResourceId() %>')">Batal</button>
                            <button type="submit" class="btn btn-primary btn-sm">Simpan</button>
                        </div>
                    </form>
                </div>
            </div>
            <% } %>
        <%   }
           } %>
    </div>
</div>

<% if (canManage) { %>
<div id="modalAddRes" class="modal-backdrop">
    <div class="modal-box">
        <h3 style="margin-bottom:0.8rem;">Tambah Modul / Template</h3>
        <form method="post" action="<%= ctx %>/resources">
            <input type="hidden" name="action" value="create">
            <div class="form-group"><label>Jenis</label>
                <select name="resourceType" class="form-control">
                    <option value="MODULE">Modul Materi (EssayModule)</option>
                    <option value="TEMPLATE">Template Esai (EssayTemplate)</option>
                </select>
            </div>
            <div class="form-group"><label>Judul</label><input type="text" name="title" class="form-control" required></div>
            <div class="form-group"><label>Kategori</label><input type="text" name="category" class="form-control" value="Penulisan Ilmiah" required></div>
            <div class="form-group"><label>Tautan Berkas (Drive / Docs / PDF)</label><input type="text" name="fileUrl" class="form-control" value="https://" required></div>
            <div class="grid-2" style="gap:0.7rem;">
                <div class="form-group"><label>Urutan Modul / Format</label><input type="number" name="moduleOrder" class="form-control" value="3"></div>
                <div class="form-group"><label>Durasi (Menit)</label><input type="number" name="durationMinutes" class="form-control" value="30"></div>
            </div>
            <input type="hidden" name="formatType" value="DOCX">
            <input type="hidden" name="essayStyle" value="Ilmiah Nasional">
            <div class="form-group"><label>Deskripsi</label><textarea name="description" class="form-control" rows="2"></textarea></div>
            <div class="form-group"><label><input type="checkbox" name="premiumOnly"> Khusus peserta Kelas Reguler / One on One</label></div>
            <div style="display:flex; gap:0.5rem; justify-content:end;">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('modalAddRes')">Batal</button>
                <button type="submit" class="btn btn-primary btn-sm">Tambahkan</button>
            </div>
        </form>
    </div>
</div>
<% } %>

<%@ include file="partials/footer.jspf" %>
