package com.gagasinaja.exception;

/**
 * Dilempar ketika kredensial login (email/password) tidak valid atau akun nonaktif.
 */
// [PBO - MULTI-LEVEL INHERITANCE & CUSTOM EXCEPTION]: Class anak dari GagasinException khusus error login/akun.
public class AuthenticationException extends GagasinException {

    public AuthenticationException(String message) {
        super("ERR_AUTH", message);
    }
}
