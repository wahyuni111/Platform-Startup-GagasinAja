package com.gagasinaja.model;

import java.io.Serializable;

/**
 * Entitas pembayaran yang terikat secara KOMPOSISI dengan Order.
 * Menyimpan nama file foto bukti transfer yang diunggah langsung dari perangkat peserta.
 */
// [PBO - ENKAPSULASI & RELASI KOMPOSISI (Order -> Payment)]:
// Menyimpan bukti pembayaran dan status verifikasi yang hanya boleh diubah lewat method bisnis resmi.
public class Payment implements Serializable {

    private final String paymentId;
    private final String orderId; // [PBO - KOMPOSISI]: Terikat 1-to-1 pada satu Order.
    private final double amountPaid;
    private String paymentMethod;
    private String proofUrl;
    private String proofImagePath; // Nama file foto bukti transfer di uploads/payments/
    private String paymentStatus;  // PENDING, VERIFIED, REJECTED
    private String verifiedBy;
    private String verifiedAt;

    // [PBO - CONSTRUCTOR OVERLOADING 1]: Dipakai saat Student baru upload foto bukti (status awal otomatis PENDING).
    public Payment(String paymentId, String orderId, double amountPaid, String paymentMethod, String proofImagePath) {
        this(paymentId, orderId, amountPaid, paymentMethod, proofImagePath, proofImagePath, "PENDING", null, null);
    }

    // [PBO - CONSTRUCTOR OVERLOADING 2]: Dipakai saat membaca data pembayaran lengkap dari JDBC.
    public Payment(String paymentId, String orderId, double amountPaid, String paymentMethod,
                   String proofUrl, String proofImagePath, String paymentStatus, String verifiedBy, String verifiedAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.proofUrl = proofUrl;
        this.proofImagePath = proofImagePath;
        this.paymentStatus = paymentStatus;
        this.verifiedBy = verifiedBy;
        this.verifiedAt = verifiedAt;
    }

    public boolean hasPhotoProof() {
        return proofImagePath != null && !proofImagePath.trim().isEmpty();
    }

    public void markVerified(Admin admin, String timestamp) {
        this.paymentStatus = "VERIFIED";
        this.verifiedBy = (admin != null) ? admin.getUserId() : null;
        this.verifiedAt = timestamp;
    }

    public void markRejected(Admin admin, String timestamp) {
        this.paymentStatus = "REJECTED";
        this.verifiedBy = (admin != null) ? admin.getUserId() : null;
        this.verifiedAt = timestamp;
    }

    public String getPaymentId() { return paymentId; }
    public String getOrderId() { return orderId; }
    public double getAmountPaid() { return amountPaid; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getProofUrl() { return proofUrl; }
    public void setProofUrl(String proofUrl) { this.proofUrl = proofUrl; }
    public String getProofImagePath() { return proofImagePath; }
    public void setProofImagePath(String proofImagePath) { this.proofImagePath = proofImagePath; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getVerifiedBy() { return verifiedBy; }
    public String getVerifiedAt() { return verifiedAt; }
}
