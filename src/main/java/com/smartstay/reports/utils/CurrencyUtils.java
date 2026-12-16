package com.smartstay.reports.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * WARNING: DO NOT rename, move or delete this class or change its method names or signatures.
 * PDF templates (e.g. invoice-consolidated.html) call it by its full name as plain text:
 * {@code T(com.smartstay.reports.utils.CurrencyUtils).formatInr(n)}.
 * The compiler does not check templates, so the build still passes after a change here,
 * but PDF generation then fails at runtime with a TemplateProcessingException.
 * If a change is unavoidable, update every template that uses it in the same commit.
 * <p>
 * Money formatting in the Indian numbering system (lakh / crore grouping):
 * the last three digits form one group, every group before them has two digits.
 * <p>
 * 1234567.5 -> ₹12,34,567.50, 7500 -> ₹7,500, -500 -> -₹500.
 * <p>
 * DecimalFormat cannot do this: it applies a single grouping size,
 * so even the en-IN pattern comes out as 1,234,567.
 */
public final class CurrencyUtils {

    private static final String RUPEE = "₹";

    private CurrencyUtils() {
    }

    /** Rupee symbol plus the Indian-grouped amount; paise shown only when not zero. */
    public static String formatInr(Double amount) {
        if (amount == null) {
            return RUPEE + "0";
        }
        String formatted = formatIndian(amount);
        return formatted.startsWith("-") ? "-" + RUPEE + formatted.substring(1) : RUPEE + formatted;
    }

    /** Indian-grouped amount without the rupee symbol; paise shown only when not zero. */
    public static String formatIndian(Double amount) {
        if (amount == null) {
            return "0";
        }
        BigDecimal value = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
        boolean negative = value.signum() < 0;
        String plain = value.abs().toPlainString();

        int dot = plain.indexOf('.');
        String integerPart = plain.substring(0, dot);
        String paise = plain.substring(dot + 1);

        String result = groupIndian(integerPart) + ("00".equals(paise) ? "" : "." + paise);
        return negative ? "-" + result : result;
    }

    private static String groupIndian(String digits) {
        int length = digits.length();
        if (length <= 3) {
            return digits;
        }
        String lastThree = digits.substring(length - 3);
        String leading = digits.substring(0, length - 3);

        StringBuilder grouped = new StringBuilder();
        int firstGroup = leading.length() % 2 == 0 ? 2 : 1;
        grouped.append(leading, 0, firstGroup);
        for (int i = firstGroup; i < leading.length(); i += 2) {
            grouped.append(',').append(leading, i, i + 2);
        }
        return grouped.append(',').append(lastThree).toString();
    }
}
