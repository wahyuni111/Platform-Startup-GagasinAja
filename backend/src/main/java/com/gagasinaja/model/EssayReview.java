package com.gagasinaja.model;

import java.io.Serializable;

/**
 * Hasil peninjauan atau proofreading naskah dari Mentor.
 * Terikat secara KOMPOSISI dengan EssaySubmission.
 */
// [PBO - ENKAPSULASI & RELASI KOMPOSISI (EssaySubmission -> EssayReview)]:
// Semua field bersifat private; data review ini bergantung penuh pada keberadaan EssaySubmission.
public class EssayReview implements Serializable {

    private final String reviewId;
    private final String submissionId; // [PBO - KOMPOSISI]: Menunjuk ke naskah induk.
    private final String mentorId;
    private String mentorName;
    private int score;
    private String feedbackNotes;
    private String reviewedFileUrl;
    private String createdAt;

    public EssayReview(String reviewId, String submissionId, String mentorId, String mentorName,
                       int score, String feedbackNotes, String reviewedFileUrl, String createdAt) {
        this.reviewId = reviewId;
        this.submissionId = submissionId;
        this.mentorId = mentorId;
        this.mentorName = mentorName;
        this.score = score;
        this.feedbackNotes = feedbackNotes;
        this.reviewedFileUrl = reviewedFileUrl;
        this.createdAt = createdAt;
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public String getMentorId() {
        return mentorId;
    }

    public String getMentorName() {
        return mentorName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getFeedbackNotes() {
        return feedbackNotes;
    }

    public void setFeedbackNotes(String feedbackNotes) {
        this.feedbackNotes = feedbackNotes;
    }

    public String getReviewedFileUrl() {
        return reviewedFileUrl;
    }

    public void setReviewedFileUrl(String reviewedFileUrl) {
        this.reviewedFileUrl = reviewedFileUrl;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
