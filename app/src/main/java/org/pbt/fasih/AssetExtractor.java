package org.pbt.fasih;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public final class AssetExtractor {
    private static final int ASSET_SCHEMA_VERSION = 200000;
    private static final String TAG = "ArabicTTS.AssetExtractor";

    /* JADX WARN: Code duplicated, block: B:65:0x00e1 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private static void copyAssetFile(AssetManager assetManager, String str, File file, boolean z2) throws IOException {
        if (!(z2 || str.endsWith(".info") || str.endsWith(".conf") || str.endsWith(".fst") || str.endsWith(".dt") || str.endsWith("graph.txt") || str.endsWith("phonemes.xml") || str.endsWith("labelling.xml") || str.endsWith("bpf.txt")) && file.exists() && file.length() > 0) {
            return;
        }
        File parentFile = file.getParentFile();
        if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
            throw new IOException("Failed to create parent directory for file: " + file.getAbsolutePath());
        }
        Log.d(TAG, "Copying asset: " + str + " -> " + file.getAbsolutePath());
        InputStream inputStreamOpen = assetManager.open(str);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                byte[] bArr = new byte[65536];
                while (true) {
                    int i2 = inputStreamOpen.read(bArr);
                    if (i2 == -1) {
                        break;
                    } else {
                        fileOutputStream.write(bArr, 0, i2);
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
                fileOutputStream.flush();
                fileOutputStream.close();
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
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
            if (inputStreamOpen != null) {
                inputStreamOpen.close();
            }
            throw th4;
        }
    }

    private static void copyAssetFolder(AssetManager assetManager, String str, File file, boolean z2) throws IOException {
        String[] list = assetManager.list(str);
        if (list == null || list.length == 0) {
            copyAssetFile(assetManager, str, file, z2);
            return;
        }
        if (!file.exists() && !file.mkdirs() && !file.isDirectory()) {
            throw new IOException("Failed to create directory: " + file.getAbsolutePath());
        }
        for (String str2 : list) {
            copyAssetFolder(assetManager, str + "/" + str2, new File(file, str2), z2);
        }
    }

    private static boolean hasFile(File file, String str, long j2) {
        File file2 = new File(file, str);
        return file2.exists() && file2.length() > j2;
    }

    public static synchronized void copyAssets(Context context) {
        if (context == null) {
            return;
        }
        File file = new File(context.getFilesDir(), "data");
        SharedPreferences sharedPreferences = context.getSharedPreferences("asset_extractor", 0);
        int i2 = sharedPreferences.getInt("extracted_version", -1);
        boolean z2 = hasFile(file, "languages/Arabic/numbers.fst", 100L) && hasFile(file, "languages/Arabic_fasih/language.info", 10L) && hasFile(file, "languages/Arabic_fasih/g2p.fst", 10000L) && hasFile(file, "languages/Arabic_fasih/labelling.xml", 100L) && hasFile(file, "languages/English/language.info", 10L);
        boolean z3 = !VoiceCatalog.getInstalledArabicVoices(context).isEmpty();
        if (i2 == ASSET_SCHEMA_VERSION && z2 && z3) {
            ConsonantRepairHelper.syncIfNeeded(context);
            EmojiCleanupHelper.cleanupInjectedFallbackEmojis(context);
            return;
        }
        Log.i(TAG, "Extracting bundled TTS data assets to: " + file.getAbsolutePath());
        boolean z4 = i2 != ASSET_SCHEMA_VERSION;
        try {
            cleanupLegacyZaydFiles(new File(file, "voices/Arabic/Zayd/24000"));
            copyAssetFolder(context.getAssets(), "data/languages", new File(file, "languages"), z4);
            File file2 = new File(file, "voices/Arabic/Zayd");
            if (!z3 || !VoiceCatalog.isVoiceFolderValid(file2) || (z4 && i2 < 0)) {
                copyAssetFolder(context.getAssets(), "data/voices/Arabic/Zayd", file2, z4);
                VoiceCatalog.setInstalledVersion(context, "Zayd", 1);
            }
            File file3 = new File(file, "voices/English/BDL");
            if (!VoiceCatalog.isVoiceFolderValid(file3) || (z4 && i2 < 0)) {
                copyAssetFolder(context.getAssets(), "data/voices/English/BDL", file3, z4);
                VoiceVersionHelper.setInstalledVersionString(context, "BDL", "4.1");
            }
            UnitsPackageHelper.onAfterAssetCopy(context);
            ConsonantRepairHelper.syncIfNeeded(context);
            EmojiCleanupHelper.cleanupInjectedFallbackEmojis(context);
            sharedPreferences.edit().putInt("extracted_version", ASSET_SCHEMA_VERSION).apply();
            Log.i(TAG, "Assets extraction completed successfully");
        } catch (IOException e2) {
            Log.e(TAG, "Failed to extract assets", e2);
        }
    }

    private static void cleanupLegacyZaydFiles(File file) {
        File[] fileArrListFiles;
        if (file == null || !file.isDirectory() || (fileArrListFiles = file.listFiles()) == null) {
            return;
        }
        for (File file2 : fileArrListFiles) {
            String name = file2.getName();
            if (!"voice.data".equals(name) && !"bpf.txt".equals(name)) {
                file2.delete();
            }
        }
    }
}
