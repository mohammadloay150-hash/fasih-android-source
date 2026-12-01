package org.pbt.fasih;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.net.URLEncoder;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceVersionHelper {
    private static final String PREF_META = "voice_meta";
    private static final String PREF_VERSIONS = "voice_versions";

    private VoiceVersionHelper() {
    }

    public static String normalizeVersionString(String str) {
        if (str == null) {
            return "1";
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty() || "null".equalsIgnoreCase(strTrim)) {
            return "1";
        }
        if ((strTrim.startsWith("v") || strTrim.startsWith("V")) && strTrim.length() > 1 && Character.isDigit(strTrim.charAt(1))) {
            strTrim = strTrim.substring(1).trim();
        }
        return strTrim.isEmpty() ? "1" : strTrim;
    }

    public static String parseJsonVersion(JSONObject jSONObject) {
        Object objOpt;
        if (jSONObject == null || (objOpt = jSONObject.opt("version")) == null || objOpt == JSONObject.NULL) {
            return "1";
        }
        return normalizeVersionString(String.valueOf(objOpt));
    }

    public static int extractMajorInt(String str) {
        String strNormalizeVersionString = normalizeVersionString(str);
        int i2 = 0;
        while (i2 < strNormalizeVersionString.length() && Character.isDigit(strNormalizeVersionString.charAt(i2))) {
            i2++;
        }
        if (i2 == 0) {
            return 1;
        }
        try {
            long j2 = Long.parseLong(strNormalizeVersionString.substring(0, i2));
            if (j2 <= 0) {
                return 1;
            }
            if (j2 > 2147483647L) {
                return Integer.MAX_VALUE;
            }
            return (int) j2;
        } catch (Throwable th) {
            return 1;
        }
    }

    public static int compareVersions(String str, String str2) {
        String strStripBuildMetadata = stripBuildMetadata(normalizeVersionString(str));
        String strStripBuildMetadata2 = stripBuildMetadata(normalizeVersionString(str2));
        int iIndexOf = strStripBuildMetadata.indexOf(45);
        String strSubstring = iIndexOf >= 0 ? strStripBuildMetadata.substring(0, iIndexOf) : strStripBuildMetadata;
        String strTrim = iIndexOf >= 0 ? strStripBuildMetadata.substring(iIndexOf + 1).trim() : "";
        int iIndexOf2 = strStripBuildMetadata2.indexOf(45);
        String strSubstring2 = iIndexOf2 >= 0 ? strStripBuildMetadata2.substring(0, iIndexOf2) : strStripBuildMetadata2;
        String strTrim2 = iIndexOf2 >= 0 ? strStripBuildMetadata2.substring(iIndexOf2 + 1).trim() : "";
        String[] strArrSplit = strSubstring.split("[._]+");
        String[] strArrSplit2 = strSubstring2.split("[._]+");
        int iMax = Math.max(strArrSplit.length, strArrSplit2.length);
        int i2 = 0;
        while (i2 < iMax) {
            String str3 = "0";
            String str4 = (i2 >= strArrSplit.length || strArrSplit[i2].isEmpty()) ? "0" : strArrSplit[i2];
            if (i2 < strArrSplit2.length && !strArrSplit2[i2].isEmpty()) {
                str3 = strArrSplit2[i2];
            }
            int iCompareIdentifier = compareIdentifier(str4, str3);
            if (iCompareIdentifier != 0) {
                return iCompareIdentifier < 0 ? -1 : 1;
            }
            i2++;
        }
        if (strTrim.isEmpty() && strTrim2.isEmpty()) {
            return 0;
        }
        if (strTrim.isEmpty()) {
            return 1;
        }
        if (strTrim2.isEmpty()) {
            return -1;
        }
        String[] strArrSplit3 = strTrim.split("[._-]+");
        String[] strArrSplit4 = strTrim2.split("[._-]+");
        int iMax2 = Math.max(strArrSplit3.length, strArrSplit4.length);
        for (int i3 = 0; i3 < iMax2; i3++) {
            if (i3 >= strArrSplit3.length) {
                return -1;
            }
            if (i3 >= strArrSplit4.length) {
                return 1;
            }
            int iComparePreReleaseIdentifier = comparePreReleaseIdentifier(strArrSplit3[i3], strArrSplit4[i3]);
            if (iComparePreReleaseIdentifier != 0) {
                return iComparePreReleaseIdentifier < 0 ? -1 : 1;
            }
        }
        return 0;
    }

    private static String stripBuildMetadata(String str) {
        int iIndexOf = str.indexOf(43);
        return iIndexOf >= 0 ? str.substring(0, iIndexOf).trim() : str;
    }

    private static boolean isAllDigits(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (!Character.isDigit(str.charAt(i2))) {
                return false;
            }
        }
        return true;
    }

    private static int compareUnsignedDigits(String str, String str2) {
        String strTrimLeadingZeros = trimLeadingZeros(str);
        String strTrimLeadingZeros2 = trimLeadingZeros(str2);
        if (strTrimLeadingZeros.length() != strTrimLeadingZeros2.length()) {
            return strTrimLeadingZeros.length() < strTrimLeadingZeros2.length() ? -1 : 1;
        }
        return Integer.compare(strTrimLeadingZeros.compareTo(strTrimLeadingZeros2), 0);
    }

    private static String trimLeadingZeros(String str) {
        int i2 = 0;
        while (i2 < str.length() - 1 && str.charAt(i2) == '0') {
            i2++;
        }
        return str.substring(i2);
    }

    private static int compareIdentifier(String str, String str2) {
        boolean zIsAllDigits = isAllDigits(str);
        boolean zIsAllDigits2 = isAllDigits(str2);
        if (zIsAllDigits && zIsAllDigits2) {
            return compareUnsignedDigits(str, str2);
        }
        return Integer.compare(str.compareToIgnoreCase(str2), 0);
    }

    private static int comparePreReleaseIdentifier(String str, String str2) {
        boolean zIsAllDigits = isAllDigits(str);
        boolean zIsAllDigits2 = isAllDigits(str2);
        if (zIsAllDigits && zIsAllDigits2) {
            return compareUnsignedDigits(str, str2);
        }
        if (zIsAllDigits) {
            return -1;
        }
        if (zIsAllDigits2) {
            return 1;
        }
        return Integer.compare(str.compareToIgnoreCase(str2), 0);
    }

    public static String getEffectiveVersionString(VoiceCatalogData.VoiceSpec voiceSpec) {
        if (voiceSpec == null) {
            return "1";
        }
        if (!TextUtils.isEmpty(voiceSpec.versionName)) {
            return normalizeVersionString(voiceSpec.versionName);
        }
        Objects.requireNonNull(voiceSpec);
        return String.valueOf(Math.max(1, 1));
    }

    public static String urlEncodeVersion(VoiceCatalogData.VoiceSpec voiceSpec) {
        String effectiveVersionString = getEffectiveVersionString(voiceSpec);
        try {
            return URLEncoder.encode(effectiveVersionString, "UTF-8");
        } catch (Throwable th) {
            return effectiveVersionString;
        }
    }

    public static String getInstalledVersionStringById(Context context, String str) {
        if (context == null || TextUtils.isEmpty(str)) {
            return "1";
        }
        try {
            String lowerCase = str.toLowerCase(Locale.ROOT);
            Map<String, ?> all = context.getSharedPreferences(PREF_VERSIONS, 0).getAll();
            Object obj = all.get("ver_str_" + lowerCase);
            if ((obj instanceof String) && !TextUtils.isEmpty((String) obj)) {
                return normalizeVersionString((String) obj);
            }
            Object obj2 = all.get("ver_" + lowerCase);
            if (obj2 instanceof Number) {
                long jLongValue = ((Number) obj2).longValue();
                if (jLongValue > 0) {
                    return String.valueOf(jLongValue);
                }
            } else if ((obj2 instanceof String) && !TextUtils.isEmpty((String) obj2)) {
                return normalizeVersionString((String) obj2);
            }
            return "1";
        } catch (Throwable th) {
        }
    }

    public static String getInstalledVersionString(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        if (context == null || voiceSpec == null || !VoiceCatalog.isVoiceInstalled(context, voiceSpec)) {
            return "";
        }
        return getInstalledVersionStringById(context, voiceSpec.id);
    }

    public static int getInstalledVersionInt(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        String installedVersionString = getInstalledVersionString(context, voiceSpec);
        if (TextUtils.isEmpty(installedVersionString)) {
            return 0;
        }
        return extractMajorInt(installedVersionString);
    }

    public static void setInstalledVersionString(Context context, String str, String str2) {
        if (context == null || TextUtils.isEmpty(str)) {
            return;
        }
        try {
            String lowerCase = str.toLowerCase(Locale.ROOT);
            String strNormalizeVersionString = normalizeVersionString(str2);
            context.getSharedPreferences(PREF_VERSIONS, 0).edit().putString("ver_str_" + lowerCase, strNormalizeVersionString).putInt("ver_" + lowerCase, extractMajorInt(strNormalizeVersionString)).commit();
        } catch (Throwable th) {
        }
    }

    public static boolean hasUpdateAvailable(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        return (context == null || voiceSpec == null || TextUtils.isEmpty(voiceSpec.dataUrl) || !VoiceCatalog.isVoiceInstalled(context, voiceSpec) || compareVersions(getEffectiveVersionString(voiceSpec), getInstalledVersionString(context, voiceSpec)) <= 0) ? false : true;
    }

    public static void saveInstalledVoiceFromSpec(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        if (context == null || voiceSpec == null || TextUtils.isEmpty(voiceSpec.id)) {
            return;
        }
        setInstalledVersionString(context, voiceSpec.id, getEffectiveVersionString(voiceSpec));
        saveInstalledVoiceMetadata(context, voiceSpec);
    }

    public static void saveInstalledVoiceMetadata(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        if (context == null || voiceSpec == null || TextUtils.isEmpty(voiceSpec.id)) {
            return;
        }
        try {
            String lowerCase = voiceSpec.id.toLowerCase(Locale.ROOT);
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_META, 0);
            String string = sharedPreferences.getString("meta_name_ar_" + lowerCase, "");
            String string2 = sharedPreferences.getString("meta_name_en_" + lowerCase, "");
            String str = !TextUtils.isEmpty(voiceSpec.nameAr) ? voiceSpec.nameAr : voiceSpec.id;
            String str2 = !TextUtils.isEmpty(voiceSpec.nameEn) ? voiceSpec.nameEn : voiceSpec.id;
            String str3 = !TextUtils.isEmpty(voiceSpec.languageId) ? voiceSpec.languageId : "Arabic_fasih";
            if (!str.equals(string) || !str2.equals(string2)) {
                Objects.requireNonNull(voiceSpec);
                sharedPreferences.edit().putString("meta_name_ar_" + lowerCase, str).putString("meta_name_en_" + lowerCase, str2).putString("meta_lang_" + lowerCase, str3).putBoolean("meta_repair_" + lowerCase, false).commit();
            }
        } catch (Throwable th) {
        }
    }

    public static void clearInstalledVoice(Context context, String str) {
        if (context == null || TextUtils.isEmpty(str)) {
            return;
        }
        try {
            String lowerCase = str.toLowerCase(Locale.ROOT);
            context.getSharedPreferences(PREF_VERSIONS, 0).edit().remove("ver_" + lowerCase).remove("ver_str_" + lowerCase).commit();
            context.getSharedPreferences(PREF_META, 0).edit().remove("meta_name_ar_" + lowerCase).remove("meta_name_en_" + lowerCase).remove("meta_lang_" + lowerCase).remove("meta_repair_" + lowerCase).commit();
        } catch (Throwable th) {
        }
    }

    public static void snapshotInstalledArabicMetadata(Context context) {
        if (context == null) {
            return;
        }
        try {
            List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = VoiceCatalog.getCachedArabicVoices(context);
            if (cachedArabicVoices == null) {
                return;
            }
            for (int i2 = 0; i2 < cachedArabicVoices.size(); i2++) {
                VoiceCatalogData.VoiceSpec voiceSpec = cachedArabicVoices.get(i2);
                if (voiceSpec != null && VoiceCatalog.isVoiceInstalled(context, voiceSpec)) {
                    saveInstalledVoiceMetadata(context, voiceSpec);
                }
            }
        } catch (Throwable th) {
        }
    }

    public static String lookupSavedOrDefaultVoiceName(Context context, String str, boolean z2) {
        String strSubstring;
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        if (context != null) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_META, 0);
            String lowerCase = str.toLowerCase(Locale.ROOT);
            String string = sharedPreferences.getString("meta_name_ar_" + lowerCase, null);
            String string2 = sharedPreferences.getString("meta_name_en_" + lowerCase, null);
            if (TextUtils.isEmpty(string) && TextUtils.isEmpty(string2)) {
                for (Map.Entry<String, ?> entry : sharedPreferences.getAll().entrySet()) {
                    String key = entry.getKey();
                    if (key != null && (key.startsWith("meta_name_en_") || key.startsWith("meta_name_ar_"))) {
                        Object value = entry.getValue();
                        if ((value instanceof String) && str.equalsIgnoreCase((String) value)) {
                            if (key.startsWith("meta_name_en_")) {
                                strSubstring = key.substring("meta_name_en_".length());
                            } else {
                                strSubstring = key.substring("meta_name_ar_".length());
                            }
                            String string3 = sharedPreferences.getString("meta_name_ar_" + strSubstring, null);
                            String string4 = sharedPreferences.getString("meta_name_en_" + strSubstring, null);
                            if (z2) {
                                if (!TextUtils.isEmpty(string3)) {
                                    return string3;
                                }
                            } else if (TextUtils.isEmpty(string4)) {
                                return string3;
                            }
                            return string4;
                        }
                    }
                }
            }
            if ((!z2 || TextUtils.isEmpty(string)) && !TextUtils.isEmpty(string2)) {
                return string2;
            }
            return string;
        }
        try {
            List<VoiceCatalogData.VoiceSpec> defaultArabicVoices = VoiceCatalogData.getDefaultArabicVoices();
            if (defaultArabicVoices != null) {
                for (int i2 = 0; i2 < defaultArabicVoices.size(); i2++) {
                    VoiceCatalogData.VoiceSpec voiceSpec = defaultArabicVoices.get(i2);
                    if (!voiceSpec.id.equalsIgnoreCase(str) && !voiceSpec.nameAr.equals(str) && !voiceSpec.nameEn.equalsIgnoreCase(str)) {
                    }
                    return voiceSpec.nameEn;
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:72:0x0186  */
    /* JADX WARN: Code duplicated, block: B:73:0x0189  */
    /* JADX WARN: Code duplicated, block: B:76:0x0191  */
    /* JADX WARN: Code duplicated, block: B:77:0x0194  */
    /* JADX WARN: Code duplicated, block: B:80:0x019c A[Catch: all -> 0x01e9, TryCatch #0 {all -> 0x01e9, blocks: (B:6:0x000e, B:7:0x0015, B:9:0x001b, B:11:0x0023, B:13:0x002b, B:14:0x0036, B:15:0x0039, B:17:0x003f, B:20:0x0047, B:21:0x0052, B:23:0x0058, B:25:0x0060, B:28:0x006e, B:31:0x0082, B:33:0x008a, B:35:0x008f, B:39:0x00f4, B:41:0x00fe, B:43:0x0104, B:70:0x0180, B:74:0x018b, B:78:0x0196, B:80:0x019c, B:86:0x01ae, B:49:0x0116, B:51:0x011e, B:53:0x0132, B:55:0x0138, B:56:0x013a, B:58:0x0140, B:59:0x0142, B:61:0x0148, B:62:0x014a, B:64:0x0161, B:66:0x016a, B:34:0x008d), top: B:95:0x000e }] */
    /* JADX WARN: Code duplicated, block: B:82:0x01a4  */
    /* JADX WARN: Code duplicated, block: B:83:0x01a7  */
    /* JADX WARN: Code duplicated, block: B:85:0x01ac  */
    public static void appendInstalledOrphanArabicVoices(Context context, List<VoiceCatalogData.VoiceSpec> list) {
        List<VoiceCatalogData.VoiceSpec> list2;
        boolean z2;
        String str;
        boolean z3;
        String str2;
        String str3;
        String str4;
        String str5;
        if (context == null || list == null) {
            return;
        }
        try {
            HashSet hashSet = new HashSet();
            for (int i2 = 0; i2 < list.size(); i2++) {
                VoiceCatalogData.VoiceSpec voiceSpec = list.get(i2);
                if (voiceSpec != null && !TextUtils.isEmpty(voiceSpec.id)) {
                    hashSet.add(voiceSpec.id.toLowerCase(Locale.ROOT));
                }
            }
            List<VoiceCatalog.InstalledVoice> installedArabicVoices = VoiceCatalog.getInstalledArabicVoices(context);
            if (installedArabicVoices != null && !installedArabicVoices.isEmpty()) {
                SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_META, 0);
                List<VoiceCatalogData.VoiceSpec> defaultArabicVoices = VoiceCatalogData.getDefaultArabicVoices();
                int i3 = 0;
                while (i3 < installedArabicVoices.size()) {
                    VoiceCatalog.InstalledVoice installedVoice = installedArabicVoices.get(i3);
                    if (installedVoice == null) {
                        list2 = defaultArabicVoices;
                    } else if (TextUtils.isEmpty(installedVoice.folderId)) {
                        list2 = defaultArabicVoices;
                    } else {
                        String lowerCase = installedVoice.folderId.toLowerCase(Locale.ROOT);
                        if (hashSet.contains(lowerCase)) {
                            list2 = defaultArabicVoices;
                        } else {
                            String str6 = !TextUtils.isEmpty(installedVoice.engineName) ? installedVoice.engineName : installedVoice.folderId;
                            String string = sharedPreferences.getString("meta_name_ar_" + lowerCase, null);
                            String string2 = sharedPreferences.getString("meta_name_en_" + lowerCase, null);
                            String string3 = sharedPreferences.getString("meta_lang_" + lowerCase, null);
                            boolean z4 = sharedPreferences.getBoolean("meta_repair_" + lowerCase, !"Zayd".equalsIgnoreCase(installedVoice.folderId));
                            if (!TextUtils.isEmpty(string) && !TextUtils.isEmpty(string2) && !TextUtils.isEmpty(string3)) {
                                z2 = z4;
                                list2 = defaultArabicVoices;
                                str = str6;
                            } else if (defaultArabicVoices == null) {
                                z2 = z4;
                                list2 = defaultArabicVoices;
                                str = str6;
                            } else {
                                int i4 = 0;
                                while (true) {
                                    z2 = z4;
                                    if (i4 < defaultArabicVoices.size()) {
                                        VoiceCatalogData.VoiceSpec voiceSpec2 = defaultArabicVoices.get(i4);
                                        list2 = defaultArabicVoices;
                                        str = str6;
                                        if (!voiceSpec2.id.equalsIgnoreCase(installedVoice.folderId)) {
                                            i4++;
                                            z4 = z2;
                                            defaultArabicVoices = list2;
                                            str6 = str;
                                        } else {
                                            if (TextUtils.isEmpty(string)) {
                                                string = voiceSpec2.nameAr;
                                            }
                                            if (TextUtils.isEmpty(string2)) {
                                                string2 = voiceSpec2.nameEn;
                                            }
                                            if (TextUtils.isEmpty(string3)) {
                                                string3 = voiceSpec2.languageId;
                                            }
                                            if (sharedPreferences.contains("meta_repair_" + lowerCase)) {
                                                z3 = z2;
                                                break;
                                            } else {
                                                Objects.requireNonNull(voiceSpec2);
                                                z3 = false;
                                                break;
                                            }
                                        }
                                    } else {
                                        list2 = defaultArabicVoices;
                                        str = str6;
                                    }
                                }
                                if (TextUtils.isEmpty(string)) {
                                    str2 = string;
                                } else {
                                    str2 = str;
                                }
                                if (TextUtils.isEmpty(string2)) {
                                    str3 = string2;
                                } else {
                                    str3 = str;
                                }
                                if (TextUtils.isEmpty(string3)) {
                                    str4 = string3;
                                } else {
                                    if ("Zayd".equalsIgnoreCase(installedVoice.folderId)) {
                                        str5 = "Arabic";
                                    } else {
                                        str5 = "Arabic_fasih";
                                    }
                                    str4 = str5;
                                }
                                String installedVersionStringById = getInstalledVersionStringById(context, installedVoice.folderId);
                                VoiceCatalogData.VoiceSpec voiceSpec3 = new VoiceCatalogData.VoiceSpec(installedVoice.folderId, str3, str2, str4, "Arabic", extractMajorInt(installedVersionStringById), "", null, null, 0L, null, true, z3);
                                voiceSpec3.versionName = installedVersionStringById;
                                list.add(voiceSpec3);
                                hashSet.add(lowerCase);
                            }
                            z3 = z2;
                            if (TextUtils.isEmpty(string)) {
                                str2 = string;
                            } else {
                                str2 = str;
                            }
                            if (TextUtils.isEmpty(string2)) {
                                str3 = string2;
                            } else {
                                str3 = str;
                            }
                            if (TextUtils.isEmpty(string3)) {
                                str4 = string3;
                            } else {
                                if ("Zayd".equalsIgnoreCase(installedVoice.folderId)) {
                                    str5 = "Arabic";
                                } else {
                                    str5 = "Arabic_fasih";
                                }
                                str4 = str5;
                            }
                            String installedVersionStringById2 = getInstalledVersionStringById(context, installedVoice.folderId);
                            VoiceCatalogData.VoiceSpec voiceSpec4 = new VoiceCatalogData.VoiceSpec(installedVoice.folderId, str3, str2, str4, "Arabic", extractMajorInt(installedVersionStringById2), "", null, null, 0L, null, true, z3);
                            voiceSpec4.versionName = installedVersionStringById2;
                            list.add(voiceSpec4);
                            hashSet.add(lowerCase);
                        }
                    }
                    i3++;
                    installedArabicVoices = installedArabicVoices;
                    defaultArabicVoices = list2;
                }
            }
        } catch (Throwable th) {
        }
    }
}
