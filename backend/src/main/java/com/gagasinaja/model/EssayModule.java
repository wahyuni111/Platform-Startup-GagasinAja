package com.gagasinaja.model;

/**
 * Subclass LearningResource untuk modul pembelajaran esai.
 */
// [PBO - INHERITANCE (Generalisasi -> Spesialisasi)]: Mewarisi atribut & method dari abstract class LearningResource.
public class EssayModule extends LearningResource {

    // [PBO - ENKAPSULASI (private)]: Data khusus modul (urutan bab & durasi menit).
    private int moduleOrder;
    private int durationMinutes;

    public EssayModule(String resourceId, String title, String category, String description,
                       String fileUrl, boolean premiumOnly, String createdBy,
                       int moduleOrder, int durationMinutes) {
        super(resourceId, title, category, description, fileUrl, premiumOnly, createdBy); // [PBO]: Panggil constructor induk.
        this.moduleOrder = moduleOrder;
        this.durationMinutes = durationMinutes;
    }

    // [PBO - METHOD OVERRIDING (@Override)]: Mengisi method abstrak dari LearningResource menjadi tipe "MODULE".
    @Override
    public String getResourceType() {
        return "MODULE";
    }

    @Override
    public String getDetailSummary() {
        return "Modul #" + moduleOrder + " (" + durationMinutes + " menit)";
    }

    public int getModuleOrder() {
        return moduleOrder;
    }

    public void setModuleOrder(int moduleOrder) {
        this.moduleOrder = moduleOrder;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
