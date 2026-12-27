<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="partials/header.jspf" %>

<div class="container">
    <div class="grid-2" style="align-items:stretch; max-width:960px; margin:0 auto;">
        <div class="card reveal" style="background:linear-gradient(135deg, var(--blue-poster), var(--navy-poster)); color:#fff; display:flex; flex-direction:column; justify-content:space-between;">
            <div>
                <span class="badge" style="background:var(--yellow-poster); color:var(--navy-poster);">GAGASIN LMS ACCESS</span>
                <h2 style="margin:0.8rem 0 0.5rem; font-size:1.75rem;">Masuk Lebih Cepat &amp; Mudah!</h2>
                <p style="color:#dbeafe; font-size:0.94rem;">
                    Setelah masuk, kamu bisa langsung checkout multi-paket dengan upload foto bukti transfer,
                    memantau validasi Admin, dan membuka ruang belajar + <strong>Room Chat Mentor</strong>.
                </p>
            </div>
            <div style="margin-top:1.5rem; background:rgba(255,255,255,0.12); padding:1rem; border-radius:16px;">
                <strong style="color:var(--yellow-poster); font-size:0.85rem; display:block; margin-bottom:0.55rem;">
                    1-Klik Isi Cepat Akun Demo (Password: <code>gagasin123</code>)
                </strong>
                <div style="display:flex; gap:0.45rem; flex-wrap:wrap;">
                    <button type="button" class="btn btn-sm btn-yellow" onclick="fillDemoAccount('student@gagasin.aja', 'gagasin123')">Student (Mahasiswa)</button>
                    <button type="button" class="btn btn-sm btn-outline" onclick="fillDemoAccount('pelajar@gagasin.aja', 'gagasin123')">Student (Pelajar)</button>
                    <button type="button" class="btn btn-sm btn-teal" onclick="fillDemoAccount('mentor@gagasin.aja', 'gagasin123')">Mentor</button>
                    <button type="button" class="btn btn-sm btn-outline" onclick="fillDemoAccount('admin@gagasin.aja', 'gagasin123')">Admin</button>
                </div>
            </div>
        </div>

        <div class="card reveal">
            <h2 style="color:var(--navy-poster); margin-bottom:0.35rem;">Masuk ke Akunmu</h2>
            <p style="color:var(--text-muted); font-size:0.88rem; margin-bottom:1.25rem;">
                Belum punya akun? <a href="<%= ctx %>/register"><strong>Daftar Gratis di sini →</strong></a>
            </p>
            <form method="post" action="<%= ctx %>/login">
                <div class="form-group">
                    <label for="loginEmail">Email Terdaftar</label>
                    <input type="email" id="loginEmail" name="email" class="form-control" placeholder="nama@email.com" required>
                </div>
                <div class="form-group">
                    <label for="loginPassword">Password</label>
                    <input type="password" id="loginPassword" name="password" class="form-control" placeholder="Masukkan password" required>
                </div>
                <button type="submit" class="btn btn-primary" style="width:100%;">Masuk ke Gagasin.Aja →</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
