package org.pbt.fasih;

import android.content.Context;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public final class Config {
    private static final String CONFIG_FILE_NAME = "RHVoice.conf";
    private static final String TAG = "RHVoiceConfig";

    public static File getConfigFile(Context context) {
        return new File(getDir(context), CONFIG_FILE_NAME);
    }

    public static File getDictsRootDir(Context context) {
        return new File(getDir(context), "dicts");
    }

    public static File getDir(Context context) {
        File externalFilesDir = context.getExternalFilesDir(null);
        return externalFilesDir == null ? context.getDir("config", 0) : externalFilesDir;
    }

    public static File getLangDictsDir(Context context, String str) {
        return new File(getDictsRootDir(context), str);
    }
}
