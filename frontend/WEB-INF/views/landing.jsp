<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.Competition, com.gagasinaja.util.CurrencyUtil" %>
<%@ include file="partials/header.jspf" %>
<%
    String dbWarning = (String) request.getAttribute("dbWarning");
    List<Competition> comps = (List<Competition>) request.getAttribute("competitions");
    String checkoutBase = ctx + "/orders";
%>

<% if (dbWarning != null) { %>
<div class="container" style="padding-top:0.5rem;">
    <div class="alert alert-error">
        <span><strong>Info Database:</strong> <%= CurrencyUtil.escapeHtml(dbWarning) %></span>
    </div>
</div>
<% } %>

<section class="hero-poster">
    <div class="hero-grid">
        <div class="reveal">
            <div class="poster-subtag">PELATIHAN ESAI JUARA • BONGKAR STRATEGI NASIONAL–INTERNASIONAL</div>
            <h1>Dari Gagasan Menjadi Karya Juara di <span>Gagasin LMS</span>!</h1>
            <p style="font-size:1.05rem; color:#e0ecff; margin-bottom:1.5rem; max-width:600px;">
                Platform pendampingan kompetisi esai ilmiah khusus <strong>Pelajar (SMA/SMK) &amp; Mahasiswa</strong>.
                Pilih 1 atau gabungan paket sesuai kebutuhanmu, unggah foto bukti transfer, dan langsung belajar di
                <strong>Gagasin LMS</strong> lengkap dengan <strong>Room Chat Mentor</strong>!
            </p>
            <div style="display:flex; gap:0.8rem; flex-wrap:wrap;">
                <a href="#paket-layanan" class="btn btn-yellow">Pilih Paket Layanan ↓</a>
                <a href="#info-pendaftaran" class="btn btn-outline" style="background:rgba(255,255,255,0.12); color:#fff; border-color:rgba(255,255,255,0.4);">Cara Daftar &amp; Masuk LMS</a>
                <a href="#info-lomba-awal" class="btn btn-teal">Lihat Info Lomba</a>
            </div>
        </div>

        <div class="hero-showcase float-anim">
            <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:0.85rem;">
                <span class="badge badge-blue">@gagasin.aja</span>
                <span class="badge badge-yellow">GAGAS. BAHAS. TUNTAS.</span>
            </div>
            <div style="display:flex; align-items:center; gap:1rem; margin-bottom:1rem;">
                <svg width="64" height="64" viewBox="0 0 64 64" fill="none" aria-hidden="true">
                    <rect width="64" height="64" rx="18" fill="#EBF2FF"/>
                    <path d="M20 18H44V28C44 34.6274 38.6274 40 32 40C25.3726 40 20 34.6274 20 28V18Z" fill="#FFD233" stroke="#0A2658" stroke-width="2.5"/>
                    <path d="M20 21H14C14 27 17 30 20 30M44 21H50C50 27 47 30 44 30" stroke="#0A2658" stroke-width="2.5" stroke-linecap="round"/>
                    <path d="M32 40V48M24 48H40" stroke="#0A2658" stroke-width="3" stroke-linecap="round"/>
                </svg>
                <div>
                    <h3 style="color:var(--navy-poster); margin-bottom:0.2rem;">Semua Pembelajaran di Satu LMS</h3>
                    <small style="color:var(--text-muted);">Tanpa grup chat terpisah—materi, revisi, timeline, &amp; chat mentor terpusat rapi.</small>
                </div>
            </div>
            <ul class="facility-list" style="margin-bottom:1rem;">
                <li>Bisa pilih <strong>lebih dari 1 paket</strong> dengan penjumlahan otomatis</li>
                <li>Upload <strong>foto bukti transfer</strong> langsung saat daftar paket</li>
                <li>Akses <strong>Room Chat Mentor</strong> &amp; Forum Kelas setelah divalidasi Admin</li>
                <li>Mode <strong>Individu</strong> maupun <strong>Tim</strong> untuk Kelas One on One</li>
            </ul>
            <% if (navUser == null) { %>
                <div style="display:flex; gap:0.6rem;">
                    <a href="<%= ctx %>/register" class="btn btn-primary" style="flex:1;">Daftar Akun Baru</a>
                    <a href="<%= ctx %>/login" class="btn btn-outline" style="flex:1;">Masuk</a>
                </div>
            <% } else { %>
                <a href="<%= ctx %>/dashboard" class="btn btn-primary" style="width:100%;">Buka Dashboard LMS Saya →</a>
            <% } %>
        </div>
    </div>
</section>

<!-- SECTION 1: PAKET LAYANAN MULTI-PILIH SESUAI POSTER -->
<section id="paket-layanan" class="container">
    <div class="poster-banner-wrap reveal">
        <div class="poster-subtag">PILIH 1 ATAU LEBIH PAKET SEKALIGUS • PENJUMLAHAN OTOMATIS</div><br>
        <div class="poster-pill-title">PAKET LAYANAN GAGASIN.AJA</div>
        <p style="color:var(--text-muted); margin-top:0.85rem;">
            Centang paket yang kamu butuhkan di bawah ini. Kamu boleh memilih <strong>lebih dari 1 paket</strong> sekaligus!
        </p>
    </div>

    <div class="grid-3">
        <!-- 01 PROOFREADING -->
        <div class="pkg-poster-card reveal">
            <div>
                <div class="pkg-header-strip pkg-strip-blue">
                    <div class="pkg-bubble pkg-bubble-blue">01</div>
                    <div>
                        <h3 style="color:var(--blue-poster); font-size:1.15rem;">PROOFREADING</h3>
                        <small style="color:var(--text-muted);">Penyempurnaan naskah ilmiah</small>
                    </div>
                </div>
                <p style="font-size:0.88rem; color:var(--text-muted);">
                    Layanan pemeriksaan dan penyempurnaan naskah untuk membantu meningkatkan kualitas tulisan.
                </p>

                <table class="tier-table">
                    <thead><tr><th>Jumlah Halaman</th><th>Harga</th></tr></thead>
                    <tbody>
                        <tr class="tier-row"><td>Maksimal 7 halaman</td><td>Rp20.000</td></tr>
                        <tr class="tier-row"><td>8 - 12 halaman</td><td>Rp35.000</td></tr>
                        <tr class="tier-row"><td>13 - 15 halaman</td><td>Rp40.000</td></tr>
                        <tr class="tier-row"><td>16 halaman ke atas</td><td>Rp40.000 + Rp1.000/hal</td></tr>
                    </tbody>
                </table>

                <div style="background:var(--blue-tint); padding:0.85rem; border-radius:14px; margin:0.75rem 0;">
                    <label style="font-size:0.82rem; font-weight:800; color:var(--navy-poster); display:block;">
                        Hitung Harga Halaman Naskahmu:
                    </label>
                    <input type="range" id="proofPageRange" min="1" max="40" value="7" style="width:100%; accent-color:var(--blue-poster); margin:0.4rem 0;">
                    <div style="display:flex; gap:0.5rem; align-items:center;">
                        <input type="number" id="proofPageInput" class="form-control" min="1" value="7" style="width:88px; font-weight:800;">
                        <div>
                            <div id="proofPriceResult" style="font-size:1.45rem; font-weight:900; color:var(--blue-poster);">Rp20.000</div>
                            <small id="proofTierNote" style="color:var(--navy-poster); font-weight:700; font-size:0.75rem;">Maksimal 7 halaman • 1x Revisi</small>
                        </div>
                    </div>
                </div>

                <div class="note-box-yellow">
                    <strong>Fasilitas:</strong> 1 kali revisi + Room Chat Mentor Reviewer.<br>
                    <strong>Catatan:</strong> Biaya tambahan Rp1.000 berlaku mulai halaman ke-16.
                </div>
            </div>

            <label style="margin-top:1rem; display:flex; align-items:center; justify-content:center; gap:0.6rem; padding:0.75rem; background:var(--blue-tint); border-radius:14px; cursor:pointer; font-weight:800; color:var(--blue-poster);">
                <input type="checkbox" name="selectedPackages" value="PROOFREADING" style="width:18px; height:18px; accent-color:var(--blue-poster);">
                Pilih Paket Proofreading
            </label>
        </div>

        <!-- 02 KELAS REGULER -->
        <div class="pkg-poster-card reveal">
            <div>
                <div class="pkg-header-strip pkg-strip-yellow">
                    <div class="pkg-bubble pkg-bubble-yellow">02</div>
                    <div>
                        <h3 style="color:#b45309; font-size:1.12rem;">KELAS REGULER / BATCH</h3>
                        <small style="color:#78350f;">Mentoring kelas berkelompok</small>
                    </div>
                </div>
                <p style="font-size:0.88rem; color:var(--text-muted);">
                    Kelas pendampingan esai secara berkelompok dengan materi dan tugas terstruktur untuk membantu peserta mengembangkan gagasan menjadi karya.
                </p>

                <div style="background:var(--blue-poster); color:#fff; padding:0.9rem 1.1rem; border-radius:16px; margin:0.85rem 0; display:flex; justify-content:space-between; align-items:center;">
                    <span style="font-size:1.75rem; font-weight:900;">Rp20.000</span>
                    <span style="font-size:0.85rem; text-align:right; color:#dbeafe;">Per orang<br><strong>Online via LMS</strong></span>
                </div>

                <span class="facility-pill-header">Fasilitas di Gagasin LMS:</span>
                <ul class="facility-list">
                    <li>Pemaparan Materi &amp; Modul Terstruktur</li>
                    <li>Tugas praktik dan pengumpulan (submission)</li>
                    <li>Forum Diskusi Kelas akses lifetime di dalam LMS</li>
                    <li>Lounge Pejuang LMS untuk berbagi gagasan &amp; pengalaman</li>
                </ul>
            </div>

            <label style="margin-top:1rem; display:flex; align-items:center; justify-content:center; gap:0.6rem; padding:0.75rem; background:var(--yellow-soft); border:1.5px solid var(--amber-poster); border-radius:14px; cursor:pointer; font-weight:800; color:#92400e;">
                <input type="checkbox" name="selectedPackages" value="REGULER_BATCH" style="width:18px; height:18px; accent-color:#d97706;">
                Pilih Paket Kelas Reguler
            </label>
        </div>

        <!-- 03 KELAS ONE ON ONE -->
        <div class="pkg-poster-card reveal">
            <div>
                <div class="pkg-header-strip pkg-strip-teal">
                    <div class="pkg-bubble pkg-bubble-teal">03</div>
                    <div>
                        <h3 style="color:var(--teal-poster); font-size:1.15rem;">KELAS ONE ON ONE</h3>
                        <small style="color:#065f46;">Mentoring intensif Individu / Tim</small>
                    </div>
                </div>
                <p style="font-size:0.88rem; color:var(--text-muted);">
                    Program pendampingan intensif secara personal maupun tim untuk membantu peserta menyusun dan menyelesaikan esai hingga tahap submission.
                </p>

                <input type="hidden" id="hiddenOneOnOneMode" value="INDIVIDU">
                <div style="display:grid; grid-template-columns:1fr 1fr; gap:0.55rem; margin:0.85rem 0;">
                    <button type="button" class="btn btn-sm btn-primary" data-oneonone-mode="INDIVIDU">
                        INDIVIDU<br>Rp65.000
                    </button>
                    <button type="button" class="btn btn-sm btn-outline" data-oneonone-mode="TIM">
                        TIM<br>Rp80.000
                    </button>
                </div>
                <div style="font-size:0.82rem; font-weight:800; color:var(--teal-poster); margin-bottom:0.4rem;">
                    Pilihan aktif: <span id="oneOnOnePrice">Rp65.000</span>
                </div>

                <span class="facility-pill-header">Fasilitas Eksklusif LMS:</span>
                <ul class="facility-list">
                    <li><strong>Room Chat Privat</strong> langsung bersama Mentor</li>
                    <li>3 kali pertemuan, masing-masing berdurasi 1 jam</li>
                    <li>Pendampingan hingga tahap submission</li>
                    <li>Penyusunan timeline pengerjaan hingga submission</li>
                    <li>2 kali proofreading naskah</li>
                </ul>
            </div>

            <label style="margin-top:1rem; display:flex; align-items:center; justify-content:center; gap:0.6rem; padding:0.75rem; background:var(--teal-soft); border:1.5px solid var(--teal-poster); border-radius:14px; cursor:pointer; font-weight:800; color:var(--teal-poster);">
                <input type="checkbox" name="selectedPackages" value="ONE_ON_ONE" style="width:18px; height:18px; accent-color:var(--teal-poster);">
                Pilih Paket One on One
            </label>
        </div>
    </div>

    <!-- STICKY SUMMARY PENJUMLAHAN MULTI-PAKET -->
    <div class="sticky-cart-bar">
        <div>
            <small style="color:var(--yellow-poster); font-weight:800; text-transform:uppercase;">Ringkasan Pilihan Paketmu</small>
            <div id="multiSelectedSummary" style="font-weight:700; font-size:0.95rem;">Belum ada paket dipilih</div>
        </div>
        <div style="display:flex; align-items:center; gap:0.85rem; flex-wrap:wrap;">
            <input type="text" id="multiPromoInput" class="form-control" style="width:180px; padding:0.48rem 0.75rem; font-size:0.85rem;" placeholder="Promo: PEJUANG10">
            <div style="text-align:right;">
                <small style="color:#bfdbfe; display:block;">Total Penjumlahan</small>
                <strong id="multiTotalDisplay" style="font-size:1.45rem; color:var(--yellow-poster);">Rp0</strong>
            </div>
            <a id="landingProceedBtn" data-base-href="<%= checkoutBase %>" href="<%= checkoutBase %>" class="btn btn-yellow">
                Lanjut Pendaftaran &amp; Upload Foto Bukti →
            </a>
        </div>
    </div>
</section>

<!-- SECTION 2: INFO PENDAFTARAN PAKET & ALUR LMS -->
<section id="info-pendaftaran" class="container">
    <div class="poster-banner-wrap reveal">
        <span class="poster-subtag">INFO PENDAFTARAN &amp; CARA MASUK GAGASIN LMS</span>
        <h2 style="font-size:1.85rem; color:var(--navy-poster);">4 Langkah Mudah Mulai Belajar</h2>
    </div>

    <div class="grid-4">
        <div class="card card-hover reveal">
            <span class="badge badge-blue">LANGKAH 1</span>
            <h4 style="margin:0.6rem 0 0.35rem; color:var(--navy-poster);">Daftar Akun &amp; Pilih Paket</h4>
            <p style="font-size:0.86rem; color:var(--text-muted);">
                Daftar cepat (Pelajar/Mahasiswa), centang 1 atau lebih paket yang diinginkan, pilih Individu atau Tim jika ikut One on One.
            </p>
        </div>
        <div class="card card-hover reveal">
            <span class="badge badge-yellow">LANGKAH 2</span>
            <h4 style="margin:0.6rem 0 0.35rem; color:var(--navy-poster);">Upload Foto Bukti Transfer</h4>
            <p style="font-size:0.86rem; color:var(--text-muted);">
                Transfer sesuai total penjumlahan paket ke QRIS / Rekening resmi Gagasin.Aja, lalu langsung unggah foto bukti transfernya.
            </p>
        </div>
        <div class="card card-hover reveal">
            <span class="badge badge-teal">LANGKAH 3</span>
            <h4 style="margin:0.6rem 0 0.35rem; color:var(--navy-poster);">Validasi oleh Tim Admin</h4>
            <p style="font-size:0.86rem; color:var(--text-muted);">
                Admin mengecek foto bukti pembayaranmu dan menugaskan Mentor pendamping yang sesuai bidang lombamu.
            </p>
        </div>
        <div class="card card-hover reveal">
            <span class="badge badge-green">LANGKAH 4</span>
            <h4 style="margin:0.6rem 0 0.35rem; color:var(--navy-poster);">Akses LMS &amp; Chat Mentor</h4>
            <p style="font-size:0.86rem; color:var(--text-muted);">
                Kelas LMS terbuka otomatis: akses Modul, Ruang Proofreading, Jadwal &amp; Timeline, serta Room Chat langsung bersama Mentor!
            </p>
        </div>
    </div>
</section>

<!-- SECTION 3: INFO KOMPETISI LOMBA DI HALAMAN AWAL -->
<section id="info-lomba-awal" class="container">
    <div class="card reveal">
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem; margin-bottom:1.25rem;">
            <div>
                <span class="badge badge-blue">RADAR LOMBA GAGASIN.AJA</span>
                <h2 style="color:var(--navy-poster); margin-top:0.3rem;">Info Lomba Esai Terbuka (Pelajar &amp; Mahasiswa)</h2>
            </div>
            <div style="display:flex; gap:0.5rem; flex-wrap:wrap;">
                <a href="<%= ctx %>/competitions?level=PELAJAR" class="btn btn-sm btn-outline">Khusus Pelajar</a>
                <a href="<%= ctx %>/competitions?level=MAHASISWA" class="btn btn-sm btn-outline">Khusus Mahasiswa</a>
                <a href="<%= ctx %>/competitions?freeOnly=true" class="btn btn-sm btn-yellow">Lomba Gratis</a>
                <a href="<%= ctx %>/competitions" class="btn btn-sm btn-primary">Lihat Semua →</a>
            </div>
        </div>

        <div class="grid-3">
            <% if (comps != null && !comps.isEmpty()) {
                   int limit = Math.min(3, comps.size());
                   for (int i = 0; i < limit; i++) {
                       Competition c = comps.get(i); %>
                <div style="padding:1.15rem; border:2px solid var(--border-card); border-radius:16px; background:var(--bg-cream);">
                    <div style="display:flex; justify-content:space-between; gap:0.4rem; margin-bottom:0.5rem;">
                        <span class="badge badge-blue"><%= c.getTargetLevel() %></span>
                        <span class="badge badge-teal"><%= c.getScopeLevel() %></span>
                    </div>
                    <h4 style="color:var(--navy-poster); margin-bottom:0.35rem;"><%= CurrencyUtil.escapeHtml(c.getTitle()) %></h4>
                    <p style="font-size:0.84rem; color:var(--text-muted); margin-bottom:0.75rem;">
                        <strong>Penyelenggara:</strong> <%= CurrencyUtil.escapeHtml(c.getOrganizer()) %><br>
                        <strong>Biaya:</strong> <%= c.getFee() <= 0 ? "GRATIS" : CurrencyUtil.formatIDR(c.getFee()) %><br>
                        <strong>Deadline:</strong> <%= c.getDeadline() %>
                    </p>
                    <a href="<%= CurrencyUtil.escapeHtml(c.getOfficialUrl()) %>" target="_blank" class="btn btn-sm btn-primary">Info Resmi ↗</a>
                </div>
            <%     }
               } else { %>
                <p style="color:var(--text-muted);">Belum ada data lomba tersedia.</p>
            <% } %>
        </div>
    </div>
</section>

<%@ include file="partials/footer.jspf" %>
