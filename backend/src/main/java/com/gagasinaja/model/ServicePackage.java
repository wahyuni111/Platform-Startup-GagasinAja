package com.gagasinaja.model;

import com.gagasinaja.contract.Payable;
import com.gagasinaja.util.CurrencyUtil;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * Abstract superclass untuk seluruh paket layanan Gagasin.Aja sesuai poster resmi.
 * Mengimplementasikan interface Payable.
 */
// [PBO - ABSTRACT CLASS & REALIZATION (implements Payable)]:
// Class induk abstrak paket layanan sekaligus menandatangani kontrak interface Payable.
public abstract class ServicePackage implements Payable, Serializable {

    // [PBO - PROTECTED & FINAL]: Bisa diakses oleh subclass paket (Proofreading/RegularBatch/OneOnOne) tapi dikunci permanen (final).
    protected final String packageCode;
    protected final String packageName;
    protected final double basePrice;
    protected final String description;
    // [PBO - COLLECTION (List<String>)]: Daftar fasilitas paket yang ditampilkan pada kartu katalog.
    protected final List<String> facilities;

    protected ServicePackage(String packageCode, String packageName, double basePrice,
                             String description, List<String> facilities) {
        this.packageCode = packageCode;
        this.packageName = packageName;
        this.basePrice = basePrice;
        this.description = description;
        this.facilities = facilities;
    }

    // [PBO - ABSTRACT METHOD (Runtime Polymorphism)]: Setiap jenis paket menghitung harga dengan rumus berbeda di subclass-nya.
    public abstract double calculatePrice(int quantityOrPages);

    public abstract String getPackageType();

    // [PBO - OVERRIDING CONTRACT PAYABLE]: Mengimplementasikan method wajib dari interface Payable secara polimorfik.
    @Override
    public double calculateTotal() {
        return calculatePrice(1);
    }

    @Override
    public String getInvoiceSummary() {
        return packageName + " (" + packageCode + ") - Mulai " + CurrencyUtil.formatIDR(basePrice);
    }

    public String getPackageCode() {
        return packageCode;
    }

    public String getPackageName() {
        return packageName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getFacilities() {
        return Collections.unmodifiableList(facilities);
    }
}
