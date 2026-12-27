package com.gagasinaja.exception;

/**
 * Base custom exception (Checked Exception) untuk seluruh aplikasi Gagasin.Aja.
 * Menjadi superclass bagi seluruh exception bisnis dan database (Inheritance).
 */
public class GagasinException extends Exception {

    private final String errorCode;

    public GagasinException(String message) {
        super(message);
        this.errorCode = "ERR_GAGASIN";
    }

    public GagasinException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public GagasinException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
