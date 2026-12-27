package com.gagasinaja.exception;

/**
 * Dilempar ketika kredensial login (email/password) tidak valid atau akun nonaktif.
 */
public class AuthenticationException extends GagasinException {

    public AuthenticationException(String message) {
        super("ERR_AUTH", message);
    }
}
