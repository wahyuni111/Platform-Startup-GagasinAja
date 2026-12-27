<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.gagasinaja.model.Student, com.gagasinaja.model.Mentor" %>
<%@ include file="partials/header.jspf" %>

<div class="container" style="max-width:680px;">
    <div class="card reveal">
        <span class="badge badge-blue">PENGATURAN AKUN &amp; SESSION</span>
        <h2 style="color:var(--blue-dark); margin:0.45rem 0 1rem;">Profil <%= CurrencyUtil.escapeHtml(navUser.getFullName()) %></h2>

        <form method="post" action="<%= ctx %>/profile">
            <input type="hidden" name="action" value="update">
            <div class="grid-2" style="gap:1rem;">
                <div class="form-group">
                    <label>Nama Lengkap</label>
                    <input type="text" name="fullName" class="form-control" value="<%= CurrencyUtil.escapeHtml(navUser.getFullName()) %>" required>
                </div>
                <div class="form-group">
                    <label>Nomor WhatsApp</label>
                    <input type="text" name="phoneWhatsApp" class="form-control" value="<%= CurrencyUtil.escapeHtml(navUser.getPhoneWhatsApp()) %>" required>
                </div>
            </div>

            <% if (navUser instanceof Student) {
                   Student st = (Student) navUser; %>
                <div class="grid-2" style="gap:1rem;">
                    <div class="form-group">
                        <label>Jenjang</label>
                        <select name="educationLevel" class="form-control">
                            <option value="MAHASISWA" <%= "MAHASISWA".equals(st.getEducationLevel()) ? "selected" : "" %>>Mahasiswa</option>
                            <option value="PELAJAR" <%= "PELAJAR".equals(st.getEducationLevel()) ? "selected" : "" %>>Pelajar</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Asal Sekolah / Universitas</label>
                        <input type="text" name="institution" class="form-control" value="<%= CurrencyUtil.escapeHtml(st.getInstitution()) %>" required>
                    </div>
                </div>
            <% } else if (navUser instanceof Mentor) {
                   Mentor mn = (Mentor) navUser; %>
                <div class="form-group">
                    <label>Tag Keahlian (pisahkan koma)</label>
                    <input type="text" name="expertiseTags" class="form-control" value="<%= CurrencyUtil.escapeHtml(mn.getExpertiseCsv()) %>">
                </div>
                <div class="form-group">
                    <label>Bio Singkat</label>
                    <textarea name="bio" class="form-control" rows="3"><%= CurrencyUtil.escapeHtml(mn.getBio()) %></textarea>
                </div>
            <% } %>

            <div class="form-group">
                <label>Password Baru (kosongkan jika tidak ingin mengubah)</label>
                <input type="password" name="newPassword" class="form-control" placeholder="Minimal 6 karakter">
            </div>

            <button type="submit" class="btn btn-primary">Simpan Perubahan (Update)</button>
        </form>

        <hr style="margin:1.75rem 0; border:none; border-top:1px solid var(--border-soft);">
        <form method="post" action="<%= ctx %>/profile" onsubmit="return confirm('Yakin ingin menonaktifkan akun ini?');">
            <input type="hidden" name="action" value="deactivate">
            <button type="submit" class="btn btn-danger btn-sm">Nonaktifkan Akun Saya</button>
        </form>
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
