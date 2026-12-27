package com.gagasinaja.exception;

/**
 * Dilempar ketika jatah revisi (1x Proofreading / 2x One-on-One)
 * atau kuota 3x pertemuan mentoring telah habis.
 */
public class QuotaExceededException extends GagasinException {

    public QuotaExceededException(String message) {
        super("ERR_QUOTA_EXCEEDED", message);
    }
}
