package com.gagasinaja.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Final utility class untuk pemformatan mata uang Rupiah (IDR).
 */
public final class CurrencyUtil {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private CurrencyUtil() {
    }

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
