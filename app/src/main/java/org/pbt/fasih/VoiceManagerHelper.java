package org.pbt.fasih;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.speech.tts.SynthesisRequest;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.TextUtils;
import android.util.Log;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceManagerHelper {
    private static final int CONNECT_TIMEOUT_MS = 12000;
    public static final int DELETE_ERR_FAILED = 2;
    public static final int DELETE_ERR_LAST_ARABIC = 1;
    public static final int DELETE_OK = 0;
    private static final int MAX_REDIRECTS = 6;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final String TAG = "ArabicTTS.VoiceManager";

    public interface ProgressCallback {
        void onProgress(int i2);
    }

    public interface SampleStateListener {
        void onSampleStateChanged(String str, boolean z2);
    }

    private static boolean downloadFile(String str, File file, String str2, String str3, long j2, boolean z2, AtomicBoolean atomicBoolean, ProgressCallback progressCallback) {
        return DownloadResilienceHelper.downloadFileWithResume(str, file, str2, str3, j2, z2, atomicBoolean, progressCallback);
    }

    private static void ensureLanguageEmojiFst(Context context, File file, String str) {
        EmojiCleanupHelper.cleanupInjectedFallbackEmojisInDir(file);
    }

    private static void extractZipFlat(File file, File file2, AtomicBoolean atomicBoolean) throws IOException {
        DownloadResilienceHelper.extractZipVerified(file, file2, atomicBoolean);
    }

    private static void prepareBaseAndApplyConsonantRepair(Context context, File file) {
        if (UnitsPackageHelper.isUnitVoiceDir(file)) {
            return;
        }
        FasihQualityHelper.prepareVoiceAfterInstall(context, file);
    }

    private VoiceManagerHelper() {
    }

    public static boolean installOrUpdateVoice(Context context, VoiceCatalogData.LanguageSpec languageSpec, VoiceCatalogData.VoiceSpec voiceSpec, boolean z2, AtomicBoolean atomicBoolean, final ProgressCallback progressCallback) {
        File file;
        File file2;
        File file3;
        File file4;
        File file5;
        File file6;
        File file7;
        String str;
        if (context == null || languageSpec == null || voiceSpec == null) {
            return false;
        }
        File file8 = new File(context.getCacheDir(), "voice_dl");
        if (!file8.exists()) {
            file8.mkdirs();
        }
        File dataDir = VoiceCatalog.getDataDir(context);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        if (FasihQualityHelper.isFasihRepoVoice(voiceSpec)) {
            return FasihQualityHelper.installFasihRepoVoice(context, languageSpec, voiceSpec, dataDir, atomicBoolean, progressCallback);
        }
        if (!UnitsPackageHelper.hasEnoughFreeSpace(dataDir, (voiceSpec.sizeBytes * 2) + 52428800)) {
            return false;
        }
        boolean z3 = (languageSpec.isArabic || TextUtils.isEmpty(languageSpec.dataUrl) || isLanguageInstalled(dataDir, languageSpec.id)) ? false : true;
        File file9 = new File(file8, "lang_" + safeName(languageSpec.id) + ".zip.part");
        File file10 = new File(file8, "voice_" + safeName(voiceSpec.id) + ".zip.part");
        File file11 = new File(file8, "stage_" + safeName(voiceSpec.id) + "_" + System.currentTimeMillis());
        try {
            if (z3) {
                try {
                    file3 = file11;
                    file2 = file10;
                    file4 = dataDir;
                    try {
                        if (!downloadFile(languageSpec.dataUrl, file9, null, languageSpec.dataMd5, 0L, false, atomicBoolean, new ProgressCallback() { // from class: org.pbt.fasih.VoiceManagerHelper.1
                            @Override // org.pbt.fasih.VoiceManagerHelper.ProgressCallback
                            public void onProgress(int i2) {
                                if (progressCallback != null) {
                                    progressCallback.onProgress((i2 * 30) / 100);
                                }
                            }
                        })) {
                            file9.delete();
                            file2.delete();
                            deleteRecursive(file3);
                            return false;
                        }
                        if (atomicBoolean != null) {
                            try {
                                if (atomicBoolean.get()) {
                                    file9.delete();
                                    file2.delete();
                                    deleteRecursive(file3);
                                    return false;
                                }
                            } catch (Throwable th) {
                                th = th;
                                file5 = file2;
                                file6 = file9;
                                file7 = file3;
                                Log.e(TAG, "installOrUpdateVoice failed for " + voiceSpec.id, th);
                                return false;
                            }
                        }
                        File file12 = new File(file4, "languages/" + languageSpec.id);
                        file = file3;
                        try {
                            File file13 = new File(file, "lang");
                            file9 = file9;
                            try {
                                extractZipFlat(file9, file13, atomicBoolean);
                                if (atomicBoolean != null && atomicBoolean.get()) {
                                    file9.delete();
                                    file2.delete();
                                    deleteRecursive(file);
                                    return false;
                                }
                                replaceDirectoryAtomically(findDirWithMarkerFile(file13, languageSpec.id, "language.info"), file12);
                                EmojiCleanupHelper.cleanupInjectedFallbackEmojisInDir(file4);
                                file9.delete();
                            } catch (Throwable th2) {
                                th = th2;
                                file6 = file9;
                                file7 = file;
                            }
                        } catch (Throwable th3) {
                            th = th3;
                            file9 = file9;
                            file6 = file9;
                            file7 = file;
                        }
                    } catch (Throwable th4) {
                        th = th4;
                        file9 = file9;
                        file = file3;
                    }
                } catch (Throwable th5) {
                    th = th5;
                    file = file11;
                    file2 = file10;
                }
                file6 = file9;
                file7 = file;
                file5 = file2;
                Log.e(TAG, "installOrUpdateVoice failed for " + voiceSpec.id, th);
                return false;
            }
            file2 = file10;
            file4 = dataDir;
            file = file11;
            Log.e(TAG, "installOrUpdateVoice failed for " + voiceSpec.id, th);
            return false;
        } finally {
            file6.delete();
            file5.delete();
            deleteRecursive(file7);
        }
        if ("Arabic_fasih".equalsIgnoreCase(voiceSpec.languageId)) {
            ensureBundledLanguageIfMissing(context, file4, "Arabic_fasih");
        } else if ("Arabic".equalsIgnoreCase(voiceSpec.languageId)) {
            ensureBundledLanguageIfMissing(context, file4, "Arabic");
        }
        final int i2 = z3 ? 30 : 0;
        final int i3 = 100 - i2;
        String str2 = voiceSpec.dataUrl;
        if (z2 && "Arabic".equalsIgnoreCase(voiceSpec.voiceDirLang)) {
            str = str2 + (str2.contains("?") ? "&" : "?") + "v=" + VoiceVersionHelper.urlEncodeVersion(voiceSpec);
        } else {
            str = str2;
        }
        File file14 = file4;
        file6 = file9;
        file3 = file;
        try {
            if (!downloadFile(str, file2, voiceSpec.sha256, voiceSpec.dataMd5, voiceSpec.sizeBytes, z2, atomicBoolean, new ProgressCallback() { // from class: org.pbt.fasih.VoiceManagerHelper.2
                @Override // org.pbt.fasih.VoiceManagerHelper.ProgressCallback
                public void onProgress(int i4) {
                    if (progressCallback != null) {
                        progressCallback.onProgress(i2 + ((i4 * i3) / 100));
                    }
                }
            })) {
                file6.delete();
                file2.delete();
                deleteRecursive(file3);
                return false;
            }
            if (atomicBoolean != null && atomicBoolean.get()) {
                file6.delete();
                file2.delete();
                deleteRecursive(file3);
                return false;
            }
            file7 = file3;
            try {
                file5 = file2;
                try {
                    extractVoicePackage(file5, new File(file7, "voice"), voiceSpec, file14, atomicBoolean);
                    if (atomicBoolean != null && atomicBoolean.get()) {
                        file6.delete();
                        file5.delete();
                        deleteRecursive(file7);
                        return false;
                    }
                    if (!languageSpec.isArabic) {
                        EmojiCleanupHelper.cleanupInjectedFallbackEmojisInDir(file14);
                    }
                    File voiceFolder = VoiceCatalog.getVoiceFolder(context, voiceSpec);
                    if (!VoiceCatalog.isVoiceFolderValid(voiceFolder)) {
                        file6.delete();
                        file5.delete();
                        deleteRecursive(file7);
                        return false;
                    }
                    prepareBaseAndApplyConsonantRepair(context, voiceFolder);
                    VoiceVersionHelper.saveInstalledVoiceFromSpec(context, voiceSpec);
                    notifyEngineReload(context);
                    if (progressCallback != null) {
                        progressCallback.onProgress(100);
                    }
                    file6.delete();
                    file5.delete();
                    deleteRecursive(file7);
                    return true;
                } catch (Throwable th6) {
                    th = th6;
                }
            } catch (Throwable th7) {
                th = th7;
                file5 = file2;
            }
        } catch (Throwable th8) {
            th = th8;
            file5 = file2;
            file7 = file3;
        }
    }

    private static boolean isLanguageInstalled(File file, String str) {
        File file2 = new File(file, "languages/" + str + "/language.info");
        return file2.isFile() && file2.length() > 5;
    }

    private static void ensureBundledLanguageIfMissing(Context context, File file, String str) {
        String str2;
        String[] list;
        if (isLanguageInstalled(file, str)) {
            return;
        }
        try {
            AssetManager assets = context.getAssets();
            if (assets != null && (list = assets.list((str2 = "data/languages/" + str))) != null && list.length != 0) {
                File file2 = new File(file, "languages/" + str);
                if (!file2.exists()) {
                    file2.mkdirs();
                }
                byte[] bArr = new byte[16384];
                for (String str3 : list) {
                    InputStream inputStreamOpen = assets.open(str2 + "/" + str3);
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(new File(file2, str3));
                        while (true) {
                            try {
                                int i2 = inputStreamOpen.read(bArr);
                                if (i2 == -1) {
                                    break;
                                } else {
                                    fileOutputStream.write(bArr, 0, i2);
                                }
                            } catch (Throwable th) {
                                try {
                                    fileOutputStream.close();
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                }
                                throw th;
                            }
                        }
                        fileOutputStream.flush();
                        fileOutputStream.close();
                        if (inputStreamOpen != null) {
                            inputStreamOpen.close();
                        }
                    } catch (Throwable th3) {
                        if (inputStreamOpen != null) {
                            try {
                                inputStreamOpen.close();
                            } catch (Throwable th4) {
                                th3.addSuppressed(th4);
                            }
                        }
                        throw th3;
                    }
                }
            }
        } catch (Throwable th5) {
        }
    }

    private static void extractVoicePackage(File file, File file2, VoiceCatalogData.VoiceSpec voiceSpec, File file3, AtomicBoolean atomicBoolean) throws Throwable {
        File[] fileArrListFiles;
        File[] fileArrListFiles2;
        File[] fileArrListFiles3;
        extractZipFlat(file, file2, atomicBoolean);
        if (atomicBoolean != null && atomicBoolean.get()) {
            return;
        }
        file.delete();
        File file4 = new File(file2, "voices");
        File file5 = new File(file2, "languages");
        if (file4.isDirectory() || file5.isDirectory()) {
            if (file5.isDirectory() && (fileArrListFiles3 = file5.listFiles()) != null) {
                for (File file6 : fileArrListFiles3) {
                    if (file6.isDirectory()) {
                        replaceDirectoryAtomically(file6, new File(file3, "languages/" + file6.getName()));
                    }
                }
            }
            if (file4.isDirectory() && (fileArrListFiles = file4.listFiles()) != null) {
                for (File file7 : fileArrListFiles) {
                    if (file7.isDirectory() && (fileArrListFiles2 = file7.listFiles()) != null) {
                        for (File file8 : fileArrListFiles2) {
                            if (file8.isDirectory()) {
                                replaceDirectoryAtomically(file8, new File(file3, "voices/" + file7.getName() + "/" + file8.getName()));
                            }
                        }
                    }
                }
                return;
            }
            return;
        }
        FasihQualityHelper.unwrapFasihArchiveLayout(file2);
        File fileFindDirWithMarkerFile = findDirWithMarkerFile(file2, voiceSpec.id, "voice.info");
        File voiceFolderFromData = getVoiceFolderFromData(file3, voiceSpec);
        UnitsPackageHelper.adaptExtractedVoicePackage(fileFindDirWithMarkerFile, voiceSpec);
        replaceDirectoryAtomically(fileFindDirWithMarkerFile, voiceFolderFromData);
    }

    private static File findDirWithMarkerFile(File file, String str, String str2) {
        if (new File(file, str2).isFile()) {
            return file;
        }
        if (!TextUtils.isEmpty(str)) {
            File file2 = new File(file, str);
            if (file2.isDirectory() && new File(file2, str2).isFile()) {
                return file2;
            }
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file3 : fileArrListFiles) {
                if (file3 != null && file3.isDirectory()) {
                    if (new File(file3, str2).isFile()) {
                        return file3;
                    }
                    if (!TextUtils.isEmpty(str) && file3.getName().equalsIgnoreCase(str)) {
                        return file3;
                    }
                }
            }
        }
        return file;
    }

    private static File contextStubOrData(File file) {
        return file;
    }

    private static File getVoiceFolderFromData(File file, VoiceCatalogData.VoiceSpec voiceSpec) {
        return new File(file, "voices/" + voiceSpec.voiceDirLang + "/" + voiceSpec.id);
    }

    private static HttpURLConnection openWithRedirects(String str, AtomicBoolean atomicBoolean, boolean z2) throws Exception {
        for (int i2 = 0; i2 <= 6; i2++) {
            if (atomicBoolean != null && atomicBoolean.get()) {
                throw new InterruptedException("Cancelled");
            }
            URL url = new URL(str);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setInstanceFollowRedirects(false);
            httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            httpURLConnection.setReadTimeout(READ_TIMEOUT_MS);
            httpURLConnection.setUseCaches(!z2);
            if (z2) {
                httpURLConnection.setRequestProperty("Cache-Control", "no-cache");
                httpURLConnection.setRequestProperty("Pragma", "no-cache");
            }
            httpURLConnection.setRequestProperty("User-Agent", "Fasih-Android");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307 || responseCode == 308) {
                String headerField = httpURLConnection.getHeaderField("Location");
                httpURLConnection.disconnect();
                if (TextUtils.isEmpty(headerField)) {
                    throw new IOException("Redirect without location");
                }
                str = new URL(url, headerField).toString();
            } else {
                if (responseCode < 200 || responseCode >= 300) {
                    httpURLConnection.disconnect();
                    throw new IOException("HTTP " + responseCode);
                }
                return httpURLConnection;
            }
        }
        throw new IOException("Too many redirects");
    }

    public static int deleteVoice(Context context, VoiceCatalogData.LanguageSpec languageSpec, VoiceCatalogData.VoiceSpec voiceSpec) {
        if (context == null || languageSpec == null || voiceSpec == null) {
            return 2;
        }
        if (languageSpec.isArabic && VoiceCatalog.getInstalledArabicVoices(context).size() <= 1) {
            return 1;
        }
        if (!deleteRecursive(VoiceCatalog.getVoiceFolder(context, voiceSpec))) {
            return 2;
        }
        VoiceCatalog.clearInstalledVersion(context, voiceSpec.id);
        reconcilePreferencesAfterDelete(context, voiceSpec);
        notifyEngineReload(context);
        return 0;
    }

    private static void reconcilePreferencesAfterDelete(Context context, VoiceCatalogData.VoiceSpec voiceSpec) {
        boolean z2;
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            SharedPreferences.Editor editorEdit = defaultSharedPreferences.edit();
            String string = defaultSharedPreferences.getString("selected_voice", "");
            boolean z3 = true;
            if (voiceSpec.id.equalsIgnoreCase(string) || voiceSpec.nameAr.equals(string)) {
                List<VoiceCatalog.InstalledVoice> installedArabicVoices = VoiceCatalog.getInstalledArabicVoices(context);
                if (!installedArabicVoices.isEmpty()) {
                    editorEdit.putString("selected_voice", installedArabicVoices.get(0).engineName);
                } else {
                    editorEdit.remove("selected_voice");
                }
                z2 = true;
            } else {
                z2 = false;
            }
            String string2 = defaultSharedPreferences.getString("selected_secondary_voice", "");
            if (voiceSpec.id.equalsIgnoreCase(string2) || ("SLT".equalsIgnoreCase(voiceSpec.id) && "Slt".equalsIgnoreCase(string2))) {
                List<VoiceCatalog.InstalledVoice> installedSecondaryVoices = VoiceCatalog.getInstalledSecondaryVoices(context);
                if (!installedSecondaryVoices.isEmpty()) {
                    editorEdit.putString("selected_secondary_voice", installedSecondaryVoices.get(0).engineName);
                } else {
                    editorEdit.remove("selected_secondary_voice");
                }
                z2 = true;
            }
            if (matchesVoice(defaultSharedPreferences.getString("voice_for_numbers", "context_auto"), voiceSpec)) {
                editorEdit.putString("voice_for_numbers", "context_auto");
                z2 = true;
            }
            if (!matchesVoice(defaultSharedPreferences.getString("voice_for_emojis", "context_auto"), voiceSpec)) {
                z3 = z2;
            } else {
                editorEdit.putString("voice_for_emojis", "context_auto");
            }
            if (z3) {
                editorEdit.commit();
            }
        } catch (Throwable th) {
        }
    }

    private static boolean matchesVoice(String str, VoiceCatalogData.VoiceSpec voiceSpec) {
        if (TextUtils.isEmpty(str) || voiceSpec == null) {
            return false;
        }
        return str.equalsIgnoreCase(voiceSpec.id) || ("SLT".equalsIgnoreCase(voiceSpec.id) && "Slt".equalsIgnoreCase(str));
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

    private static void replaceDirectoryAtomically(File file, File file2) throws IOException {
        File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        if (file2.exists()) {
            deleteRecursive(file2);
        }
        if (!file.renameTo(file2)) {
            copyDirectory(file, file2);
            deleteRecursive(file);
        }
    }

    private static void copyDirectory(File file, File file2) throws IOException {
        if (file.isDirectory()) {
            if (!file2.exists() && !file2.mkdirs()) {
                throw new IOException("Cannot mkdir " + file2);
            }
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles != null) {
                for (File file3 : fileArrListFiles) {
                    copyDirectory(file3, new File(file2, file3.getName()));
                }
                return;
            }
            return;
        }
        copyFileThrows(file, file2);
    }

    private static void copyFileThrows(File file, File file2) throws IOException {
        File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file), 32768);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                byte[] bArr = new byte[32768];
                while (true) {
                    int i2 = bufferedInputStream.read(bArr);
                    if (i2 != -1) {
                        fileOutputStream.write(bArr, 0, i2);
                    } else {
                        fileOutputStream.flush();
                        fileOutputStream.close();
                        bufferedInputStream.close();
                        return;
                    }
                    try {
                        bufferedInputStream.close();
                    } catch (Throwable th) {
                        th.addSuppressed(th);
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th3) {
                    th2.addSuppressed(th3);
                }
                throw th2;
            }
        } catch (Throwable th4) {
            bufferedInputStream.close();
            throw th4;
        }
    }

    private static boolean copyFile(File file, File file2) {
        try {
            copyFileThrows(file, file2);
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    public static boolean deleteRecursive(File file) {
        File[] fileArrListFiles;
        if (file == null || !file.exists()) {
            return true;
        }
        if (file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                if (!deleteRecursive(file2)) {
                    return false;
                }
            }
        }
        return file.delete();
    }

    private static long getContentLength(HttpURLConnection httpURLConnection) {
        try {
            String headerField = httpURLConnection.getHeaderField("Content-Length");
            if (!TextUtils.isEmpty(headerField)) {
                long j2 = Long.parseLong(headerField.trim());
                if (j2 > 0) {
                    return j2;
                }
            }
        } catch (Throwable th) {
        }
        int contentLength = httpURLConnection.getContentLength();
        if (contentLength > 0) {
            return contentLength;
        }
        return -1L;
    }

    private static String safeName(String str) {
        return str.replaceAll("[^A-Za-z0-9_\\-]", "_");
    }

    private static String bytesToHex(byte[] bArr) {
        StringBuilder sb = new StringBuilder(bArr.length * 2);
        for (byte b2 : bArr) {
            int i2 = b2 & 255;
            if (i2 < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(i2));
        }
        return sb.toString();
    }

    public static final class VoiceSampleController {
        private final Context context;
        private final SampleStateListener listener;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private String playingVoiceId = null;
        private MediaPlayer mediaPlayer = null;
        private TextToSpeech tts = null;
        private boolean ttsReady = false;
        private String pendingTtsVoiceId = null;
        private String pendingTtsLangId = null;
        private String currentUtteranceId = null;
        private int uttCounter = 0;

        public VoiceSampleController(Context context, SampleStateListener sampleStateListener) {
            this.context = context.getApplicationContext();
            this.listener = sampleStateListener;
        }

        public String getPlayingVoiceId() {
            return this.playingVoiceId;
        }

        public void toggleSample(VoiceCatalogData.LanguageSpec languageSpec, VoiceCatalogData.VoiceSpec voiceSpec) {
            if (languageSpec == null || voiceSpec == null || !voiceSpec.hasSample) {
                return;
            }
            if (voiceSpec.id.equalsIgnoreCase(this.playingVoiceId)) {
                stop();
                return;
            }
            stop();
            if (VoiceCatalog.isVoiceInstalled(this.context, voiceSpec)) {
                playLocalTtsSample(languageSpec, voiceSpec);
            } else if (TextUtils.isEmpty(voiceSpec.sampleUrl) || !VoiceCatalog.isNetworkAvailable(this.context)) {
                notifyState(null, true);
            } else {
                playRemoteSample(voiceSpec);
            }
        }

        private void playRemoteSample(final VoiceCatalogData.VoiceSpec voiceSpec) {
            this.playingVoiceId = voiceSpec.id;
            notifyState(this.playingVoiceId, false);
            try {
                MediaPlayer mediaPlayer = new MediaPlayer();
                this.mediaPlayer = mediaPlayer;
                mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(1).build());
                mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.1
                    @Override // android.media.MediaPlayer.OnPreparedListener
                    public void onPrepared(MediaPlayer mediaPlayer2) {
                        if (VoiceSampleController.this.mediaPlayer == mediaPlayer2 && voiceSpec.id.equals(VoiceSampleController.this.playingVoiceId)) {
                            mediaPlayer2.start();
                        } else {
                            try {
                                mediaPlayer2.release();
                            } catch (Throwable th) {
                            }
                        }
                    }
                });
                mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.2
                    @Override // android.media.MediaPlayer.OnCompletionListener
                    public void onCompletion(MediaPlayer mediaPlayer2) {
                        if (VoiceSampleController.this.mediaPlayer == mediaPlayer2) {
                            VoiceSampleController.this.stop();
                        }
                    }
                });
                mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.3
                    @Override // android.media.MediaPlayer.OnErrorListener
                    public boolean onError(MediaPlayer mediaPlayer2, int i2, int i3) {
                        if (VoiceSampleController.this.mediaPlayer == mediaPlayer2) {
                            VoiceSampleController.this.stopInternal(true);
                        }
                        return true;
                    }
                });
                mediaPlayer.setDataSource(voiceSpec.sampleUrl);
                mediaPlayer.prepareAsync();
            } catch (Throwable th) {
                stopInternal(true);
            }
        }

        private void playLocalTtsSample(VoiceCatalogData.LanguageSpec languageSpec, VoiceCatalogData.VoiceSpec voiceSpec) {
            this.playingVoiceId = voiceSpec.id;
            notifyState(this.playingVoiceId, false);
            if (this.tts == null) {
                this.pendingTtsVoiceId = voiceSpec.id;
                this.pendingTtsLangId = languageSpec.id;
                this.tts = new TextToSpeech(this.context, new TextToSpeech.OnInitListener() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.4
                    @Override // android.speech.tts.TextToSpeech.OnInitListener
                    public void onInit(final int i2) {
                        VoiceSampleController.this.mainHandler.post(new Runnable() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.4.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (i2 == 0) {
                                    VoiceSampleController.this.ttsReady = true;
                                    if (VoiceSampleController.this.pendingTtsVoiceId != null && VoiceSampleController.this.pendingTtsVoiceId.equals(VoiceSampleController.this.playingVoiceId)) {
                                        VoiceSampleController.this.speakNow(VoiceSampleController.this.pendingTtsLangId, VoiceSampleController.this.pendingTtsVoiceId);
                                        return;
                                    }
                                    return;
                                }
                                VoiceSampleController.this.stopInternal(true);
                            }
                        });
                    }
                }, this.context.getPackageName());
                this.tts.setOnUtteranceProgressListener(new UtteranceProgressListener() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.5
                    @Override // android.speech.tts.UtteranceProgressListener
                    public void onStart(String str) {
                    }

                    @Override // android.speech.tts.UtteranceProgressListener
                    public void onDone(final String str) {
                        VoiceSampleController.this.mainHandler.post(new Runnable() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.5.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (str != null && str.equals(VoiceSampleController.this.currentUtteranceId)) {
                                    VoiceSampleController.this.stop();
                                }
                            }
                        });
                    }

                    @Override // android.speech.tts.UtteranceProgressListener
                    public void onError(final String str) {
                        VoiceSampleController.this.mainHandler.post(new Runnable() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.5.2
                            @Override // java.lang.Runnable
                            public void run() {
                                if (str != null && str.equals(VoiceSampleController.this.currentUtteranceId)) {
                                    VoiceSampleController.this.stopInternal(true);
                                }
                            }
                        });
                    }
                });
                return;
            }
            if (!this.ttsReady) {
                this.pendingTtsVoiceId = voiceSpec.id;
                this.pendingTtsLangId = languageSpec.id;
            } else {
                speakNow(languageSpec.id, voiceSpec.id);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void speakNow(String str, String str2) {
            if (this.tts == null || !this.ttsReady) {
                return;
            }
            try {
                StringBuilder sbAppend = new StringBuilder().append("vm_sample_");
                int i2 = this.uttCounter + 1;
                this.uttCounter = i2;
                String string = sbAppend.append(i2).toString();
                this.currentUtteranceId = string;
                String sampleTextForLanguage = VoiceCatalog.getSampleTextForLanguage(str);
                Bundle bundle = new Bundle();
                bundle.putString(RHVoiceService.KEY_PARAM_TEST_VOICE, str2);
                if (this.tts.speak(sampleTextForLanguage, 0, bundle, string) != 0) {
                    stopInternal(true);
                }
            } catch (Throwable th) {
                stopInternal(true);
            }
        }

        public void stop() {
            stopInternal(false);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void stopInternal(boolean z2) {
            boolean z3 = this.playingVoiceId != null;
            this.playingVoiceId = null;
            this.pendingTtsVoiceId = null;
            this.pendingTtsLangId = null;
            this.currentUtteranceId = null;
            if (this.mediaPlayer != null) {
                try {
                    if (this.mediaPlayer.isPlaying()) {
                        this.mediaPlayer.stop();
                    }
                } catch (Throwable th) {
                }
                try {
                    this.mediaPlayer.release();
                } catch (Throwable th2) {
                }
                this.mediaPlayer = null;
            }
            if (this.tts != null && this.ttsReady) {
                try {
                    this.tts.stop();
                } catch (Throwable th3) {
                }
            }
            if (z3 || z2) {
                notifyState(null, z2);
            }
        }

        public void release() {
            stopInternal(false);
            if (this.tts != null) {
                try {
                    this.tts.shutdown();
                } catch (Throwable th) {
                }
                this.tts = null;
                this.ttsReady = false;
            }
        }

        private void notifyState(final String str, final boolean z2) {
            if (this.listener != null) {
                this.mainHandler.post(new Runnable() { // from class: org.pbt.fasih.VoiceManagerHelper.VoiceSampleController.6
                    @Override // java.lang.Runnable
                    public void run() {
                        VoiceSampleController.this.listener.onSampleStateChanged(str, z2);
                    }
                });
            }
        }
    }

    public static boolean tryHandleTestVoice(RHVoiceService rHVoiceService, SynthesisRequest synthesisRequest, TTSEngine tTSEngine, TTSClient tTSClient, SynthesisParameters synthesisParameters) {
        Bundle params;
        if (rHVoiceService == null || synthesisRequest == null || tTSEngine == null || tTSClient == null || (params = synthesisRequest.getParams()) == null) {
            return false;
        }
        String string = params.getString(RHVoiceService.KEY_PARAM_TEST_VOICE);
        if (TextUtils.isEmpty(string)) {
            return false;
        }
        String text = synthesisRequest.getText();
        if (TextUtils.isEmpty(text)) {
            return true;
        }
        String strResolveEngineVoiceName = VoiceCatalog.resolveEngineVoiceName(rHVoiceService, string);
        if (TextUtils.isEmpty(strResolveEngineVoiceName)) {
            strResolveEngineVoiceName = string.trim();
        }
        if (VoiceCatalog.isArabicVoice(rHVoiceService, strResolveEngineVoiceName)) {
            BilingualHelper.speakDirectChunk(tTSEngine, tTSClient, BilingualHelper.processMixed(rHVoiceService, text), strResolveEngineVoiceName, synthesisParameters);
        } else {
            BilingualHelper.speakDirectChunk(tTSEngine, tTSClient, text, strResolveEngineVoiceName, BilingualHelper.getSecondaryParameters(rHVoiceService, synthesisParameters));
        }
        return true;
    }
}
