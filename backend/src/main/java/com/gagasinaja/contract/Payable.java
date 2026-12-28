package com.gagasinaja.contract;

/**
 * Kontrak perilaku untuk objek yang dapat dihitung nilai tagihannya
 * serta diringkas menjadi informasi invoice (ServicePackage dan Order).
 */
// [PBO - INTERFACE]: Kontrak abstrak tanpa isi kode; memaksa class ServicePackage dan Order punya method tagihan yang seragam.
public interface Payable {

    // [PBO - ABSTRACT METHOD PADA INTERFACE]: Otomatis bersifat public abstract.
    double calculateTotal();

    String getInvoiceSummary();
}
