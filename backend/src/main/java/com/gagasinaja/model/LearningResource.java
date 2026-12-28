package com.gagasinaja.model;

import java.io.Serializable;

/**
 * Abstract superclass untuk seluruh materi dan template di Pusat Sumber Belajar.
 */
// [PBO - ABSTRACT CLASS]: Cetakan induk materi belajar di LMS; tidak bisa 'new LearningResource()', harus lewat EssayModule/EssayTemplate.
public abstract class LearningResource implements Serializable {

    // [PBO - PROTECTED & FINAL]: 'protected' agar field bisa langsung dipakai oleh subclass (EssayModule & EssayTemplate).
    protected final String resourceId;
    protected String title;
    protected String category;
    protected String description;
    protected String fileUrl;
    protected boolean premiumOnly;
    protected String createdBy;

    protected LearningResource(String resourceId, String title, String category,
                               String description, String fileUrl, boolean premiumOnly, String createdBy) {
        this.resourceId = resourceId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.fileUrl = fileUrl;
        this.premiumOnly = premiumOnly;
        this.createdBy = createdBy;
    }

    // [PBO - ABSTRACT METHOD]: Wajib diisi ulang (@Override) oleh setiap subclass sesuai jenis materinya.
    public abstract String getResourceType();

    public abstract String getDetailSummary();

    public boolean canAccess(boolean hasActivePaidPackage) {
        return !premiumOnly || hasActivePaidPackage;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public boolean isPremiumOnly() {
        return premiumOnly;
    }

    public void setPremiumOnly(boolean premiumOnly) {
        this.premiumOnly = premiumOnly;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}
