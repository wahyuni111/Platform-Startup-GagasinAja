package com.gagasinaja.contract;

/**
 * Kontrak perilaku untuk objek yang dapat dihitung nilai tagihannya
 * serta diringkas menjadi informasi invoice (ServicePackage dan Order).
 */
public interface Payable {

    double calculateTotal();

    String getInvoiceSummary();
}
