package org.pbt.fasih;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
public final class CrashReporter {
    private static final String PREF_LAST_COPIED_HASH = "last_copied_crash_hash";
    private static final String PREF_PENDING_CRASH = "pending_crash_report_payload";
    private static final String TAG = "CrashReporter";
    private static final AtomicBoolean HAS_COPIED_CRASH_ONCE = new AtomicBoolean(false);
    private static volatile boolean isInitialized = false;

    private CrashReporter() {
    }

    public static void captureError(Context context, String str, Throwable th) {
        if (context == null || th == null) {
            return;
        }
        String errorReport = formatErrorReport(D1.d.h("CAUGHT_ERROR: ", str), Thread.currentThread().getName(), th);
        Log.e(TAG, errorReport, th);
        if (CrashReporterHelper.markErrorIfNew(context, android.support.v4.media.session.b.y(context.getApplicationContext()), errorReport.hashCode())) {
            copyToClipboardDirect(context, "ArabicTTS_Error", errorReport, true);
        }
    }

    public static void copyToClipboardDirect(final Context context, final String str, final String str2, final boolean z2) {
        if (context == null || str2 == null) {
            return;
        }
        Runnable runnable = new Runnable() { // from class: org.pbt.fasih.c
            @Override // java.lang.Runnable
            public final void run() {
                CrashReporter.lambda$copyToClipboardDirect$1(context, str, str2, z2);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            new Handler(Looper.getMainLooper()).post(runnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void flushPendingCrashReport(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            String strConsumeValidPending = CrashReporterHelper.consumeValidPending(activity, android.support.v4.media.session.b.y(activity.getApplicationContext()));
            if (strConsumeValidPending == null || strConsumeValidPending.isEmpty()) {
                return;
            }
            copyToClipboardDirect(activity, "ArabicTTS_Crash", strConsumeValidPending, true);
            Log.i(TAG, "Pending crash report successfully copied to clipboard once on activity resume.");
        } catch (Throwable th) {
            Log.w(TAG, "Error flushing pending crash report", th);
        }
    }

    private static String formatErrorReport(String str, String str2, Throwable th) {
        StringBuilder sb = new StringBuilder("========================================\n🔴 Fasih - ERROR REPORT\n========================================\nType: ");
        String str3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
        sb.append(str);
        sb.append("\nTime: ");
        sb.append(str3);
        sb.append("\nThread: ");
        sb.append(str2);
        sb.append("\nApp Version: 2.0 (200001)\nDevice: ");
        sb.append(Build.MANUFACTURER);
        sb.append(" ");
        sb.append(Build.MODEL);
        sb.append("\nAndroid Version: ");
        sb.append(Build.VERSION.RELEASE);
        sb.append(" (API ");
        sb.append(Build.VERSION.SDK_INT);
        sb.append(")\n----------------------------------------\nException: ");
        sb.append(th != null ? th.getClass().getName() : "null");
        sb.append("\nMessage: ");
        sb.append(th != null ? th.getMessage() : "null");
        sb.append("\n----------------------------------------\nStack Trace:\n");
        if (th != null) {
            StringWriter stringWriter = new StringWriter();
            th.printStackTrace(new PrintWriter(stringWriter));
            sb.append(stringWriter.toString());
        } else {
            sb.append("No stack trace available.\n");
        }
        sb.append("========================================\n");
        return sb.toString();
    }

    private static void handleUncaughtException(Context context, Thread thread, Throwable th) {
        String errorReport = formatErrorReport("UNEXPECTED_CRASH", thread != null ? thread.getName() : "Unknown", th);
        Log.e(TAG, errorReport, th);
        savePendingCrashReport(context, errorReport);
        if (HAS_COPIED_CRASH_ONCE.compareAndSet(false, true)) {
            copyToClipboardDirect(context, "ArabicTTS_Crash", errorReport, false);
        }
    }

    public static void initialize(final Application application) {
        if (isInitialized || application == null) {
            return;
        }
        isInitialized = true;
        final Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: org.pbt.fasih.b
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public final void uncaughtException(Thread thread, Throwable th) {
                CrashReporter.lambda$initialize$0(application, defaultUncaughtExceptionHandler, thread, th);
            }
        });
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() { // from class: org.pbt.fasih.CrashReporter.1
            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityCreated(Activity activity, Bundle bundle) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityDestroyed(Activity activity) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityPaused(Activity activity) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityResumed(Activity activity) {
                CrashReporter.flushPendingCrashReport(activity);
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityStarted(Activity activity) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityStopped(Activity activity) {
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$copyToClipboardDirect$1(Context context, String str, String str2, boolean z2) {
        try {
            ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService("clipboard");
            if (clipboardManager != null) {
                clipboardManager.setPrimaryClip(ClipData.newPlainText(str, str2));
                if (z2 && (context instanceof Activity)) {
                    Toast.makeText(context, R.string.msg_error_report_copied, 0).show();
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "Could not write to clipboard directly: " + th.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$initialize$0(Application application, Thread.UncaughtExceptionHandler uncaughtExceptionHandler, Thread thread, Throwable th) {
        try {
            handleUncaughtException(application, thread, th);
            if (uncaughtExceptionHandler != null) {
                uncaughtExceptionHandler.uncaughtException(thread, th);
            }
        } catch (Throwable th2) {
            try {
                Log.e(TAG, "Failed in custom uncaught exception handler", th2);
            } finally {
                if (uncaughtExceptionHandler != null) {
                    uncaughtExceptionHandler.uncaughtException(thread, th);
                }
            }
        }
    }

    private static void savePendingCrashReport(Context context, String str) {
        if (context == null || str == null) {
            return;
        }
        try {
            CrashReporterHelper.savePending(context, android.support.v4.media.session.b.y(context.getApplicationContext()), str);
        } catch (Throwable unused) {
        }
    }
}
