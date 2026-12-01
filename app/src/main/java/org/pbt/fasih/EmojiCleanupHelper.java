package org.pbt.fasih;

import android.content.Context;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public final class EmojiCleanupHelper {
    private static final String ENGLISH_EMOJI_SHA256 = "cdf4fe938dcc4b857f82e363bd6725141503a18cde8f10a2e477e3602ef41f43";
    private static final long ENGLISH_EMOJI_SIZE = 80119;
    private static final String SETSWANA_EMOJI_SHA256 = "298c9807720964921f07d0b096135345e9f9d385df5aeb55d83b16f485c114fc";
    private static final long SETSWANA_EMOJI_SIZE = 365580;

    private EmojiCleanupHelper() {
    }

    public static void cleanupInjectedFallbackEmojis(Context context) {
        if (context == null) {
            return;
        }
        try {
            File filesDir = context.getFilesDir();
            if (filesDir != null) {
                cleanupInjectedFallbackEmojisInDir(new File(filesDir, "data"));
            }
        } catch (Throwable th) {
        }
    }

    public static void cleanupInjectedFallbackEmojisInDir(File file) {
        File[] fileArrListFiles;
        if (file == null || !file.isDirectory()) {
            return;
        }
        File file2 = new File(file, "languages");
        if (!file2.isDirectory() || (fileArrListFiles = file2.listFiles()) == null) {
            return;
        }
        for (File file3 : fileArrListFiles) {
            if (file3 != null && file3.isDirectory() && !"English".equalsIgnoreCase(file3.getName())) {
                File file4 = new File(file3, "emoji.fst");
                if (file4.isFile()) {
                    long length = file4.length();
                    if (length == ENGLISH_EMOJI_SIZE) {
                        if (ENGLISH_EMOJI_SHA256.equalsIgnoreCase(sha256Hex(file4))) {
                            file4.delete();
                        }
                    } else if (length == SETSWANA_EMOJI_SIZE && SETSWANA_EMOJI_SHA256.equalsIgnoreCase(sha256Hex(file4))) {
                        file4.delete();
                    }
                }
            }
        }
    }

    /* JADX WARN: Unreachable blocks removed: 5, instructions: 5 */
    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't find top splitter block for handler:B:34:0x0065
        	at jadx.core.utils.BlockUtils.getTopSplitterForHandler(BlockUtils.java:1478)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.collectHandlerRegions(ExcHandlersRegionMaker.java:53)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.process(ExcHandlersRegionMaker.java:38)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:27)
        */
    private static java.lang.String sha256Hex(java.io.File r6) {
        /*
            r0 = 0
            java.lang.String r1 = "SHA-256"
            java.security.MessageDigest r1 = java.security.MessageDigest.getInstance(r1)     // Catch: java.lang.Throwable -> L53
            java.io.FileInputStream r2 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L53
            r2.<init>(r6)     // Catch: java.lang.Throwable -> L53
            r6 = 16384(0x4000, float:2.2959E-41)
            byte[] r6 = new byte[r6]     // Catch: java.lang.Throwable -> L50
        L11:
            int r0 = r2.read(r6)     // Catch: java.lang.Throwable -> L50
            r3 = -1
            r4 = 0
            if (r0 == r3) goto L1f
            if (r0 <= 0) goto L11
            r1.update(r6, r4, r0)     // Catch: java.lang.Throwable -> L50
            goto L11
        L1f:
            byte[] r6 = r1.digest()     // Catch: java.lang.Throwable -> L50
            java.lang.StringBuilder r0 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L50
            int r1 = r6.length     // Catch: java.lang.Throwable -> L50
            int r1 = r1 * 2
            r0.<init>(r1)     // Catch: java.lang.Throwable -> L50
            int r1 = r6.length     // Catch: java.lang.Throwable -> L50
        L2c:
            if (r4 >= r1) goto L45
            r3 = r6[r4]     // Catch: java.lang.Throwable -> L50
            r3 = r3 & 255(0xff, float:3.57E-43)
            r5 = 16
            if (r3 >= r5) goto L3b
            r5 = 48
            r0.append(r5)     // Catch: java.lang.Throwable -> L50
        L3b:
            java.lang.String r3 = java.lang.Integer.toHexString(r3)     // Catch: java.lang.Throwable -> L50
            r0.append(r3)     // Catch: java.lang.Throwable -> L50
            int r4 = r4 + 1
            goto L2c
        L45:
            java.lang.String r6 = r0.toString()     // Catch: java.lang.Throwable -> L50
            r2.close()     // Catch: java.lang.Throwable -> L4e
            goto L4f
        L4e:
            r0 = move-exception
        L4f:
            return r6
        L50:
            r6 = move-exception
            r0 = r2
            goto L54
        L53:
            r6 = move-exception
        L54:
            java.lang.String r6 = ""
            if (r0 == 0) goto L5d
            r0.close()     // Catch: java.lang.Throwable -> L5c
            goto L5d
        L5c:
            r0 = move-exception
        L5d:
            return r6
        L5e:
            r6 = move-exception
            if (r0 == 0) goto L66
            r0.close()     // Catch: java.lang.Throwable -> L65
            goto L66
        L65:
            r0 = move-exception
        L66:
            throw r6
        */
        throw new UnsupportedOperationException("Method not decompiled: org.pbt.fasih.EmojiCleanupHelper.sha256Hex(java.io.File):java.lang.String");
    }
}
