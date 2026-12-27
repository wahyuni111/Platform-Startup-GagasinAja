package com.gagasinaja.contract;

/**
 * Kontrak perilaku untuk naskah atau karya yang dapat diajukan ke proses review
 * serta dipantau status peninjauannya (EssaySubmission).
 */
public interface Reviewable {

    void submitForReview();

    String getReviewStatus();
}
