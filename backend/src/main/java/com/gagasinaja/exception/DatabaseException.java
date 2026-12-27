package com.gagasinaja.exception;

/**
 * Membungkus SQLException dari JDBC agar lapisan Servlet tetap bersih.
 */
public class DatabaseException extends GagasinException {

    public DatabaseException(String message, Throwable cause) {
        super("ERR_DATABASE", message, cause);
    }

    public DatabaseException(String message) {
        super("ERR_DATABASE", message);
    }
}
