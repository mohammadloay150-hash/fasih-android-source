package org.pbt.fasih;

import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class FasihTextExt {
    private static final Pattern PAT_FINAL_YA_KASRA = Pattern.compile("([\\u0628-\\u063A\\u0641-\\u0648])(?=\\u064A(?![\\u0621-\\u064A\\u064B-\\u0652\\u0670]))");
    private static final Pattern PAT_ALIF_EXTRA_MARKS = Pattern.compile("\\u0627[\\u064C-\\u0652]+");
    private static final Pattern PAT_MADDA_MARKS = Pattern.compile("\\u0622[\\u064B-\\u0652]+");

    private FasihTextExt() {
    }

    public static String addFinalYaKasra(String str) {
        if (str == null || str.isEmpty() || str.indexOf(1610) < 0) {
            return str;
        }
        return PAT_FINAL_YA_KASRA.matcher(str).replaceAll("$1ِ");
    }

    public static String stripAlifMarks(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        if (str.indexOf(1575) >= 0) {
            str = PAT_ALIF_EXTRA_MARKS.matcher(str).replaceAll("ا");
        }
        if (str.indexOf(1570) >= 0) {
            return PAT_MADDA_MARKS.matcher(str).replaceAll("آ");
        }
        return str;
    }

    public static String getInvisibleCharName(String str) {
        if (str == null) {
            return null;
        }
        String strTrim = str.trim();
        if (strTrim.length() != 1) {
            return null;
        }
        char cCharAt = strTrim.charAt(0);
        switch (cCharAt) {
            case 173:
                return "شَرْطَةٌ مَخْفِيَّةٌ";
            case 1564:
                return "عَلَامَةٌ عَرَبِيَّةٌ";
            case 8203:
                return "مَسَافَةٌ صِفْرِيَّةٌ";
            case 8204:
                return "مَانِعُ الوَصْلِ";
            case 8205:
                return "وَاصِلٌ";
            case 8206:
                return "عَلَامَةُ اليَسَارِ";
            case 8207:
                return "عَلَامَةُ اليَمِينِ";
            case 65279:
                return "رَمْزٌ خَفِيٌّ";
            default:
                if ((cCharAt < 8234 || cCharAt > 8238) && (cCharAt < 8288 || cCharAt > 8297)) {
                    return null;
                }
                return "رَمْزٌ خَفِيٌّ";
        }
    }
}
