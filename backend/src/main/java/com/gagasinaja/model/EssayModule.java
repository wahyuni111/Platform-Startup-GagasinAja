package com.gagasinaja.model;

/**
 * Subclass LearningResource untuk modul pembelajaran esai.
 */
public class EssayModule extends LearningResource {

    private int moduleOrder;
    private int durationMinutes;

    public EssayModule(String resourceId, String title, String category, String description,
                       String fileUrl, boolean premiumOnly, String createdBy,
                       int moduleOrder, int durationMinutes) {
        super(resourceId, title, category, description, fileUrl, premiumOnly, createdBy);
        this.moduleOrder = moduleOrder;
        this.durationMinutes = durationMinutes;
    }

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
