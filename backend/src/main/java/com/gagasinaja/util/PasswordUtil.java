package com.gagasinaja.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class bertipe final untuk hashing dan verifikasi password.
 * Menggunakan modifier final class agar algoritma keamanan tidak dapat di-override subclass,
 * serta static method agar dapat dipanggil langsung tanpa instansiasi.
 */
// [PBO - FINAL CLASS]: Keyword 'final' sebelum class mencegah class ini diwarisi/di-extends oleh class lain demi keamanan hashing.
public final class PasswordUtil {

    // [PBO - PRIVATE CONSTRUCTOR]: Mencegah siapapun membuat objek lewat 'new PasswordUtil()' karena semua method-nya sudah static.
    private PasswordUtil() {
        // Mencegah instansiasi utility class
    }

    // [PBO - STATIC METHOD]: Keyword 'static' membuat method ini menempel ke class, bisa langsung dipanggil: PasswordUtil.hashPassword(...)
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password tidak boleh null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia", e);
        }
    }

    public static boolean verify(String rawPassword, String expectedHash) {
        if (rawPassword == null || expectedHash == null) {
            return false;
        }
        return hashPassword(rawPassword).equalsIgnoreCase(expectedHash);
    }
}
