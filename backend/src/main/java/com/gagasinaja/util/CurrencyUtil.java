package com.gagasinaja.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Final utility class untuk pemformatan mata uang Rupiah (IDR).
 */
// [PBO - FINAL CLASS]: Class utilitas yang dikunci agar tidak bisa diubah lewat pewarisan (extends).
public final class CurrencyUtil {

    // [PBO - STATIC FINAL CONSTANT]: Variabel milik class (static) yang nilainya tetap/permanen (final).
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    // [PBO - PRIVATE CONSTRUCTOR]: Tidak perlu 'new CurrencyUtil()', cukup panggil method static-nya.
    private CurrencyUtil() {
    }

    // [PBO - STATIC METHOD]: Dipanggil langsung dari class lain lewat CurrencyUtil.formatIDR(harga).
    public static String formatIDR(double amount) {
        NumberFormat formatter = NumberFormat.getIntegerInstance(ID_LOCALE);
        return "Rp" + formatter.format(Math.round(amount));
    }

    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
