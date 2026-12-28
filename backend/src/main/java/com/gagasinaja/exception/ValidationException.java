package com.gagasinaja.exception;

/**
 * Dilempar ketika input form dari pengguna melanggar aturan validasi bisnis.
 */
// [PBO - MULTI-LEVEL INHERITANCE & CUSTOM EXCEPTION]: Mewarisi GagasinException ketika input form user tidak valid.
public class ValidationException extends GagasinException {

    public ValidationException(String message) {
        super("ERR_VALIDATION", message);
    }
}
