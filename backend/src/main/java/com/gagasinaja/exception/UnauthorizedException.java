package com.gagasinaja.exception;

/**
 * Dilempar ketika pengguna mencoba mengakses fitur atau paket yang bukan haknya.
 */
// [PBO - MULTI-LEVEL INHERITANCE & CUSTOM EXCEPTION]: Mewarisi GagasinException untuk menolak akses peran/LMS ilegal.
public class UnauthorizedException extends GagasinException {

    public UnauthorizedException(String message) {
        super("ERR_UNAUTHORIZED", message);
    }
}
