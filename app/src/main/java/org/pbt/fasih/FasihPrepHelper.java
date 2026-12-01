package org.pbt.fasih;

import android.content.Context;
import android.preference.PreferenceManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class FasihPrepHelper {
    private static final String LAT_ALPHA = "A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F\\u1E00-\\u1EFF";
    private static final char SHADDA = 1617;
    private static final Pattern PAT_COMB_ALIF_INIT = Pattern.compile("(?<![ء-يٱ])((?:[وفبكل][َِ]?)?(?:الْ?)?)ا([ً-ْٰ]*)([ٕٓٔ])");
    private static final Pattern PAT_COMB_HAMZA_STRAY = Pattern.compile("[ٕٓٔ]");
    private static final Pattern PAT_QURAN_OR_STRAY_MARKS = Pattern.compile("[ؐ-ؚٓ-ٟۖ-ۭ]");
    private static final Pattern PAT_SUN_LAM_SUKUN = Pattern.compile("(?<![ء-ي])((?:[وفبك][َِ]?)?(?:[اٱ]َ?ل|لِ?ل))ْ([تثدذرزسشصضطظلن])([ً-ْ]*)");
    private static final Pattern PAT_ORPHAN_MARKS = Pattern.compile("(^|(?<=[^ء-يٱً-ْٰ]))[ً-ْٰ]+");
    private static final Pattern PAT_END_WORD = Pattern.compile("([ء-يٱ][ء-يٱً-ْٰ]*)(?=\\s*[)\\]}\"»']*(?:[.!?؟۔\\n]|[,،؛:!\\-_…]*\\s*$))");
    private static final Pattern PAT_WAQF_TAN_FATHA = Pattern.compile("(ًا|اً|ًى|ىً|ً)$");
    private static final Pattern PAT_WAQF_TA_MARBUTA = Pattern.compile("ة[ً-ْٰ]*$");
    private static final Pattern PAT_WAQF_END_MARKS = Pattern.compile("[ً-ْٰ]+$");
    private static final Pattern PAT_TAN_AFTER_ALIF = Pattern.compile("اً");
    private static final Pattern PAT_ALIF_FATHA = Pattern.compile("([ب-ي])اَ");
    private static final Pattern PAT_ALIF_HAMZA_KASRA_WRONG = Pattern.compile("إ[ً-ُْ]+");
    private static final Pattern PAT_ALIF_HAMZA_BARE = Pattern.compile("إ(?![\\u0650])");
    private static final Pattern PAT_INIT_ALEF_HAMZA_ABOVE_BARE = Pattern.compile("(?<![ء-يٱ])((?:الْ?)?)أ(?![ً-ْ])");
    private static final Pattern PAT_FATHA_TAN = Pattern.compile("َ+(?=[اى]?ً)|(?<=ً)َ+");
    private static final Pattern PAT_DUP_MARK = Pattern.compile("([ً-ْ])\\1+");
    private static final Pattern PAT_LONE_TAN_WORD = Pattern.compile("([ً-ٍ])(ا|ى)?([^ء-ي]*)$");
    private static final Pattern PAT_RESTORE_TAN_TAIL = Pattern.compile("[ً-ِ]?(ا|ى)?([^ء-يً-ْ]*)$");
    private static final Pattern PAT_ALL_AR_MARKS = Pattern.compile("[ً-ْ]");
    private static final Pattern PAT_LATIN_ISLAND = Pattern.compile("(?:\\d+(?:[.,:]\\d+)*[ \\t]*)?[A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F\\u1E00-\\u1EFF][A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F\\u1E00-\\u1EFF0-9@._+\\-/'\\u2019&#%]*(?:[ \\t]*[.,:;!?]?[ \\t]+(?=[A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F\\u1E00-\\u1EFF0-9])(?:\\d+(?:[.,:]\\d+)*|[A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F\\u1E00-\\u1EFF][A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F\\u1E00-\\u1EFF0-9@._+\\-/'\\u2019&#%]*))*");
    private static final Pattern PAT_SEC_NUMS = Pattern.compile("[0-9\\u0660-\\u0669]+(?:[.,:/][0-9\\u0660-\\u0669]+)*");
    private static final Pattern PAT_PUA = Pattern.compile("[\ue000-\ue7ff]");
    private static final Pattern PAT_PLAIN_AR_WORD_3PLUS = Pattern.compile("[ء-يً-ْٰ]{3,}");
    private static final Pattern PAT_ANY_AR_MARKS = Pattern.compile("[ً-ْٰ]");
    private static final Set<String> SKIP_CP = new HashSet();
    public static final Map<String, String> FASIH_EXTRA_WORDS = new HashMap();

    static {
        SKIP_CP.add("AED");
        SKIP_CP.add("SAR");
        SKIP_CP.add("USD");
        SKIP_CP.add("ج.م");
        SKIP_CP.add("د.إ");
        SKIP_CP.add("د.ك");
        SKIP_CP.add("ر.س");
    }

    private FasihPrepHelper() {
    }

    public static String adaptDefaultDictEntry(String str, String str2) {
        if (str != null && str2 != null) {
            String strTrim = str.trim();
            if (!SKIP_CP.contains(strTrim) && !SKIP_CP.contains(strTrim.toUpperCase(Locale.ROOT))) {
                return fixSplit(str, str2);
            }
        }
        return null;
    }

    public static void addFasihExtraWordRules(Map<String, String> map, List<Map.Entry<String, String>> list) {
    }

    public static String alifFatha(String str) {
        return (str == null || str.isEmpty()) ? str : PAT_ALIF_FATHA.matcher(str).replaceAll("$1َا");
    }

    /* JADX WARN: Code duplicated, block: B:87:0x0108  */
    public static Pattern buildFlexibleRegexFasih(String str) {
        boolean z2;
        String str2;
        String strQuote;
        String strQuote2;
        if (str != null && !str.trim().isEmpty()) {
            String strReplaceAll = str.trim().replaceAll("[\\u064B-\\u065F\\u0670\\u0640]", "");
            if (strReplaceAll.isEmpty()) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            char cCharAt = strReplaceAll.charAt(0);
            if ((cCharAt >= 1536 && cCharAt <= 1791) || cCharAt == 1648 || cCharAt == 1649) {
                sb.append("(?<![\\u0621-\\u064A\\u0670\\u0671\\u064B-\\u065F\\u0640])");
                z2 = true;
            } else {
                if (Character.isLetterOrDigit(cCharAt) || cCharAt == '_') {
                    sb.append("(?<![a-zA-Z0-9_])");
                }
                z2 = false;
            }
            for (int i2 = 0; i2 < strReplaceAll.length(); i2++) {
                char cCharAt2 = strReplaceAll.charAt(i2);
                if (cCharAt2 == ' ') {
                    strQuote = "\\s+";
                } else {
                    if (cCharAt2 < 1536 || cCharAt2 > 1791) {
                        strQuote = Pattern.quote(String.valueOf(cCharAt2));
                    } else {
                        if (cCharAt2 == 1575 || cCharAt2 == 1649) {
                            strQuote2 = "[اٱ]";
                        } else if (cCharAt2 == 1571) {
                            strQuote2 = "[أا]";
                        } else if (cCharAt2 == 1573) {
                            strQuote2 = "[إا]";
                        } else if (cCharAt2 == 1570) {
                            strQuote2 = "[آ]";
                        } else if (cCharAt2 == 1607) {
                            strQuote2 = "[ه]";
                        } else if (cCharAt2 == 1577) {
                            strQuote2 = "[ة]";
                        } else if (cCharAt2 == 1610 || cCharAt2 == 1609) {
                            strQuote2 = "[يى]";
                        } else if (cCharAt2 == 1608 || cCharAt2 == 1572) {
                            strQuote2 = "[وؤ]";
                        } else {
                            strQuote2 = (cCharAt2 == 1574 || cCharAt2 == 1569) ? "[ئء]" : Pattern.quote(String.valueOf(cCharAt2));
                        }
                        sb.append(strQuote2).append("[\\u064B-\\u065F\\u0670\\u0640]*");
                        z2 = true;
                    }
                }
                sb.append(strQuote);
            }
            char cCharAt3 = strReplaceAll.charAt(strReplaceAll.length() - 1);
            try {
                if ((cCharAt3 < 1536 || cCharAt3 > 1791) && cCharAt3 != 1648 && cCharAt3 != 1649) {
                    str2 = (Character.isLetterOrDigit(cCharAt3) || cCharAt3 == '_') ? "(?![a-zA-Z0-9_])" : "(?![\\u064B-\\u065F\\u0670\\u0640]*[\\u0621-\\u064A\\u0670\\u0671])";
                    return Pattern.compile(sb.toString(), z2 ? 0 : 2);
                }
                return Pattern.compile(sb.toString(), z2 ? 0 : 2);
            } catch (Exception e2) {
            }
            sb.append(str2);
        }
        return null;
    }

    public static String cleanCombiningHamzas(String str) {
        StringBuilder sbAppend;
        if (str == null || str.isEmpty()) {
            return str;
        }
        Matcher matcher = PAT_COMB_ALIF_INIT.matcher(str);
        if (matcher.find()) {
            StringBuffer stringBuffer = new StringBuffer(str.length() + 4);
            do {
                String strGroup = matcher.group(1);
                String strGroup2 = matcher.group(2);
                char cCharAt = matcher.group(3).charAt(0);
                if (cCharAt == 1621) {
                    sbAppend = new StringBuilder().append(strGroup);
                    strGroup2 = "إِ";
                } else if (cCharAt == 1619) {
                    sbAppend = new StringBuilder().append(strGroup);
                    strGroup2 = "آ";
                } else {
                    sbAppend = new StringBuilder().append(strGroup).append("أ");
                }
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(sbAppend.append(strGroup2).toString()));
            } while (matcher.find());
            matcher.appendTail(stringBuffer);
            str = stringBuffer.toString();
        }
        return PAT_COMB_HAMZA_STRAY.matcher(str).replaceAll("");
    }

    public static String diacritizeChunk(Context context, ArabicDiacritizer arabicDiacritizer, String str) {
        if (str == null) {
            return null;
        }
        if (context != null) {
            try {
                if (!PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).getBoolean("diacritize_arabic", true)) {
                    return str;
                }
            } catch (Throwable th) {
            }
        }
        if (str.trim().length() > 2 && arabicDiacritizer != null) {
            try {
                String strTanweenPre = tanweenPre(str);
                ArrayList arrayList = new ArrayList();
                String strDiacritizeWhole = arabicDiacritizer.diacritizeWhole(stripLoneTanween(strTanweenPre, arrayList));
                if (strDiacritizeWhole != null && !strDiacritizeWhole.trim().isEmpty()) {
                    str = tanweenPost(ArabicTextNormalizer.swapTanweenFathaAlif(ArabicTextNormalizer.fixBareHamzaVowel(ArabicTextNormalizer.dedupeTanween(ArabicTextNormalizer.fixNaaPronoun(strTanweenPre, cleanCombiningHamzas(ArabicTextNormalizer.restoreHamza(strTanweenPre, ArabicDiacritizer.mergeUserDiacritics(strTanweenPre, restoreTanween(strDiacritizeWhole, arrayList)))))))));
                }
            } catch (Exception e2) {
            }
        }
        return ArabicSymbolHelper.fixPostDiacritizerNumbers(str);
    }

    public static String ensureHamzaVowels(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        if (str.indexOf(1573) >= 0) {
            str = PAT_ALIF_HAMZA_BARE.matcher(PAT_ALIF_HAMZA_KASRA_WRONG.matcher(str).replaceAll("إِ")).replaceAll("إِ");
        }
        return str.indexOf(1571) >= 0 ? PAT_INIT_ALEF_HAMZA_ABOVE_BARE.matcher(str).replaceAll("$1أَ") : str;
    }

    public static String fixSplit(String str, String str2) {
        if (str != null && str2 != null) {
            String strTrim = str.trim();
            String strTrim2 = str2.trim();
            if (strTrim.indexOf(32) < 0 && strTrim2.indexOf(32) >= 0 && PAT_PLAIN_AR_WORD_3PLUS.matcher(strTrim).matches()) {
                String[] strArrSplit = str2.split(" ");
                StringBuilder sb = new StringBuilder(strArrSplit[0]);
                for (int i2 = 1; i2 < strArrSplit.length; i2++) {
                    String str3 = strArrSplit[i2];
                    String strReplaceAll = PAT_ANY_AR_MARKS.matcher(str3).replaceAll("");
                    if (strReplaceAll.startsWith("ال") || strReplaceAll.startsWith("ٱل") || strReplaceAll.isEmpty() || ((strReplaceAll.charAt(0) >= 'A' && strReplaceAll.charAt(0) <= 'Z') || (strReplaceAll.charAt(0) >= 'a' && strReplaceAll.charAt(0) <= 'z'))) {
                        sb.append(' ').append(str3);
                    } else {
                        sb.append(str3);
                    }
                }
                return sb.toString();
            }
        }
        return str2;
    }

    public static boolean isMalformedDiacritization(String str) {
        return false;
    }

    private static String joinBySpace(String[] strArr) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < strArr.length; i2++) {
            if (i2 > 0) {
                sb.append(' ');
            }
            sb.append(strArr[i2]);
        }
        return sb.toString();
    }

    public static String markWasl(String str) {
        return (str == null || str.isEmpty()) ? str : normalizePrep(str);
    }

    public static String normalizePrep(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String strReplaceAll = PAT_QURAN_OR_STRAY_MARKS.matcher(cleanCombiningHamzas(str)).replaceAll("");
        if (strReplaceAll.indexOf(1600) >= 0) {
            strReplaceAll = strReplaceAll.replace("ـ", "");
        }
        Matcher matcher = PAT_SUN_LAM_SUKUN.matcher(strReplaceAll);
        if (matcher.find()) {
            StringBuffer stringBuffer = new StringBuffer();
            do {
                String strGroup = matcher.group(3);
                if (strGroup.indexOf(1617) < 0) {
                    strGroup = SHADDA + strGroup;
                }
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(matcher.group(1) + matcher.group(2) + strGroup));
            } while (matcher.find());
            matcher.appendTail(stringBuffer);
            strReplaceAll = stringBuffer.toString();
        }
        return ensureHamzaVowels(PAT_ORPHAN_MARKS.matcher(strReplaceAll).replaceAll(""));
    }

    public static String pausalEnding(String str) {
        if (str == null || str.isEmpty() || PausePunctuationHelper.isSuppressSukunActive()) {
            return str;
        }
        Matcher matcher = PAT_END_WORD.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        do {
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(waqfWordV1(matcher.group(1))));
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    public static String processSingleFallback(Context context, ArabicDiacritizer arabicDiacritizer, String str, boolean z2) {
        String singleCharName;
        if (str == null) {
            return null;
        }
        String strExpandInSsmlOrContext = KeyboardDiacriticHelper.expandInSsmlOrContext(UserDictEngine.prepareForPreprocessing(str));
        if (z2 && (singleCharName = ArabicTextNormalizer.getSingleCharName(strExpandInSsmlOrContext)) != null && !singleCharName.isEmpty()) {
            return markWasl(pausalEnding(alifFatha(singleCharName)));
        }
        String strNormalize = ArabicTextNormalizer.normalize(separateAbd(EmojiPipelineHelper.replaceEmojisIfEnabled(context, strExpandInSsmlOrContext)), z2);
        if (ArabicTextNormalizer.isPreDiacritizedSpelling(strNormalize)) {
            return markWasl(strNormalize);
        }
        boolean z3 = true;
        if (context != null) {
            try {
                z3 = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).getBoolean("pause_sukoon", true);
            } catch (Throwable th) {
            }
        }
        for (int i2 = 0; i2 < strNormalize.length(); i2++) {
            char cCharAt = strNormalize.charAt(i2);
            if (cCharAt >= 1536 && cCharAt <= 1791) {
                strNormalize = diacritizeChunk(context, arabicDiacritizer, strNormalize);
                break;
            }
        }
        String strTanweenPost = tanweenPost(strNormalize);
        if (z3) {
            strTanweenPost = tanweenPost(pausalEnding(strTanweenPost));
        }
        return markWasl(strTanweenPost);
    }

    public static String protectLatin(String str, String str2, List<String> list) {
        if (str == null || str.isEmpty() || "arabic".equalsIgnoreCase(str2)) {
            return str;
        }
        Matcher matcher = PAT_LATIN_ISLAND.matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            list.add(matcher.group(0));
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(String.valueOf((char) ((list.size() + 57344) - 1))));
        }
        matcher.appendTail(stringBuffer);
        String string = stringBuffer.toString();
        if (!"secondary".equalsIgnoreCase(str2)) {
            return string;
        }
        Matcher matcher2 = PAT_SEC_NUMS.matcher(string);
        StringBuffer stringBuffer2 = new StringBuffer();
        while (matcher2.find()) {
            list.add(matcher2.group(0));
            matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(String.valueOf((char) ((list.size() + 57344) - 1))));
        }
        matcher2.appendTail(stringBuffer2);
        return stringBuffer2.toString();
    }

    public static String rejectMalformedWords(String str, String str2) {
        return str2;
    }

    public static String restoreTanween(String str, List<String> list) {
        if (str == null || list == null || list.isEmpty()) {
            return str;
        }
        String[] strArrSplit = str.split(" ", -1);
        for (String str2 : list) {
            int iIndexOf = str2.indexOf(58);
            if (iIndexOf > 0) {
                int i2 = Integer.parseInt(str2.substring(0, iIndexOf));
                String strSubstring = str2.substring(iIndexOf + 1);
                if (i2 >= 0 && i2 < strArrSplit.length) {
                    String str3 = strArrSplit[i2];
                    Matcher matcher = PAT_RESTORE_TAN_TAIL.matcher(str3);
                    if (matcher.find()) {
                        strArrSplit[i2] = str3.substring(0, matcher.start()) + strSubstring + (matcher.group(1) != null ? matcher.group(1) : "") + (matcher.group(2) != null ? matcher.group(2) : "");
                    }
                }
            }
        }
        return joinBySpace(strArrSplit);
    }

    public static String separateAbd(String str) {
        return str;
    }

    public static String stripLoneTanween(String str, List<String> list) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String[] strArrSplit = str.split(" ", -1);
        for (int i2 = 0; i2 < strArrSplit.length; i2++) {
            String str2 = strArrSplit[i2];
            Matcher matcher = PAT_LONE_TAN_WORD.matcher(str2);
            if (matcher.find()) {
                Matcher matcher2 = PAT_ALL_AR_MARKS.matcher(str2);
                int i3 = 0;
                while (matcher2.find() && (i3 = i3 + 1) <= 1) {
                }
                if (i3 == 1) {
                    strArrSplit[i2] = str2.substring(0, matcher.start()) + (matcher.group(2) != null ? matcher.group(2) : "") + (matcher.group(3) != null ? matcher.group(3) : "");
                    if (list != null) {
                        list.add(i2 + ":" + matcher.group(1));
                    }
                }
            }
        }
        return joinBySpace(strArrSplit);
    }

    public static String tanweenPost(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return PAT_DUP_MARK.matcher(PAT_FATHA_TAN.matcher(PAT_TAN_AFTER_ALIF.matcher(ensureHamzaVowels(FasihTextExt.stripAlifMarks(alifFatha(cleanCombiningHamzas(str))))).replaceAll("ًا")).replaceAll("")).replaceAll("$1");
    }

    public static String tanweenPre(String str) {
        return (str == null || str.isEmpty()) ? str : PAT_TAN_AFTER_ALIF.matcher(str).replaceAll("ًا");
    }

    public static String unprotectLatin(String str, List<String> list) {
        if (str == null || list == null || list.isEmpty()) {
            return str;
        }
        Matcher matcher = PAT_PUA.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        do {
            int iCharAt = matcher.group(0).charAt(0) - 57344;
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement((iCharAt < 0 || iCharAt >= list.size()) ? "" : list.get(iCharAt)));
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static String waqfWordV1(String str) {
        if (PAT_WAQF_TAN_FATHA.matcher(str).find()) {
            return str;
        }
        if (PAT_WAQF_TA_MARBUTA.matcher(str).find()) {
            return PAT_WAQF_TA_MARBUTA.matcher(str).replaceAll("ة");
        }
        Matcher matcher = PAT_WAQF_END_MARKS.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        String strGroup = matcher.group(0);
        StringBuilder sb = new StringBuilder(strGroup.length());
        for (int i2 = 0; i2 < strGroup.length(); i2++) {
            char cCharAt = strGroup.charAt(i2);
            if (cCharAt == 1617) {
                sb.append(cCharAt);
            }
        }
        return str.substring(0, matcher.start()) + sb.toString();
    }
}
