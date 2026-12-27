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
    <div class="poster-banner-wrap">
        <span class="poster-subtag">CHECKOUT MULTI-PAKET &bull; UPLOAD FOTO BUKTI TRANSFER</span>
        <h2 style="color:var(--navy-poster); font-size:1.85rem;">Pendaftaran Paket &amp; Validasi Pembayaran</h2>
    </div>

    <% if ("STUDENT".equals(navUser.getRoleName())) { %>
    <form method="post" action="<%= ctx %>/orders" enctype="multipart/form-data" class="grid-2" style="margin-bottom:2rem; align-items:start;">
        <input type="hidden" name="action" value="create">
        <input type="hidden" id="hiddenOneOnOneMode" name="participationMode" value="<%= CurrencyUtil.escapeHtml(selectedMode) %>">

        <!-- KIRI: PILIH 1 ATAU LEBIH PAKET -->
        <div class="card reveal">
            <h3 style="color:var(--navy-poster); margin-bottom:0.85rem;">1. Pilih 1 atau Lebih Paket Layanan</h3>

            <label class="pkg-poster-card" style="padding:1rem; margin-bottom:0.85rem; cursor:pointer;">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:0.5rem;">
                    <div style="display:flex; align-items:center; gap:0.65rem;">
                        <input type="checkbox" name="selectedPackages" value="PROOFREADING" <%= preselected.contains("PROOFREADING") ? "checked" : "" %> style="width:19px; height:19px; accent-color:var(--blue-poster);">
                        <div>
                            <strong style="color:var(--blue-poster);">01. Proofreading (1x Revisi)</strong>
                            <div style="font-size:0.8rem; color:var(--text-muted);">Tarif sesuai jumlah halaman (mulai Rp20.000)</div>
                        </div>
                    </div>
                    <strong id="proofPriceResult" style="color:var(--blue-poster);">Rp20.000</strong>
                </div>
                <div id="checkoutPageWrap" style="margin-top:0.75rem; padding-top:0.65rem; border-top:1px dashed var(--border-card);">
                    <label style="font-size:0.82rem; font-weight:700;">Jumlah Halaman Naskah:</label>
                    <div style="display:flex; gap:0.6rem; align-items:center; margin-top:0.35rem;">
                        <input type="range" id="proofPageRange" min="1" max="40" value="<%= CurrencyUtil.escapeHtml(selectedPages) %>" style="flex:1; accent-color:var(--blue-poster);">
                        <input type="number" id="proofPageInput" name="pageCount" class="form-control" min="1" value="<%= CurrencyUtil.escapeHtml(selectedPages) %>" style="width:85px;">
                    </div>
                    <small id="proofTierNote" style="color:var(--navy-poster); font-weight:700;"></small>
                </div>
            </label>

            <label class="pkg-poster-card" style="padding:1rem; margin-bottom:0.85rem; cursor:pointer;">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:0.5rem;">
                    <div style="display:flex; align-items:center; gap:0.65rem;">
                        <input type="checkbox" name="selectedPackages" value="REGULER_BATCH" <%= preselected.contains("REGULER_BATCH") ? "checked" : "" %> style="width:19px; height:19px; accent-color:var(--amber-poster);">
                        <div>
                            <strong style="color:#b45309;">02. Kelas Reguler / Batch (LMS)</strong>
                            <div style="font-size:0.8rem; color:var(--text-muted);">Materi terstruktur, tugas, Forum Diskusi Lifetime LMS</div>
                        </div>
                    </div>
                    <strong style="color:#b45309;">Rp20.000</strong>
                </div>
            </label>

            <div class="pkg-poster-card" style="padding:1rem; margin-bottom:0.85rem;">
                <label style="display:flex; justify-content:space-between; align-items:center; gap:0.5rem; cursor:pointer;">
                    <div style="display:flex; align-items:center; gap:0.65rem;">
                        <input type="checkbox" name="selectedPackages" value="ONE_ON_ONE" <%= preselected.contains("ONE_ON_ONE") ? "checked" : "" %> style="width:19px; height:19px; accent-color:var(--teal-poster);">
                        <div>
                            <strong style="color:var(--teal-poster);">03. Kelas One on One Mentoring</strong>
                            <div style="font-size:0.8rem; color:var(--text-muted);">Room Chat Privat Mentor, 3x Sesi @1 jam, Timeline, 2x Proofreading</div>
                        </div>
                    </div>
                    <strong id="oneOnOnePrice" style="color:var(--teal-poster);"><%= "TIM".equals(selectedMode) ? "Rp80.000" : "Rp65.000" %></strong>
                </label>

                <div style="display:grid; grid-template-columns:1fr 1fr; gap:0.5rem; margin-top:0.75rem;">
                    <button type="button" class="btn btn-sm <%= !"TIM".equals(selectedMode) ? "btn-primary" : "btn-outline" %>" data-oneonone-mode="INDIVIDU">Individu (Rp65.000)</button>
                    <button type="button" class="btn btn-sm <%= "TIM".equals(selectedMode) ? "btn-teal" : "btn-outline" %>" data-oneonone-mode="TIM">Tim (Rp80.000)</button>
                </div>

                <div id="checkoutTeamWrap" style="background:var(--teal-soft); padding:0.85rem; border-radius:12px; margin-top:0.75rem; display:none;">
                    <div class="form-group">
                        <label>Nama Tim Lomba (Agregasi)</label>
                        <input type="text" name="teamName" class="form-control" placeholder="Contoh: Tim Inovator Nusantara">
                    </div>
                    <div class="form-group" style="margin-bottom:0;">
                        <label>Nama Anggota Tim Lain (pisahkan koma)</label>
                        <input type="text" name="memberNamesCsv" class="form-control" placeholder="Contoh: Siti Aminah, Budi Santoso">
                    </div>
                </div>
            </div>

            <div style="background:var(--navy-poster); color:#fff; padding:1rem 1.2rem; border-radius:16px; display:flex; justify-content:space-between; align-items:center;">
                <div>
                    <small style="color:var(--yellow-poster); font-weight:700;">Penjumlahan Paket Terpilih:</small>
                    <div id="multiSelectedSummary" style="font-size:0.85rem;">-</div>
                </div>
                <strong id="multiTotalDisplay" style="font-size:1.55rem; color:var(--yellow-poster);">Rp0</strong>
            </div>
        </div>

        <!-- KANAN: INFO TRANSFER & UPLOAD FOTO BUKTI TRANSFER -->
        <div class="card reveal">
            <h3 style="color:var(--navy-poster); margin-bottom:0.85rem;">2. Pembayaran &amp; Upload Foto Bukti Transfer</h3>

            <div class="note-box-yellow" style="margin-bottom:1rem;">
                <strong>Rekening Resmi Gagasin.Aja:</strong><br>
                • BCA: <strong>1234-567-890</strong> a.n. Gagasin Aja Edu<br>
                • QRIS / DANA / GoPay: <strong>0812-3456-7890</strong> (Gagasin.Aja)
            </div>

            <div class="grid-2" style="gap:0.85rem;">
                <div class="form-group">
                    <label>Metode Transfer</label>
                    <select name="paymentMethod" class="form-control">
                        <option value="QRIS">QRIS Gagasin.Aja</option>
                        <option value="TRANSFER_BCA">Transfer Bank BCA</option>
                        <option value="TRANSFER_BRI">Transfer Bank BRI</option>
                        <option value="EWALLET_DANA">DANA / GoPay / OVO</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Kode Promo (Opsional)</label>
                    <input type="text" id="multiPromoInput" name="promoCode" class="form-control" value="<%= CurrencyUtil.escapeHtml(selectedPromo) %>" placeholder="PEJUANG10 / GAGASIN5K">
                </div>
            </div>

            <div class="form-group">
                <label>Unggah Foto Bukti Transfer (JPG / PNG / WEBP)</label>
                <label class="photo-upload-drop" for="proofPhotoInput">
                    <strong style="color:var(--blue-poster); display:block;">Klik untuk Memilih Foto Bukti Transfer</strong>
                    <small id="proofPhotoName" style="color:var(--text-muted);">Maksimal 6 MB (otomatis tampil pratinjau di bawah)</small>
                    <input type="file" id="proofPhotoInput" name="proofPhoto" accept="image/*" required style="display:none;">
                    <img id="proofPhotoPreview" class="photo-preview-img" alt="Pratinjau Bukti Transfer">
                </label>
            </div>

            <div class="form-group">
                <label>Catatan / Target Lomba (Opsional)</label>
                <input type="text" name="notes" class="form-control" placeholder="Contoh: Target lomba PIMNAS / esai bulan depan">
            </div>

            <button type="submit" class="btn btn-primary" style="width:100%;">Kirim Pesanan &amp; Foto Bukti Transfer →</button>
        </div>
    </form>

    <% if (teams != null && !teams.isEmpty()) { %>
    <div class="card reveal" style="margin-bottom:1.75rem;">
        <span class="badge badge-teal">TIM LOMBA SAYA (RELASI AGREGASI)</span>
        <h3 style="color:var(--navy-poster); margin:0.4rem 0 0.85rem;">Daftar Tim Esai</h3>
        <div class="grid-3">
            <% for (EssayTeam t : teams) { %>
                <div style="padding:1rem; border:2px solid var(--border-card); border-radius:14px;">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <strong><%= CurrencyUtil.escapeHtml(t.getTeamName()) %></strong>
                        <form method="post" action="<%= ctx %>/orders" onsubmit="return confirm('Bubarkan tim ini? Akun anggota tetap aman.');">
                            <input type="hidden" name="action" value="delete_team">
                            <input type="hidden" name="teamId" value="<%= t.getTeamId() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Bubarkan</button>
                        </form>
                    </div>
                    <ul class="facility-list" style="margin:0.5rem 0 0;">
                        <% for (EssayTeam.TeamMember m : t.getMembers()) { %>
                            <li><%= CurrencyUtil.escapeHtml(m.getMemberName()) %></li>
                        <% } %>
                    </ul>
                </div>
            <% } %>
        </div>
    </div>
    <% } %>
    <% } %>

    <!-- TABEL ORDER & VALIDASI ADMIN -->
    <div class="card reveal">
        <h3 style="color:var(--navy-poster); margin-bottom:0.85rem;">Riwayat Pesanan &amp; Foto Bukti Transfer</h3>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Invoice &amp; Peserta</th>
                        <th>Daftar Paket Terpilih</th>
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
                            <code><%= o.getOrderId() %></code><br>
                            <strong><%= CurrencyUtil.escapeHtml(o.getStudentName()) %></strong>
                            <% if (o.getTeamName() != null) { %><br><span class="badge badge-teal">Tim: <%= CurrencyUtil.escapeHtml(o.getTeamName()) %></span><% } %>
                        </td>
                        <td>
                            <% if (!o.getItems().isEmpty()) {
                                   for (OrderItem it : o.getItems()) { %>
                                <div style="margin-bottom:0.25rem;">
                                    <span class="badge badge-blue"><%= CurrencyUtil.escapeHtml(it.getPackageLabel()) %></span>
                                    <strong><%= CurrencyUtil.formatIDR(it.getSubtotal()) %></strong>
                                </div>
                            <%   }
                               } else { %>
                                <span class="badge badge-blue"><%= o.getPackageCode() %> (<%= o.getParticipationMode() %>)</span>
                            <% } %>
                        </td>
                        <td><strong style="font-size:1rem; color:var(--blue-poster);"><%= CurrencyUtil.formatIDR(o.getTotalAmount()) %></strong></td>
                        <td>
                            <% if (pay != null && pay.hasPhotoProof()) { %>
                                <img src="<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>"
                                     alt="Bukti Transfer"
                                     onclick="openPhotoZoom('<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>')"
                                     style="width:76px; height:76px; object-fit:cover; border-radius:10px; border:2px solid var(--border-card); cursor:zoom-in;">
                                <br><small><%= CurrencyUtil.escapeHtml(pay.getPaymentMethod()) %></small>
                            <% } else { %>
                                <small style="color:var(--text-muted);">Belum ada foto</small>
                            <% } %>
                        </td>
                        <td>
                            <span class="badge <%= "VERIFIED".equals(pStatus) ? "badge-green" : ("REJECTED".equals(pStatus) ? "badge-red" : "badge-yellow") %>"><%= pStatus %></span>
                            <div style="margin-top:0.5rem;">
                            <% if ("ADMIN".equals(navUser.getRoleName())) { %>
                                <form method="post" action="<%= ctx %>/orders" style="display:flex; gap:0.4rem; flex-wrap:wrap;">
                                    <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                    <% if (!"VERIFIED".equals(pStatus)) { %>
                                        <select name="mentorId" class="form-control" style="width:auto; padding:0.3rem; font-size:0.8rem;">
                                            <% if (mentors != null) { for (Mentor m : mentors) { %>
                                                <option value="<%= m.getUserId() %>"><%= CurrencyUtil.escapeHtml(m.getFullName()) %></option>
                                            <% } } %>
                                        </select>
                                        <button type="submit" name="action" value="verify" onclick="this.form.decision.value='VERIFIED'" class="btn btn-sm btn-teal">Validasi &amp; Buka LMS</button>
                                        <button type="submit" name="action" value="verify" onclick="this.form.decision.value='REJECTED'" class="btn btn-sm btn-outline">Tolak</button>
                                        <input type="hidden" name="decision" value="VERIFIED">
                                    <% } %>
                                    <button type="submit" name="action" value="delete" class="btn btn-sm btn-danger" onclick="return confirm('Hapus order ini?')">Hapus</button>
                                </form>
                            <% } else if (o.canBeCancelled()) { %>
                                <form method="post" action="<%= ctx %>/orders" enctype="multipart/form-data" style="display:flex; flex-direction:column; gap:0.35rem;">
                                    <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                    <input type="hidden" name="paymentMethod" value="QRIS">
                                    <input type="hidden" name="notes" value="<%= CurrencyUtil.escapeHtml(o.getNotes()) %>">
                                    <input type="file" name="proofPhoto" accept="image/*" style="font-size:0.75rem;">
                                    <div style="display:flex; gap:0.35rem;">
                                        <button type="submit" name="action" value="update_proof" class="btn btn-sm btn-outline">Ganti Foto</button>
                                        <button type="submit" name="action" value="delete" class="btn btn-sm btn-danger" onclick="return confirm('Batalkan pesanan ini?')">Batal</button>
                                    </div>
                                </form>
                            <% } else { %>
                                <a href="<%= ctx %>/dashboard" class="btn btn-sm btn-teal">Buka Gagasin LMS →</a>
                            <% } %>
                            </div>
                        </td>
                    </tr>
                <%   }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; color:var(--text-muted);">Belum ada pesanan tercatat.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- MODAL ZOOM FOTO BUKTI TRANSFER -->
<div id="modalZoomPhoto" class="modal-backdrop" onclick="closeModal('modalZoomPhoto')">
    <div class="modal-box" style="max-width:640px; text-align:center;" onclick="event.stopPropagation()">
        <h3 style="margin-bottom:0.8rem; color:var(--navy-poster);">Pratinjau Foto Bukti Transfer</h3>
        <img id="zoomModalImg" src="" alt="Bukti Transfer" style="max-width:100%; max-height:70vh; border-radius:12px;">
        <div style="margin-top:0.85rem;">
            <button type="button" class="btn btn-primary btn-sm" onclick="closeModal('modalZoomPhoto')">Tutup</button>
        </div>
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
