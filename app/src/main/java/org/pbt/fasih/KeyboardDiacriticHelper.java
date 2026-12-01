package org.pbt.fasih;

import java.text.Normalizer;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class KeyboardDiacriticHelper {
    private static final char DOTTED_CIRCLE = 9676;
    private static final Map<Character, String> EXTRA_DIACRITICS;
    private static final Pattern PAT_END_COMMA_TOKEN;
    private static final Pattern PAT_LEADING_COMMA_TOKEN;
    private static final Pattern PAT_LEADING_ORPHAN_DIAC;
    private static final Pattern PAT_LEADING_PUNCT_BEFORE_SPACE;
    private static final Pattern PAT_LEADING_SEPARATOR_COMMA;
    private static final Pattern PAT_LEADING_TOKEN_BEFORE_COMMA_OR_NL;
    private static final Pattern PAT_MID_COMMA_TOKEN;
    private static final char SHADDA = 1617;
    private static final char TATWEEL = 1600;

    static {
        HashMap map = new HashMap();
        map.put(Character.valueOf(TATWEEL), "كَشِيدَةٌ");
        map.put((char) 1611, "تَنْوِينُ فَتْحٍ");
        map.put((char) 1612, "تَنْوِينُ ضَمٍّ");
        map.put((char) 1613, "تَنْوِينُ كَسْرٍ");
        map.put((char) 1614, "فَتْحَةٌ");
        map.put((char) 1615, "ضَمَّةٌ");
        map.put((char) 1616, "كَسْرَةٌ");
        map.put(Character.valueOf(SHADDA), "شَدَّةٌ");
        map.put((char) 1618, "سُكُونٌ");
        map.put((char) 1619, "مَدَّةٌ");
        map.put((char) 1620, "هَمْزَةٌ عُلْيَا");
        map.put((char) 1621, "هَمْزَةٌ سُفْلَى");
        map.put((char) 1622, "أَلِفٌ خَنْجَرِيَّةٌ سُفْلَى");
        map.put((char) 1623, "ضَمَّةٌ مَقْلُوبَةٌ");
        map.put((char) 1624, "نُونُ غُنَّةٍ");
        map.put((char) 1625, "فَتْحَةٌ مَائِلَةٌ");
        map.put((char) 1626, "حَرَكَةٌ مَائِلَةٌ");
        map.put((char) 1627, "حَرَكَةٌ مَقْلُوبَةٌ");
        map.put((char) 1628, "إِمَالَةٌ");
        map.put((char) 1629, "ضَمَّةٌ مَعْكُوسَةٌ");
        map.put((char) 1630, "فَتْحَةٌ بِنُقْطَتَيْنِ");
        map.put((char) 1631, "هَمْزَةُ وَصْلٍ سُفْلَى");
        map.put((char) 1648, "أَلِفٌ خَنْجَرِيَّةٌ");
        map.put((char) 1560, "فَتْحَةٌ صَغِيرَةٌ");
        map.put((char) 1561, "ضَمَّةٌ صَغِيرَةٌ");
        map.put((char) 1562, "كَسْرَةٌ صَغِيرَةٌ");
        EXTRA_DIACRITICS = Collections.unmodifiableMap(map);
        PAT_LEADING_ORPHAN_DIAC = Pattern.compile("(^|[\\s\\u00A0\\u060C,.;\\u061B:!?()\\[\\]{}\"\\u00AB\\u00BB\\n\\u200E\\u200F])([\\u200B-\\u200F\\u061C\\uFEFF\\u25CC\\u25CB\\u25EF\\u25A1\\u25A2\\u0640]*[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]+)(?=$|[\\s\\u00A0\\u060C,.;\\u061B:!?()\\[\\]{}\"\\u00AB\\u00BB\\n\\u200E\\u200F])");
        PAT_LEADING_TOKEN_BEFORE_COMMA_OR_NL = Pattern.compile("^([\\s\\u00A0\\u200B-\\u200F\\uFEFF\\u061C]*)([^\\s\\u060C,]+?)(?=[\\u200B-\\u200F\\uFEFF\\u061C]*(?:\\s*[\\u060C,]\\s*|\\s*\\n|$))");
        PAT_LEADING_COMMA_TOKEN = Pattern.compile("^([\\s\\u00A0\\u200B-\\u200F\\uFEFF\\u061C]*)([\\u060C,])(?=[\\u200B-\\u200F\\uFEFF\\u061C]*\\s*[\\u060C,]\\s+\\S)");
        PAT_LEADING_SEPARATOR_COMMA = Pattern.compile("^([\\s\\u00A0\\u200B-\\u200F\\uFEFF\\u061C]*)[\\u060C,]\\s+(?=[^\\s\\u060C,])");
        PAT_LEADING_PUNCT_BEFORE_SPACE = Pattern.compile("^([\\s\\u00A0\\u200B-\\u200F\\uFEFF\\u061C]*)([\\u061F?!\\u2026+=@#%&_~^`|\\\\/<>()\\[\\]{}\\u00AB\\u00BB\"'\\u0640]|\\.\\.\\.)(?=[\\u200B-\\u200F\\uFEFF\\u061C]*\\s+\\S)");
        PAT_MID_COMMA_TOKEN = Pattern.compile("([\\u060C,]\\s+)([^\\s\\u060C,]+)(?=\\s*[\\u060C,])");
        PAT_END_COMMA_TOKEN = Pattern.compile("([\\u060C,]\\s+)([^\\s\\u060C,]+)(?=\\s*$)");
    }

    private KeyboardDiacriticHelper() {
    }

    public static String expandInSsmlOrContext(String str) {
        String strExpandSsmlSegment;
        if (str == null || str.isEmpty()) {
            return str;
        }
        if (str.indexOf(60) < 0 || str.indexOf(62) <= str.indexOf(60) || !(str.contains("<speak") || str.contains("<prosody") || str.contains("<say-as"))) {
            return expandStandaloneMarksInContext(str);
        }
        StringBuilder sb = new StringBuilder(str.length() + 24);
        int length = str.length();
        int i2 = 0;
        while (i2 < length) {
            int iIndexOf = str.indexOf(60, i2);
            if (iIndexOf < 0) {
                strExpandSsmlSegment = expandSsmlSegment(str.substring(i2));
            } else {
                if (iIndexOf > i2) {
                    sb.append(expandSsmlSegment(str.substring(i2, iIndexOf)));
                }
                int iIndexOf2 = str.indexOf(62, iIndexOf);
                if (iIndexOf2 < 0) {
                    strExpandSsmlSegment = str.substring(iIndexOf);
                } else {
                    i2 = iIndexOf2 + 1;
                    sb.append((CharSequence) str, iIndexOf, i2);
                }
            }
            sb.append(strExpandSsmlSegment);
            break;
        }
        return sb.toString();
    }

    private static String expandSsmlSegment(String str) {
        if (str == null || str.trim().isEmpty()) {
            return str;
        }
        String singleCharName = ArabicTextNormalizer.getSingleCharName(str);
        return (singleCharName == null || singleCharName.isEmpty()) ? expandStandaloneMarksInContext(str) : singleCharName;
    }

    public static String expandStandaloneMarksInContext(String str) {
        StringBuilder sbAppend;
        int iEnd;
        String strResolveNonLetterMarkName;
        StringBuilder sb;
        StringBuilder sbAppend2;
        String strResolveNonLetterMarkName2;
        String strGroup;
        if (str == null || str.isEmpty()) {
            return str;
        }
        Matcher matcher = PAT_LEADING_COMMA_TOKEN.matcher(str);
        if (matcher.find()) {
            String strResolveNonLetterMarkName3 = resolveNonLetterMarkName(matcher.group(2));
            if (strResolveNonLetterMarkName3 != null) {
                sbAppend = new StringBuilder().append(matcher.group(1)).append(strResolveNonLetterMarkName3);
                iEnd = matcher.end(2);
                str = sbAppend.append(str.substring(iEnd)).toString();
            }
        } else {
            Matcher matcher2 = PAT_LEADING_SEPARATOR_COMMA.matcher(str);
            if (matcher2.find()) {
                sbAppend = new StringBuilder().append(matcher2.group(1));
                iEnd = matcher2.end();
                str = sbAppend.append(str.substring(iEnd)).toString();
            }
        }
        Matcher matcher3 = PAT_LEADING_TOKEN_BEFORE_COMMA_OR_NL.matcher(str);
        if (matcher3.find()) {
            String strResolveNonLetterMarkName4 = resolveNonLetterMarkName(matcher3.group(2));
            if (strResolveNonLetterMarkName4 != null) {
                sbAppend2 = new StringBuilder().append(matcher3.group(1)).append(strResolveNonLetterMarkName4);
                str = sbAppend2.append(str.substring(matcher3.end(2))).toString();
            } else {
                matcher3 = PAT_LEADING_PUNCT_BEFORE_SPACE.matcher(str);
                if (matcher3.find() && (strResolveNonLetterMarkName = resolveNonLetterMarkName(matcher3.group(2))) != null) {
                    sb = new StringBuilder();
                    sbAppend2 = sb.append(matcher3.group(1)).append(strResolveNonLetterMarkName).append("،");
                    str = sbAppend2.append(str.substring(matcher3.end(2))).toString();
                }
            }
        } else {
            matcher3 = PAT_LEADING_PUNCT_BEFORE_SPACE.matcher(str);
            if (matcher3.find() && (strResolveNonLetterMarkName = resolveNonLetterMarkName(matcher3.group(2))) != null) {
                sb = new StringBuilder();
                sbAppend2 = sb.append(matcher3.group(1)).append(strResolveNonLetterMarkName).append("،");
                str = sbAppend2.append(str.substring(matcher3.end(2))).toString();
            }
        }
        Matcher matcher4 = PAT_LEADING_ORPHAN_DIAC.matcher(str);
        if (matcher4.find()) {
            StringBuffer stringBuffer = new StringBuffer(str.length() + 16);
            do {
                String strGroup2 = matcher4.group(1);
                String strResolveNonLetterMarkName5 = resolveNonLetterMarkName(matcher4.group(2));
                if (strResolveNonLetterMarkName5 == null) {
                    strGroup = matcher4.group(0);
                } else {
                    int iEnd2 = matcher4.end();
                    strGroup = strGroup2 + strResolveNonLetterMarkName5 + (iEnd2 < str.length() && str.charAt(iEnd2) != 1548 && str.charAt(iEnd2) != ',' && str.charAt(iEnd2) != '\n' ? "،" : "");
                }
                matcher4.appendReplacement(stringBuffer, Matcher.quoteReplacement(strGroup));
            } while (matcher4.find());
            matcher4.appendTail(stringBuffer);
            str = stringBuffer.toString();
        }
        Matcher matcher5 = PAT_MID_COMMA_TOKEN.matcher(str);
        if (matcher5.find()) {
            StringBuffer stringBuffer2 = new StringBuffer(str.length() + 16);
            do {
                String strResolveNonLetterMarkName6 = resolveNonLetterMarkName(matcher5.group(2));
                matcher5.appendReplacement(stringBuffer2, Matcher.quoteReplacement(strResolveNonLetterMarkName6 != null ? matcher5.group(1) + strResolveNonLetterMarkName6 : matcher5.group(0)));
            } while (matcher5.find());
            matcher5.appendTail(stringBuffer2);
            str = stringBuffer2.toString();
        }
        Matcher matcher6 = PAT_END_COMMA_TOKEN.matcher(str);
        return (!matcher6.find() || (strResolveNonLetterMarkName2 = resolveNonLetterMarkName(matcher6.group(2))) == null) ? str : str.substring(0, matcher6.start(2)) + strResolveNonLetterMarkName2 + str.substring(matcher6.end(2));
    }

    public static boolean isArabicDiacriticOrMark(char c2) {
        return c2 == 1600 || c2 == 1648 || (c2 >= 1552 && c2 <= 1562) || ((c2 >= 1611 && c2 <= 1631) || (c2 >= 1750 && c2 <= 1773));
    }

    private static boolean isInvisibleOrSpace(char c2) {
        if (Character.isWhitespace(c2) || c2 == 160 || c2 == 173 || c2 == 1564 || c2 == 65279 || c2 == 65038 || c2 == 65039) {
            return true;
        }
        if (c2 >= 8203 && c2 <= 8207) {
            return true;
        }
        if (c2 < 8234 || c2 > 8238) {
            return c2 >= 8288 && c2 <= 8297;
        }
        return true;
    }

    private static boolean isPlaceholderCarrier(char c2) {
        return c2 == 9676 || c2 == 9675 || c2 == 9711 || c2 == 9633 || c2 == 9634;
    }

    private static String lookupDirect(String str, Map<String, String> map, Map<String, String> map2, Map<String, String> map3) {
        String str2;
        if (str != null && !str.isEmpty()) {
            if (map3 != null && map3.containsKey(str)) {
                str2 = map3.get(str);
            } else if (map != null && map.containsKey(str)) {
                str2 = map.get(str);
            } else if (map2 != null && map2.containsKey(str)) {
                str2 = map2.get(str);
            }
            return str2;
        }
        return null;
    }

    private static String nameShaddaCombo(char c2) {
        switch (c2) {
            case 1611:
                return "شَدَّةٌ مَعَ تَنْوِينِ فَتْحٍ";
            case 1612:
                return "شَدَّةٌ مَعَ تَنْوِينِ ضَمٍّ";
            case 1613:
                return "شَدَّةٌ مَعَ تَنْوِينِ كَسْرٍ";
            case 1614:
                return "شَدَّةٌ مَفْتُوحَةٌ";
            case 1615:
                return "شَدَّةٌ مَضْمُومَةٌ";
            case 1616:
                return "شَدَّةٌ مَكْسُورَةٌ";
            default:
                return null;
        }
    }

    private static String nameSingleMark(char c2, Map<String, String> map, Map<String, String> map2) {
        String str;
        String strValueOf = String.valueOf(c2);
        if (map2 == null || !map2.containsKey(strValueOf)) {
            str = (map == null || !map.containsKey(strValueOf)) ? EXTRA_DIACRITICS.get(Character.valueOf(c2)) : map.get(strValueOf);
        } else {
            str = map2.get(strValueOf);
        }
        return str;
    }

    public static String resolveDiacriticOrPlaceholder(String str, Map<String, String> map, Map<String, String> map2, Map<String, String> map3) {
        String strLookupDirect;
        if (str == null || str.isEmpty()) {
            return null;
        }
        String strStripInvisible = stripInvisible(str);
        if (strStripInvisible.isEmpty()) {
            return null;
        }
        String strLookupDirect2 = lookupDirect(strStripInvisible, map, map2, map3);
        if (strLookupDirect2 != null) {
            return strLookupDirect2;
        }
        String strNormalize = Normalizer.normalize(strStripInvisible, Normalizer.Form.NFC);
        if (!strNormalize.equals(strStripInvisible) && (strLookupDirect = lookupDirect(strNormalize, map, map2, map3)) != null) {
            return strLookupDirect;
        }
        boolean z2 = strStripInvisible.indexOf(9676) >= 0;
        StringBuilder sb = new StringBuilder(strStripInvisible.length());
        for (int i2 = 0; i2 < strStripInvisible.length(); i2++) {
            char cCharAt = strStripInvisible.charAt(i2);
            if (!isPlaceholderCarrier(cCharAt)) {
                sb.append(cCharAt);
            }
        }
        String string = sb.toString();
        if (string.isEmpty()) {
            if (z2) {
                return "دَائِرَةٌ مُنَقَّطَةٌ";
            }
            return null;
        }
        String strLookupDirect3 = lookupDirect(string, map, map2, map3);
        if (strLookupDirect3 != null) {
            return strLookupDirect3;
        }
        for (int i3 = 0; i3 < string.length(); i3++) {
            if (!isArabicDiacriticOrMark(string.charAt(i3))) {
                return null;
            }
        }
        String strReplace = string.replace(String.valueOf(TATWEEL), "");
        if (strReplace.isEmpty()) {
            return nameSingleMark(TATWEEL, map, map3);
        }
        String strLookupDirect4 = lookupDirect(strReplace, map, map2, map3);
        if (strLookupDirect4 != null) {
            return strLookupDirect4;
        }
        if (strReplace.length() == 1) {
            return nameSingleMark(strReplace.charAt(0), map, map3);
        }
        if (strReplace.length() == 2) {
            char cCharAt2 = strReplace.charAt(0);
            char cCharAt3 = strReplace.charAt(1);
            if (cCharAt2 == 1617 || cCharAt3 == 1617) {
                if (cCharAt2 == 1617) {
                    cCharAt2 = cCharAt3;
                }
                String strNameShaddaCombo = nameShaddaCombo(cCharAt2);
                if (strNameShaddaCombo != null) {
                    return strNameShaddaCombo;
                }
            }
        }
        StringBuilder sb2 = new StringBuilder();
        for (int i4 = 0; i4 < strReplace.length(); i4++) {
            String strNameSingleMark = nameSingleMark(strReplace.charAt(i4), map, map3);
            if (strNameSingleMark == null) {
                return null;
            }
            if (sb2.length() > 0) {
                sb2.append(' ');
            }
            sb2.append(strNameSingleMark);
        }
        return sb2.toString();
    }

    private static String resolveNonLetterMarkName(String str) {
        if (str != null && !str.isEmpty()) {
            String strStripInvisible = stripInvisible(str);
            if (strStripInvisible.isEmpty()) {
                return null;
            }
            int iCharCount = 0;
            while (iCharCount < strStripInvisible.length()) {
                int iCodePointAt = Character.codePointAt(strStripInvisible, iCharCount);
                if (iCodePointAt != 1600 && Character.isLetterOrDigit(iCodePointAt)) {
                    return null;
                }
                iCharCount += Character.charCount(iCodePointAt);
            }
            if ("۔".equals(strStripInvisible)) {
                return "نُقْطَةٌ";
            }
            String singleCharName = ArabicTextNormalizer.getSingleCharName(strStripInvisible);
            if (singleCharName != null && !singleCharName.isEmpty()) {
                return singleCharName;
            }
            if (strStripInvisible.length() >= 2 && strStripInvisible.length() <= 3) {
                if (!"-".equals(strStripInvisible.substring(0, 1)) && !"=".equals(strStripInvisible.substring(0, 1)) && !"/".equals(strStripInvisible.substring(0, 1))) {
                    char cCharAt = strStripInvisible.charAt(0);
                    for (int i2 = 1; i2 < strStripInvisible.length(); i2++) {
                        if (strStripInvisible.charAt(i2) == cCharAt) {
                        }
                    }
                    return ArabicTextNormalizer.getSingleCharName(String.valueOf(cCharAt));
                }
            }
        }
        return null;
    }

    private static String stripInvisible(String str) {
        StringBuilder sb = new StringBuilder(str.length());
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (!isInvisibleOrSpace(cCharAt)) {
                sb.append(cCharAt);
            }
        }
        return sb.toString();
    }
}
