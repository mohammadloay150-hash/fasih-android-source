package org.pbt.fasih;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class ArabicCurrencyHelper {
    private static final String WORD_LEFT_BOUNDARY = "(?<![A-Za-z0-9_\\u0621-\\u064A\\u064B-\\u065F\\u0670\\u0671])";
    private static final String WORD_RIGHT_BOUNDARY = "(?![A-Za-z0-9_\\u0621-\\u064A\\u064B-\\u065F\\u0660-\\u0669\\u0670\\u0671\\u06F0-\\u06F9])";
    private static volatile Pattern patPost;
    private static volatile Pattern patPre;
    private static volatile Pattern patStandaloneDotted;
    private static final Set<String> AMBIGUOUS_PRE_CODES = new HashSet();
    private static final Map<String, String> ALL_CURRENCIES = new LinkedHashMap();
    private static final Map<String, String> PRE_CURRENCIES = new LinkedHashMap();
    private static final Map<String, String> STANDALONE_DOTTED = new LinkedHashMap();
    private static volatile int lastDictCurrencyCount = -1;

    public static final class CurrencyMatch {
        public final String amountRaw;
        public final int end;
        public final int start;
        public final String unitArabic;

        public CurrencyMatch(int i2, int i3, String str, String str2) {
            this.start = i2;
            this.end = i3;
            this.amountRaw = str;
            this.unitArabic = str2;
        }
    }

    static {
        Collections.addAll(AMBIGUOUS_PRE_CODES, "TRY", "MAD");
        seedStandaloneDotted();
        rebuildPatterns(Collections.emptyMap());
    }

    private ArabicCurrencyHelper() {
    }

    private static String applyPost(String str, Pattern pattern) {
        Matcher matcher = pattern.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        do {
            String strGroup = matcher.group(1);
            String str2 = ALL_CURRENCIES.get(matcher.group(2));
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(str2 != null ? ArabicNumberHelper.amountWords(strGroup, str2) : matcher.group(0)));
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static String applyPre(String str, Pattern pattern) {
        Matcher matcher = pattern.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        do {
            String strGroup = matcher.group(1);
            String strGroup2 = matcher.group(2);
            String str2 = PRE_CURRENCIES.get(strGroup);
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(str2 != null ? ArabicNumberHelper.amountWords(strGroup2, str2) : matcher.group(0)));
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static String applyStandaloneDotted(String str, Pattern pattern) {
        Matcher matcher = pattern.matcher(str);
        if (!matcher.find()) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        do {
            String strGroup = STANDALONE_DOTTED.get(matcher.group(1));
            if (strGroup == null) {
                strGroup = matcher.group(0);
            }
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(strGroup));
        } while (matcher.find());
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static Pattern compilePostPattern(List<String> list) {
        StringBuilder sb = new StringBuilder(list.size() * 12);
        for (int i2 = 0; i2 < list.size(); i2++) {
            if (i2 > 0) {
                sb.append('|');
            }
            String str = list.get(i2);
            sb.append(Pattern.quote(str));
            if (isWordChar(str.charAt(str.length() - 1))) {
                sb.append(WORD_RIGHT_BOUNDARY);
            }
        }
        return Pattern.compile("(?<!\\d)(?<!\\d[.,\\u060c\\u066b\\u066c])((?:\\d{1,3}(?:[,\\u066c]\\d{3}){2,}|[1-9]\\d{0,2}[,\\u066c]\\d{3})(?:\\.\\d+)?|\\d+(?:[.,\\u060c\\u066b]\\d+)?)\\s*(" + ((Object) sb) + ")(?!\\d)");
    }

    private static Pattern compilePrePattern(List<String> list) {
        StringBuilder sb = new StringBuilder(list.size() * 10);
        for (int i2 = 0; i2 < list.size(); i2++) {
            if (i2 > 0) {
                sb.append('|');
            }
            String str = list.get(i2);
            if (isWordChar(str.charAt(0))) {
                sb.append(WORD_LEFT_BOUNDARY);
            }
            sb.append(Pattern.quote(str));
        }
        return Pattern.compile("(" + ((Object) sb) + ")\\s*" + ArabicNumberHelper.CURRENCY_NUMBER_CORE + ArabicNumberHelper.BOUNDARY_RIGHT);
    }

    private static Pattern compileStandaloneDottedPattern() {
        List<String> listSortLongestFirst = sortLongestFirst(STANDALONE_DOTTED.keySet());
        StringBuilder sb = new StringBuilder(listSortLongestFirst.size() * 10);
        for (int i2 = 0; i2 < listSortLongestFirst.size(); i2++) {
            if (i2 > 0) {
                sb.append('|');
            }
            String str = listSortLongestFirst.get(i2);
            sb.append(Pattern.quote(str));
            if (isWordChar(str.charAt(str.length() - 1))) {
                sb.append(WORD_RIGHT_BOUNDARY);
            }
        }
        return Pattern.compile("(?<![A-Za-z0-9_\\u0621-\\u064A\\u064B-\\u065F\\u0670\\u0671])(" + ((Object) sb) + ")");
    }

    private static void ensureUpToDate() {
        Map<String, String> currencies = DictionaryManager.getCurrencies();
        int size = 0;
        if ((currencies == null ? 0 : currencies.size()) != lastDictCurrencyCount) {
            synchronized (ArabicCurrencyHelper.class) {
                Map<String, String> currencies2 = DictionaryManager.getCurrencies();
                if (currencies2 != null) {
                    size = currencies2.size();
                }
                if (size != lastDictCurrencyCount) {
                    rebuildPatterns(currencies2);
                    lastDictCurrencyCount = size;
                }
            }
        }
    }

    public static List<CurrencyMatch> findCurrencyMatches(String str) {
        if (str == null || str.isEmpty()) {
            return Collections.emptyList();
        }
        ensureUpToDate();
        ArrayList arrayList = new ArrayList();
        boolean[] zArr = new boolean[str.length()];
        Pattern pattern = patPost;
        if (pattern != null) {
            Matcher matcher = pattern.matcher(str);
            while (matcher.find()) {
                String strGroup = matcher.group(1);
                String str2 = ALL_CURRENCIES.get(matcher.group(2));
                if (str2 != null && matcher.start() < matcher.end()) {
                    arrayList.add(new CurrencyMatch(matcher.start(), matcher.end(), strGroup, str2));
                    for (int iStart = matcher.start(); iStart < matcher.end(); iStart++) {
                        zArr[iStart] = true;
                    }
                }
            }
        }
        Pattern pattern2 = patPre;
        if (pattern2 != null) {
            Matcher matcher2 = pattern2.matcher(str);
            while (matcher2.find()) {
                int iStart2 = matcher2.start();
                int iEnd = matcher2.end();
                if (iStart2 < iEnd) {
                    int i2 = iStart2;
                    while (true) {
                        if (i2 >= iEnd) {
                            String str3 = PRE_CURRENCIES.get(matcher2.group(1));
                            String strGroup2 = matcher2.group(2);
                            if (str3 == null) {
                                break;
                            }
                            arrayList.add(new CurrencyMatch(iStart2, iEnd, strGroup2, str3));
                            while (iStart2 < iEnd) {
                                zArr[iStart2] = true;
                                iStart2++;
                            }
                            break;
                        }
                        if (zArr[i2]) {
                            break;
                        }
                        i2++;
                    }
                }
            }
        }
        if (arrayList.size() > 1) {
            Collections.sort(arrayList, new Comparator<CurrencyMatch>() { // from class: org.pbt.fasih.ArabicCurrencyHelper.1
                @Override // java.util.Comparator
                public int compare(CurrencyMatch currencyMatch, CurrencyMatch currencyMatch2) {
                    return Integer.compare(currencyMatch.start, currencyMatch2.start);
                }
            });
        }
        return arrayList;
    }

    private static boolean isAsciiUpperIso(String str) {
        if (str.length() != 3 && str.length() != 4) {
            return false;
        }
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt < 'A' || cCharAt > 'Z') {
                return false;
            }
        }
        return true;
    }

    private static boolean isCurrencySymbolToken(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (Character.getType(str.charAt(i2)) == 26) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPreCandidate(String str) {
        if (isCurrencySymbolToken(str) || "دُولاَر".equals(str) || "رِيَال سُعُودِي".equals(str) || "دِرْهَم إِمَارَاتِي".equals(str)) {
            return true;
        }
        return isAsciiUpperIso(str) && !AMBIGUOUS_PRE_CODES.contains(str);
    }

    private static boolean isWordChar(char c2) {
        return (c2 >= 'A' && c2 <= 'Z') || (c2 >= 'a' && c2 <= 'z') || ((c2 >= '0' && c2 <= '9') || c2 == '_' || ((c2 >= 1569 && c2 <= 1610) || ((c2 >= 1611 && c2 <= 1631) || c2 == 1648 || c2 == 1649)));
    }

    private static void putWithDot(Map<String, String> map, String str, String str2) {
        map.put(str, str2);
        map.put(str + ".", str2);
    }

    private static synchronized void rebuildPatterns(Map<String, String> map) {
        HashMap map2 = new HashMap();
        seedCuratedCurrencies(map2);
        if (map != null && !map.isEmpty()) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (entry.getKey() != null && !entry.getKey().trim().isEmpty() && entry.getValue() != null) {
                    map2.put(entry.getKey().trim(), entry.getValue().trim());
                }
            }
        }
        List<String> listSortLongestFirst = sortLongestFirst(map2.keySet());
        ALL_CURRENCIES.clear();
        PRE_CURRENCIES.clear();
        for (String str : listSortLongestFirst) {
            String str2 = (String) map2.get(str);
            ALL_CURRENCIES.put(str, str2);
            if (isPreCandidate(str)) {
                PRE_CURRENCIES.put(str, str2);
            }
        }
        patPost = compilePostPattern(listSortLongestFirst);
        patPre = PRE_CURRENCIES.isEmpty() ? null : compilePrePattern(new ArrayList(PRE_CURRENCIES.keySet()));
        patStandaloneDotted = compileStandaloneDottedPattern();
    }

    private static void seedCuratedCurrencies(Map<String, String> map) {
        map.put("$", "دُولَاراً");
        map.put("US$", "دُولَاراً أَمْرِيكِيّاً");
        map.put("CA$", "دُولَاراً كَنَدِيّاً");
        map.put("AU$", "دُولَاراً أُسْتُرَالِيّاً");
        map.put("£", "جُنَيْهاً");
        map.put("€", "يُورُو");
        map.put("¥", "يِين");
        map.put("₹", "رُوبِيَّةً هِنْدِيَّةً");
        map.put("₽", "رُوبْلاً رُوسِيّاً");
        map.put("₺", "لِيرَةً تُرْكِيَّةً");
        map.put("₪", "شِيكِلاً");
        map.put("₩", "وُوناً كُورِيّاً");
        map.put("₿", "بِيتْكُوين");
        map.put("R$", "رِيَالاً بَرَازِيلِيّاً");
        map.put("﷼", "رِيَالاً");
        map.put("USD", "دُولَاراً");
        map.put("EUR", "يُورُو");
        map.put("GBP", "جُنَيْهاً إِسْتِرْلِينِيّاً");
        map.put("JPY", "يِيناً يَابَانِيّاً");
        map.put("CNY", "يُوَاناً صِينِيّاً");
        map.put("CHF", "فَرَنْكاً سُوِيسْرِيّاً");
        map.put("CAD", "دُولَاراً كَنَدِيّاً");
        map.put("AUD", "دُولَاراً أُسْتُرَالِيّاً");
        map.put("TRY", "لِيرَةً تُرْكِيَّةً");
        map.put("RUB", "رُوبْلاً رُوسِيّاً");
        map.put("INR", "رُوبِيَّةً هِنْدِيَّةً");
        map.put("PKR", "رُوبِيَّةً بَاكِسْتَانِيَّةً");
        map.put("KRW", "وُوناً كُورِيّاً");
        map.put("BRL", "رِيَالاً بَرَازِيلِيّاً");
        map.put("ILS", "شِيكِلاً");
        map.put("BTC", "بِيتْكُوين");
        map.put("ETH", "إِيثِرْيُوم");
        map.put("USDT", "دُولَاراً رَقْمِيّاً");
        map.put("SAR", "رِيَالاً سَعُودِيّاً");
        putWithDot(map, "ر.س", "رِيَالاً سَعُودِيّاً");
        map.put("ريال سعودي", "رِيَالاً سَعُودِيّاً");
        map.put("رِيَال سُعُودِي", "رِيَالاً سَعُودِيّاً");
        map.put("YER", "رِيَالاً يَمَنِيّاً");
        putWithDot(map, "ر.ي", "رِيَالاً يَمَنِيّاً");
        map.put("ريال يمني", "رِيَالاً يَمَنِيّاً");
        map.put("AED", "دِرْهَماً إِمَارَاتِيّاً");
        putWithDot(map, "د.إ", "دِرْهَماً إِمَارَاتِيّاً");
        map.put("درهم إماراتي", "دِرْهَماً إِمَارَاتِيّاً");
        map.put("درهم اماراتي", "دِرْهَماً إِمَارَاتِيّاً");
        map.put("دِرْهَم إِمَارَاتِي", "دِرْهَماً إِمَارَاتِيّاً");
        map.put("دُولاَر", "دُولَاراً");
        map.put("EGP", "جُنَيْهاً مِصْرِيّاً");
        putWithDot(map, "ج.م", "جُنَيْهاً مِصْرِيّاً");
        map.put("جنيه مصري", "جُنَيْهاً مِصْرِيّاً");
        map.put("جنيها مصريا", "جُنَيْهاً مِصْرِيّاً");
        map.put("جنيهاً مصرياً", "جُنَيْهاً مِصْرِيّاً");
        map.put("جنيهًا مصريًا", "جُنَيْهاً مِصْرِيّاً");
        map.put("KWD", "دِينَاراً كُوَيْتِيّاً");
        putWithDot(map, "د.ك", "دِينَاراً كُوَيْتِيّاً");
        map.put("دينار كويتي", "دِينَاراً كُوَيْتِيّاً");
        map.put("QAR", "رِيَالاً قَطَرِيّاً");
        putWithDot(map, "ر.ق", "رِيَالاً قَطَرِيّاً");
        map.put("ريال قطري", "رِيَالاً قَطَرِيّاً");
        map.put("OMR", "رِيَالاً عُمَانِيّاً");
        putWithDot(map, "ر.ع", "رِيَالاً عُمَانِيّاً");
        map.put("ريال عماني", "رِيَالاً عُمَانِيّاً");
        map.put("BHD", "دِينَاراً بَحْرَيْنِيّاً");
        putWithDot(map, "د.ب", "دِينَاراً بَحْرَيْنِيّاً");
        map.put("دينار بحريني", "دِينَاراً بَحْرَيْنِيّاً");
        map.put("JOD", "دِينَاراً أُرْدُنِيّاً");
        putWithDot(map, "د.أ", "دِينَاراً أُرْدُنِيّاً");
        map.put("دينار أردني", "دِينَاراً أُرْدُنِيّاً");
        map.put("دينار اردني", "دِينَاراً أُرْدُنِيّاً");
        map.put("IQD", "دِينَاراً عِرَاقِيّاً");
        putWithDot(map, "د.ع", "دِينَاراً عِرَاقِيّاً");
        map.put("دينار عراقي", "دِينَاراً عِرَاقِيّاً");
        map.put("LBP", "لِيرَةً لُبْنَانِيَّةً");
        putWithDot(map, "ل.ل", "لِيرَةً لُبْنَانِيَّةً");
        map.put("ليرة لبنانية", "لِيرَةً لُبْنَانِيَّةً");
        map.put("SYP", "لِيرَةً سُورِيَّةً");
        putWithDot(map, "ل.س", "لِيرَةً سُورِيَّةً");
        map.put("ليرة سورية", "لِيرَةً سُورِيَّةً");
        map.put("MAD", "دِرْهَماً مَغْرِبِيّاً");
        putWithDot(map, "د.م", "دِرْهَماً مَغْرِبِيّاً");
        map.put("درهم مغربي", "دِرْهَماً مَغْرِبِيّاً");
        map.put("TND", "دِينَاراً تُونُسِيّاً");
        putWithDot(map, "د.ت", "دِينَاراً تُونُسِيّاً");
        map.put("دينار تونسي", "دِينَاراً تُونُسِيّاً");
        map.put("DZD", "دِينَاراً جَزَائِرِيّاً");
        putWithDot(map, "د.ج", "دِينَاراً جَزَائِرِيّاً");
        map.put("دينار جزائري", "دِينَاراً جَزَائِرِيّاً");
        map.put("LYD", "دِينَاراً لِيبِيّاً");
        putWithDot(map, "د.ل", "دِينَاراً لِيبِيّاً");
        map.put("دينار ليبي", "دِينَاراً لِيبِيّاً");
        map.put("SDG", "جُنَيْهاً سُودَانِيّاً");
        putWithDot(map, "ج.س", "جُنَيْهاً سُودَانِيّاً");
        map.put("جنيه سوداني", "جُنَيْهاً سُودَانِيّاً");
        map.put("MRU", "أُوقِيَّةً مُورِيتَانِيَّةً");
        putWithDot(map, "أ.م", "أُوقِيَّةً مُورِيتَانِيَّةً");
        map.put("أوقية موريتانية", "أُوقِيَّةً مُورِيتَانِيَّةً");
        map.put("اوقية موريتانية", "أُوقِيَّةً مُورِيتَانِيَّةً");
        map.put("أوقية", "أُوقِيَّةً");
        map.put("اوقية", "أُوقِيَّةً");
        map.put("DJF", "فَرَنْكاً جِيبُوتِيّاً");
        map.put("فرنك جيبوتي", "فَرَنْكاً جِيبُوتِيّاً");
        map.put("SOS", "شِلْناً صُومَالِيّاً");
        map.put("شلن صومالي", "شِلْناً صُومَالِيّاً");
        map.put("KMF", "فَرَنْكاً قُمَرِيّاً");
        map.put("فرنك قمري", "فَرَنْكاً قُمَرِيّاً");
        map.put("دولار أمريكي", "دُولَاراً أَمْرِيكِيّاً");
        map.put("دولار امريكي", "دُولَاراً أَمْرِيكِيّاً");
        map.put("دولار كندي", "دُولَاراً كَنَدِيّاً");
        map.put("دولار أسترالي", "دُولَاراً أُسْتُرَالِيّاً");
        map.put("دولار استرالي", "دُولَاراً أُسْتُرَالِيّاً");
        map.put("جنيه إسترليني", "جُنَيْهاً إِسْتِرْلِينِيّاً");
        map.put("جنيه استرليني", "جُنَيْهاً إِسْتِرْلِينِيّاً");
        map.put("ليرة تركية", "لِيرَةً تُرْكِيَّةً");
        map.put("فرنك سويسري", "فَرَنْكاً سُوِيسْرِيّاً");
        map.put("ين ياباني", "يِيناً يَابَانِيّاً");
        map.put("يوان صيني", "يُوَاناً صِينِيّاً");
        map.put("روبية هندية", "رُوبِيَّةً هِنْدِيَّةً");
        map.put("روبية باكستانية", "رُوبِيَّةً بَاكِسْتَانِيَّةً");
        map.put("روبل روسي", "رُوبْلاً رُوسِيّاً");
        map.put("وون كوري", "وُوناً كُورِيّاً");
        map.put("ريال برازيلي", "رِيَالاً بَرَازِيلِيّاً");
        map.put("ريال إيراني", "رِيَالاً إِيرَانِيّاً");
        map.put("ريال ايراني", "رِيَالاً إِيرَانِيّاً");
        map.put("تومان", "تُومَاناً");
        map.put("ريال", "رِيَالاً");
        map.put("ريالا", "رِيَالاً");
        map.put("ريالاً", "رِيَالاً");
        map.put("ريالًا", "رِيَالاً");
        map.put("ريالات", "رِيَالَاتٍ");
        map.put("ريالين", "رِيَالَيْنِ");
        map.put("دولار", "دُولَاراً");
        map.put("دولارا", "دُولَاراً");
        map.put("دولاراً", "دُولَاراً");
        map.put("دولارًا", "دُولَاراً");
        map.put("دولارات", "دُولَارَاتٍ");
        map.put("دولارين", "دُولَارَيْنِ");
        map.put("يورو", "يُورُو");
        map.put("يوروهات", "يُورُوهَاتٍ");
        map.put("جنيه", "جُنَيْهاً");
        map.put("جنيها", "جُنَيْهاً");
        map.put("جنيهاً", "جُنَيْهاً");
        map.put("جنيهًا", "جُنَيْهاً");
        map.put("جنيهات", "جُنَيْهَاتٍ");
        map.put("جنيهين", "جُنَيْهَيْنِ");
        map.put("دينار", "دِينَاراً");
        map.put("دينارا", "دِينَاراً");
        map.put("ديناراً", "دِينَاراً");
        map.put("دينارًا", "دِينَاراً");
        map.put("دنانير", "دَنَانِيرَ");
        map.put("دينارين", "دِينَارَيْنِ");
        map.put("درهم", "دِرْهَماً");
        map.put("درهما", "دِرْهَماً");
        map.put("درهماً", "دِرْهَماً");
        map.put("درهمًا", "دِرْهَماً");
        map.put("دراهم", "دَرَاهِمَ");
        map.put("درهمين", "دِرْهَمَيْنِ");
        map.put("ليرة", "لِيرَةً");
        map.put("ليرات", "لِيرَاتٍ");
        map.put("ليرتين", "لِيرَتَيْنِ");
        map.put("فرنك", "فَرَنْكاً");
        map.put("فرنكا", "فَرَنْكاً");
        map.put("فرنكاً", "فَرَنْكاً");
        map.put("فرنكات", "فَرَنْكَاتٍ");
        map.put("شيكل", "شِيكِلاً");
        map.put("شيقل", "شِيكِلاً");
        map.put("شيكلات", "شِيكِلَاتٍ");
        map.put("شواكل", "شَوَاكِلَ");
        map.put("ين", "يِين");
        map.put("يوان", "يُوَان");
        map.put("روبل", "رُوبْلاً");
        map.put("روبية", "رُوبِيَّةً");
        map.put("روبيات", "رُوبِيَّاتٍ");
        map.put("وون", "وُوناً");
        map.put("بيتكوين", "بِيتْكُوين");
        map.put("إيثريوم", "إِيثِرْيُوم");
        map.put("ايثريوم", "إِيثِرْيُوم");
        map.put("سنت", "سِنْتاً");
        map.put("سنتا", "سِنْتاً");
        map.put("سنتاً", "سِنْتاً");
        map.put("سنتات", "سِنْتَاتٍ");
        map.put("هللة", "هَلَلَةً");
        map.put("هللات", "هَلَلَاتٍ");
        map.put("فلس", "فَلْساً");
        map.put("فلسا", "فَلْساً");
        map.put("فلساً", "فَلْساً");
        map.put("فلوس", "فُلُوسٍ");
        map.put("قرش", "قِرْشاً");
        map.put("قرشا", "قِرْشاً");
        map.put("قرشاً", "قِرْشاً");
        map.put("قروش", "قُرُوشٍ");
        map.put("مليم", "مَلِّيماً");
        map.put("بيسة", "بَيْسَةً");
        map.put("بنس", "بِنْساً");
    }

    private static void seedStandaloneDotted() {
        putWithDot(STANDALONE_DOTTED, "ر.س", "رِيَال سُعُودِي");
        putWithDot(STANDALONE_DOTTED, "ر.ي", "رِيَال يَمَنِي");
        putWithDot(STANDALONE_DOTTED, "د.إ", "دِرْهَم إِمَارَاتِي");
        putWithDot(STANDALONE_DOTTED, "ج.م", "جُنَيْه مِصْرِي");
        putWithDot(STANDALONE_DOTTED, "د.ك", "دِينَار كُوَيْتِي");
        putWithDot(STANDALONE_DOTTED, "ر.ق", "رِيَال قَطَرِي");
        putWithDot(STANDALONE_DOTTED, "ر.ع", "رِيَال عُمَانِي");
        putWithDot(STANDALONE_DOTTED, "د.ب", "دِينَار بَحْرَيْنِي");
        putWithDot(STANDALONE_DOTTED, "د.أ", "دِينَار أُرْدُنِي");
        putWithDot(STANDALONE_DOTTED, "د.ع", "دِينَار عِرَاقِي");
        putWithDot(STANDALONE_DOTTED, "ل.ل", "لِيرَة لُبْنَانِيَّة");
        putWithDot(STANDALONE_DOTTED, "ل.س", "لِيرَة سُورِيَّة");
        putWithDot(STANDALONE_DOTTED, "د.م", "دِرْهَم مَغْرِبِي");
        putWithDot(STANDALONE_DOTTED, "د.ت", "دِينَار تُونُسِي");
        putWithDot(STANDALONE_DOTTED, "د.ج", "دِينَار جَزَائِرِي");
        putWithDot(STANDALONE_DOTTED, "د.ل", "دِينَار لِيبِي");
        putWithDot(STANDALONE_DOTTED, "ج.س", "جُنَيْه سُودَانِي");
        putWithDot(STANDALONE_DOTTED, "أ.م", "أُوقِيَّة مُورِيتَانِيَّة");
    }

    private static List<String> sortLongestFirst(Set<String> set) {
        ArrayList arrayList = new ArrayList(set);
        Collections.sort(arrayList, new Comparator<String>() { // from class: org.pbt.fasih.ArabicCurrencyHelper.2
            @Override // java.util.Comparator
            public int compare(String str, String str2) {
                int iCompare = Integer.compare(str2.length(), str.length());
                return iCompare != 0 ? iCompare : str.compareTo(str2);
            }
        });
        return arrayList;
    }

    public static String xCurrency(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        ensureUpToDate();
        String strApplyPost = applyPost(str, patPost);
        Pattern pattern = patPre;
        if (pattern != null) {
            strApplyPost = applyPre(strApplyPost, pattern);
        }
        Pattern pattern2 = patStandaloneDotted;
        return pattern2 != null ? applyStandaloneDotted(strApplyPost, pattern2) : strApplyPost;
    }

    public static String xStandaloneDotted(String str) {
        if (str == null || str.isEmpty() || str.indexOf(46) < 0) {
            return str;
        }
        ensureUpToDate();
        Pattern pattern = patStandaloneDotted;
        return pattern != null ? applyStandaloneDotted(str, pattern) : str;
    }
}
