package org.pbt.fasih;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class EmojiPipelineHelper {
    private static final Pattern PAT_ALAM_SUKUN = Pattern.compile("(?<![\\u0621-\\u064A\\u0670\\u0671\\u064B-\\u065F])عَلَمْ\\s+(?!،)");
    private static volatile Context sAppContext;

    private EmojiPipelineHelper() {
    }

    private static int checkSpecialEmojiAt(String str, int i2, int i3) {
        int i4;
        if (i2 >= i3) {
            return i2;
        }
        char cCharAt = str.charAt(i2);
        if ((cCharAt >= '0' && cCharAt <= '9') || cCharAt == '#' || cCharAt == '*') {
            int i5 = i2 + 1;
            if (i5 < i3 && str.charAt(i5) == 8419) {
                return i2 + 2;
            }
            int i6 = i2 + 2;
            if (i6 < i3 && str.charAt(i5) == 65039 && str.charAt(i6) == 8419) {
                return i2 + 3;
            }
        }
        return ((cCharAt == 169 || cCharAt == 174 || ((cCharAt >= 8596 && cCharAt <= 8601) || cCharAt == 8617 || cCharAt == 8618)) && (i4 = i2 + 1) < i3 && str.charAt(i4) == 65039) ? i2 + 2 : i2;
    }

    private static int consumeEmojiUnitEnd(String str, int i2, int i3) {
        while (i2 < i3) {
            int iCodePointAt = Character.codePointAt(str, i2);
            if (iCodePointAt != 65039 && iCodePointAt != 65038 && !isSkinToneModifier(iCodePointAt) && iCodePointAt != 8419 && !isTagChar(iCodePointAt)) {
                break;
            }
            i2 += Character.charCount(iCodePointAt);
        }
        return i2;
    }

    public static String diacritizeArabicText(RHVoiceService rHVoiceService, String str, boolean z2, boolean z3) {
        String flagMicroBreak;
        if (str == null || str.trim().isEmpty()) {
            return str;
        }
        String strNormalize = ArabicTextNormalizer.normalize(str, false);
        if (ArabicTextNormalizer.isPreDiacritizedSpelling(strNormalize)) {
            flagMicroBreak = formatFlagMicroBreak(strNormalize);
        } else {
            if (z2 && rHVoiceService != null) {
                strNormalize = rHVoiceService.diacritizeArabicChunk(strNormalize);
            }
            String strTanweenPost = FasihPrepHelper.tanweenPost(strNormalize);
            if (z3 && !PausePunctuationHelper.isSuppressSukunActive()) {
                strTanweenPost = FasihPrepHelper.tanweenPost(FasihPrepHelper.pausalEnding(strTanweenPost));
            }
            flagMicroBreak = formatFlagMicroBreak(strTanweenPost);
        }
        return FasihPrepHelper.markWasl(flagMicroBreak);
    }

    public static void ensureEmojiLoaded() {
        Context context;
        if (DictionaryManager.isEmojiLoaded || (context = sAppContext) == null) {
            return;
        }
        DictionaryManager.loadEmoji(context);
    }

    public static int findEmojiRunEnd(String str, int i2) {
        int length;
        if (str == null || i2 < 0 || i2 >= (length = str.length())) {
            return i2;
        }
        int iCheckSpecialEmojiAt = checkSpecialEmojiAt(str, i2, length);
        if (iCheckSpecialEmojiAt > i2) {
            return iCheckSpecialEmojiAt;
        }
        int iCodePointAt = Character.codePointAt(str, i2);
        if (isRegionalIndicator(iCodePointAt)) {
            int iCharCount = i2 + Character.charCount(iCodePointAt);
            if (iCharCount < length) {
                int iCodePointAt2 = Character.codePointAt(str, iCharCount);
                if (isRegionalIndicator(iCodePointAt2)) {
                    iCharCount += Character.charCount(iCodePointAt2);
                }
            }
            return consumeEmojiUnitEnd(str, iCharCount, length);
        }
        if (!isEmojiBaseCodePoint(iCodePointAt)) {
            return i2;
        }
        int iConsumeEmojiUnitEnd = consumeEmojiUnitEnd(str, i2 + Character.charCount(iCodePointAt), length);
        while (iConsumeEmojiUnitEnd < length && Character.codePointAt(str, iConsumeEmojiUnitEnd) == 8205) {
            int i3 = iConsumeEmojiUnitEnd + 1;
            if (i3 >= length) {
                return i3;
            }
            int iCheckSpecialEmojiAt2 = checkSpecialEmojiAt(str, i3, length);
            if (iCheckSpecialEmojiAt2 > i3) {
                iConsumeEmojiUnitEnd = consumeEmojiUnitEnd(str, iCheckSpecialEmojiAt2, length);
            } else {
                int iCodePointAt3 = Character.codePointAt(str, i3);
                if (!isEmojiBaseCodePoint(iCodePointAt3) && iCodePointAt3 != 9792 && iCodePointAt3 != 9794 && iCodePointAt3 != 9877 && iCodePointAt3 != 9878 && iCodePointAt3 != 9992 && (iCodePointAt3 < 8592 || iCodePointAt3 > 8703)) {
                    return iConsumeEmojiUnitEnd;
                }
                iConsumeEmojiUnitEnd = consumeEmojiUnitEnd(str, i3 + Character.charCount(iCodePointAt3), length);
            }
        }
        return iConsumeEmojiUnitEnd;
    }

    public static String formatFlagMicroBreak(String str) {
        return (str == null || str.indexOf(1593) < 0) ? str : PAT_ALAM_SUKUN.matcher(str).replaceAll("عَلَمْ، ");
    }

    public static String getEmojiOrSymbolName(String str) {
        if (str != null && !str.isEmpty()) {
            ensureEmojiLoaded();
            Map<String, String> map = DictionaryManager.allEmojiAndSymbols;
            if (map == null) {
                return null;
            }
            String str2 = map.get(str);
            if (str2 != null) {
                return str2;
            }
            String strStripVariationSelectors = stripVariationSelectors(str);
            if (!strStripVariationSelectors.equals(str)) {
                return map.get(strStripVariationSelectors);
            }
        }
        return null;
    }

    public static boolean hasAnyArabicDiacritic(String str) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if ((cCharAt >= 1611 && cCharAt <= 1618) || cCharAt == 1648) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasCustomEmojiVoice(Context context) {
        String string;
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            return (!defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true) || (string = defaultSharedPreferences.getString("voice_for_emojis", "context_auto")) == null || string.trim().isEmpty() || "context_auto".equalsIgnoreCase(string.trim())) ? false : true;
        } catch (Throwable th) {
            return false;
        }
    }

    public static boolean hasEmoji(String str) {
        if (str != null && !str.isEmpty()) {
            int length = str.length();
            int iCharCount = 0;
            while (iCharCount < length) {
                if (findEmojiRunEnd(str, iCharCount) > iCharCount) {
                    return true;
                }
                iCharCount += Character.charCount(Character.codePointAt(str, iCharCount));
            }
        }
        return false;
    }

    private static boolean hasTrieOrSymbolAt(String str, int i2) {
        if (str != null && i2 >= 0 && i2 < str.length()) {
            if (isEmojiBaseCodePoint(Character.codePointAt(str, i2))) {
                return true;
            }
            if (DictionaryManager.isEmojiLoaded && DictionaryManager.emojiRoot != null && DictionaryManager.emojiRoot.children != null && DictionaryManager.emojiRoot.children.containsKey(Character.valueOf(str.charAt(i2)))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isEmojiBaseCodePoint(int i2) {
        if (i2 >= 126976 && i2 <= 129791) {
            return true;
        }
        if (i2 >= 9728 && i2 <= 10175) {
            return true;
        }
        if (i2 >= 8960 && i2 <= 9215) {
            return true;
        }
        if ((i2 >= 11013 && i2 <= 11015) || i2 == 11035 || i2 == 11036) {
            return true;
        }
        if ((i2 >= 11088 && i2 <= 11093) || i2 == 9642 || i2 == 9643 || i2 == 9654 || i2 == 9664) {
            return true;
        }
        if (i2 < 9723 || i2 > 9726) {
            return (i2 >= 8596 && i2 <= 8601) || i2 == 8617 || i2 == 8618 || i2 == 8252 || i2 == 8265 || i2 == 8482 || i2 == 8505 || i2 == 10548 || i2 == 10549 || i2 == 12336 || i2 == 12349 || i2 == 12951 || i2 == 12953;
        }
        return true;
    }

    public static boolean isEmojiCodePoint(int i2) {
        return isEmojiBaseCodePoint(i2) || i2 == 8205 || i2 == 65038 || i2 == 65039 || i2 == 8419 || isTagChar(i2);
    }

    public static boolean isGenuineEmojiOrFlag(String str) {
        if (str != null && !str.isEmpty()) {
            int length = str.length();
            int iCharCount = 0;
            while (iCharCount < length) {
                int iCodePointAt = Character.codePointAt(str, iCharCount);
                if (isEmojiBaseCodePoint(iCodePointAt) || iCodePointAt == 127987 || iCodePointAt == 127988) {
                    return true;
                }
                iCharCount += Character.charCount(iCodePointAt);
            }
        }
        return false;
    }

    public static boolean isPunctuationOnly(String str) {
        if (str == null) {
            return true;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty()) {
            return true;
        }
        int length = str.length();
        int iCharCount = 0;
        while (iCharCount < length) {
            if (checkSpecialEmojiAt(str, iCharCount, length) > iCharCount) {
                return false;
            }
            int iCodePointAt = Character.codePointAt(str, iCharCount);
            if (!Character.isLetterOrDigit(iCodePointAt) && !isEmojiBaseCodePoint(iCodePointAt)) {
                if (iCodePointAt <= 65535) {
                    char c2 = (char) iCodePointAt;
                    if (UserDictEngine.getSlot(c2) != null || NumberRoutingHelper.getSlot(c2) != null) {
                    }
                }
                iCharCount += Character.charCount(iCodePointAt);
            }
            return false;
        }
        if (isSentenceBoundaryPunctToken(strTrim)) {
            return true;
        }
        return ArabicTextNormalizer.getSingleCharName(strTrim) == null && getEmojiOrSymbolName(strTrim) == null;
    }

    public static boolean isPunctuationOnlyChunk(String str) {
        if (str != null && !str.trim().isEmpty()) {
            int length = str.length();
            int iCharCount = 0;
            while (iCharCount < length) {
                if (checkSpecialEmojiAt(str, iCharCount, length) > iCharCount) {
                    return false;
                }
                int iCodePointAt = Character.codePointAt(str, iCharCount);
                if (!Character.isLetterOrDigit(iCodePointAt) && !isEmojiBaseCodePoint(iCodePointAt)) {
                    if (iCodePointAt <= 65535) {
                        char c2 = (char) iCodePointAt;
                        if (UserDictEngine.getSlot(c2) != null || NumberRoutingHelper.getSlot(c2) != null) {
                        }
                    }
                    iCharCount += Character.charCount(iCodePointAt);
                }
                return false;
            }
        }
        return true;
    }

    private static boolean isRegionalIndicator(int i2) {
        return i2 >= 127462 && i2 <= 127487;
    }

    private static boolean isSentenceBoundaryPunctToken(String str) {
        if (str != null && !str.isEmpty()) {
            for (int i2 = 0; i2 < str.length(); i2++) {
                char cCharAt = str.charAt(i2);
                if (cCharAt != '.' && cCharAt != 8230 && cCharAt != '!' && cCharAt != '?' && cCharAt != 1567 && cCharAt != ',' && cCharAt != 1548 && cCharAt != ';' && cCharAt != 1563 && cCharAt != ':' && cCharAt != '-' && cCharAt != 8211 && cCharAt != 8212 && cCharAt != '(' && cCharAt != ')' && cCharAt != '[' && cCharAt != ']' && cCharAt != '{' && cCharAt != '}' && cCharAt != '\"' && cCharAt != 171 && cCharAt != 187 && cCharAt != '/' && !Character.isWhitespace(cCharAt)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isSkinToneModifier(int i2) {
        return i2 >= 127995 && i2 <= 127999;
    }

    private static boolean isTagChar(int i2) {
        return i2 >= 917536 && i2 <= 917631;
    }

    public static String maybeDiacritizeSingleSymbol(RHVoiceService rHVoiceService, String str) {
        boolean z2;
        boolean z3;
        if (str == null || str.isEmpty() || hasAnyArabicDiacritic(str)) {
            return null;
        }
        boolean z4 = true;
        if (rHVoiceService != null) {
            try {
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(rHVoiceService);
                z2 = defaultSharedPreferences.getBoolean("diacritize_arabic", true);
                try {
                    z4 = defaultSharedPreferences.getBoolean("pause_sukoon", true);
                } catch (Throwable th) {
                }
            } catch (Throwable th2) {
                z2 = true;
            }
            z3 = z4;
            z4 = z2;
        } else {
            z3 = true;
        }
        return diacritizeArabicText(rHVoiceService, str, z4, z3);
    }

    public static String processStandaloneEmojiInMixed(RHVoiceService rHVoiceService, String str, boolean z2, boolean z3) {
        String string;
        if (str != null && !str.isEmpty() && hasEmoji(str) && !BilingualHelper.hasLatin(str)) {
            boolean z4 = true;
            if (rHVoiceService != null) {
                try {
                    SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(rHVoiceService);
                    z4 = defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true);
                    string = defaultSharedPreferences.getString("voice_for_emojis", "context_auto");
                } catch (Throwable th) {
                    string = "context_auto";
                }
            } else {
                string = "context_auto";
            }
            if (!z4 || !"context_auto".equalsIgnoreCase(string) || PausePunctuationHelper.shouldPreferSecondaryEmoji(str)) {
                return str;
            }
            if (rHVoiceService != null) {
                try {
                    String strResolveVoice = VoiceSelectorHelper.resolveVoice(rHVoiceService, null);
                    if (strResolveVoice != null && !strResolveVoice.isEmpty() && !BilingualHelper.isArabicVoice(rHVoiceService, strResolveVoice)) {
                        return str;
                    }
                } catch (Throwable th2) {
                }
            }
            String strReplaceEmojis = replaceEmojis(str);
            if (strReplaceEmojis != null && BilingualHelper.hasArabic(strReplaceEmojis)) {
                return diacritizeArabicText(rHVoiceService, strReplaceEmojis, z2, z3);
            }
        }
        return str;
    }

    public static String replaceAndDiacritizeArabicEmojiChunk(RHVoiceService rHVoiceService, String str) {
        boolean z2;
        boolean z3;
        if (str == null || !hasEmoji(str)) {
            return str;
        }
        String strReplaceEmojis = replaceEmojis(str);
        if (strReplaceEmojis == null || strReplaceEmojis.equals(str) || !BilingualHelper.hasArabic(strReplaceEmojis)) {
            return strReplaceEmojis != null ? strReplaceEmojis : str;
        }
        boolean z4 = true;
        if (rHVoiceService != null) {
            try {
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(rHVoiceService);
                z2 = defaultSharedPreferences.getBoolean("diacritize_arabic", true);
                try {
                    z4 = defaultSharedPreferences.getBoolean("pause_sukoon", true);
                } catch (Throwable th) {
                }
            } catch (Throwable th2) {
                z2 = true;
            }
            z3 = z4;
            z4 = z2;
        } else {
            z3 = true;
        }
        return diacritizeArabicText(rHVoiceService, strReplaceEmojis, z4, z3);
    }

    public static String replaceEmojis(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        ensureEmojiLoaded();
        if (!DictionaryManager.isEmojiLoaded || DictionaryManager.emojiRoot == null) {
            return str;
        }
        int length = str.length();
        StringBuilder sb = new StringBuilder(length + 32);
        int i2 = 0;
        while (i2 < length) {
            DictionaryManager.TrieNode trieNode = DictionaryManager.emojiRoot;
            String str2 = null;
            int i3 = 0;
            int i4 = i2;
            while (i4 < length) {
                char cCharAt = str.charAt(i4);
                if ((cCharAt != 65039 && cCharAt != 65038) || trieNode == DictionaryManager.emojiRoot) {
                    Map<Character, DictionaryManager.TrieNode> map = trieNode.children;
                    if (map == null || (trieNode = map.get(Character.valueOf(cCharAt))) == null) {
                        break;
                    }
                    i4++;
                    if (trieNode.tts != null) {
                        i3 = i4 - i2;
                        str2 = trieNode.tts;
                    }
                } else {
                    i4++;
                    if (trieNode.tts != null) {
                        i3 = i4 - i2;
                    }
                }
            }
            if (i3 <= 0 || str2 == null) {
                int iCheckSpecialEmojiAt = checkSpecialEmojiAt(str, i2, length);
                if (iCheckSpecialEmojiAt > i2 && DictionaryManager.allEmojiAndSymbols != null) {
                    String str3 = DictionaryManager.allEmojiAndSymbols.get(str.substring(i2, iCheckSpecialEmojiAt));
                    if (str3 == null) {
                        str3 = DictionaryManager.allEmojiAndSymbols.get(stripVariationSelectors(str.substring(i2, iCheckSpecialEmojiAt)));
                    }
                    if (str3 != null) {
                        sb.append(' ');
                        sb.append(str3);
                        sb.append(' ');
                        i2 = iCheckSpecialEmojiAt;
                    }
                }
                sb.append(str.charAt(i2));
                i2++;
            } else {
                sb.append(' ');
                sb.append(str2);
                sb.append(' ');
                i2 += i3;
            }
        }
        return sb.toString();
    }

    public static String replaceEmojisIfEnabled(Context context, String str) {
        if (str == null || str.isEmpty() || !hasEmoji(str)) {
            return str;
        }
        if (context != null) {
            setAppContext(context);
            try {
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
                boolean z2 = defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true);
                try {
                    String string = defaultSharedPreferences.getString("voice_for_emojis", "context_auto");
                    if (z2 && string != null && !string.trim().isEmpty() && !"context_auto".equalsIgnoreCase(string.trim())) {
                        return str;
                    }
                } catch (Throwable th) {
                }
                if (!z2) {
                    return str;
                }
            } catch (Throwable th2) {
            }
        }
        String strReplaceEmojis = replaceEmojis(str);
        return strReplaceEmojis != null ? formatFlagMicroBreak(strReplaceEmojis) : str;
    }

    public static void setAppContext(Context context) {
        if (context == null) {
            return;
        }
        Context applicationContext = context.getApplicationContext();
        if (applicationContext != null) {
            context = applicationContext;
        }
        sAppContext = context;
    }

    public static boolean shouldBypassSingleCharForCustomEmojiVoice(Context context, String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        String strTrim = str.trim();
        if (UserDictEngine.isSinglePlaceholder(strTrim) || (strTrim.length() == 1 && NumberRoutingHelper.isSlotChar(strTrim.charAt(0)))) {
            return true;
        }
        if (context == null || !hasEmoji(strTrim)) {
            return false;
        }
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            if (!defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true)) {
                return false;
            }
            String string = defaultSharedPreferences.getString("voice_for_emojis", "context_auto");
            if (string != null && !string.trim().isEmpty() && !"context_auto".equalsIgnoreCase(string.trim())) {
                return true;
            }
            String strResolveVoice = VoiceSelectorHelper.resolveVoice(context, null);
            return (strResolveVoice == null || strResolveVoice.isEmpty() || BilingualHelper.isArabicVoice(context, strResolveVoice)) ? false : true;
        } catch (Throwable th) {
            return false;
        }
    }

    public static String stripDecorativePreservingEmojis(String str, Pattern pattern) {
        if (str == null || str.isEmpty() || pattern == null) {
            return str;
        }
        Matcher matcher = pattern.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer(str.length());
        do {
            matcher.appendReplacement(stringBuffer, hasTrieOrSymbolAt(str, matcher.start()) ? Matcher.quoteReplacement(matcher.group()) : " ");
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    public static String stripVariationSelectors(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        int length = str.length();
        StringBuilder sb = null;
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt == 65039 || cCharAt == 65038) {
                if (sb == null) {
                    sb = new StringBuilder(length);
                    sb.append((CharSequence) str, 0, i2);
                }
            } else if (sb != null) {
                sb.append(cCharAt);
            }
        }
        return sb != null ? sb.toString() : str;
    }
}
