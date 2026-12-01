package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final class LeadingZeroHelper {
    private LeadingZeroHelper() {
    }

    public static String formatCardinalPreservingLeadingZeros(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String strTrim = ArabicTextNormalizer.ArNorm.toAsciiDigits(str).trim();
        return hasLeadingZeroMultiDigit(strTrim) ? ArabicTextNormalizer.ArNorm.spellDigits(strTrim) : ArabicTextNormalizer.ArNorm.cardinal(strTrim);
    }

    public static boolean hasLeadingZeroMultiDigit(String str) {
        if (str == null || str.length() < 2 || str.charAt(0) != '0') {
            return false;
        }
        for (int i2 = 1; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt < '0' || cCharAt > '9') {
                return false;
            }
        }
        return true;
    }
}
