<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="partials/header.jspf" %>

<section class="auth-stage" aria-label="Halaman Pendaftaran Peserta">
    <div class="auth-shell">
        <div class="auth-photo-panel dark-surface">
            <img src="<%= ctx %>/assets/img/auth-editorial-study.jpg"
                 alt="Tumpukan buku ilmiah, buku catatan terbuka, dan pena di meja belajar kayu"
                 width="1000"
                 height="662"
                 fetchpriority="high"
                 class="auth-photo-img">
            <div class="auth-photo-scrim" aria-hidden="true"></div>

            <div class="auth-photo-top">
                <a href="<%= ctx %>/home" class="auth-photo-brand" aria-label="Kembali ke Beranda Gagasin.Aja">
                    <span class="auth-photo-brand-mark" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                            <circle cx="11" cy="11.5" r="4.8" stroke="#FFFFFF" stroke-width="2.5"/>
                            <path d="M15.8 7V15.5C15.8 18.2 13.7 20 10.9 20C9.3 20 7.9 19.4 7 18.4" stroke="#FFFFFF" stroke-width="2.5" stroke-linecap="round"/>
                            <path d="M18.2 5.2L20.4 3.4M19.5 8.2H22M16.2 3.2L16.6 1.2" stroke="#F5B71A" stroke-width="2" stroke-linecap="round"/>
                        </svg>
                    </span>
                    <span>
                        <span class="auth-photo-brand-name">gagasin.aja</span>
                        <span class="auth-photo-brand-tag">GAGAS. BAHAS. TUNTAS.</span>
                    </span>
                </a>
                <a href="<%= ctx %>/home" class="auth-back-link">
                    <svg width="15" height="15" viewBox="0 0 16 16" fill="none" aria-hidden="true">
                        <path d="M10 3.5L5.5 8L10 12.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    </svg>
                    <span>Beranda</span>
                </a>
            </div>

            <div class="auth-photo-copy">
                <span class="auth-photo-kicker">Pendaftaran Peserta Baru</span>
                <p class="auth-photo-headline">Mulai persiapan lomba esai nasional dan internasional bersama mentor.</p>
                <p class="auth-photo-sub">Akses radar lomba gratis, pilih paket sesuai kebutuhan, dan kelola revisi naskah langsung di LMS.</p>
            </div>
        </div>

        <div class="auth-form-panel">
            <div class="auth-form-inner">
                <nav class="auth-mode-switch" aria-label="Pilih halaman autentikasi">
                <a href="<%= ctx %>/login" class="auth-mode-tab">Masuk</a>
                <a href="<%= ctx %>/register" class="auth-mode-tab active" aria-current="page">Daftar Akun</a>
            </nav>

            <h1 class="auth-form-title">Buat Akun Baru</h1>
            <p class="auth-form-lead">
                Terbuka untuk pelajar SMA/SMK/MA dan mahasiswa di seluruh Indonesia.
            </p>

            <form method="post" action="<%= ctx %>/register">
                <div class="form-group">
                    <label for="regFullName">Nama Lengkap</label>
                    <input type="text" id="regFullName" name="fullName" class="form-control" autocomplete="name" placeholder="Nama lengkap sesuai identitas" required>
                </div>
                <div class="form-inline-row">
                    <div class="form-group">
                        <label for="regLevel">Jenjang Pendidikan</label>
                        <select id="regLevel" name="educationLevel" class="form-control" required>
                            <option value="MAHASISWA">Mahasiswa</option>
                            <option value="PELAJAR">Pelajar (SMA/SMK/MA)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="regPhone">Nomor WhatsApp</label>
                        <input type="tel" id="regPhone" name="phoneWhatsApp" class="form-control" inputmode="tel" autocomplete="tel" placeholder="08xxxxxxxxxx" required>
                    </div>
                </div>
                <div class="form-group">
                    <label for="regInstitution">Asal Sekolah / Universitas</label>
                    <input type="text" id="regInstitution" name="institution" class="form-control" autocomplete="organization" placeholder="Nama sekolah atau perguruan tinggi" required>
                </div>
                <div class="form-group">
                    <label for="regEmail">Email Aktif</label>
                    <input type="email" id="regEmail" name="email" class="form-control" autocomplete="email" placeholder="nama@email.com" required>
                </div>
                <div class="form-group">
                    <label for="regPassword">Password (minimal 6 karakter)</label>
                    <div class="password-field-wrap">
                        <input type="password" id="regPassword" name="password" class="form-control" autocomplete="new-password" minlength="6" placeholder="Buat password akun" required>
                        <button type="button" class="password-toggle-btn" data-password-toggle="regPassword" aria-label="Tampilkan password" aria-pressed="false">
                            <svg class="icon-eye" width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                                <path d="M2 12C3.8 7.6 7.6 5 12 5C16.4 5 20.2 7.6 22 12C20.2 16.4 16.4 19 12 19C7.6 19 3.8 16.4 2 12Z" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round"/>
                                <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="1.9"/>
                            </svg>
                            <svg class="icon-eye-off" width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                                <path d="M3 3L21 21" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"/>
                                <path d="M10.6 5.2C11.1 5.1 11.5 5 12 5C16.4 5 20.2 7.6 22 12C21.2 13.9 20 15.5 18.5 16.7M14.1 14.1C13.6 14.7 12.8 15 12 15C10.3 15 9 13.7 9 12C9 11.2 9.3 10.4 9.9 9.9M6.2 7.4C4.4 8.6 2.9 10.1 2 12C3.8 16.4 7.6 19 12 19C13.6 19 15.1 18.7 16.4 18" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </button>
                    </div>
                </div>
                <button type="submit" class="btn btn-primary" style="width:100%; margin-top:0.25rem;">Daftar dan Lanjutkan</button>
            </form>

            <p class="auth-switch-note">
                Sudah memiliki akun? <a href="<%= ctx %>/login">Masuk di sini</a>
            </p>
            </div>
        </div>
    </div>
</section>

<%@ include file="partials/footer.jspf" %>
