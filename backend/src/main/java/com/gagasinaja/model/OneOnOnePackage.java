package com.gagasinaja.model;

import java.util.Arrays;

/**
 * Paket 03: KELAS ONE ON ONE
 * - Harga Individu : Rp65.000
 * - Harga Tim      : Rp80.000
 * - Fasilitas      : Group WhatsApp Eksklusif Pendampingan, 3x pertemuan @1 jam,
 *                    Pendampingan hingga tahap submission, Penyusunan timeline,
 *                    dan 2x proofreading.
 */
// [PBO - INHERITANCE (extends ServicePackage)]: Subclass konkret paket One on One (mode Individu atau Tim).
public class OneOnOnePackage extends ServicePackage {

    // [PBO - STATIC FINAL CONSTANT]: Konstanta harga dan batas kuota mentoring resmi.
    public static final double INDIVIDU_PRICE = 65000.0;
    public static final double TIM_PRICE = 80000.0;
    public static final int MEETING_QUOTA = 3;
    public static final int PROOFREADING_QUOTA = 2;

    // [PBO - ENKAPSULASI (private final)]: Mode keikutsertaan dikunci sejak objek dibuat.
    private final String participationMode; // INDIVIDU atau TIM

    // [PBO - CONSTRUCTOR OVERLOADING 1]: Default ke mode INDIVIDU jika dipanggil tanpa argumen.
    public OneOnOnePackage() {
        this("INDIVIDU");
    }

    // [PBO - CONSTRUCTOR OVERLOADING 2]: Memilih harga berdasarkan parameter INDIVIDU atau TIM.
    public OneOnOnePackage(String participationMode) {
        super(
                "ONE_ON_ONE",
                "03. Kelas One on One",
                "TIM".equalsIgnoreCase(participationMode) ? TIM_PRICE : INDIVIDU_PRICE,
                "Program pendampingan intensif secara personal maupun tim untuk membantu peserta menyusun dan menyelesaikan esai hingga tahap submission.",
                Arrays.asList(
                        "Group WhatsApp Eksklusif Pendampingan",
                        "3 kali pertemuan, masing-masing berdurasi 1 jam",
                        "Pendampingan hingga tahap submission",
                        "Penyusunan timeline pengerjaan hingga submission",
                        "2 kali proofreading naskah"
                )
        );
        this.participationMode = "TIM".equalsIgnoreCase(participationMode) ? "TIM" : "INDIVIDU";
    }

    @Override
    public double calculatePrice(int quantity) {
        return "TIM".equalsIgnoreCase(participationMode) ? TIM_PRICE : INDIVIDU_PRICE;
    }

    /**
     * Method Overloading: menghitung harga langsung dari mode keikutsertaan.
     */
    // [PBO - METHOD OVERLOADING]: Nama sama (calculatePrice), beda tipe parameter (String mode vs int quantity di atas).
    public double calculatePrice(String mode) {
        return "TIM".equalsIgnoreCase(mode) ? TIM_PRICE : INDIVIDU_PRICE;
    }

    @Override
    public String getPackageType() {
        return "ONE_ON_ONE";
    }

    public String getParticipationMode() {
        return participationMode;
    }
}
