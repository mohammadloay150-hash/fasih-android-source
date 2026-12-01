package org.pbt.fasih;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class FasihQualityHelper {
    private static final long DEBOUNCE_MS = 1500;
    public static final String DEFAULT_BREATHINESS = "b0";
    public static final int DEFAULT_CLARITY = 50;
    public static final boolean DEFAULT_MODULATION = true;
    public static final boolean DEFAULT_REPAIR = false;
    public static final String EXTRA_SECONDARY_MODE = "secondary_mode";
    public static final String EXTRA_SHOW_REPAIR = "show_repair";
    private static final String FASIH_RAW_BASE = "https://raw.githubusercontent.com/riadassoum/Fasih/main/";
    public static final String FASIH_REPO_VOICE_PREFIX = "https://github.com/riadassoum/Fasih/tree/main/voices/";
    private static final String FASIH_TREE_API = "https://api.github.com/repos/riadassoum/Fasih/git/trees/main?recursive=1";
    private static final long MIN_MEANINGFUL_REPAIR_BYTES = 64;
    public static final String PREF_BREATHINESS = "fasih_breathiness";
    public static final String PREF_CLARITY = "fasih_clarity";
    public static final String PREF_MODULATION = "fasih_modulation_postfilter";
    public static final String PREF_REPAIR = "consonant_repair";
    public static final String PREF_SEC_BREATHINESS = "sec_fasih_breathiness";
    public static final String PREF_SEC_CLARITY = "sec_fasih_clarity";
    public static final String PREF_SEC_MODULATION = "sec_fasih_modulation_postfilter";
    private static final String TAG = "FasihQualityHelper";
    private static final String[] FRENCH_LANG_FILES = {"downcase.fst", "g2p.fst", "gpos.fst", "graph.txt", "key.fst", "labelling.xml", "language.conf", "language.info", "locale.info", "lseq.fst", "msg.fst", "numbers.fst", "phonemes.xml", "phrasing.dt", "spell.fst", "syl.fst", "tok.fst"};
    private static final String[] ELISE_VOICE_FILES = {"24000/bpf.txt", "variants/b12.patch", "variants/b20.patch", "variants/b6.patch", "variants/base.data", "variants/gain.txt", "variants/ms_gain.txt", "variants/repair.patch", "voice.info", "voice.params"};
    private static final Object STATE_LOCK = new Object();
    private static final Object FS_LOCK = new Object();
    private static QualityState sPendingPrimary = null;
    private static QualityState sPendingSecondary = null;
    private static long sVersion = 0;
    private static Context sAppContext = null;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: org.pbt.fasih.FasihQualityHelper.1
        @Override // java.util.concurrent.ThreadFactory
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "RHVoice-FasihQuality");
            thread.setDaemon(true);
            return thread;
        }
    });
    private static final Runnable COMMIT_RUNNABLE = new Runnable() { // from class: org.pbt.fasih.FasihQualityHelper.2
        @Override // java.lang.Runnable
        public void run() {
            final Context context;
            synchronized (FasihQualityHelper.STATE_LOCK) {
                context = FasihQualityHelper.sAppContext;
            }
            if (context != null) {
                FasihQualityHelper.WORKER.execute(new Runnable() { // from class: org.pbt.fasih.FasihQualityHelper.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        FasihQualityHelper.processPending(context);
                    }
                });
            }
        }
    };

    public static final class QualityState {
        public final String breathiness;
        public final int clarity;
        public final boolean modulation;
        public final boolean repair;

        public QualityState(int i2, String str, boolean z2, boolean z3) {
            i2 = i2 < 0 ? 0 : i2;
            this.clarity = i2 > 100 ? 100 : i2;
            if ("b6".equals(str) || "b12".equals(str) || "b20".equals(str)) {
                this.breathiness = str;
            } else {
                this.breathiness = FasihQualityHelper.DEFAULT_BREATHINESS;
            }
            this.repair = z2;
            this.modulation = z3;
        }

        public String stamp() {
            return String.format(Locale.US, "clarity=%d\nbreathiness=%s\nsharpening=0\nrepair=%d\nms=%d\n", Integer.valueOf(this.clarity), this.breathiness, Integer.valueOf(this.repair ? 1 : 0), Integer.valueOf(this.modulation ? 1 : 0));
        }

        public boolean equals(Object obj) {
            if (!(obj instanceof QualityState)) {
                return false;
            }
            QualityState qualityState = (QualityState) obj;
            return this.clarity == qualityState.clarity && this.repair == qualityState.repair && this.modulation == qualityState.modulation && this.breathiness.equals(qualityState.breathiness);
        }
    }

    private FasihQualityHelper() {
    }

    public static boolean isSeparateSecondaryActive(Context context) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            return defaultSharedPreferences.getBoolean("use_bilingual", true) && defaultSharedPreferences.getBoolean("separate_secondary_settings", false);
        } catch (Throwable th) {
            return false;
        }
    }

    public static QualityState readStateFromPrefs(Context context) {
        return readPrimaryState(context);
    }

    public static QualityState readPrimaryState(Context context) {
        if (context == null) {
            return new QualityState(50, DEFAULT_BREATHINESS, false, true);
        }
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            return new QualityState(defaultSharedPreferences.getInt(PREF_CLARITY, 50), defaultSharedPreferences.getString(PREF_BREATHINESS, DEFAULT_BREATHINESS), defaultSharedPreferences.getBoolean("consonant_repair", false), defaultSharedPreferences.getBoolean(PREF_MODULATION, true));
        } catch (Throwable th) {
            return new QualityState(50, DEFAULT_BREATHINESS, false, true);
        }
    }

    public static QualityState readSecondaryState(Context context) {
        if (context == null) {
            return new QualityState(50, DEFAULT_BREATHINESS, false, true);
        }
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            if (isSeparateSecondaryActive(context)) {
                return new QualityState(defaultSharedPreferences.getInt(PREF_SEC_CLARITY, 50), defaultSharedPreferences.getString(PREF_SEC_BREATHINESS, DEFAULT_BREATHINESS), false, defaultSharedPreferences.getBoolean(PREF_SEC_MODULATION, true));
            }
            return new QualityState(defaultSharedPreferences.getInt(PREF_CLARITY, 50), defaultSharedPreferences.getString(PREF_BREATHINESS, DEFAULT_BREATHINESS), false, defaultSharedPreferences.getBoolean(PREF_MODULATION, true));
        } catch (Throwable th) {
            return new QualityState(50, DEFAULT_BREATHINESS, false, true);
        }
    }

    public static QualityState currentWantedState(Context context) {
        synchronized (STATE_LOCK) {
            if (sPendingPrimary != null) {
                return sPendingPrimary;
            }
            return readPrimaryState(context);
        }
    }

    public static QualityState currentWantedSecondaryState(Context context) {
        synchronized (STATE_LOCK) {
            if (sPendingSecondary != null) {
                return sPendingSecondary;
            }
            return readSecondaryState(context);
        }
    }

    public static void scheduleApply(Context context) {
        if (context == null) {
            return;
        }
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        QualityState primaryState = readPrimaryState(context);
        QualityState secondaryState = readSecondaryState(context);
        synchronized (STATE_LOCK) {
            sAppContext = context;
            sPendingPrimary = primaryState;
            sPendingSecondary = secondaryState;
            sVersion++;
        }
        MAIN_HANDLER.removeCallbacks(COMMIT_RUNNABLE);
        MAIN_HANDLER.postDelayed(COMMIT_RUNNABLE, DEBOUNCE_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void processPending(Context context) {
        QualityState primaryState;
        QualityState secondaryState;
        long j2;
        synchronized (STATE_LOCK) {
            primaryState = sPendingPrimary != null ? sPendingPrimary : readPrimaryState(context);
            secondaryState = sPendingSecondary != null ? sPendingSecondary : readSecondaryState(context);
            j2 = sVersion;
        }
        boolean zApplyState = applyState(context, primaryState, secondaryState, false);
        synchronized (STATE_LOCK) {
            if (sVersion == j2) {
                sPendingPrimary = null;
                sPendingSecondary = null;
            }
        }
        if (zApplyState) {
            notifyEngineReload(context);
        }
    }

    public static void notifyEngineReload(Context context) {
        if (context == null) {
            return;
        }
        Intent intent = new Intent(RHVoiceService.ACTION_CONFIG_CHANGE);
        intent.putExtra(ConsonantRepairHelper.EXTRA_RELOAD_ENGINE, true);
        try {
            p011e0.c.a(context).b(intent);
        } catch (Throwable th) {
        }
        try {
            context.sendBroadcast(intent);
        } catch (Throwable th2) {
        }
    }

    private static File getDataDir(Context context) {
        return new File(context.getFilesDir(), "data");
    }

    private static File getGlobalPrimaryStampFile(Context context) {
        return new File(getDataDir(context), "quality.txt");
    }

    private static File getGlobalSecondaryStampFile(Context context) {
        return new File(getDataDir(context), "quality_sec.txt");
    }

    private static File getRepairMarkerFile(Context context) {
        return new File(getDataDir(context), "voices/Arabic/.repair_applied");
    }

    private static boolean isArabicLangDirName(String str) {
        return "Arabic".equalsIgnoreCase(str) || "Arabic_fasih".equalsIgnoreCase(str);
    }

    private static List<File> listAllVoiceDirs(Context context) {
        File[] fileArrListFiles;
        ArrayList arrayList = new ArrayList();
        File[] fileArrListFiles2 = new File(getDataDir(context), "voices").listFiles();
        if (fileArrListFiles2 == null) {
            return arrayList;
        }
        for (File file : fileArrListFiles2) {
            if (file != null && file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
                for (File file2 : fileArrListFiles) {
                    if (file2 != null && file2.isDirectory()) {
                        arrayList.add(file2);
                    }
                }
            }
        }
        return arrayList;
    }

    public static boolean isCompatibleVoiceDir(File file) {
        File parentFile;
        if (file == null || !file.isDirectory() || UnitsPackageHelper.isUnitVoiceDir(file)) {
            return false;
        }
        File file2 = new File(file, "variants/base.data");
        if (file2.isFile() && file2.length() > 0) {
            return true;
        }
        if ("Zayd".equalsIgnoreCase(file.getName()) || (parentFile = file.getParentFile()) == null || !isArabicLangDirName(parentFile.getName())) {
            return false;
        }
        return new File(file, "24000/voice.data").isFile() && isValidFpatPatch(new File(file, "variants/repair.patch"));
    }

    public static boolean isSyncNeeded(Context context) {
        if (context == null) {
            return false;
        }
        synchronized (FS_LOCK) {
            QualityState qualityStateCurrentWantedState = currentWantedState(context);
            QualityState qualityStateCurrentWantedSecondaryState = currentWantedSecondaryState(context);
            if (qualityStateCurrentWantedState.repair != getRepairMarkerFile(context).exists()) {
                return true;
            }
            String strStamp = qualityStateCurrentWantedState.stamp();
            String strStamp2 = qualityStateCurrentWantedSecondaryState.stamp();
            if (!strStamp.equals(readTextSafe(getGlobalPrimaryStampFile(context)))) {
                return true;
            }
            if (!strStamp2.equals(readTextSafe(getGlobalSecondaryStampFile(context)))) {
                return true;
            }
            for (File file : listAllVoiceDirs(context)) {
                if (isCompatibleVoiceDir(file)) {
                    File parentFile = file.getParentFile();
                    if (!(parentFile != null && isArabicLangDirName(parentFile.getName()) ? strStamp : strStamp2).equals(readTextSafe(new File(file, "variants/quality.txt")))) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    public static boolean syncIfNeeded(Context context) {
        if (context == null) {
            return false;
        }
        return applyState(context, currentWantedState(context), currentWantedSecondaryState(context), true);
    }

    public static void prepareVoiceAfterInstall(Context context, File file) {
        if (context == null || file == null) {
            return;
        }
        synchronized (FS_LOCK) {
            if (isCompatibleVoiceDir(file)) {
                File parentFile = file.getParentFile();
                boolean z2 = parentFile != null && isArabicLangDirName(parentFile.getName());
                try {
                    applyToVoice(context, file, z2 ? currentWantedState(context) : currentWantedSecondaryState(context), z2);
                } catch (Throwable th) {
                    Log.e(TAG, "Failed to prepare quality for " + file.getName(), th);
                }
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:102:0x00e3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:104:0x00ff A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:70:0x00f5 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:71:0x00f7 A[Catch: all -> 0x0124, TRY_LEAVE, TryCatch #0 {, blocks: (B:9:0x000f, B:13:0x0028, B:17:0x0039, B:21:0x0048, B:22:0x0052, B:24:0x0058, B:27:0x0066, B:29:0x006c, B:42:0x008b, B:45:0x009a, B:53:0x00aa, B:89:0x0122, B:71:0x00f7, B:79:0x010d, B:81:0x0113, B:68:0x00ec, B:61:0x00d6, B:58:0x00cd, B:47:0x00a0, B:65:0x00e3), top: B:96:0x000f, inners: #1, #2, #3 }] */
    /* JADX WARN: Code duplicated, block: B:75:0x0105 A[Catch: all -> 0x010b, TRY_LEAVE, TryCatch #4 {all -> 0x010b, blocks: (B:73:0x00ff, B:75:0x0105), top: B:104:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:79:0x010d A[Catch: all -> 0x0124, TRY_ENTER, TryCatch #0 {, blocks: (B:9:0x000f, B:13:0x0028, B:17:0x0039, B:21:0x0048, B:22:0x0052, B:24:0x0058, B:27:0x0066, B:29:0x006c, B:42:0x008b, B:45:0x009a, B:53:0x00aa, B:89:0x0122, B:71:0x00f7, B:79:0x010d, B:81:0x0113, B:68:0x00ec, B:61:0x00d6, B:58:0x00cd, B:47:0x00a0, B:65:0x00e3), top: B:96:0x000f, inners: #1, #2, #3 }] */
    /* JADX WARN: Code duplicated, block: B:81:0x0113 A[Catch: all -> 0x0124, TryCatch #0 {, blocks: (B:9:0x000f, B:13:0x0028, B:17:0x0039, B:21:0x0048, B:22:0x0052, B:24:0x0058, B:27:0x0066, B:29:0x006c, B:42:0x008b, B:45:0x009a, B:53:0x00aa, B:89:0x0122, B:71:0x00f7, B:79:0x010d, B:81:0x0113, B:68:0x00ec, B:61:0x00d6, B:58:0x00cd, B:47:0x00a0, B:65:0x00e3), top: B:96:0x000f, inners: #1, #2, #3 }] */
    /* JADX WARN: Code duplicated, block: B:83:0x0118 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:88:0x0121  */
    private static boolean applyState(Context context, QualityState qualityState, QualityState qualityState2, boolean z2) {
        File repairMarkerFile;
        boolean z3;
        if (context == null || qualityState == null || qualityState2 == null) {
            return false;
        }
        synchronized (FS_LOCK) {
            String strStamp = qualityState.stamp();
            String strStamp2 = qualityState2.stamp();
            boolean z4 = !strStamp.equals(readTextSafe(getGlobalPrimaryStampFile(context)));
            boolean z5 = !strStamp2.equals(readTextSafe(getGlobalSecondaryStampFile(context)));
            boolean z6 = qualityState.repair != getRepairMarkerFile(context).exists();
            boolean z7 = false;
            for (File file : listAllVoiceDirs(context)) {
                if (isCompatibleVoiceDir(file)) {
                    File parentFile = file.getParentFile();
                    boolean z8 = parentFile != null && isArabicLangDirName(parentFile.getName());
                    QualityState qualityState3 = z8 ? qualityState : qualityState2;
                    String str = z8 ? strStamp : strStamp2;
                    boolean z9 = z8 ? z4 : z5;
                    String textSafe = readTextSafe(new File(file, "variants/quality.txt"));
                    if (!z2 || z9 || !str.equals(textSafe)) {
                        try {
                            if (applyToVoice(context, file, qualityState3, z8)) {
                                z7 = true;
                            }
                        } catch (Throwable th) {
                            Log.e(TAG, "Failed applying quality to " + file.getName(), th);
                        }
                    }
                }
            }
            if (z4 || z7 || !z2) {
                try {
                    writeTextAtomically(getGlobalPrimaryStampFile(context), strStamp);
                } catch (Throwable th2) {
                    Log.e(TAG, "Failed writing global quality.txt", th2);
                }
                if (!z5 || z7 || !z2) {
                    try {
                        writeTextAtomically(getGlobalSecondaryStampFile(context), strStamp2);
                    } catch (Throwable th3) {
                        Log.e(TAG, "Failed writing global quality_sec.txt", th3);
                    }
                    if (!z6 || !z2) {
                        repairMarkerFile = getRepairMarkerFile(context);
                        if (qualityState.repair) {
                            try {
                                if (!repairMarkerFile.exists()) {
                                    writeTextAtomically(repairMarkerFile, "1");
                                }
                            } catch (Throwable th4) {
                            }
                        } else if (repairMarkerFile.exists()) {
                            repairMarkerFile.delete();
                        }
                    }
                    if (!z7 || z4 || z5 || z6) {
                        z3 = true;
                    } else {
                        z3 = false;
                    }
                } else {
                    if (!z6) {
                        repairMarkerFile = getRepairMarkerFile(context);
                        if (qualityState.repair) {
                            if (!repairMarkerFile.exists()) {
                                writeTextAtomically(repairMarkerFile, "1");
                            }
                        } else if (repairMarkerFile.exists()) {
                            repairMarkerFile.delete();
                        }
                    } else {
                        repairMarkerFile = getRepairMarkerFile(context);
                        if (qualityState.repair) {
                            if (!repairMarkerFile.exists()) {
                                writeTextAtomically(repairMarkerFile, "1");
                            }
                        } else if (repairMarkerFile.exists()) {
                            repairMarkerFile.delete();
                        }
                    }
                    if (z7) {
                        z3 = true;
                    } else {
                        z3 = true;
                    }
                }
            } else if (!z5) {
                writeTextAtomically(getGlobalSecondaryStampFile(context), strStamp2);
                if (!z6) {
                    repairMarkerFile = getRepairMarkerFile(context);
                    if (qualityState.repair) {
                        if (!repairMarkerFile.exists()) {
                            writeTextAtomically(repairMarkerFile, "1");
                        }
                    } else if (repairMarkerFile.exists()) {
                        repairMarkerFile.delete();
                    }
                } else {
                    repairMarkerFile = getRepairMarkerFile(context);
                    if (qualityState.repair) {
                        if (!repairMarkerFile.exists()) {
                            writeTextAtomically(repairMarkerFile, "1");
                        }
                    } else if (repairMarkerFile.exists()) {
                        repairMarkerFile.delete();
                    }
                }
                if (z7) {
                    z3 = true;
                } else {
                    z3 = true;
                }
            } else {
                writeTextAtomically(getGlobalSecondaryStampFile(context), strStamp2);
                if (!z6) {
                    repairMarkerFile = getRepairMarkerFile(context);
                    if (qualityState.repair) {
                        if (!repairMarkerFile.exists()) {
                            writeTextAtomically(repairMarkerFile, "1");
                        }
                    } else if (repairMarkerFile.exists()) {
                        repairMarkerFile.delete();
                    }
                } else {
                    repairMarkerFile = getRepairMarkerFile(context);
                    if (qualityState.repair) {
                        if (!repairMarkerFile.exists()) {
                            writeTextAtomically(repairMarkerFile, "1");
                        }
                    } else if (repairMarkerFile.exists()) {
                        repairMarkerFile.delete();
                    }
                }
                if (z7) {
                    z3 = true;
                } else {
                    z3 = true;
                }
            }
            throw th;
        }
        return z3;
    }

    private static boolean applyToVoice(Context context, File file, QualityState qualityState, boolean z2) throws IOException {
        File file2 = new File(file, "24000");
        File file3 = new File(file2, "voice.data");
        File file4 = new File(file, "variants");
        if (!file4.exists()) {
            file4.mkdirs();
        }
        File file5 = new File(file4, "base.data");
        File file6 = new File(file2, "voice.data.base");
        if (!file5.isFile() || file5.length() <= 0) {
            if (!file6.isFile() || file6.length() <= 0) {
                if (!file3.isFile() || file3.length() <= 0) {
                    return false;
                }
                copyFileAtomically(file3, file6);
            }
            file5 = file6;
        }
        File file7 = new File(file4, "repair.patch");
        if (z2 && !file7.isFile() && context != null) {
            copyAssetIfPresent(context.getAssets(), "patches/Arabic/" + file.getName() + "/repair.patch", file7);
        }
        File file8 = new File(file4, "ms_gain.txt");
        File file9 = new File(file2, "ms_gain.txt");
        if (!file8.isFile() && file9.isFile()) {
            copyFileAtomically(file9, file8);
        }
        ArrayList arrayList = new ArrayList();
        if (!DEFAULT_BREATHINESS.equals(qualityState.breathiness)) {
            File file10 = new File(file4, qualityState.breathiness + ".patch");
            if (isValidFpatPatch(file10)) {
                arrayList.add(file10);
            }
        }
        if (z2 && qualityState.repair && isValidFpatPatch(file7) && file7.length() > MIN_MEANINGFUL_REPAIR_BYTES) {
            arrayList.add(file7);
        }
        File file11 = new File(file4, "quality.txt");
        String strStamp = qualityState.stamp();
        String textSafe = readTextSafe(file11);
        if (!strStamp.equals(textSafe) || !file3.isFile()) {
            applyPatchesToVoiceData(file5, arrayList, file3);
        }
        String str = String.format(Locale.US, "beta=%.3f\ngain=%s\n", Double.valueOf((((double) qualityState.clarity) * 0.6d) / 100.0d), resolveVoiceGain(file, file4));
        File file12 = new File(file, "voice.params");
        if (!str.equals(readTextSafe(file12))) {
            writeTextAtomically(file12, str);
        }
        if (qualityState.modulation) {
            if (file8.isFile() && (!file9.isFile() || file9.length() != file8.length())) {
                copyFileAtomically(file8, file9);
            }
        } else if (file9.isFile() && file8.isFile()) {
            file9.delete();
        }
        if (!strStamp.equals(textSafe)) {
            writeTextAtomically(file11, strStamp);
        }
        return true;
    }

    public static void unwrapFasihArchiveLayout(File file) {
        if (file == null || !file.isDirectory()) {
            return;
        }
        try {
            File file2 = new File(file, "variants/base.data");
            File file3 = new File(file, "data");
            File file4 = new File(file3, "voice.info");
            if (file2.isFile() && file4.isFile()) {
                File file5 = new File(file3, "24000");
                if (!file5.isDirectory()) {
                    file5.mkdirs();
                }
                File file6 = new File(file5, "voice.data");
                if (!file6.isFile() || file6.length() == 0) {
                    copyFileAtomically(file2, file6);
                }
                File file7 = new File(file, "variants");
                File file8 = new File(file3, "variants");
                if (file7.isDirectory() && !file8.exists() && !file7.renameTo(file8)) {
                    copyDirRecursive(file7, file8);
                }
            }
        } catch (Throwable th) {
            Log.e(TAG, "Failed unwrapping Fasih archive layout", th);
        }
    }

    public static boolean isFasihRepoVoice(VoiceCatalogData.VoiceSpec voiceSpec) {
        return (voiceSpec == null || voiceSpec.dataUrl == null || !voiceSpec.dataUrl.startsWith(FASIH_REPO_VOICE_PREFIX)) ? false : true;
    }

    public static boolean installFasihRepoVoice(Context context, VoiceCatalogData.LanguageSpec languageSpec, VoiceCatalogData.VoiceSpec voiceSpec, File file, AtomicBoolean atomicBoolean, VoiceManagerHelper.ProgressCallback progressCallback) {
        String str;
        File file2;
        File file3;
        File file4;
        File file5;
        File file6;
        if (context == null || languageSpec == null || voiceSpec == null || file == null || (str = voiceSpec.dataUrl) == null || !str.startsWith(FASIH_REPO_VOICE_PREFIX)) {
            return false;
        }
        String strSubstring = str.substring(FASIH_REPO_VOICE_PREFIX.length());
        int iIndexOf = strSubstring.indexOf(63);
        if (iIndexOf >= 0) {
            strSubstring = strSubstring.substring(0, iIndexOf);
        }
        while (strSubstring.endsWith("/")) {
            strSubstring = strSubstring.substring(0, strSubstring.length() - 1);
        }
        if (strSubstring.isEmpty()) {
            strSubstring = voiceSpec.id;
        }
        String str2 = "French".equalsIgnoreCase(languageSpec.id) ? "lang_fr/French/" : "lang/" + languageSpec.id + "/";
        String str3 = "voices/" + strSubstring + "/";
        File file7 = new File(context.getCacheDir(), "voice_dl");
        if (!file7.exists()) {
            file7.mkdirs();
        }
        File file8 = new File(file7, "fasih_lang_" + strSubstring);
        File file9 = new File(file7, "fasih_voice_" + strSubstring);
        VoiceManagerHelper.deleteRecursive(file8);
        VoiceManagerHelper.deleteRecursive(file9);
        file8.mkdirs();
        file9.mkdirs();
        try {
            ArrayList<RepoFile> arrayList = new ArrayList();
            ArrayList<RepoFile> arrayList2 = new ArrayList();
            long jFetchFasihTreeEntries = fetchFasihTreeEntries(str2, str3, arrayList, arrayList2);
            if (arrayList2.isEmpty()) {
                try {
                    String[] strArr = ELISE_VOICE_FILES;
                    int length = strArr.length;
                    int i2 = 0;
                    while (i2 < length) {
                        int i3 = length;
                        String str4 = strArr[i2];
                        String[] strArr2 = strArr;
                        file4 = file8;
                        try {
                            arrayList2.add(new RepoFile(str3 + str4, str4, 0L));
                            i2++;
                            length = i3;
                            strArr = strArr2;
                            file8 = file4;
                        } catch (Throwable th) {
                            th = th;
                            voiceSpec = voiceSpec;
                            file2 = file9;
                            file3 = file4;
                            try {
                                Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                                return false;
                            } finally {
                                VoiceManagerHelper.deleteRecursive(file3);
                                VoiceManagerHelper.deleteRecursive(file2);
                            }
                        }
                    }
                    file4 = file8;
                } catch (Throwable th2) {
                    th = th2;
                    file4 = file8;
                    voiceSpec = voiceSpec;
                    file2 = file9;
                    file3 = file4;
                    Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                    return false;
                }
            } else {
                file4 = file8;
            }
            if (arrayList.isEmpty() && "French".equalsIgnoreCase(languageSpec.id)) {
                for (String str5 : FRENCH_LANG_FILES) {
                    arrayList.add(new RepoFile(str2 + str5, str5, 0L));
                }
            }
            long j2 = jFetchFasihTreeEntries <= 0 ? 49399411L : jFetchFasihTreeEntries;
            ArrayList arrayList3 = new ArrayList();
            for (RepoFile repoFile : arrayList) {
                try {
                    file8 = file4;
                    try {
                        repoFile.destRoot = file8;
                        arrayList3.add(repoFile);
                        file4 = file8;
                    } catch (Throwable th3) {
                        th = th3;
                        voiceSpec = voiceSpec;
                        file2 = file9;
                        file3 = file8;
                        Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                        return false;
                    }
                } catch (Throwable th4) {
                    th = th4;
                    file8 = file4;
                    voiceSpec = voiceSpec;
                    file2 = file9;
                    file3 = file8;
                    Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                    return false;
                }
            }
            file8 = file4;
            for (RepoFile repoFile2 : arrayList2) {
                repoFile2.destRoot = file9;
                arrayList3.add(repoFile2);
            }
            byte[] bArr = new byte[32768];
            int i4 = 0;
            long j3 = 0;
            while (i4 < arrayList3.size()) {
                if (atomicBoolean != null && atomicBoolean.get()) {
                    VoiceManagerHelper.deleteRecursive(file8);
                    VoiceManagerHelper.deleteRecursive(file9);
                    return false;
                }
                try {
                    RepoFile repoFile3 = (RepoFile) arrayList3.get(i4);
                    int i5 = i4;
                    file5 = file9;
                    ArrayList arrayList4 = arrayList;
                    file6 = file8;
                    try {
                        long jDownloadRawGithubFile = downloadRawGithubFile(FASIH_RAW_BASE + repoFile3.repoPath, new File(repoFile3.destRoot, repoFile3.relPath), bArr, atomicBoolean, j3, j2, progressCallback);
                        if (jDownloadRawGithubFile < 0) {
                            VoiceManagerHelper.deleteRecursive(file6);
                            VoiceManagerHelper.deleteRecursive(file5);
                            return false;
                        }
                        j3 += jDownloadRawGithubFile;
                        if (progressCallback != null) {
                            progressCallback.onProgress((int) Math.min(92L, Math.max(1L, (j3 * 92) / Math.max(1L, j2))));
                        }
                        i4 = i5 + 1;
                        file9 = file5;
                        arrayList = arrayList4;
                        file8 = file6;
                    } catch (Throwable th5) {
                        th = th5;
                        file2 = file5;
                        file3 = file6;
                        Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                        return false;
                    }
                } catch (Throwable th6) {
                    th = th6;
                    file5 = file9;
                    file6 = file8;
                    file2 = file5;
                    file3 = file6;
                    Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                    return false;
                }
            }
            file5 = file9;
            ArrayList arrayList5 = arrayList;
            file6 = file8;
            if (atomicBoolean != null && atomicBoolean.get()) {
                VoiceManagerHelper.deleteRecursive(file6);
                VoiceManagerHelper.deleteRecursive(file5);
                return false;
            }
            file2 = file5;
            try {
                File file10 = new File(file2, "variants/base.data");
                File file11 = new File(file2, "24000/voice.data");
                if (file10.isFile() && !file11.isFile()) {
                    copyFileAtomically(file10, file11);
                }
                File file12 = new File(file2, "variants/ms_gain.txt");
                File file13 = new File(file2, "24000/ms_gain.txt");
                if (file12.isFile() && !file13.isFile()) {
                    copyFileAtomically(file12, file13);
                }
                if (arrayList5.isEmpty()) {
                    file3 = file6;
                } else {
                    try {
                        file3 = file6;
                        try {
                            replaceDirectoryAtomically(file3, new File(new File(file, "languages"), languageSpec.id));
                        } catch (Throwable th7) {
                            th = th7;
                            voiceSpec = voiceSpec;
                            Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                            return false;
                        }
                    } catch (Throwable th8) {
                        th = th8;
                        file3 = file6;
                    }
                }
                voiceSpec = voiceSpec;
                try {
                    File voiceFolder = VoiceCatalog.getVoiceFolder(context, voiceSpec);
                    replaceDirectoryAtomically(file2, voiceFolder);
                    if (!languageSpec.isArabic) {
                        EmojiCleanupHelper.cleanupInjectedFallbackEmojisInDir(file);
                    }
                    if (!VoiceCatalog.isVoiceFolderValid(voiceFolder)) {
                        VoiceManagerHelper.deleteRecursive(file3);
                        VoiceManagerHelper.deleteRecursive(file2);
                        return false;
                    }
                    prepareVoiceAfterInstall(context, voiceFolder);
                    VoiceVersionHelper.saveInstalledVoiceFromSpec(context, voiceSpec);
                    VoiceManagerHelper.notifyEngineReload(context);
                    if (progressCallback != null) {
                        progressCallback.onProgress(100);
                    }
                    VoiceManagerHelper.deleteRecursive(file3);
                    VoiceManagerHelper.deleteRecursive(file2);
                    return true;
                } catch (Throwable th9) {
                    th = th9;
                    Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                    return false;
                }
            } catch (Throwable th10) {
                th = th10;
                file3 = file6;
                Log.e(TAG, "Failed downloading Fasih repo voice " + voiceSpec.id, th);
                return false;
            }
        } catch (Throwable th11) {
            th = th11;
            voiceSpec = voiceSpec;
        }
    }

    private static final class RepoFile {
        File destRoot;
        final String relPath;
        final String repoPath;
        final long size;

        RepoFile(String str, String str2, long j2) {
            this.repoPath = str;
            this.relPath = str2;
            this.size = j2;
        }
    }

    private static long fetchFasihTreeEntries(String str, String str2, List<RepoFile> list, List<RepoFile> list2) {
        HttpURLConnection httpURLConnection = null;
        try {
            HttpURLConnection httpURLConnection2 = (HttpURLConnection) new URL(FASIH_TREE_API).openConnection();
            try {
                httpURLConnection2.setConnectTimeout(6000);
                httpURLConnection2.setReadTimeout(10000);
                httpURLConnection2.setRequestProperty("Accept", "application/vnd.github+json");
                httpURLConnection2.setRequestProperty("User-Agent", "Fasih-Android");
                if (httpURLConnection2.getResponseCode() != 200) {
                    if (httpURLConnection2 != null) {
                        httpURLConnection2.disconnect();
                    }
                    return 0L;
                }
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection2.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                }
                bufferedReader.close();
                JSONArray jSONArrayOptJSONArray = new JSONObject(sb.toString()).optJSONArray("tree");
                if (jSONArrayOptJSONArray == null) {
                    if (httpURLConnection2 != null) {
                        httpURLConnection2.disconnect();
                    }
                    return 0L;
                }
                long j2 = 0;
                for (int i2 = 0; i2 < jSONArrayOptJSONArray.length(); i2++) {
                    JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i2);
                    if (jSONObjectOptJSONObject != null && "blob".equals(jSONObjectOptJSONObject.optString("type"))) {
                        String strOptString = jSONObjectOptJSONObject.optString("path", "");
                        long jOptLong = jSONObjectOptJSONObject.optLong("size", 0L);
                        if (strOptString.startsWith(str)) {
                            list.add(new RepoFile(strOptString, strOptString.substring(str.length()), jOptLong));
                            j2 += jOptLong;
                        } else if (strOptString.startsWith(str2)) {
                            list2.add(new RepoFile(strOptString, strOptString.substring(str2.length()), jOptLong));
                            j2 += jOptLong;
                        }
                    }
                }
                if (httpURLConnection2 != null) {
                    httpURLConnection2.disconnect();
                }
                return j2;
            } catch (Throwable th) {
                httpURLConnection = httpURLConnection2;
                try {
                    list.clear();
                    list2.clear();
                    return 0L;
                } finally {
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                    }
                }
            }
        } catch (Throwable th2) {
        }
    }

    private static long downloadRawGithubFile(String str, File file, byte[] bArr, AtomicBoolean atomicBoolean, long j2, long j3, VoiceManagerHelper.ProgressCallback progressCallback) throws IOException {
        File parentFile = file.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        File file2 = new File(parentFile, file.getName() + ".part");
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(20000);
        httpURLConnection.setRequestProperty("User-Agent", "Fasih-Android");
        try {
            if (httpURLConnection.getResponseCode() != 200) {
                httpURLConnection.disconnect();
                if (file2.exists()) {
                    file2.delete();
                }
                return -1L;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                long j4 = 0;
                while (true) {
                    try {
                        int i2 = inputStream.read(bArr);
                        if (i2 == -1) {
                            fileOutputStream.flush();
                            fileOutputStream.getFD().sync();
                            fileOutputStream.close();
                            inputStream.close();
                            replaceAtomically(file2, file);
                            httpURLConnection.disconnect();
                            if (file2.exists()) {
                                file2.delete();
                            }
                            return j4;
                        }
                        if (atomicBoolean != null && atomicBoolean.get()) {
                            fileOutputStream.close();
                            inputStream.close();
                            httpURLConnection.disconnect();
                            if (file2.exists()) {
                                file2.delete();
                            }
                            return -1L;
                        }
                        fileOutputStream.write(bArr, 0, i2);
                        j4 += (long) i2;
                        if (progressCallback != null && j3 > 0) {
                            progressCallback.onProgress((int) Math.min(92L, ((j2 + j4) * 92) / j3));
                        }
                    } catch (Throwable th) {
                        fileOutputStream.close();
                        throw th;
                    }
                }
            } catch (Throwable th2) {
                inputStream.close();
                throw th2;
            }
        } catch (Throwable th3) {
            httpURLConnection.disconnect();
            if (file2.exists()) {
                file2.delete();
            }
            throw th3;
        }
    }

    private static void replaceDirectoryAtomically(File file, File file2) throws IOException {
        File file3;
        File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        if (!file2.exists()) {
            file3 = null;
        } else {
            file3 = new File(parentFile, file2.getName() + ".bak_" + System.currentTimeMillis());
            VoiceManagerHelper.deleteRecursive(file3);
            if (!file2.renameTo(file3)) {
                throw new IOException("Cannot backup directory " + file2);
            }
        }
        if (!file.renameTo(file2)) {
            if (file3 != null && file3.exists()) {
                file3.renameTo(file2);
            }
            throw new IOException("Cannot move staged directory to " + file2);
        }
        if (file3 != null && file3.exists()) {
            VoiceManagerHelper.deleteRecursive(file3);
        }
    }

    private static void copyDirRecursive(File file, File file2) throws IOException {
        if (file.isDirectory()) {
            if (!file2.exists()) {
                file2.mkdirs();
            }
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles != null) {
                for (File file3 : fileArrListFiles) {
                    copyDirRecursive(file3, new File(file2, file3.getName()));
                }
                return;
            }
            return;
        }
        copyFileAtomically(file, file2);
    }

    private static void applyPatchesToVoiceData(File file, List<File> list, File file2) throws IOException {
        if (list.isEmpty()) {
            copyFileAtomically(file, file2);
            return;
        }
        File parentFile = file2.getParentFile();
        File file3 = new File(parentFile, "voice.data.tmp1");
        File file4 = new File(parentFile, "voice.data.tmp");
        try {
            int i2 = 0;
            if (list.size() == 1) {
                streamPatch(file, list.get(0), file4);
                replaceAtomically(file4, file2);
            } else {
                while (i2 < list.size()) {
                    File file5 = i2 == list.size() - 1 ? file4 : file3;
                    streamPatch(file, list.get(i2), file5);
                    i2++;
                    file = file5;
                }
                replaceAtomically(file4, file2);
            }
        } finally {
            if (file3.exists()) {
                file3.delete();
            }
            if (file4.exists()) {
                file4.delete();
            }
        }
    }

    private static void streamPatch(File file, File file2, File file3) throws IOException {
        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file), 65536);
        try {
            BufferedInputStream bufferedInputStream2 = new BufferedInputStream(new FileInputStream(file2), 32768);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file3);
                try {
                    BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream, 65536);
                    try {
                        ConsonantRepairHelper.applyPatchStreaming(bufferedInputStream, bufferedInputStream2, bufferedOutputStream);
                        bufferedOutputStream.flush();
                        fileOutputStream.getFD().sync();
                        bufferedOutputStream.close();
                        fileOutputStream.close();
                        bufferedInputStream2.close();
                        bufferedInputStream.close();
                    } catch (Throwable th) {
                        bufferedOutputStream.close();
                        throw th;
                    }
                } catch (Throwable th2) {
                    fileOutputStream.close();
                    throw th2;
                }
            } catch (Throwable th3) {
                bufferedInputStream2.close();
                throw th3;
            }
        } catch (Throwable th4) {
            bufferedInputStream.close();
            throw th4;
        }
    }

    /* JADX WARN: Code duplicated, block: B:23:0x003e  */
    private static boolean isValidFpatPatch(File file) {
        boolean z2;
        if (file == null || !file.isFile() || file.length() <= 8) {
            return false;
        }
        byte[] bArr = new byte[4];
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                if (fileInputStream.read(bArr) == 4 && bArr[0] == 70) {
                    z2 = bArr[1] == 80 && bArr[2] == 65 && bArr[3] == 84;
                }
                return z2;
            } finally {
                fileInputStream.close();
            }
        } catch (IOException e2) {
            return false;
        }
    }

    private static String resolveVoiceGain(File file, File file2) {
        String textSafe = readTextSafe(new File(file2, "gain.txt"));
        if (textSafe != null && !textSafe.trim().isEmpty()) {
            return textSafe.trim();
        }
        String textSafe2 = readTextSafe(new File(file, "voice.params"));
        if (textSafe2 != null) {
            for (String str : textSafe2.split("\n")) {
                String strTrim = str.trim();
                if (strTrim.startsWith("gain=")) {
                    String strTrim2 = strTrim.substring(5).trim();
                    if (!strTrim2.isEmpty()) {
                        return strTrim2;
                    }
                }
            }
            return "0.7";
        }
        return "0.7";
    }

    private static void copyAssetIfPresent(AssetManager assetManager, String str, File file) {
        if (assetManager == null) {
            return;
        }
        try {
            InputStream inputStreamOpen = assetManager.open(str);
            try {
                File parentFile = file.getParentFile();
                if (parentFile != null && !parentFile.exists()) {
                    parentFile.mkdirs();
                }
                File file2 = new File(parentFile, file.getName() + ".tmp");
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                try {
                    byte[] bArr = new byte[16384];
                    while (true) {
                        int i2 = inputStreamOpen.read(bArr);
                        if (i2 != -1) {
                            fileOutputStream.write(bArr, 0, i2);
                        } else {
                            fileOutputStream.flush();
                            fileOutputStream.getFD().sync();
                            fileOutputStream.close();
                            replaceAtomically(file2, file);
                            inputStreamOpen.close();
                            return;
                        }
                    }
                } catch (Throwable th) {
                    fileOutputStream.close();
                    throw th;
                }
            } catch (Throwable th2) {
                inputStreamOpen.close();
                throw th2;
            }
        } catch (IOException e2) {
        }
    }

    private static void copyFileAtomically(File file, File file2) throws IOException {
        File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        File file3 = new File(parentFile, file2.getName() + ".tmp");
        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file), 65536);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file3);
            try {
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream, 65536);
                try {
                    byte[] bArr = new byte[65536];
                    while (true) {
                        int i2 = bufferedInputStream.read(bArr);
                        if (i2 != -1) {
                            bufferedOutputStream.write(bArr, 0, i2);
                        } else {
                            bufferedOutputStream.flush();
                            fileOutputStream.getFD().sync();
                            bufferedOutputStream.close();
                            fileOutputStream.close();
                            bufferedInputStream.close();
                            replaceAtomically(file3, file2);
                            return;
                        }
                    }
                } catch (Throwable th) {
                    bufferedOutputStream.close();
                    throw th;
                }
            } catch (Throwable th2) {
                fileOutputStream.close();
                throw th2;
            }
        } catch (Throwable th3) {
            bufferedInputStream.close();
            throw th3;
        }
    }

    private static void writeTextAtomically(File file, String str) throws IOException {
        File parentFile = file.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        File file2 = new File(parentFile, file.getName() + ".tmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file2);
        try {
            fileOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
            fileOutputStream.flush();
            fileOutputStream.getFD().sync();
            fileOutputStream.close();
            replaceAtomically(file2, file);
        } catch (Throwable th) {
            fileOutputStream.close();
            throw th;
        }
    }

    private static void replaceAtomically(File file, File file2) throws IOException {
        if (!file.renameTo(file2)) {
            if (file2.exists() && !file2.delete()) {
                throw new IOException("Cannot delete target " + file2);
            }
            if (!file.renameTo(file2)) {
                throw new IOException("Cannot rename " + file + " to " + file2);
            }
        }
    }

    private static String readTextSafe(File file) {
        if (file == null || !file.isFile()) {
            return null;
        }
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            try {
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(line);
                }
                if (sb.length() > 0 && file.length() > 0) {
                    FileInputStream fileInputStream = new FileInputStream(file);
                    try {
                        long length = file.length();
                        if (length > 0) {
                            fileInputStream.skip(length - 1);
                            if (fileInputStream.read() == 10) {
                                sb.append('\n');
                            }
                        }
                        fileInputStream.close();
                    } catch (Throwable th) {
                        fileInputStream.close();
                        throw th;
                    }
                }
                String string = sb.toString();
                bufferedReader.close();
                return string;
            } catch (Throwable th2) {
                bufferedReader.close();
                throw th2;
            }
        } catch (IOException e2) {
            return null;
        }
    }

    private static File findInstalledVoiceDirByName(Context context, String str, boolean z2) {
        File[] fileArrListFiles;
        if (context == null || str == null || str.trim().isEmpty()) {
            return null;
        }
        String strTrim = str.trim();
        File[] fileArrListFiles2 = new File(getDataDir(context), "voices").listFiles();
        if (fileArrListFiles2 == null) {
            return null;
        }
        for (File file : fileArrListFiles2) {
            if (file != null && file.isDirectory()) {
                boolean zIsArabicLangDirName = isArabicLangDirName(file.getName());
                if ((!z2 || zIsArabicLangDirName) && ((z2 || !zIsArabicLangDirName) && (fileArrListFiles = file.listFiles()) != null)) {
                    for (File file2 : fileArrListFiles) {
                        if (file2 != null && file2.isDirectory()) {
                            if (strTrim.equalsIgnoreCase(file2.getName())) {
                                return file2;
                            }
                            String textSafe = readTextSafe(new File(file2, "voice.info"));
                            if (textSafe != null) {
                                for (String str2 : textSafe.split("\n")) {
                                    String strTrim2 = str2.trim();
                                    if (strTrim2.startsWith("name=") && strTrim.equalsIgnoreCase(strTrim2.substring(5).trim())) {
                                        return file2;
                                    }
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public static boolean isPrimaryVoiceCompatible(Context context) {
        if (context == null || UnitsPackageHelper.isPrimaryUnitVoice(context)) {
            return false;
        }
        String strResolveVoice = VoiceSelectorHelper.resolveVoice(context, null);
        if (ConsonantRepairHelper.isCompatibleVoice(context, strResolveVoice)) {
            return true;
        }
        File fileFindInstalledVoiceDirByName = findInstalledVoiceDirByName(context, strResolveVoice, true);
        return fileFindInstalledVoiceDirByName != null && isCompatibleVoiceDir(fileFindInstalledVoiceDirByName);
    }

    public static boolean isSecondaryVoiceCompatible(Context context) {
        File fileFindInstalledVoiceDirByName;
        return (context == null || UnitsPackageHelper.isSecondaryUnitVoice(context) || (fileFindInstalledVoiceDirByName = findInstalledVoiceDirByName(context, VoiceSelectorHelper.resolveSecondaryVoice(context), false)) == null || !isCompatibleVoiceDir(fileFindInstalledVoiceDirByName)) ? false : true;
    }

    public static void setupGeneralSettingsCard(Activity activity) {
        updateGeneralSettingsCard(activity);
    }

    public static void updateGeneralSettingsCard(final Activity activity) {
        View viewFindViewById;
        if (activity == null || (viewFindViewById = activity.findViewById(R.id.card_advanced_settings)) == null) {
            return;
        }
        final boolean zIsPrimaryVoiceCompatible = isPrimaryVoiceCompatible(activity);
        boolean z2 = true;
        boolean z3 = !isSeparateSecondaryActive(activity) && isSecondaryVoiceCompatible(activity);
        if (!zIsPrimaryVoiceCompatible && !z3) {
            z2 = false;
        }
        viewFindViewById.setVisibility(z2 ? 0 : 8);
        if (z2) {
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.FasihQualityHelper.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Intent intent = new Intent(activity, (Class<?>) AdvancedSettingsActivity.class);
                    intent.putExtra(FasihQualityHelper.EXTRA_SECONDARY_MODE, false);
                    intent.putExtra(FasihQualityHelper.EXTRA_SHOW_REPAIR, zIsPrimaryVoiceCompatible);
                    activity.startActivity(intent);
                }
            });
        } else {
            viewFindViewById.setOnClickListener(null);
        }
    }

    public static void setupSecondarySettingsCard(Activity activity) {
        updateSecondarySettingsCard(activity);
    }

    public static void updateSecondarySettingsCard(final Activity activity) {
        View viewFindViewById;
        if (activity == null || (viewFindViewById = activity.findViewById(R.id.card_advanced_settings)) == null) {
            return;
        }
        boolean zIsSecondaryVoiceCompatible = isSecondaryVoiceCompatible(activity);
        viewFindViewById.setVisibility(zIsSecondaryVoiceCompatible ? 0 : 8);
        if (zIsSecondaryVoiceCompatible) {
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.FasihQualityHelper.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Intent intent = new Intent(activity, (Class<?>) AdvancedSettingsActivity.class);
                    intent.putExtra(FasihQualityHelper.EXTRA_SECONDARY_MODE, true);
                    intent.putExtra(FasihQualityHelper.EXTRA_SHOW_REPAIR, false);
                    activity.startActivity(intent);
                }
            });
        } else {
            viewFindViewById.setOnClickListener(null);
        }
    }

    public static String getBreathinessLabel(Context context, String str) {
        if ("b6".equals(str)) {
            return context.getString(R.string.breathiness_b6);
        }
        if ("b12".equals(str)) {
            return context.getString(R.string.breathiness_b12);
        }
        return "b20".equals(str) ? context.getString(R.string.breathiness_b20) : context.getString(R.string.breathiness_b0);
    }
}
