package org.pbt.fasih;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class NumberRoutingHelper {
    public static final char SLOT_BASE = 61440;
    private static final int SLOT_COUNT = 2048;
    public static final char SLOT_END = 63487;
    private static final String TIME_SUFFIX = "(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))";
    private static final AtomicInteger NEXT_SLOT = new AtomicInteger(0);
    private static final ConcurrentHashMap<Integer, NumberSlot> SLOTS = new ConcurrentHashMap<>();
    private static final String[] DIAC_ORDINAL_HOURS = {"", "الوَاحِدَةُ", "الثَّانِيَةُ", "الثَّالِثَةُ", "الرَّابِعَةُ", "الخَامِسَةُ", "السَّادِسَةُ", "السَّابِعَةُ", "الثَّامِنَةُ", "التَّاسِعَةُ", "العَاشِرَةُ", "الحَادِيَةَ عَشْرَةَ", "الثَّانِيَةَ عَشْرَةَ"};
    private static final String[] MONTHS = {"", "يَنَايِرَ", "فِبْرَايِرَ", "مَارِسَ", "أَبْرِيلَ", "مَايُو", "يُونْيُو", "يُولْيُو", "أُغُسْطُسَ", "سِبْتَمْبَرَ", "أُكْتُوبِرَ", "نُوفَمْبِرَ", "دِيسَمْبِرَ"};
    private static final Pattern PAT_TIME_COLON = Pattern.compile("(?:(السَّاعَةُ|السَّاعَةَ|الساعة)\\s+)?(?<!\\d)(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))?(?!\\d)", 2);
    private static final Pattern PAT_TIME_SINGLE = Pattern.compile("(السَّاعَةُ|السَّاعَةَ|الساعة)\\s+(\\d{1,2})\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))?(?!\\d)", 2);
    private static final Pattern PAT_TIME_STANDALONE = Pattern.compile("(?<![\\d:])\\b(1[0-2]|0?[1-9])\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))(?![\\d:])", 2);
    private static final Pattern PAT_DATE_YMD = Pattern.compile("\\b((?:19|20|13|14)\\d{2})([/\\-.])(\\d{1,2})\\2(\\d{1,2})\\b");
    private static final Pattern PAT_DATE_DMY_SLASH = Pattern.compile("\\b(\\d{1,2})([/\\-])(\\d{1,2})\\2(\\d{2,4})\\b");
    private static final Pattern PAT_DATE_DMY_DOT = Pattern.compile("(?<!\\d\\.)\\b(\\d{1,2})\\.(\\d{1,2})\\.((?:19|20|13|14)\\d{2})\\b(?!\\.\\d)");
    private static final Pattern PAT_PROTECTED_URL_EMAIL = Pattern.compile("(?:https?://|ftp://|www\\.)[^\\s<>()\\[\\]{}\"«»]+|[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Pattern PAT_THOUSANDS_STRICT = Pattern.compile("^(?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?$");
    private static final Pattern PAT_PERCENT_SAFE = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)\\s*%");
    private static final Pattern PAT_PERMILLE_SAFE = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)\\s*‰");
    private static final Pattern PAT_PERCENT_ARABIC = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)\\s*٪");
    private static final Pattern PAT_VERSION_V = Pattern.compile("(?i)\\b[vV](\\d+(?:\\.\\d+)*)\\b");
    private static final Pattern PAT_MULTIDOT = Pattern.compile("\\b(\\d+(?:\\.\\d+){2,})\\b");
    private static final Pattern PAT_ORDINAL_AL = Pattern.compile("الـ\\s*(\\d{1,3})");
    private static final Pattern PAT_THOUSANDS_FULL = Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?)(?!\\d)(?![.,\\u060c\\u066b\\u066c]\\d)");
    private static final Pattern PAT_DECIMAL = Pattern.compile("(?<!\\d[.,،٫])(\\d+)[.,،٫](\\d+)(?![.,،٫]\\d)");
    private static final Pattern PAT_INTEGER = Pattern.compile("(?<!\\d)\\d+(?!\\d)");

    public static final class NumberSlot {
        public final boolean isArabic;
        public final String text;
        public final String voice;

        public NumberSlot(String str, String str2, boolean z2) {
            this.text = str == null ? "" : str;
            this.voice = str2;
            this.isArabic = z2;
        }
    }

    private static final class SpanRep {
        final int end;
        final String replacement;
        final int start;

        SpanRep(int i2, int i3, String str) {
            this.start = i2;
            this.end = i3;
            this.replacement = str;
        }
    }

    private NumberRoutingHelper() {
    }

    public static char allocateSlot(String str, String str2, boolean z2) {
        int andIncrement = (NEXT_SLOT.getAndIncrement() & Integer.MAX_VALUE) % SLOT_COUNT;
        SLOTS.put(Integer.valueOf(andIncrement), new NumberSlot(str, str2, z2));
        return (char) (andIncrement + 61440);
    }

    public static String applyDefaultRulesProtected(String str, List<DictionaryManager.CompiledRule> list, boolean z2) {
        if (str == null || str.isEmpty() || !z2 || list == null || list.isEmpty()) {
            return str;
        }
        int length = str.length();
        boolean[] zArr = new boolean[length];
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 57344 && cCharAt <= 63743) {
                zArr[i2] = true;
            }
        }
        ArrayList arrayList = new ArrayList();
        int size = list.size();
        for (int i3 = 0; i3 < size; i3++) {
            DictionaryManager.CompiledRule compiledRule = list.get(i3);
            if (compiledRule != null && compiledRule.pattern != null && (compiledRule.filterChar == 0 || str.indexOf(compiledRule.filterChar) != -1)) {
                boolean zHasArabicDiacritics = hasArabicDiacritics(compiledRule.original);
                try {
                    Matcher matcher = compiledRule.pattern.matcher(str);
                    while (matcher.find()) {
                        int iStart = matcher.start();
                        int iEnd = matcher.end();
                        if (iStart < iEnd && iStart >= 0 && iEnd <= length) {
                            int i4 = iStart;
                            while (true) {
                                if (i4 >= iEnd) {
                                    if (!zHasArabicDiacritics && countArabicDiacritics(str, iStart, iEnd) >= 3) {
                                        break;
                                    }
                                    for (int i5 = iStart; i5 < iEnd; i5++) {
                                        zArr[i5] = true;
                                    }
                                    arrayList.add(new SpanRep(iStart, iEnd, compiledRule.replacement));
                                    break;
                                }
                                if (zArr[i4]) {
                                    break;
                                }
                                i4++;
                            }
                        }
                    }
                } catch (Exception e2) {
                }
            }
        }
        if (arrayList.isEmpty()) {
            return str;
        }
        if (arrayList.size() > 1) {
            Collections.sort(arrayList, new Comparator<SpanRep>() { // from class: org.pbt.fasih.NumberRoutingHelper.1
                @Override // java.util.Comparator
                public int compare(SpanRep spanRep, SpanRep spanRep2) {
                    return Integer.compare(spanRep.start, spanRep2.start);
                }
            });
        }
        StringBuilder sb = new StringBuilder(length + 16);
        int i6 = 0;
        for (int i7 = 0; i7 < arrayList.size(); i7++) {
            SpanRep spanRep = (SpanRep) arrayList.get(i7);
            sb.append((CharSequence) str, i6, spanRep.start);
            sb.append(spanRep.replacement);
            i6 = spanRep.end;
        }
        sb.append((CharSequence) str, i6, length);
        return sb.toString();
    }

    private static String classifyArabicTimeSuffix(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        String lowerCase = str.toLowerCase();
        if (lowerCase.contains("ص") || lowerCase.contains("am") || lowerCase.contains("a.m")) {
            return "صَبَاحًا";
        }
        return (lowerCase.contains("م") || lowerCase.contains("pm") || lowerCase.contains("p.m")) ? "مَسَاءً" : "";
    }

    private static String cleanAmountForSecondary(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String asciiDigits = BilingualSegmenter.toAsciiDigits(str);
        boolean zMatches = PAT_THOUSANDS_STRICT.matcher(asciiDigits).matches();
        String strReplace = asciiDigits.replace((char) 1644, ',');
        return zMatches ? strReplace : strReplace.replace((char) 1643, '.').replace((char) 1548, '.').replace(',', '.');
    }

    private static int countArabicDiacritics(String str, int i2, int i3) {
        int i4 = 0;
        while (i2 < i3) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 1611 && cCharAt <= 1618) {
                i4++;
            }
            i2++;
        }
        return i4;
    }

    private static String decimalWordsArabic(String str) {
        String cardinalPreservingLeadingZeros;
        StringBuilder sb;
        StringBuilder sbAppend;
        String strSpellDigits;
        StringBuilder sbAppend2;
        String asciiDigits = BilingualSegmenter.toAsciiDigits(str);
        if (PAT_THOUSANDS_STRICT.matcher(asciiDigits).matches()) {
            String strReplace = asciiDigits.replace(",", "").replace("٬", "");
            int iIndexOf = strReplace.indexOf(46);
            if (iIndexOf < 0) {
                return LeadingZeroHelper.formatCardinalPreservingLeadingZeros(strReplace);
            }
            String strSubstring = strReplace.substring(iIndexOf + 1);
            cardinalPreservingLeadingZeros = LeadingZeroHelper.formatCardinalPreservingLeadingZeros(strReplace.substring(0, iIndexOf));
            if ("0".equals(strSubstring) || "00".equals(strSubstring)) {
                sb = new StringBuilder();
                sbAppend2 = sb.append(cardinalPreservingLeadingZeros).append(" فَاصِلَة صِفْرٌ");
            } else {
                sbAppend = new StringBuilder().append(cardinalPreservingLeadingZeros).append(" فَاصِلَة ");
                strSpellDigits = ArabicTextNormalizer.ArNorm.spellDigits(strSubstring);
                sbAppend2 = sbAppend.append(strSpellDigits);
            }
        } else {
            String[] strArrSplit = asciiDigits.split("[.,\\u060c\\u066b]", 2);
            if (strArrSplit.length != 2) {
                return LeadingZeroHelper.formatCardinalPreservingLeadingZeros(asciiDigits);
            }
            cardinalPreservingLeadingZeros = LeadingZeroHelper.formatCardinalPreservingLeadingZeros(strArrSplit[0]);
            if ("0".equals(strArrSplit[1]) || "00".equals(strArrSplit[1])) {
                sb = new StringBuilder();
                sbAppend2 = sb.append(cardinalPreservingLeadingZeros).append(" فَاصِلَة صِفْرٌ");
            } else {
                sbAppend = new StringBuilder().append(cardinalPreservingLeadingZeros).append(" فَاصِلَة ");
                strSpellDigits = ArabicTextNormalizer.ArNorm.spellDigits(strArrSplit[1]);
                sbAppend2 = sbAppend.append(strSpellDigits);
            }
        }
        return sbAppend2.toString();
    }

    public static String expandDatesArNorm(String str) {
        String strGroup;
        if (str == null) {
            return null;
        }
        Matcher matcher = PAT_DATE_YMD.matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            int i2 = Integer.parseInt(matcher.group(1));
            int i3 = Integer.parseInt(matcher.group(3));
            int i4 = Integer.parseInt(matcher.group(4));
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement((i4 < 1 || i4 > 31 || i3 < 1 || i3 > 12) ? matcher.group(0) : ArabicTextNormalizer.ArNorm.ordinalDefinite(i4, false) + " مِنْ " + MONTHS[i3] + " " + ArabicTextNormalizer.ArNorm.cardinal(i2)));
        }
        matcher.appendTail(stringBuffer);
        Matcher matcher2 = PAT_DATE_DMY_SLASH.matcher(stringBuffer.toString());
        StringBuffer stringBuffer2 = new StringBuffer();
        while (matcher2.find()) {
            int i5 = Integer.parseInt(matcher2.group(1));
            int i6 = Integer.parseInt(matcher2.group(3));
            int i7 = Integer.parseInt(matcher2.group(4));
            if (i5 < 1 || i5 > 31 || i6 < 1 || i6 > 12) {
                strGroup = matcher2.group(0);
            } else {
                if (i7 < 100) {
                    i7 += i7 < 50 ? 2000 : 1900;
                }
                strGroup = ArabicTextNormalizer.ArNorm.ordinalDefinite(i5, false) + " مِنْ " + MONTHS[i6] + " " + ArabicTextNormalizer.ArNorm.cardinal(i7);
            }
            matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(strGroup));
        }
        matcher2.appendTail(stringBuffer2);
        Matcher matcher3 = PAT_DATE_DMY_DOT.matcher(stringBuffer2.toString());
        StringBuffer stringBuffer3 = new StringBuffer();
        while (matcher3.find()) {
            int i8 = Integer.parseInt(matcher3.group(1));
            int i9 = Integer.parseInt(matcher3.group(2));
            matcher3.appendReplacement(stringBuffer3, Matcher.quoteReplacement((i8 < 1 || i8 > 31 || i9 < 1 || i9 > 12) ? matcher3.group(0) : ArabicTextNormalizer.ArNorm.ordinalDefinite(i8, false) + " مِنْ " + MONTHS[i9] + " " + ArabicTextNormalizer.ArNorm.cardinal(Integer.parseInt(matcher3.group(3)))));
        }
        matcher3.appendTail(stringBuffer3);
        return stringBuffer3.toString();
    }

    /* JADX WARN: Code duplicated, block: B:45:0x00a0 A[PHI: r1
      0x00a0: PHI (r1v34 int) = (r1v29 int), (r1v29 int), (r1v33 int), (r1v29 int) binds: [B:41:0x008f, B:43:0x009b, B:38:0x0088, B:34:0x007c] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:88:0x0160  */
    /* JADX WARN: Code duplicated, block: B:91:0x0177  */
    /* JADX WARN: Code duplicated, block: B:92:0x0179  */
    public static String expandTimesArNorm(String str) {
        String strGroup;
        String strValueOf;
        String str2;
        String strGroup2;
        if (str == null) {
            return null;
        }
        Matcher matcher = PAT_TIME_COLON.matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (true) {
            String str3 = "مَسَاءً";
            if (!matcher.find()) {
                break;
            }
            int i2 = Integer.parseInt(matcher.group(2));
            int i3 = Integer.parseInt(matcher.group(3));
            int i4 = matcher.group(4) != null ? Integer.parseInt(matcher.group(4)) : -1;
            if (i2 < 0 || i2 > 23 || i3 < 0 || i3 > 59 || (i4 >= 0 && i4 > 59)) {
                strGroup2 = matcher.group(0);
            } else {
                String str4 = matcher.group(1) == null ? "" : "السَّاعَةُ ";
                String strClassifyArabicTimeSuffix = classifyArabicTimeSuffix(matcher.group(5));
                if (i2 == 0) {
                    str3 = strClassifyArabicTimeSuffix.isEmpty() ? "مُنْتَصَفِ اللَّيْلِ" : strClassifyArabicTimeSuffix;
                    i2 = 12;
                } else if (i2 == 12) {
                    if (strClassifyArabicTimeSuffix.isEmpty()) {
                        str3 = "ظُهْرًا";
                    } else {
                        str3 = strClassifyArabicTimeSuffix;
                    }
                } else if (i2 > 12) {
                    i2 -= 12;
                    if (!strClassifyArabicTimeSuffix.isEmpty()) {
                        str3 = strClassifyArabicTimeSuffix;
                    }
                } else if (strClassifyArabicTimeSuffix.isEmpty() && matcher.group(2).startsWith("0")) {
                    str3 = "صَبَاحًا";
                } else {
                    str3 = strClassifyArabicTimeSuffix;
                }
                String strValueOf2 = (i2 < 1 || i2 > 12) ? String.valueOf(i2) : DIAC_ORDINAL_HOURS[i2];
                String diacMinute = ArabicTextNormalizer.ArNorm.getDiacMinute(i3);
                StringBuilder sb = new StringBuilder();
                sb.append(str4).append(strValueOf2);
                if (!diacMinute.isEmpty()) {
                    sb.append(' ').append(diacMinute);
                }
                if (i4 > 0) {
                    sb.append(" وَ").append(ArabicTextNormalizer.ArNorm.cardinal(i4)).append(" ثَانِيَةً");
                }
                if (!str3.isEmpty()) {
                    sb.append(' ').append(str3);
                }
                strGroup2 = sb.toString();
            }
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(strGroup2));
        }
        matcher.appendTail(stringBuffer);
        Matcher matcher2 = PAT_TIME_SINGLE.matcher(stringBuffer.toString());
        StringBuffer stringBuffer2 = new StringBuffer();
        while (matcher2.find()) {
            int i5 = Integer.parseInt(matcher2.group(2));
            if (i5 < 1 || i5 > 24) {
                strGroup = matcher2.group(0);
            } else {
                String strClassifyArabicTimeSuffix2 = classifyArabicTimeSuffix(matcher2.group(3));
                if (i5 != 24 && i5 != 0) {
                    if (i5 == 12) {
                        if (strClassifyArabicTimeSuffix2.isEmpty()) {
                            strClassifyArabicTimeSuffix2 = "ظُهْرًا";
                        }
                    } else if (i5 > 12) {
                        i5 -= 12;
                        if (strClassifyArabicTimeSuffix2.isEmpty()) {
                            strClassifyArabicTimeSuffix2 = "مَسَاءً";
                        }
                    }
                    if (i5 >= 1 || i5 > 12) {
                        strValueOf = String.valueOf(i5);
                    } else {
                        strValueOf = DIAC_ORDINAL_HOURS[i5];
                    }
                    StringBuilder sbAppend = new StringBuilder().append("السَّاعَةُ ").append(strValueOf);
                    if (strClassifyArabicTimeSuffix2.isEmpty()) {
                        str2 = "";
                    } else {
                        str2 = " " + strClassifyArabicTimeSuffix2;
                    }
                    strGroup = sbAppend.append(str2).toString();
                } else if (strClassifyArabicTimeSuffix2.isEmpty()) {
                    strClassifyArabicTimeSuffix2 = "مُنْتَصَفِ اللَّيْلِ";
                }
                i5 = 12;
                if (i5 >= 1) {
                    strValueOf = String.valueOf(i5);
                } else {
                    strValueOf = String.valueOf(i5);
                }
                StringBuilder sbAppend2 = new StringBuilder().append("السَّاعَةُ ").append(strValueOf);
                if (strClassifyArabicTimeSuffix2.isEmpty()) {
                    str2 = "";
                } else {
                    str2 = " " + strClassifyArabicTimeSuffix2;
                }
                strGroup = sbAppend2.append(str2).toString();
            }
            matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(strGroup));
        }
        matcher2.appendTail(stringBuffer2);
        Matcher matcher3 = PAT_TIME_STANDALONE.matcher(stringBuffer2.toString());
        StringBuffer stringBuffer3 = new StringBuffer();
        while (matcher3.find()) {
            int i6 = Integer.parseInt(matcher3.group(1));
            String strClassifyArabicTimeSuffix3 = classifyArabicTimeSuffix(matcher3.group(2));
            matcher3.appendReplacement(stringBuffer3, Matcher.quoteReplacement(((i6 < 1 || i6 > 12) ? String.valueOf(i6) : DIAC_ORDINAL_HOURS[i6]) + (strClassifyArabicTimeSuffix3.isEmpty() ? "" : " " + strClassifyArabicTimeSuffix3)));
        }
        matcher3.appendTail(stringBuffer3);
        return stringBuffer3.toString();
    }

    public static NumberSlot getSlot(char c2) {
        if (c2 < 61440 || c2 > 63487) {
            return null;
        }
        return SLOTS.get(Integer.valueOf(c2 - SLOT_BASE));
    }

    public static boolean hasAnySlot(String str) {
        if (str != null && !str.isEmpty()) {
            for (int i2 = 0; i2 < str.length(); i2++) {
                if (isSlotChar(str.charAt(i2))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasArabicDiacritics(String str) {
        if (str == null) {
            return false;
        }
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if ((cCharAt >= 1611 && cCharAt <= 1618) || cCharAt == 1648) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAllZeros(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (str.charAt(i2) != '0') {
                return false;
            }
        }
        return true;
    }

    private static boolean isArabicTimeSuffixText(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        return str.contains("ص") || str.contains("م") || str.contains("صباح") || str.contains("مساء");
    }

    public static boolean isSlotChar(char c2) {
        return c2 >= 61440 && c2 <= 63487 && getSlot(c2) != null;
    }

    private static boolean isSpanFree(boolean[] zArr, int i2, int i3) {
        if (i2 < 0 || i3 > zArr.length || i2 >= i3) {
            return false;
        }
        while (i2 < i3) {
            if (zArr[i2]) {
                return false;
            }
            i2++;
        }
        return true;
    }

    private static void markUsed(boolean[] zArr, int i2, int i3) {
        while (i2 < i3) {
            zArr[i2] = true;
            i2++;
        }
    }

    private static String processArabicPiece(RHVoiceService rHVoiceService, String str, boolean z2, boolean z3) {
        if (str == null || str.trim().isEmpty()) {
            return str;
        }
        if (z2 && rHVoiceService != null) {
            str = rHVoiceService.diacritizeArabicChunk(str);
        }
        String strTanweenPost = FasihPrepHelper.tanweenPost(str);
        if (z3 && !PausePunctuationHelper.isSuppressSukunActive()) {
            strTanweenPost = FasihPrepHelper.tanweenPost(FasihPrepHelper.pausalEnding(strTanweenPost));
        }
        return FasihPrepHelper.markWasl(strTanweenPost);
    }

    public static String resolveAllSlots(String str) {
        if (!hasAnySlot(str)) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str.length() + 16);
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt < 61440 || cCharAt > 63487) {
                sb.append(cCharAt);
            } else {
                NumberSlot slot = getSlot(cCharAt);
                if (slot != null) {
                    sb.append(slot.text);
                }
            }
        }
        return sb.toString();
    }

    /* JADX WARN: Code duplicated, block: B:69:0x0123  */
    public static String routeNumbers(RHVoiceService rHVoiceService, String str, String str2, boolean z2, boolean z3, boolean z4) {
        String str3;
        String str4;
        String str5;
        String str6;
        CharSequence charSequence;
        String strReplace;
        StringBuilder sb;
        String str7;
        String string;
        String strGroup;
        int i2;
        String str8;
        String str9;
        int i3;
        StringBuilder sbAppend;
        if (str == null || str.isEmpty() || str2 == null || str2.isEmpty() || "context_auto".equalsIgnoreCase(str2)) {
            return str;
        }
        if (!BilingualHelper.hasDigit(str)) {
            return str;
        }
        boolean zHasArabic = BilingualHelper.hasArabic(str);
        boolean zHasLatin = BilingualHelper.hasLatin(str);
        if (!z2 && !zHasArabic && zHasLatin) {
            return str;
        }
        int length = str.length();
        boolean[] zArr = new boolean[length];
        int i4 = 0;
        while (i4 < length) {
            char cCharAt = str.charAt(i4);
            if (cCharAt < 57344 || cCharAt > 63743) {
                int iFindEmojiRunEnd = EmojiPipelineHelper.findEmojiRunEnd(str, i4);
                if (iFindEmojiRunEnd > i4) {
                    markUsed(zArr, i4, iFindEmojiRunEnd);
                    i4 = iFindEmojiRunEnd;
                }
            } else {
                zArr[i4] = true;
            }
            i4++;
        }
        Matcher matcher = PAT_PROTECTED_URL_EMAIL.matcher(str);
        while (matcher.find()) {
            markUsed(zArr, matcher.start(), matcher.end());
        }
        String asciiDigits = BilingualSegmenter.toAsciiDigits(str);
        ArrayList arrayList = new ArrayList();
        Matcher matcher2 = PAT_TIME_COLON.matcher(asciiDigits);
        while (true) {
            str3 = " وَ";
            str4 = "السَّاعَةُ ";
            if (!matcher2.find()) {
                break;
            }
            if (isSpanFree(zArr, matcher2.start(), matcher2.end())) {
                int i5 = Integer.parseInt(matcher2.group(2));
                int i6 = Integer.parseInt(matcher2.group(3));
                int i7 = matcher2.group(4) != null ? Integer.parseInt(matcher2.group(4)) : -1;
                if (i5 >= 0 && i5 <= 23 && i6 >= 0 && i6 <= 59 && (i7 < 0 || i7 <= 59)) {
                    String strGroup2 = matcher2.group(1);
                    String strGroup3 = matcher2.group(5);
                    String strClassifyArabicTimeSuffix = classifyArabicTimeSuffix(strGroup3);
                    if (i5 != 0) {
                        str9 = "";
                        if (i5 == 12) {
                            if (strClassifyArabicTimeSuffix.isEmpty() && z2) {
                                strClassifyArabicTimeSuffix = "ظُهْرًا";
                            } else {
                                i3 = i5;
                                i5 = i3;
                            }
                        } else if (i5 > 12) {
                            int i8 = i5 - 12;
                            if (strClassifyArabicTimeSuffix.isEmpty() && z2) {
                                i5 = i8;
                                strClassifyArabicTimeSuffix = "مَسَاءً";
                            } else {
                                i5 = i8;
                            }
                        } else {
                            if (strClassifyArabicTimeSuffix.isEmpty() && z2) {
                                i3 = i5;
                                if (matcher2.group(2).startsWith("0")) {
                                    strClassifyArabicTimeSuffix = "صَبَاحًا";
                                    i5 = i3;
                                }
                            } else {
                                i3 = i5;
                            }
                            i5 = i3;
                        }
                    } else if (strClassifyArabicTimeSuffix.isEmpty() && z2) {
                        str9 = "";
                        strClassifyArabicTimeSuffix = "مُنْتَصَفِ اللَّيْلِ";
                        i5 = 12;
                    } else {
                        str9 = "";
                        i5 = 12;
                    }
                    StringBuilder sb2 = new StringBuilder();
                    if (strGroup2 != null) {
                        sb2.append("السَّاعَةُ ");
                    }
                    if (z2) {
                        String strValueOf = (i5 < 1 || i5 > 12) ? String.valueOf(i5) : DIAC_ORDINAL_HOURS[i5];
                        String diacMinute = ArabicTextNormalizer.ArNorm.getDiacMinute(i6);
                        StringBuilder sb3 = new StringBuilder(strValueOf);
                        if (!diacMinute.isEmpty()) {
                            sb3.append(' ').append(diacMinute);
                        }
                        if (i7 > 0) {
                            sb3.append(" وَ").append(ArabicTextNormalizer.ArNorm.cardinal(i7)).append(" ثَانِيَةً");
                        }
                        sb2.append(allocateSlot(processArabicPiece(rHVoiceService, sb3.toString(), z3, z4 && (strClassifyArabicTimeSuffix.isEmpty() && matcher2.end() == length)), str2, true));
                        if (!strClassifyArabicTimeSuffix.isEmpty()) {
                            sbAppend = sb2.append(' ');
                            sbAppend.append(strClassifyArabicTimeSuffix);
                        }
                    } else {
                        sb2.append(allocateSlot(matcher2.group(2) + ":" + matcher2.group(3) + (matcher2.group(4) != null ? ":" + matcher2.group(4) : str9), str2, false));
                        if (strGroup3 != null && !strGroup3.isEmpty()) {
                            if (!isArabicTimeSuffixText(strGroup3) || strClassifyArabicTimeSuffix.isEmpty()) {
                                sb2.append(' ').append(strGroup3);
                            } else {
                                sbAppend = sb2.append(' ');
                                sbAppend.append(strClassifyArabicTimeSuffix);
                            }
                        }
                    }
                    markUsed(zArr, matcher2.start(), matcher2.end());
                    arrayList.add(new SpanRep(matcher2.start(), matcher2.end(), sb2.toString()));
                    asciiDigits = asciiDigits;
                }
            }
        }
        CharSequence charSequence2 = "";
        Matcher matcher3 = PAT_TIME_SINGLE.matcher(asciiDigits);
        while (matcher3.find()) {
            if (isSpanFree(zArr, matcher3.start(), matcher3.end()) && (i2 = Integer.parseInt(matcher3.group(2))) >= 1 && i2 <= 24) {
                String strGroup4 = matcher3.group(3);
                String strClassifyArabicTimeSuffix2 = classifyArabicTimeSuffix(strGroup4);
                if (i2 == 24 || i2 == 0) {
                    if (strClassifyArabicTimeSuffix2.isEmpty() && z2) {
                        strClassifyArabicTimeSuffix2 = "مُنْتَصَفِ اللَّيْلِ";
                    }
                    i2 = 12;
                } else if (i2 == 12) {
                    if (strClassifyArabicTimeSuffix2.isEmpty() && z2) {
                        i2 = 12;
                        strClassifyArabicTimeSuffix2 = "ظُهْرًا";
                    } else {
                        i2 = 12;
                    }
                } else if (i2 > 12) {
                    i2 -= 12;
                    if (strClassifyArabicTimeSuffix2.isEmpty() && z2) {
                        strClassifyArabicTimeSuffix2 = "مَسَاءً";
                    }
                }
                StringBuilder sb4 = new StringBuilder(str4);
                if (z2) {
                    sb4.append(allocateSlot(processArabicPiece(rHVoiceService, (i2 < 1 || i2 > 12) ? String.valueOf(i2) : DIAC_ORDINAL_HOURS[i2], z3, false), str2, true));
                    if (!strClassifyArabicTimeSuffix2.isEmpty()) {
                        sb4.append(' ').append(strClassifyArabicTimeSuffix2);
                    }
                    str8 = str4;
                } else {
                    str8 = str4;
                    sb4.append(allocateSlot(matcher3.group(2), str2, false));
                    if (strGroup4 != null && !strGroup4.isEmpty()) {
                        if (!isArabicTimeSuffixText(strGroup4) || strClassifyArabicTimeSuffix2.isEmpty()) {
                            sb4.append(' ').append(strGroup4);
                        } else {
                            sb4.append(' ').append(strClassifyArabicTimeSuffix2);
                        }
                    }
                }
                markUsed(zArr, matcher3.start(), matcher3.end());
                arrayList.add(new SpanRep(matcher3.start(), matcher3.end(), sb4.toString()));
                str4 = str8;
            }
        }
        Matcher matcher4 = PAT_TIME_STANDALONE.matcher(asciiDigits);
        while (matcher4.find()) {
            if (isSpanFree(zArr, matcher4.start(), matcher4.end())) {
                int i9 = Integer.parseInt(matcher4.group(1));
                String strGroup5 = matcher4.group(2);
                String strClassifyArabicTimeSuffix3 = classifyArabicTimeSuffix(strGroup5);
                StringBuilder sb5 = new StringBuilder();
                if (z2) {
                    sb5.append(allocateSlot(processArabicPiece(rHVoiceService, (i9 < 1 || i9 > 12) ? String.valueOf(i9) : DIAC_ORDINAL_HOURS[i9], z3, false), str2, true));
                    if (!strClassifyArabicTimeSuffix3.isEmpty()) {
                        sb5.append(' ').append(strClassifyArabicTimeSuffix3);
                    }
                } else {
                    sb5.append(allocateSlot(matcher4.group(1), str2, false));
                    if (strGroup5 != null && !strGroup5.isEmpty()) {
                        if (!isArabicTimeSuffixText(strGroup5) || strClassifyArabicTimeSuffix3.isEmpty()) {
                            sb5.append(' ').append(strGroup5);
                        } else {
                            sb5.append(' ').append(strClassifyArabicTimeSuffix3);
                        }
                    }
                }
                markUsed(zArr, matcher4.start(), matcher4.end());
                arrayList.add(new SpanRep(matcher4.start(), matcher4.end(), sb5.toString()));
            }
        }
        Matcher matcher5 = PAT_DATE_YMD.matcher(asciiDigits);
        while (true) {
            str5 = ". ";
            if (!matcher5.find()) {
                break;
            }
            if (isSpanFree(zArr, matcher5.start(), matcher5.end())) {
                int i10 = Integer.parseInt(matcher5.group(1));
                int i11 = Integer.parseInt(matcher5.group(3));
                int i12 = Integer.parseInt(matcher5.group(4));
                String str10 = str3;
                if (i12 >= 1) {
                    String str11 = asciiDigits;
                    if (i12 <= 31 && i11 >= 1 && i11 <= 12) {
                        String strProcessArabicPiece = z2 ? processArabicPiece(rHVoiceService, ArabicTextNormalizer.ArNorm.ordinalDefinite(i12, false) + " مِنْ " + MONTHS[i11] + " " + ArabicTextNormalizer.ArNorm.cardinal(i10), z3, z4 && matcher5.end() == length) : ".".equals(matcher5.group(2)) ? matcher5.group(1) + ". " + matcher5.group(3) + ". " + matcher5.group(4) : matcher5.group(0);
                        markUsed(zArr, matcher5.start(), matcher5.end());
                        arrayList.add(new SpanRep(matcher5.start(), matcher5.end(), String.valueOf(allocateSlot(strProcessArabicPiece, str2, z2))));
                    }
                    str3 = str10;
                    asciiDigits = str11;
                } else {
                    str3 = str10;
                }
            }
        }
        String str12 = asciiDigits;
        String str13 = str3;
        Matcher matcher6 = PAT_DATE_DMY_SLASH.matcher(str12);
        while (matcher6.find()) {
            if (isSpanFree(zArr, matcher6.start(), matcher6.end())) {
                int i13 = Integer.parseInt(matcher6.group(1));
                int i14 = Integer.parseInt(matcher6.group(3));
                int i15 = Integer.parseInt(matcher6.group(4));
                if (i13 >= 1) {
                    String str14 = str5;
                    if (i13 <= 31 && i14 >= 1 && i14 <= 12) {
                        if (z2) {
                            if (i15 < 100) {
                                i15 += i15 < 50 ? 2000 : 1900;
                            }
                            strGroup = processArabicPiece(rHVoiceService, ArabicTextNormalizer.ArNorm.ordinalDefinite(i13, false) + " مِنْ " + MONTHS[i14] + " " + ArabicTextNormalizer.ArNorm.cardinal(i15), z3, z4 && matcher6.end() == length);
                        } else {
                            strGroup = matcher6.group(0);
                        }
                        markUsed(zArr, matcher6.start(), matcher6.end());
                        arrayList.add(new SpanRep(matcher6.start(), matcher6.end(), String.valueOf(allocateSlot(strGroup, str2, z2))));
                    }
                    str5 = str14;
                }
            }
        }
        String str15 = str5;
        Matcher matcher7 = PAT_DATE_DMY_DOT.matcher(str12);
        while (matcher7.find()) {
            if (isSpanFree(zArr, matcher7.start(), matcher7.end())) {
                int i16 = Integer.parseInt(matcher7.group(1));
                int i17 = Integer.parseInt(matcher7.group(2));
                int i18 = Integer.parseInt(matcher7.group(3));
                if (i16 >= 1 && i16 <= 31 && i17 >= 1 && i17 <= 12) {
                    if (z2) {
                        sb = new StringBuilder();
                        string = processArabicPiece(rHVoiceService, sb.append(ArabicTextNormalizer.ArNorm.ordinalDefinite(i16, false)).append(" مِنْ ").append(MONTHS[i17]).append(" ").append(ArabicTextNormalizer.ArNorm.cardinal(i18)).toString(), z3, z4 && matcher7.end() == length);
                        str7 = str15;
                    } else {
                        sb = new StringBuilder();
                        str7 = str15;
                        string = sb.append(matcher7.group(1)).append(str7).append(matcher7.group(2)).append(str7).append(matcher7.group(3)).toString();
                    }
                    markUsed(zArr, matcher7.start(), matcher7.end());
                    arrayList.add(new SpanRep(matcher7.start(), matcher7.end(), String.valueOf(allocateSlot(string, str2, z2))));
                    str15 = str7;
                }
            }
        }
        List<ArabicCurrencyHelper.CurrencyMatch> listFindCurrencyMatches = ArabicCurrencyHelper.findCurrencyMatches(str12);
        int i19 = 0;
        while (i19 < listFindCurrencyMatches.size()) {
            ArabicCurrencyHelper.CurrencyMatch currencyMatch = listFindCurrencyMatches.get(i19);
            if (isSpanFree(zArr, currencyMatch.start, currencyMatch.end)) {
                StringBuilder sb6 = new StringBuilder();
                if (z2) {
                    if (PAT_THOUSANDS_STRICT.matcher(currencyMatch.amountRaw).matches()) {
                        charSequence = charSequence2;
                        strReplace = currencyMatch.amountRaw.replace(",", charSequence).replace("٬", charSequence);
                    } else {
                        charSequence = charSequence2;
                        strReplace = currencyMatch.amountRaw.replace(',', '.').replace((char) 1548, '.').replace((char) 1643, '.');
                    }
                    int iIndexOf = strReplace.indexOf(46);
                    if (iIndexOf < 0) {
                        sb6.append(allocateSlot(processArabicPiece(rHVoiceService, ArabicTextNormalizer.ArNorm.cardinal(strReplace), z3, false), str2, true));
                        sb6.append(' ').append(currencyMatch.unitArabic);
                    } else {
                        String strSubstring = strReplace.substring(0, iIndexOf);
                        String strSubstring2 = strReplace.substring(iIndexOf + 1);
                        sb6.append(allocateSlot(processArabicPiece(rHVoiceService, ArabicTextNormalizer.ArNorm.cardinal(strSubstring), z3, false), str2, true));
                        sb6.append(' ').append(currencyMatch.unitArabic);
                        if (!strSubstring2.isEmpty() && !isAllZeros(strSubstring2)) {
                            String strCardinal = ArabicTextNormalizer.ArNorm.cardinal((strSubstring2 + "00").substring(0, 2));
                            str6 = str13;
                            sb6.append(str6);
                            sb6.append(allocateSlot(processArabicPiece(rHVoiceService, strCardinal, z3, false), str2, true));
                        }
                    }
                    str6 = str13;
                } else {
                    str6 = str13;
                    charSequence = charSequence2;
                    sb6.append(allocateSlot(cleanAmountForSecondary(currencyMatch.amountRaw), str2, false));
                    sb6.append(' ').append(currencyMatch.unitArabic);
                }
                markUsed(zArr, currencyMatch.start, currencyMatch.end);
                arrayList.add(new SpanRep(currencyMatch.start, currencyMatch.end, sb6.toString()));
            } else {
                str6 = str13;
                charSequence = charSequence2;
            }
            i19++;
            str13 = str6;
            charSequence2 = charSequence;
        }
        Matcher matcher8 = PAT_PERCENT_SAFE.matcher(str12);
        while (matcher8.find()) {
            if (isSpanFree(zArr, matcher8.start(), matcher8.end())) {
                String strGroup6 = matcher8.group(1);
                String strProcessArabicPiece2 = z2 ? processArabicPiece(rHVoiceService, decimalWordsArabic(strGroup6), z3, false) : cleanAmountForSecondary(strGroup6);
                markUsed(zArr, matcher8.start(), matcher8.end());
                arrayList.add(new SpanRep(matcher8.start(), matcher8.end(), allocateSlot(strProcessArabicPiece2, str2, z2) + " بِالْمِئَةِ"));
            }
        }
        Matcher matcher9 = PAT_PERCENT_ARABIC.matcher(str12);
        while (matcher9.find()) {
            if (isSpanFree(zArr, matcher9.start(), matcher9.end())) {
                String strGroup7 = matcher9.group(1);
                String strProcessArabicPiece3 = z2 ? processArabicPiece(rHVoiceService, decimalWordsArabic(strGroup7), z3, false) : cleanAmountForSecondary(strGroup7);
                markUsed(zArr, matcher9.start(), matcher9.end());
                arrayList.add(new SpanRep(matcher9.start(), matcher9.end(), allocateSlot(strProcessArabicPiece3, str2, z2) + " بِالْمِئَةِ"));
            }
        }
        Matcher matcher10 = PAT_PERMILLE_SAFE.matcher(str12);
        while (matcher10.find()) {
            if (isSpanFree(zArr, matcher10.start(), matcher10.end())) {
                String strGroup8 = matcher10.group(1);
                String strProcessArabicPiece4 = z2 ? processArabicPiece(rHVoiceService, decimalWordsArabic(strGroup8), z3, false) : cleanAmountForSecondary(strGroup8);
                markUsed(zArr, matcher10.start(), matcher10.end());
                arrayList.add(new SpanRep(matcher10.start(), matcher10.end(), allocateSlot(strProcessArabicPiece4, str2, z2) + " بِالْأَلْفِ"));
            }
        }
        if (z2) {
            Matcher matcher11 = PAT_MULTIDOT.matcher(str12);
            while (matcher11.find()) {
                if (isSpanFree(zArr, matcher11.start(), matcher11.end())) {
                    String[] strArrSplit = matcher11.group(1).split("\\.");
                    StringBuilder sb7 = new StringBuilder();
                    for (int i20 = 0; i20 < strArrSplit.length; i20++) {
                        if (i20 > 0) {
                            sb7.append(" نُقْطَةٌ ");
                        }
                        sb7.append(LeadingZeroHelper.formatCardinalPreservingLeadingZeros(strArrSplit[i20]));
                    }
                    String strProcessArabicPiece5 = processArabicPiece(rHVoiceService, sb7.toString(), z3, z4 && matcher11.end() == length);
                    markUsed(zArr, matcher11.start(), matcher11.end());
                    arrayList.add(new SpanRep(matcher11.start(), matcher11.end(), String.valueOf(allocateSlot(strProcessArabicPiece5, str2, true))));
                }
            }
            Matcher matcher12 = PAT_ORDINAL_AL.matcher(str12);
            while (matcher12.find()) {
                if (isSpanFree(zArr, matcher12.start(), matcher12.end())) {
                    String strProcessArabicPiece6 = processArabicPiece(rHVoiceService, ArabicTextNormalizer.ArNorm.ordinalDefinite(Integer.parseInt(matcher12.group(1)), false), z3, z4 && matcher12.end() == length);
                    markUsed(zArr, matcher12.start(), matcher12.end());
                    arrayList.add(new SpanRep(matcher12.start(), matcher12.end(), String.valueOf(allocateSlot(strProcessArabicPiece6, str2, true))));
                }
            }
            Matcher matcher13 = PAT_THOUSANDS_FULL.matcher(str12);
            while (matcher13.find()) {
                if (isSpanFree(zArr, matcher13.start(), matcher13.end())) {
                    String strProcessArabicPiece7 = processArabicPiece(rHVoiceService, decimalWordsArabic(matcher13.group(1)), z3, z4 && matcher13.end() == length);
                    markUsed(zArr, matcher13.start(), matcher13.end());
                    arrayList.add(new SpanRep(matcher13.start(), matcher13.end(), String.valueOf(allocateSlot(strProcessArabicPiece7, str2, true))));
                }
            }
            Matcher matcher14 = PAT_DECIMAL.matcher(str12);
            while (matcher14.find()) {
                if (isSpanFree(zArr, matcher14.start(), matcher14.end())) {
                    String strProcessArabicPiece8 = processArabicPiece(rHVoiceService, decimalWordsArabic(matcher14.group(0)), z3, z4 && matcher14.end() == length);
                    markUsed(zArr, matcher14.start(), matcher14.end());
                    arrayList.add(new SpanRep(matcher14.start(), matcher14.end(), String.valueOf(allocateSlot(strProcessArabicPiece8, str2, true))));
                }
            }
            Matcher matcher15 = PAT_INTEGER.matcher(str12);
            while (matcher15.find()) {
                if (isSpanFree(zArr, matcher15.start(), matcher15.end())) {
                    String strProcessArabicPiece9 = processArabicPiece(rHVoiceService, LeadingZeroHelper.formatCardinalPreservingLeadingZeros(matcher15.group(0)), z3, z4 && matcher15.end() == length);
                    markUsed(zArr, matcher15.start(), matcher15.end());
                    arrayList.add(new SpanRep(matcher15.start(), matcher15.end(), String.valueOf(allocateSlot(strProcessArabicPiece9, str2, true))));
                }
            }
        } else {
            Matcher matcher16 = PAT_THOUSANDS_FULL.matcher(str12);
            while (matcher16.find()) {
                if (isSpanFree(zArr, matcher16.start(), matcher16.end())) {
                    markUsed(zArr, matcher16.start(), matcher16.end());
                    arrayList.add(new SpanRep(matcher16.start(), matcher16.end(), String.valueOf(allocateSlot(cleanAmountForSecondary(matcher16.group(1)), str2, false))));
                }
            }
            Matcher matcher17 = PAT_MULTIDOT.matcher(str12);
            while (matcher17.find()) {
                if (isSpanFree(zArr, matcher17.start(), matcher17.end())) {
                    markUsed(zArr, matcher17.start(), matcher17.end());
                    arrayList.add(new SpanRep(matcher17.start(), matcher17.end(), String.valueOf(allocateSlot(matcher17.group(1), str2, false))));
                }
            }
            Matcher matcher18 = PAT_DECIMAL.matcher(str12);
            while (matcher18.find()) {
                if (isSpanFree(zArr, matcher18.start(), matcher18.end())) {
                    markUsed(zArr, matcher18.start(), matcher18.end());
                    arrayList.add(new SpanRep(matcher18.start(), matcher18.end(), String.valueOf(allocateSlot(cleanAmountForSecondary(matcher18.group(0)), str2, false))));
                }
            }
        }
        if (arrayList.isEmpty()) {
            return str;
        }
        Collections.sort(arrayList, new Comparator<SpanRep>() { // from class: org.pbt.fasih.NumberRoutingHelper.2
            @Override // java.util.Comparator
            public int compare(SpanRep spanRep, SpanRep spanRep2) {
                return Integer.compare(spanRep.start, spanRep2.start);
            }
        });
        StringBuilder sb8 = new StringBuilder(length + 32);
        int i21 = 0;
        for (int i22 = 0; i22 < arrayList.size(); i22++) {
            SpanRep spanRep = (SpanRep) arrayList.get(i22);
            sb8.append((CharSequence) str, i21, spanRep.start);
            sb8.append(spanRep.replacement);
            i21 = spanRep.end;
        }
        sb8.append((CharSequence) str, i21, length);
        return sb8.toString();
    }
}
