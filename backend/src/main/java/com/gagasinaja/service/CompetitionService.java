package com.gagasinaja.service;

import com.gagasinaja.dao.CompetitionDAO;
import com.gagasinaja.dao.UserDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.Competition;
import com.gagasinaja.util.ValidationUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pusat informasi kompetisi dengan contoh nyata Method Overloading
 * pada method pencarian searchCompetitions(...).
 */
// [PBO - METHOD OVERLOADING & CRUD SERVICE]: Menunjukkan Overloading pencarian lomba dan operasi Update lomba.
public class CompetitionService {

    private final CompetitionDAO competitionDAO = new CompetitionDAO();
    private final UserDAO userDAO = new UserDAO();

    public List<Competition> getAllCompetitions() throws DatabaseException {
        return competitionDAO.findAll();
    }

    /**
     * Method Overloading 1: Cari kompetisi hanya berdasarkan kata kunci judul/tema/penyelenggara.
     */
    // [PBO - METHOD OVERLOADING 1]: Versi ringan hanya 1 parameter kata kunci (meneruskan ke versi 3 parameter).
    public List<Competition> searchCompetitions(String keyword) throws DatabaseException {
        return searchCompetitions(keyword, "ALL", false);
    }

    /**
     * Method Overloading 2: Cari kompetisi dengan filter jenjang (PELAJAR/MAHASISWA/UMUM) & filter gratis.
     */
    // [PBO - METHOD OVERLOADING 2]: Nama sama (searchCompetitions), parameter lebih lengkap (keyword, targetLevel, freeOnly).
    public List<Competition> searchCompetitions(String keyword, String targetLevel, boolean freeOnly)
            throws DatabaseException {
        List<Competition> all = competitionDAO.findAll();
        List<Competition> filtered = new ArrayList<>();
        String q = (keyword == null) ? "" : keyword.trim().toLowerCase();
        String lvl = (targetLevel == null || targetLevel.trim().isEmpty()) ? "ALL" : targetLevel.trim().toUpperCase();

        for (Competition c : all) {
            boolean matchesQuery = q.isEmpty()
                    || c.getTitle().toLowerCase().contains(q)
                    || c.getTheme().toLowerCase().contains(q)
                    || c.getOrganizer().toLowerCase().contains(q);
            boolean matchesLevel = "ALL".equals(lvl)
                    || c.getTargetLevel().equalsIgnoreCase(lvl)
                    || "UMUM".equalsIgnoreCase(c.getTargetLevel());
            boolean matchesFree = !freeOnly || c.getFee() <= 0.0;

            if (matchesQuery && matchesLevel && matchesFree) {
                filtered.add(c);
            }
        }
        return filtered;
    }

    public void createCompetition(String title, String organizer, String theme, String targetLevel,
                                  String scopeLevel, String feeRaw, String deadlineRaw, String officialUrl,
                                  String description, String adminId)
            throws ValidationException, DatabaseException {
        Competition comp = new Competition(
                ValidationUtil.generateId("CMP"),
                ValidationUtil.requireNonBlank(title, "Judul lomba"),
                ValidationUtil.requireNonBlank(organizer, "Penyelenggara"),
                ValidationUtil.requireNonBlank(theme, "Tema esai"),
                ValidationUtil.requireNonBlank(targetLevel, "Target peserta").toUpperCase(),
                ValidationUtil.requireNonBlank(scopeLevel, "Cakupan lomba").toUpperCase(),
                ValidationUtil.requireNonNegativeDouble(feeRaw, "Biaya pendaftaran"),
                parseDate(deadlineRaw),
                ValidationUtil.requireNonBlank(officialUrl, "Tautan resmi"),
                description == null ? "" : description.trim(),
                adminId
        );
        competitionDAO.save(comp);
    }

    public void updateCompetition(String competitionId, String title, String organizer, String theme,
                                  String targetLevel, String scopeLevel, String feeRaw, String deadlineRaw,
                                  String officialUrl, String description)
            throws ValidationException, DatabaseException {
        Competition existing = competitionDAO.findById(competitionId);
        if (existing == null) {
            throw new ValidationException("Kompetisi tidak ditemukan.");
        }
        existing.setTitle(ValidationUtil.requireNonBlank(title, "Judul lomba"));
        existing.setOrganizer(ValidationUtil.requireNonBlank(organizer, "Penyelenggara"));
        existing.setTheme(ValidationUtil.requireNonBlank(theme, "Tema esai"));
        existing.setTargetLevel(ValidationUtil.requireNonBlank(targetLevel, "Target peserta").toUpperCase());
        existing.setScopeLevel(ValidationUtil.requireNonBlank(scopeLevel, "Cakupan lomba").toUpperCase());
        existing.setFee(ValidationUtil.requireNonNegativeDouble(feeRaw, "Biaya pendaftaran"));
        existing.setDeadline(parseDate(deadlineRaw));
        existing.setOfficialUrl(ValidationUtil.requireNonBlank(officialUrl, "Tautan resmi"));
        existing.setDescription(description == null ? "" : description.trim());
        competitionDAO.update(existing);
    }

    public void deleteCompetition(String competitionId) throws DatabaseException {
        competitionDAO.deleteById(competitionId);
    }

    public boolean toggleBookmark(String studentId, String competitionId) throws DatabaseException {
        return userDAO.toggleBookmark(studentId, competitionId);
    }

    private LocalDate parseDate(String raw) throws ValidationException {
        try {
            return LocalDate.parse(ValidationUtil.requireNonBlank(raw, "Deadline"));
        } catch (Exception e) {
            throw new ValidationException("Format tanggal deadline harus YYYY-MM-DD.");
        }
    }
}
