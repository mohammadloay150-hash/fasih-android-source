package org.pbt.fasih;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.widget.CompoundButton;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/* JADX INFO: loaded from: classes.dex */
public final class ConsonantRepairHelper {
    public static final String EXTRA_RELOAD_ENGINE = "reload_engine";
    private static final String MARKER_REL_PATH = "voices/Arabic/.repair_applied";
    public static final String PREF_CONSONANT_REPAIR = "consonant_repair";
    private static final String TAG = "ArabicTTS.ConsonantRepair";
    private static final Object LOCK = new Object();
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: org.pbt.fasih.ConsonantRepairHelper.1
        @Override // java.util.concurrent.ThreadFactory
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "RHVoice-RepairWorker");
            thread.setDaemon(true);
            return thread;
        }
    });
    private static final ExecutorService RELOAD_WORKER = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: org.pbt.fasih.ConsonantRepairHelper.2
        @Override // java.util.concurrent.ThreadFactory
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "RHVoice-RepairReload");
            thread.setDaemon(true);
            return thread;
        }
    });

    public static boolean isSyncNeeded(Context context) {
        return FasihQualityHelper.isSyncNeeded(context);
    }

    public static void setupCard(Activity activity) {
        FasihQualityHelper.setupGeneralSettingsCard(activity);
    }

    public static boolean syncIfNeeded(Context context) {
        return FasihQualityHelper.syncIfNeeded(context);
    }

    public static void updateCard(Activity activity) {
        FasihQualityHelper.updateGeneralSettingsCard(activity);
    }

    private ConsonantRepairHelper() {
    }

    public static boolean isCompatibleVoice(String str) {
        return isCompatibleVoice(null, str);
    }

    public static boolean isCompatibleVoice(Context context, String str) {
        if (str == null) {
            return false;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty() || "Zayd".equalsIgnoreCase(strTrim)) {
            return false;
        }
        if (context != null) {
            File[] fileArrListFiles = new File(getDataDir(context), "voices/Arabic").listFiles();
            if (fileArrListFiles != null) {
                for (File file : fileArrListFiles) {
                    if (file != null && file.isDirectory()) {
                        String voiceInfoField = VoiceCatalog.readVoiceInfoField(new File(file, "voice.info"), "name", file.getName());
                        if (strTrim.equalsIgnoreCase(file.getName()) || strTrim.equalsIgnoreCase(voiceInfoField)) {
                            File file2 = new File(file, "variants/repair.patch");
                            if (file2.isFile() && file2.length() > 8) {
                                return true;
                            }
                        }
                    }
                }
            }
            List<VoiceCatalogData.VoiceSpec> cachedArabicVoices = VoiceCatalog.getCachedArabicVoices(context);
            for (int i2 = 0; i2 < cachedArabicVoices.size(); i2++) {
                VoiceCatalogData.VoiceSpec voiceSpec = cachedArabicVoices.get(i2);
                if (strTrim.equalsIgnoreCase(voiceSpec.id) || strTrim.equalsIgnoreCase(voiceSpec.nameEn) || strTrim.equals(voiceSpec.nameAr)) {
                    return voiceSpec.hasConsonantRepair;
                }
            }
        }
        List<VoiceCatalogData.VoiceSpec> defaultArabicVoices = VoiceCatalogData.getDefaultArabicVoices();
        for (int i3 = 0; i3 < defaultArabicVoices.size(); i3++) {
            VoiceCatalogData.VoiceSpec voiceSpec2 = defaultArabicVoices.get(i3);
            if (strTrim.equalsIgnoreCase(voiceSpec2.id) || strTrim.equalsIgnoreCase(voiceSpec2.nameEn) || strTrim.equals(voiceSpec2.nameAr)) {
                return voiceSpec2.hasConsonantRepair;
            }
        }
        return false;
    }

    public static boolean isEnabled(Context context) {
        if (context == null) {
            return false;
        }
        try {
            return PreferenceManager.getDefaultSharedPreferences(context).getBoolean("consonant_repair", false);
        } catch (Throwable th) {
            return false;
        }
    }

    private static File getDataDir(Context context) {
        return new File(context.getFilesDir(), "data");
    }

    private static File getMarkerFile(Context context) {
        return new File(getDataDir(context), MARKER_REL_PATH);
    }

    public static void clearAppliedMarker(Context context) {
        if (context == null) {
            return;
        }
        synchronized (LOCK) {
            File markerFile = getMarkerFile(context);
            if (markerFile.exists()) {
                markerFile.delete();
            }
        }
    }

    public static boolean shouldReloadEngine(Context context, Intent intent) {
        if (intent != null && intent.getBooleanExtra(EXTRA_RELOAD_ENGINE, false)) {
            return true;
        }
        return isSyncNeeded(context);
    }

    public static void submitReload(Runnable runnable) {
        if (runnable != null) {
            RELOAD_WORKER.execute(runnable);
        }
    }

    private static void copyFile(File file, File file2) throws IOException {
        File file3 = new File(file2.getParentFile(), file2.getName() + ".tmp");
        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file), 65536);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file3);
            try {
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream, 65536);
                try {
                    copyUntilEof(bufferedInputStream, bufferedOutputStream, new byte[65536]);
                    bufferedOutputStream.flush();
                    fileOutputStream.getFD().sync();
                    bufferedOutputStream.close();
                    fileOutputStream.close();
                    bufferedInputStream.close();
                    replaceAtomically(file3, file2);
                } catch (Throwable th) {
                    try {
                        bufferedOutputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
                throw th3;
            }
        } catch (Throwable th5) {
            try {
                bufferedInputStream.close();
            } catch (Throwable th6) {
                th5.addSuppressed(th6);
            }
            throw th5;
        }
    }

    private static void replaceAtomically(File file, File file2) throws IOException {
        if (file.renameTo(file2)) {
            return;
        }
        if (file2.exists() && !file2.delete()) {
            file.delete();
            throw new IOException("Cannot replace " + file2.getAbsolutePath());
        }
        if (!file.renameTo(file2)) {
            file.delete();
            throw new IOException("Failed to rename " + file.getAbsolutePath() + " to " + file2.getAbsolutePath());
        }
    }

    public static void applyPatchStreaming(InputStream inputStream, InputStream inputStream2, OutputStream outputStream) throws IOException {
        byte[] bArr = new byte[8];
        int i2 = 0;
        readFully(inputStream2, bArr, 0, 8);
        if (bArr[0] != 70 || bArr[1] != 80 || bArr[2] != 65 || bArr[3] != 84) {
            throw new IOException("Invalid FPAT header");
        }
        long uInt32LE = readUInt32LE(bArr, 4);
        int i3 = 12;
        byte[] bArr2 = new byte[12];
        byte[] bArr3 = new byte[65536];
        long j2 = 0;
        long j3 = 0;
        while (j2 < uInt32LE) {
            readFully(inputStream2, bArr2, i2, i3);
            long uInt64LE = readUInt64LE(bArr2, i2);
            long uInt32LE2 = readUInt32LE(bArr2, 8);
            if (uInt64LE < j3 || uInt32LE2 < 0) {
                throw new IOException("Invalid FPAT hunk at index " + j2 + ": off=" + uInt64LE + ", cursor=" + j3 + ", ln=" + uInt32LE2);
            }
            long j4 = uInt64LE - j3;
            if (j4 > 0) {
                copyExact(inputStream, outputStream, j4, bArr3);
            }
            if (uInt32LE2 > 0) {
                skipExact(inputStream, uInt32LE2, bArr3);
                copyExact(inputStream2, outputStream, uInt32LE2, bArr3);
            }
            j3 = uInt64LE + uInt32LE2;
            j2++;
            i3 = 12;
            i2 = 0;
        }
        copyUntilEof(inputStream, outputStream, bArr3);
    }

    private static void readFully(InputStream inputStream, byte[] bArr, int i2, int i3) throws IOException {
        int i4 = 0;
        while (i4 < i3) {
            int i5 = inputStream.read(bArr, i2 + i4, i3 - i4);
            if (i5 < 0) {
                throw new EOFException("Unexpected EOF after " + i4 + " of " + i3 + " bytes");
            }
            i4 += i5;
        }
    }

    private static void copyExact(InputStream inputStream, OutputStream outputStream, long j2, byte[] bArr) throws IOException {
        while (j2 > 0) {
            int i2 = inputStream.read(bArr, 0, (int) Math.min(bArr.length, j2));
            if (i2 < 0) {
                throw new EOFException("Unexpected EOF while copying, remaining=" + j2);
            }
            outputStream.write(bArr, 0, i2);
            j2 -= (long) i2;
        }
    }

    private static void skipExact(InputStream inputStream, long j2, byte[] bArr) throws IOException {
        while (j2 > 0) {
            int i2 = inputStream.read(bArr, 0, (int) Math.min(bArr.length, j2));
            if (i2 < 0) {
                throw new EOFException("Unexpected EOF while skipping, remaining=" + j2);
            }
            j2 -= (long) i2;
        }
    }

    private static void copyUntilEof(InputStream inputStream, OutputStream outputStream, byte[] bArr) throws IOException {
        while (true) {
            int i2 = inputStream.read(bArr);
            if (i2 != -1) {
                outputStream.write(bArr, 0, i2);
            } else {
                return;
            }
        }
    }

    private static long readUInt32LE(byte[] bArr, int i2) {
        return ((((long) bArr[i2 + 3]) & 255) << 24) | (((long) bArr[i2]) & 255) | ((((long) bArr[i2 + 1]) & 255) << 8) | ((((long) bArr[i2 + 2]) & 255) << 16);
    }

    private static long readUInt64LE(byte[] bArr, int i2) throws IOException {
        long uInt32LE = readUInt32LE(bArr, i2);
        long uInt32LE2 = readUInt32LE(bArr, i2 + 4);
        if ((2147483648L & uInt32LE2) != 0) {
            throw new IOException("Offset exceeds signed 64-bit range");
        }
        return (uInt32LE2 << 32) | uInt32LE;
    }

    public static void applyAndNotify(final Context context) {
        if (context == null) {
            return;
        }
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        WORKER.execute(new Runnable() { // from class: org.pbt.fasih.ConsonantRepairHelper.3
            @Override // java.lang.Runnable
            public void run() {
                ConsonantRepairHelper.syncIfNeeded(context);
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
        });
    }

    /* JADX INFO: renamed from: org.pbt.fasih.ConsonantRepairHelper$4, reason: invalid class name */
    class AnonymousClass4 implements CompoundButton.OnCheckedChangeListener {
        final /* synthetic */ Activity val$activity;
        final /* synthetic */ SharedPreferences val$sp;

        AnonymousClass4(SharedPreferences sharedPreferences, Activity activity) {
            this.val$sp = sharedPreferences;
            this.val$activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.val$sp.edit().putBoolean("consonant_repair", z2).commit();
            ConsonantRepairHelper.applyAndNotify(this.val$activity);
        }
    }
}
