package org.pbt.fasih;

import android.content.Context;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
final class PackageClient {
    public static final String getPath(Context context) {
        File dir = context.getDir("packages", 0);
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir.getAbsolutePath();
    }
}
