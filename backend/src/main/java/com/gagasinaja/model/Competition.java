package com.gagasinaja.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Entitas katalog kompetisi esai ilmiah (Pelajar & Mahasiswa, Nasional & Internasional).
 */
// [PBO - ENKAPSULASI & ACCESS MODIFIER private]: Semua data katalog lomba disembunyikan sebagai field private.
public class Competition implements Serializable {

    private final String competitionId; // [PBO - FINAL]: ID lomba tidak berubah setelah dibuat.
    private String title;
    private String organizer;
    private String theme;
    private String targetLevel; // PELAJAR, MAHASISWA, UMUM
    private String scopeLevel;  // NASIONAL, INTERNASIONAL
    private double fee;
    private LocalDate deadline;
    private String officialUrl;
    private String description;
    private String createdBy; // [PBO - RELASI ASOSIASI]: Terhubung ke ID Admin pembuat data lomba.

    // [PBO - CONSTRUCTOR]: Menerima seluruh data lomba saat objek pertama kali dibuat.
    public Competition(String competitionId, String title, String organizer, String theme,
                       String targetLevel, String scopeLevel, double fee, LocalDate deadline,
                       String officialUrl, String description, String createdBy) {
        this.competitionId = competitionId;
        this.title = title;
        this.organizer = organizer;
        this.theme = theme;
        this.targetLevel = targetLevel;
        this.scopeLevel = scopeLevel;
        this.fee = fee;
        this.deadline = deadline;
        this.officialUrl = officialUrl;
        this.description = description;
        this.createdBy = createdBy;
    }

    public boolean isOpen() {
        return deadline != null && !deadline.isBefore(LocalDate.now());
    }

    public String getCompetitionId() {
        return competitionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(String targetLevel) {
        this.targetLevel = targetLevel;
    }

    public String getScopeLevel() {
        return scopeLevel;
    }

    public void setScopeLevel(String scopeLevel) {
        this.scopeLevel = scopeLevel;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getOfficialUrl() {
        return officialUrl;
    }

    public void setOfficialUrl(String officialUrl) {
        this.officialUrl = officialUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}
