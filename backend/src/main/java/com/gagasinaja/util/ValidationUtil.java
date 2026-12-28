package com.gagasinaja.util;

import com.gagasinaja.exception.ValidationException;
import java.util.UUID;

/**
 * Final utility class untuk validasi input form dan pembuatan ID unik.
 */
// [PBO - FINAL CLASS]: Tidak dapat dijadikan induk (extends) agar aturan validasi tetap konsisten.
public final class ValidationUtil {

    // [PBO - PRIVATE CONSTRUCTOR]: Mencegah pembuatan objek karena seluruh helper bersifat static.
    private ValidationUtil() {
    }

    // [PBO - STATIC METHOD & EXCEPTION THROWING]: Bisa dipanggil tanpa objek dan melempar custom ValidationException jika input kosong.
    public static String requireNonBlank(String value, String fieldLabel) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldLabel + " wajib diisi.");
        }
        return value.trim();
    }

    public static int requirePositiveInt(String rawValue, String fieldLabel) throws ValidationException {
        try {
            int parsed = Integer.parseInt(requireNonBlank(rawValue, fieldLabel));
            if (parsed <= 0) {
                throw new ValidationException(fieldLabel + " harus lebih dari 0.");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldLabel + " harus berupa angka bulat yang valid.");
        }
    }

    public static double requireNonNegativeDouble(String rawValue, String fieldLabel) throws ValidationException {
        try {
            double parsed = Double.parseDouble(requireNonBlank(rawValue, fieldLabel));
            if (parsed < 0) {
                throw new ValidationException(fieldLabel + " tidak boleh bernilai negatif.");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldLabel + " harus berupa angka yang valid.");
        }
    }

    public static String requireValidEmail(String email) throws ValidationException {
        String clean = requireNonBlank(email, "Email").toLowerCase();
        if (!clean.contains("@") || !clean.contains(".")) {
            throw new ValidationException("Format email tidak valid.");
        }
        return clean;
    }

    public static String generateId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
