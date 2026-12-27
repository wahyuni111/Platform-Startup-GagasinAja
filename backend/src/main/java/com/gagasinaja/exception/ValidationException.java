package com.gagasinaja.exception;

/**
 * Dilempar ketika input form dari pengguna melanggar aturan validasi bisnis.
 */
public class ValidationException extends GagasinException {

    public ValidationException(String message) {
        super("ERR_VALIDATION", message);
    }
}
