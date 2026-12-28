package com.gagasinaja.exception;

/**
 * Dilempar ketika jatah revisi (1x Proofreading / 2x One-on-One)
 * atau kuota 3x pertemuan mentoring telah habis.
 */
// [PBO - MULTI-LEVEL INHERITANCE]: Mewarisi GagasinException (yang sebelumnya mewarisi Exception bawaan Java).
public class QuotaExceededException extends GagasinException {

    public QuotaExceededException(String message) {
        super("ERR_QUOTA_EXCEEDED", message);
    }
}
