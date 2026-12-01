package org.pbt.fasih;

import android.content.Context;
import android.preference.PreferenceManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class PausePunctuationHelper {
    public static final int PAUSE_COMMA_MS = 200;
    public static final int PAUSE_DASH_MS = 150;
    public static final int PAUSE_EMOJI_MS = 130;
    public static final int PAUSE_LIST_ITEM_MS = 160;
    public static final int PAUSE_MEDIUM_MS = 300;
    public static final int PAUSE_NEWLINE_MS = 500;
    public static final int PAUSE_PARAGRAPH_MS = 720;
    public static final int PAUSE_SENTENCE_MS = 430;
    private static final Pattern PAT_PROTECTED = Pattern.compile("(?:https?://|ftp://|www\\.)[^\\s<>()\\[\\]{}\"«»]+|[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Object LOCK = new Object();
    private static final Map<Object, PauseSession> SESSIONS = new WeakHashMap();
    private static final Map<String, Boolean> NO_SUKUN_CHUNKS = new IdentityHashMap();
    private static final Map<String, Boolean> PREFER_SECONDARY_EMOJI = new IdentityHashMap();
    private static final ThreadLocal<Integer> SUPPRESS_SUKUN_DEPTH = new ThreadLocal<Integer>() { // from class: org.pbt.fasih.PausePunctuationHelper.1
        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.lang.ThreadLocal
        public Integer initialValue() {
            return 0;
        }
    };

    public static final class ChunkPlan {
        public int pauseAfterMs;
        public final boolean preferSecondaryEmoji;
        public final boolean suppressPausalEnding;
        public final String text;

        public ChunkPlan(String str, int i2, boolean z2, boolean z3) {
            this.text = str;
            this.pauseAfterMs = i2;
            this.suppressPausalEnding = z2;
            this.preferSecondaryEmoji = z3;
        }
    }

    private static final class PauseSession {
        final int[] pausesMs;

        PauseSession(int[] iArr) {
            this.pausesMs = iArr;
        }
    }

    private PausePunctuationHelper() {
    }

    private static int checkDividerRunEnd(String str, int i2, int i3) {
        char cCharAt = str.charAt(i2);
        if (cCharAt == '.') {
            int i4 = i2;
            while (i4 < i3 && str.charAt(i4) == '.') {
                i4++;
            }
            if (i4 - i2 >= 4) {
                return i4;
            }
            return -1;
        }
        if (cCharAt == '/') {
            int i5 = i2;
            while (i5 < i3 && str.charAt(i5) == '/') {
                i5++;
            }
            if (i5 - i2 >= 3) {
                return i5;
            }
            return -1;
        }
        if (!isDividerChar(cCharAt)) {
            return -1;
        }
        int i6 = i2;
        while (i6 < i3 && str.charAt(i6) == cCharAt) {
            i6++;
        }
        if (i6 - i2 >= 3) {
            return i6;
        }
        return -1;
    }

    private static int checkEllipsisEnd(String str, int i2, int i3) {
        char cCharAt = str.charAt(i2);
        if (cCharAt == 8230) {
            while (true) {
                i2++;
                if (i2 >= i3 || (str.charAt(i2) != 8230 && str.charAt(i2) != '.')) {
                    break;
                }
            }
            return i2;
        }
        if (cCharAt != '.') {
            return -1;
        }
        int i4 = i2;
        while (i4 < i3 && str.charAt(i4) == '.') {
            i4++;
        }
        if (i4 - i2 == 3) {
            return i4;
        }
        return -1;
    }

    public static void clearSession(Object obj) {
        if (obj == null) {
            return;
        }
        synchronized (LOCK) {
            SESSIONS.remove(obj);
        }
    }

    private static int[] consumeBoundaryCluster(String str, int i2, int i3, boolean z2) {
        int i4;
        int i5;
        int length = str.length();
        int i6 = 0;
        while (i2 < length) {
            char cCharAt = str.charAt(i2);
            if (!isHorizontalSpace(cCharAt)) {
                int i7 = PAUSE_PARAGRAPH_MS;
                if (cCharAt != '\n') {
                    int iCheckDividerRunEnd = checkDividerRunEnd(str, i2, length);
                    if (iCheckDividerRunEnd > i2) {
                        if (i6 <= 0) {
                            i7 = 300;
                        }
                        i3 = Math.max(i3, i7);
                    } else {
                        iCheckDividerRunEnd = checkEllipsisEnd(str, i2, length);
                        if (iCheckDividerRunEnd > i2) {
                            i3 = Math.max(i3, PAUSE_MEDIUM_MS);
                        } else if (cCharAt == '.' || cCharAt == '!' || cCharAt == '?' || cCharAt == 1567 || cCharAt == 1748) {
                            i4 = PAUSE_SENTENCE_MS;
                            i3 = Math.max(i3, i4);
                        } else if (cCharAt == 1563 || cCharAt == ';' || cCharAt == ':') {
                            i3 = Math.max(i3, PAUSE_MEDIUM_MS);
                        } else if (cCharAt == 1548 || cCharAt == ',') {
                            i4 = 200;
                            i3 = Math.max(i3, i4);
                        } else if (cCharAt == 8212 || cCharAt == 8211 || cCharAt == ')' || cCharAt == ']' || cCharAt == '}' || cCharAt == 187 || cCharAt == 8221) {
                            i4 = PAUSE_EMOJI_MS;
                            i3 = Math.max(i3, i4);
                        } else {
                            if (cCharAt != '-' || ((i5 = i2 + 1) < length && !Character.isWhitespace(str.charAt(i5)))) {
                                break;
                            }
                            i3 = Math.max(i3, PAUSE_DASH_MS);
                            i2 = i5;
                        }
                    }
                    i2 = iCheckDividerRunEnd;
                } else {
                    if (!z2) {
                        break;
                    }
                    i6++;
                    if (i6 < 2) {
                        i7 = PAUSE_NEWLINE_MS;
                    }
                    i3 = Math.max(i3, i7);
                }
            }
            i2++;
        }
        return new int[]{i2, i3};
    }

    public static void enterChunk(String str) {
        boolean z2;
        if (str != null) {
            synchronized (LOCK) {
                z2 = NO_SUKUN_CHUNKS.remove(str) != null;
            }
            if (z2) {
                SUPPRESS_SUKUN_DEPTH.set(Integer.valueOf(SUPPRESS_SUKUN_DEPTH.get().intValue() + 1));
            }
        }
    }

    public static boolean enterChunkTracked(String str) {
        boolean z2 = false;
        if (str != null) {
            LongTextSafetyHelper.enterChunkContext(str);
            synchronized (LOCK) {
                z2 = NO_SUKUN_CHUNKS.remove(str) != null;
            }
        }
        if (z2) {
            SUPPRESS_SUKUN_DEPTH.set(Integer.valueOf(SUPPRESS_SUKUN_DEPTH.get().intValue() + 1));
        }
        return z2;
    }

    public static void exitChunk(boolean z2) {
        LongTextSafetyHelper.exitChunkContext();
        if (z2) {
            int iIntValue = SUPPRESS_SUKUN_DEPTH.get().intValue();
            if (iIntValue <= 1) {
                SUPPRESS_SUKUN_DEPTH.set(0);
            } else {
                SUPPRESS_SUKUN_DEPTH.set(Integer.valueOf(iIntValue - 1));
            }
        }
    }

    private static int findClosingBracketOrQuote(String str, int i2, char c2) {
        char cCharAt;
        char cMatchingCloser = matchingCloser(c2);
        if (cMatchingCloser == 0) {
            return -1;
        }
        int iMin = Math.min(str.length(), i2 + 280);
        do {
            i2++;
            if (i2 >= iMin) {
                break;
            }
            cCharAt = str.charAt(i2);
            if (cCharAt == cMatchingCloser) {
                return i2;
            }
        } while (cCharAt != '\n');
        return -1;
    }

    private static char findFirstSentenceMarkInCluster(String str, int i2) {
        int length = str.length();
        while (i2 < length) {
            char cCharAt = str.charAt(i2);
            if (!isHorizontalSpace(cCharAt)) {
                if (cCharAt != '.' && cCharAt != '!' && cCharAt != '?' && cCharAt != 1567) {
                    if (cCharAt == 1748) {
                        return '.';
                    }
                    if (cCharAt != 1548 && cCharAt != ',' && cCharAt != 1563 && cCharAt != ';' && cCharAt != ':') {
                        return (char) 0;
                    }
                }
                return cCharAt;
            }
            i2++;
        }
        return (char) 0;
    }

    private static int findProtectedSpanEnd(List<int[]> list, int i2) {
        for (int i3 = 0; i3 < list.size(); i3++) {
            int[] iArr = list.get(i3);
            if (i2 >= iArr[0] && i2 < iArr[1]) {
                return iArr[1];
            }
        }
        return -1;
    }

    private static List<int[]> findProtectedSpans(String str) {
        ArrayList arrayList = new ArrayList();
        Matcher matcher = PAT_PROTECTED.matcher(str);
        while (matcher.find()) {
            int iStart = matcher.start();
            int iEnd = matcher.end();
            while (iEnd > iStart) {
                char cCharAt = str.charAt(iEnd - 1);
                if (cCharAt != '.' && cCharAt != ',' && cCharAt != 1548 && cCharAt != ';' && cCharAt != 1563 && cCharAt != ':' && cCharAt != '!' && cCharAt != '?' && cCharAt != 1567 && cCharAt != 8230 && cCharAt != ')' && cCharAt != ']' && cCharAt != '}' && cCharAt != '\"' && cCharAt != 171 && cCharAt != 187) {
                    break;
                }
                iEnd--;
            }
            if (iEnd > iStart) {
                arrayList.add(new int[]{iStart, iEnd});
            }
        }
        return arrayList;
    }

    private static void flushBuffer(List<ChunkPlan> list, StringBuilder sb, int i2, boolean z2, boolean z3) {
        String strTrim = sb.toString().trim();
        sb.setLength(0);
        if (strTrim.isEmpty()) {
            return;
        }
        list.add(new ChunkPlan(strTrim, i2, z2, z3));
    }

    public static int getPauseAfterChunk(Object obj, int i2) {
        if (obj == null || i2 < 0) {
            return 0;
        }
        synchronized (LOCK) {
            PauseSession pauseSession = SESSIONS.get(obj);
            if (pauseSession != null && i2 < pauseSession.pausesMs.length) {
                return pauseSession.pausesMs[i2];
            }
            return 0;
        }
    }

    private static boolean hasLatinOnlyContext(String str, int i2, int i3) {
        int i4 = 0;
        boolean z2 = false;
        for (int i5 = i2 - 1; i5 >= 0 && i4 < 40; i5--) {
            char cCharAt = str.charAt(i5);
            if (isArabicLetter(cCharAt)) {
                return false;
            }
            if (isAsciiLetter(cCharAt)) {
                z2 = true;
            }
            if (cCharAt == '\n' || cCharAt == '.' || cCharAt == 1567 || cCharAt == '?' || cCharAt == '!') {
                break;
            }
            i4++;
        }
        int i6 = 0;
        while (i3 < str.length() && i6 < 40) {
            char cCharAt2 = str.charAt(i3);
            if (isArabicLetter(cCharAt2)) {
                return false;
            }
            if (isAsciiLetter(cCharAt2)) {
                z2 = true;
            }
            if (cCharAt2 == '\n' || cCharAt2 == '.' || cCharAt2 == 1567 || cCharAt2 == '?' || cCharAt2 == '!') {
                break;
            }
            i6++;
            i3++;
        }
        return z2;
    }

    private static boolean isAnyDigit(char c2) {
        return (c2 >= '0' && c2 <= '9') || (c2 >= 1632 && c2 <= 1641) || (c2 >= 1776 && c2 <= 1785);
    }

    private static boolean isArabicLetter(char c2) {
        return (c2 >= 1569 && c2 <= 1610) || c2 == 1648 || c2 == 1649;
    }

    private static boolean isAsciiLetter(char c2) {
        return (c2 >= 'A' && c2 <= 'Z') || (c2 >= 'a' && c2 <= 'z');
    }

    private static boolean isClosingBracketOrQuote(char c2, boolean z2) {
        if (c2 == ')' || c2 == ']' || c2 == '}' || c2 == 187 || c2 == 8221) {
            return true;
        }
        return c2 == '\"' && z2;
    }

    private static boolean isDividerChar(char c2) {
        return c2 == '-' || c2 == '=' || c2 == '*' || c2 == '#' || c2 == '_' || c2 == '\\' || c2 == '<' || c2 == '>';
    }

    private static boolean isHorizontalSpace(char c2) {
        return c2 == ' ' || c2 == '\t' || c2 == 160 || c2 == 8207 || c2 == 8206;
    }

    private static boolean isOnlyDigits(String str) {
        if (str == null) {
            return false;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty() || strTrim.length() > 4) {
            return false;
        }
        for (int i2 = 0; i2 < strTrim.length(); i2++) {
            if (!isAnyDigit(strTrim.charAt(i2))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isOpenQuoteOrBracket(char c2, String str, int i2, boolean z2) {
        if (c2 == '(' || c2 == '[' || c2 == '{' || c2 == 171 || c2 == 8220) {
            return true;
        }
        if (c2 != '\"' || z2) {
            return false;
        }
        char cCharAt = i2 > 0 ? str.charAt(i2 - 1) : ' ';
        return Character.isWhitespace(cCharAt) || cCharAt == '(' || cCharAt == '[' || cCharAt == ':' || cCharAt == 1548 || cCharAt == ',';
    }

    private static boolean isSpeakableChunk(String str) {
        if (str == null) {
            return false;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty()) {
            return false;
        }
        return !EmojiPipelineHelper.isPunctuationOnly(strTrim);
    }

    public static boolean isSuppressSukunActive() {
        Integer num = SUPPRESS_SUKUN_DEPTH.get();
        return num != null && num.intValue() > 0;
    }

    private static char matchingCloser(char c2) {
        switch (c2) {
            case '\"':
                return '\"';
            case '(':
                return ')';
            case '[':
                return ']';
            case '{':
                return '}';
            case 171:
                return (char) 187;
            case 8220:
                return (char) 8221;
            default:
                return (char) 0;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r7v25 */
    /* JADX WARN: Type inference failed for: r7v26, types: [boolean] */
    /* JADX WARN: Type inference failed for: r7v30 */
    public static List<ChunkPlan> planSegments(String str, boolean z2) {
        char c2;
        char c3;
        char c4;
        int i2;
        ?? r7;
        char c5;
        boolean z3;
        int iFindEmojiRunEnd;
        if (str == null) {
            return Collections.emptyList();
        }
        char c6 = '\n';
        String strExpandStandaloneMarksInContext = KeyboardDiacriticHelper.expandStandaloneMarksInContext(str.replace("\r\n", "\n").replace('\r', '\n'));
        if (strExpandStandaloneMarksInContext.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<int[]> listFindProtectedSpans = findProtectedSpans(strExpandStandaloneMarksInContext);
        ArrayList arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder();
        int length = strExpandStandaloneMarksInContext.length();
        boolean z4 = 0;
        int i3 = 0;
        boolean z5 = false;
        while (i3 < length) {
            int iFindProtectedSpanEnd = findProtectedSpanEnd(listFindProtectedSpans, i3);
            if (iFindProtectedSpanEnd > i3) {
                sb.append((CharSequence) strExpandStandaloneMarksInContext, i3, iFindProtectedSpanEnd);
                i3 = iFindProtectedSpanEnd;
            } else {
                char cCharAt = strExpandStandaloneMarksInContext.charAt(i3);
                if (cCharAt == c6) {
                    int[] iArrConsumeBoundaryCluster = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i3, PAUSE_NEWLINE_MS, true);
                    flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster[1], z4, z4);
                    i3 = iArrConsumeBoundaryCluster[z4 ? 1 : 0];
                } else {
                    int iCheckDividerRunEnd = checkDividerRunEnd(strExpandStandaloneMarksInContext, i3, length);
                    int i4 = PAUSE_MEDIUM_MS;
                    if (iCheckDividerRunEnd > i3) {
                        if (i3 > 0 && strExpandStandaloneMarksInContext.charAt(i3 - 1) == c6) {
                            i4 = PAUSE_PARAGRAPH_MS;
                        }
                        int[] iArrConsumeBoundaryCluster2 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, iCheckDividerRunEnd, i4, true);
                        flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster2[1], z4, z4);
                        i3 = iArrConsumeBoundaryCluster2[z4 ? 1 : 0];
                    } else {
                        int iMax = PAUSE_EMOJI_MS;
                        iMax = PAUSE_EMOJI_MS;
                        if (!z2 || (iFindEmojiRunEnd = EmojiPipelineHelper.findEmojiRunEnd(strExpandStandaloneMarksInContext, i3)) <= i3) {
                            int iCheckEllipsisEnd = checkEllipsisEnd(strExpandStandaloneMarksInContext, i3, length);
                            if (iCheckEllipsisEnd > i3) {
                                int[] iArrConsumeBoundaryCluster3 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, iCheckEllipsisEnd, PAUSE_MEDIUM_MS, true);
                                flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster3[1], z4, z4);
                                i3 = iArrConsumeBoundaryCluster3[z4 ? 1 : 0];
                            } else if (cCharAt == '.' || cCharAt == '!' || cCharAt == '?' || cCharAt == 1567 || cCharAt == 1748) {
                                c2 = c6;
                                char cCharAt2 = i3 > 0 ? strExpandStandaloneMarksInContext.charAt(i3 - 1) : (char) 0;
                                int i5 = i3 + 1;
                                char cCharAt3 = i5 < length ? strExpandStandaloneMarksInContext.charAt(i5) : (char) 0;
                                if ((cCharAt != '.' || !isAnyDigit(cCharAt2) || !isAnyDigit(cCharAt3)) && (cCharAt != '.' || !isAsciiLetter(cCharAt2) || !isAsciiLetter(cCharAt3))) {
                                    if (cCharAt != '.') {
                                        c3 = '.';
                                    } else if (i3 < 1 || !isArabicLetter(cCharAt2) || !isArabicLetter(cCharAt3) || (i3 != 1 && isArabicLetter(strExpandStandaloneMarksInContext.charAt(i3 - 2)))) {
                                        c3 = '.';
                                    }
                                    boolean z6 = cCharAt == c3 && isAnyDigit(cCharAt2) && !isAnyDigit(cCharAt3) && isOnlyDigits(sb.toString());
                                    if (cCharAt == 1748) {
                                        cCharAt = c3;
                                    }
                                    sb.append(cCharAt);
                                    int[] iArrConsumeBoundaryCluster4 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i5, z6 ? PAUSE_LIST_ITEM_MS : PAUSE_SENTENCE_MS, true);
                                    c4 = 0;
                                    flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster4[1], false, false);
                                    i2 = iArrConsumeBoundaryCluster4[0];
                                    z4 = c4;
                                    i3 = i2;
                                    c6 = c2;
                                }
                                sb.append(cCharAt);
                                i3 = i5;
                                c6 = c2;
                                z4 = 0;
                            } else if (cCharAt == 1563 || cCharAt == ';' || cCharAt == ':') {
                                c2 = c6;
                                char cCharAt4 = i3 > 0 ? strExpandStandaloneMarksInContext.charAt(i3 - 1) : (char) 0;
                                i3++;
                                char cCharAt5 = i3 < length ? strExpandStandaloneMarksInContext.charAt(i3) : (char) 0;
                                if (cCharAt == ':' && isAnyDigit(cCharAt4) && isAnyDigit(cCharAt5)) {
                                    sb.append(cCharAt);
                                    c6 = c2;
                                    z4 = 0;
                                } else {
                                    sb.append(cCharAt);
                                    int[] iArrConsumeBoundaryCluster5 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i3, PAUSE_MEDIUM_MS, true);
                                    c4 = 0;
                                    flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster5[1], false, false);
                                    i2 = iArrConsumeBoundaryCluster5[0];
                                    z4 = c4;
                                    i3 = i2;
                                    c6 = c2;
                                }
                            } else if (cCharAt == 1548 || cCharAt == ',') {
                                c2 = c6;
                                char cCharAt6 = i3 > 0 ? strExpandStandaloneMarksInContext.charAt(i3 - 1) : (char) 0;
                                i3++;
                                char cCharAt7 = i3 < length ? strExpandStandaloneMarksInContext.charAt(i3) : (char) 0;
                                if (isAnyDigit(cCharAt6) && isAnyDigit(cCharAt7)) {
                                    sb.append(cCharAt);
                                    c6 = c2;
                                    z4 = 0;
                                } else {
                                    sb.append(cCharAt);
                                    int[] iArrConsumeBoundaryCluster6 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i3, 200, true);
                                    c4 = 0;
                                    flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster6[1], false, false);
                                    i2 = iArrConsumeBoundaryCluster6[0];
                                    z4 = c4;
                                    i3 = i2;
                                    c6 = c2;
                                }
                            } else {
                                if (cCharAt == 8212 || cCharAt == 8211 || cCharAt == '-') {
                                    char cCharAt8 = i3 > 0 ? strExpandStandaloneMarksInContext.charAt(i3 - 1) : ' ';
                                    int i6 = i3 + 1;
                                    char cCharAt9 = i6 < length ? strExpandStandaloneMarksInContext.charAt(i6) : ' ';
                                    boolean z7 = isAnyDigit(cCharAt8) && isAnyDigit(cCharAt9);
                                    if (!z7 && cCharAt == '-') {
                                        int i7 = i3 - 1;
                                        while (i7 >= 0 && isHorizontalSpace(strExpandStandaloneMarksInContext.charAt(i7))) {
                                            i7--;
                                        }
                                        int i8 = i6;
                                        while (i8 < length && isHorizontalSpace(strExpandStandaloneMarksInContext.charAt(i8))) {
                                            i8++;
                                        }
                                        if (i7 >= 0 && i8 < length && isAnyDigit(strExpandStandaloneMarksInContext.charAt(i7)) && isAnyDigit(strExpandStandaloneMarksInContext.charAt(i8))) {
                                            z7 = true;
                                        }
                                    }
                                    if (cCharAt == 8212 || ((cCharAt == 8211 && !z7) || (cCharAt == '-' && !z7 && ((Character.isWhitespace(cCharAt8) || cCharAt8 == 0) && (Character.isWhitespace(cCharAt9) || cCharAt9 == 0))))) {
                                        c2 = '\n';
                                        int[] iArrConsumeBoundaryCluster7 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i6, PAUSE_DASH_MS, true);
                                        if (isSpeakableChunk(sb.toString())) {
                                            c4 = 0;
                                            flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster7[1], false, false);
                                        } else {
                                            c4 = 0;
                                            sb.setLength(0);
                                        }
                                        i2 = iArrConsumeBoundaryCluster7[c4];
                                        z4 = c4;
                                        i3 = i2;
                                        c6 = c2;
                                    }
                                }
                                if (isOpenQuoteOrBracket(cCharAt, strExpandStandaloneMarksInContext, i3, z5)) {
                                    int iFindClosingBracketOrQuote = findClosingBracketOrQuote(strExpandStandaloneMarksInContext, i3, cCharAt);
                                    if (shouldSplitBracket(strExpandStandaloneMarksInContext, i3, cCharAt, iFindClosingBracketOrQuote, z2)) {
                                        if (cCharAt == '\"') {
                                            z5 = true;
                                        }
                                        if (isSpeakableChunk(sb.toString())) {
                                            flushBuffer(arrayList, sb, PAUSE_EMOJI_MS, true, false);
                                        } else {
                                            sb.setLength(0);
                                        }
                                        do {
                                            i3++;
                                            if (i3 >= length) {
                                                break;
                                            }
                                        } while (isHorizontalSpace(strExpandStandaloneMarksInContext.charAt(i3)));
                                    } else if (iFindClosingBracketOrQuote > i3) {
                                        String strTrim = strExpandStandaloneMarksInContext.substring(i3 + 1, iFindClosingBracketOrQuote).trim();
                                        if (!strTrim.isEmpty()) {
                                            if (sb.length() > 0 && !Character.isWhitespace(sb.charAt(sb.length() - 1))) {
                                                sb.append(' ');
                                            }
                                            sb.append(strTrim);
                                        }
                                        i3 = iFindClosingBracketOrQuote + 1;
                                    } else {
                                        i3++;
                                    }
                                    c6 = '\n';
                                    z4 = 0;
                                } else if (isClosingBracketOrQuote(cCharAt, z5)) {
                                    if (cCharAt == '\"') {
                                        z5 = false;
                                    }
                                    do {
                                        i3++;
                                        if (i3 >= length) {
                                            break;
                                        }
                                    } while (isHorizontalSpace(strExpandStandaloneMarksInContext.charAt(i3)));
                                    char cFindFirstSentenceMarkInCluster = findFirstSentenceMarkInCluster(strExpandStandaloneMarksInContext, i3);
                                    if (cFindFirstSentenceMarkInCluster != 0) {
                                        sb.append(cFindFirstSentenceMarkInCluster);
                                    }
                                    if (i3 < length) {
                                        c5 = '\n';
                                        if (strExpandStandaloneMarksInContext.charAt(i3) == '\n') {
                                            int[] iArrConsumeBoundaryCluster8 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i3, PAUSE_NEWLINE_MS, true);
                                            z3 = false;
                                            flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster8[1], false, false);
                                            i3 = iArrConsumeBoundaryCluster8[0];
                                        } else {
                                            r7 = 1;
                                        }
                                        c6 = c5;
                                        z4 = z3;
                                    } else {
                                        r7 = 1;
                                        c5 = '\n';
                                    }
                                    z3 = false;
                                    int[] iArrConsumeBoundaryCluster9 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, i3, PAUSE_EMOJI_MS, r7);
                                    if (iArrConsumeBoundaryCluster9[0] >= length || !isSpeakableChunk(sb.toString())) {
                                        if (iArrConsumeBoundaryCluster9[0] >= length) {
                                            i3 = length;
                                        }
                                        c6 = c5;
                                        z4 = z3;
                                    } else {
                                        flushBuffer(arrayList, sb, iArrConsumeBoundaryCluster9[r7], false, false);
                                    }
                                    i3 = iArrConsumeBoundaryCluster9[0];
                                    c6 = c5;
                                    z4 = z3;
                                } else {
                                    c2 = '\n';
                                    sb.append(cCharAt);
                                    i3++;
                                    c6 = c2;
                                    z4 = 0;
                                }
                            }
                        } else {
                            if (isSpeakableChunk(sb.toString())) {
                                flushBuffer(arrayList, sb, PAUSE_EMOJI_MS, true, z4);
                            } else {
                                sb.setLength(z4 ? 1 : 0);
                            }
                            String strSubstring = strExpandStandaloneMarksInContext.substring(i3, iFindEmojiRunEnd);
                            boolean zHasLatinOnlyContext = hasLatinOnlyContext(strExpandStandaloneMarksInContext, i3, iFindEmojiRunEnd);
                            while (iFindEmojiRunEnd < length && isHorizontalSpace(strExpandStandaloneMarksInContext.charAt(iFindEmojiRunEnd))) {
                                iFindEmojiRunEnd++;
                            }
                            if (iFindEmojiRunEnd < length) {
                                int[] iArrConsumeBoundaryCluster10 = consumeBoundaryCluster(strExpandStandaloneMarksInContext, iFindEmojiRunEnd, z4 ? 1 : 0, true);
                                if (iArrConsumeBoundaryCluster10[z4 ? 1 : 0] > iFindEmojiRunEnd && iArrConsumeBoundaryCluster10[1] > 0) {
                                    iMax = Math.max(PAUSE_EMOJI_MS, iArrConsumeBoundaryCluster10[1]);
                                    iFindEmojiRunEnd = iArrConsumeBoundaryCluster10[z4 ? 1 : 0];
                                }
                            } else {
                                iFindEmojiRunEnd = length;
                                iMax = z4 ? 1 : 0;
                            }
                            arrayList.add(new ChunkPlan(strSubstring, iMax, z4, zHasLatinOnlyContext));
                            i3 = iFindEmojiRunEnd;
                        }
                    }
                }
            }
        }
        boolean z8 = z4 ? 1 : 0;
        if (sb.length() > 0) {
            flushBuffer(arrayList, sb, z8 ? 1 : 0, z8, z8);
        }
        ArrayList arrayList2 = new ArrayList(arrayList.size());
        for (int i9 = 0; i9 < arrayList.size(); i9++) {
            ChunkPlan chunkPlan = (ChunkPlan) arrayList.get(i9);
            if (isSpeakableChunk(chunkPlan.text)) {
                arrayList2.add(chunkPlan);
            } else if (!arrayList2.isEmpty() && chunkPlan.pauseAfterMs > 0) {
                ChunkPlan chunkPlan2 = (ChunkPlan) arrayList2.get(arrayList2.size() - 1);
                if (chunkPlan.pauseAfterMs > chunkPlan2.pauseAfterMs) {
                    chunkPlan2.pauseAfterMs = chunkPlan.pauseAfterMs;
                }
            }
        }
        if (!arrayList2.isEmpty()) {
            ((ChunkPlan) arrayList2.get(arrayList2.size() - 1)).pauseAfterMs = 0;
        }
        return arrayList2;
    }

    public static ArrayList<String> prepareAndRegister(Object obj, String str, Context context) {
        boolean z2 = true;
        if (context != null) {
            EmojiPipelineHelper.setAppContext(context);
            try {
                z2 = PreferenceManager.getDefaultSharedPreferences(context).getBoolean(DictionaryManager.PREF_READ_EMOJIS, true);
            } catch (Throwable th) {
            }
        }
        double d2 = BilingualHelper.lastRequestRate;
        List<ChunkPlan> listSplitOverlongChunks = LongTextSafetyHelper.splitOverlongChunks(planSegments(str, z2));
        ArrayList<String> arrayList = new ArrayList<>(listSplitOverlongChunks.size());
        int[] iArr = new int[listSplitOverlongChunks.size()];
        synchronized (LOCK) {
            if (NO_SUKUN_CHUNKS.size() > 512) {
                NO_SUKUN_CHUNKS.clear();
            }
            if (PREFER_SECONDARY_EMOJI.size() > 512) {
                PREFER_SECONDARY_EMOJI.clear();
            }
            for (int i2 = 0; i2 < listSplitOverlongChunks.size(); i2++) {
                ChunkPlan chunkPlan = listSplitOverlongChunks.get(i2);
                String str2 = new String(chunkPlan.text);
                arrayList.add(str2);
                LongTextSafetyHelper.transferPlanContextToChunkString(chunkPlan, str2);
                iArr[i2] = scalePauseMs(chunkPlan.pauseAfterMs, d2);
                if (chunkPlan.suppressPausalEnding) {
                    NO_SUKUN_CHUNKS.put(str2, Boolean.TRUE);
                }
                if (chunkPlan.preferSecondaryEmoji) {
                    PREFER_SECONDARY_EMOJI.put(str2, Boolean.TRUE);
                }
            }
            if (obj != null) {
                SESSIONS.put(obj, new PauseSession(iArr));
            }
        }
        return arrayList;
    }

    public static int scalePauseMs(int i2, double d2) {
        double dMin;
        if (i2 <= 0) {
            return 0;
        }
        if (Double.isNaN(d2) || Double.isInfinite(d2) || d2 <= 0.0d) {
            d2 = 1.0d;
        }
        if (d2 >= 1.0d) {
            dMin = ((double) i2) / Math.pow(d2, 0.72d);
        } else {
            dMin = ((double) i2) * Math.min(1.3d, 1.0d / Math.pow(Math.max(0.5d, d2), 0.45d));
        }
        return Math.max(i2 <= 130 ? 45 : 60, Math.min(1200, (int) Math.round(dMin)));
    }

    public static boolean shouldPreferSecondaryEmoji(String str) {
        boolean zEquals;
        if (str == null) {
            return false;
        }
        synchronized (LOCK) {
            zEquals = Boolean.TRUE.equals(PREFER_SECONDARY_EMOJI.get(str));
        }
        return zEquals;
    }

    private static boolean shouldSplitBracket(String str, int i2, char c2, int i3, boolean z2) {
        if (i3 < 0) {
            return str.length() - i2 > 3;
        }
        String strTrim = str.substring(i2 + 1, i3).trim();
        if (strTrim.isEmpty()) {
            return false;
        }
        if ((z2 && EmojiPipelineHelper.hasEmoji(strTrim)) || strTrim.length() >= 3) {
            return true;
        }
        for (int i4 = 0; i4 < strTrim.length(); i4++) {
            if (Character.isWhitespace(strTrim.charAt(i4))) {
                return true;
            }
        }
        return false;
    }

    public static String[] splitSentencesSafely(String str) {
        if (str == null || str.isEmpty()) {
            return new String[0];
        }
        List<ChunkPlan> listPlanSegments = planSegments(str, true);
        if (listPlanSegments.isEmpty()) {
            return new String[0];
        }
        String[] strArr = new String[listPlanSegments.size()];
        for (int i2 = 0; i2 < listPlanSegments.size(); i2++) {
            strArr[i2] = listPlanSegments.get(i2).text;
        }
        return strArr;
    }
}
