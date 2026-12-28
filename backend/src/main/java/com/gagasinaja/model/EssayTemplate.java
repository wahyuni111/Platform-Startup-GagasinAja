package com.gagasinaja.model;

/**
 * Subclass LearningResource untuk berkas template kerangka esai siap unduh.
 */
// [PBO - INHERITANCE (extends LearningResource)]: Subclass khusus berkas template esai.
public class EssayTemplate extends LearningResource {

    // [PBO - ENKAPSULASI (private)]: Atribut unik milik EssayTemplate (format DOCX/PDF & gaya esai).
    private String formatType;
    private String essayStyle;

    public EssayTemplate(String resourceId, String title, String category, String description,
                         String fileUrl, boolean premiumOnly, String createdBy,
                         String formatType, String essayStyle) {
        super(resourceId, title, category, description, fileUrl, premiumOnly, createdBy);
        this.formatType = (formatType == null || formatType.isEmpty()) ? "DOCX" : formatType;
        this.essayStyle = (essayStyle == null || essayStyle.isEmpty()) ? "Ilmiah Nasional" : essayStyle;
    }

    // [PBO - METHOD OVERRIDING (@Override)]: Perilaku polimorfik saat tampil di daftar Sumber Belajar.
    @Override
    public String getResourceType() {
        return "TEMPLATE";
    }

    @Override
    public String getDetailSummary() {
        return "Format " + formatType + " - " + essayStyle;
    }

    public String getFormatType() {
        return formatType;
    }

    public void setFormatType(String formatType) {
        this.formatType = formatType;
    }

    public String getEssayStyle() {
        return essayStyle;
    }

    public void setEssayStyle(String essayStyle) {
        this.essayStyle = essayStyle;
    }
}
