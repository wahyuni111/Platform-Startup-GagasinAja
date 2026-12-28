<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="partials/header.jspf" %>

<section class="auth-stage" aria-label="Halaman Masuk Akun">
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
                <span class="auth-photo-kicker">Ruang Belajar Gagasin LMS</span>
                <p class="auth-photo-headline">Lanjutkan draf esai, jadwal mentoring, dan revisi naskahmu di satu tempat.</p>
                <p class="auth-photo-sub">Pantau status pesanan paket, unggah bukti transfer, dan diskusi langsung bersama mentor.</p>
            </div>
        </div>

        <div class="auth-form-panel">
            <div class="auth-form-inner">
                <nav class="auth-mode-switch" aria-label="Pilih halaman autentikasi">
                <a href="<%= ctx %>/login" class="auth-mode-tab active" aria-current="page">Masuk</a>
                <a href="<%= ctx %>/register" class="auth-mode-tab">Daftar Akun</a>
            </nav>

            <h1 class="auth-form-title">Masuk ke Akunmu</h1>
            <p class="auth-form-lead">
                Gunakan email dan password terdaftar untuk membuka ruang belajar LMS Gagasin.Aja.
            </p>

            <form method="post" action="<%= ctx %>/login">
                <div class="form-group">
                    <label for="loginEmail">Email Terdaftar</label>
                    <input type="email" id="loginEmail" name="email" class="form-control" autocomplete="email" placeholder="nama@email.com" required>
                </div>
                <div class="form-group">
                    <label for="loginPassword">Password</label>
                    <div class="password-field-wrap">
                        <input type="password" id="loginPassword" name="password" class="form-control" autocomplete="current-password" placeholder="Masukkan password akun" required>
                        <button type="button" class="password-toggle-btn" data-password-toggle="loginPassword" aria-label="Tampilkan password" aria-pressed="false">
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
                <button type="submit" class="btn btn-primary" style="width:100%; margin-top:0.25rem;">Masuk ke Gagasin LMS</button>
            </form>

            <div class="auth-divider">
                <span>isi cepat akun demo (sandi: <code>gagasin123</code>)</span>
            </div>

            <div class="auth-demo-grid">
                <button type="button" class="auth-demo-btn" onclick="fillDemoAccount('student@gagasin.aja', 'gagasin123')">Student Mahasiswa</button>
                <button type="button" class="auth-demo-btn" onclick="fillDemoAccount('pelajar@gagasin.aja', 'gagasin123')">Student Pelajar</button>
                <button type="button" class="auth-demo-btn" onclick="fillDemoAccount('mentor@gagasin.aja', 'gagasin123')">Akun Mentor</button>
                <button type="button" class="auth-demo-btn" onclick="fillDemoAccount('admin@gagasin.aja', 'gagasin123')">Akun Admin</button>
            </div>

            <p class="auth-switch-note">
                Belum punya akun? <a href="<%= ctx %>/register">Daftar peserta baru</a>
            </p>
            </div>
        </div>
    </div>
</section>

<%@ include file="partials/footer.jspf" %>
