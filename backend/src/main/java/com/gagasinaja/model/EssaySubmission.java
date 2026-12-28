package com.gagasinaja.model;

import com.gagasinaja.contract.Reviewable;
import com.gagasinaja.exception.QuotaExceededException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas pengumpulan draf esai dan tugas praktik.
 * Menerapkan:
 * - Interface Reviewable
 * - Static Nested Class (RevisionLog)
 * - Modifier synchronized (consumeRevisionQuota)
 * - Method Overloading (addRevision)
 * - Komposisi dengan EssayReview
 */
// [PBO - INTERFACE REALIZATION (implements Reviewable)]: Wajib mengisi method kontrak review esai.
public class EssaySubmission implements Reviewable, Serializable {

    private final String submissionId; // [PBO - FINAL & PRIVATE]: ID naskah permanen & terenkapsulasi.
    private final String studentId;    // [PBO - RELASI ASOSIASI]: Terhubung ke ID Student penulis esai.
    private String studentName;
    private String orderId;
    private String competitionId;
    private String mentorId;
    private String mentorName;
    private String title;
    private String draftUrl;
    private int pageCount;
    private String submissionType; // PROOFREADING, BATCH_TASK, ONE_ON_ONE
    private int remainingRevisions;
    private String status; // MENUNGGU_REVIEW, PERLU_REVISI, SELESAI
    // [PBO - COLLECTION & RELASI KOMPOSISI]: Log revisi & hasil review dimiliki penuh oleh EssaySubmission.
    private final List<RevisionLog> revisions;
    private final List<EssayReview> reviews;
    private String createdAt;

    /**
     * Static Nested Class untuk mencatat riwayat versi perbaikan naskah.
     */
    // [PBO - STATIC NESTED CLASS]: Cetakan log revisi yang menempel secara static di dalam EssaySubmission.
    public static class RevisionLog implements Serializable {
        private final int versionNumber;
        private final String fileUrl;
        private final String note;
        private final String uploadedAt;

        public RevisionLog(int versionNumber, String fileUrl, String note, String uploadedAt) {
            this.versionNumber = versionNumber;
            this.fileUrl = fileUrl;
            this.note = note;
            this.uploadedAt = uploadedAt;
        }

        public int getVersionNumber() {
            return versionNumber;
        }

        public String getFileUrl() {
            return fileUrl;
        }

        public String getNote() {
            return note;
        }

        public String getUploadedAt() {
            return uploadedAt;
        }

        public String serializeLine() {
            String safeNote = note == null ? "" : note.replace("|", "/").replace("\n", " ");
            return versionNumber + "|" + fileUrl + "|" + safeNote + "|" + uploadedAt;
        }
    }

    public EssaySubmission(String submissionId, String studentId, String studentName, String orderId,
                           String competitionId, String mentorId, String mentorName, String title,
                           String draftUrl, int pageCount, String submissionType,
                           int remainingRevisions, String status, String createdAt) {
        this.submissionId = submissionId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.orderId = orderId;
        this.competitionId = competitionId;
        this.mentorId = mentorId;
        this.mentorName = mentorName;
        this.title = title;
        this.draftUrl = draftUrl;
        this.pageCount = pageCount;
        this.submissionType = submissionType;
        this.remainingRevisions = remainingRevisions;
        this.status = status;
        this.createdAt = createdAt;
        this.revisions = new ArrayList<>();
        this.reviews = new ArrayList<>();
    }

    /**
     * Synchronized method: mencegah race condition saat dua HTTP request
     * mengonsumsi kuota revisi terakhir secara bersamaan.
     */
    // [PBO - SYNCHRONIZED & CUSTOM EXCEPTION]: Keyword 'synchronized' mengunci method agar 2 request paralel tidak bisa
    // mengurangi kuota revisi bersamaan; melempar QuotaExceededException jika sisa kuota = 0.
    public synchronized void consumeRevisionQuota() throws QuotaExceededException {
        if (remainingRevisions <= 0) {
            throw new QuotaExceededException("Kuota revisi untuk naskah ini sudah habis.");
        }
        this.remainingRevisions--;
    }

    /**
     * Method Overloading 1: unggah revisi tanpa mengubah jumlah halaman.
     */
    // [PBO - METHOD OVERLOADING 1]: Versi 2 parameter (fileUrl, note).
    public void addRevision(String newFileUrl, String note) throws QuotaExceededException {
        consumeRevisionQuota();
        int nextVersion = revisions.size() + 2;
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.revisions.add(new RevisionLog(nextVersion, newFileUrl, note, now));
        this.draftUrl = newFileUrl;
        this.status = "MENUNGGU_REVIEW";
    }

    /**
     * Method Overloading 2: unggah revisi sekaligus memperbarui jumlah halaman terbaru.
     */
    // [PBO - METHOD OVERLOADING 2]: Nama sama (addRevision), tetapi menerima 3 parameter (+ newPageCount).
    public void addRevision(String newFileUrl, String note, int newPageCount) throws QuotaExceededException {
        addRevision(newFileUrl, note);
        if (newPageCount > 0) {
            this.pageCount = newPageCount;
        }
    }

    public void loadRevisionFromStorage(RevisionLog log) {
        if (log != null) {
            this.revisions.add(log);
        }
    }

    public void addReview(EssayReview review) {
        if (review != null) {
            this.reviews.add(review);
        }
    }

    // [PBO - METHOD OVERRIDING DARI INTERFACE Reviewable]: Implementasi nyata kontrak Reviewable.
    @Override
    public void submitForReview() {
        this.status = "MENUNGGU_REVIEW";
    }

    @Override
    public String getReviewStatus() {
        return status;
    }

    public String serializeRevisionHistory() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < revisions.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(revisions.get(i).serializeLine());
        }
        return sb.toString();
    }

    public String getSubmissionId() { return submissionId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getOrderId() { return orderId; }
    public String getCompetitionId() { return competitionId; }
    public String getMentorId() { return mentorId; }
    public void setMentorId(String mentorId) { this.mentorId = mentorId; }
    public String getMentorName() { return mentorName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDraftUrl() { return draftUrl; }
    public void setDraftUrl(String draftUrl) { this.draftUrl = draftUrl; }
    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }
    public String getSubmissionType() { return submissionType; }
    public int getRemainingRevisions() { return remainingRevisions; }
    public void setRemainingRevisions(int remainingRevisions) { this.remainingRevisions = remainingRevisions; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public List<RevisionLog> getRevisions() { return Collections.unmodifiableList(revisions); }
    public List<EssayReview> getReviews() { return Collections.unmodifiableList(reviews); }
}
