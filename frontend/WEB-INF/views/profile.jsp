<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.gagasinaja.model.Student, com.gagasinaja.model.Mentor" %>
<%@ include file="partials/header.jspf" %>

<div class="container container-narrow">
    <div class="page-header">
        <div>
            <h1>Pengaturan Profil</h1>
            <p class="page-lead">Perbarui data akun, kontak WhatsApp, atau kata sandi untuk <%= CurrencyUtil.escapeHtml(navUser.getFullName()) %>.</p>
        </div>
        <span class="badge badge-blue"><%= navUser.getRoleName() %></span>
    </div>

    <section class="card card-elevated" style="margin-bottom:1.5rem;">
        <form method="post" action="<%= ctx %>/profile">
            <input type="hidden" name="action" value="update">
            <div class="form-inline-row">
                <div class="form-group">
                    <label for="profFullName">Nama Lengkap</label>
                    <input type="text" id="profFullName" name="fullName" class="form-control" autocomplete="name" value="<%= CurrencyUtil.escapeHtml(navUser.getFullName()) %>" required>
                </div>
                <div class="form-group">
                    <label for="profPhone">Nomor WhatsApp</label>
                    <input type="tel" id="profPhone" name="phoneWhatsApp" class="form-control" inputmode="tel" autocomplete="tel" value="<%= CurrencyUtil.escapeHtml(navUser.getPhoneWhatsApp()) %>" required>
                </div>
            </div>

            <% if (navUser instanceof Student) {
                   Student st = (Student) navUser; %>
                <div class="form-inline-row">
                    <div class="form-group">
                        <label for="profLevel">Jenjang Pendidikan</label>
                        <select id="profLevel" name="educationLevel" class="form-control">
                            <option value="MAHASISWA" <%= "MAHASISWA".equals(st.getEducationLevel()) ? "selected" : "" %>>Mahasiswa</option>
                            <option value="PELAJAR" <%= "PELAJAR".equals(st.getEducationLevel()) ? "selected" : "" %>>Pelajar (SMA/SMK/MA)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="profInstitution">Asal Sekolah / Universitas</label>
                        <input type="text" id="profInstitution" name="institution" class="form-control" autocomplete="organization" value="<%= CurrencyUtil.escapeHtml(st.getInstitution()) %>" required>
                    </div>
                </div>
            <% } else if (navUser instanceof Mentor) {
                   Mentor mn = (Mentor) navUser; %>
                <div class="form-group">
                    <label for="profExpertise">Bidang Keahlian (pisahkan koma)</label>
                    <input type="text" id="profExpertise" name="expertiseTags" class="form-control" value="<%= CurrencyUtil.escapeHtml(mn.getExpertiseCsv()) %>">
                </div>
                <div class="form-group">
                    <label for="profBio">Bio Singkat</label>
                    <textarea id="profBio" name="bio" class="form-control" rows="3"><%= CurrencyUtil.escapeHtml(mn.getBio()) %></textarea>
                </div>
            <% } %>

            <div class="form-group">
                <label for="profNewPassword">Password Baru (kosongkan jika tidak ingin mengubah)</label>
                <input type="password" id="profNewPassword" name="newPassword" class="form-control" autocomplete="new-password" placeholder="Minimal 6 karakter">
            </div>

            <button type="submit" class="btn btn-primary">Simpan Perubahan</button>
        </form>
    </section>

    <section class="card" style="border-color:var(--danger-border); background:var(--danger-tint);">
        <h2 style="font-size:1.1rem; color:var(--danger); margin-bottom:0.35rem;">Nonaktifkan Akun</h2>
        <p style="font-size:0.9rem; color:var(--text-body); margin-bottom:1rem;">
            Menonaktifkan akun akan mengakhiri sesi saat ini dan menutup akses masuk sampai diaktifkan kembali oleh Admin.
        </p>
        <form method="post" action="<%= ctx %>/profile" onsubmit="return confirm('Yakin ingin menonaktifkan akun ini?');">
            <input type="hidden" name="action" value="deactivate">
            <button type="submit" class="btn btn-danger btn-sm">Nonaktifkan Akun Saya</button>
        </form>
    </section>
</div>

<%@ include file="partials/footer.jspf" %>
