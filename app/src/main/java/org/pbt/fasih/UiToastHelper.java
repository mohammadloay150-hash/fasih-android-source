package org.pbt.fasih;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public final class UiToastHelper {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private UiToastHelper() {
    }

    public static void show(final Context context, final int i2, final int i3) {
        if (context == null) {
            return;
        }
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showNow(context, i2, i3);
        } else {
            MAIN_HANDLER.post(new Runnable() { // from class: org.pbt.fasih.UiToastHelper.1
                @Override // java.lang.Runnable
                public void run() {
                    UiToastHelper.showNow(context, i2, i3);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showNow(Context context, int i2, int i3) {
        try {
            Toast.makeText(context, i2, i3).show();
        } catch (Throwable th) {
        }
    }
}
