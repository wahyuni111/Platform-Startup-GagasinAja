package com.gagasinaja.exception;

/**
 * Dilempar ketika pengguna mencoba mengakses fitur atau paket yang bukan haknya.
 */
public class UnauthorizedException extends GagasinException {

    public UnauthorizedException(String message) {
        super("ERR_UNAUTHORIZED", message);
    }
}
