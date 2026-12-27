package com.gagasinaja.model;

import java.io.Serializable;

/**
 * Item paket layanan di dalam satu Order (mendukung pemilihan lebih dari 1 paket sekaligus).
 * Terikat secara KOMPOSISI dengan Order (Order *-- OrderItem).
 */
public class OrderItem implements Serializable {

    private final String itemId;
    private final String orderId;
    private final String packageCode;       // PROOFREADING, REGULER_BATCH, ONE_ON_ONE
    private final String packageLabel;
    private final String participationMode; // INDIVIDU atau TIM
    private final int pageCount;
    private final double subtotal;

    public OrderItem(String itemId, String orderId, String packageCode, String packageLabel,
                     String participationMode, int pageCount, double subtotal) {
        this.itemId = itemId;
        this.orderId = orderId;
        this.packageCode = packageCode;
        this.packageLabel = packageLabel;
        this.participationMode = participationMode;
        this.pageCount = pageCount;
        this.subtotal = subtotal;
    }

    public String getItemId() { return itemId; }
    public String getOrderId() { return orderId; }
    public String getPackageCode() { return packageCode; }
    public String getPackageLabel() { return packageLabel; }
    public String getParticipationMode() { return participationMode; }
    public int getPageCount() { return pageCount; }
    public double getSubtotal() { return subtotal; }
}
