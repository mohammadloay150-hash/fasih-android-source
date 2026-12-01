package org.pbt.fasih;

import android.content.Context;
import android.util.Log;
import j$.util.List$EL;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class DictionaryManager {
    private static final String AR_ANY_PRECEDING = "[\\u0621-\\u064A\\u0670\\u0671\\u064B-\\u065F\\u0640]";
    private static final String AR_LETTER = "[\\u0621-\\u064A\\u0670\\u0671]";
    private static final String DEFAULT_DIC_ASSET = "Dictionaries/Default-dic.json";
    private static final String EMOJI_ASSET = "Dictionaries/emojis.json";
    public static final String PREF_READ_EMOJIS = "read_emojis";
    private static final String TAG = "DictionaryManager";
    private static final String TASHKEEL_PATTERN = "[\\u064B-\\u065F\\u0670\\u0640]*";
    private static final String USER_DIC_DIR = "Dictionaries";
    private static final String USER_DIC_FILE = "user-dic.json";
    private static final Map<String, String> charNames = new HashMap();
    private static final Map<String, String> diacriticNames = new HashMap();
    private static final Map<String, String> symbols = new HashMap();
    private static final Map<String, String> currencies = new HashMap();
    private static final Map<String, String> abbreviations = new HashMap();
    private static final Map<String, String> phraseRules = new HashMap();
    private static final List<CompiledRule> defaultCompiledRules = new ArrayList();
    private static volatile boolean isDefaultLoaded = false;
    private static final Object defaultLock = new Object();
    static final TrieNode emojiRoot = new TrieNode(0);
    static final Map<String, String> allEmojiAndSymbols = new HashMap();
    static volatile boolean isEmojiLoaded = false;
    private static final Object emojiLock = new Object();

    public static class CompiledRule {
        final char filterChar;
        final String original;
        final Pattern pattern;
        final String quotedReplacement;
        final String replacement;

        public CompiledRule(String str, String str2, Pattern pattern) {
            this.original = str;
            this.replacement = str2;
            this.pattern = pattern;
            this.quotedReplacement = Matcher.quoteReplacement(str2);
            String strTrim = str.replaceAll("[\\u064B-\\u065F\\u0670\\u0640]", "").trim();
            char c2 = 0;
            for (int i2 = 0; i2 < strTrim.length(); i2++) {
                char cCharAt = strTrim.charAt(i2);
                if ("بتثجحخدذرزسشصضطظعغفقكلمنهة".indexOf(cCharAt) != -1) {
                    c2 = cCharAt;
                    break;
                }
            }
            this.filterChar = c2;
        }
    }

    public static class IndexedUserEntry {
        private final UserEntry entry;
        private final int index;

        public IndexedUserEntry(int i2, UserEntry userEntry) {
            this.index = i2;
            this.entry = userEntry;
        }

        public UserEntry getEntry() {
            return this.entry;
        }

        public int getIndex() {
            return this.index;
        }
    }

    public static class TrieNode {
        Map<Character, TrieNode> children;
        String tts;

        public /* synthetic */ TrieNode(int i2) {
            this();
        }

        private TrieNode() {
        }
    }

    public static final class UserDict {
        private final File file;
        private final List<UserEntry> entries = new ArrayList();
        private long lastLoadedModifiedTime = 0;
        private final List<CompiledRule> compiledRules = new ArrayList();
        private List<UserDictEngine.CompiledUserRule> engineRules = Collections.emptyList();

        public static class CompiledRule {
            final String original;
            final Pattern pattern;
            final String quotedReplacement;
            final String replacement;

            public CompiledRule(String str, String str2, Pattern pattern) {
                this.original = str;
                this.replacement = str2;
                this.pattern = pattern;
                this.quotedReplacement = Matcher.quoteReplacement(str2);
            }
        }

        public UserDict(Context context) {
            File file = new File(context.getFilesDir(), DictionaryManager.USER_DIC_DIR);
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(file, DictionaryManager.USER_DIC_FILE);
            this.file = file2;
            File file3 = new File(context.getFilesDir(), "user_dictionary.json");
            if (file3.exists() && !file2.exists()) {
                file3.renameTo(file2);
            }
            load();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static /* synthetic */ int lambda$rebuildCompiledRules$0(UserEntry userEntry, UserEntry userEntry2) {
            return Integer.compare(userEntry2.getOriginal().length(), userEntry.getOriginal().length());
        }

        private void rebuildCompiledRules() {
            this.engineRules = UserDictEngine.compileRules(this.entries);
        }

        private synchronized void save() {
            try {
                try {
                    JSONArray jSONArray = new JSONArray();
                    for (UserEntry userEntry : this.entries) {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("original", userEntry.getOriginal());
                        jSONObject.put("replacement", userEntry.getReplacement());
                        jSONArray.put(jSONObject);
                    }
                    FileOutputStream fileOutputStream = new FileOutputStream(this.file);
                    try {
                        fileOutputStream.write(jSONArray.toString(2).getBytes(StandardCharsets.UTF_8));
                        fileOutputStream.close();
                        this.lastLoadedModifiedTime = this.file.lastModified();
                        rebuildCompiledRules();
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (Exception e2) {
                    Log.e(DictionaryManager.TAG, "Failed to save user dictionary", e2);
                }
            } catch (Throwable th3) {
                rebuildCompiledRules();
                throw th3;
            }
        }

        public static boolean validateDictionaryJson(String str) {
            if (str != null && !str.isEmpty()) {
                try {
                    JSONArray jSONArray = new JSONArray(str);
                    if (jSONArray.length() == 0) {
                        return false;
                    }
                    int i2 = 0;
                    while (true) {
                        boolean z2 = true;
                        if (i2 >= jSONArray.length()) {
                            return true;
                        }
                        JSONObject jSONObject = jSONArray.getJSONObject(i2);
                        boolean z3 = jSONObject.has("original") && jSONObject.has("replacement");
                        if (!jSONObject.has("cp") || !jSONObject.has("tts")) {
                            z2 = false;
                        }
                        if (!z3 && !z2) {
                            return false;
                        }
                        String strTrim = jSONObject.optString("original", jSONObject.optString("cp", "")).trim();
                        String strTrim2 = jSONObject.optString("replacement", jSONObject.optString("tts", "")).trim();
                        if (strTrim.isEmpty() || strTrim2.isEmpty()) {
                            break;
                        }
                        i2++;
                    }
                    return false;
                } catch (Exception unused) {
                }
            }
            return false;
        }

        public synchronized void add(String str, String str2) {
            if (str != null) {
                if (!str.trim().isEmpty() && str2 != null && !str2.trim().isEmpty()) {
                    checkAndReload();
                    this.entries.add(new UserEntry(str, str2));
                    save();
                }
            }
        }

        public synchronized String applyReplacements(String str) {
            if (str != null) {
                if (!str.isEmpty()) {
                    checkAndReload();
                    return UserDictEngine.applyProtected(str, this.engineRules);
                }
            }
            return str;
        }

        public synchronized void checkAndReload() {
            File file = this.file;
            if (file != null && file.exists() && this.file.lastModified() != this.lastLoadedModifiedTime) {
                load();
            }
        }

        public synchronized void clearAll() {
            this.entries.clear();
            save();
        }

        public synchronized void delete(int i2) {
            checkAndReload();
            if (i2 >= 0 && i2 < this.entries.size()) {
                this.entries.remove(i2);
                save();
            }
        }

        public synchronized List<UserEntry> getAll() {
            checkAndReload();
            return new ArrayList(this.entries);
        }

        public File getFile() {
            return this.file;
        }

        public synchronized int importEntries(InputStream inputStream) {
            int i2;
            try {
                try {
                    StringBuilder sb = new StringBuilder();
                    byte[] bArr = new byte[8192];
                    while (true) {
                        int i3 = inputStream.read(bArr);
                        if (i3 == -1) {
                            break;
                        }
                        sb.append(new String(bArr, 0, i3, StandardCharsets.UTF_8));
                        throw th;
                    }
                    String strTrim = sb.toString().trim();
                    if (!validateDictionaryJson(strTrim)) {
                        return -1;
                    }
                    checkAndReload();
                    JSONArray jSONArray = new JSONArray(strTrim);
                    int i4 = 0;
                    for (i2 = 0; i2 < jSONArray.length(); i2++) {
                        JSONObject jSONObject = jSONArray.getJSONObject(i2);
                        String strTrim2 = jSONObject.optString("original", jSONObject.optString("cp", "")).trim();
                        String strTrim3 = jSONObject.optString("replacement", jSONObject.optString("tts", "")).trim();
                        if (!strTrim2.isEmpty() && !strTrim3.isEmpty()) {
                            Iterator<UserEntry> it = this.entries.iterator();
                            while (true) {
                                if (!it.hasNext()) {
                                    this.entries.add(new UserEntry(strTrim2, strTrim3));
                                    i4++;
                                    break;
                                }
                                UserEntry next = it.next();
                                if (next.getOriginal().equals(strTrim2) && next.getReplacement().equals(strTrim3)) {
                                    break;
                                }
                            }
                        }
                    }
                    if (i4 > 0) {
                        save();
                    }
                    return i4;
                } catch (Exception e2) {
                    Log.e(DictionaryManager.TAG, "Failed to import dictionary", e2);
                    return -1;
                }
            } catch (Throwable th) {
                throw th;
            }
            throw th;
        }

        public synchronized void load() {
            this.entries.clear();
            File file = this.file;
            if (file != null && file.exists()) {
                try {
                    this.lastLoadedModifiedTime = this.file.lastModified();
                    try {
                        FileInputStream fileInputStream = new FileInputStream(this.file);
                        try {
                            byte[] bArr = new byte[(int) this.file.length()];
                            int i2 = fileInputStream.read(bArr);
                            if (i2 <= 0) {
                                fileInputStream.close();
                                rebuildCompiledRules();
                                return;
                            }
                            JSONArray jSONArray = new JSONArray(new String(bArr, 0, i2, StandardCharsets.UTF_8));
                            for (int i3 = 0; i3 < jSONArray.length(); i3++) {
                                JSONObject jSONObject = jSONArray.getJSONObject(i3);
                                String strTrim = jSONObject.optString("original", "").trim();
                                String strTrim2 = jSONObject.optString("replacement", "").trim();
                                if (!strTrim.isEmpty() && !strTrim2.isEmpty()) {
                                    this.entries.add(new UserEntry(strTrim, strTrim2));
                                }
                            }
                            fileInputStream.close();
                            rebuildCompiledRules();
                            return;
                        } catch (Throwable th) {
                            try {
                                fileInputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    } catch (Exception e2) {
                        Log.e(DictionaryManager.TAG, "Failed to load user dictionary", e2);
                    }
                } catch (Throwable th3) {
                    rebuildCompiledRules();
                    throw th3;
                }
            }
            this.lastLoadedModifiedTime = 0L;
        }

        public synchronized List<IndexedUserEntry> search(String str) {
            try {
                checkAndReload();
                ArrayList arrayList = new ArrayList();
                int i2 = 0;
                if (str != null && !str.trim().isEmpty()) {
                    String lowerCase = str.trim().toLowerCase();
                    while (i2 < this.entries.size()) {
                        UserEntry userEntry = this.entries.get(i2);
                        if (userEntry.getOriginal().toLowerCase().contains(lowerCase) || userEntry.getReplacement().toLowerCase().contains(lowerCase)) {
                            arrayList.add(new IndexedUserEntry(i2, userEntry));
                        }
                        i2++;
                    }
                    return arrayList;
                }
                while (i2 < this.entries.size()) {
                    arrayList.add(new IndexedUserEntry(i2, this.entries.get(i2)));
                    i2++;
                }
                return arrayList;
            } catch (Throwable th) {
                throw th;
            }
        }

        public synchronized void update(int i2, String str, String str2) {
            checkAndReload();
            if (i2 >= 0 && i2 < this.entries.size()) {
                if (str != null && !str.trim().isEmpty() && str2 != null && !str2.trim().isEmpty()) {
                    this.entries.set(i2, new UserEntry(str, str2));
                    save();
                }
            }
        }
    }

    public static class UserEntry {
        private final String original;
        private final String replacement;

        public UserEntry(String str, String str2) {
            this.original = str != null ? str.trim() : "";
            this.replacement = str2 != null ? str2.trim() : "";
        }

        public String getOriginal() {
            return this.original;
        }

        public String getReplacement() {
            return this.replacement;
        }
    }

    public static String applyDefaultRules(String str) {
        char c2;
        if (str != null && !str.isEmpty() && isDefaultLoaded) {
            List<CompiledRule> list = defaultCompiledRules;
            if (!list.isEmpty()) {
                for (CompiledRule compiledRule : list) {
                    if (compiledRule.pattern != null && ((c2 = compiledRule.filterChar) == 0 || str.indexOf(c2) != -1)) {
                        try {
                            str = compiledRule.pattern.matcher(str).replaceAll(compiledRule.quotedReplacement);
                        } catch (Exception unused) {
                        }
                    }
                }
            }
        }
        return str;
    }

    public static String applyDefaultRulesProtected(String str) {
        return NumberRoutingHelper.applyDefaultRulesProtected(str, defaultCompiledRules, isDefaultLoaded);
    }

    public static Pattern buildFlexibleRegex(String str) {
        return FasihPrepHelper.buildFlexibleRegexFasih(str);
    }

    public static Map<String, String> getAbbreviations() {
        return abbreviations;
    }

    public static Map<String, String> getCharNames() {
        return charNames;
    }

    public static Map<String, String> getCurrencies() {
        return currencies;
    }

    public static Map<String, String> getDiacriticNames() {
        return diacriticNames;
    }

    public static String getEmojiOrSymbolName(String str) {
        return EmojiPipelineHelper.getEmojiOrSymbolName(str);
    }

    public static Map<String, String> getPhraseRules() {
        return phraseRules;
    }

    public static Map<String, String> getSymbols() {
        return symbols;
    }

    public static void initEmojiAsync(Context context) {
        EmojiPipelineHelper.setAppContext(context);
        if (isEmojiLoaded) {
            return;
        }
        new Thread(new n(context, 0)).start();
    }

    private static void insertEmoji(String str, String str2) {
        TrieNode trieNode = emojiRoot;
        int i2 = 0;
        for (int i3 = 0; i3 < str.length(); i3++) {
            char cCharAt = str.charAt(i3);
            if (trieNode.children == null) {
                trieNode.children = new HashMap();
            }
            TrieNode trieNode2 = trieNode.children.get(Character.valueOf(cCharAt));
            if (trieNode2 == null) {
                trieNode2 = new TrieNode(i2);
                trieNode.children.put(Character.valueOf(cCharAt), trieNode2);
            }
            trieNode = trieNode2;
        }
        trieNode.tts = str2;
    }

    public static boolean isDefaultLoaded() {
        return isDefaultLoaded;
    }

    public static boolean isEmojiLoaded() {
        return isEmojiLoaded;
    }

    public static boolean isGenuineEmojiOrFlag(String str) {
        return EmojiPipelineHelper.isGenuineEmojiOrFlag(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ int lambda$loadDefault$0(Map.Entry entry, Map.Entry entry2) {
        return Integer.compare(((String) entry2.getKey()).length(), ((String) entry.getKey()).length());
    }

    /* JADX WARN: Code duplicated, block: B:117:0x01bb A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:140:? A[Catch: all -> 0x0014, Exception -> 0x01ab, SYNTHETIC, TRY_LEAVE, TryCatch #2 {Exception -> 0x01ab, blocks: (B:14:0x0017, B:87:0x01a7, B:103:0x01c3, B:102:0x01c0), top: B:113:0x0017, outer: #1 }] */
    /* JADX WARN: Code duplicated, block: B:57:0x00d3  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public static void loadDefault(Context context) {
        byte b2;
        EmojiPipelineHelper.setAppContext(context);
        if (isDefaultLoaded || context == null) {
            return;
        }
        synchronized (defaultLock) {
            try {
                if (isDefaultLoaded) {
                    return;
                }
                try {
                    InputStream inputStreamOpen = context.getAssets().open(DEFAULT_DIC_ASSET);
                    try {
                        InputStreamReader inputStreamReader = new InputStreamReader(inputStreamOpen, StandardCharsets.UTF_8);
                        try {
                            StringBuilder sb = new StringBuilder();
                            char[] cArr = new char[8192];
                            while (true) {
                                int i2 = inputStreamReader.read(cArr);
                                if (i2 == -1) {
                                    break;
                                } else {
                                    sb.append(cArr, 0, i2);
                                }
                                if (inputStreamOpen != null) {
                                    throw th;
                                }
                                try {
                                    inputStreamOpen.close();
                                    throw th;
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                    throw th;
                                }
                            }
                            JSONArray jSONArray = new JSONArray(sb.toString());
                            int length = jSONArray.length();
                            ArrayList<Map.Entry> arrayList = new ArrayList();
                            for (int i3 = 0; i3 < length; i3++) {
                                JSONObject jSONObject = jSONArray.getJSONObject(i3);
                                String strOptString = jSONObject.optString("cp");
                                String strOptString2 = jSONObject.optString("tts");
                                String strOptString3 = jSONObject.optString("type", "char");
                                if (strOptString != null && !strOptString.isEmpty() && strOptString2 != null && !strOptString2.isEmpty()) {
                                    switch (strOptString3.hashCode()) {
                                        case -1960645810:
                                            if (strOptString3.equals("abbreviation")) {
                                                b2 = 2;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        case -988963143:
                                            if (strOptString3.equals("phrase")) {
                                                b2 = 0;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        case -887523944:
                                            if (strOptString3.equals("symbol")) {
                                                b2 = 4;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        case 3052374:
                                            if (strOptString3.equals("char")) {
                                                b2 = 6;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        case 3655434:
                                            if (strOptString3.equals("word")) {
                                                b2 = 1;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        case 575402001:
                                            if (strOptString3.equals("currency")) {
                                                b2 = 3;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        case 1085992944:
                                            if (strOptString3.equals("diacritic")) {
                                                b2 = 5;
                                            } else {
                                                b2 = -1;
                                            }
                                            break;
                                        default:
                                            b2 = -1;
                                            break;
                                    }
                                    if (b2 == 0 || b2 == 1) {
                                        String strAdaptDefaultDictEntry = FasihPrepHelper.adaptDefaultDictEntry(strOptString, strOptString2);
                                        if (strAdaptDefaultDictEntry != null) {
                                            phraseRules.put(strOptString, strAdaptDefaultDictEntry);
                                            if (strOptString.replaceAll("[\\u064B-\\u065F\\u0670\\u0640]", "").trim().length() > 1 && !strOptString.equals(strAdaptDefaultDictEntry)) {
                                                arrayList.add(new AbstractMap.SimpleEntry(strOptString, strAdaptDefaultDictEntry));
                                            }
                                        }
                                    } else if (b2 == 2) {
                                        abbreviations.put(strOptString, strOptString2);
                                    } else if (b2 == 3) {
                                        currencies.put(strOptString, strOptString2);
                                    } else if (b2 == 4) {
                                        symbols.put(strOptString, strOptString2);
                                    } else if (b2 != 5) {
                                        charNames.put(strOptString, strOptString2);
                                    } else {
                                        diacriticNames.put(strOptString, strOptString2);
                                    }
                                }
                            }
                            FasihPrepHelper.addFasihExtraWordRules(phraseRules, arrayList);
                            List$EL.sort(arrayList, new K.a(2));
                            defaultCompiledRules.clear();
                            for (Map.Entry entry : arrayList) {
                                Pattern patternBuildFlexibleRegex = buildFlexibleRegex((String) entry.getKey());
                                if (patternBuildFlexibleRegex != null) {
                                    defaultCompiledRules.add(new CompiledRule((String) entry.getKey(), (String) entry.getValue(), patternBuildFlexibleRegex));
                                }
                            }
                            isDefaultLoaded = true;
                            Log.i(TAG, "Default dictionary loaded: " + defaultCompiledRules.size() + " active speech rules, " + length + " total entries.");
                            inputStreamReader.close();
                            if (inputStreamOpen != null) {
                                inputStreamOpen.close();
                            }
                        } catch (Throwable th2) {
                            try {
                                inputStreamReader.close();
                                throw th2;
                            } catch (Throwable th3) {
                                th2.addSuppressed(th3);
                                throw th2;
                            }
                        }
                    } catch (Throwable th4) {
                        if (inputStreamOpen != null) {
                            throw th4;
                        }
                        inputStreamOpen.close();
                        throw th4;
                    }
                } catch (Exception e2) {
                    Log.e(TAG, "Error loading Default-dic.json", e2);
                }
            } catch (Throwable th5) {
                throw th5;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:64:0x00be A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static void loadEmoji(Context context) {
        int i2;
        if (isEmojiLoaded || context == null) {
            return;
        }
        synchronized (emojiLock) {
            if (isEmojiLoaded) {
                return;
            }
            try {
                InputStream inputStreamOpen = context.getAssets().open(EMOJI_ASSET);
                try {
                    InputStreamReader inputStreamReader = new InputStreamReader(inputStreamOpen, StandardCharsets.UTF_8);
                    try {
                        StringBuilder sb = new StringBuilder();
                        char[] cArr = new char[8192];
                        while (true) {
                            int i3 = inputStreamReader.read(cArr);
                            if (i3 == -1) {
                                break;
                            } else {
                                sb.append(cArr, 0, i3);
                            }
                            if (inputStreamOpen != null) {
                                try {
                                    inputStreamOpen.close();
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                }
                            }
                            throw th;
                        }
                        JSONArray jSONArray = new JSONArray(sb.toString());
                        int length = jSONArray.length();
                        int i4 = 0;
                        for (i2 = 0; i2 < length; i2++) {
                            JSONObject jSONObject = jSONArray.getJSONObject(i2);
                            String strOptString = jSONObject.optString("cp");
                            String strOptString2 = jSONObject.optString("tts");
                            if (strOptString != null && !strOptString.isEmpty() && strOptString2 != null && !strOptString2.isEmpty()) {
                                allEmojiAndSymbols.put(strOptString, strOptString2);
                                if (isGenuineEmojiOrFlag(strOptString)) {
                                    insertEmoji(strOptString, strOptString2);
                                    i4++;
                                }
                            }
                        }
                        isEmojiLoaded = true;
                        Log.i(TAG, "Emoji dictionary loaded: " + i4 + " continuous emojis/flags, " + length + " total symbols.");
                        inputStreamReader.close();
                        if (inputStreamOpen != null) {
                            inputStreamOpen.close();
                        }
                    } catch (Throwable th2) {
                        try {
                            inputStreamReader.close();
                        } catch (Throwable th3) {
                            th2.addSuppressed(th3);
                        }
                        throw th2;
                    }
                } catch (Throwable th4) {
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                    throw th4;
                }
            } catch (Exception e2) {
                Log.e(TAG, "Failed to load emojis.json", e2);
            }
        }
    }

    public static String replaceEmojis(String str) {
        return EmojiPipelineHelper.replaceEmojis(str);
    }
}
