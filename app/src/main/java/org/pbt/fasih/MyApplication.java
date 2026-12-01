package org.pbt.fasih;

import android.content.Context;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import p013f.D;

/* JADX INFO: loaded from: classes.dex */
public final class MyApplication extends p014f0.b {
    private static final String TAG = "ArabicTTS.MyApplication";

    public static void copyToClipboard(Context context, String str, String str2) {
        CrashReporter.copyToClipboardDirect(context, str, str2, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0() {
        try {
            AssetExtractor.copyAssets(this);
            Repository.initialize(this);
            DictionaryManager.loadDefault(this);
            DictionaryManager.initEmojiAsync(this);
        } catch (Throwable th) {
            Log.e(TAG, "Background initialization error", th);
        }
    }

    @Override // android.app.Application
    public void onCreate() {
        int i2 = 1;
        super.onCreate();
        CrashReporter.initialize(this);
        int[] iArr = V0.e.f924a;
        registerActivityLifecycleCallbacks(new V0.d());
        if (p013f.r.f3308b != 2) {
            p013f.r.f3308b = 2;
            synchronized (p013f.r.f3313h) {
                try {
                    Iterator it = p013f.r.g.iterator();
                    while (true) {
                        p041r.g gVar = (p041r.g) it;
                        if (!gVar.hasNext()) {
                            break;
                        }
                        p013f.r rVar = (p013f.r) ((WeakReference) gVar.next()).get();
                        if (rVar != null) {
                            ((D) rVar).m(true, true);
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        try {
            System.loadLibrary("onnxruntime");
            System.loadLibrary("onnxruntime4j_jni");
        } catch (Throwable th2) {
            Log.e(TAG, "Failed to preload onnxruntime", th2);
            CrashReporter.captureError(this, "PreloadOnnxRuntime", th2);
        }
        new Thread(new n(this, i2), "MyApplication-BgInit").start();
    }
}
