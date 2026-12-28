<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Arrays, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    List<Order> orders = (List<Order>) request.getAttribute("orders");
    List<EssayTeam> teams = (List<EssayTeam>) request.getAttribute("teams");
    List<Mentor> mentors = (List<Mentor>) request.getAttribute("mentors");

    String pkgsRaw = request.getParameter("pkgs");
    if (pkgsRaw == null || pkgsRaw.trim().isEmpty()) {
        pkgsRaw = request.getParameter("pkg") != null ? request.getParameter("pkg") : "REGULER_BATCH";
    }
    List<String> preselected = Arrays.asList(pkgsRaw.toUpperCase().split(","));
    String selectedMode = request.getParameter("mode") != null ? request.getParameter("mode") : "INDIVIDU";
    String selectedPages = request.getParameter("pages") != null ? request.getParameter("pages") : "7";
    String selectedPromo = request.getParameter("promo") != null ? request.getParameter("promo") : "";
%>

<div class="container">
    <div class="page-header">
        <div>
            <h1>Pendaftaran Paket &amp; Validasi Pembayaran</h1>
            <p class="page-lead">Pilih satu atau gabungan paket, lalu unggah foto bukti transfer untuk mengaktifkan akses LMS.</p>
        </div>
    </div>

    <% if ("STUDENT".equals(navUser.getRoleName())) { %>
    <form method="post" action="<%= ctx %>/orders" enctype="multipart/form-data" class="grid-2" style="margin-bottom:2rem; align-items:start;">
        <input type="hidden" name="action" value="create">
        <input type="hidden" id="hiddenOneOnOneMode" name="participationMode" value="<%= CurrencyUtil.escapeHtml(selectedMode) %>">

        <!-- KIRI: PILIH PAKET -->
        <section class="card card-elevated">
            <h2 style="font-size:1.25rem; margin-bottom:1rem;">1. Pilih Paket Layanan</h2>

            <div class="checkout-pkg-option">
                <label class="checkout-pkg-head" for="chkProofreading">
                    <span class="checkout-pkg-left">
                        <input type="checkbox" id="chkProofreading" name="selectedPackages" value="PROOFREADING" <%= preselected.contains("PROOFREADING") ? "checked" : "" %> style="accent-color:var(--cobalt);">
                        <span>
                            <strong style="color:var(--cobalt-hover); display:block;">01. Proofreading (1x Revisi)</strong>
                            <span style="font-size:0.84rem; color:var(--text-muted);">Tarif menyesuaikan jumlah halaman naskah (mulai Rp20.000)</span>
                        </span>
                    </span>
                    <strong id="proofPriceResult" style="color:var(--cobalt); white-space:nowrap;">Rp20.000</strong>
                </label>

                <div id="checkoutPageWrap" style="margin-top:0.85rem; padding-top:0.75rem; border-top:1px solid var(--border-subtle);">
                    <label for="proofPageInput" style="font-size:0.84rem; font-weight:700; color:var(--navy); display:block; margin-bottom:0.35rem;">Jumlah Halaman Naskah</label>
                    <div class="calc-row">
                        <input type="range" id="proofPageRange" class="calc-range" min="1" max="40" value="<%= CurrencyUtil.escapeHtml(selectedPages) %>" style="flex:1; margin:0;" aria-label="Slider jumlah halaman">
                        <input type="number" id="proofPageInput" name="pageCount" inputmode="numeric" class="form-control" min="1" value="<%= CurrencyUtil.escapeHtml(selectedPages) %>" style="width:88px;">
                    </div>
                    <div id="proofTierNote" style="font-size:0.8rem; font-weight:600; color:var(--text-muted); margin-top:0.35rem;"></div>
                </div>
            </div>

            <div class="checkout-pkg-option">
                <label class="checkout-pkg-head" for="chkReguler">
                    <span class="checkout-pkg-left">
                        <input type="checkbox" id="chkReguler" name="selectedPackages" value="REGULER_BATCH" <%= preselected.contains("REGULER_BATCH") ? "checked" : "" %> style="accent-color:var(--gold-hover);">
                        <span>
                            <strong style="color:var(--gold-ink); display:block;">02. Kelas Reguler / Batch (LMS)</strong>
                            <span style="font-size:0.84rem; color:var(--text-muted);">Materi terstruktur, tugas praktik, forum diskusi lifetime</span>
                        </span>
                    </span>
                    <strong style="color:var(--gold-ink); white-space:nowrap;">Rp20.000</strong>
                </label>
            </div>

            <div class="checkout-pkg-option">
                <label class="checkout-pkg-head" for="chkOneOnOne">
                    <span class="checkout-pkg-left">
                        <input type="checkbox" id="chkOneOnOne" name="selectedPackages" value="ONE_ON_ONE" <%= preselected.contains("ONE_ON_ONE") ? "checked" : "" %> style="accent-color:var(--teal);">
                        <span>
                            <strong style="color:var(--teal-hover); display:block;">03. Kelas One on One Mentoring</strong>
                            <span style="font-size:0.84rem; color:var(--text-muted);">Room Chat Privat, 3x sesi @1 jam, timeline, 2x proofreading</span>
                        </span>
                    </span>
                    <strong id="oneOnOnePrice" style="color:var(--teal-hover); white-space:nowrap;"><%= "TIM".equals(selectedMode) ? "Rp80.000" : "Rp65.000" %></strong>
                </label>

                <div class="mode-switch-grid" style="margin-top:0.85rem; margin-bottom:0;" role="group" aria-label="Mode One on One">
                    <button type="button" class="btn btn-sm <%= !"TIM".equals(selectedMode) ? "btn-primary" : "btn-outline" %>" data-oneonone-mode="INDIVIDU" aria-pressed="<%= !"TIM".equals(selectedMode) %>">Individu (Rp65.000)</button>
                    <button type="button" class="btn btn-sm <%= "TIM".equals(selectedMode) ? "btn-teal" : "btn-outline" %>" data-oneonone-mode="TIM" aria-pressed="<%= "TIM".equals(selectedMode) %>">Tim (Rp80.000)</button>
                </div>

                <div id="checkoutTeamWrap" class="surface-subtle" style="margin-top:0.85rem; display:none;">
                    <div class="form-group">
                        <label for="teamNameInput">Nama Tim Lomba</label>
                        <input type="text" id="teamNameInput" name="teamName" class="form-control" placeholder="Masukkan nama tim lomba">
                    </div>
                    <div class="form-group" style="margin-bottom:0;">
                        <label for="memberNamesInput">Nama Anggota Tim Lain (pisahkan koma)</label>
                        <input type="text" id="memberNamesInput" name="memberNamesCsv" class="form-control" placeholder="Nama anggota 1, Nama anggota 2">
                    </div>
                </div>
            </div>

            <div class="checkout-summary-box dark-surface">
                <div style="min-width:0; flex:1 1 200px;">
                    <span class="sticky-cart-kicker">Penjumlahan Paket Terpilih</span>
                    <div id="multiSelectedSummary" style="font-size:0.88rem; color:#e2e8f0; margin-top:0.15rem;">-</div>
                </div>
                <strong id="multiTotalDisplay" class="sticky-total-amount">Rp0</strong>
            </div>
        </section>

        <!-- KANAN: PEMBAYARAN & UPLOAD FOTO -->
        <section class="card card-elevated">
            <h2 style="font-size:1.25rem; margin-bottom:1rem;">2. Pembayaran &amp; Bukti Transfer</h2>

            <div class="note-box-yellow" style="margin-bottom:1.1rem;">
                <strong>Rekening Resmi Gagasin.Aja:</strong><br>
                BCA: <strong>1234-567-890</strong> a.n. Gagasin Aja Edu<br>
                QRIS / DANA / GoPay: <strong>0812-3456-7890</strong> (Gagasin.Aja)
            </div>

            <div class="form-inline-row">
                <div class="form-group">
                    <label for="payMethodSelect">Metode Transfer</label>
                    <select id="payMethodSelect" name="paymentMethod" class="form-control">
                        <option value="QRIS">QRIS Gagasin.Aja</option>
                        <option value="TRANSFER_BCA">Transfer Bank BCA</option>
                        <option value="TRANSFER_BRI">Transfer Bank BRI</option>
                        <option value="EWALLET_DANA">DANA / GoPay / OVO</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="multiPromoInput">Kode Promo (Opsional)</label>
                    <input type="text" id="multiPromoInput" name="promoCode" class="form-control" value="<%= CurrencyUtil.escapeHtml(selectedPromo) %>" placeholder="PEJUANG10 atau GAGASIN5K">
                </div>
            </div>

            <div class="form-group">
                <label for="proofPhotoInput">Foto Bukti Transfer (JPG / PNG / WEBP)</label>
                <label class="photo-upload-drop" for="proofPhotoInput">
                    <strong style="color:var(--cobalt-hover); display:block;">Pilih Foto Bukti Transfer dari Perangkat</strong>
                    <span id="proofPhotoName" style="font-size:0.84rem; color:var(--text-muted); display:block; margin-top:0.2rem;">Maksimal 6 MB. Pratinjau muncul di bawah setelah file dipilih.</span>
                    <input type="file" id="proofPhotoInput" name="proofPhoto" accept="image/*" required class="sr-only">
                    <img id="proofPhotoPreview" class="photo-preview-img" alt="Pratinjau foto bukti transfer">
                </label>
            </div>

            <div class="form-group">
                <label for="orderNotesInput">Catatan / Target Lomba (Opsional)</label>
                <input type="text" id="orderNotesInput" name="notes" class="form-control" placeholder="Contoh: Target lomba esai nasional bulan depan">
            </div>

            <button type="submit" class="btn btn-primary" style="width:100%;">Kirim Pesanan &amp; Bukti Transfer</button>
        </section>
    </form>

    <% if (teams != null && !teams.isEmpty()) { %>
    <section class="card" style="margin-bottom:2rem;">
        <h2 style="font-size:1.25rem; margin-bottom:1rem;">Daftar Tim Esai Saya</h2>
        <div class="grid-3">
            <% for (EssayTeam t : teams) { %>
                <div class="surface-subtle" style="border:1px solid var(--border-subtle);">
                    <div style="display:flex; justify-content:space-between; align-items:center; gap:0.5rem;">
                        <strong style="color:var(--navy);"><%= CurrencyUtil.escapeHtml(t.getTeamName()) %></strong>
                        <form method="post" action="<%= ctx %>/orders" onsubmit="return confirm('Bubarkan tim ini? Akun anggota tetap aman.');">
                            <input type="hidden" name="action" value="delete_team">
                            <input type="hidden" name="teamId" value="<%= t.getTeamId() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Bubarkan</button>
                        </form>
                    </div>
                    <ul class="facility-list" style="margin:0.65rem 0 0;">
                        <% for (EssayTeam.TeamMember m : t.getMembers()) { %>
                            <li><%= CurrencyUtil.escapeHtml(m.getMemberName()) %></li>
                        <% } %>
                    </ul>
                </div>
            <% } %>
        </div>
    </section>
    <% } %>
    <% } %>

    <!-- TABEL RIWAYAT ORDER -->
    <section class="card">
        <h2 style="font-size:1.25rem; margin-bottom:1rem;">Riwayat Pesanan &amp; Foto Bukti Transfer</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Invoice &amp; Peserta</th>
                        <th>Paket Terpilih</th>
                        <th>Total</th>
                        <th>Foto Bukti Bayar</th>
                        <th>Status &amp; Aksi</th>
                    </tr>
                </thead>
                <tbody>
                <% if (orders != null && !orders.isEmpty()) {
                       for (Order o : orders) {
                           Payment pay = o.getPayment();
                           String pStatus = pay != null ? pay.getPaymentStatus() : "PENDING"; %>
                    <tr>
                        <td>
                            <code><%= o.getOrderId() %></code>
                            <div style="font-weight:700; color:var(--navy); margin-top:0.2rem;"><%= CurrencyUtil.escapeHtml(o.getStudentName()) %></div>
                            <% if (o.getTeamName() != null) { %>
                                <span class="badge badge-teal" style="margin-top:0.25rem;">Tim: <%= CurrencyUtil.escapeHtml(o.getTeamName()) %></span>
                            <% } %>
                        </td>
                        <td>
                            <% if (!o.getItems().isEmpty()) {
                                   for (OrderItem it : o.getItems()) { %>
                                <div style="margin-bottom:0.3rem; display:flex; gap:0.45rem; align-items:center; flex-wrap:wrap;">
                                    <span class="badge badge-blue"><%= CurrencyUtil.escapeHtml(it.getPackageLabel()) %></span>
                                    <span style="font-weight:700; font-size:0.86rem;"><%= CurrencyUtil.formatIDR(it.getSubtotal()) %></span>
                                </div>
                            <%   }
                               } else { %>
                                <span class="badge badge-blue"><%= o.getPackageCode() %> (<%= o.getParticipationMode() %>)</span>
                            <% } %>
                        </td>
                        <td><strong style="color:var(--cobalt);"><%= CurrencyUtil.formatIDR(o.getTotalAmount()) %></strong></td>
                        <td>
                            <% if (pay != null && pay.hasPhotoProof()) { %>
                                <button type="button" class="proof-thumb-btn"
                                        onclick="openPhotoZoom('<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>')"
                                        aria-label="Perbesar bukti transfer <%= o.getOrderId() %>">
                                    <img src="<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>" alt="Bukti transfer <%= o.getOrderId() %>" width="72" height="72">
                                </button>
                                <div style="font-size:0.78rem; color:var(--text-muted); margin-top:0.25rem;"><%= CurrencyUtil.escapeHtml(pay.getPaymentMethod()) %></div>
                            <% } else { %>
                                <span style="font-size:0.84rem; color:var(--text-muted);">Belum ada foto</span>
                            <% } %>
                        </td>
                        <td>
                            <span class="badge <%= "VERIFIED".equals(pStatus) ? "badge-green" : ("REJECTED".equals(pStatus) ? "badge-red" : "badge-yellow") %>"><%= pStatus %></span>
                            <div style="margin-top:0.55rem;">
                            <% if ("ADMIN".equals(navUser.getRoleName())) { %>
                                <form method="post" action="<%= ctx %>/orders" style="display:flex; gap:0.4rem; flex-wrap:wrap; align-items:center;">
                                    <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                    <% if (!"VERIFIED".equals(pStatus)) { %>
                                        <label for="ordMentor-<%= o.getOrderId() %>" class="sr-only">Pilih Mentor</label>
                                        <select id="ordMentor-<%= o.getOrderId() %>" name="mentorId" class="form-control" style="width:auto; min-height:38px; padding:0.3rem 0.55rem; font-size:0.85rem;">
                                            <% if (mentors != null) { for (Mentor m : mentors) { %>
                                                <option value="<%= m.getUserId() %>"><%= CurrencyUtil.escapeHtml(m.getFullName()) %></option>
                                            <% } } %>
                                        </select>
                                        <input type="hidden" name="decision" value="VERIFIED">
                                        <button type="submit" name="action" value="verify" onclick="this.form.decision.value='VERIFIED'" class="btn btn-sm btn-teal">Validasi &amp; Buka LMS</button>
                                        <button type="submit" name="action" value="verify" onclick="this.form.decision.value='REJECTED'" class="btn btn-sm btn-outline">Tolak</button>
                                    <% } %>
                                    <button type="submit" name="action" value="delete" class="btn btn-sm btn-danger" onclick="return confirm('Hapus order ini?')">Hapus</button>
                                </form>
                            <% } else if (o.canBeCancelled()) { %>
                                <form method="post" action="<%= ctx %>/orders" enctype="multipart/form-data" style="display:flex; flex-direction:column; gap:0.4rem;">
                                    <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                    <input type="hidden" name="paymentMethod" value="QRIS">
                                    <input type="hidden" name="notes" value="<%= CurrencyUtil.escapeHtml(o.getNotes()) %>">
                                    <label for="reupload-<%= o.getOrderId() %>" class="sr-only">Pilih foto pengganti</label>
                                    <input id="reupload-<%= o.getOrderId() %>" type="file" name="proofPhoto" accept="image/*" style="font-size:0.82rem;">
                                    <div style="display:flex; gap:0.4rem; flex-wrap:wrap;">
                                        <button type="submit" name="action" value="update_proof" class="btn btn-sm btn-outline">Ganti Foto</button>
                                        <button type="submit" name="action" value="delete" class="btn btn-sm btn-danger" onclick="return confirm('Batalkan pesanan ini?')">Batalkan</button>
                                    </div>
                                </form>
                            <% } else { %>
                                <a href="<%= ctx %>/dashboard" class="btn btn-sm btn-teal">Buka Gagasin LMS</a>
                            <% } %>
                            </div>
                        </td>
                    </tr>
                <%   }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; padding:1.75rem; color:var(--text-muted);">Belum ada pesanan tercatat.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</div>

<div id="modalZoomPhoto" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="orderZoomTitle">
    <div class="modal-box" style="max-width:640px; text-align:center;">
        <div class="modal-header">
            <h3 id="orderZoomTitle">Pratinjau Foto Bukti Transfer</h3>
            <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('modalZoomPhoto')">Tutup</button>
        </div>
        <img id="zoomModalImg" src="" alt="Bukti transfer" style="max-width:100%; max-height:70dvh; border-radius:var(--radius-md); border:1px solid var(--border-subtle);">
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
