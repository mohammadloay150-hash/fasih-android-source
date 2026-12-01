package org.pbt.fasih;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class BilingualSegmenter {

    public static class Segment {
        public final boolean isArabic;
        public final String text;
        public final String voice;

        public Segment(boolean z2, String str) {
            this.isArabic = z2;
            this.text = str;
            this.voice = null;
        }

        public Segment(boolean z2, String str, String str2) {
            this.isArabic = z2;
            this.text = str;
            this.voice = str2;
        }
    }

    public static int findInitialScript(String str) {
        if (str == null) {
            return 1;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if (isArabicChar(cCharAt)) {
                return 1;
            }
            if (isLatinLetter(cCharAt)) {
                return 2;
            }
        }
        return 1;
    }

    public static boolean hasArabic(String str) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            if (isArabicChar(str.charAt(i2))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasLatin(String str) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            if (isLatinLetter(str.charAt(i2))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isArabicChar(char c2) {
        if (c2 >= 1536 && c2 <= 1791) {
            return true;
        }
        if (c2 >= 1872 && c2 <= 1919) {
            return true;
        }
        if (c2 >= 2208 && c2 <= 2303) {
            return true;
        }
        if (c2 < 64336 || c2 > 65023) {
            return c2 >= 65136 && c2 <= 65279;
        }
        return true;
    }

    public static boolean isDigit(char c2) {
        if (c2 >= '0' && c2 <= '9') {
            return true;
        }
        if (c2 < 1632 || c2 > 1641) {
            return c2 >= 1776 && c2 <= 1785;
        }
        return true;
    }

    public static boolean isEmoji(int i2) {
        return EmojiPipelineHelper.isEmojiCodePoint(i2);
    }

    public static boolean isLatinLetter(char c2) {
        if ((c2 >= 'a' && c2 <= 'z') || (c2 >= 'A' && c2 <= 'Z')) {
            return true;
        }
        if (c2 < 192 || c2 > 591) {
            return c2 >= 7680 && c2 <= 7935;
        }
        return (c2 == 215 || c2 == 247) ? false : true;
    }

    private static boolean nextWordIsLatin(String str, int i2) {
        int length = str.length();
        while (i2 < length) {
            char cCharAt = str.charAt(i2);
            if (cCharAt != ' ' && cCharAt != '\t' && cCharAt != '-' && cCharAt != '/' && cCharAt != ':') {
                return isLatinLetter(cCharAt);
            }
            i2++;
        }
        return false;
    }

    private static int scanCustomNumberSpanEnd(String str, int i2, int i3) {
        int i4;
        int length = str.length();
        while (i3 < length) {
            char cCharAt = str.charAt(i3);
            if ((cCharAt != ':' && cCharAt != '/' && cCharAt != '-' && cCharAt != '.') || (i4 = i3 + 1) >= length || !isDigit(str.charAt(i4))) {
                break;
            }
            i3 = ArabicNumberHelper.scanDigitOrThousandsEnd(str, i4);
        }
        return i3;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static List<Segment> split(Context context, String str, String str2) {
        boolean z2;
        String string;
        String string2;
        boolean z3;
        byte b2;
        Context context2;
        boolean z4;
        int i2;
        NumberRoutingHelper.NumberSlot slot;
        Context context3 = context;
        ArrayList arrayList = new ArrayList();
        if (str != null && !str.isEmpty()) {
            int i3 = 1;
            if (context3 != null) {
                try {
                    SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
                    z2 = defaultSharedPreferences.getBoolean("use_bilingual", true);
                    try {
                        z3 = defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true);
                        try {
                            string = defaultSharedPreferences.getString("voice_for_numbers", "context_auto");
                            try {
                                string2 = defaultSharedPreferences.getString("voice_for_emojis", "context_auto");
                                try {
                                    if (!"context_auto".equalsIgnoreCase(string)) {
                                        String strResolveEngineVoiceName = VoiceCatalog.resolveEngineVoiceName(context3, string);
                                        string = strResolveEngineVoiceName != null ? strResolveEngineVoiceName : "context_auto";
                                    }
                                    if (!"context_auto".equalsIgnoreCase(string2)) {
                                        String strResolveEngineVoiceName2 = VoiceCatalog.resolveEngineVoiceName(context3, string2);
                                        string2 = strResolveEngineVoiceName2 != null ? strResolveEngineVoiceName2 : "context_auto";
                                    }
                                } catch (Throwable th) {
                                }
                            } catch (Throwable th2) {
                            }
                        } catch (Throwable th3) {
                            string = "context_auto";
                            string2 = string;
                        }
                    } catch (Throwable th4) {
                        string = "context_auto";
                        string2 = string;
                        z3 = true;
                    }
                } catch (Throwable th5) {
                    string = "context_auto";
                    string2 = string;
                    z2 = true;
                    z3 = true;
                }
            } else {
                string = "context_auto";
                string2 = string;
                z2 = true;
                z3 = true;
            }
            String strResolveVoice = (str2 == null || str2.isEmpty()) ? VoiceSelectorHelper.resolveVoice(context3, null) : str2;
            String strResolveSecondaryVoice = VoiceSelectorHelper.resolveSecondaryVoice(context);
            if (strResolveSecondaryVoice == null || strResolveSecondaryVoice.isEmpty()) {
                strResolveSecondaryVoice = strResolveVoice;
                z2 = false;
            }
            int iFindInitialScript = findInitialScript(str);
            if (PausePunctuationHelper.shouldPreferSecondaryEmoji(str)) {
                iFindInitialScript = 2;
            }
            StringBuilder sb = new StringBuilder(str.length());
            int length = str.length();
            byte b3 = -1;
            int i4 = 0;
            while (i4 < length) {
                int iFindEmojiRunEnd = EmojiPipelineHelper.findEmojiRunEnd(str, i4);
                if (iFindEmojiRunEnd > i4) {
                    String strSubstring = str.substring(i4, iFindEmojiRunEnd);
                    if (!z3) {
                        if (sb.length() > 0 && sb.charAt(sb.length() - i3) != ' ') {
                            sb.append(' ');
                        }
                        iFindEmojiRunEnd = iFindEmojiRunEnd;
                        length = length;
                        b2 = b3;
                    } else if (!"context_auto".equalsIgnoreCase(string2)) {
                        iFindEmojiRunEnd = iFindEmojiRunEnd;
                        byte b4 = b3;
                        if (sb.length() > 0) {
                            boolean z5 = b4 != 2;
                            arrayList.add(new Segment(z5, sb.toString(), z5 ? strResolveVoice : strResolveSecondaryVoice));
                            sb.setLength(0);
                        }
                        arrayList.add(new Segment(VoiceCatalog.isArabicVoice(context3, string2), strSubstring, string2));
                        b2 = -1;
                    } else if (iFindInitialScript == 2 && z2) {
                        if (b3 == 1 && sb.length() > 0) {
                            arrayList.add(new Segment(true, sb.toString(), strResolveVoice));
                            sb.setLength(0);
                        }
                        sb.append(strSubstring);
                        length = length;
                        b2 = 2;
                    } else {
                        iFindEmojiRunEnd = iFindEmojiRunEnd;
                        if (b3 == 2 && sb.length() > 0) {
                            arrayList.add(new Segment(false, sb.toString(), strResolveSecondaryVoice));
                            sb.setLength(0);
                        }
                        sb.append(DictionaryManager.replaceEmojis(strSubstring));
                        length = length;
                        b2 = 1;
                    }
                    z3 = z3;
                    i4 = iFindEmojiRunEnd;
                } else {
                    length = length;
                    b2 = b3;
                    boolean z6 = z3;
                    char cCharAt = str.charAt(i4);
                    if (cCharAt < 61440 || cCharAt > 63487 || (slot = NumberRoutingHelper.getSlot(cCharAt)) == null) {
                        String str3 = string2;
                        if (isDigit(cCharAt)) {
                            int iScanDigitOrThousandsEnd = ArabicNumberHelper.scanDigitOrThousandsEnd(str, i4);
                            if (!"context_auto".equalsIgnoreCase(string)) {
                                iScanDigitOrThousandsEnd = scanCustomNumberSpanEnd(str, i4, iScanDigitOrThousandsEnd);
                            }
                            String strSubstring2 = str.substring(i4, iScanDigitOrThousandsEnd);
                            if (!"context_auto".equalsIgnoreCase(string)) {
                                if (!strResolveSecondaryVoice.equalsIgnoreCase(string)) {
                                    if (strResolveVoice.equalsIgnoreCase(string)) {
                                        context2 = context;
                                        if (VoiceCatalog.isArabicVoice(context2, string)) {
                                            if (b2 == 2 && sb.length() > 0) {
                                                arrayList.add(new Segment(false, sb.toString(), strResolveSecondaryVoice));
                                                sb.setLength(0);
                                            }
                                            sb.append(strSubstring2);
                                            b2 = 1;
                                        }
                                        i4 = iScanDigitOrThousandsEnd;
                                    } else {
                                        context2 = context;
                                    }
                                    if (sb.length() > 0) {
                                        boolean z7 = b2 != 2;
                                        arrayList.add(new Segment(z7, sb.toString(), z7 ? strResolveVoice : strResolveSecondaryVoice));
                                        sb.setLength(0);
                                    }
                                    boolean zIsArabicVoice = VoiceCatalog.isArabicVoice(context2, string);
                                    if (!zIsArabicVoice) {
                                        strSubstring2 = toAsciiDigits(strSubstring2);
                                    }
                                    arrayList.add(new Segment(zIsArabicVoice, strSubstring2, string));
                                } else if (b2 == 2) {
                                    sb.append(toAsciiDigits(strSubstring2));
                                } else {
                                    if (sb.length() > 0) {
                                        boolean z8 = b2 != 2;
                                        arrayList.add(new Segment(z8, sb.toString(), z8 ? strResolveVoice : strResolveSecondaryVoice));
                                        z4 = false;
                                        sb.setLength(0);
                                    } else {
                                        z4 = false;
                                    }
                                    arrayList.add(new Segment(z4, toAsciiDigits(strSubstring2), strResolveSecondaryVoice));
                                    context2 = context;
                                }
                                b2 = -1;
                                i4 = iScanDigitOrThousandsEnd;
                            } else if (z2 && (iFindInitialScript == 2 || nextWordIsLatin(str, iScanDigitOrThousandsEnd))) {
                                if (b2 == 1 && sb.length() > 0) {
                                    arrayList.add(new Segment(true, sb.toString(), strResolveVoice));
                                    sb.setLength(0);
                                }
                                sb.append(toAsciiDigits(strSubstring2));
                                b2 = 2;
                            } else {
                                if (b2 == 2 && sb.length() > 0) {
                                    arrayList.add(new Segment(false, sb.toString(), strResolveSecondaryVoice));
                                    sb.setLength(0);
                                }
                                sb.append(strSubstring2);
                                b2 = 1;
                            }
                            context2 = context;
                            i4 = iScanDigitOrThousandsEnd;
                        } else {
                            context2 = context;
                            if (cCharAt < 59392 || cCharAt > 61439) {
                                if (isArabicChar(cCharAt)) {
                                    if (b2 == 2 && sb.length() > 0) {
                                        arrayList.add(new Segment(false, sb.toString(), strResolveSecondaryVoice));
                                        sb.setLength(0);
                                    }
                                    sb.append(cCharAt);
                                    i4++;
                                    i2 = 1;
                                    b2 = 1;
                                    iFindInitialScript = 1;
                                } else {
                                    if (isLatinLetter(cCharAt)) {
                                        i2 = 1;
                                        if (z2) {
                                            if (b2 == 1 && sb.length() > 0) {
                                                arrayList.add(new Segment(true, sb.toString(), strResolveVoice));
                                                sb.setLength(0);
                                            }
                                            b2 = 2;
                                            iFindInitialScript = 2;
                                        }
                                        sb.append(cCharAt);
                                        i4++;
                                    } else {
                                        i2 = 1;
                                    }
                                    sb.append(cCharAt);
                                    i4++;
                                }
                                z3 = z6;
                                length = length;
                                b3 = b2;
                                i3 = i2;
                                context3 = context2;
                                string2 = str3;
                            } else {
                                UserDictEngine.ProtectedReplacement slot2 = UserDictEngine.getSlot(cCharAt);
                                if (slot2 != null) {
                                    if (slot2.hasArabicLetters || slot2.hasArabicDiacritics) {
                                        if (b2 == 2 && sb.length() > 0) {
                                            arrayList.add(new Segment(false, sb.toString(), strResolveSecondaryVoice));
                                            sb.setLength(0);
                                        }
                                        b2 = 1;
                                        iFindInitialScript = 1;
                                    } else if (z2 && hasLatin(slot2.replacement)) {
                                        if (b2 == 1 && sb.length() > 0) {
                                            arrayList.add(new Segment(true, sb.toString(), strResolveVoice));
                                            sb.setLength(0);
                                        }
                                        b2 = 2;
                                        iFindInitialScript = 2;
                                    }
                                }
                                sb.append(cCharAt);
                                i4++;
                            }
                        }
                        context3 = context2;
                        z3 = z6;
                        string2 = str3;
                    } else {
                        if (sb.length() > 0) {
                            boolean z9 = b2 != 2;
                            arrayList.add(new Segment(z9, sb.toString(), z9 ? strResolveVoice : strResolveSecondaryVoice));
                            sb.setLength(0);
                        }
                        arrayList.add(new Segment(slot.isArabic, String.valueOf(cCharAt), slot.voice));
                        i4++;
                        context3 = context;
                        z3 = z6;
                        string2 = string2;
                        length = length;
                        i3 = 1;
                        b3 = -1;
                    }
                }
                length = length;
                b3 = b2;
                i3 = 1;
            }
            int i5 = i3;
            byte b5 = b3;
            if (sb.length() > 0) {
                boolean z10 = b5 != 2 ? i5 : 0;
                String string3 = sb.toString();
                if (z10 == 0) {
                    strResolveVoice = strResolveSecondaryVoice;
                }
                arrayList.add(new Segment(z10, string3, strResolveVoice));
            }
        }
        return arrayList;
    }

    public static List<Segment> splitByScript(String str) {
        return split(null, str, "Zayd");
    }

    public static String toAsciiDigits(String str) {
        if (str == null) {
            return null;
        }
        char[] charArray = str.toCharArray();
        for (int i2 = 0; i2 < charArray.length; i2++) {
            char c2 = charArray[i2];
            if (c2 >= 1632 && c2 <= 1641) {
                charArray[i2] = (char) ((c2 - 1632) + 48);
            } else if (c2 >= 1776 && c2 <= 1785) {
                charArray[i2] = (char) ((c2 - 1776) + 48);
            }
        }
        return new String(charArray);
    }
}
