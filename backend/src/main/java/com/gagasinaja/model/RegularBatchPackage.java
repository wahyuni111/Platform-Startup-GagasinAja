package com.gagasinaja.model;

import java.util.Arrays;

/**
 * Paket 02: KELAS REGULER (MENTORING / BATCH)
 * - Harga     : Rp20.000 per orang (Online)
 * - Fasilitas : Pemaparan Materi, Tugas praktik & submission,
 *               Grup diskusi dengan akses lifetime, Grup Pejuang
 */
public class RegularBatchPackage extends ServicePackage {

    public static final double PRICE_PER_PERSON = 20000.0;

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
