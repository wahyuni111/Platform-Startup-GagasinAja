<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="partials/header.jspf" %>

<div class="container">
    <div class="grid-2" style="max-width:980px; margin:0 auto; align-items:stretch;">
        <div class="card reveal" style="background:var(--yellow-soft); border-color:var(--amber-poster); display:flex; flex-direction:column; justify-content:space-between;">
            <div>
                <span class="badge badge-blue">PENDAFTARAN CEPAT 10 DETIK</span>
                <h2 style="color:var(--navy-poster); margin:0.75rem 0 0.5rem;">Gabung Pejuang Esai Gagasin.Aja!</h2>
                <p style="color:#78350f; font-size:0.92rem; margin-bottom:1rem;">
                    Terbuka untuk <strong>Pelajar SMA/SMK/MA</strong> dan <strong>Mahasiswa</strong> seluruh Indonesia.
                </p>
                <ul class="facility-list">
                    <li>Gratis akses Radar Info Lomba Nasional &amp; Internasional</li>
                    <li>Bisa langsung memilih 1 atau lebih paket setelah daftar</li>
                    <li>Upload foto bukti bayar langsung dari HP/Laptop</li>
                    <li>Terhubung ke Gagasin LMS &amp; Room Chat Mentor</li>
                </ul>
            </div>
            <p style="font-size:0.86rem;">
                Sudah punya akun? <a href="<%= ctx %>/login"><strong>Langsung Masuk di sini →</strong></a>
            </p>
        </div>

        <div class="card reveal">
            <h2 style="color:var(--navy-poster); margin-bottom:1rem;">Form Daftar Peserta</h2>
            <form method="post" action="<%= ctx %>/register">
                <div class="form-group">
                    <label>Nama Lengkap</label>
                    <input type="text" name="fullName" class="form-control" placeholder="Contoh: Wahyuni Salsabila" required>
                </div>
                <div class="grid-2" style="gap:0.8rem;">
                    <div class="form-group">
                        <label>Jenjang</label>
                        <select name="educationLevel" class="form-control" required>
                            <option value="MAHASISWA">Mahasiswa</option>
                            <option value="PELAJAR">Pelajar (SMA/SMK/MA)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>No. HP / WhatsApp</label>
                        <input type="text" name="phoneWhatsApp" class="form-control" placeholder="08xxxxxxxxxx" required>
                    </div>
                </div>
                <div class="form-group">
                    <label>Asal Sekolah / Universitas</label>
                    <input type="text" name="institution" class="form-control" placeholder="Contoh: Universitas Telkom / SMAN 1 Bandung" required>
                </div>
                <div class="form-group">
                    <label>Email Aktif</label>
                    <input type="email" name="email" class="form-control" placeholder="nama@email.com" required>
                </div>
                <div class="form-group">
                    <label>Password (min. 6 karakter)</label>
                    <input type="password" name="password" class="form-control" minlength="6" required>
                </div>
                <button type="submit" class="btn btn-primary" style="width:100%;">Daftar &amp; Lanjutkan →</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
