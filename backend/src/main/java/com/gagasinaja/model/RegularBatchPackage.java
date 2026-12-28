package com.gagasinaja.model;

import java.util.Arrays;

/**
 * Paket 02: KELAS REGULER (MENTORING / BATCH)
 * - Harga     : Rp20.000 per orang (Online)
 * - Fasilitas : Pemaparan Materi, Tugas praktik & submission,
 *               Grup diskusi dengan akses lifetime, Grup Pejuang
 */
// [PBO - INHERITANCE (extends ServicePackage)]: Subclass konkret untuk paket Kelas Reguler Batch.
public class RegularBatchPackage extends ServicePackage {

    // [PBO - STATIC FINAL CONSTANT]: Harga paten Rp20.000 per peserta yang tidak dapat diubah saat program berjalan.
    public static final double PRICE_PER_PERSON = 20000.0;

    // [PBO - CONSTRUCTOR]: Meneruskan profil & daftar fasilitas paket ke superclass ServicePackage lewat 'super(...)'.
    public RegularBatchPackage() {
        super(
                "REGULER_BATCH",
                "02. Kelas Reguler (Mentoring / Batch)",
                PRICE_PER_PERSON,
                "Kelas pendampingan esai secara berkelompok dengan materi dan tugas terstruktur untuk membantu peserta mengembangkan gagasan menjadi karya.",
                Arrays.asList(
                        "Pemaparan Materi Terstruktur (Online)",
                        "Tugas praktik dan pengumpulan (submission)",
                        "Grup diskusi dengan akses lifetime",
                        "Grup Pejuang sebagai wadah berbagi informasi dan pengalaman"
                )
        );
    }

    // [PBO - METHOD OVERRIDING (@Override)]: Menghitung total harga berkelompok = Rp20.000 x jumlah orang.
    @Override
    public double calculatePrice(int participantCount) {
        int count = Math.max(1, participantCount);
        return PRICE_PER_PERSON * count;
    }

    @Override
    public String getPackageType() {
        return "REGULER_BATCH";
    }
}
