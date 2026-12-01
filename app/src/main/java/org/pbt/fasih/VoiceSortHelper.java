package org.pbt.fasih;

import android.content.Context;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceSortHelper {
    private VoiceSortHelper() {
    }

    public static boolean hasAnyInstalledVoice(Context context, VoiceCatalogData.LanguageSpec languageSpec) {
        File[] fileArrListFiles;
        if (context != null && languageSpec != null) {
            if (languageSpec.isArabic && !VoiceCatalog.getInstalledArabicVoices(context).isEmpty()) {
                return true;
            }
            if (languageSpec.voices != null) {
                for (int i2 = 0; i2 < languageSpec.voices.size(); i2++) {
                    VoiceCatalogData.VoiceSpec voiceSpec = languageSpec.voices.get(i2);
                    if (voiceSpec != null && isVoiceInstalledRobust(context, voiceSpec)) {
                        return true;
                    }
                }
            }
            File dataDir = VoiceCatalog.getDataDir(context);
            if (dataDir != null && languageSpec.id != null) {
                File file = new File(dataDir, "voices/" + languageSpec.id);
                if (file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
                    for (File file2 : fileArrListFiles) {
                        if (VoiceCatalog.isVoiceFolderValid(file2)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isVoiceInstalledRobust(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        File[] fileArrListFiles;
        File[] fileArrListFiles2;
        if (context != null && voiceSpec != null) {
            if (VoiceCatalog.isVoiceFolderValid(VoiceCatalog.getVoiceFolder(context, voiceSpec))) {
                return true;
            }
            File dataDir = VoiceCatalog.getDataDir(context);
            if (dataDir != null && voiceSpec.voiceDirLang != null && voiceSpec.id != null) {
                File file = new File(dataDir, "voices/" + voiceSpec.voiceDirLang);
                if (!file.isDirectory() && (fileArrListFiles2 = new File(dataDir, "voices").listFiles()) != null) {
                    for (File file2 : fileArrListFiles2) {
                        if (file2 != null && file2.isDirectory() && file2.getName().equalsIgnoreCase(voiceSpec.voiceDirLang)) {
                            file = file2;
                            break;
                        }
                    }
                }
                if (!file.isDirectory() || (fileArrListFiles = file.listFiles()) == null) {
                    return false;
                }
                for (File file3 : fileArrListFiles) {
                    if (file3 != null && file3.isDirectory() && VoiceCatalog.isVoiceFolderValid(file3)) {
                        if (file3.getName().equalsIgnoreCase(voiceSpec.id)) {
                            return true;
                        }
                        String voiceInfoField = VoiceCatalog.readVoiceInfoField(new File(file3, "voice.info"), "name", null);
                        if (voiceInfoField != null && voiceInfoField.equalsIgnoreCase(voiceSpec.id)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static void sortInstalledVoicesFirst(Context context, List<VoiceCatalogData.VoiceSpec> list) {
        if (context == null || list == null || list.size() <= 1) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (int i2 = 0; i2 < list.size(); i2++) {
            VoiceCatalogData.VoiceSpec voiceSpec = list.get(i2);
            if (voiceSpec != null) {
                if (isVoiceInstalledRobust(context, voiceSpec)) {
                    arrayList.add(voiceSpec);
                } else {
                    arrayList2.add(voiceSpec);
                }
            }
        }
        list.clear();
        list.addAll(arrayList);
        list.addAll(arrayList2);
    }

    public static void sortLanguagesWithInstalledFirst(Context context, List<VoiceCatalogData.LanguageSpec> list) {
        if (context == null || list == null || list.size() <= 1) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (int i2 = 0; i2 < list.size(); i2++) {
            VoiceCatalogData.LanguageSpec languageSpec = list.get(i2);
            if (languageSpec != null) {
                if (hasAnyInstalledVoice(context, languageSpec)) {
                    arrayList.add(languageSpec);
                } else {
                    arrayList2.add(languageSpec);
                }
            }
        }
        list.clear();
        list.addAll(arrayList);
        list.addAll(arrayList2);
    }
}
