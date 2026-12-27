<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.gagasinaja.model.*" %>
<%@ include file="partials/header.jspf" %>
<%
    Admin admin = (Admin) navUser;
    List<Order> allOrders = (List<Order>) request.getAttribute("allOrders");
    List<User> allUsers = (List<User>) request.getAttribute("allUsers");
    List<Mentor> mentors = (List<Mentor>) request.getAttribute("mentors");
    Map<String, Object> metrics = (Map<String, Object>) request.getAttribute("metrics");
%>

<div class="container">
    <div class="card reveal" style="background:linear-gradient(135deg, var(--navy-poster), var(--blue-poster)); color:#fff; margin-bottom:1.5rem;">
        <span class="badge" style="background:var(--yellow-poster); color:var(--navy-poster);">DASHBOARD ADMIN / TIM GAGASIN.AJA</span>
        <h2 style="margin:0.5rem 0 0.25rem;"><%= CurrencyUtil.escapeHtml(admin.getFullName()) %></h2>
        <p style="opacity:0.9;">Validasi foto bukti transfer peserta agar akses LMS &amp; Room Chat Mentor terbuka.</p>
    </div>

    <div class="grid-3" style="margin-bottom:1.5rem;">
        <div class="card"><small>Total Pesanan Paket</small><h2 style="color:var(--blue-poster);"><%= metrics.get("totalOrders") %></h2></div>
        <div class="card"><small>Total Pengguna</small><h2 style="color:var(--teal-poster);"><%= metrics.get("totalUsers") %></h2></div>
        <div class="card"><small>Total Naskah Masuk</small><h2 style="color:#b45309;"><%= metrics.get("totalSubmissions") %></h2></div>
    </div>

    <div class="card reveal" style="margin-bottom:1.5rem;">
        <h3 style="color:var(--navy-poster); margin-bottom:0.85rem;">Validasi Foto Bukti Transfer &amp; Aktivasi LMS</h3>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr><th>Invoice &amp; Peserta</th><th>Paket Terpilih</th><th>Total</th><th>Foto Bukti Bayar</th><th>Status &amp; Validasi</th></tr>
                </thead>
                <tbody>
                <% if (allOrders != null && !allOrders.isEmpty()) {
                       for (Order o : allOrders) {
                           Payment pay = o.getPayment();
                           String payStatus = (pay != null) ? pay.getPaymentStatus() : "PENDING"; %>
                    <tr>
                        <td>
                            <code><%= o.getOrderId() %></code><br>
                            <strong><%= CurrencyUtil.escapeHtml(o.getStudentName()) %></strong>
                            <% if (o.getTeamName() != null) { %><br><small class="badge badge-teal">Tim: <%= CurrencyUtil.escapeHtml(o.getTeamName()) %></small><% } %>
                        </td>
                        <td>
                            <% if (!o.getItems().isEmpty()) {
                                   for (OrderItem it : o.getItems()) { %>
                                <div><span class="badge badge-blue"><%= CurrencyUtil.escapeHtml(it.getPackageLabel()) %></span></div>
                            <%   }
                               } else { %>
                                <%= o.getPackageCode() %> (<%= o.getParticipationMode() %>)
                            <% } %>
                        </td>
                        <td><strong><%= CurrencyUtil.formatIDR(o.getTotalAmount()) %></strong></td>
                        <td>
                            <% if (pay != null && pay.hasPhotoProof()) { %>
                                <img src="<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>"
                                     alt="Bukti Transfer"
                                     onclick="openPhotoZoom('<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>')"
                                     style="width:70px; height:70px; object-fit:cover; border-radius:10px; border:2px solid var(--border-card); cursor:zoom-in;">
                            <% } else { %>
                                <small>-</small>
                            <% } %>
                        </td>
                        <td>
                            <span class="badge <%= "VERIFIED".equals(payStatus) ? "badge-green" : ("REJECTED".equals(payStatus) ? "badge-red" : "badge-yellow") %>"><%= payStatus %></span>
                            <form method="post" action="<%= ctx %>/orders" style="display:flex; gap:0.4rem; flex-wrap:wrap; margin-top:0.45rem;">
                                <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                <input type="hidden" name="returnTo" value="dashboard">
                                <% if (!"VERIFIED".equals(payStatus)) { %>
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
                        </td>
                    </tr>
                <%   }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; color:var(--text-muted);">Belum ada pesanan masuk.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card reveal">
        <h3 style="color:var(--navy-poster); margin-bottom:0.8rem;">Manajemen Pengguna (CRUD User)</h3>
        <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>Nama</th><th>Email</th><th>Peran</th><th>Status</th><th>Aksi</th></tr></thead>
                <tbody>
                <% if (allUsers != null) {
                       for (User u : allUsers) { %>
                    <tr>
                        <td><%= CurrencyUtil.escapeHtml(u.getFullName()) %></td>
                        <td><%= CurrencyUtil.escapeHtml(u.getEmail()) %></td>
                        <td><span class="badge badge-blue"><%= u.getRoleName() %></span></td>
                        <td><%= u.isActive() ? "Aktif" : "Nonaktif" %></td>
                        <td>
                            <% if (!u.getUserId().equals(admin.getUserId())) { %>
                            <form method="post" action="<%= ctx %>/dashboard" style="display:inline-flex; gap:0.4rem;">
                                <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                <input type="hidden" name="active" value="<%= !u.isActive() %>">
                                <button type="submit" name="action" value="toggle_user" class="btn btn-sm btn-outline">
                                    <%= u.isActive() ? "Nonaktifkan" : "Aktifkan" %>
                                </button>
                                <button type="submit" name="action" value="delete_user" class="btn btn-sm btn-danger" onclick="return confirm('Hapus pengguna ini permanen?')">Hapus</button>
                            </form>
                            <% } else { %>
                                <small style="color:var(--text-muted);">Sedang Login</small>
                            <% } %>
                        </td>
                    </tr>
                <%   }
                   } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<div id="modalZoomPhoto" class="modal-backdrop" onclick="closeModal('modalZoomPhoto')">
    <div class="modal-box" style="max-width:640px; text-align:center;" onclick="event.stopPropagation()">
        <h3 style="margin-bottom:0.8rem; color:var(--navy-poster);">Foto Bukti Transfer Peserta</h3>
        <img id="zoomModalImg" src="" alt="Bukti Transfer" style="max-width:100%; max-height:70vh; border-radius:12px;">
        <div style="margin-top:0.85rem;">
            <button type="button" class="btn btn-primary btn-sm" onclick="closeModal('modalZoomPhoto')">Tutup</button>
        </div>
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
