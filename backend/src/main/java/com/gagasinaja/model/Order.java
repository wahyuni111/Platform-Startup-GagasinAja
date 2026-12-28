package com.gagasinaja.model;

import com.gagasinaja.contract.Payable;
import com.gagasinaja.util.CurrencyUtil;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas pemesanan multi-paket oleh Student.
 * Menerapkan:
 * - Interface Payable
 * - Constructor Overloading
 * - Final Field (orderId) & Final Method (calculateTotal)
 * - Komposisi dengan OrderItem (1 : 1..*) dan Payment (1 : 0..1)
 */
// [PBO - INTERFACE REALIZATION (implements Payable)]: Class Order menandatangani kontrak Payable.
public class Order implements Payable, Serializable {

    // [PBO - FINAL & PRIVATE ENKAPSULASI]: orderId/studentId dikunci (final) dan semua field dilindungi modifier private.
    private final String orderId;
    private final String studentId;
    private String studentName;
    private String teamId;
    private String teamName;
    private final String packageCode; // Kode paket utama atau MULTI_PAKET
    private String participationMode;
    private int pageCount;
    private String promoCode;
    private double totalAmount;
    private String orderStatus; // PENDING, ACTIVE, COMPLETED, CANCELLED
    private String notes;
    private String createdAt;
    // [PBO - COLLECTION & RELASI KOMPOSISI (Composition)]: Daftar OrderItem & objek Payment terikat mati pada Order.
    // Jika Order dihapus di DB, semua OrderItem dan Payment miliknya otomatis ikut terhapus (ON DELETE CASCADE).
    private final List<OrderItem> items; // Komposisi 1 : 1..*
    private Payment payment;             // Komposisi 1 : 0..1

    // [PBO - CONSTRUCTOR OVERLOADING 1]: Membuat pesanan baru (otomatis memanggil Constructor 2 lewat 'this(...)').
    public Order(String orderId, String studentId, String packageCode, String participationMode,
                 int pageCount, String promoCode, double totalAmount, String notes) {
        this(orderId, studentId, null, null, null, packageCode, participationMode,
             pageCount, promoCode, totalAmount, "PENDING", notes, null);
    }

    // [PBO - CONSTRUCTOR OVERLOADING 2]: Memuat seluruh data pesanan dari database JDBC.
    public Order(String orderId, String studentId, String studentName, String teamId, String teamName,
                 String packageCode, String participationMode, int pageCount, String promoCode,
                 double totalAmount, String orderStatus, String notes, String createdAt) {
        this.orderId = orderId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.teamId = teamId;
        this.teamName = teamName;
        this.packageCode = packageCode;
        this.participationMode = participationMode;
        this.pageCount = pageCount;
        this.promoCode = promoCode;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.notes = notes;
        this.createdAt = createdAt;
        this.items = new ArrayList<>();
    }

    public void addItem(OrderItem item) {
        if (item != null) {
            this.items.add(item);
        }
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean containsPackage(String code) {
        if (code == null) return false;
        if (code.equalsIgnoreCase(packageCode)) return true;
        for (OrderItem item : items) {
            if (code.equalsIgnoreCase(item.getPackageCode())) {
                return true;
            }
        }
        return false;
    }

    public void attachPayment(Payment payment) {
        this.payment = payment;
    }

    // [PBO - OVERRIDE + FINAL METHOD]: Mengimplementasi method Payable sekaligus menguncinya dengan 'final' agar tidak di-override.
    @Override
    public final double calculateTotal() {
        if (items.isEmpty()) {
            return totalAmount;
        }
        double sum = 0.0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    @Override
    public String getInvoiceSummary() {
        return "Invoice #" + orderId + " (" + Math.max(1, items.size()) + " paket) - "
                + CurrencyUtil.formatIDR(totalAmount);
    }

    public boolean canBeCancelled() {
        return "PENDING".equalsIgnoreCase(orderStatus);
    }

    public String getOrderId() { return orderId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public String getPackageCode() { return packageCode; }
    public String getParticipationMode() { return participationMode; }
    public void setParticipationMode(String participationMode) { this.participationMode = participationMode; }
    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }
    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getCreatedAt() { return createdAt; }
    public Payment getPayment() { return payment; }
}
