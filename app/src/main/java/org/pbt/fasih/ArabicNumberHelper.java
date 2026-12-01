package org.pbt.fasih;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class ArabicNumberHelper {
    public static final String BOUNDARY_LEFT = "(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])";
    public static final String BOUNDARY_RIGHT = "(?!\\d)(?![.,\\u060c\\u066b\\u066c]\\d)";
    public static final String CURRENCY_NUMBER_CORE = "((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)";

    /* JADX INFO: renamed from: D, reason: collision with root package name */
    private static final String f5373D = "[0-9\\u0660-\\u0669\\u06F0-\\u06F9]";
    private static final String SEP_ANY = "[.,\\u060c\\u066b\\u066c]";
    private static final String THOUSANDS_CORE = "(?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?";
    private static final Pattern SENTENCE_SPLIT_PATTERN = Pattern.compile("(?<=(?<![0-9\\u0660-\\u0669\\u06F0-\\u06F9])[.\\u060c\\u061b\\u061f!?,;\\n]|(?<=[0-9\\u0660-\\u0669\\u06F0-\\u06F9])[\\u061b\\u061f!;\\n]|(?<=[0-9\\u0660-\\u0669\\u06F0-\\u06F9])[.,\\u060c\\u066b\\u066c](?![0-9\\u0660-\\u0669\\u06F0-\\u06F9])|(?<![0-9\\u0660-\\u0669\\u06F0-\\u06F9])\\.(?![0-9\\u0660-\\u0669\\u06F0-\\u06F9])|(?<![0-9\\u0660-\\u0669\\u06F0-\\u06F9]):(?![0-9\\u0660-\\u0669\\u06F0-\\u06F9]))(?=[^.\\u060c\\u061b\\u061f!?,;\\n])");
    private static final Pattern PAT_THOUSANDS_FULL = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?)(?!\\d)(?![.,\\u060c\\u066b\\u066c]\\d)");
    private static final Pattern PAT_THOUSANDS_STRICT_ONLY = Pattern.compile("^(?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?$");
    private static final Pattern PAT_PERCENT_SAFE = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)(?=\\s*%)\\s*%");
    private static final Pattern PAT_PERMILLE_SAFE = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)(?=\\s*‰)\\s*‰");

    public static String[] splitSentencesSafely(String str) {
        return PausePunctuationHelper.splitSentencesSafely(str);
    }

    private ArabicNumberHelper() {
    }

    private static boolean isArabicLetter(char c2) {
        return (c2 >= 1569 && c2 <= 1610) || c2 == 1648 || c2 == 1649;
    }

    public static Pattern compileCurrencyPost(String str) {
        return Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)\\s*" + Pattern.quote(str));
    }

    public static Pattern compileCurrencyPre(String str) {
        return Pattern.compile(Pattern.quote(str) + "\\s*" + CURRENCY_NUMBER_CORE + BOUNDARY_RIGHT);
    }

    private static boolean isAllZeros(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (str.charAt(i2) != '0') {
                return false;
            }
        }
        return true;
    }

    private static String formatDecimalWords(String str, String str2) {
        if ("0".equals(str2) || "00".equals(str2)) {
            return ArabicTextNormalizer.ArNorm.cardinal(str) + " فَاصِلَة صِفْرٌ";
        }
        return ArabicTextNormalizer.ArNorm.cardinal(str) + " فَاصِلَة " + ArabicTextNormalizer.ArNorm.spellDigits(str2);
    }

    private static String normalizeDecimalOrThousandsToken(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        if (PAT_THOUSANDS_STRICT_ONLY.matcher(str).matches()) {
            String strReplace = str.replace(",", "").replace("٬", "");
            int iIndexOf = strReplace.indexOf(46);
            if (iIndexOf >= 0) {
                return formatDecimalWords(strReplace.substring(0, iIndexOf), strReplace.substring(iIndexOf + 1));
            }
            return ArabicTextNormalizer.ArNorm.cardinal(strReplace);
        }
        String[] strArrSplit = str.split("[.,\\u060c\\u066b]", 2);
        if (strArrSplit.length == 2) {
            return formatDecimalWords(strArrSplit[0], strArrSplit[1]);
        }
        return ArabicTextNormalizer.ArNorm.cardinal(str);
    }

    public static String amountWords(String str, String str2) {
        String strReplace;
        if (str == null || str.isEmpty()) {
            return str2;
        }
        if (PAT_THOUSANDS_STRICT_ONLY.matcher(str).matches()) {
            strReplace = str.replace(",", "").replace("٬", "");
        } else {
            strReplace = str.replace(',', '.').replace((char) 1548, '.').replace((char) 1643, '.');
        }
        if (!strReplace.contains(".")) {
            return ArabicTextNormalizer.ArNorm.cardinal(strReplace) + " " + str2;
        }
        String[] strArrSplit = strReplace.split("\\.", 2);
        String str3 = strArrSplit[0];
        String str4 = strArrSplit[1];
        String strCardinal = ArabicTextNormalizer.ArNorm.cardinal(str3);
        if (!str4.isEmpty() && !isAllZeros(str4)) {
            return strCardinal + " " + str2 + " وَ" + ArabicTextNormalizer.ArNorm.cardinal(str4.concat("00").substring(0, 2));
        }
        return strCardinal + " " + str2;
    }

    public static String xPercent(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        Matcher matcher = PAT_PERCENT_SAFE.matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(normalizeDecimalOrThousandsToken(matcher.group(1)) + " بِالْمِئَةِ"));
        }
        matcher.appendTail(stringBuffer);
        Matcher matcher2 = PAT_PERMILLE_SAFE.matcher(stringBuffer.toString());
        StringBuffer stringBuffer2 = new StringBuffer();
        while (matcher2.find()) {
            matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(normalizeDecimalOrThousandsToken(matcher2.group(1)) + " بِالْأَلْفِ"));
        }
        matcher2.appendTail(stringBuffer2);
        return stringBuffer2.toString();
    }

    public static String replaceThousandsInNumbers(String str) {
        String strCardinal;
        if (str == null || str.isEmpty()) {
            return str;
        }
        Matcher matcher = PAT_THOUSANDS_FULL.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        do {
            String strReplace = matcher.group(1).replace(",", "").replace("٬", "");
            int iIndexOf = strReplace.indexOf(46);
            if (iIndexOf >= 0) {
                strCardinal = formatDecimalWords(strReplace.substring(0, iIndexOf), strReplace.substring(iIndexOf + 1));
            } else {
                strCardinal = ArabicTextNormalizer.ArNorm.cardinal(strReplace);
            }
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(strCardinal));
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static char foldSingleDigit(char c2) {
        if (c2 >= 1632 && c2 <= 1641) {
            return (char) ((c2 - 1632) + 48);
        }
        if (c2 >= 1776 && c2 <= 1785) {
            return (char) ((c2 - 1776) + 48);
        }
        return c2;
    }

    private static boolean isThousandsSep(char c2) {
        return c2 == ',' || c2 == 1644;
    }

    public static int scanDigitOrThousandsEnd(String str, int i2) {
        int i3;
        int length = str.length();
        int i4 = i2;
        while (i4 < length && BilingualSegmenter.isDigit(str.charAt(i4))) {
            i4++;
        }
        int i5 = i4 - i2;
        if (i5 >= 1 && i5 <= 3 && i4 < length && isThousandsSep(str.charAt(i4))) {
            int i6 = 0;
            int i7 = i4;
            while (true) {
                int i8 = i7 + 3;
                if (i8 >= length || !isThousandsSep(str.charAt(i7)) || !BilingualSegmenter.isDigit(str.charAt(i7 + 1)) || !BilingualSegmenter.isDigit(str.charAt(i7 + 2)) || !BilingualSegmenter.isDigit(str.charAt(i8)) || ((i3 = i7 + 4) < length && BilingualSegmenter.isDigit(str.charAt(i3)))) {
                    break;
                }
                i6++;
                i7 = i3;
            }
            if (i6 >= 2 || (i6 == 1 && foldSingleDigit(str.charAt(i2)) != '0')) {
                return i7;
            }
        }
        return i4;
    }

    public static String stripThousandsSeparators(String str) {
        if (str == null) {
            return null;
        }
        return str.replace(",", "").replace("٬", "");
    }
}
