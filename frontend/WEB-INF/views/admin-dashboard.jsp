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
    <section class="workspace-banner dark-surface">
        <div>
            <span class="footer-slogan">PANEL ADMIN GAGASIN.AJA</span>
            <h1><%= CurrencyUtil.escapeHtml(admin.getFullName()) %></h1>
            <p>Verifikasi bukti transfer peserta, tugaskan mentor pendamping, dan kelola akun pengguna LMS.</p>
        </div>
        <div style="display:flex; gap:0.65rem; flex-wrap:wrap;">
            <a href="<%= ctx %>/competitions" class="btn btn-yellow">Kelola Lomba</a>
            <a href="<%= ctx %>/resources" class="btn btn-teal">Kelola Materi</a>
        </div>
    </section>

    <section class="metric-strip" aria-label="Statistik Operasional LMS">
        <div class="metric-tile">
            <span class="metric-label">Total Pesanan Paket</span>
            <div class="metric-value" style="color:var(--cobalt);"><%= metrics.get("totalOrders") %></div>
        </div>
        <div class="metric-tile">
            <span class="metric-label">Total Pengguna Terdaftar</span>
            <div class="metric-value" style="color:var(--teal-hover);"><%= metrics.get("totalUsers") %></div>
        </div>
        <div class="metric-tile">
            <span class="metric-label">Total Naskah Masuk</span>
            <div class="metric-value"><%= metrics.get("totalSubmissions") %></div>
        </div>
    </section>

    <section class="card" style="margin-bottom:1.75rem;">
        <h2 style="font-size:1.25rem; margin-bottom:1rem;">Validasi Bukti Transfer &amp; Aktivasi LMS</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Invoice &amp; Peserta</th>
                        <th>Paket Terpilih</th>
                        <th>Total</th>
                        <th>Bukti Transfer</th>
                        <th>Status &amp; Validasi</th>
                    </tr>
                </thead>
                <tbody>
                <% if (allOrders != null && !allOrders.isEmpty()) {
                       for (Order o : allOrders) {
                           Payment pay = o.getPayment();
                           String payStatus = (pay != null) ? pay.getPaymentStatus() : "PENDING"; %>
                    <tr>
                        <td>
                            <code><%= o.getOrderId() %></code>
                            <div style="font-weight:700; color:var(--navy); margin-top:0.2rem;"><%= CurrencyUtil.escapeHtml(o.getStudentName()) %></div>
                            <% if (o.getTeamName() != null) { %>
                                <span class="badge badge-teal" style="margin-top:0.25rem;">Tim: <%= CurrencyUtil.escapeHtml(o.getTeamName()) %></span>
                            <% } %>
                        </td>
                        <td>
                            <div style="display:flex; flex-direction:column; gap:0.25rem; align-items:flex-start;">
                            <% if (!o.getItems().isEmpty()) {
                                   for (OrderItem it : o.getItems()) { %>
                                <span class="badge badge-blue"><%= CurrencyUtil.escapeHtml(it.getPackageLabel()) %></span>
                            <%   }
                               } else { %>
                                <span class="badge badge-blue"><%= o.getPackageCode() %> (<%= o.getParticipationMode() %>)</span>
                            <% } %>
                            </div>
                        </td>
                        <td><strong><%= CurrencyUtil.formatIDR(o.getTotalAmount()) %></strong></td>
                        <td>
                            <% if (pay != null && pay.hasPhotoProof()) { %>
                                <button type="button" class="proof-thumb-btn"
                                        onclick="openPhotoZoom('<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>')"
                                        aria-label="Perbesar foto bukti transfer <%= o.getOrderId() %>">
                                    <img src="<%= ctx %>/media/payment?file=<%= CurrencyUtil.escapeHtml(pay.getProofImagePath()) %>" alt="Bukti transfer <%= o.getOrderId() %>" width="72" height="72">
                                </button>
                            <% } else { %>
                                <span style="font-size:0.84rem; color:var(--text-muted);">Belum ada</span>
                            <% } %>
                        </td>
                        <td>
                            <span class="badge <%= "VERIFIED".equals(payStatus) ? "badge-green" : ("REJECTED".equals(payStatus) ? "badge-red" : "badge-yellow") %>"><%= payStatus %></span>
                            <form method="post" action="<%= ctx %>/orders" style="display:flex; gap:0.4rem; flex-wrap:wrap; margin-top:0.5rem; align-items:center;">
                                <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                <input type="hidden" name="returnTo" value="dashboard">
                                <% if (!"VERIFIED".equals(payStatus)) { %>
                                    <label for="admMentor-<%= o.getOrderId() %>" class="sr-only">Pilih Mentor</label>
                                    <select id="admMentor-<%= o.getOrderId() %>" name="mentorId" class="form-control" style="width:auto; min-height:38px; padding:0.3rem 0.55rem; font-size:0.85rem;">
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
                        </td>
                    </tr>
                <%   }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; padding:1.75rem; color:var(--text-muted);">Belum ada pesanan masuk.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>

    <section class="card">
        <h2 style="font-size:1.25rem; margin-bottom:1rem;">Manajemen Pengguna</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Nama</th>
                        <th>Email</th>
                        <th>Peran</th>
                        <th>Status</th>
                        <th>Aksi</th>
                    </tr>
                </thead>
                <tbody>
                <% if (allUsers != null && !allUsers.isEmpty()) {
                       for (User u : allUsers) { %>
                    <tr>
                        <td><strong><%= CurrencyUtil.escapeHtml(u.getFullName()) %></strong></td>
                        <td><%= CurrencyUtil.escapeHtml(u.getEmail()) %></td>
                        <td><span class="badge badge-blue"><%= u.getRoleName() %></span></td>
                        <td>
                            <span class="badge <%= u.isActive() ? "badge-green" : "badge-red" %>">
                                <%= u.isActive() ? "Aktif" : "Nonaktif" %>
                            </span>
                        </td>
                        <td>
                            <% if (!u.getUserId().equals(admin.getUserId())) { %>
                            <form method="post" action="<%= ctx %>/dashboard" style="display:inline-flex; gap:0.4rem; flex-wrap:wrap;">
                                <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                <input type="hidden" name="active" value="<%= !u.isActive() %>">
                                <button type="submit" name="action" value="toggle_user" class="btn btn-sm btn-outline">
                                    <%= u.isActive() ? "Nonaktifkan" : "Aktifkan" %>
                                </button>
                                <button type="submit" name="action" value="delete_user" class="btn btn-sm btn-danger" onclick="return confirm('Hapus pengguna ini secara permanen?')">Hapus</button>
                            </form>
                            <% } else { %>
                                <span style="font-size:0.84rem; color:var(--text-muted);">Akun aktif saat ini</span>
                            <% } %>
                        </td>
                    </tr>
                <%   }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; padding:1.75rem; color:var(--text-muted);">Belum ada pengguna terdaftar.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</div>

<div id="modalZoomPhoto" class="modal-backdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="zoomModalTitle">
    <div class="modal-box" style="max-width:640px; text-align:center;">
        <div class="modal-header">
            <h3 id="zoomModalTitle">Foto Bukti Transfer Peserta</h3>
            <button type="button" class="btn btn-sm btn-outline" onclick="closeModal('modalZoomPhoto')">Tutup</button>
        </div>
        <img id="zoomModalImg" src="" alt="Bukti transfer peserta" style="max-width:100%; max-height:70dvh; border-radius:var(--radius-md); border:1px solid var(--border-subtle);">
    </div>
</div>

<%@ include file="partials/footer.jspf" %>
