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
public final class UserDictEngine {
    private static final String AR_DIACRITICS_CLASS = "[\\u064B-\\u065F\\u0670]";
    private static final String AR_FOLLOWING = "[\\u0621-\\u064A\\u0670\\u0671]";
    private static final String AR_PRECEDING = "[\\u0621-\\u064A\\u0670\\u0671\\u064B-\\u065F\\u0640]";
    private static final String AR_STRIP_CLASS = "[\\u064B-\\u065F\\u0670\\u0640]";
    public static final char PLACEHOLDER_BASE = 59392;
    public static final char PLACEHOLDER_END = 61439;
    private static final int SLOT_COUNT = 2048;
    private static final AtomicInteger NEXT_SLOT = new AtomicInteger(0);
    private static final ConcurrentHashMap<Integer, ProtectedReplacement> SLOTS = new ConcurrentHashMap<>();
    private static final Pattern PAT_HAS_AR_DIAC = Pattern.compile("[\\u064B-\\u0652\\u0670]");
    private static final Pattern PAT_USER_PUA = Pattern.compile("[\ue800-\uefff]");

    public static final class ProtectedReplacement {
        public final boolean hasArabicDiacritics;
        public final boolean hasArabicLetters;
        public final boolean hasDigits;
        public final boolean hasLatin;
        public final boolean isPureSymbolOrEmoji;
        public final String replacement;

        public ProtectedReplacement(String str) {
            this.replacement = str == null ? "" : str;
            boolean z2 = false;
            boolean z3 = false;
            boolean z4 = false;
            boolean z5 = false;
            boolean z6 = false;
            for (int i2 = 0; i2 < this.replacement.length(); i2++) {
                char cCharAt = this.replacement.charAt(i2);
                if ((cCharAt >= 1611 && cCharAt <= 1618) || cCharAt == 1648) {
                    z3 = true;
                } else if ((cCharAt >= 1569 && cCharAt <= 1610) || cCharAt == 1649) {
                    z4 = true;
                } else if ((cCharAt >= 'a' && cCharAt <= 'z') || (cCharAt >= 'A' && cCharAt <= 'Z')) {
                    z5 = true;
                } else if (BilingualSegmenter.isDigit(cCharAt)) {
                    z6 = true;
                }
            }
            this.hasArabicDiacritics = z3;
            this.hasArabicLetters = z4;
            this.hasLatin = z5;
            this.hasDigits = z6;
            if (!z4 && !z5 && !z6 && !z3) {
                z2 = true;
            }
            this.isPureSymbolOrEmoji = z2;
        }
    }

    public static final class CompiledUserRule {
        public final int diacriticCount;
        public final boolean isPureSymbolOrEmoji;
        public final int order;
        public final String original;
        public final Pattern pattern;
        public final String replacement;
        public final int strippedLength;

        public CompiledUserRule(String str, String str2, Pattern pattern, int i2, int i3, int i4, boolean z2) {
            this.original = str;
            this.replacement = str2;
            this.pattern = pattern;
            this.strippedLength = i2;
            this.diacriticCount = i3;
            this.order = i4;
            this.isPureSymbolOrEmoji = z2;
        }
    }

    private static final class SpanMatch {
        final int end;
        final String replacement;
        final int start;

        SpanMatch(int i2, int i3, String str) {
            this.start = i2;
            this.end = i3;
            this.replacement = str;
        }
    }

    private UserDictEngine() {
    }

    public static String cleanBeforeDictionaries(String str) {
        if (str == null || str.isEmpty() || str.length() == 1) {
            return str;
        }
        String strCleanInvisible = ArabicSymbolHelper.cleanInvisible(str);
        if (strCleanInvisible.isEmpty()) {
            return str;
        }
        return strCleanInvisible;
    }

    public static String normalizeForDuplicateCheck(String str) {
        if (str == null) {
            return "";
        }
        String strReplace = ArabicSymbolHelper.cleanInvisible(str).trim().replace("ـ", "");
        StringBuilder sb = new StringBuilder(strReplace.length());
        int i2 = 0;
        while (i2 < strReplace.length()) {
            char cCharAt = strReplace.charAt(i2);
            if (isArabicDiacritic(cCharAt)) {
                StringBuilder sb2 = new StringBuilder();
                boolean z2 = false;
                while (i2 < strReplace.length() && isArabicDiacritic(strReplace.charAt(i2))) {
                    char cCharAt2 = strReplace.charAt(i2);
                    if (cCharAt2 == 1617) {
                        z2 = true;
                    } else {
                        sb2.append(cCharAt2);
                    }
                    i2++;
                }
                if (z2) {
                    sb.append((char) 1617);
                }
                sb.append((CharSequence) sb2);
            } else {
                sb.append(cCharAt);
                i2++;
            }
        }
        return sb.toString();
    }

    private static boolean isArabicDiacritic(char c2) {
        return (c2 >= 1611 && c2 <= 1631) || c2 == 1648;
    }

    private static boolean isArabicBaseLetter(char c2) {
        return (c2 >= 1569 && c2 <= 1610) || c2 == 1649;
    }

    private static boolean isAsciiWordChar(char c2) {
        return (c2 >= 'a' && c2 <= 'z') || (c2 >= 'A' && c2 <= 'Z') || ((c2 >= '0' && c2 <= '9') || c2 == '_');
    }

    private static boolean isWhitespaceOrZero(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (!Character.isWhitespace(str.charAt(i2))) {
                return false;
            }
        }
        return true;
    }

    public static List<CompiledUserRule> compileRules(List<DictionaryManager.UserEntry> list) {
        String strTrim;
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < list.size(); i2++) {
            DictionaryManager.UserEntry userEntry = list.get(i2);
            if (userEntry != null) {
                String original = userEntry.getOriginal();
                String replacement = userEntry.getReplacement();
                if (original != null && !original.trim().isEmpty() && replacement != null && !replacement.trim().isEmpty()) {
                    String strTrim2 = ArabicSymbolHelper.cleanInvisible(original).trim();
                    if (!strTrim2.isEmpty()) {
                        strTrim = strTrim2;
                    } else {
                        strTrim = original.trim();
                    }
                    String strTrim3 = strTrim.replaceAll(AR_STRIP_CLASS, "").trim();
                    int i3 = 0;
                    for (int i4 = 0; i4 < strTrim.length(); i4++) {
                        if (isArabicDiacritic(strTrim.charAt(i4))) {
                            i3++;
                        }
                    }
                    boolean zIsPureSymbolOrEmojiString = isPureSymbolOrEmojiString(strTrim);
                    Pattern patternBuildUserPattern = buildUserPattern(strTrim, zIsPureSymbolOrEmojiString);
                    if (patternBuildUserPattern != null) {
                        arrayList.add(new CompiledUserRule(strTrim, replacement, patternBuildUserPattern, strTrim3.length(), i3, i2, zIsPureSymbolOrEmojiString));
                    }
                }
            }
        }
        Collections.sort(arrayList, new Comparator<CompiledUserRule>() { // from class: org.pbt.fasih.UserDictEngine.1
            @Override // java.util.Comparator
            public int compare(CompiledUserRule compiledUserRule, CompiledUserRule compiledUserRule2) {
                int iCompare = Integer.compare(compiledUserRule2.strippedLength, compiledUserRule.strippedLength);
                if (iCompare != 0) {
                    return iCompare;
                }
                boolean z2 = compiledUserRule.diacriticCount > 0;
                boolean z3 = compiledUserRule2.diacriticCount > 0;
                if (z2 != z3) {
                    return z3 ? 1 : -1;
                }
                int iCompare2 = Integer.compare(compiledUserRule2.diacriticCount, compiledUserRule.diacriticCount);
                if (iCompare2 != 0) {
                    return iCompare2;
                }
                return Integer.compare(compiledUserRule.order, compiledUserRule2.order);
            }
        });
        return arrayList;
    }

    private static boolean isPureSymbolOrEmojiString(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (isArabicBaseLetter(cCharAt) || isArabicDiacritic(cCharAt) || isAsciiWordChar(cCharAt)) {
                return false;
            }
        }
        return !str.isEmpty();
    }

    public static Pattern buildUserPattern(String str, boolean z2) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        int i2 = 0;
        if (z2) {
            StringBuilder sb = new StringBuilder();
            sb.append("(?<!\\u200D)");
            if (str.length() == 1 && (str.charAt(0) == '/' || str.charAt(0) == ':' || str.charAt(0) == '+' || str.charAt(0) == '.')) {
                sb.append("(?<![A-Za-z0-9:/])");
            }
            sb.append(Pattern.quote(str));
            if (str.length() == 1 && (str.charAt(0) == '/' || str.charAt(0) == ':' || str.charAt(0) == '+' || str.charAt(0) == '.')) {
                sb.append("(?![A-Za-z0-9:/])");
            }
            char cCharAt = str.charAt(str.length() - 1);
            if (cCharAt != 8205 && cCharAt != 65038 && cCharAt != 65039 && cCharAt != 8419) {
                sb.append("(?!\\u200D|\\u20E3|\\uFE0E|\\uFE0F|\\uD83C[\\uDFFB-\\uDFFF])");
            }
            try {
                return Pattern.compile(sb.toString());
            } catch (Exception e2) {
                return null;
            }
        }
        String strNormalizeForDuplicateCheck = normalizeForDuplicateCheck(str);
        if (strNormalizeForDuplicateCheck.isEmpty()) {
            return null;
        }
        boolean zFind = PAT_HAS_AR_DIAC.matcher(strNormalizeForDuplicateCheck).find();
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        boolean z3 = false;
        for (int i3 = 0; i3 < strNormalizeForDuplicateCheck.length(); i3++) {
            char cCharAt2 = strNormalizeForDuplicateCheck.charAt(i3);
            if (isArabicDiacritic(cCharAt2)) {
                if (!arrayList2.isEmpty()) {
                    int size = arrayList2.size() - 1;
                    arrayList2.set(size, ((String) arrayList2.get(size)) + cCharAt2);
                }
            } else {
                arrayList.add(Character.valueOf(cCharAt2));
                arrayList2.add("");
                if (isArabicBaseLetter(cCharAt2)) {
                    z3 = true;
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        char cCharValue = ((Character) arrayList.get(0)).charValue();
        if (isArabicBaseLetter(cCharValue)) {
            sb2.append("(?<!").append(AR_PRECEDING).append(")");
        } else if (isAsciiWordChar(cCharValue)) {
            sb2.append("(?<![a-zA-Z0-9_])");
        }
        int i4 = 0;
        while (i4 < arrayList.size()) {
            char cCharValue2 = ((Character) arrayList.get(i4)).charValue();
            String str2 = (String) arrayList2.get(i4);
            if (cCharValue2 == ' ') {
                sb2.append("\\s+");
            } else if (isArabicBaseLetter(cCharValue2)) {
                sb2.append(arabicCharExactClass(cCharValue2));
                if (!zFind) {
                    sb2.append("[\\u064B-\\u065F\\u0670\\u0640]*");
                } else {
                    sb2.append("\\u0640*");
                    if (str2.isEmpty()) {
                        sb2.append("(?!").append(AR_DIACRITICS_CLASS).append(")");
                    } else {
                        int i5 = str2.indexOf(1617) >= 0 ? 1 : i2;
                        StringBuilder sb3 = new StringBuilder();
                        for (int i6 = i2; i6 < str2.length(); i6++) {
                            char cCharAt3 = str2.charAt(i6);
                            if (cCharAt3 != 1617) {
                                sb3.append(cCharAt3);
                            }
                        }
                        if (i5 != 0 && sb3.length() > 0) {
                            String strQuote = Pattern.quote(sb3.toString());
                            sb2.append("(?:\\u0651\\u0640*").append(strQuote).append("|").append(strQuote).append("\\u0640*\\u0651)");
                        } else {
                            sb2.append(Pattern.quote(str2));
                        }
                        sb2.append("\\u0640*(?!").append(AR_DIACRITICS_CLASS).append(")");
                    }
                }
            } else {
                sb2.append(Pattern.quote(String.valueOf(cCharValue2)));
            }
            i4++;
            i2 = 0;
        }
        char cCharValue3 = ((Character) arrayList.get(arrayList.size() - 1)).charValue();
        if (isArabicBaseLetter(cCharValue3)) {
            sb2.append("(?![\\u064B-\\u065F\\u0670\\u0640]*").append(AR_FOLLOWING).append(")");
        } else if (isAsciiWordChar(cCharValue3)) {
            sb2.append("(?![a-zA-Z0-9_])");
        }
        try {
            return Pattern.compile(sb2.toString(), z3 ? 0 : 2);
        } catch (Exception e3) {
            return null;
        }
    }

    private static String arabicCharExactClass(char c2) {
        if (c2 == 1575 || c2 == 1649) {
            return "[اٱ]";
        }
        return Pattern.quote(String.valueOf(c2));
    }

    private static List<SpanMatch> findNonOverlappingMatches(String str, List<CompiledUserRule> list) {
        boolean z2;
        int length = str.length();
        boolean[] zArr = new boolean[length];
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < list.size(); i2++) {
            CompiledUserRule compiledUserRule = list.get(i2);
            if (compiledUserRule.pattern != null) {
                Matcher matcher = compiledUserRule.pattern.matcher(str);
                while (matcher.find()) {
                    int iStart = matcher.start();
                    int iEnd = matcher.end();
                    if (iStart < iEnd && iStart >= 0 && iEnd <= length && (!compiledUserRule.isPureSymbolOrEmoji || !isInsideEmojiSequence(str, iStart, iEnd, compiledUserRule.original))) {
                        int i3 = iStart;
                        while (true) {
                            if (i3 >= iEnd) {
                                z2 = false;
                                break;
                            }
                            if (!zArr[i3]) {
                                i3++;
                            } else {
                                z2 = true;
                                break;
                            }
                        }
                        if (!z2) {
                            for (int i4 = iStart; i4 < iEnd; i4++) {
                                zArr[i4] = true;
                            }
                            arrayList.add(new SpanMatch(iStart, iEnd, compiledUserRule.replacement));
                        }
                    }
                }
            }
        }
        if (arrayList.size() > 1) {
            Collections.sort(arrayList, new Comparator<SpanMatch>() { // from class: org.pbt.fasih.UserDictEngine.2
                @Override // java.util.Comparator
                public int compare(SpanMatch spanMatch, SpanMatch spanMatch2) {
                    return Integer.compare(spanMatch.start, spanMatch2.start);
                }
            });
        }
        return arrayList;
    }

    private static boolean isInsideEmojiSequence(String str, int i2, int i3, String str2) {
        char cCharAt;
        if (i2 > 0 && str.charAt(i2 - 1) == 8205) {
            return true;
        }
        if (i3 < str.length()) {
            char cCharAt2 = str.charAt(i3);
            if ((str2.charAt(str2.length() - 1) != 8205 && cCharAt2 == 8205) || cCharAt2 == 8419) {
                return true;
            }
            int i4 = i3 + 1;
            return i4 < str.length() && str.charAt(i3) == 55356 && (cCharAt = str.charAt(i4)) >= 57339 && cCharAt <= 57343;
        }
        return false;
    }

    public static String applyDirect(String str, List<CompiledUserRule> list) {
        if (str == null || str.isEmpty() || list == null || list.isEmpty()) {
            return str;
        }
        List<SpanMatch> listFindNonOverlappingMatches = findNonOverlappingMatches(str, list);
        if (listFindNonOverlappingMatches.isEmpty()) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str.length() + 16);
        int i2 = 0;
        for (int i3 = 0; i3 < listFindNonOverlappingMatches.size(); i3++) {
            SpanMatch spanMatch = listFindNonOverlappingMatches.get(i3);
            sb.append((CharSequence) str, i2, spanMatch.start);
            sb.append(spanMatch.replacement);
            i2 = spanMatch.end;
        }
        sb.append((CharSequence) str, i2, str.length());
        return sb.toString();
    }

    public static String applyProtected(String str, List<CompiledUserRule> list) {
        if (str == null || str.isEmpty() || list == null || list.isEmpty()) {
            return str;
        }
        List<SpanMatch> listFindNonOverlappingMatches = findNonOverlappingMatches(str, list);
        if (listFindNonOverlappingMatches.isEmpty()) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str.length() + 16);
        int i2 = 0;
        for (int i3 = 0; i3 < listFindNonOverlappingMatches.size(); i3++) {
            SpanMatch spanMatch = listFindNonOverlappingMatches.get(i3);
            sb.append((CharSequence) str, i2, spanMatch.start);
            sb.append(allocateSlot(spanMatch.replacement));
            i2 = spanMatch.end;
        }
        sb.append((CharSequence) str, i2, str.length());
        return sb.toString();
    }

    public static char allocateSlot(String str) {
        int andIncrement = (NEXT_SLOT.getAndIncrement() & Integer.MAX_VALUE) % SLOT_COUNT;
        SLOTS.put(Integer.valueOf(andIncrement), new ProtectedReplacement(str));
        return (char) (andIncrement + 59392);
    }

    public static ProtectedReplacement getSlot(char c2) {
        if (c2 >= 59392 && c2 <= 61439) {
            return SLOTS.get(Integer.valueOf(c2 - PLACEHOLDER_BASE));
        }
        return null;
    }

    public static boolean containsUserPlaceholder(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 59392 && cCharAt <= 61439) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSinglePlaceholder(String str) {
        char cCharAt;
        if (str == null) {
            return false;
        }
        String strTrim = str.trim();
        return strTrim.length() == 1 && (cCharAt = strTrim.charAt(0)) >= 59392 && cCharAt <= 61439 && getSlot(cCharAt) != null;
    }

    public static String resolveAllPlaceholders(String str) {
        if (!containsUserPlaceholder(str)) {
            return NumberRoutingHelper.resolveAllSlots(str);
        }
        StringBuilder sb = new StringBuilder(str.length() + 16);
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 59392 && cCharAt <= 61439) {
                ProtectedReplacement slot = getSlot(cCharAt);
                if (slot != null) {
                    sb.append(slot.replacement);
                }
            } else {
                sb.append(cCharAt);
            }
        }
        return NumberRoutingHelper.resolveAllSlots(sb.toString());
    }

    public static String prepareForPreprocessing(String str) {
        if (!containsUserPlaceholder(str)) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str.length() + 16);
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt < 59392 || cCharAt > 61439) {
                sb.append(cCharAt);
            } else {
                ProtectedReplacement slot = getSlot(cCharAt);
                if (slot != null) {
                    String str2 = slot.replacement;
                    if (slot.isPureSymbolOrEmoji) {
                        sb.append(cCharAt);
                    } else if (slot.hasArabicDiacritics) {
                        if (!slot.hasLatin && !slot.hasDigits) {
                            sb.append(cCharAt);
                        } else {
                            sb.append(splitAndProtectDiacritizedMixed(str2));
                        }
                    } else {
                        sb.append(protectSymbolsOnly(str2));
                    }
                }
            }
        }
        return sb.toString();
    }

    private static String splitAndProtectDiacritizedMixed(String str) {
        StringBuilder sb = new StringBuilder(str.length());
        StringBuilder sb2 = new StringBuilder();
        int iCharCount = 0;
        while (iCharCount < str.length()) {
            int iCodePointAt = Character.codePointAt(str, iCharCount);
            char cCharAt = str.charAt(iCharCount);
            if ((cCharAt >= 'a' && cCharAt <= 'z') || (cCharAt >= 'A' && cCharAt <= 'Z')) {
                if (sb2.length() > 0) {
                    sb.append(allocateSlot(sb2.toString()));
                    sb2.setLength(0);
                }
                sb.append(cCharAt);
                iCharCount++;
            } else if (BilingualSegmenter.isDigit(cCharAt)) {
                if (sb2.length() > 0) {
                    sb.append(allocateSlot(sb2.toString()));
                    sb2.setLength(0);
                }
                int iScanDigitOrThousandsEnd = ArabicNumberHelper.scanDigitOrThousandsEnd(str, iCharCount);
                sb.append(allocateSlot(ArabicTextNormalizer.normalize(str.substring(iCharCount, iScanDigitOrThousandsEnd), false)));
                iCharCount = iScanDigitOrThousandsEnd;
            } else {
                sb2.appendCodePoint(iCodePointAt);
                iCharCount += Character.charCount(iCodePointAt);
            }
        }
        if (sb2.length() > 0) {
            sb.append(allocateSlot(sb2.toString()));
        }
        return sb.toString();
    }

    private static String protectSymbolsOnly(String str) {
        StringBuilder sb = new StringBuilder(str.length());
        StringBuilder sb2 = new StringBuilder();
        int i2 = 0;
        while (i2 < str.length()) {
            int iCodePointAt = Character.codePointAt(str, i2);
            int iCharCount = Character.charCount(iCodePointAt);
            char cCharAt = str.charAt(i2);
            if (Character.isWhitespace(iCodePointAt) || isArabicBaseLetter(cCharAt) || isArabicDiacritic(cCharAt) || isAsciiWordChar(cCharAt) || BilingualSegmenter.isDigit(cCharAt) || cCharAt == '.' || cCharAt == ',' || cCharAt == 1548 || cCharAt == ';' || cCharAt == 1563 || cCharAt == '!' || cCharAt == '?' || cCharAt == 1567 || cCharAt == ':') {
                if (sb2.length() > 0) {
                    sb.append(allocateSlot(sb2.toString()));
                    sb2.setLength(0);
                }
                sb.appendCodePoint(iCodePointAt);
            } else {
                sb2.appendCodePoint(iCodePointAt);
            }
            i2 += iCharCount;
        }
        if (sb2.length() > 0) {
            sb.append(allocateSlot(sb2.toString()));
        }
        return sb.toString();
    }
}
