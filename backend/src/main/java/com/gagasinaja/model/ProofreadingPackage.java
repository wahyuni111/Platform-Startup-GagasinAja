package com.gagasinaja.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Paket 01: PROOFREADING
 * - Maksimal 7 halaman : Rp20.000
 * - 8-12 halaman       : Rp35.000
 * - 13-15 halaman      : Rp40.000
 * - 16 halaman ke atas : Rp40.000 + Rp1.000/halaman tambahan (mulai halaman ke-16)
 * - Fasilitas          : 1 kali revisi
 *
 * Menerapkan: Static Nested Class (PriceTier), Static Final Constant,
 * Method Overriding, dan Method Overloading (calculatePrice).
 */
public class ProofreadingPackage extends ServicePackage {

    public static final double EXTRA_PAGE_FEE = 1000.0;
    public static final int INCLUDED_REVISIONS = 1;

    /**
     * Static Nested Class untuk menyimpan aturan rentang harga per jumlah halaman.
     */
    public static class PriceTier {
        private final int minPage;
        private final int maxPage;
        private final double price;
        private final String label;

        public PriceTier(int minPage, int maxPage, double price, String label) {
            this.minPage = minPage;
            this.maxPage = maxPage;
            this.price = price;
            this.label = label;
        }

        public boolean matches(int pageCount) {
            return pageCount >= minPage && pageCount <= maxPage;
        }

        public double getPrice() {
            return price;
        }

        public String getLabel() {
            return label;
        }
    }

    private static final List<PriceTier> TIERS = Arrays.asList(
            new PriceTier(1, 7, 20000.0, "Maksimal 7 halaman"),
            new PriceTier(8, 12, 35000.0, "8 - 12 halaman"),
            new PriceTier(13, 15, 40000.0, "13 - 15 halaman")
    );

    public ProofreadingPackage() {
        super(
                "PROOFREADING",
                "01. Proofreading",
                20000.0,
                "Layanan pemeriksaan dan penyempurnaan naskah untuk membantu meningkatkan kualitas tulisan.",
                Arrays.asList(
                        "Pemeriksaan tata bahasa, koherensi, dan EYD/EYI",
                        "1 kali revisi naskah",
                        "Tarif bertingkat transparan sesuai jumlah halaman"
                )
        );
    }

    @Override
    public double calculatePrice(int pageCount) {
        if (pageCount <= 0) {
            return 20000.0;
        }
        for (PriceTier tier : TIERS) {
            if (tier.matches(pageCount)) {
                return tier.getPrice();
            }
        }
        // Halaman ke-16 ke atas: Rp40.000 + Rp1.000/halaman tambahan mulai halaman ke-16
        int extraPages = pageCount - 15;
        return 40000.0 + (extraPages * EXTRA_PAGE_FEE);
    }

    /**
     * Method Overloading: menghitung harga proofreading dengan kode promo opsional.
     */
    public double calculatePrice(int pageCount, String promoCode) {
        double normalPrice = calculatePrice(pageCount);
        if (promoCode != null && promoCode.trim().equalsIgnoreCase("PEJUANG10")) {
            return Math.max(0.0, normalPrice * 0.90);
        }
        if (promoCode != null && promoCode.trim().equalsIgnoreCase("GAGASIN5K")) {
            return Math.max(0.0, normalPrice - 5000.0);
        }
        return normalPrice;
    }

    @Override
    public String getPackageType() {
        return "PROOFREADING";
    }

    public static List<PriceTier> getTiers() {
        return Collections.unmodifiableList(TIERS);
    }
}
