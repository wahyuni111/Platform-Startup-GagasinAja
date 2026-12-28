package com.gagasinaja.contract;

/**
 * Kontrak perilaku untuk naskah atau karya yang dapat diajukan ke proses review
 * serta dipantau status peninjauannya (EssaySubmission).
 */
// [PBO - INTERFACE]: Kontrak perilaku agar objek apa pun yang bisa direview wajib mengimplementasi 2 method ini.
public interface Reviewable {

    void submitForReview();

    String getReviewStatus();
}
