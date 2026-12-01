package org.pbt.fasih;

import j$.util.List$EL;
import java.math.BigInteger;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class ArabicTextNormalizer {
    private static final String HAMZA_CHARS = "أإآءؤئٱ";
    private static final String NAA_MARKS = "ًٌٍَُِّْٰ";
    private static final Pattern PAT_DATES_EXPAND;
    private static final Pattern PAT_TIME_COLON;
    private static final Pattern PAT_TIME_SINGLE;
    private static final Map<Character, String> PF_MAP;
    private static final char SHADDA = 1617;
    private static final String TANWEEN_SET = "ًٌٍ";
    public static volatile boolean useBilingual = true;
    private static final Map<String, String> CHAR_NAMES = DictionaryManager.getCharNames();
    private static final String[] UNITS = {"", "وَاحِد", "إِثْنَان", "ثَلاَثَة", "أَرْبَعَة", "خَمْسَة", "سِتَّة", "سَبْعَة", "ثَمَانِيَة", "تِسْعَة", "عَشَرَة", "أَحَدَ عَشَرَ", "إِثْنَا عَشَرَ", "ثَلاَثَةَ عَشَرَ", "أَرْبَعَةَ عَشَرَ", "خَمْسَةَ عَشَرَ", "سِتَّةَ عَشَرَ", "سَبْعَةَ عَشَرَ", "ثَمَانِيَةَ عَشَرَ", "تِسْعَةَ عَشَرَ"};
    private static final String[] TENS = {"", "", "عِشْرُونَ", "ثَلاَثُونَ", "أَرْبَعُونَ", "خَمْسُونَ", "سِتُّونَ", "سَبْعُونَ", "ثَمَانُونَ", "تِسْعُونَ"};
    private static final String[] HUNDREDS = {"", "مِئَة", "مِئَتَان", "ثَلاَثُمِئَة", "أَرْبَعُمِئَة", "خَمْسُمِئَة", "سِتُّمِئَة", "سَبْعُمِئَة", "ثَمَانُمِئَة", "تِسْعُمِئَة"};
    private static final String[] MONTHS = {"", "يَنَايِر", "فَبْرَايِر", "مَارِس", "أَبْرِيل", "مَايُو", "يُونِيُو", "يُولِيُو", "أَغُسْطُس", "سِبْتَمْبَر", "أُكْتُوبَر", "نُوفَمْبَر", "دِيسَمْبَر"};
    private static final String[] ORDINAL_UNITS_F = {"", "الأُولَى", "الثَّانِيَة", "الثَّالِثَة", "الرَّابِعَة", "الخَامِسَة", "السَّادِسَة", "السَّابِعَة", "الثَّامِنَة", "التَّاسِعَة", "العَاشِرَة"};
    private static final String[] ORDINAL_TENS = {"", "", "العِشْرُونَ", "الثَّلاَثُونَ"};
    private static final Map<String, String> ABBREVIATIONS = DictionaryManager.getAbbreviations();
    private static final Map<String, String> CURRENCIES = DictionaryManager.getCurrencies();
    private static final Map<String, String> SYMBOLS = DictionaryManager.getSymbols();
    private static final Map<String, String> DIACRITIC_NAMES = DictionaryManager.getDiacriticNames();
    private static final Pattern DIACRITIC_ONLY_RE = Pattern.compile("^[\\u064B-\\u065F\\u0670\\u0640\\u06D6-\\u06ED]+$");

    public static final class ArNorm {
        private static final List<String[]> ABBREV;
        private static final String AR_LETTER = "[\\u0621-\\u064A\\u0670\\u0671]";
        private static final List<CompiledAbbrev> COMPILED_ABBREV;
        private static final List<CompiledCurrency> COMPILED_CURRENCIES;
        private static final LinkedHashMap<String, String> CURRENCY;
        private static final String[] DIAC_MIN_COMPOUND_ONES;
        private static final String[] DIAC_MIN_ONES_3_10;
        private static final String[] DIAC_MIN_TEENS;
        private static final String[] DIAC_MIN_TENS;
        private static final String[] DIAC_ORDINAL_HOURS;
        private static final Map<Character, String> DIGIT_NAMES;
        private static final Map<String, String> FEM_ORD;
        private static final String[] MONTHS;
        private static final String[] ORD_UNITS_F;
        private static final String[] ORD_UNITS_M;
        private static final Pattern PAT_DATES;
        private static final Pattern PAT_DECIMAL;
        private static final Pattern PAT_INTEGER;
        private static final Pattern PAT_MATH_DIV;
        private static final Pattern PAT_MATH_EQ;
        private static final Pattern PAT_MATH_MINUS;
        private static final Pattern PAT_MATH_MUL;
        private static final Pattern PAT_MATH_PLUS;
        private static final Pattern PAT_MULTI_SPACE;
        private static final Pattern PAT_ORDINALS;
        private static final Pattern PAT_PERCENT;
        private static final Pattern PAT_PERMILLE;
        private static final Pattern PAT_PHONE;
        private static final Pattern PAT_ROMAN;
        private static final Pattern PAT_TIME_COLON_ARNORM;
        private static final Pattern PAT_TIME_SINGLE_ARNORM;
        private static final Pattern PAT_TIME_STANDALONE_ARNORM;
        private static final Pattern PAT_VERSION_CLEAN;
        private static final Pattern PAT_VERSION_MULTIDOT;
        private static final Pattern PAT_VERSION_V;
        private static final String[][] ROMAN;
        private static final LinkedHashMap<String, String> SYMBOLS;

        public static final class CompiledAbbrev {
            final Pattern pattern;
            final String replacement;

            public CompiledAbbrev(Pattern pattern, String str) {
                this.pattern = pattern;
                this.replacement = Matcher.quoteReplacement(str);
            }
        }

        public static final class CompiledCurrency {
            final Pattern patternPost;
            final Pattern patternPre;
            final String sym;
            final String unit;

            public CompiledCurrency(String str, String str2) {
                this.sym = str;
                this.unit = str2;
                this.patternPost = ArabicNumberHelper.compileCurrencyPost(str);
                if (str.equals("$") || str.equals("£") || str.equals("€") || str.equals("¥")) {
                    this.patternPre = ArabicNumberHelper.compileCurrencyPre(this.sym);
                } else {
                    this.patternPre = null;
                }
            }
        }

        static {
            HashMap map = new HashMap();
            DIGIT_NAMES = map;
            D1.d.k('0', map, "صِفْرٌ", '1', "وَاحِدٌ");
            D1.d.k('2', map, "إِثْنَانِ", '3', "ثَلَاثَةٌ");
            D1.d.k('4', map, "أَرْبَعَةٌ", '5', "خَمْسَةٌ");
            D1.d.k('6', map, "سِتَّةٌ", '7', "سَبْعَةٌ");
            map.put('8', "ثَمَانِيَةٌ");
            map.put('9', "تِسْعَةٌ");
            HashMap map2 = new HashMap();
            FEM_ORD = map2;
            map2.put("أَوَّلُ", "الأُولَى");
            map2.put("ثَانِي", "الثَّانِيَةُ");
            map2.put("ثَالِثٌ", "الثَّالِثَةُ");
            map2.put("رَابِعٌ", "الرَّابِعَةُ");
            map2.put("خَامِسٌ", "الخَامِسَةُ");
            map2.put("سَادِسٌ", "السَّادِسَةُ");
            map2.put("سَابِعٌ", "السَّابِعَةُ");
            map2.put("ثَامِنٌ", "الثَّامِنَةُ");
            map2.put("تَاسِعٌ", "التَّاسِعَةُ");
            map2.put("عَاشِرٌ", "العَاشِرَةُ");
            ORD_UNITS_M = new String[]{"", "الأَوَّلُ", "الثَّانِي", "الثَّالِثُ", "الرَّابِعُ", "الخَامِسُ", "السَّادِسُ", "السَّابِعُ", "الثَّامِنُ", "التَّاسِعُ", "العَاشِرُ"};
            ORD_UNITS_F = new String[]{"", "الأُولَى", "الثَّانِيَةُ", "الثَّالِثَةُ", "الرَّابِعَةُ", "الخَامِسَةُ", "السَّادِسَةُ", "السَّابِعَةُ", "الثَّامِنَةُ", "التَّاسِعَةُ", "العَاشِرَةُ"};
            MONTHS = new String[]{"", "يَنَايِرَ", "فِبْرَايِرَ", "مَارِسَ", "أَبْرِيلَ", "مَايُو", "يُونْيُو", "يُولْيُو", "أُغُسْطُسَ", "سِبْتَمْبِرَ", "أُكْتُوبِرَ", "نُوفَمْبِرَ", "دِيسَمْبِرَ"};
            CURRENCY = new LinkedHashMap<>();
            HashMap map3 = new HashMap();
            map3.put("$", "دُولَاراً");
            map3.put("USD", "دُولَاراً");
            map3.put("£", "جُنَيْهاً");
            map3.put("GBP", "جُنَيْهاً");
            map3.put("€", "يُورُو");
            map3.put("EUR", "يُورُو");
            map3.put("¥", "يِين");
            map3.put("ر.س", "رِيَالاً");
            map3.put("ريال", "رِيَالاً");
            map3.put("SAR", "رِيَالاً");
            map3.put("د.إ", "دِرْهَماً");
            map3.put("درهم", "دِرْهَماً");
            map3.put("AED", "دِرْهَماً");
            map3.put("ج.م", "جُنَيْهاً مِصْرِيّاً");
            map3.put("د.ك", "دِينَاراً كُوَيْتِيّاً");
            map3.put("د.ع", "دِينَاراً عِرَاقِيّاً");
            map3.put("ل.ل", "لِيرَةً لُبْنَانِيَّةً");
            map3.put("ل.س", "لِيرَةً سُورِيَّةً");
            map3.put("د.أ", "دِينَاراً أُرْدُنِيّاً");
            map3.put("ر.ق", "رِيَالاً قَطَرِيّاً");
            map3.put("د.ب", "دِينَاراً بَحْرَيْنِيّاً");
            map3.put("ر.ع", "رِيَالاً عُمَانِيّاً");
            ArrayList<String> arrayList = new ArrayList(map3.keySet());
            List$EL.sort(arrayList, new K.a(1));
            for (String str : arrayList) {
                CURRENCY.put(str, (String) map3.get(str));
            }
            ArrayList<String[]> arrayList2 = new ArrayList();
            ABBREV = arrayList2;
            COMPILED_ABBREV = new ArrayList();
            for (String[] strArr : arrayList2) {
                COMPILED_ABBREV.add(new CompiledAbbrev(Pattern.compile(D1.d.i("(?<![\\u0621-\\u064A\\u0670\\u0671])", Pattern.quote(strArr[0]), "(?![\\u0621-\\u064A\\u0670\\u0671])")), strArr[1]));
            }
            COMPILED_CURRENCIES = new ArrayList();
            for (Map.Entry<String, String> entry : CURRENCY.entrySet()) {
                COMPILED_CURRENCIES.add(new CompiledCurrency(entry.getKey(), entry.getValue()));
            }
            PAT_DATES = Pattern.compile("\\b(\\d{1,2})[/\\-](\\d{1,2})[/\\-](\\d{2,4})\\b");
            PAT_TIME_COLON_ARNORM = Pattern.compile("(?:السَّاعَةُ\\s+|السَّاعَةَ\\s+|الساعة\\s+)?(?<!\\d)(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))?(?!\\d)", 2);
            PAT_TIME_SINGLE_ARNORM = Pattern.compile("(?:السَّاعَةُ|السَّاعَةَ|الساعة)\\s+(\\d{1,2})\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))?(?!\\d)", 2);
            PAT_TIME_STANDALONE_ARNORM = Pattern.compile("(?<![\\d:])\\b(1[0-2]|0?[1-9])\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص\\.|م\\.|ص(?!\\w|[\\u0621-\\u064A\\u0670\\u0671])|م(?!\\w|[\\u0621-\\u064A\\u0670\\u0671]))(?![\\d:])", 2);
            PAT_PERCENT = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*%");
            PAT_PERMILLE = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*‰");
            PAT_MATH_PLUS = Pattern.compile("(?<=\\d)\\s*\\+\\s*(?=\\d)");
            PAT_MATH_MINUS = Pattern.compile("(?<=\\d)\\s*[-−]\\s*(?=\\d)");
            PAT_MATH_MUL = Pattern.compile("(?<=\\d)\\s*[×x]\\s*(?=\\d)");
            PAT_MATH_DIV = Pattern.compile("(?<=\\d)\\s*[÷/]\\s*(?=\\d)");
            PAT_MATH_EQ = Pattern.compile("(?<=\\d)\\s*=\\s*");
            PAT_PHONE = Pattern.compile("\\+?\\d[\\d\\s\\-]{6,}\\d");
            PAT_ORDINALS = Pattern.compile("الـ\\s*(\\d{1,3})");
            PAT_ROMAN = Pattern.compile("\\b(?=[IVX]+\\b)[IVX]{1,5}\\b");
            PAT_VERSION_CLEAN = Pattern.compile("(?i)(إصدار|النسخة|نسخة|تطبيق|الإصدار)\\s+[vV](\\d+)");
            PAT_VERSION_V = Pattern.compile("(?i)\\b[vV](\\d+(?:\\.\\d+)*)\\b");
            PAT_VERSION_MULTIDOT = Pattern.compile("\\b(\\d+(?:\\.\\d+)+)\\b");
            PAT_DECIMAL = Pattern.compile("(\\d+)[.,،٫](\\d+)");
            PAT_INTEGER = Pattern.compile("\\d+");
            PAT_MULTI_SPACE = Pattern.compile("\\s{2,}");
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<>();
            SYMBOLS = linkedHashMap;
            linkedHashMap.put("&", "وَ");
            linkedHashMap.put("@", "آت");
            linkedHashMap.put("#", "رَقْم");
            linkedHashMap.put("%", "بِالْمِئَة");
            linkedHashMap.put("٪", "بِالْمِئَة");
            linkedHashMap.put("‰", "بِالْأَلْف");
            linkedHashMap.put("+", "زَائِد");
            linkedHashMap.put("=", "يُسَاوِي");
            linkedHashMap.put("≠", "لَا يُسَاوِي");
            linkedHashMap.put("<", "أَصْغَرُ مِنْ");
            linkedHashMap.put(">", "أَكْبَرُ مِنْ");
            linkedHashMap.put("≤", "أَصْغَرُ أَوْ يُسَاوِي");
            linkedHashMap.put("≥", "أَكْبَرُ أَوْ يُسَاوِي");
            linkedHashMap.put("±", "زَائِدٌ أَوْ نَاقِص");
            linkedHashMap.put("×", "ضَرْب");
            linkedHashMap.put("÷", "قِسْمَة");
            linkedHashMap.put("√", "جَذْر");
            linkedHashMap.put("∞", "مَا لَا نِهَايَة");
            linkedHashMap.put("π", "بَاي");
            linkedHashMap.put("°", "دَرَجَة");
            linkedHashMap.put("µ", "مِيكْرُو");
            linkedHashMap.put("©", "حُقُوقُ النَّشْر");
            linkedHashMap.put("®", "عَلَامَةٌ مُسَجَّلَة");
            linkedHashMap.put("™", "عَلَامَةٌ تِجَارِيَّة");
            linkedHashMap.put("§", "فِقْرَة");
            linkedHashMap.put("¶", "عَلَامَةُ فِقْرَة");
            linkedHashMap.put("†", "عَلَامَةُ إِحَالَة");
            linkedHashMap.put("•", "نُقْطَةُ تَعْدَاد");
            linkedHashMap.put("·", "نُقْطَةٌ وَسَطِيَّة");
            linkedHashMap.put("★", "نَجْمَة");
            linkedHashMap.put("☆", "نَجْمَة");
            linkedHashMap.put("٭", "نَجْمَة");
            linkedHashMap.put("→", "يُؤَدِّي إِلَى");
            linkedHashMap.put("←", "مِنْ");
            linkedHashMap.put("↔", "ذَهَابًا وَإِيَابًا");
            linkedHashMap.put("⇒", "إِذَنْ");
            linkedHashMap.put("~", "تَقْرِيبًا");
            linkedHashMap.put("|", "خَطٌّ عَمُودِيّ");
            linkedHashMap.put("﴿", "قَوْسٌ قُرْآنِيٌّ مَفْتُوح");
            linkedHashMap.put("﴾", "قَوْسٌ قُرْآنِيٌّ مُغْلَق");
            linkedHashMap.put("۞", "رُبْعُ حِزْب");
            linkedHashMap.put("۩", "عَلَامَةُ سَجْدَة");
            ROMAN = new String[][]{new String[]{"XXI", "21"}, new String[]{"XIX", "19"}, new String[]{"XVIII", "18"}, new String[]{"XVII", "17"}, new String[]{"XVI", "16"}, new String[]{"XIV", "14"}, new String[]{"XIII", "13"}, new String[]{"XII", "12"}, new String[]{"XI", "11"}, new String[]{"VIII", "8"}, new String[]{"VII", "7"}, new String[]{"VI", "6"}, new String[]{"XX", "20"}, new String[]{"XV", "15"}, new String[]{"IX", "9"}, new String[]{"IV", "4"}, new String[]{"X", "10"}, new String[]{"V", "5"}, new String[]{"III", "3"}, new String[]{"II", "2"}, new String[]{"I", "1"}};
            DIAC_ORDINAL_HOURS = new String[]{"", "الوَاحِدَةُ", "الثَّانِيَةُ", "الثَّالِثَةُ", "الرَّابِعَةُ", "الخَامِسَةُ", "السَّادِسَةُ", "السَّابِعَةُ", "الثَّامِنَةُ", "التَّاسِعَةُ", "العَاشِرَةُ", "الحَادِيَةَ عَشْرَةَ", "الثَّانِيَةَ عَشْرَةَ"};
            DIAC_MIN_ONES_3_10 = new String[]{"", "", "", "ثَلَاثُ", "أَرْبَعُ", "خَمْسُ", "سِتُّ", "سَبْعُ", "ثَمَانِي", "تِسْعُ", "عَشْرُ"};
            DIAC_MIN_TEENS = new String[]{"", "", "", "", "", "", "", "", "", "", "", "إِحْدَى عَشْرَةَ", "اثْنَتَا عَشْرَةَ", "ثَلَاثَ عَشْرَةَ", "أَرْبَعَ عَشْرَةَ", "خَمْسَ عَشْرَةَ", "سِتَّ عَشْرَةَ", "سَبْعَ عَشْرَةَ", "ثَمَانِيَ عَشْرَةَ", "تِسْعَ عَشْرَةَ"};
            DIAC_MIN_TENS = new String[]{"", "", "عِشْرُونَ", "ثَلَاثُونَ", "أَرْبَعُونَ", "خَمْسُونَ"};
            DIAC_MIN_COMPOUND_ONES = new String[]{"", "", "", "ثَلَاثٌ", "أَرْبَعٌ", "خَمْسٌ", "سِتٌّ", "سَبْعٌ", "ثَمَانٍ", "تِسْعٌ"};
        }

        private static String amountWords(String str, String str2) {
            return ArabicNumberHelper.amountWords(str, str2);
        }

        public static String cardinal(String str) {
            return Num2WordsAr.cardinal(new BigInteger(str));
        }

        private static String cardinalDec(String str) {
            String[] strArrSplit = str.split("[.,،٫]", 2);
            return strArrSplit.length == 2 ? cardinalDec(strArrSplit[0], strArrSplit[1]) : cardinal(str);
        }

        public static String foldDigits(String str) {
            return str == null ? str : toAsciiDigits(str);
        }

        public static String getDiacMinute(int i2) {
            if (i2 > 0 && i2 <= 59) {
                if (i2 == 1) {
                    return "وَدَقِيقَةٌ وَاحِدَةٌ";
                }
                if (i2 == 2) {
                    return "وَدَقِيقَتَانِ";
                }
                if (i2 >= 3 && i2 <= 10) {
                    return D1.d.j(new StringBuilder("وَ"), DIAC_MIN_ONES_3_10[i2], " دَقَائِقَ");
                }
                if (i2 >= 11 && i2 <= 19) {
                    return D1.d.j(new StringBuilder("وَ"), DIAC_MIN_TEENS[i2], " دَقِيقَةً");
                }
                int i3 = i2 % 10;
                int i4 = i2 / 10;
                if (i4 >= 2 && i4 <= 5) {
                    if (i3 == 0) {
                        return D1.d.j(new StringBuilder("وَ"), DIAC_MIN_TENS[i4], " دَقِيقَةً");
                    }
                    if (i3 == 1) {
                        return D1.d.j(new StringBuilder("وَإِحْدَى وَ"), DIAC_MIN_TENS[i4], " دَقِيقَةً");
                    }
                    if (i3 == 2) {
                        return D1.d.j(new StringBuilder("وَاثْنَتَانِ وَ"), DIAC_MIN_TENS[i4], " دَقِيقَةً");
                    }
                    StringBuilder sb = new StringBuilder("وَ");
                    sb.append(DIAC_MIN_COMPOUND_ONES[i3]);
                    sb.append(" وَ");
                    return D1.d.j(sb, DIAC_MIN_TENS[i4], " دَقِيقَةً");
                }
            }
            return "";
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ int lambda$static$0(String str, String str2) {
            return Integer.compare(str2.length(), str.length());
        }

        public static String normalize(String str) {
            String strXStandaloneDotted;
            if (str != null && !str.trim().isEmpty()) {
                try {
                    str = ArabicSymbolHelper.preprocessContinuous(str);
                    String strXAbbrev = xAbbrev(toAsciiDigits(str));
                    int i2 = 0;
                    while (true) {
                        if (i2 >= strXAbbrev.length()) {
                            strXStandaloneDotted = ArabicCurrencyHelper.xStandaloneDotted(strXAbbrev);
                            break;
                        }
                        char cCharAt = strXAbbrev.charAt(i2);
                        if (cCharAt >= '0' && cCharAt <= '9') {
                            strXStandaloneDotted = xNumbers(xOrdinals(xMath(xPercent(xCurrency(xTimes(xDates(strXAbbrev)))))));
                            break;
                        }
                        i2++;
                    }
                    String strTrim = PAT_MULTI_SPACE.matcher(strXStandaloneDotted).replaceAll(" ").trim();
                    if (!strTrim.isEmpty()) {
                        return strTrim;
                    }
                } catch (Exception unused) {
                }
            }
            return str;
        }

        public static String ordinal(int i2) {
            return ordinal(i2, false);
        }

        public static String ordinalDefinite(int i2, boolean z2) {
            String[] strArr = z2 ? ORD_UNITS_F : ORD_UNITS_M;
            if (i2 >= 1 && i2 <= 10) {
                return strArr[i2];
            }
            if (i2 == 11 || i2 == 12) {
                if (z2) {
                    return i2 == 11 ? "الحَادِيَةَ عَشْرَةَ" : "الثَّانِيَةَ عَشْرَةَ";
                }
                return i2 == 11 ? "الحَادِيَ عَشَرَ" : "الثَّانِيَ عَشَرَ";
            }
            if (i2 >= 13 && i2 <= 19) {
                String strReplaceFirst = strArr[i2 - 10].replaceFirst("ال", "");
                return z2 ? D1.d.i("ال", strReplaceFirst, " عَشْرَةَ") : D1.d.i("ال", strReplaceFirst, " عَشَرَ");
            }
            if (i2 == 20) {
                return "العِشْرُونَ";
            }
            if (i2 == 30) {
                return "الثَّلَاثُونَ";
            }
            if (i2 < 21 || i2 > 39) {
                return ordinal(i2, z2);
            }
            return strArr[i2 % 10] + " وَ" + (i2 / 10 != 2 ? "الثَّلَاثُونَ" : "العِشْرُونَ");
        }

        public static String spellDigits(String str) {
            StringBuilder sb = new StringBuilder();
            for (int i2 = 0; i2 < str.length(); i2++) {
                if (i2 > 0) {
                    sb.append(" ");
                }
                char cCharAt = str.charAt(i2);
                sb.append((String) j$.util.Map.EL.getOrDefault(DIGIT_NAMES, Character.valueOf(cCharAt), String.valueOf(cCharAt)));
            }
            return sb.toString();
        }

        public static String toAsciiDigits(String str) {
            if (str == null) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (int i2 = 0; i2 < str.length(); i2++) {
                char cCharAt = str.charAt(i2);
                if (cCharAt >= 1632 && cCharAt <= 1641) {
                    sb.append((char) (cCharAt - 1584));
                } else if (cCharAt < 1776 || cCharAt > 1785) {
                    sb.append(cCharAt);
                } else {
                    sb.append((char) (cCharAt - 1728));
                }
            }
            return sb.toString();
        }

        private static String xAbbrev(String str) {
            for (CompiledAbbrev compiledAbbrev : COMPILED_ABBREV) {
                str = compiledAbbrev.pattern.matcher(str).replaceAll(compiledAbbrev.replacement);
            }
            return str;
        }

        private static String xCurrency(String str) {
            return ArabicCurrencyHelper.xCurrency(str);
        }

        private static String xDates(String str) {
            return NumberRoutingHelper.expandDatesArNorm(str);
        }

        private static String xMath(String str) {
            return PAT_MATH_EQ.matcher(PAT_MATH_DIV.matcher(PAT_MATH_MUL.matcher(PAT_MATH_MINUS.matcher(PAT_MATH_PLUS.matcher(str).replaceAll(" زَائِدٌ ")).replaceAll(" نَاقِصٌ ")).replaceAll(" ضَرْبٌ ")).replaceAll(" قِسْمَةٌ ")).replaceAll(" يُسَاوِي ");
        }

        private static String xOrdinals(String str) {
            Matcher matcher = PAT_ORDINALS.matcher(str);
            StringBuffer stringBuffer = new StringBuffer();
            while (matcher.find()) {
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(ordinalDefinite(Integer.parseInt(matcher.group(1)), false)));
            }
            matcher.appendTail(stringBuffer);
            return stringBuffer.toString();
        }

        private static String xPercent(String str) {
            return ArabicNumberHelper.xPercent(str);
        }

        private static String xRoman(String str) {
            Matcher matcher = PAT_ROMAN.matcher(str);
            StringBuffer stringBuffer = new StringBuffer();
            while (matcher.find()) {
                String strGroup = matcher.group(0);
                for (String[] strArr : ROMAN) {
                    if (strGroup.equals(strArr[0])) {
                        strGroup = ordinalDefinite(Integer.parseInt(strArr[1]), false);
                        break;
                    }
                }
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(strGroup));
            }
            matcher.appendTail(stringBuffer);
            return stringBuffer.toString();
        }

        private static String xSymbols(String str) {
            for (Map.Entry<String, String> entry : SYMBOLS.entrySet()) {
                if (str.contains(entry.getKey())) {
                    str = str.replace(entry.getKey(), " " + entry.getValue() + " ");
                }
            }
            return str;
        }

        private static String xTimes(String str) {
            return NumberRoutingHelper.expandTimesArNorm(str);
        }

        public static String cardinal(long j2) {
            return Num2WordsAr.cardinal(j2);
        }

        public static String ordinal(int i2, boolean z2) {
            String strOrdinal = Num2WordsAr.ordinal(i2);
            if (strOrdinal == null || strOrdinal.isEmpty()) {
                return String.valueOf(i2);
            }
            return (!z2 || strOrdinal.endsWith("ة") || strOrdinal.endsWith("َةُ") || strOrdinal.endsWith("َةَ")) ? strOrdinal : (String) j$.util.Map.EL.getOrDefault(FEM_ORD, strOrdinal, strOrdinal);
        }

        private static String cardinalDec(String str, String str2) {
            if (!str2.equals("0") && !str2.equals("00")) {
                return LeadingZeroHelper.formatCardinalPreservingLeadingZeros(str) + " فَاصِلَة " + spellDigits(str2);
            }
            return LeadingZeroHelper.formatCardinalPreservingLeadingZeros(str) + " فَاصِلَة صِفْرٌ";
        }

        public static String ordinalDefinite(int i2) {
            return ordinalDefinite(i2, true);
        }

        private static String xNumbers(String str) {
            Matcher matcher = PAT_VERSION_MULTIDOT.matcher(ArabicNumberHelper.replaceThousandsInNumbers(str));
            StringBuffer stringBuffer = new StringBuffer();
            while (true) {
                if (!matcher.find()) {
                    break;
                }
                String[] strArrSplit = matcher.group(1).split("\\.");
                StringBuilder sb = new StringBuilder();
                for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                    if (i2 > 0) {
                        sb.append(" نُقْطَةٌ ");
                    }
                    sb.append(LeadingZeroHelper.formatCardinalPreservingLeadingZeros(strArrSplit[i2]));
                }
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(sb.toString()));
            }
            matcher.appendTail(stringBuffer);
            Matcher matcher2 = PAT_DECIMAL.matcher(stringBuffer.toString());
            StringBuffer stringBuffer2 = new StringBuffer();
            while (matcher2.find()) {
                matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(cardinalDec(matcher2.group(1), matcher2.group(2))));
            }
            matcher2.appendTail(stringBuffer2);
            Matcher matcher3 = PAT_INTEGER.matcher(stringBuffer2.toString());
            StringBuffer stringBuffer3 = new StringBuffer();
            while (matcher3.find()) {
                matcher3.appendReplacement(stringBuffer3, Matcher.quoteReplacement(VoiceCustomizationHelper.formatNumber(matcher3.group(0))));
            }
            matcher3.appendTail(stringBuffer3);
            return stringBuffer3.toString();
        }
    }

    public static class CharWithDiac {
        char baseChar;
        String diacritics;

        public CharWithDiac(char c2, String str) {
            this.baseChar = c2;
            this.diacritics = str;
        }
    }

    public static final class LatinTransliterator {
        private static final Map<String, String> KNOWN_NAMES;
        private static final Map<Character, String> LATIN_CHAR_MAP;
        private static final String[][] LATIN_COMBOS;
        private static final Pattern PAT_LATIN_WORD;
        private static final Map<Character, String> SINGLE_LETTER_MAP;

        static {
            HashMap map = new HashMap();
            KNOWN_NAMES = map;
            HashMap map2 = new HashMap();
            SINGLE_LETTER_MAP = map2;
            HashMap map3 = new HashMap();
            LATIN_CHAR_MAP = map3;
            LATIN_COMBOS = new String[][]{new String[]{"tion", "شِن"}, new String[]{"sion", "شِن"}, new String[]{"ture", "تْشَر"}, new String[]{"cious", "شَس"}, new String[]{"tious", "شَس"}, new String[]{"cial", "شَل"}, new String[]{"tial", "شَل"}, new String[]{"ment", "مِنْت"}, new String[]{"able", "أَبِل"}, new String[]{"ible", "إِبِل"}, new String[]{"less", "لِس"}, new String[]{"ness", "نِس"}, new String[]{"ship", "شِب"}, new String[]{"board", "بُورْد"}, new String[]{"card", "كَارْد"}, new String[]{"hard", "هَارْد"}, new String[]{"port", "بُورْت"}, new String[]{"ford", "فُورْد"}, new String[]{"land", "لَانْد"}, new String[]{"wood", "وُود"}, new String[]{"good", "جُود"}, new String[]{"book", "بُوك"}, new String[]{"look", "لُوك"}, new String[]{"cook", "كُوك"}, new String[]{"walk", "وُوك"}, new String[]{"talk", "تُوك"}, new String[]{"work", "وِيرْك"}, new String[]{"word", "وِرْد"}, new String[]{"aight", "َايت"}, new String[]{"eight", "إِيت"}, new String[]{"ight", "َايت"}, new String[]{"ought", "أُوت"}, new String[]{"aught", "أُوت"}, new String[]{"sch", "سْك"}, new String[]{"tch", "تْش"}, new String[]{"ch", "تْش"}, new String[]{"sh", "ش"}, new String[]{"th", "ث"}, new String[]{"ph", "ف"}, new String[]{"kh", "خ"}, new String[]{"gh", "غ"}, new String[]{"dh", "ذ"}, new String[]{"zh", "ج"}, new String[]{"wh", "و"}, new String[]{"wr", "ر"}, new String[]{"kn", "ن"}, new String[]{"ps", "س"}, new String[]{"qu", "كُو"}, new String[]{"ck", "ك"}, new String[]{"ng", "نْج"}, new String[]{"eau", "أُو"}, new String[]{"eigh", "إِي"}, new String[]{"air", "إِير"}, new String[]{"ear", "إِير"}, new String[]{"eer", "إِير"}, new String[]{"oor", "أُور"}, new String[]{"our", "أُور"}, new String[]{"oar", "أُور"}, new String[]{"ee", "ِي"}, new String[]{"oo", "ُو"}, new String[]{"ea", "ِي"}, new String[]{"oa", "ُو"}, new String[]{"ai", "َاي"}, new String[]{"ay", "َاي"}, new String[]{"ey", "ِي"}, new String[]{"ei", "ِي"}, new String[]{"oi", "ُوي"}, new String[]{"oy", "ُوي"}, new String[]{"ou", "َاو"}, new String[]{"ow", "َاو"}, new String[]{"au", "أُو"}, new String[]{"aw", "أُو"}, new String[]{"ie", "ِي"}, new String[]{"ue", "ُو"}, new String[]{"ui", "ُو"}, new String[]{"bb", "ب"}, new String[]{"cc", "ك"}, new String[]{"dd", "د"}, new String[]{"ff", "ف"}, new String[]{"gg", "ج"}, new String[]{"ll", "ل"}, new String[]{"mm", "م"}, new String[]{"nn", "ن"}, new String[]{"pp", "ب"}, new String[]{"rr", "ر"}, new String[]{"ss", "س"}, new String[]{"tt", "ت"}, new String[]{"vv", "ف"}, new String[]{"zz", "ز"}};
            D1.d.k('a', map2, "إِيهْ", 'A', "إِيهْ");
            D1.d.k('b', map2, "بِي", 'B', "بِي");
            D1.d.k('c', map2, "سِي", 'C', "سِي");
            D1.d.k('d', map2, "دِي", 'D', "دِي");
            D1.d.k('e', map2, "إِي", 'E', "إِي");
            D1.d.k('f', map2, "إِفْ", 'F', "إِفْ");
            D1.d.k('g', map2, "جِي", 'G', "جِي");
            D1.d.k('h', map2, "إِيتْشْ", 'H', "إِيتْشْ");
            D1.d.k('i', map2, "آيْ", 'I', "آيْ");
            D1.d.k('j', map2, "جَي", 'J', "جَي");
            D1.d.k('k', map2, "كَي", 'K', "كَي");
            D1.d.k('l', map2, "إِلْ", 'L', "إِلْ");
            D1.d.k('m', map2, "إِمْ", 'M', "إِمْ");
            D1.d.k('n', map2, "إِنْ", 'N', "إِنْ");
            D1.d.k('o', map2, "أُو", 'O', "أُو");
            D1.d.k('p', map2, "بِي", 'P', "بِي");
            D1.d.k('q', map2, "كِيُو", 'Q', "كِيُو");
            D1.d.k('r', map2, "آرْ", 'R', "آرْ");
            D1.d.k('s', map2, "إِسْ", 'S', "إِسْ");
            D1.d.k('t', map2, "تِي", 'T', "تِي");
            D1.d.k('u', map2, "يُو", 'U', "يُو");
            D1.d.k('v', map2, "فِي", 'V', "فِي");
            D1.d.k('w', map2, "دَبْلِيُو", 'W', "دَبْلِيُو");
            D1.d.k('x', map2, "إِكْسْ", 'X', "إِكْسْ");
            D1.d.k('y', map2, "وَايْ", 'Y', "وَايْ");
            D1.d.k('z', map2, "زِدْ", 'Z', "زِدْ");
            D1.d.k('a', map3, "َا", 'b', "ب");
            D1.d.k('c', map3, "ك", 'd', "د");
            D1.d.k('e', map3, "ِي", 'f', "ف");
            D1.d.k('g', map3, "ج", 'h', "ه");
            D1.d.k('i', map3, "ِي", 'j', "ج");
            D1.d.k('k', map3, "ك", 'l', "ل");
            D1.d.k('m', map3, "م", 'n', "ن");
            D1.d.k('o', map3, "ُو", 'p', "ب");
            D1.d.k('q', map3, "ق", 'r', "ر");
            D1.d.k('s', map3, "س", 't', "ت");
            D1.d.k('u', map3, "ُو", 'v', "ف");
            D1.d.k('w', map3, "و", 'x', "كْس");
            D1.d.k('y', map3, "ي", 'z', "ز");
            map.put("google", "جُوجِل");
            map.put("android", "أَنْدْرُويْد");
            map.put("apple", "أَبْل");
            map.put("microsoft", "مَايْكْرُوسُوفْت");
            map.put("windows", "وِينْدُوز");
            map.put("linux", "لِينُكْس");
            map.put("ubuntu", "أُوبُونْتُو");
            map.put("meta", "مِيتَا");
            map.put("facebook", "فَيْسْبُوك");
            map.put("whatsapp", "وَاتْسَاب");
            map.put("telegram", "تِلِيجْرَام");
            map.put("instagram", "إِنْسْتِغْرَام");
            map.put("twitter", "تُوِيتَر");
            map.put("x", "إِكْسْ");
            map.put("tiktok", "تِيكْ تُوك");
            map.put("snapchat", "سْنَابْ شَات");
            map.put("youtube", "يُوتْيُوب");
            map.put("netflix", "نِتْفْلِيكْس");
            map.put("spotify", "سْبُوتِيفَاي");
            map.put("amazon", "أَمَازُون");
            map.put("uber", "أُوبَر");
            map.put("zoom", "زُوم");
            map.put("skype", "سْكَايْب");
            map.put("discord", "دِيسْكُورْد");
            map.put("github", "جِيتْ هَاب");
            map.put("gmail", "جِيمِيل");
            map.put("chrome", "كْرُوم");
            map.put("firefox", "فَايِرْفُوكْس");
            map.put("edge", "إِيدْج");
            map.put("safari", "سَفَارِي");
            map.put("wikipedia", "وِيكِيبِيدْيَا");
            map.put("tesla", "تِسْلاَ");
            map.put("samsung", "سَامْسُونْج");
            map.put("huawei", "هَوَاوِي");
            map.put("xiaomi", "شَاوْمِي");
            map.put("sony", "سُونِي");
            map.put("intel", "إِينْتِل");
            map.put("nvidia", "إِنْفِيدْيَا");
            map.put("amd", "إِيهْ إِمْ دِي");
            map.put("python", "بَايْثُون");
            map.put("java", "جَافَا");
            map.put("javascript", "جَافَاسْكْرِبْت");
            map.put("typescript", "تَايِبْسْكْرِبْت");
            map.put("php", "بِي إِتْشْ بِي");
            map.put("html", "إِتْشْ تِي إِمْ إِل");
            map.put("css", "سِي إِسْ إِس");
            map.put("sql", "إِسْ كِيُو إِل");
            map.put("api", "إِيهْ بِي آي");
            map.put("sdk", "إِسْ دِي كَي");
            map.put("apk", "إِيهْ بِي كَي");
            map.put("pdf", "بِي دِي إِف");
            map.put("ram", "رَام");
            map.put("rom", "رُوم");
            map.put("cpu", "سِي بِي يُو");
            map.put("gpu", "جِي بِي يُو");
            map.put("gps", "جِي بِي إِس");
            map.put("sim", "سِيم");
            map.put("vpn", "فِي بِي إِن");
            map.put("wifi", "وَايْفَاي");
            map.put("usb", "يُو إِسْ بِي");
            map.put("sms", "إِسْ إِمْ إِس");
            map.put("url", "يُو آرْ إِل");
            map.put("ip", "آيْ بِي");
            map.put("mac", "مَاك");
            map.put("ios", "آيْ أُو إِس");
            map.put("pc", "بِي سِي");
            map.put("tv", "تِي فِي");
            map.put("ai", "إِيهْ آي");
            map.put("ok", "أُوكِي");
            map.put("app", "آب");
            map.put("apps", "آبْس");
            map.put("bot", "بُوت");
            map.put("link", "لِينْك");
            map.put("online", "أُونْلاِين");
            map.put("offline", "أُوفْلاِين");
            map.put("email", "إِيمِيل");
            map.put("e-mail", "إِيمِيل");
            map.put("site", "سَايْت");
            map.put("web", "وِيب");
            map.put("chat", "تْشَات");
            map.put("chatgpt", "تْشَاتْ جِي بِي تِي");
            map.put("gemini", "جِيمِينَاي");
            map.put("deepmind", "دِيبْ مَايْنْد");
            map.put("openai", "أُوبْنْ إِيهْ آي");
            map.put("antigravity", "أَنْتِي جْرَافِيتِي");
            map.put("rhvoice", "آرْ إِتْشْ فُويْس");
            map.put("talkback", "تُوكْ بَاك");
            map.put("nvda", "إِنْ فِي دِي إِيه");
            map.put("cancel", "كَانْسِل");
            map.put("download", "دَاوْنْلُود");
            map.put("upload", "أَبْلُود");
            map.put("update", "أَبْدَيْت");
            map.put("install", "إِنْسْتُول");
            map.put("uninstall", "أَنْإِنْسْتُول");
            map.put("setup", "سِيتْأَب");
            map.put("settings", "سِيتِينْغْز");
            map.put("options", "أُوبْشِنْز");
            map.put("menu", "مِنْيُو");
            map.put("login", "لُوجِين");
            map.put("logout", "لُوجْآوت");
            map.put("sign", "سَايْن");
            map.put("signin", "سَايْنْ إِن");
            map.put("signup", "سَايْنْ أَب");
            map.put("password", "بَاسْوِرْد");
            map.put("username", "يُوزَرْنِيم");
            map.put("user", "يُوزَر");
            map.put("admin", "أَدْمِين");
            map.put("status", "سْتَاتُوس");
            map.put("error", "إِيرُور");
            map.put("warning", "وَارْنِينْج");
            map.put("info", "إِينْفُو");
            map.put("help", "هِيلْب");
            map.put("search", "سِيرْتْش");
            map.put("home", "هُوم");
            map.put("back", "بَاك");
            map.put("next", "نِكْسْت");
            map.put("play", "بْلَاي");
            map.put("pause", "بُوز");
            map.put("stop", "سْتُوب");
            map.put("resume", "رِيزْيُوم");
            map.put("mute", "مْيُوت");
            map.put("unmute", "أَنْمْيُوت");
            map.put("reset", "رِيسِت");
            map.put("restart", "رِيسْتَارْت");
            map.put("power", "بَاوَر");
            map.put("bluetooth", "بْلُوتُوث");
            map.put("battery", "بَاتِرِي");
            map.put("message", "مِسِيدْج");
            map.put("messages", "مِسِيدْجِز");
            map.put("call", "كُول");
            map.put("calls", "كُولْز");
            map.put("video", "فِيدْيُو");
            map.put("audio", "أُودْيُو");
            map.put("music", "مْيُوزِيك");
            map.put("photo", "فُوتُو");
            map.put("photos", "فُوتُوز");
            map.put("image", "إِيمِيدْج");
            map.put("camera", "كَامِيرَا");
            map.put("gallery", "جَالِيرِي");
            map.put("file", "فَايْل");
            map.put("files", "فَايْلْز");
            map.put("folder", "فُولْدَر");
            map.put("document", "دُوكْيُومِنْت");
            map.put("documents", "دُوكْيُومِنْتْس");
            map.put("page", "بِيج");
            map.put("view", "فْيُو");
            map.put("edit", "إِدِيت");
            map.put("delete", "دِلِيت");
            map.put("remove", "رِيمُوف");
            map.put("clear", "كْلِير");
            map.put("copy", "كُوبِي");
            map.put("cut", "كَات");
            map.put("paste", "بَاسْت");
            map.put("share", "شِير");
            map.put("send", "سِينْد");
            map.put("save", "سِيف");
            map.put("open", "أُوبِن");
            map.put("close", "كْلُوز");
            map.put("exit", "إِكْزِت");
            map.put("select", "سِلِكْت");
            map.put("all", "أُول");
            map.put("none", "نَان");
            map.put("yes", "يَس");
            map.put("no", "نُو");
            map.put("true", "تْرُو");
            map.put("false", "فُولْس");
            map.put("code", "كُود");
            map.put("data", "دَاتَا");
            map.put("mode", "مُود");
            map.put("test", "تِسْت");
            map.put("version", "فِيرْشِن");
            map.put("excel", "إِكْسِل");
            map.put("word", "وِرْد");
            map.put("outlook", "آوتْلُوك");
            map.put("teams", "تِيمْز");
            map.put("office", "أُوفِيس");
            map.put("iphone", "آيْفُون");
            PAT_LATIN_WORD = Pattern.compile("\\b[A-Za-z][A-Za-z0-9]*(?:[.'\\-][A-Za-z0-9]+)*\\b");
        }

        public static boolean isTransliterated(String str) {
            if (str == null) {
                return false;
            }
            String lowerCase = str.toLowerCase(Locale.ROOT);
            Map<String, String> map = KNOWN_NAMES;
            return map.containsKey(lowerCase) || map.containsValue(str);
        }

        public static String transliterate(String str) {
            if (str == null || str.isEmpty()) {
                return str;
            }
            Matcher matcher = PAT_LATIN_WORD.matcher(str);
            StringBuffer stringBuffer = new StringBuffer();
            while (matcher.find()) {
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(transliterateWord(matcher.group(0))));
            }
            matcher.appendTail(stringBuffer);
            return stringBuffer.toString();
        }

        private static String transliterateWord(String str) {
            if (str == null || str.isEmpty()) {
                return str;
            }
            String lowerCase = str.toLowerCase(Locale.ROOT);
            Map<String, String> map = KNOWN_NAMES;
            if (map.containsKey(lowerCase)) {
                return map.get(lowerCase);
            }
            if (str.length() == 1) {
                Map<Character, String> map2 = SINGLE_LETTER_MAP;
                if (map2.containsKey(Character.valueOf(str.charAt(0)))) {
                    return map2.get(Character.valueOf(str.charAt(0)));
                }
            }
            if (str.length() >= 2 && str.length() <= 4 && str.matches("[A-Z]+")) {
                StringBuilder sb = new StringBuilder();
                for (int i2 = 0; i2 < str.length(); i2++) {
                    char cCharAt = str.charAt(i2);
                    Map<Character, String> map3 = SINGLE_LETTER_MAP;
                    if (map3.containsKey(Character.valueOf(cCharAt))) {
                        if (sb.length() > 0) {
                            sb.append(" ");
                        }
                        sb.append(map3.get(Character.valueOf(cCharAt)));
                    }
                }
                if (sb.length() > 0) {
                    return sb.toString();
                }
            }
            if (lowerCase.length() >= 4 && lowerCase.endsWith("e")) {
                char cCharAt2 = lowerCase.charAt(lowerCase.length() - 2);
                char cCharAt3 = lowerCase.charAt(lowerCase.length() - 3);
                if ("bcdfghjklmnpqrstvwxyz".indexOf(cCharAt2) != -1 && "aeiouy".indexOf(cCharAt3) != -1) {
                    String strSubstring = lowerCase.substring(0, lowerCase.length() - 3);
                    if (cCharAt3 == 'a') {
                        lowerCase = strSubstring + "ِي" + cCharAt2;
                    } else if (cCharAt3 == 'o') {
                        lowerCase = strSubstring + "ُو" + cCharAt2;
                    } else if (cCharAt3 == 'i') {
                        lowerCase = strSubstring + "َاي" + cCharAt2;
                    } else if (cCharAt3 == 'u') {
                        lowerCase = strSubstring + "ُو" + cCharAt2;
                    } else {
                        lowerCase = lowerCase.substring(0, lowerCase.length() - 1);
                    }
                }
            }
            for (String[] strArr : LATIN_COMBOS) {
                lowerCase = lowerCase.replace(strArr[0], strArr[1]);
            }
            String strReplace = lowerCase.replaceAll("c(?=[eiy])", "س").replace("c", "ك").replaceAll("g(?=[eiy])", "ج").replace("g", "ج").replaceAll("^x", "ز").replace("x", "كْس");
            StringBuilder sb2 = new StringBuilder();
            for (int i3 = 0; i3 < strReplace.length(); i3++) {
                char cCharAt4 = strReplace.charAt(i3);
                Map<Character, String> map4 = LATIN_CHAR_MAP;
                if (map4.containsKey(Character.valueOf(cCharAt4))) {
                    sb2.append(map4.get(Character.valueOf(cCharAt4)));
                } else {
                    sb2.append(cCharAt4);
                }
            }
            String string = sb2.toString();
            if (string.startsWith("َا") || string.startsWith("ا")) {
                return "أَ" + string.replaceFirst("^َا+", "").replaceFirst("^ا+", "");
            }
            if (string.startsWith("ِي") || string.startsWith("ي")) {
                return "إِ" + string.replaceFirst("^ِي+", "").replaceFirst("^ي+", "");
            }
            if (!string.startsWith("ُو") && !string.startsWith("و")) {
                return string;
            }
            return "أُ" + string.replaceFirst("^ُو+", "").replaceFirst("^و+", "");
        }
    }

    public static final class Num2WordsAr {
        private BigInteger integerValue;
        private boolean isCurrencyNameFeminine = false;
        private static final String[] ARABIC_ONES = {"", "وَاحِدٌ", "إِثْنَانِ", "ثَلَاثَةٌ", "أَرْبَعَةٌ", "خَمْسَةٌ", "سِتَّةٌ", "سَبْعَةٌ", "ثَمَانِيَةٌ", "تِسْعَةٌ", "عَشَرَةٌ", "أَحَدَ عَشَرَ", "إِثْنَا عَشَرَ", "ثَلَاثَةَ عَشَرَ", "أَرْبَعَةَ عَشَرَ", "خَمْسَةَ عَشَرَ", "سِتَّةَ عَشَرَ", "سَبْعَةَ عَشَرَ", "ثَمَانِيَةَ عَشَرَ", "تِسْعَةَ عَشَرَ"};
        private static final String[] ARABIC_FEMININE_ONES = {"", "إِحْدَى", "اثْنَتَانِ", "ثَلَاثٌ", "أَرْبَعٌ", "خَمْسٌ", "سِتٌّ", "سَبْعٌ", "ثَمَانٍ", "تِسْعٌ", "عَشْرٌ", "إِحْدَى عَشْرَةَ", "اثْنَتَا عَشْرَةَ", "ثَلَاثَ عَشْرَةَ", "أَرْبَعَ عَشْرَةَ", "خَمْسَ عَشْرَةَ", "سِتَّ عَشْرَةَ", "سَبْعَ عَشْرَةَ", "ثَمَانِيَ عَشْرَةَ", "تِسْعَ عَشْرَةَ"};
        private static final String[] ARABIC_ORDINAL = {"", "أَوَّلُ", "ثَانِي", "ثَالِثٌ", "رَابِعٌ", "خَامِسٌ", "سَادِسٌ", "سَابِعٌ", "ثَامِنٌ", "تَاسِعٌ", "عَاشِرٌ", "حَادِيَ عَشَرَ", "ثَانِيَ عَشَرَ", "ثَالِثَ عَشَرَ", "رَابِعَ عَشَرَ", "خَامِسَ عَشَرَ", "سَادِسَ عَشَرَ", "سَابِعَ عَشَرَ", "ثَامِنَ عَشَرَ", "تَاسِعَ عَشَرَ"};
        private static final String[] ARABIC_TENS = {"عِشْرُونَ", "ثَلَاثُونَ", "أَرْبَعُونَ", "خَمْسُونَ", "سِتُّونَ", "سَبْعُونَ", "ثَمَانُونَ", "تِسْعُونَ"};
        private static final String[] ARABIC_HUNDREDS = {"", "مِائَةٌ", "مِائَتَانِ", "ثَلَاثُمِائَةٍ", "أَرْبَعُمِائَةٍ", "خَمْسُمِائَةٍ", "سِتُّمِائَةٍ", "سَبْعُمِائَةٍ", "ثَمَانِمِائَةٍ", "تِسْعُمِائَةٍ"};
        private static final String[] ARABIC_APPENDED_TWOS = {"مِائَتَا", "أَلْفَا", "مِلْيُونَا", "مِلْيَارَا", "تِرِيلْيُونَا", "كُوَادْرِيلْيُونَا", "كُوِينْتِلْيُونَا", "سِكْسْتِيلْيُونَا", "سَبْتِيلْيُونَا", "أُوكْتِيلْيُونَا", "نُونِيلْيُونَا", "دِيسِيلْيُونَا", "أَنْدِسِيلْيُونَا", "دُودِيسِيلْيُونَا", "تْرِيدِيسِيلْيُونَا", "كُوَادْرِيسِيلْيُونَا", "كُوِينْتِينِيلْيُونَا"};
        private static final String[] ARABIC_TWOS = {"مِائَتَانِ", "أَلْفَانِ", "مِلْيُونَانِ", "مِلْيَارَانِ", "تِرِيلْيُونَانِ", "كُوَادْرِيلْيُونَانِ", "كُوِينْتِلْيُونَانِ", "سِكْسْتِيلْيُونَانِ", "سَبْتِيلْيُونَانِ", "أُوكْتِيلْيُونَانِ", "نُونِيلْيُونَانِ", "دِيسِيلْيُونَانِ", "أَنْدِسِيلْيُونَانِ", "دُودِيسِيلْيُونَانِ", "تْرِيدِيسِيلْيُونَانِ", "كُوَادْرِيسِيلْيُونَانِ", "كُوِينْتِينِيلْيُونَانِ"};
        private static final String[] ARABIC_GROUP = {"مِائَةٌ", "أَلْفٌ", "مِلْيُونٌ", "مِلْيَارٌ", "تِرِيلْيُونٌ", "كُوَادْرِيلْيُونٌ", "كُوِينْتِلْيُونٌ", "سِكْسْتِيلْيُونٌ", "سَبْتِيلْيُونٌ", "أُوكْتِيلْيُونٌ", "نُونِيلْيُونٌ", "دِيسِيلْيُونٌ", "أَنْدِسِيلْيُونٌ", "دُودِيسِيلْيُونٌ", "تْرِيدِيسِيلْيُونٌ", "كُوَادْرِيسِيلْيُونٌ", "كُوِينْتِينِيلْيُونٌ"};
        private static final String[] ARABIC_APPENDED_GROUP = {"", "أَلْفاً", "مِلْيُوناً", "مِلْيَاراً", "تِرِيلْيُوناً", "كُوَادْرِيلْيُوناً", "كُوِينْتِلْيُوناً", "سِكْسْتِيلْيُوناً", "سَبْتِيلْيُوناً", "أُوكْتِيلْيُوناً", "نُونِيلْيُوناً", "دِيسِيلْيُوناً", "أَنْدِسِيلْيُوناً", "دُودِيسِيلْيُوناً", "تْرِيدِيسِيلْيُوناً", "كُوَادْرِيسِيلْيُوناً", "كُوِينْتِينِيلْيُوناً"};
        private static final String[] ARABIC_PLURAL_GROUPS = {"", "آلَافٍ", "مَلَايِينُ", "مِلْيَارَاتٌ", "تِرِيلْيُونَاتٌ", "كُوَادْرِيلْيُونَاتٌ", "كُوِينْتِلْيُونَاتٌ", "سِكْسْتِيلْيُونَاتٌ", "سَبْتِيلْيُونَاتٌ", "أُوكْتِيلْيُونَاتٌ", "نُونِيلْيُونَاتٌ", "دِيسِيلْيُونَاتٌ", "أَنْدِسِيلْيُونَاتٌ", "دُودِيسِيلْيُونَاتٌ", "تْرِيدِيسِيلْيُونَاتٌ", "كُوَادْرِيسِيلْيُونَاتٌ", "كُوِينْتِينِيلْيُونَاتٌ"};

        public static String cardinal(BigInteger bigInteger) {
            return new Num2WordsAr().toCardinal(bigInteger);
        }

        /* JADX WARN: Code duplicated, block: B:30:0x00bc A[PHI: r5
          0x00bc: PHI (r5v1 java.lang.String) = (r5v0 java.lang.String), (r5v2 java.lang.String) binds: [B:11:0x0032, B:28:0x00a5] A[DONT_GENERATE, DONT_INLINE]] */
        private String convertToArabic(BigInteger bigInteger) {
            if (bigInteger.equals(BigInteger.ZERO)) {
                return "صِفْرٌ";
            }
            BigInteger bigIntegerValueOf = BigInteger.valueOf(1000L);
            String str = "";
            int i2 = 0;
            while (bigInteger.compareTo(BigInteger.ZERO) > 0) {
                long jLongValue = bigInteger.remainder(bigIntegerValueOf).longValue();
                bigInteger = bigInteger.divide(bigIntegerValueOf);
                String strProcessArabicGroup = processArabicGroup(jLongValue, i2, bigInteger);
                if (!strProcessArabicGroup.isEmpty()) {
                    if (i2 <= 0) {
                        str = strProcessArabicGroup;
                    } else {
                        if (jLongValue != 2 && jLongValue != 1) {
                            long j2 = jLongValue % 100;
                            if (j2 >= 3 && j2 <= 10) {
                                strProcessArabicGroup = strProcessArabicGroup + " " + ARABIC_PLURAL_GROUPS[i2];
                            } else if (j2 < 11 || j2 > 99) {
                                strProcessArabicGroup = strProcessArabicGroup + " " + ARABIC_GROUP[i2];
                            } else {
                                strProcessArabicGroup = strProcessArabicGroup + " " + ARABIC_APPENDED_GROUP[i2];
                            }
                        }
                        if (str.isEmpty()) {
                            str = strProcessArabicGroup;
                        } else {
                            str = strProcessArabicGroup + " وَ" + str;
                        }
                    }
                }
                i2++;
            }
            return str;
        }

        private String digitFeminineStatus(int i2, int i3) {
            return (i3 == 0 && this.isCurrencyNameFeminine) ? ARABIC_FEMININE_ONES[i2] : ARABIC_ONES[i2];
        }

        public static String ordinal(BigInteger bigInteger) {
            return new Num2WordsAr().toOrdinal(bigInteger);
        }

        private String processArabicGroup(long j2, int i2, BigInteger bigInteger) {
            String strConcat;
            long j3 = j2 % 100;
            long j4 = j2 / 100;
            if (j4 <= 0) {
                strConcat = "";
            } else if (j3 == 0 && j4 == 2 && i2 > 0) {
                strConcat = ARABIC_APPENDED_TWOS[0];
            } else {
                strConcat = ARABIC_HUNDREDS[(int) j4];
                if (!strConcat.isEmpty() && j3 != 0) {
                    strConcat = strConcat.concat(" وَ");
                }
            }
            if (j3 <= 0) {
                return strConcat;
            }
            if (j3 < 20) {
                if (j3 == 2 && j4 == 0 && i2 > 0) {
                    return ARABIC_TWOS[i2];
                }
                if (j3 != 1 || i2 <= 0) {
                    return strConcat + digitFeminineStatus((int) j3, i2);
                }
                return strConcat + ARABIC_GROUP[i2];
            }
            long j5 = j3 % 10;
            long j6 = (j3 / 10) - 2;
            if (j5 > 0) {
                strConcat = strConcat + digitFeminineStatus((int) j5, i2);
            }
            if (!strConcat.isEmpty() && j5 != 0) {
                strConcat = strConcat.concat(" وَ");
            }
            return strConcat + ARABIC_TENS[(int) j6];
        }

        public String toCardinal(BigInteger bigInteger) {
            String str;
            this.isCurrencyNameFeminine = false;
            if (bigInteger.compareTo(BigInteger.ZERO) < 0) {
                bigInteger = bigInteger.negate();
                str = "سَالِبُ ";
            } else {
                str = "";
            }
            this.integerValue = bigInteger;
            return (str + convertToArabic(bigInteger).trim()).trim();
        }

        public String toOrdinal(BigInteger bigInteger) {
            if (bigInteger.compareTo(BigInteger.valueOf(19L)) <= 0 && bigInteger.compareTo(BigInteger.ZERO) >= 0) {
                return ARABIC_ORDINAL[bigInteger.intValue()];
            }
            this.isCurrencyNameFeminine = bigInteger.compareTo(BigInteger.valueOf(100L)) < 0;
            this.integerValue = bigInteger;
            return convertToArabic(bigInteger).trim();
        }

        public static String cardinal(long j2) {
            return cardinal(BigInteger.valueOf(j2));
        }

        public static String ordinal(long j2) {
            return ordinal(BigInteger.valueOf(j2));
        }
    }

    static {
        HashMap map = new HashMap();
        PF_MAP = map;
        D1.d.k((char) 65136, map, "ً", (char) 65137, "ً");
        D1.d.k((char) 65138, map, "ٌ", (char) 65139, "ٌ");
        D1.d.k((char) 65140, map, "ٍ", (char) 65141, "ٍ");
        D1.d.k((char) 65142, map, "َ", (char) 65143, "َ");
        D1.d.k((char) 65144, map, "ُ", (char) 65145, "ُ");
        D1.d.k((char) 65146, map, "ِ", (char) 65147, "ِ");
        D1.d.k((char) 65148, map, "ّ", (char) 65149, "ّ");
        D1.d.k((char) 65150, map, "ْ", (char) 65151, "ْ");
        D1.d.k((char) 65152, map, "ء", (char) 65153, "آ");
        D1.d.k((char) 65154, map, "آ", (char) 65155, "أ");
        D1.d.k((char) 65156, map, "أ", (char) 65157, "ؤ");
        D1.d.k((char) 65158, map, "ؤ", (char) 65159, "إ");
        D1.d.k((char) 65160, map, "إ", (char) 65161, "ئ");
        D1.d.k((char) 65162, map, "ئ", (char) 65163, "ئ");
        D1.d.k((char) 65164, map, "ئ", (char) 65165, "ا");
        D1.d.k((char) 65166, map, "ا", (char) 65167, "ب");
        D1.d.k((char) 65168, map, "ب", (char) 65169, "ب");
        D1.d.k((char) 65170, map, "ب", (char) 65171, "ة");
        D1.d.k((char) 65172, map, "ة", (char) 65173, "ت");
        D1.d.k((char) 65174, map, "ت", (char) 65175, "ت");
        D1.d.k((char) 65176, map, "ت", (char) 65177, "ث");
        D1.d.k((char) 65178, map, "ث", (char) 65179, "ث");
        D1.d.k((char) 65180, map, "ث", (char) 65181, "ج");
        D1.d.k((char) 65182, map, "ج", (char) 65183, "ج");
        D1.d.k((char) 65184, map, "ج", (char) 65185, "ح");
        D1.d.k((char) 65186, map, "ح", (char) 65187, "ح");
        D1.d.k((char) 65188, map, "ح", (char) 65189, "خ");
        D1.d.k((char) 65190, map, "خ", (char) 65191, "خ");
        D1.d.k((char) 65192, map, "خ", (char) 65193, "د");
        D1.d.k((char) 65194, map, "د", (char) 65195, "ذ");
        D1.d.k((char) 65196, map, "ذ", (char) 65197, "ر");
        D1.d.k((char) 65198, map, "ر", (char) 65199, "ز");
        D1.d.k((char) 65200, map, "ز", (char) 65201, "س");
        D1.d.k((char) 65202, map, "س", (char) 65203, "س");
        D1.d.k((char) 65204, map, "س", (char) 65205, "ش");
        D1.d.k((char) 65206, map, "ش", (char) 65207, "ش");
        D1.d.k((char) 65208, map, "ش", (char) 65209, "ص");
        D1.d.k((char) 65210, map, "ص", (char) 65211, "ص");
        D1.d.k((char) 65212, map, "ص", (char) 65213, "ض");
        D1.d.k((char) 65214, map, "ض", (char) 65215, "ض");
        D1.d.k((char) 65216, map, "ض", (char) 65217, "ط");
        D1.d.k((char) 65218, map, "ط", (char) 65219, "ط");
        D1.d.k((char) 65220, map, "ط", (char) 65221, "ظ");
        D1.d.k((char) 65222, map, "ظ", (char) 65223, "ظ");
        D1.d.k((char) 65224, map, "ظ", (char) 65225, "ع");
        D1.d.k((char) 65226, map, "ع", (char) 65227, "ع");
        D1.d.k((char) 65228, map, "ع", (char) 65229, "غ");
        D1.d.k((char) 65230, map, "غ", (char) 65231, "غ");
        D1.d.k((char) 65232, map, "غ", (char) 65233, "ف");
        D1.d.k((char) 65234, map, "ف", (char) 65235, "ف");
        D1.d.k((char) 65236, map, "ف", (char) 65237, "ق");
        D1.d.k((char) 65238, map, "ق", (char) 65239, "ق");
        D1.d.k((char) 65240, map, "ق", (char) 65241, "ك");
        D1.d.k((char) 65242, map, "ك", (char) 65243, "ك");
        D1.d.k((char) 65244, map, "ك", (char) 65245, "ل");
        D1.d.k((char) 65246, map, "ل", (char) 65247, "ل");
        D1.d.k((char) 65248, map, "ل", (char) 65249, "م");
        D1.d.k((char) 65250, map, "م", (char) 65251, "م");
        D1.d.k((char) 65252, map, "م", (char) 65253, "ن");
        D1.d.k((char) 65254, map, "ن", (char) 65255, "ن");
        D1.d.k((char) 65256, map, "ن", (char) 65257, "ه");
        D1.d.k((char) 65258, map, "ه", (char) 65259, "ه");
        D1.d.k((char) 65260, map, "ه", (char) 65261, "و");
        D1.d.k((char) 65262, map, "و", (char) 65263, "ي");
        D1.d.k((char) 65264, map, "ي", (char) 65265, "ي");
        D1.d.k((char) 65266, map, "ي", (char) 65267, "ي");
        D1.d.k((char) 65268, map, "ي", (char) 65269, "لآ");
        D1.d.k((char) 65270, map, "لآ", (char) 65271, "لأ");
        D1.d.k((char) 65272, map, "لأ", (char) 65273, "لإ");
        D1.d.k((char) 65274, map, "لإ", (char) 65275, "لا");
        D1.d.k((char) 65276, map, "لا", (char) 64336, "ا");
        D1.d.k((char) 64337, map, "ا", (char) 64338, "ب");
        D1.d.k((char) 64339, map, "ب", (char) 64340, "ب");
        D1.d.k((char) 64341, map, "ب", (char) 64342, "ب");
        D1.d.k((char) 64343, map, "ب", (char) 64344, "ب");
        D1.d.k((char) 64345, map, "ب", (char) 64378, "ج");
        D1.d.k((char) 64379, map, "ج", (char) 64380, "ج");
        D1.d.k((char) 64381, map, "ج", (char) 64394, "ز");
        D1.d.k((char) 64395, map, "ز", (char) 64396, "ر");
        D1.d.k((char) 64397, map, "ر", (char) 64398, "ك");
        D1.d.k((char) 64399, map, "ك", (char) 64400, "ك");
        D1.d.k((char) 64401, map, "ك", (char) 64402, "ك");
        D1.d.k((char) 64403, map, "ك", (char) 64404, "ك");
        D1.d.k((char) 64405, map, "ك", (char) 64467, "ك");
        D1.d.k((char) 64468, map, "ك", (char) 64469, "ك");
        D1.d.k((char) 64470, map, "ك", (char) 64508, "ي");
        D1.d.k((char) 64509, map, "ي", (char) 64510, "ي");
        D1.d.k((char) 64511, map, "ي", (char) 1705, "ك");
        D1.d.k((char) 1740, map, "ي", (char) 1728, "ه");
        PAT_DATES_EXPAND = Pattern.compile("\\b(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})\\b");
        PAT_TIME_COLON = Pattern.compile("(?:الساعة\\s+)?(?<!\\d)(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص|م)?(?!\\d)", 2);
        PAT_TIME_SINGLE = Pattern.compile("الساعة\\s+(\\d{1,2})\\s*(صباحاً|صباحا|مساءً|مساء|a\\.m\\.|p\\.m\\.|am|pm|ص|م)?(?!\\d)", 2);
    }

    private static boolean containsTanween(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (isTanween(str.charAt(i2))) {
                return true;
            }
        }
        return false;
    }

    public static String dedupeTanween(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String[] strArrSplit = str.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < strArrSplit.length; i2++) {
            if (i2 > 0) {
                sb.append(" ");
            }
            List<CharWithDiac> charsWithDiac = parseCharsWithDiac(strArrSplit[i2]);
            int size = charsWithDiac.size();
            int i3 = 0;
            while (true) {
                int i4 = i3 + 1;
                if (i4 >= size) {
                    break;
                }
                CharWithDiac charWithDiac = charsWithDiac.get(i3);
                CharWithDiac charWithDiac2 = charsWithDiac.get(i4);
                if (i4 == size - 1 && isAlifChar(charWithDiac2.baseChar)) {
                    boolean zContainsTanween = containsTanween(charWithDiac.diacritics);
                    boolean zContainsTanween2 = containsTanween(charWithDiac2.diacritics);
                    if (zContainsTanween && zContainsTanween2) {
                        charWithDiac.diacritics = removeTanween(charWithDiac.diacritics);
                    } else if (zContainsTanween && !zContainsTanween2) {
                        String strKeepOnlyTanween = keepOnlyTanween(charWithDiac.diacritics);
                        charWithDiac.diacritics = removeTanween(charWithDiac.diacritics);
                        charWithDiac2.diacritics = D1.d.j(new StringBuilder(), removeShortVowels(charWithDiac2.diacritics), strKeepOnlyTanween);
                    }
                }
                i3 = i4;
            }
            int i5 = 0;
            while (true) {
                int i6 = i5 + 1;
                if (i6 >= size) {
                    break;
                }
                CharWithDiac charWithDiac3 = charsWithDiac.get(i5);
                if (charsWithDiac.get(i6).baseChar == 1575 && i6 < size - 1) {
                    if (charWithDiac3.diacritics.isEmpty() || charWithDiac3.diacritics.equals("ْ")) {
                        charWithDiac3.diacritics = "َ";
                    } else if (charWithDiac3.diacritics.contains("ّ") && !charWithDiac3.diacritics.contains("َ") && !charWithDiac3.diacritics.contains("ُ") && !charWithDiac3.diacritics.contains("ِ")) {
                        charWithDiac3.diacritics = D1.d.j(new StringBuilder(), charWithDiac3.diacritics, "َ");
                    }
                }
                i5 = i6;
            }
            StringBuilder sb2 = new StringBuilder();
            for (CharWithDiac charWithDiac4 : charsWithDiac) {
                sb2.append(charWithDiac4.baseChar);
                sb2.append(charWithDiac4.diacritics);
            }
            sb.append((CharSequence) sb2);
        }
        return Normalizer.normalize(sb.toString(), Normalizer.Form.NFC);
    }

    private static String expandAbbreviations(String str) {
        for (Map.Entry<String, String> entry : ABBREVIATIONS.entrySet()) {
            String key = entry.getKey();
            str = str.replaceAll("(?![\\u0621-\\u064A\\u0670\\u0671])" + Pattern.quote(key) + "(?![\\u0621-\\u064A\\u0670\\u0671])", entry.getValue());
        }
        return str;
    }

    private static String expandCurrencies(String str) {
        for (Map.Entry<String, String> entry : CURRENCIES.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            String strQuote = Pattern.quote(key);
            str = str.replaceAll(D1.d.h("(\\d+)\\s*", strQuote), "$1 " + value);
            if (key.equals("$") || key.equals("€") || key.equals("£")) {
                str = str.replaceAll(D1.d.n(strQuote, "\\s*(\\d+)"), "$1 " + value);
            }
        }
        return str;
    }

    private static String expandDates(String str) {
        Matcher matcher = PAT_DATES_EXPAND.matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            int i2 = Integer.parseInt(matcher.group(1));
            int i3 = Integer.parseInt(matcher.group(2));
            int i4 = Integer.parseInt(matcher.group(3));
            if (i2 < 1 || i2 > 31 || i3 < 1 || i3 > 12) {
                matcher.appendReplacement(stringBuffer, matcher.group(0));
            } else {
                if (i4 < 100) {
                    i4 += i4 < 50 ? 2000 : 1900;
                }
                matcher.appendReplacement(stringBuffer, getOrdinalDefinite(i2) + " مِنْ " + MONTHS[i3] + " " + numberToWords(i4));
            }
        }
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static String expandMath(String str) {
        return str.replaceAll("(?<=\\d)\\s*\\+\\s*(?=\\d)", " زَائِد ").replaceAll("(?<=\\d)\\s*-\\s*(?=\\d)", " نَاقِص ").replaceAll("(?<=\\d)\\s*\\*\\s*(?=\\d)", " ضَرَب ").replaceAll("(?<=\\d)\\s*/\\s*(?=\\d)", " قِسْمَة ").replaceAll("(?<=\\d)\\s*=\\s*(?=\\d)", " يُسَاوِي ");
    }

    private static String expandNumbers(String str) {
        Matcher matcher = Pattern.compile("\\b\\d+\\b").matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            try {
                matcher.appendReplacement(stringBuffer, LeadingZeroHelper.formatCardinalPreservingLeadingZeros(matcher.group(0)));
            } catch (Exception unused) {
                matcher.appendReplacement(stringBuffer, matcher.group(0));
            }
        }
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private static String expandPercentages(String str) {
        return str.replaceAll("(\\d+)\\s*%", "$1 بِالْمِئَة");
    }

    private static String expandSymbols(String str) {
        for (Map.Entry<String, String> entry : SYMBOLS.entrySet()) {
            str = str.replace(entry.getKey(), entry.getValue());
        }
        return str;
    }

    /* JADX WARN: Code duplicated, block: B:34:0x008c  */
    /* JADX WARN: Code duplicated, block: B:59:0x00cc  */
    /* JADX WARN: Code duplicated, block: B:60:0x00cf  */
    /* JADX WARN: Code duplicated, block: B:64:0x00da  */
    /* JADX WARN: Code duplicated, block: B:67:0x00e8  */
    /* JADX WARN: Code duplicated, block: B:69:0x00ee  */
    /* JADX WARN: Code duplicated, block: B:70:0x0107  */
    /* JADX WARN: Code duplicated, block: B:74:0x011d  */
    /* JADX WARN: Code duplicated, block: B:97:0x0192  */
    /* JADX WARN: Instruction removed from duplicated block: B:69:0x00ee, please report this as an issue */
    private static String expandTimes(String str) {
        String str2;
        int i2;
        String strValueOf;
        String str3;
        int i3;
        String strValueOf2;
        String diacMinute;
        String str4;
        if (str == null) {
            return null;
        }
        Matcher matcher = PAT_TIME_COLON.matcher(str);
        StringBuffer stringBuffer = new StringBuffer();
        while (true) {
            if (!matcher.find()) {
                break;
            }
            int i4 = Integer.parseInt(matcher.group(1));
            int i5 = Integer.parseInt(matcher.group(2));
            int i6 = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : -1;
            String strGroup = matcher.group(4);
            if (i4 < 0 || i4 > 23 || i5 < 0 || i5 > 59) {
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(matcher.group(0)));
            } else {
                if (strGroup != null) {
                    String lowerCase = strGroup.toLowerCase();
                    if (lowerCase.contains("ص") || lowerCase.contains("am")) {
                        str3 = "صَبَاحاً";
                    } else if (lowerCase.contains("م") || lowerCase.contains("pm")) {
                        str3 = "مَسَاءً";
                    } else {
                        str3 = "";
                    }
                } else {
                    str3 = "";
                }
                if (i4 != 0) {
                    if (i4 == 12) {
                        if (str3.isEmpty()) {
                            str3 = "ظُهْراً";
                        }
                    } else if (i4 > 12) {
                        i4 -= 12;
                        if (str3.isEmpty()) {
                            str3 = "مَسَاءً";
                        }
                        i3 = 1;
                    } else {
                        i3 = 1;
                        if (i4 >= 1 && i4 < 12 && str3.isEmpty() && matcher.group(1).startsWith("0")) {
                            str3 = "صَبَاحاً";
                        }
                    }
                    if (i4 == i3) {
                        strValueOf2 = "الوَاحِدَةُ";
                    } else if (i4 >= i3 || i4 > 12) {
                        strValueOf2 = String.valueOf(i4);
                    } else {
                        strValueOf2 = getOrdinalDefinite(i4);
                    }
                    diacMinute = ArNorm.getDiacMinute(i5);
                    if (!diacMinute.isEmpty()) {
                        diacMinute = " ".concat(diacMinute);
                    }
                    if (i6 > 0) {
                        str4 = " وَ" + numberToWords(i6) + " ثَانِيَةً";
                    } else {
                        str4 = "";
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append(strValueOf2);
                    sb.append(diacMinute);
                    sb.append(str4);
                    sb.append(str3.isEmpty() ? "" : " ".concat(str3));
                    matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(sb.toString()));
                } else if (str3.isEmpty()) {
                    str3 = "مُنْتَصَفِ اللَّيْلِ";
                }
                i4 = 12;
                i3 = 1;
                if (i4 == i3) {
                    strValueOf2 = "الوَاحِدَةُ";
                } else if (i4 >= i3) {
                    strValueOf2 = String.valueOf(i4);
                } else {
                    strValueOf2 = String.valueOf(i4);
                }
                diacMinute = ArNorm.getDiacMinute(i5);
                if (!diacMinute.isEmpty()) {
                    diacMinute = " ".concat(diacMinute);
                }
                if (i6 > 0) {
                    str4 = " وَ" + numberToWords(i6) + " ثَانِيَةً";
                } else {
                    str4 = "";
                }
                StringBuilder sb2 = new StringBuilder();
                sb2.append(strValueOf2);
                sb2.append(diacMinute);
                sb2.append(str4);
                sb2.append(str3.isEmpty() ? "" : " ".concat(str3));
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(sb2.toString()));
            }
        }
        matcher.appendTail(stringBuffer);
        Matcher matcher2 = PAT_TIME_SINGLE.matcher(stringBuffer.toString());
        StringBuffer stringBuffer2 = new StringBuffer();
        while (matcher2.find()) {
            int i7 = Integer.parseInt(matcher2.group(1));
            String strGroup2 = matcher2.group(2);
            if (i7 < 1 || i7 > 24) {
                matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(matcher2.group(0)));
            } else {
                if (strGroup2 != null) {
                    String lowerCase2 = strGroup2.toLowerCase();
                    if (lowerCase2.contains("ص") || lowerCase2.contains("am")) {
                        str2 = "صَبَاحاً";
                    } else if (lowerCase2.contains("م") || lowerCase2.contains("pm")) {
                        str2 = "مَسَاءً";
                    } else {
                        str2 = "";
                    }
                } else {
                    str2 = "";
                }
                if (i7 == 0 || i7 == 24) {
                    if (str2.isEmpty()) {
                        str2 = "مُنْتَصَفِ اللَّيْلِ";
                    }
                    i2 = 12;
                } else {
                    i2 = 12;
                    if (i7 == 12) {
                        if (str2.isEmpty()) {
                            str2 = "ظُهْراً";
                        }
                    } else if (i7 > 12) {
                        i2 = i7 - 12;
                        if (str2.isEmpty()) {
                            str2 = "مَسَاءً";
                        }
                    } else {
                        i2 = i7;
                    }
                }
                if (i2 == 1) {
                    strValueOf = "الوَاحِدَةُ";
                } else {
                    strValueOf = (i2 < 1 || i2 > 12) ? String.valueOf(i2) : getOrdinalDefinite(i2);
                }
                StringBuilder sb3 = new StringBuilder();
                sb3.append(strValueOf);
                sb3.append(str2.isEmpty() ? "" : " ".concat(str2));
                matcher2.appendReplacement(stringBuffer2, Matcher.quoteReplacement(sb3.toString()));
            }
        }
        matcher2.appendTail(stringBuffer2);
        return stringBuffer2.toString();
    }

    public static String fixBareHamzaVowel(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String[] strArrSplit = str.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < strArrSplit.length; i2++) {
            if (i2 > 0) {
                sb.append(" ");
            }
            List<CharWithDiac> charsWithDiac = parseCharsWithDiac(strArrSplit[i2]);
            int i3 = 0;
            while (i3 < charsWithDiac.size()) {
                CharWithDiac charWithDiac = charsWithDiac.get(i3);
                if (charWithDiac.diacritics.isEmpty() || charWithDiac.diacritics.equals(String.valueOf(SHADDA))) {
                    boolean z2 = i3 == 0;
                    boolean z3 = i3 >= 2 && charsWithDiac.get(i3 + (-1)).baseChar == 1604 && charsWithDiac.get(i3 + (-2)).baseChar == 1575;
                    if (z2 || z3) {
                        char c2 = charWithDiac.baseChar;
                        if (c2 == 1571) {
                            charWithDiac.diacritics += (char) 1614;
                        } else if (c2 == 1573) {
                            charWithDiac.diacritics += (char) 1616;
                        }
                    }
                }
                charWithDiac.diacritics = sanitizeCharVowels(charWithDiac.baseChar, charWithDiac.diacritics);
                i3++;
            }
            StringBuilder sb2 = new StringBuilder();
            for (CharWithDiac charWithDiac2 : charsWithDiac) {
                sb2.append(charWithDiac2.baseChar);
                sb2.append(charWithDiac2.diacritics);
            }
            sb.append((CharSequence) sb2);
        }
        return Normalizer.normalize(sb.toString(), Normalizer.Form.NFC);
    }

    public static String fixNaaPronoun(String str, String str2) {
        if (str == null || str2 == null) {
            return str2;
        }
        String[] strArrSplit = str.split(" ", -1);
        String[] strArrSplit2 = str2.split(" ", -1);
        if (strArrSplit.length != strArrSplit2.length) {
            return (strArrSplit.length == 1 && strArrSplit2.length == 1) ? fixNaaWord(str, str2) : str2;
        }
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < strArrSplit.length; i2++) {
            if (i2 > 0) {
                sb.append(" ");
            }
            sb.append(fixNaaWord(strArrSplit[i2], strArrSplit2[i2]));
        }
        return sb.toString();
    }

    private static String fixNaaWord(String str, String str2) {
        int i2;
        boolean z2;
        if (!naaBare(str).endsWith("نا")) {
            return str2;
        }
        char[] charArray = str2.toCharArray();
        int length = charArray.length;
        int i3 = length - 1;
        while (true) {
            if (i3 < 0) {
                i3 = -1;
                break;
            }
            if (charArray[i3] == 1575) {
                break;
            }
            i3--;
        }
        if (i3 >= 0) {
            StringBuilder sb = new StringBuilder();
            for (int i4 = i3 + 1; i4 < length; i4++) {
                if (!isNaaMark(charArray[i4])) {
                    sb.append(charArray[i4]);
                }
            }
            int i5 = i3 - 1;
            while (i5 >= 0 && isNaaMark(charArray[i5])) {
                i5--;
            }
            if (i5 >= 0) {
                int i6 = i5 + 1;
                while (true) {
                    i2 = 0;
                    if (i6 >= i3) {
                        z2 = false;
                        break;
                    }
                    if (charArray[i6] == 1617) {
                        z2 = true;
                        break;
                    }
                    i6++;
                }
                StringBuilder sb2 = new StringBuilder();
                sb2.append(z2 ? String.valueOf(SHADDA) : "");
                sb2.append((char) 1614);
                String string = sb2.toString();
                StringBuilder sb3 = new StringBuilder();
                if (charArray[i5] != 1606) {
                    while (i2 <= i5) {
                        if (TANWEEN_SET.indexOf(charArray[i2]) == -1) {
                            sb3.append(charArray[i2]);
                        }
                        i2++;
                    }
                    sb3.append((char) 1606);
                    sb3.append(string);
                    sb3.append((char) 1575);
                    sb3.append((CharSequence) sb);
                    return sb3.toString();
                }
                while (i2 < i5) {
                    if (TANWEEN_SET.indexOf(charArray[i2]) == -1) {
                        sb3.append(charArray[i2]);
                    }
                    i2++;
                }
                sb3.append((char) 1606);
                sb3.append(string);
                sb3.append((char) 1575);
                sb3.append((CharSequence) sb);
                return sb3.toString();
            }
        }
        return str2;
    }

    private static char flattenHamza(char c2) {
        if (c2 == 1571 || c2 == 1573 || c2 == 1570 || c2 == 1649) {
            return (char) 1575;
        }
        if (c2 == 1572) {
            return (char) 1608;
        }
        if (c2 == 1574 || c2 == 1609) {
            return (char) 1610;
        }
        return c2;
    }

    private static String flattenWord(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (!isDiacritic(cCharAt)) {
                sb.append(flattenHamza(cCharAt));
            }
        }
        return sb.toString();
    }

    public static String foldDigits(String str) {
        if (str == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 1632 && cCharAt <= 1641) {
                sb.append((char) (cCharAt - 1584));
            } else if (cCharAt < 1776 || cCharAt > 1785) {
                sb.append(cCharAt);
            } else {
                sb.append((char) (cCharAt - 1728));
            }
        }
        return sb.toString();
    }

    private static String formatPunctuationSpacing(String str) {
        if (str == null) {
            return null;
        }
        return str.replaceAll("([.!?,;:\\u060C\\u061B\\u061F])([^\\s.!?,;:\\u060C\\u061B\\u061F])", "$1 $2");
    }

    private static String getOrdinalDefinite(int i2) {
        if (i2 >= 1 && i2 <= 10) {
            return ORDINAL_UNITS_F[i2];
        }
        if (i2 == 11) {
            return "الحَادِيَةَ عَشَرَةَ";
        }
        if (i2 == 12) {
            return "الثَّانِيَةَ عَشَرَةَ";
        }
        if (i2 >= 13 && i2 <= 19) {
            return "ال" + ORDINAL_UNITS_F[i2 - 10].replace("ال", "") + " عَشَرَةَ";
        }
        if (i2 == 20 || i2 == 30) {
            return ORDINAL_TENS[i2 / 10];
        }
        if (i2 <= 20 || i2 > 31) {
            return numberToWords(i2);
        }
        return ORDINAL_UNITS_F[i2 % 10] + " وَ" + ORDINAL_TENS[((i2 / 10) * 10) / 10];
    }

    public static String getSingleCharName(String str) {
        String strNameLoneDiacritics;
        if (str == null) {
            return null;
        }
        String invisibleCharName = FasihTextExt.getInvisibleCharName(str);
        if (invisibleCharName != null) {
            return invisibleCharName;
        }
        if (BilingualHelper.hasLatin(str) || BilingualHelper.hasDigitOrEmoji(str)) {
            return null;
        }
        if (str.equals(" ") || str.equals(" ") || (str.length() > 0 && str.trim().isEmpty())) {
            if (str.contains("\n")) {
                return "سَطْرٌ جَدِيدٌ";
            }
            return str.contains("\t") ? "مَسَافَةٌ بَادِئَةٌ" : "مَسَافَةٌ";
        }
        String strTrim = foldDigits(str).trim();
        if (strTrim.isEmpty()) {
            return null;
        }
        Map<String, String> map = CHAR_NAMES;
        if (map.containsKey(strTrim)) {
            return map.get(strTrim);
        }
        Map<String, String> map2 = SYMBOLS;
        if (map2.containsKey(strTrim)) {
            return map2.get(strTrim);
        }
        Map<String, String> map3 = DIACRITIC_NAMES;
        if (map3.containsKey(strTrim)) {
            return map3.get(strTrim);
        }
        if (strTrim.equals("...") || strTrim.equals("..")) {
            return "عَلَامَةُ حَذْفٍ";
        }
        if (strTrim.equals("--") || strTrim.equals("——")) {
            return "شَرْطَةٌ طَوِيلَةٌ";
        }
        if (DIACRITIC_ONLY_RE.matcher(strTrim).matches() && (strNameLoneDiacritics = nameLoneDiacritics(strTrim)) != null) {
            return strNameLoneDiacritics;
        }
        Map<String, String> map4 = CHAR_NAMES;
        String strResolveDiacriticOrPlaceholder = KeyboardDiacriticHelper.resolveDiacriticOrPlaceholder(strTrim, map4, SYMBOLS, DIACRITIC_NAMES);
        if (strResolveDiacriticOrPlaceholder != null) {
            return strResolveDiacriticOrPlaceholder;
        }
        String emojiOrSymbolName = DictionaryManager.getEmojiOrSymbolName(strTrim);
        if (emojiOrSymbolName != null && !emojiOrSymbolName.isEmpty()) {
            return emojiOrSymbolName;
        }
        String strReplaceAll = strTrim.replaceAll("[\\u064B-\\u0652\\u0670]", "");
        if (strReplaceAll.isEmpty() || !map4.containsKey(strReplaceAll)) {
            return null;
        }
        return map4.get(strReplaceAll);
    }

    public static boolean hasHamza(String str) {
        if (str == null) {
            return false;
        }
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (HAMZA_CHARS.indexOf(str.charAt(i2)) != -1) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAlifChar(char c2) {
        return c2 == 1575 || c2 == 1609;
    }

    private static boolean isArabicLetter(char c2) {
        if (c2 < 1569 || c2 > 1610) {
            return c2 >= 1649 && c2 <= 1747;
        }
        return true;
    }

    private static boolean isDiacritic(char c2) {
        return (c2 >= 1611 && c2 <= 1621) || c2 == 1648 || c2 == 1600;
    }

    private static boolean isHamzaChar(char c2) {
        return HAMZA_CHARS.indexOf(c2) != -1;
    }

    private static boolean isNaaMark(char c2) {
        return NAA_MARKS.indexOf(c2) != -1;
    }

    public static boolean isPreDiacritizedSpelling(String str) {
        if (str == null) {
            return false;
        }
        return CHAR_NAMES.containsValue(str) || DIACRITIC_NAMES.containsValue(str) || SYMBOLS.containsValue(str);
    }

    private static boolean isTanween(char c2) {
        return TANWEEN_SET.indexOf(c2) != -1;
    }

    private static String keepOnlyTanween(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (isTanween(str.charAt(i2))) {
                sb.append(str.charAt(i2));
            }
        }
        return sb.toString();
    }

    private static String naaBare(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (!isNaaMark(str.charAt(i2))) {
                sb.append(str.charAt(i2));
            }
        }
        return sb.toString();
    }

    private static String nameLoneDiacritics(String str) {
        String strReplace = str.replace("ـ", "");
        if (strReplace.isEmpty()) {
            Map<String, String> map = DIACRITIC_NAMES;
            if (map.containsKey("ـ")) {
                return map.get("ـ");
            }
            Map<String, String> map2 = CHAR_NAMES;
            return map2.containsKey("ـ") ? map2.get("ـ") : "كَشِيدَةٌ";
        }
        if (strReplace.length() == 1) {
            String strValueOf = String.valueOf(strReplace.charAt(0));
            Map<String, String> map3 = DIACRITIC_NAMES;
            if (map3.containsKey(strValueOf)) {
                return map3.get(strValueOf);
            }
            Map<String, String> map4 = CHAR_NAMES;
            if (map4.containsKey(strValueOf)) {
                return map4.get(strValueOf);
            }
        }
        if (strReplace.length() == 2) {
            char cCharAt = strReplace.charAt(0);
            char cCharAt2 = strReplace.charAt(1);
            if (cCharAt == 1617 || cCharAt2 == 1617) {
                if (cCharAt == 1617) {
                    cCharAt = cCharAt2;
                }
                switch (cCharAt) {
                    case 1611:
                        return "شَدَّةٌ مَعَ تَنْوِينِ فَتْحٍ";
                    case 1612:
                        return "شَدَّةٌ مَعَ تَنْوِينِ ضَمٍّ";
                    case 1613:
                        return "شَدَّةٌ مَعَ تَنْوِينِ كَسْرٍ";
                    case 1614:
                        return "شَدَّةٌ مَفْتُوحَةٌ";
                    case 1615:
                        return "شَدَّةٌ مَضْمُومَةٌ";
                    case 1616:
                        return "شَدَّةٌ مَكْسُورَةٌ";
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < strReplace.length(); i2++) {
            String strValueOf2 = String.valueOf(strReplace.charAt(i2));
            String str2 = DIACRITIC_NAMES.get(strValueOf2);
            if (str2 == null) {
                str2 = CHAR_NAMES.get(strValueOf2);
            }
            if (str2 == null) {
                return null;
            }
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(str2);
        }
        return sb.toString();
    }

    public static String normalize(String str) {
        return normalize(str, false);
    }

    public static String normalizePresentationForms(String str) {
        if (str == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if ((cCharAt < 8203 || cCharAt > 8207) && ((cCharAt < 8234 || cCharAt > 8238) && ((cCharAt < 8288 || cCharAt > 8297) && cCharAt != 65279 && cCharAt != 173))) {
                Map<Character, String> map = PF_MAP;
                if (map.containsKey(Character.valueOf(cCharAt))) {
                    sb.append(map.get(Character.valueOf(cCharAt)));
                } else {
                    sb.append(cCharAt);
                }
            }
        }
        return sb.toString();
    }

    public static String numberToWords(long j2) {
        return Num2WordsAr.cardinal(j2);
    }

    private static List<CharWithDiac> parseCharsWithDiac(String str) {
        ArrayList arrayList = new ArrayList();
        if (str != null) {
            int length = str.length();
            int i2 = 0;
            while (i2 < length) {
                char cCharAt = str.charAt(i2);
                i2++;
                StringBuilder sb = new StringBuilder();
                while (i2 < length && isDiacritic(str.charAt(i2))) {
                    sb.append(str.charAt(i2));
                    i2++;
                }
                arrayList.add(new CharWithDiac(cCharAt, sb.toString()));
            }
        }
        return arrayList;
    }

    private static String preserveExactHamzas(String str, String str2) {
        List<CharWithDiac> charsWithDiac = parseCharsWithDiac(str);
        List<CharWithDiac> charsWithDiac2 = parseCharsWithDiac(str2);
        if (charsWithDiac.isEmpty() || charsWithDiac2.isEmpty()) {
            return str2;
        }
        int i2 = 0;
        if (charsWithDiac.size() == charsWithDiac2.size()) {
            StringBuilder sb = new StringBuilder();
            while (i2 < charsWithDiac.size()) {
                char c2 = charsWithDiac.get(i2).baseChar;
                String str3 = charsWithDiac.get(i2).diacritics;
                String str4 = charsWithDiac2.get(i2).diacritics;
                if (str3.isEmpty()) {
                    str3 = str4;
                }
                String strSanitizeCharVowels = sanitizeCharVowels(c2, str3);
                sb.append(c2);
                sb.append(strSanitizeCharVowels);
                i2++;
            }
            return sb.toString();
        }
        StringBuilder sb2 = new StringBuilder();
        int i3 = 0;
        while (i2 < charsWithDiac.size() && i3 < charsWithDiac2.size()) {
            if (flattenHamza(charsWithDiac.get(i2).baseChar) == flattenHamza(charsWithDiac2.get(i3).baseChar)) {
                char c3 = charsWithDiac.get(i2).baseChar;
                String str5 = charsWithDiac.get(i2).diacritics;
                String str6 = charsWithDiac2.get(i3).diacritics;
                if (str5.isEmpty()) {
                    str5 = str6;
                }
                String strSanitizeCharVowels2 = sanitizeCharVowels(c3, str5);
                sb2.append(c3);
                sb2.append(strSanitizeCharVowels2);
                i2++;
            } else {
                char c4 = charsWithDiac2.get(i3).baseChar;
                String strSanitizeCharVowels3 = sanitizeCharVowels(c4, charsWithDiac2.get(i3).diacritics);
                sb2.append(c4);
                sb2.append(strSanitizeCharVowels3);
            }
            i3++;
        }
        while (i3 < charsWithDiac2.size()) {
            char c5 = charsWithDiac2.get(i3).baseChar;
            String strSanitizeCharVowels4 = sanitizeCharVowels(c5, charsWithDiac2.get(i3).diacritics);
            sb2.append(c5);
            sb2.append(strSanitizeCharVowels4);
            i3++;
        }
        return sb2.toString();
    }

    private static String removeShortVowels(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt != 1614 && cCharAt != 1615 && cCharAt != 1616) {
                sb.append(cCharAt);
            }
        }
        return sb.toString();
    }

    private static String removeTanween(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (!isTanween(str.charAt(i2))) {
                sb.append(str.charAt(i2));
            }
        }
        return sb.toString();
    }

    public static String restoreHamza(String str, String str2) {
        boolean z2;
        if (str != null && str2 != null && !str.isEmpty() && !str2.isEmpty()) {
            String[] strArrSplit = str.split("\\s+");
            String[] strArrSplit2 = str2.split("\\s+");
            if (strArrSplit.length != 0 && strArrSplit2.length != 0) {
                if (strArrSplit.length == strArrSplit2.length) {
                    StringBuilder sb = new StringBuilder();
                    for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                        if (i2 > 0) {
                            sb.append(" ");
                        }
                        sb.append(preserveExactHamzas(strArrSplit[i2], strArrSplit2[i2]));
                    }
                    return sb.toString();
                }
                StringBuilder sb2 = new StringBuilder();
                int i3 = 0;
                for (int i4 = 0; i4 < strArrSplit2.length; i4++) {
                    if (i4 > 0) {
                        sb2.append(" ");
                    }
                    if (i3 >= strArrSplit.length || !wordsMatch(strArrSplit[i3], strArrSplit2[i4])) {
                        int i5 = i3 + 1;
                        while (true) {
                            if (i5 >= strArrSplit.length || i5 > i3 + 3) {
                                z2 = false;
                                break;
                            }
                            if (wordsMatch(strArrSplit[i5], strArrSplit2[i4])) {
                                sb2.append(preserveExactHamzas(strArrSplit[i5], strArrSplit2[i4]));
                                i3 = i5 + 1;
                                z2 = true;
                                break;
                            }
                            i5++;
                        }
                        if (!z2) {
                            sb2.append(strArrSplit2[i4]);
                        }
                    } else {
                        sb2.append(preserveExactHamzas(strArrSplit[i3], strArrSplit2[i4]));
                        i3++;
                    }
                }
                return sb2.toString();
            }
        }
        return str2;
    }

    public static String sanitizeCharVowels(char c2, String str) {
        if (str != null && !str.isEmpty()) {
            if (c2 == 1571) {
                if (str.indexOf(1616) != -1) {
                    str = str.replace((char) 1616, (char) 1614);
                }
                return str.indexOf(1613) != -1 ? str.replace((char) 1613, (char) 1611) : str;
            }
            if (c2 == 1573) {
                if (str.indexOf(1614) != -1 || str.indexOf(1615) != -1) {
                    str = str.replace((char) 1614, (char) 1616).replace((char) 1615, (char) 1616);
                }
                return (str.indexOf(1611) == -1 && str.indexOf(1612) == -1) ? str : str.replace((char) 1611, (char) 1613).replace((char) 1612, (char) 1613);
            }
            if (c2 != 1572) {
                int i2 = 0;
                if (c2 == 1570) {
                    StringBuilder sb = new StringBuilder();
                    while (i2 < str.length()) {
                        char cCharAt = str.charAt(i2);
                        if (cCharAt != 1614 && cCharAt != 1615 && cCharAt != 1616 && cCharAt != 1618) {
                            sb.append(cCharAt);
                        }
                        i2++;
                    }
                    return sb.toString();
                }
                if (c2 == 1609) {
                    StringBuilder sb2 = new StringBuilder();
                    while (i2 < str.length()) {
                        char cCharAt2 = str.charAt(i2);
                        if (cCharAt2 != 1614 && cCharAt2 != 1615 && cCharAt2 != 1616 && cCharAt2 != 1618) {
                            sb2.append(cCharAt2);
                        }
                        i2++;
                    }
                    return sb2.toString();
                }
            } else if (str.indexOf(1616) != -1) {
                return str.replace((char) 1616, (char) 1614);
            }
        }
        return str;
    }

    public static String sukoonizeEndOfSentence(String str) {
        return FasihPrepHelper.pausalEnding(str);
    }

    public static String swapTanweenFathaAlif(String str) {
        return (str == null || str.isEmpty()) ? str : str.replaceAll("(?<!و|وّ)ًا", "اً").replace("ًى", "ىً");
    }

    private static boolean wordsMatch(String str, String str2) {
        return flattenWord(str).equals(flattenWord(str2));
    }

    public static String normalize(String str, boolean z2) {
        if (str == null || str.trim().isEmpty()) {
            return str;
        }
        if (z2) {
            try {
                String singleCharName = getSingleCharName(str);
                if (singleCharName != null) {
                    return singleCharName;
                }
            } catch (Exception unused) {
            }
        }
        String strReplace = str.replace("ـ", "");
        if (z2) {
            try {
                String singleCharName2 = getSingleCharName(strReplace);
                if (singleCharName2 != null) {
                    return singleCharName2;
                }
            } catch (Exception unused2) {
            }
        }
        strReplace = ArNorm.normalize(ArNorm.foldDigits(strReplace));
        return !useBilingual ? LatinTransliterator.transliterate(strReplace) : strReplace;
    }
}
