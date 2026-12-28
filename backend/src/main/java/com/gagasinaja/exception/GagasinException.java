package com.gagasinaja.exception;

/**
 * Base custom exception (Checked Exception) untuk seluruh aplikasi Gagasin.Aja.
 * Menjadi superclass bagi seluruh exception bisnis dan database (Inheritance).
 */
// [PBO - CUSTOM CHECKED EXCEPTION & INHERITANCE]: Class ini mewarisi 'Exception' bawaan Java (extends Exception)
// sebagai induk dari seluruh error buatan sendiri di aplikasi (Checked Exception -> wajib ditangkap try-catch/throws).
public class GagasinException extends Exception {

    // [PBO - FINAL & PRIVATE ENKAPSULASI]: 'private final' artinya kode error hanya bisa diisi sekali saat dibuat & tidak bisa diubah lagi.
    private final String errorCode;

    // [PBO - OVERLOADING CONSTRUCTOR]: Ada 3 bentuk constructor dengan nama sama (GagasinException) tetapi jumlah parameternya berbeda (1, 2, dan 3).
    public GagasinException(String message) {
        super(message); // [PBO - INHERITANCE]: Memanggil constructor milik class induk (Exception)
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

    // [PBO - ENKAPSULASI (Getter)]: Membaca nilai errorCode yang bersifat private dengan aman.
    public String getErrorCode() {
        return errorCode;
    }
}
