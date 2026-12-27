package com.gagasinaja.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Subclass User untuk peserta Pelajar (SMA/SMK/MA) dan Mahasiswa.
 * Menerapkan Constructor Overloading, Inheritance, Overriding, dan Collection (List).
 */
public class Student extends User {

    private String educationLevel; // PELAJAR atau MAHASISWA
    private String institution;
    private final List<String> bookmarkedCompetitionIds;

    // Constructor Overloading 1: untuk registrasi akun baru
    public Student(String userId, String fullName, String email, String passwordHash,
                   String phoneWhatsApp, String educationLevel, String institution) {
        this(userId, fullName, email, passwordHash, phoneWhatsApp, true, educationLevel, institution, new ArrayList<>());
    }

    // Constructor Overloading 2: untuk rekonstruksi lengkap dari database JDBC
    public Student(String userId, String fullName, String email, String passwordHash,
                   String phoneWhatsApp, boolean active, String educationLevel,
                   String institution, List<String> bookmarkedCompetitionIds) {
        super(userId, fullName, email, passwordHash, phoneWhatsApp, active);
        this.educationLevel = (educationLevel == null || educationLevel.isEmpty()) ? "MAHASISWA" : educationLevel.toUpperCase();
        this.institution = institution;
        this.bookmarkedCompetitionIds = (bookmarkedCompetitionIds != null)
                ? new ArrayList<>(bookmarkedCompetitionIds)
                : new ArrayList<>();
    }

    @Override
    public String getRoleName() {
        return "STUDENT";
    }

    @Override
    public String getDashboardPath() {
        return "/dashboard";
    }

    @Override
    public List<String> getRolePermissions() {
        return Arrays.asList("ORDER_PACKAGE", "SUBMIT_ESSAY", "BOOKMARK_COMPETITION", "JOIN_WHATSAPP_GROUP");
    }

    public void addBookmark(String competitionId) {
        if (competitionId != null && !bookmarkedCompetitionIds.contains(competitionId)) {
            bookmarkedCompetitionIds.add(competitionId);
        }
    }

    public void removeBookmark(String competitionId) {
        bookmarkedCompetitionIds.remove(competitionId);
    }

    public String getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(String educationLevel) {
        this.educationLevel = educationLevel;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public List<String> getBookmarkedCompetitionIds() {
        return Collections.unmodifiableList(bookmarkedCompetitionIds);
    }
}
