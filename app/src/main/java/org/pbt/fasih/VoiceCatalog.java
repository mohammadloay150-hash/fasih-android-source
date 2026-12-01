package org.pbt.fasih;

import android.content.Context;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.speech.tts.Voice;
import android.text.TextUtils;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceCatalog {
    private static final String ARABIC_CACHE_FILE = "arabic_voices.json";
    public static final String ARABIC_VOICES_JSON_URL = "https://raw.githubusercontent.com/PlanetBlindTech/Fasih-Android/main/catalog/voices.json";
    private static final String CACHE_DIR = "cache";
    private static final String PREF_VERSIONS = "voice_versions";

    public static void clearInstalledVersion(Context context, String str) {
        VoiceVersionHelper.clearInstalledVoice(context, str);
    }

    public static int getInstalledVersion(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        return VoiceVersionHelper.getInstalledVersionInt(context, voiceSpec);
    }

    public static String getLocalizedLanguageName(Context context, String str) {
        return UnitsPackageHelper.getLocalizedLanguageName(context, str);
    }

    public static boolean hasUpdateAvailable(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        return VoiceVersionHelper.hasUpdateAvailable(context, voiceSpec);
    }

    public static boolean isVoiceInstalled(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        return VoiceSortHelper.isVoiceInstalledRobust(context, voiceSpec);
    }

    public static void setInstalledVersion(Context context, String str, int i2) {
        VoiceVersionHelper.setInstalledVersionString(context, str, String.valueOf(Math.max(1, i2)));
    }

    public static final class InstalledVoice {
        public final String displayName;
        public final String displayWithLanguage;
        public final String engineName;
        public final String folderId;
        public final boolean isArabic;
        public final String langDirName;

        public InstalledVoice(String str, String str2, String str3, boolean z2, String str4, String str5) {
            this.engineName = str;
            this.folderId = str2;
            this.langDirName = str3;
            this.isArabic = z2;
            this.displayName = str4;
            this.displayWithLanguage = str5;
        }
    }

    private VoiceCatalog() {
    }

    public static boolean isArabicLocale(Context context) {
        String language;
        if (context == null) {
            return "ar".equalsIgnoreCase(Locale.getDefault().getLanguage());
        }
        try {
            Configuration configuration = context.getResources().getConfiguration();
            if (Build.VERSION.SDK_INT >= 24 && !configuration.getLocales().isEmpty()) {
                language = configuration.getLocales().get(0).getLanguage();
            } else if (configuration.locale == null) {
                language = null;
            } else {
                language = configuration.locale.getLanguage();
            }
            if (TextUtils.isEmpty(language)) {
                language = Locale.getDefault().getLanguage();
            }
            return "ar".equalsIgnoreCase(language);
        } catch (Throwable th) {
            return "ar".equalsIgnoreCase(Locale.getDefault().getLanguage());
        }
    }

    public static boolean isNetworkAvailable(Context context) {
        NetworkCapabilities networkCapabilities;
        if (context == null) {
            return false;
        }
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
            if (connectivityManager == null) {
                return true;
            }
            Network activeNetwork = connectivityManager.getActiveNetwork();
            if (activeNetwork == null || (networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)) == null || !networkCapabilities.hasCapability(12)) {
                return false;
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    public static File getDataDir(Context context) {
        if (context == null) {
            return null;
        }
        try {
            File filesDir = context.getFilesDir();
            if (filesDir == null) {
                return null;
            }
            return new File(filesDir, "data");
        } catch (Throwable th) {
            return null;
        }
    }

    public static File getVoiceFolder(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        return new File(getDataDir(context), "voices/" + voiceSpec.voiceDirLang + "/" + voiceSpec.id);
    }

    public static boolean isVoiceFolderValid(File file) {
        if (file == null || !file.isDirectory()) {
            return false;
        }
        if (UnitsPackageHelper.isUnitVoiceFolderValid(file)) {
            return true;
        }
        if (!new File(file, "voice.info").isFile()) {
            return false;
        }
        File file2 = new File(file, "24000/voice.data");
        if (file2.isFile() && file2.length() > 10000) {
            return true;
        }
        File file3 = new File(file, "16000/voice.data");
        return file3.isFile() && file3.length() > 10000;
    }

    public static String readVoiceInfoField(File file, String str, String str2) {
        if (file == null || !file.isFile()) {
            return str2;
        }
        BufferedReader bufferedReader = null;
        try {
            try {
                BufferedReader bufferedReader2 = new BufferedReader(new FileReader(file));
                try {
                    String str3 = str + "=";
                    while (true) {
                        String line = bufferedReader2.readLine();
                        if (line != null) {
                            String strTrim = line.trim();
                            if (strTrim.startsWith(str3)) {
                                String strTrim2 = strTrim.substring(str3.length()).trim();
                                if (!strTrim2.isEmpty()) {
                                    try {
                                        bufferedReader2.close();
                                    } catch (Throwable th) {
                                    }
                                    return strTrim2;
                                }
                            }
                        } else {
                            bufferedReader2.close();
                            break;
                        }
                    }
                } catch (Throwable th2) {
                    bufferedReader = bufferedReader2;
                    if (bufferedReader != null) {
                        bufferedReader.close();
                    }
                    return str2;
                }
            } catch (Throwable th3) {
            }
        } catch (Throwable th4) {
        }
        return str2;
    }

    public static List<VoiceCatalogData.VoiceSpec> getCachedArabicVoices(Context context) {
        if (context != null) {
            List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = UnitsPackageHelper.getCachedArabicVoices(context);
            if (cachedArabicVoices != null && !cachedArabicVoices.isEmpty()) {
                return cachedArabicVoices;
            }
            try {
                File filesDir = context.getFilesDir();
                if (filesDir != null) {
                    File file = new File(new File(filesDir, CACHE_DIR), ARABIC_CACHE_FILE);
                    if (file.isFile() && file.length() > 10) {
                        FileInputStream fileInputStream = new FileInputStream(file);
                        try {
                            byte[] bArr = new byte[(int) file.length()];
                            int i2 = fileInputStream.read(bArr);
                            if (i2 > 0) {
                                List<VoiceCatalogData.VoiceSpec> arabicVoicesJson = parseArabicVoicesJson(new String(bArr, 0, i2, StandardCharsets.UTF_8));
                                if (!arabicVoicesJson.isEmpty()) {
                                    fileInputStream.close();
                                    return arabicVoicesJson;
                                }
                            }
                            fileInputStream.close();
                        } catch (Throwable th) {
                            try {
                                fileInputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    }
                }
            } catch (Throwable th3) {
            }
        }
        return VoiceCatalogData.getDefaultArabicVoices();
    }

    public static List<VoiceCatalogData.VoiceSpec> fetchAndCacheArabicVoices(Context context) {
        if (context == null || !isNetworkAvailable(context) || UnitsPackageHelper.fetchAndCacheUnifiedCatalog(context) == null) {
            return null;
        }
        return UnitsPackageHelper.getCachedArabicVoices(context);
    }

    private static List<VoiceCatalogData.VoiceSpec> legacyFetchUnused_noop(Context context) {
        HttpURLConnection httpURLConnection;
        BufferedInputStream bufferedInputStream;
        if (context == null) {
            return null;
        }
        try {
            httpURLConnection = (HttpURLConnection) new URL("https://raw.githubusercontent.com/PlanetBlindTech/Fasih-Android/main/catalog/voices.json?t=" + System.currentTimeMillis()).openConnection();
            try {
                httpURLConnection.setConnectTimeout(10000);
                httpURLConnection.setReadTimeout(12000);
                httpURLConnection.setUseCaches(false);
                httpURLConnection.setRequestProperty("Cache-Control", "no-cache");
                httpURLConnection.setRequestProperty("User-Agent", "Fasih-Android");
                if (httpURLConnection.getResponseCode() != 200) {
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (Throwable th) {
                        }
                    }
                    return null;
                }
                bufferedInputStream = new BufferedInputStream(httpURLConnection.getInputStream(), 8192);
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[4096];
                    int i2 = 0;
                    while (true) {
                        int i3 = bufferedInputStream.read(bArr);
                        if (i3 == -1) {
                            List<VoiceCatalogData.VoiceSpec> arabicVoicesJson = parseArabicVoicesJson(new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8));
                            if (arabicVoicesJson.isEmpty()) {
                                try {
                                    bufferedInputStream.close();
                                } catch (Throwable th2) {
                                }
                                if (httpURLConnection != null) {
                                    try {
                                        httpURLConnection.disconnect();
                                    } catch (Throwable th3) {
                                    }
                                }
                                return null;
                            }
                            VoiceVersionHelper.snapshotInstalledArabicMetadata(context);
                            File file = new File(context.getFilesDir(), CACHE_DIR);
                            if (!file.exists()) {
                                file.mkdirs();
                            }
                            File file2 = new File(file, ARABIC_CACHE_FILE);
                            File file3 = new File(file, "arabic_voices.json.tmp");
                            FileOutputStream fileOutputStream = new FileOutputStream(file3);
                            try {
                                fileOutputStream.write(byteArrayOutputStream.toByteArray());
                                fileOutputStream.flush();
                                fileOutputStream.close();
                                if (!file3.renameTo(file2)) {
                                    if (file2.exists()) {
                                        file2.delete();
                                    }
                                    file3.renameTo(file2);
                                }
                                try {
                                    bufferedInputStream.close();
                                } catch (Throwable th4) {
                                }
                                if (httpURLConnection != null) {
                                    try {
                                        httpURLConnection.disconnect();
                                    } catch (Throwable th5) {
                                    }
                                }
                                return arabicVoicesJson;
                            } catch (Throwable th6) {
                                try {
                                    fileOutputStream.close();
                                } catch (Throwable th7) {
                                    th6.addSuppressed(th7);
                                }
                                throw th6;
                            }
                        }
                        i2 += i3;
                        if (i2 > 524288) {
                            try {
                                bufferedInputStream.close();
                            } catch (Throwable th8) {
                            }
                            if (httpURLConnection != null) {
                                try {
                                    httpURLConnection.disconnect();
                                } catch (Throwable th9) {
                                }
                            }
                            return null;
                        }
                        byteArrayOutputStream.write(bArr, 0, i3);
                    }
                } catch (Throwable th10) {
                }
            } catch (Throwable th11) {
                bufferedInputStream = null;
            }
        } catch (Throwable th12) {
            httpURLConnection = null;
            bufferedInputStream = null;
        }
        if (bufferedInputStream != null) {
            try {
                bufferedInputStream.close();
            } catch (Throwable th13) {
            }
        }
        if (httpURLConnection != null) {
            try {
                httpURLConnection.disconnect();
            } catch (Throwable th14) {
            }
        }
        return null;
    }

    public static List<VoiceCatalogData.VoiceSpec> parseArabicVoicesJson(String str) {
        int i2;
        ArrayList arrayList = new ArrayList();
        if (TextUtils.isEmpty(str)) {
            return arrayList;
        }
        try {
            JSONArray jSONArrayOptJSONArray = new JSONObject(str).optJSONArray("voices");
            if (jSONArrayOptJSONArray == null) {
                return arrayList;
            }
            int i3 = 0;
            while (i3 < jSONArrayOptJSONArray.length()) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i3);
                if (jSONObjectOptJSONObject == null) {
                    i2 = i3;
                } else {
                    String strTrim = jSONObjectOptJSONObject.optString("id", "").trim();
                    String strTrim2 = jSONObjectOptJSONObject.optString("nameAr", strTrim).trim();
                    String strTrim3 = jSONObjectOptJSONObject.optString("nameEn", strTrim).trim();
                    String strTrim4 = jSONObjectOptJSONObject.optString(ImportConfigService.EXTRA_LANGUAGE, "Arabic_fasih").trim();
                    String jsonVersion = VoiceVersionHelper.parseJsonVersion(jSONObjectOptJSONObject);
                    int iExtractMajorInt = VoiceVersionHelper.extractMajorInt(jsonVersion);
                    String strTrim5 = jSONObjectOptJSONObject.optString("downloadUrl", "").trim();
                    String strTrim6 = jSONObjectOptJSONObject.optString("sampleUrl", "").trim();
                    i2 = i3;
                    long jOptLong = jSONObjectOptJSONObject.optLong("sizeBytes", 0L);
                    String strTrim7 = jSONObjectOptJSONObject.optString("sha256", "").trim();
                    boolean zOptBoolean = jSONObjectOptJSONObject.optBoolean("hasConsonantRepair", !"Zayd".equalsIgnoreCase(strTrim));
                    if (!strTrim.isEmpty() && !strTrim5.isEmpty()) {
                        VoiceCatalogData.VoiceSpec voiceSpec = new VoiceCatalogData.VoiceSpec(strTrim, strTrim3, strTrim2, strTrim4, "Arabic", iExtractMajorInt, strTrim5, null, strTrim7.isEmpty() ? null : strTrim7, jOptLong, strTrim6.isEmpty() ? null : strTrim6, !strTrim6.isEmpty(), zOptBoolean);
                        voiceSpec.versionName = jsonVersion;
                        arrayList.add(voiceSpec);
                    }
                }
                i3 = i2 + 1;
            }
        } catch (Throwable th) {
        }
        return arrayList;
    }

    public static List<VoiceCatalogData.LanguageSpec> getLanguages(Context context) {
        List<VoiceCatalogData.LanguageSpec> cachedUnifiedLanguages = UnitsPackageHelper.getCachedUnifiedLanguages(context);
        return (cachedUnifiedLanguages == null || cachedUnifiedLanguages.isEmpty()) ? VoiceCatalogData.getAllLanguages(getCachedArabicVoices(context)) : cachedUnifiedLanguages;
    }

    public static VoiceCatalogData.LanguageSpec findLanguage(Context context, String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        List<VoiceCatalogData.LanguageSpec> languages = getLanguages(context);
        for (int i2 = 0; i2 < languages.size(); i2++) {
            if (languages.get(i2).id.equalsIgnoreCase(str)) {
                return languages.get(i2);
            }
        }
        return null;
    }

    private static String legacyGetLocalizedLanguageName_unused(Context context, String str) {
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        boolean zIsArabicLocale = isArabicLocale(context);
        if ("Arabic".equalsIgnoreCase(str) || "Arabic_fasih".equalsIgnoreCase(str)) {
            if (zIsArabicLocale) {
                return context != null ? context.getString(R.string.lang_arabic) : "العربية";
            }
            return "Arabic";
        }
        List<VoiceCatalogData.LanguageSpec> languages = getLanguages(context);
        for (int i2 = 0; i2 < languages.size(); i2++) {
            VoiceCatalogData.LanguageSpec languageSpec = languages.get(i2);
            if (languageSpec.id.equalsIgnoreCase(str)) {
                return zIsArabicLocale ? languageSpec.nameAr : languageSpec.nameEn;
            }
        }
        return str;
    }

    public static String getLocalizedVoiceName(Context context, String str) {
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        boolean zIsArabicLocale = isArabicLocale(context);
        List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = getCachedArabicVoices(context);
        for (int i2 = 0; i2 < cachedArabicVoices.size(); i2++) {
            VoiceCatalogData.VoiceSpec voiceSpec = cachedArabicVoices.get(i2);
            if (voiceSpec.id.equalsIgnoreCase(str) || voiceSpec.nameAr.equals(str) || voiceSpec.nameEn.equalsIgnoreCase(str)) {
                return voiceSpec.nameEn;
            }
        }
        String str2 = "SLT";
        if (!"Slt".equalsIgnoreCase(str) && !"SLT".equalsIgnoreCase(str)) {
            str2 = "BDL";
            if (!"Bdl".equalsIgnoreCase(str) && !"BDL".equalsIgnoreCase(str)) {
                String strLookupSavedOrDefaultVoiceName = VoiceVersionHelper.lookupSavedOrDefaultVoiceName(context, str, zIsArabicLocale);
                return strLookupSavedOrDefaultVoiceName != null ? strLookupSavedOrDefaultVoiceName : str;
            }
        }
        return str2;
    }

    public static List<InstalledVoice> getInstalledArabicVoices(Context context) {
        ArrayList arrayList = new ArrayList();
        File dataDir = getDataDir(context);
        if (dataDir == null) {
            return arrayList;
        }
        isArabicLocale(context);
        String localizedLanguageName = getLocalizedLanguageName(context, "Arabic");
        File file = new File(dataDir, "voices/Arabic");
        List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = getCachedArabicVoices(context);
        ArrayList arrayList2 = new ArrayList();
        for (int i2 = 0; i2 < cachedArabicVoices.size(); i2++) {
            VoiceCatalogData.VoiceSpec voiceSpec = cachedArabicVoices.get(i2);
            File file2 = new File(file, voiceSpec.id);
            if (isVoiceFolderValid(file2)) {
                String voiceInfoField = readVoiceInfoField(new File(file2, "voice.info"), "name", voiceSpec.id);
                String str = voiceSpec.nameEn;
                arrayList.add(new InstalledVoice(voiceInfoField, voiceSpec.id, "Arabic", true, str, str + " - " + localizedLanguageName));
                arrayList2.add(voiceSpec.id.toLowerCase(Locale.ROOT));
            }
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file3 : fileArrListFiles) {
                if (file3 != null && file3.isDirectory() && isVoiceFolderValid(file3) && !arrayList2.contains(file3.getName().toLowerCase(Locale.ROOT))) {
                    String voiceInfoField2 = readVoiceInfoField(new File(file3, "voice.info"), "name", file3.getName());
                    String localizedVoiceName = getLocalizedVoiceName(context, voiceInfoField2);
                    arrayList.add(new InstalledVoice(voiceInfoField2, file3.getName(), "Arabic", true, localizedVoiceName, localizedVoiceName + " - " + localizedLanguageName));
                }
            }
        }
        return arrayList;
    }

    public static List<InstalledVoice> getInstalledSecondaryVoices(Context context) {
        File[] fileArrListFiles;
        int i2;
        File[] fileArr;
        String str;
        String str2;
        File file;
        String str3;
        Context context2 = context;
        ArrayList arrayList = new ArrayList();
        File dataDir = getDataDir(context);
        if (dataDir == null) {
            return arrayList;
        }
        File file2 = new File(dataDir, "voices");
        File file3 = new File(file2, "English/BDL");
        String str4 = "Bdl";
        String str5 = "name";
        String str6 = "voice.info";
        if (isVoiceFolderValid(file3)) {
            String voiceInfoField = readVoiceInfoField(new File(file3, "voice.info"), "name", "Bdl");
            String localizedLanguageName = getLocalizedLanguageName(context2, "English");
            arrayList.add(new InstalledVoice(voiceInfoField, "BDL", "English", false, "BDL (" + localizedLanguageName + ")", "BDL - " + localizedLanguageName));
        }
        List<VoiceCatalogData.LanguageSpec> languages = getLanguages(context);
        ArrayList arrayList2 = new ArrayList();
        if (!arrayList.isEmpty()) {
            arrayList2.add("english/bdl");
        }
        int i3 = 0;
        while (true) {
            String str7 = "/";
            if (i3 >= languages.size()) {
                break;
            }
            VoiceCatalogData.LanguageSpec languageSpec = languages.get(i3);
            if (languageSpec.isArabic) {
                file = file2;
                str2 = str4;
            } else {
                File file4 = new File(file2, languageSpec.id);
                if (file4.isDirectory()) {
                    String localizedLanguageName2 = getLocalizedLanguageName(context2, languageSpec.id);
                    int i4 = 0;
                    while (true) {
                        str2 = str4;
                        if (i4 >= languageSpec.voices.size()) {
                            break;
                        }
                        VoiceCatalogData.VoiceSpec voiceSpec = languageSpec.voices.get(i4);
                        File file5 = file2;
                        String lowerCase = (languageSpec.id + str7 + voiceSpec.id).toLowerCase(Locale.ROOT);
                        if (arrayList2.contains(lowerCase)) {
                            str3 = str7;
                        } else {
                            str3 = str7;
                            File file6 = new File(file4, voiceSpec.id);
                            if (isVoiceFolderValid(file6)) {
                                String voiceInfoField2 = readVoiceInfoField(new File(file6, "voice.info"), "name", voiceSpec.id);
                                String str8 = voiceSpec.nameEn;
                                arrayList.add(new InstalledVoice(voiceInfoField2, voiceSpec.id, languageSpec.id, false, str8 + " (" + localizedLanguageName2 + ")", str8 + " - " + localizedLanguageName2));
                                arrayList2.add(lowerCase);
                            }
                        }
                        i4++;
                        str4 = str2;
                        file2 = file5;
                        str7 = str3;
                        file4 = file4;
                        languageSpec = languageSpec;
                    }
                    file = file2;
                } else {
                    file = file2;
                    str2 = str4;
                }
            }
            i3++;
            context2 = context;
            languages = languages;
            str4 = str2;
            file2 = file;
        }
        String str9 = str4;
        File[] fileArrListFiles2 = file2.listFiles();
        if (fileArrListFiles2 != null) {
            int length = fileArrListFiles2.length;
            int i5 = 0;
            while (i5 < length) {
                File file7 = fileArrListFiles2[i5];
                if (file7 != null && file7.isDirectory()) {
                    if (!"Arabic".equalsIgnoreCase(file7.getName()) && (fileArrListFiles = file7.listFiles()) != null) {
                        String localizedLanguageName3 = getLocalizedLanguageName(context, file7.getName());
                        int length2 = fileArrListFiles.length;
                        int i6 = 0;
                        while (i6 < length2) {
                            File[] fileArr2 = fileArrListFiles2;
                            File file8 = fileArrListFiles[i6];
                            if (file8 == null || !file8.isDirectory()) {
                                i2 = length;
                                fileArr = fileArrListFiles;
                                str = str9;
                                str5 = str5;
                            } else if (!isVoiceFolderValid(file8)) {
                                i2 = length;
                                fileArr = fileArrListFiles;
                                str = str9;
                                str5 = str5;
                            } else {
                                i2 = length;
                                fileArr = fileArrListFiles;
                                String lowerCase2 = (file7.getName() + "/" + file8.getName()).toLowerCase(Locale.ROOT);
                                if (arrayList2.contains(lowerCase2)) {
                                    str = str9;
                                    str5 = str5;
                                } else {
                                    String voiceInfoField3 = readVoiceInfoField(new File(file8, str6), str5, file8.getName());
                                    String str10 = str9;
                                    String str11 = str10.equalsIgnoreCase(voiceInfoField3) ? "SLT" : voiceInfoField3;
                                    str = str10;
                                    arrayList.add(new InstalledVoice(voiceInfoField3, file8.getName(), file7.getName(), false, str11 + " (" + localizedLanguageName3 + ")", str11 + " - " + localizedLanguageName3));
                                    arrayList2.add(lowerCase2);
                                }
                            }
                            i6++;
                            fileArrListFiles2 = fileArr2;
                            str5 = str5;
                            length = i2;
                            fileArrListFiles = fileArr;
                            str6 = str6;
                            str9 = str;
                        }
                    }
                }
                i5++;
                fileArrListFiles2 = fileArrListFiles2;
                str5 = str5;
                length = length;
                str6 = str6;
                str9 = str9;
            }
        }
        return arrayList;
    }

    public static List<InstalledVoice> getInstalledAllVoices(Context context) {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(getInstalledArabicVoices(context));
        arrayList.addAll(getInstalledSecondaryVoices(context));
        return arrayList;
    }

    public static boolean isArabicVoice(Context context, String str) {
        if (TextUtils.isEmpty(str)) {
            return true;
        }
        if (context != null) {
            List<InstalledVoice> installedArabicVoices = getInstalledArabicVoices(context);
            for (int i2 = 0; i2 < installedArabicVoices.size(); i2++) {
                InstalledVoice installedVoice = installedArabicVoices.get(i2);
                if (installedVoice.engineName.equalsIgnoreCase(str) || installedVoice.folderId.equalsIgnoreCase(str)) {
                    return true;
                }
            }
            List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = getCachedArabicVoices(context);
            for (int i3 = 0; i3 < cachedArabicVoices.size(); i3++) {
                VoiceCatalogData.VoiceSpec voiceSpec = cachedArabicVoices.get(i3);
                if (voiceSpec.id.equalsIgnoreCase(str) || voiceSpec.nameAr.equals(str) || voiceSpec.nameEn.equalsIgnoreCase(str)) {
                    return true;
                }
            }
        }
        List<VoiceCatalogData.VoiceSpec> defaultArabicVoices = VoiceCatalogData.getDefaultArabicVoices();
        for (int i4 = 0; i4 < defaultArabicVoices.size(); i4++) {
            VoiceCatalogData.VoiceSpec voiceSpec2 = defaultArabicVoices.get(i4);
            if (voiceSpec2.id.equalsIgnoreCase(str) || voiceSpec2.nameAr.equals(str) || voiceSpec2.nameEn.equalsIgnoreCase(str)) {
                return true;
            }
        }
        return false;
    }

    public static String getSampleTextForLanguage(String str) {
        if (TextUtils.isEmpty(str)) {
            return "Hello, this is a voice sample.";
        }
        if ("Arabic".equalsIgnoreCase(str) || "Arabic_fasih".equalsIgnoreCase(str)) {
            return "مَرْحَبًا، هَذَا نَمُوذَجٌ لِتَجْرِبَةِ الصَّوْتِ الْعَرَبِيِّ فِي مَحَرِّكِ فَصِيحْ.";
        }
        if ("English".equalsIgnoreCase(str)) {
            return "Hello, this is a sample of the English voice.";
        }
        if ("French".equalsIgnoreCase(str)) {
            return "Bonjour, ceci est un exemple de voix française.";
        }
        if ("Spanish".equalsIgnoreCase(str)) {
            return "Hola, esta es una muestra de voz en español.";
        }
        if ("Brazilian-Portuguese".equalsIgnoreCase(str)) {
            return "Olá, esta é uma amostra da voz em português.";
        }
        if ("Russian".equalsIgnoreCase(str)) {
            return "Здравствуйте, это образец русского голоса.";
        }
        if ("Ukrainian".equalsIgnoreCase(str)) {
            return "Вітаю, це зразок українського голосу.";
        }
        if ("Belarusian".equalsIgnoreCase(str)) {
            return "Вітаю, гэта ўзор беларускага голасу.";
        }
        if ("Polish".equalsIgnoreCase(str)) {
            return "Cześć, to jest próbka głosu polskiego.";
        }
        if ("Czech".equalsIgnoreCase(str)) {
            return "Dobrý den, toto je ukázka českého hlasu.";
        }
        if ("Slovak".equalsIgnoreCase(str)) {
            return "Dobrý deň, toto je ukážka slovenského hlasu.";
        }
        if ("Croatian".equalsIgnoreCase(str)) {
            return "Pozdrav, ovo je uzorak hrvatskog glasa.";
        }
        if ("Serbian".equalsIgnoreCase(str)) {
            return "Здраво, ово је узорак српског гласа.";
        }
        if ("Romanian".equalsIgnoreCase(str)) {
            return "Bună ziua, acesta este un exemplu de voce românească.";
        }
        if ("Albanian".equalsIgnoreCase(str)) {
            return "Përshëndetje, ky është një shembull i zërit shqip.";
        }
        if ("Macedonian".equalsIgnoreCase(str)) {
            return "Здраво, ова е примерок од македонскиот глас.";
        }
        if ("Georgian".equalsIgnoreCase(str)) {
            return "გამარჯობა, ეს არის ქართული ხმის ნიმუში.";
        }
        if ("Esperanto".equalsIgnoreCase(str)) {
            return "Saluton, ĉi tio estas ekzemplo de Esperanta voĉo.";
        }
        if ("Vietnamese".equalsIgnoreCase(str)) {
            return "Xin chào, đây là mẫu giọng nói tiếng Việt.";
        }
        if ("Turkish".equalsIgnoreCase(str) || "Turkmen".equalsIgnoreCase(str)) {
            return "Salam, bu türkmen sesiniň nusgasydyr.";
        }
        if ("Uzbek".equalsIgnoreCase(str)) {
            return "Salom, bu o‘zbekcha ovoz namunasi.";
        }
        if ("Kyrgyz".equalsIgnoreCase(str)) {
            return "Саламатсызбы, бул кыргыз үнүнүн үлгүсү.";
        }
        if ("Tatar".equalsIgnoreCase(str)) {
            return "Исәнмесез, бу татар тавышы үрнәге.";
        }
        if ("Setswana".equalsIgnoreCase(str)) {
            return "Dumela, seno ke sekai sa lentswe la Setswana.";
        }
        if ("Luxembourgish".equalsIgnoreCase(str)) {
            return "Moien, dat hei ass eng Prouf vun der Lëtzebuerger Stëmm.";
        }
        return "Nepali".equalsIgnoreCase(str) ? "नमस्ते, यो नेपाली आवाजको नमुना हो।" : "Hello, this is a voice sample.";
    }

    public static List<String> buildDynamicResourcePaths(Context context) {
        File[] fileArrListFiles;
        ArrayList arrayList = new ArrayList();
        File dataDir = getDataDir(context);
        if (dataDir == null) {
            return arrayList;
        }
        File[] fileArrListFiles2 = new File(dataDir, "languages").listFiles();
        if (fileArrListFiles2 != null) {
            for (File file : fileArrListFiles2) {
                if (file != null && file.isDirectory() && new File(file, "language.info").isFile()) {
                    arrayList.add(file.getAbsolutePath());
                }
            }
        }
        File[] fileArrListFiles3 = new File(dataDir, "voices").listFiles();
        if (fileArrListFiles3 != null) {
            for (File file2 : fileArrListFiles3) {
                if (file2 != null && file2.isDirectory() && (fileArrListFiles = file2.listFiles()) != null) {
                    for (File file3 : fileArrListFiles) {
                        if (isVoiceFolderValid(file3)) {
                            arrayList.add(file3.getAbsolutePath());
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    public static boolean isVoiceInstalledByName(Context context, String str) {
        return resolveEngineVoiceName(context, str) != null;
    }

    public static String resolveEngineVoiceName(Context context, String str) {
        if (context == null || TextUtils.isEmpty(str)) {
            return null;
        }
        String strTrim = str.trim();
        List<InstalledVoice> installedAllVoices = getInstalledAllVoices(context);
        for (int i2 = 0; i2 < installedAllVoices.size(); i2++) {
            InstalledVoice installedVoice = installedAllVoices.get(i2);
            if (installedVoice.engineName.equalsIgnoreCase(strTrim) || installedVoice.folderId.equalsIgnoreCase(strTrim) || installedVoice.displayName.equalsIgnoreCase(strTrim)) {
                return installedVoice.engineName;
            }
        }
        List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = getCachedArabicVoices(context);
        for (int i3 = 0; i3 < cachedArabicVoices.size(); i3++) {
            VoiceCatalogData.VoiceSpec voiceSpec = cachedArabicVoices.get(i3);
            if (voiceSpec.id.equalsIgnoreCase(strTrim) || voiceSpec.nameAr.equals(strTrim) || voiceSpec.nameEn.equalsIgnoreCase(strTrim)) {
                for (int i4 = 0; i4 < installedAllVoices.size(); i4++) {
                    InstalledVoice installedVoice2 = installedAllVoices.get(i4);
                    if (installedVoice2.isArabic && (installedVoice2.folderId.equalsIgnoreCase(voiceSpec.id) || installedVoice2.engineName.equalsIgnoreCase(voiceSpec.id))) {
                        return installedVoice2.engineName;
                    }
                }
            }
        }
        return null;
    }

    public static List<Voice> buildAndroidTtsVoices(Context context) {
        ArrayList arrayList = new ArrayList();
        List<InstalledVoice> installedArabicVoices = getInstalledArabicVoices(context);
        Locale locale = Locale.getDefault();
        Locale locale2 = new Locale("ar", "EG");
        HashSet hashSet = new HashSet();
        for (int i2 = 0; i2 < installedArabicVoices.size(); i2++) {
            arrayList.add(new Voice(installedArabicVoices.get(i2).engineName, locale, 400, PausePunctuationHelper.PAUSE_MEDIUM_MS, false, hashSet));
        }
        if (!locale2.equals(locale)) {
            for (int i3 = 0; i3 < installedArabicVoices.size(); i3++) {
                arrayList.add(new Voice(installedArabicVoices.get(i3).engineName, locale2, 400, PausePunctuationHelper.PAUSE_MEDIUM_MS, false, hashSet));
            }
        }
        return arrayList;
    }

    public static int isValidInstalledVoiceName(Context context, String str) {
        return (TextUtils.isEmpty(str) || resolveEngineVoiceName(context, str) == null) ? -1 : 0;
    }
}
