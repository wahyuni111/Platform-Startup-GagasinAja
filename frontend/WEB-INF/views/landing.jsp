<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.gagasinaja.model.Competition, com.gagasinaja.util.CurrencyUtil" %>
<%@ include file="partials/header.jspf" %>
<%
    String dbWarning = (String) request.getAttribute("dbWarning");
    List<Competition> comps = (List<Competition>) request.getAttribute("competitions");
    String checkoutBase = ctx + "/orders";
%>

<% if (dbWarning != null) { %>
<div class="flash-container">
    <div class="alert alert-error" role="alert">
        <span><strong>Peringatan Database:</strong> <%= CurrencyUtil.escapeHtml(dbWarning) %></span>
    </div>
</div>
<% } %>

<section class="hero-editorial">
    <div class="hero-poster-decor" aria-hidden="true">
        <!-- Top-left: Cobalt Blue poster wave -->
        <svg class="hero-decor-svg hero-decor-tl" viewBox="0 0 240 220" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M0 0H218C186 42 138 38 110 82C86 120 82 178 0 206V0Z" fill="#1652D8"/>
        </svg>

        <!-- Top-right: Marigold Gold poster lobe + brand spark ticks -->
        <svg class="hero-decor-svg hero-decor-tr" viewBox="0 0 260 130" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M18 0H260V74C212 82 152 76 102 54C64 38 38 24 18 0Z" fill="#F5B71A"/>
            <path d="M196 92L210 80M206 108L224 104M180 84L184 68" stroke="#1652D8" stroke-width="4.5" stroke-linecap="round"/>
        </svg>

        <!-- Bottom-left: Teal poster wave + subtle sky arc + dot accent -->
        <svg class="hero-decor-svg hero-decor-bl" viewBox="0 0 260 220" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="40" cy="140" r="54" fill="#E3EEFF"/>
            <path d="M0 108C46 104 88 122 126 146C166 172 198 192 238 220H0V108Z" fill="#0E9F8E"/>
            <g class="hero-decor-dots" fill="#93B4F5">
                <circle cx="24" cy="24" r="3.5"/><circle cx="40" cy="24" r="3.5"/><circle cx="56" cy="24" r="3.5"/>
                <circle cx="24" cy="40" r="3.5"/><circle cx="40" cy="40" r="3.5"/><circle cx="56" cy="40" r="3.5"/>
                <circle cx="24" cy="56" r="3.5"/><circle cx="40" cy="56" r="3.5"/><circle cx="56" cy="56" r="3.5"/>
            </g>
        </svg>

        <!-- Bottom-right: Poster Rose wave + Marigold dashed arc + 3 Cobalt spark ticks -->
        <svg class="hero-decor-svg hero-decor-br" viewBox="0 0 280 230" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M98 226C124 196 144 176 158 142C176 98 214 58 276 42" stroke="#F5B71A" stroke-width="4.5" stroke-linecap="round" stroke-dasharray="10 10"/>
            <path d="M280 62C224 72 196 116 178 164C164 198 134 218 96 230H280V62Z" fill="#F0438C"/>
            <path d="M126 152L110 140M116 168L98 166M126 184L112 194" stroke="#1652D8" stroke-width="4.5" stroke-linecap="round"/>
        </svg>
    </div>

    <div class="hero-grid">
        <div>
            <div class="hero-kicker">
                <span class="hero-kicker-mark" aria-hidden="true"></span>
                <span>Bongkar Strategi Esai Nasional dan Internasional</span>
            </div>
            <h1>Pendampingan Esai Ilmiah hingga <em>Siap Submit</em></h1>
            <p class="hero-desc">
                Program bimbingan esai terstruktur untuk pelajar SMA/SMK/MA dan mahasiswa.
                Pilih satu atau gabungan paket layanan, unggah bukti transfer, lalu akses materi,
                ruang revisi, jadwal mentoring, dan chat mentor langsung di Gagasin LMS.
            </p>
            <div class="hero-actions">
                <a href="#paket-layanan" class="btn btn-primary">Pilih Paket Layanan</a>
                <a href="#info-pendaftaran" class="btn btn-outline">Alur Pendaftaran LMS</a>
                <a href="<%= ctx %>/competitions" class="btn btn-yellow">Lihat Radar Lomba</a>
            </div>
            <div class="hero-meta-strip">
                <div class="hero-meta-item">
                    <strong>Mulai Rp20.000</strong>
                    <span>Proofreading &amp; Kelas Reguler</span>
                </div>
                <div class="hero-meta-item">
                    <strong>Individu atau Tim</strong>
                    <span>Tersedia untuk One on One</span>
                </div>
                <div class="hero-meta-item">
                    <strong>Satu Ruang LMS</strong>
                    <span>Materi, Revisi &amp; Chat Mentor</span>
                </div>
            </div>
        </div>

        <aside class="hero-poster-panel" aria-label="Ringkasan Paket Layanan Gagasin.Aja">
            <div class="hero-panel-top">
                <div>
                    <strong style="font-family:var(--font-display); font-size:1.08rem; color:var(--navy);">Ringkasan 3 Layanan Utama</strong>
                    <div style="font-size:0.82rem; color:var(--text-muted);">Bisa digabung dalam satu pesanan</div>
                </div>
                <span class="badge badge-navy">GAGAS. BAHAS. TUNTAS.</span>
            </div>

            <div class="hero-service-preview">
                <div class="hero-service-row">
                    <div class="hero-service-left">
                        <span class="pkg-bubble pkg-bubble-sm pkg-bubble-blue" aria-hidden="true">01</span>
                        <div>
                            <div class="hero-service-title">Proofreading Naskah</div>
                            <div class="hero-service-sub">Sesuai jumlah halaman, 1x revisi</div>
                        </div>
                    </div>
                    <div class="hero-service-price">Rp20.000+</div>
                </div>
                <div class="hero-service-row">
                    <div class="hero-service-left">
                        <span class="pkg-bubble pkg-bubble-sm pkg-bubble-yellow" aria-hidden="true">02</span>
                        <div>
                            <div class="hero-service-title">Kelas Reguler / Batch</div>
                            <div class="hero-service-sub">Materi, tugas &amp; forum lifetime</div>
                        </div>
                    </div>
                    <div class="hero-service-price">Rp20.000</div>
                </div>
                <div class="hero-service-row">
                    <div class="hero-service-left">
                        <span class="pkg-bubble pkg-bubble-sm pkg-bubble-teal" aria-hidden="true">03</span>
                        <div>
                            <div class="hero-service-title">Kelas One on One</div>
                            <div class="hero-service-sub">3x sesi @1 jam, timeline, 2x proofreading</div>
                        </div>
                    </div>
                    <div class="hero-service-price">Rp65rb / 80rb</div>
                </div>
            </div>

            <% if (navUser == null) { %>
                <div style="display:flex; gap:0.6rem; flex-wrap:wrap;">
                    <a href="<%= ctx %>/register" class="btn btn-navy" style="flex:1;">Daftar Akun Baru</a>
                    <a href="<%= ctx %>/login" class="btn btn-outline" style="flex:1;">Masuk Akun</a>
                </div>
            <% } else { %>
                <a href="<%= ctx %>/dashboard" class="btn btn-navy" style="width:100%;">Buka Dashboard LMS Saya</a>
            <% } %>
        </aside>
    </div>

    <div class="hero-bottom-cue">
        <a href="#paket-layanan" class="hero-scroll-link">
            <span>Lihat 3 Paket Layanan</span>
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none" aria-hidden="true">
                <path d="M4 6.5L8 10.5L12 6.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
        </a>
    </div>
</section>

<!-- SECTION 1: PAKET LAYANAN INTERAKTIF SESUAI POSTER -->
<section id="paket-layanan" class="container packages-section">
    <div class="section-header-center">
        <div class="poster-pill-title">PAKET LAYANAN GAGASIN.AJA</div>
        <p class="section-subtitle">
            Pilih pendampingan yang sesuai dengan kebutuhanmu. Kamu dapat mencentang satu atau lebih paket sekaligus untuk dihitung otomatis.
        </p>
    </div>

    <div class="grid-3">
        <!-- 01 PROOFREADING -->
        <article class="pkg-poster-card" data-tier="proofreading">
            <div>
                <div class="pkg-header-strip pkg-strip-blue">
                    <div class="pkg-bubble pkg-bubble-blue" aria-hidden="true">01</div>
                    <div>
                        <h2 style="font-size:1.18rem; color:var(--cobalt-hover);">PROOFREADING</h2>
                        <p style="font-size:0.82rem; color:var(--text-muted);">Pemeriksaan &amp; penyempurnaan naskah</p>
                    </div>
                </div>
                <p class="pkg-desc">
                    Layanan pemeriksaan struktur argumen, EYD, dan penyempurnaan naskah untuk membantu meningkatkan kualitas tulisan ilmiah.
                </p>

                <table class="tier-table">
                    <thead>
                        <tr>
                            <th>Jumlah Halaman</th>
                            <th>Harga</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr class="tier-row"><td>Maksimal 7 halaman</td><td>Rp20.000</td></tr>
                        <tr class="tier-row"><td>8 sampai 12 halaman</td><td>Rp35.000</td></tr>
                        <tr class="tier-row"><td>13 sampai 15 halaman</td><td>Rp40.000</td></tr>
                        <tr class="tier-row"><td>16 halaman ke atas</td><td>Rp40.000 + Rp1.000/hal</td></tr>
                    </tbody>
                </table>

                <div class="calc-box">
                    <label for="proofPageInput" class="calc-box-label">Simulasi Harga Jumlah Halaman:</label>
                    <input type="range" id="proofPageRange" class="calc-range" min="1" max="40" value="7" aria-label="Slider jumlah halaman naskah">
                    <div class="calc-row">
                        <input type="number" id="proofPageInput" class="form-control" min="1" value="7" inputmode="numeric" style="width:86px; font-weight:700;">
                        <div>
                            <div id="proofPriceResult" class="calc-price-val">Rp20.000</div>
                            <div id="proofTierNote" style="font-size:0.78rem; font-weight:600; color:var(--text-muted);">Maksimal 7 halaman (1x Revisi)</div>
                        </div>
                    </div>
                </div>

                <div class="note-box-yellow">
                    <strong>Fasilitas:</strong> 1 kali revisi dan akses Room Chat Reviewer.<br>
                    <strong>Catatan:</strong> Biaya tambahan Rp1.000 berlaku mulai halaman ke-16.
                </div>
            </div>

            <label class="pkg-select-label">
                <input type="checkbox" name="selectedPackages" value="PROOFREADING">
                <span>Pilih Paket Proofreading</span>
            </label>
        </article>

        <!-- 02 KELAS REGULER -->
        <article class="pkg-poster-card" data-tier="reguler">
            <div>
                <div class="pkg-header-strip pkg-strip-yellow">
                    <div class="pkg-bubble pkg-bubble-yellow" aria-hidden="true">02</div>
                    <div>
                        <h2 style="font-size:1.15rem; color:var(--gold-ink);">KELAS REGULER / BATCH</h2>
                        <p style="font-size:0.82rem; color:var(--gold-ink);">Mentoring kelas berkelompok</p>
                    </div>
                </div>
                <p class="pkg-desc">
                    Kelas pendampingan esai secara berkelompok dengan materi dan tugas terstruktur untuk membantu peserta mengembangkan gagasan menjadi karya.
                </p>

                <div class="price-highlight-box">
                    <span class="price-highlight-amount">Rp20.000</span>
                    <span class="price-highlight-meta">Per orang<br><strong>Online via LMS</strong></span>
                </div>

                <span class="facility-pill-header">Fasilitas:</span>
                <ul class="facility-list">
                    <li>Pemaparan materi dan modul penulisan terstruktur</li>
                    <li>Tugas praktik dan pengumpulan draf (submission)</li>
                    <li>Forum diskusi kelas dengan akses lifetime di LMS</li>
                    <li>Grup Pejuang LMS untuk berbagi informasi dan pengalaman</li>
                </ul>
            </div>

            <label class="pkg-select-label">
                <input type="checkbox" name="selectedPackages" value="REGULER_BATCH">
                <span>Pilih Paket Kelas Reguler</span>
            </label>
        </article>

        <!-- 03 KELAS ONE ON ONE -->
        <article class="pkg-poster-card" data-tier="oneonone">
            <div>
                <div class="pkg-header-strip pkg-strip-teal">
                    <div class="pkg-bubble pkg-bubble-teal" aria-hidden="true">03</div>
                    <div>
                        <h2 style="font-size:1.18rem; color:var(--teal-hover);">KELAS ONE ON ONE</h2>
                        <p style="font-size:0.82rem; color:var(--teal-hover);">Pendampingan intensif personal atau tim</p>
                    </div>
                </div>
                <p class="pkg-desc">
                    Program pendampingan intensif secara personal maupun tim untuk menyusun, merevisi, dan menyelesaikan esai hingga tahap submission.
                </p>

                <input type="hidden" id="hiddenOneOnOneMode" value="INDIVIDU">
                <div class="mode-switch-grid" role="group" aria-label="Pilih mode Kelas One on One">
                    <button type="button" class="btn btn-primary mode-switch-btn" data-oneonone-mode="INDIVIDU" aria-pressed="true">
                        <small>INDIVIDU</small>
                        <span>Rp65.000</span>
                    </button>
                    <button type="button" class="btn btn-outline mode-switch-btn" data-oneonone-mode="TIM" aria-pressed="false">
                        <small>TIM</small>
                        <span>Rp80.000</span>
                    </button>
                </div>
                <div style="font-size:0.84rem; font-weight:700; color:var(--teal-hover); margin-bottom:0.5rem;">
                    Tarif aktif: <span id="oneOnOnePrice">Rp65.000</span>
                </div>

                <span class="facility-pill-header">Fasilitas:</span>
                <ul class="facility-list">
                    <li>Room Chat Privat pendampingan langsung bersama Mentor</li>
                    <li>3 kali pertemuan, masing-masing berdurasi 1 jam</li>
                    <li>Pendampingan terarah hingga tahap submission lomba</li>
                    <li>Penyusunan timeline pengerjaan hingga submission</li>
                    <li>2 kali proofreading naskah</li>
                </ul>
            </div>

            <label class="pkg-select-label">
                <input type="checkbox" name="selectedPackages" value="ONE_ON_ONE">
                <span>Pilih Paket One on One</span>
            </label>
        </article>
    </div>

    <!-- DOCKED SUMMARY PENJUMLAHAN MULTI-PAKET -->
    <div class="sticky-cart-bar" role="region" aria-label="Ringkasan Pilihan Paket">
        <div class="sticky-cart-info">
            <span class="sticky-cart-kicker">Ringkasan Pilihan Paketmu</span>
            <div id="multiSelectedSummary" class="sticky-cart-list">Belum ada paket dipilih. Centang minimal 1 paket di atas.</div>
        </div>
        <div class="sticky-cart-controls">
            <label for="multiPromoInput" class="sr-only">Kode Promo</label>
            <input type="text" id="multiPromoInput" class="sticky-promo-input" placeholder="Promo: PEJUANG10">
            <div class="sticky-total-box">
                <span class="sticky-total-label">Total Estimasi</span>
                <strong id="multiTotalDisplay" class="sticky-total-amount">Rp0</strong>
            </div>
            <a id="landingProceedBtn" data-base-href="<%= checkoutBase %>" href="<%= checkoutBase %>" class="btn btn-yellow">
                Lanjut Pendaftaran
            </a>
        </div>
    </div>
</section>

<!-- SECTION 2: ALUR PENDAFTARAN (EDITORIAL HORIZONTAL TIMELINE) -->
<section id="info-pendaftaran" class="workflow-band">
    <div class="container" style="padding-top:0; padding-bottom:0;">
        <div class="section-header">
            <h2 class="section-title">Alur Pendaftaran ke Gagasin LMS</h2>
            <p class="section-subtitle">Empat tahap dari pemilihan paket sampai ruang belajar dan chat mentor aktif.</p>
        </div>

        <div class="workflow-grid">
            <div class="workflow-step">
                <div class="workflow-num">01</div>
                <h3>Buat Akun dan Pilih Paket</h3>
                <p>Daftar sebagai Pelajar atau Mahasiswa, lalu centang satu atau gabungan paket layanan yang kamu perlukan.</p>
            </div>
            <div class="workflow-step">
                <div class="workflow-num">02</div>
                <h3>Unggah Bukti Transfer</h3>
                <p>Lakukan transfer sesuai total tagihan ke rekening atau QRIS resmi Gagasin.Aja, lalu unggah foto buktinya.</p>
            </div>
            <div class="workflow-step">
                <div class="workflow-num">03</div>
                <h3>Validasi Tim Admin</h3>
                <p>Admin memeriksa foto bukti pembayaran dan menetapkan mentor pendamping sesuai bidang lombamu.</p>
            </div>
            <div class="workflow-step">
                <div class="workflow-num">04</div>
                <h3>Belajar di Ruang LMS</h3>
                <p>Akses modul esai, unggah draf proofreading, atur timeline, dan berdiskusi di Room Chat Mentor.</p>
            </div>
        </div>
    </div>
</section>

<!-- SECTION 3: INFO KOMPETISI LOMBA (EDITORIAL DIRECTORY LIST) -->
<section id="info-lomba-awal" class="container">
    <div class="comp-toolbar">
        <div>
            <h2 class="section-title">Info Lomba Esai Terbuka</h2>
            <p class="section-subtitle">Daftar kompetisi nasional dan internasional yang siap kamu ikuti bersama mentor.</p>
        </div>
        <div class="comp-chips">
            <a href="<%= ctx %>/competitions?level=PELAJAR" class="btn btn-sm btn-outline">Pelajar</a>
            <a href="<%= ctx %>/competitions?level=MAHASISWA" class="btn btn-sm btn-outline">Mahasiswa</a>
            <a href="<%= ctx %>/competitions?freeOnly=true" class="btn btn-sm btn-yellow">Lomba Gratis</a>
            <a href="<%= ctx %>/competitions" class="btn btn-sm btn-navy">Semua Lomba</a>
        </div>
    </div>

    <% if (comps != null && !comps.isEmpty()) { %>
        <div class="comp-row-list">
            <% int limit = Math.min(4, comps.size());
               for (int i = 0; i < limit; i++) {
                   Competition c = comps.get(i); %>
                <div class="comp-row">
                    <div>
                        <div style="display:flex; gap:0.45rem; flex-wrap:wrap; margin-bottom:0.45rem;">
                            <span class="badge badge-blue"><%= c.getTargetLevel() %></span>
                            <span class="badge badge-teal"><%= c.getScopeLevel() %></span>
                            <% if (c.getFee() <= 0) { %>
                                <span class="badge badge-green">Gratis</span>
                            <% } %>
                        </div>
                        <h3 style="font-size:1.08rem; margin-bottom:0.2rem;"><%= CurrencyUtil.escapeHtml(c.getTitle()) %></h3>
                        <p style="font-size:0.86rem; color:var(--text-muted);"><%= CurrencyUtil.escapeHtml(c.getOrganizer()) %></p>
                    </div>
                    <div class="comp-row-meta">
                        <div><strong>Biaya:</strong> <%= c.getFee() <= 0 ? "Gratis" : CurrencyUtil.formatIDR(c.getFee()) %></div>
                        <div><strong>Deadline:</strong> <%= c.getDeadline() %></div>
                    </div>
                    <div>
                        <a href="<%= CurrencyUtil.escapeHtml(c.getOfficialUrl()) %>" target="_blank" rel="noopener noreferrer" class="btn btn-sm btn-outline">Buka Info Resmi</a>
                    </div>
                </div>
            <% } %>
        </div>
    <% } else { %>
        <div class="empty-state">
            <h3>Belum Ada Data Lomba</h3>
            <p>Daftar kompetisi akan muncul di sini setelah tim admin menambahkan jadwal lomba terbaru.</p>
            <a href="<%= ctx %>/competitions" class="btn btn-outline btn-sm">Cek Halaman Lomba</a>
        </div>
    <% } %>
</section>

<%@ include file="partials/footer.jspf" %>
