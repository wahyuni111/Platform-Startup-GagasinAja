package com.gagasinaja.service;

import com.gagasinaja.dao.PackageOrderDAO;
import com.gagasinaja.dao.SubmissionDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.QuotaExceededException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.EssayReview;
import com.gagasinaja.model.EssaySubmission;
import com.gagasinaja.model.User;
import com.gagasinaja.util.ValidationUtil;
import java.util.List;

/**
 * Service pengumpulan esai, review mentor, revisi dengan proteksi synchronized,
 * serta operasi Update dan Delete naskah.
 */
// [PBO - SYNCHRONIZED, OVERLOADING, EXCEPTION & UPDATE/DELETE]:
// Mengatur pengumpulan draf, revisi aman multi-thread, serta update & delete data naskah.
public class SubmissionService {

    private final SubmissionDAO submissionDAO = new SubmissionDAO();
    private final PackageOrderDAO orderDAO = new PackageOrderDAO();

    public void submitNewEssay(User student, String title, String draftUrl, int pageCount,
                               String submissionType, String competitionId)
            throws ValidationException, DatabaseException {
        String cleanTitle = ValidationUtil.requireNonBlank(title, "Judul esai");
        String cleanUrl = ValidationUtil.requireNonBlank(draftUrl, "Tautan draf (Google Docs / PDF)");
        if (pageCount <= 0) {
            throw new ValidationException("Jumlah halaman minimal 1.");
        }
        String cleanType = ValidationUtil.requireNonBlank(submissionType, "Tipe pengumpulan").toUpperCase();

        // Tentukan kuota revisi otomatis sesuai paket aktif: One on One = 2x, Proofreading/Batch = 1x
        List<String> activePackages = orderDAO.findActivePackagesByStudent(student.getUserId());
        int revisionQuota = ("ONE_ON_ONE".equals(cleanType) || activePackages.contains("ONE_ON_ONE")) ? 2 : 1;

        EssaySubmission sub = new EssaySubmission(
                ValidationUtil.generateId("SUB"),
                student.getUserId(),
                student.getFullName(),
                null,
                (competitionId != null && !competitionId.trim().isEmpty()) ? competitionId.trim() : null,
                null,
                null,
                cleanTitle,
                cleanUrl,
                pageCount,
                cleanType,
                revisionQuota,
                "MENUNGGU_REVIEW",
                null
        );
        submissionDAO.save(sub);
    }

    /**
     * Synchronized agar pengurangan kuota revisi pada objek yang sama aman dari race condition.
     */
    // [PBO - SYNCHRONIZED + POLYMORPHISM OVERLOADING]: Kunci thread saat cek & potong kuota revisi,
    // lalu pilih salah satu versi addRevision() sesuai ada/tidaknya perubahan halaman.
    public synchronized void submitRevision(String studentId, String submissionId, String newFileUrl,
                                          String note, int newPageCount)
            throws ValidationException, UnauthorizedException, QuotaExceededException, DatabaseException {
        EssaySubmission sub = submissionDAO.findById(submissionId);
        if (sub == null) {
            throw new ValidationException("Draf esai tidak ditemukan.");
        }
        if (!sub.getStudentId().equals(studentId)) {
            throw new UnauthorizedException("Anda tidak berhak merevisi naskah milik peserta lain.");
        }
        String cleanUrl = ValidationUtil.requireNonBlank(newFileUrl, "Tautan draf revisi");
        if (newPageCount > 0) {
            sub.addRevision(cleanUrl, note, newPageCount); // Overloaded version 2
        } else {
            sub.addRevision(cleanUrl, note);               // Overloaded version 1
        }
        submissionDAO.update(sub);
    }

    public void updateSubmissionMetadata(String studentId, String role, String submissionId, String title, String draftUrl, int pageCount)
            throws ValidationException, UnauthorizedException, DatabaseException {
        EssaySubmission sub = submissionDAO.findById(submissionId);
        if (sub == null) {
            throw new ValidationException("Draf esai tidak ditemukan.");
        }
        if (!"ADMIN".equalsIgnoreCase(role) && !sub.getStudentId().equals(studentId)) {
            throw new UnauthorizedException("Tidak memiliki izin mengubah draf ini.");
        }
        sub.setTitle(ValidationUtil.requireNonBlank(title, "Judul esai"));
        sub.setDraftUrl(ValidationUtil.requireNonBlank(draftUrl, "Tautan draf"));
        if (pageCount > 0) {
            sub.setPageCount(pageCount);
        }
        submissionDAO.update(sub);
    }

    public void deleteSubmission(String studentId, String role, String submissionId)
            throws ValidationException, UnauthorizedException, DatabaseException {
        EssaySubmission sub = submissionDAO.findById(submissionId);
        if (sub == null) {
            throw new ValidationException("Draf esai tidak ditemukan.");
        }
        if (!"ADMIN".equalsIgnoreCase(role) && !sub.getStudentId().equals(studentId)) {
            throw new UnauthorizedException("Tidak memiliki izin menghapus draf ini.");
        }
        submissionDAO.deleteById(submissionId);
    }

    public void addReview(User mentor, String submissionId, int score, String feedback,
                          String reviewedFileUrl, String nextStatus)
            throws ValidationException, DatabaseException {
        if (score < 0 || score > 100) {
            throw new ValidationException("Skor harus di antara 0 sampai 100.");
        }
        String cleanFeedback = ValidationUtil.requireNonBlank(feedback, "Catatan review");
        String status = ("SELESAI".equalsIgnoreCase(nextStatus)) ? "SELESAI" : "PERLU_REVISI";

        EssayReview review = new EssayReview(
                ValidationUtil.generateId("REV"),
                submissionId,
                mentor.getUserId(),
                mentor.getFullName(),
                score,
                cleanFeedback,
                reviewedFileUrl == null ? "" : reviewedFileUrl.trim(),
                null
        );
        submissionDAO.saveReviewAndUpdateStatus(review, status);
    }

    public List<EssaySubmission> findByStudent(String studentId) throws DatabaseException {
        return submissionDAO.findByStudentId(studentId);
    }

    public List<EssaySubmission> findForMentor(String mentorId) throws DatabaseException {
        return submissionDAO.findByMentorOrUnassigned(mentorId);
    }

    public List<EssaySubmission> findAll() throws DatabaseException {
        return submissionDAO.findAll();
    }
}
