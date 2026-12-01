package org.pbt.fasih;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final class UpdateHelper {
    public static final long AUTO_CHECK_INTERVAL_MS = 21600000;
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int DOWNLOAD_READ_TIMEOUT_MS = 30000;
    private static final String FILE_PROVIDER_AUTHORITY = "org.pbt.fasih.fileprovider";
    private static final int MAX_REDIRECTS = 5;
    public static final String PREF_AUTO_CHECK_UPDATES = "auto_check_updates";
    public static final String PREF_IGNORED_VERSION_CODE = "ignored_update_version_code";
    public static final String PREF_LAST_AUTO_CHECK_MS = "last_auto_update_check_ms";
    public static final String PREF_SNOOZED_VERSION_CODE = "snoozed_update_version_code";
    public static final String PREF_SNOOZE_UNTIL_MS = "snooze_update_until_ms";
    private static final int READ_TIMEOUT_MS = 15000;
    public static final String UPDATE_JSON_URL = "https://raw.githubusercontent.com/PlanetBlindTech/Fasih-Android/main/update.json";
    private static AlertDialog sActiveDialog;
    private static boolean sAwaitingPermissionReturn;
    private static boolean sIsResumed;
    private static boolean sLaunchInstallerOnResume;
    private static File sPendingApkFile;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean AUTO_CHECK_RUNNING = new AtomicBoolean(false);
    private static WeakReference<Activity> sActivityRef = new WeakReference<>(null);

    public static final class UpdateInfo {
        public final String apkUrl;
        public final String changelogAr;
        public final String changelogEn;
        public final String sha256;
        public final long sizeBytes;
        public final long versionCode;
        public final String versionName;

        public UpdateInfo(long j2, String str, String str2, String str3, long j3, String str4, String str5) {
            this.versionCode = j2;
            this.versionName = str;
            this.apkUrl = str2;
            this.sha256 = str3;
            this.sizeBytes = j3;
            this.changelogAr = str4;
            this.changelogEn = str5;
        }
    }

    private UpdateHelper() {
    }

    public static void onMainActivityCreate(Activity activity) {
        if (activity == null) {
            return;
        }
        sActivityRef = new WeakReference<>(activity);
        final Context applicationContext = activity.getApplicationContext();
        new Thread(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.1
            @Override // java.lang.Runnable
            public void run() {
                UpdateHelper.cleanupOldApks(applicationContext);
            }
        }, "RHVoice-UpdateCleanup").start();
        if (!PreferenceManager.getDefaultSharedPreferences(applicationContext).getBoolean(PREF_AUTO_CHECK_UPDATES, true) || !isNetworkAvailable(applicationContext) || !AUTO_CHECK_RUNNING.compareAndSet(false, true)) {
            return;
        }
        new Thread(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    final UpdateInfo updateInfoFetchUpdateInfo = UpdateHelper.fetchUpdateInfo(null);
                    if (updateInfoFetchUpdateInfo != null && updateInfoFetchUpdateInfo.versionCode > 0) {
                        long jCurrentTimeMillis = System.currentTimeMillis();
                        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(applicationContext);
                        defaultSharedPreferences.edit().putLong(UpdateHelper.PREF_LAST_AUTO_CHECK_MS, jCurrentTimeMillis).apply();
                        if (updateInfoFetchUpdateInfo.versionCode <= UpdateHelper.getInstalledVersionCode(applicationContext)) {
                            UpdateHelper.AUTO_CHECK_RUNNING.set(false);
                            return;
                        }
                        if (updateInfoFetchUpdateInfo.versionCode == defaultSharedPreferences.getLong(UpdateHelper.PREF_IGNORED_VERSION_CODE, -1L)) {
                            UpdateHelper.AUTO_CHECK_RUNNING.set(false);
                            return;
                        }
                        long j2 = defaultSharedPreferences.getLong(UpdateHelper.PREF_SNOOZED_VERSION_CODE, -1L);
                        long j3 = defaultSharedPreferences.getLong(UpdateHelper.PREF_SNOOZE_UNTIL_MS, 0L);
                        if (updateInfoFetchUpdateInfo.versionCode == j2 && jCurrentTimeMillis < j3) {
                            UpdateHelper.AUTO_CHECK_RUNNING.set(false);
                            return;
                        } else {
                            if (!UpdateHelper.isHttpsUrl(updateInfoFetchUpdateInfo.apkUrl)) {
                                UpdateHelper.AUTO_CHECK_RUNNING.set(false);
                                return;
                            }
                            UpdateHelper.MAIN_HANDLER.post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Activity activity2 = (Activity) UpdateHelper.sActivityRef.get();
                                    if (UpdateHelper.isActivityUsable(activity2)) {
                                        UpdateHelper.showUpdateAvailableDialog(activity2, updateInfoFetchUpdateInfo, false);
                                    }
                                }
                            });
                        }
                        UpdateHelper.AUTO_CHECK_RUNNING.set(false);
                        return;
                    }
                    UpdateHelper.AUTO_CHECK_RUNNING.set(false);
                } catch (Throwable th) {
                }
            }
        }, "RHVoice-AutoUpdateCheck").start();
    }

    public static void onMainActivityResume(final Activity activity) {
        if (activity == null) {
            return;
        }
        sActivityRef = new WeakReference<>(activity);
        sIsResumed = true;
        if (sLaunchInstallerOnResume && sPendingApkFile != null && sPendingApkFile.isFile()) {
            sLaunchInstallerOnResume = false;
            final File file = sPendingApkFile;
            activity.getWindow().getDecorView().post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.3
                @Override // java.lang.Runnable
                public void run() {
                    if (UpdateHelper.isActivityUsable(activity)) {
                        UpdateHelper.launchPackageInstaller(activity, file);
                    }
                }
            });
        } else if (sAwaitingPermissionReturn) {
            sAwaitingPermissionReturn = false;
            final File file2 = sPendingApkFile;
            if (file2 != null && file2.isFile() && canInstallPackages(activity)) {
                activity.getWindow().getDecorView().post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (UpdateHelper.isActivityUsable(activity)) {
                            UpdateHelper.launchPackageInstaller(activity, file2);
                        }
                    }
                });
            } else {
                sPendingApkFile = null;
            }
        }
    }

    public static void onMainActivityPause(Activity activity) {
        Activity activity2 = sActivityRef.get();
        if (activity2 == null || activity2 == activity) {
            sIsResumed = false;
        }
    }

    public static void onMainActivityDestroy(Activity activity) {
        if (sActivityRef.get() == activity) {
            sIsResumed = false;
            dismissActiveDialog();
            sActivityRef = new WeakReference<>(null);
        }
    }

    public static void checkManually(Activity activity) {
        if (!isActivityUsable(activity)) {
            return;
        }
        sActivityRef = new WeakReference<>(activity);
        final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        showCheckingDialog(activity, atomicBoolean);
        final Context applicationContext = activity.getApplicationContext();
        new Thread(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.5
            @Override // java.lang.Runnable
            public void run() {
                final boolean z2 = true;
                final UpdateInfo updateInfoFetchUpdateInfo = null;
                try {
                    updateInfoFetchUpdateInfo = UpdateHelper.fetchUpdateInfo(atomicBoolean);
                    if (updateInfoFetchUpdateInfo != null && updateInfoFetchUpdateInfo.versionCode > 0) {
                        z2 = false;
                    }
                } catch (Throwable th) {
                }
                UpdateHelper.MAIN_HANDLER.post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!atomicBoolean.get()) {
                            UpdateHelper.dismissActiveDialog();
                            Activity activity2 = (Activity) UpdateHelper.sActivityRef.get();
                            if (!UpdateHelper.isActivityUsable(activity2)) {
                                return;
                            }
                            if (z2 || updateInfoFetchUpdateInfo == null) {
                                UpdateHelper.showMessageDialog(activity2, activity2.getString(R.string.update_check_failed));
                                return;
                            }
                            if (updateInfoFetchUpdateInfo.versionCode <= UpdateHelper.getInstalledVersionCode(applicationContext) || !UpdateHelper.isHttpsUrl(updateInfoFetchUpdateInfo.apkUrl)) {
                                UpdateHelper.showMessageDialog(activity2, activity2.getString(R.string.update_up_to_date));
                            } else {
                                UpdateHelper.showUpdateAvailableDialog(activity2, updateInfoFetchUpdateInfo, true);
                            }
                        }
                    }
                });
            }
        }, "RHVoice-ManualUpdateCheck").start();
    }

    private static void showCheckingDialog(Activity activity, final AtomicBoolean atomicBoolean) {
        dismissActiveDialog();
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        int iDp = dp(activity, 24);
        linearLayout.setPadding(iDp, dp(activity, 20), iDp, dp(activity, 12));
        ProgressBar progressBar = new ProgressBar(activity);
        progressBar.setIndeterminate(true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginEnd(dp(activity, 16));
        linearLayout.addView(progressBar, layoutParams);
        TextView textView = new TextView(activity);
        textView.setText(R.string.update_checking_msg);
        textView.setTextSize(2, 15.0f);
        linearLayout.addView(textView);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).setNegativeButton(R.string.update_cancel_btn, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.UpdateHelper.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                atomicBoolean.set(true);
                dialogInterface.dismiss();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: org.pbt.fasih.UpdateHelper.6
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialogInterface) {
                atomicBoolean.set(true);
            }
        }).create();
        sActiveDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showMessageDialog(Activity activity, String str) {
        dismissActiveDialog();
        AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setMessage(str).setPositiveButton(R.string.update_ok_btn, (DialogInterface.OnClickListener) null).create();
        sActiveDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    public static void showUpdateAvailableDialog(final Activity activity, final UpdateInfo updateInfo, final boolean z2) {
        dismissActiveDialog();
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(false);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        int iDp = dp(activity, 24);
        int iDp2 = dp(activity, 12);
        linearLayout.setPadding(iDp, iDp2, iDp, iDp2);
        TextView textView = new TextView(activity);
        Object[] objArr = new Object[1];
        objArr[0] = !TextUtils.isEmpty(updateInfo.versionName) ? updateInfo.versionName : String.valueOf(updateInfo.versionCode);
        textView.setText(activity.getString(R.string.update_version_label, objArr));
        textView.setTextSize(2, 16.0f);
        textView.setTypeface(null, 1);
        linearLayout.addView(textView);
        String strSelectLocalizedChangelog = selectLocalizedChangelog(activity, updateInfo);
        if (!TextUtils.isEmpty(strSelectLocalizedChangelog)) {
            TextView textView2 = new TextView(activity);
            textView2.setText(R.string.update_whats_new_label);
            textView2.setTextSize(2, 15.0f);
            textView2.setTypeface(null, 1);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(activity, 12);
            layoutParams.bottomMargin = dp(activity, 6);
            linearLayout.addView(textView2, layoutParams);
            TextView textView3 = new TextView(activity);
            textView3.setText(strSelectLocalizedChangelog);
            textView3.setTextSize(2, 15.0f);
            textView3.setLineSpacing(0.0f, 1.25f);
            linearLayout.addView(textView3);
        }
        scrollView.addView(linearLayout, new ViewGroup.LayoutParams(-1, -2));
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(activity).setTitle(R.string.update_available_title).setView(scrollView).setPositiveButton(R.string.update_download_btn, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.UpdateHelper.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                dialogInterface.dismiss();
                UpdateHelper.startDownload(activity, updateInfo);
            }
        }).setNegativeButton(R.string.update_cancel_btn, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.UpdateHelper.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                if (!z2) {
                    UpdateHelper.snoozeVersion(activity, updateInfo.versionCode);
                }
                dialogInterface.dismiss();
            }
        });
        if (!z2) {
            negativeButton.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: org.pbt.fasih.UpdateHelper.10
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialogInterface) {
                    UpdateHelper.snoozeVersion(activity, updateInfo.versionCode);
                }
            });
            negativeButton.setNeutralButton(R.string.update_ignore_btn, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.UpdateHelper.11
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i2) {
                    PreferenceManager.getDefaultSharedPreferences(activity.getApplicationContext()).edit().putLong(UpdateHelper.PREF_IGNORED_VERSION_CODE, updateInfo.versionCode).apply();
                    dialogInterface.dismiss();
                }
            });
        }
        AlertDialog alertDialogCreate = negativeButton.create();
        sActiveDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void snoozeVersion(Context context, long j2) {
        if (context == null || j2 <= 0) {
            return;
        }
        PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).edit().putLong(PREF_SNOOZED_VERSION_CODE, j2).putLong(PREF_SNOOZE_UNTIL_MS, System.currentTimeMillis() + AUTO_CHECK_INTERVAL_MS).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void startDownload(Activity activity, final UpdateInfo updateInfo) {
        if (!isActivityUsable(activity)) {
            return;
        }
        final File file = new File(activity.getApplicationContext().getFilesDir(), "updates");
        if (!file.exists()) {
            file.mkdirs();
        }
        final File file2 = new File(file, "update_" + updateInfo.versionCode + ".apk");
        if (file2.isFile() && isDownloadedApkValid(file2, updateInfo)) {
            launchPackageInstaller(activity, file2);
            return;
        }
        final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        dismissActiveDialog();
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        int iDp = dp(activity, 24);
        linearLayout.setPadding(iDp, dp(activity, 16), iDp, dp(activity, 8));
        final ProgressBar progressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setIndeterminate(true);
        linearLayout.addView(progressBar, new LinearLayout.LayoutParams(-1, -2));
        final TextView textView = new TextView(activity);
        textView.setText("0%");
        textView.setTextSize(2, 15.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(activity, 10);
        linearLayout.addView(textView, layoutParams);
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setTitle(R.string.update_downloading_title).setView(linearLayout).setCancelable(false).setNegativeButton(R.string.update_cancel_btn, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.UpdateHelper.12
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                atomicBoolean.set(true);
                dialogInterface.dismiss();
            }
        }).create();
        sActiveDialog = alertDialogCreate;
        alertDialogCreate.show();
        final File file3 = new File(file, "update_" + updateInfo.versionCode + ".apk.part");
        new Thread(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.13
            /* JADX WARN: Code duplicated, block: B:106:0x017c  */
            /* JADX WARN: Code duplicated, block: B:112:0x016d A[EXC_TOP_SPLITTER, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:120:0x0164 A[EXC_TOP_SPLITTER, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:124:0x015b A[EXC_TOP_SPLITTER, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:64:0x0128  */
            @Override // java.lang.Runnable
            public void run() {
                FileOutputStream fileOutputStream;
                HttpURLConnection httpURLConnectionOpenWithRedirects;
                BufferedInputStream bufferedInputStream;
                final boolean z2;
                MessageDigest messageDigest;
                boolean zEqualsIgnoreCase;
                int i2 = 0;
                try {
                    if (file3.exists()) {
                        file3.delete();
                    }
                    httpURLConnectionOpenWithRedirects = UpdateHelper.openWithRedirects(updateInfo.apkUrl, atomicBoolean, UpdateHelper.DOWNLOAD_READ_TIMEOUT_MS);
                    try {
                        long connectionContentLength = UpdateHelper.getConnectionContentLength(httpURLConnectionOpenWithRedirects);
                        if (connectionContentLength <= 0 && updateInfo.sizeBytes > 0) {
                            connectionContentLength = updateInfo.sizeBytes;
                        }
                        BufferedInputStream bufferedInputStream2 = new BufferedInputStream(httpURLConnectionOpenWithRedirects.getInputStream(), 16384);
                        try {
                            FileOutputStream fileOutputStream2 = new FileOutputStream(file3);
                            try {
                                if (!TextUtils.isEmpty(updateInfo.sha256)) {
                                    messageDigest = MessageDigest.getInstance("SHA-256");
                                } else {
                                    messageDigest = null;
                                }
                                byte[] bArr = new byte[16384];
                                int i3 = -1;
                                long j2 = 0;
                                long j3 = 0;
                                int i4 = -1;
                                while (true) {
                                    int i5 = bufferedInputStream2.read(bArr);
                                    if (i5 == i3 || atomicBoolean.get()) {
                                        break;
                                        break;
                                    }
                                    fileOutputStream2.write(bArr, i2, i5);
                                    if (messageDigest != null) {
                                        messageDigest.update(bArr, i2, i5);
                                    }
                                    j2 += (long) i5;
                                    if (connectionContentLength > 0) {
                                        final int iMin = (int) Math.min(100L, (j2 * 100) / connectionContentLength);
                                        long jCurrentTimeMillis = System.currentTimeMillis();
                                        if (iMin != i4 && (jCurrentTimeMillis - j3 >= 150 || iMin == 100)) {
                                            UpdateHelper.MAIN_HANDLER.post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.13.1
                                                @Override // java.lang.Runnable
                                                public void run() {
                                                    if (!atomicBoolean.get() && alertDialogCreate.isShowing()) {
                                                        progressBar.setIndeterminate(false);
                                                        progressBar.setProgress(iMin);
                                                        textView.setText(iMin + "%");
                                                    }
                                                }
                                            });
                                            i4 = iMin;
                                            j3 = jCurrentTimeMillis;
                                        }
                                        j2 = j2;
                                        i2 = 0;
                                        i3 = -1;
                                    } else {
                                        i2 = 0;
                                        i3 = -1;
                                    }
                                }
                                fileOutputStream2.flush();
                                fileOutputStream2.close();
                                bufferedInputStream2.close();
                                if (!atomicBoolean.get() && j2 > 0) {
                                    boolean z3 = updateInfo.sizeBytes <= 0 || j2 == updateInfo.sizeBytes;
                                    if (messageDigest == null) {
                                        zEqualsIgnoreCase = true;
                                    } else {
                                        zEqualsIgnoreCase = UpdateHelper.bytesToHex(messageDigest.digest()).equalsIgnoreCase(updateInfo.sha256.trim());
                                    }
                                    if (z3 && zEqualsIgnoreCase) {
                                        UpdateHelper.cleanupOtherApks(file, file2.getName());
                                        if (file2.exists()) {
                                            file2.delete();
                                        }
                                        if (file3.renameTo(file2)) {
                                            z2 = true;
                                        } else {
                                            z2 = false;
                                        }
                                    } else {
                                        z2 = false;
                                    }
                                } else {
                                    z2 = false;
                                }
                                if (httpURLConnectionOpenWithRedirects != null) {
                                    try {
                                        httpURLConnectionOpenWithRedirects.disconnect();
                                    } catch (Throwable th) {
                                    }
                                }
                                if (!z2 && file3.exists()) {
                                    file3.delete();
                                }
                            } catch (Throwable th2) {
                                bufferedInputStream = bufferedInputStream2;
                                fileOutputStream = fileOutputStream2;
                                if (fileOutputStream != null) {
                                    try {
                                        fileOutputStream.close();
                                    } catch (Throwable th3) {
                                    }
                                }
                                if (bufferedInputStream != null) {
                                    try {
                                        bufferedInputStream.close();
                                    } catch (Throwable th4) {
                                    }
                                }
                                if (httpURLConnectionOpenWithRedirects != null) {
                                    try {
                                        httpURLConnectionOpenWithRedirects.disconnect();
                                    } catch (Throwable th5) {
                                    }
                                }
                                if (file3.exists()) {
                                    file3.delete();
                                }
                                z2 = false;
                            }
                        } catch (Throwable th6) {
                            bufferedInputStream = bufferedInputStream2;
                            fileOutputStream = null;
                        }
                    } catch (Throwable th7) {
                        fileOutputStream = null;
                        bufferedInputStream = null;
                        if (fileOutputStream != null) {
                            fileOutputStream.close();
                        }
                        if (bufferedInputStream != null) {
                            bufferedInputStream.close();
                        }
                        if (httpURLConnectionOpenWithRedirects != null) {
                            httpURLConnectionOpenWithRedirects.disconnect();
                        }
                        if (file3.exists()) {
                            file3.delete();
                        }
                        z2 = false;
                        UpdateHelper.MAIN_HANDLER.post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.13.2
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!atomicBoolean.get()) {
                                    UpdateHelper.dismissActiveDialog();
                                    Activity activity2 = (Activity) UpdateHelper.sActivityRef.get();
                                    if (!UpdateHelper.isActivityUsable(activity2)) {
                                        return;
                                    }
                                    if (!z2 || !file2.isFile()) {
                                        UpdateHelper.showMessageDialog(activity2, activity2.getString(R.string.update_download_failed));
                                    } else if (UpdateHelper.sIsResumed) {
                                        UpdateHelper.launchPackageInstaller(activity2, file2);
                                    } else {
                                        File unused = UpdateHelper.sPendingApkFile = file2;
                                        boolean unused2 = UpdateHelper.sLaunchInstallerOnResume = true;
                                    }
                                }
                            }
                        });
                    }
                } catch (Throwable th8) {
                    fileOutputStream = null;
                    httpURLConnectionOpenWithRedirects = null;
                }
                UpdateHelper.MAIN_HANDLER.post(new Runnable() { // from class: org.pbt.fasih.UpdateHelper.13.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!atomicBoolean.get()) {
                            UpdateHelper.dismissActiveDialog();
                            Activity activity2 = (Activity) UpdateHelper.sActivityRef.get();
                            if (!UpdateHelper.isActivityUsable(activity2)) {
                                return;
                            }
                            if (!z2 || !file2.isFile()) {
                                UpdateHelper.showMessageDialog(activity2, activity2.getString(R.string.update_download_failed));
                            } else if (UpdateHelper.sIsResumed) {
                                UpdateHelper.launchPackageInstaller(activity2, file2);
                            } else {
                                File unused = UpdateHelper.sPendingApkFile = file2;
                                boolean unused2 = UpdateHelper.sLaunchInstallerOnResume = true;
                            }
                        }
                    }
                });
            }
        }, "RHVoice-UpdateDownload").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void launchPackageInstaller(Activity activity, File file) {
        if (!isActivityUsable(activity) || file == null || !file.isFile()) {
            return;
        }
        try {
            boolean zCanInstallPackages = canInstallPackages(activity);
            sPendingApkFile = file;
            sAwaitingPermissionReturn = !zCanInstallPackages;
            Uri uriBuildUpdateFileUri = buildUpdateFileUri(file);
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setDataAndType(uriBuildUpdateFileUri, "application/vnd.android.package-archive");
            intent.addFlags(1);
            activity.startActivity(intent);
        } catch (Throwable th) {
            try {
                Uri uriBuildUpdateFileUri2 = buildUpdateFileUri(file);
                Intent intent2 = new Intent("android.intent.action.INSTALL_PACKAGE");
                intent2.setData(uriBuildUpdateFileUri2);
                intent2.addFlags(1);
                activity.startActivity(intent2);
            } catch (Throwable th2) {
                sAwaitingPermissionReturn = false;
                sPendingApkFile = null;
                showMessageDialog(activity, activity.getString(R.string.update_download_failed));
            }
        }
    }

    private static Uri buildUpdateFileUri(File file) {
        return new Uri.Builder().scheme("content").authority(FILE_PROVIDER_AUTHORITY).encodedPath("/updates/" + Uri.encode(file.getName())).build();
    }

    private static boolean canInstallPackages(Context context) {
        if (Build.VERSION.SDK_INT < 26) {
            return true;
        }
        try {
            return context.getPackageManager().canRequestPackageInstalls();
        } catch (Throwable th) {
            return true;
        }
    }

    public static UpdateInfo fetchUpdateInfo(AtomicBoolean atomicBoolean) throws Exception {
        HttpURLConnection httpURLConnectionOpenWithRedirects;
        BufferedInputStream bufferedInputStream = null;
        try {
            httpURLConnectionOpenWithRedirects = openWithRedirects("https://raw.githubusercontent.com/PlanetBlindTech/Fasih-Android/main/update.json?t=" + System.currentTimeMillis(), atomicBoolean, READ_TIMEOUT_MS);
            try {
                BufferedInputStream bufferedInputStream2 = new BufferedInputStream(httpURLConnectionOpenWithRedirects.getInputStream(), 8192);
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[4096];
                    int i2 = 0;
                    while (true) {
                        int i3 = bufferedInputStream2.read(bArr);
                        if (i3 != -1) {
                            if (atomicBoolean == null || !atomicBoolean.get()) {
                                i2 += i3;
                                if (i2 > 262144) {
                                    throw new IllegalStateException("update.json too large");
                                }
                                byteArrayOutputStream.write(bArr, 0, i3);
                            } else {
                                try {
                                    bufferedInputStream2.close();
                                } catch (Throwable th) {
                                }
                                if (httpURLConnectionOpenWithRedirects != null) {
                                    try {
                                        httpURLConnectionOpenWithRedirects.disconnect();
                                    } catch (Throwable th2) {
                                    }
                                }
                                return null;
                            }
                        } else {
                            UpdateInfo updateJson = parseUpdateJson(new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8));
                            try {
                                bufferedInputStream2.close();
                            } catch (Throwable th3) {
                            }
                            if (httpURLConnectionOpenWithRedirects != null) {
                                try {
                                    httpURLConnectionOpenWithRedirects.disconnect();
                                } catch (Throwable th4) {
                                }
                            }
                            return updateJson;
                        }
                    }
                } catch (Throwable th5) {
                    th = th5;
                    bufferedInputStream = bufferedInputStream2;
                    if (bufferedInputStream != null) {
                        try {
                            bufferedInputStream.close();
                        } catch (Throwable th6) {
                        }
                    }
                    if (httpURLConnectionOpenWithRedirects != null) {
                        try {
                            httpURLConnectionOpenWithRedirects.disconnect();
                            throw th;
                        } catch (Throwable th7) {
                            throw th;
                        }
                    }
                    throw th;
                }
            } catch (Throwable th8) {
                th = th8;
            }
        } catch (Throwable th9) {
            th = th9;
            httpURLConnectionOpenWithRedirects = null;
        }
    }

    public static UpdateInfo parseUpdateJson(String str) throws Exception {
        JSONObject jSONObject = new JSONObject(str);
        return new UpdateInfo(jSONObject.optLong("versionCode", 0L), jSONObject.optString("versionName", "").trim(), jSONObject.optString("apkUrl", "").trim(), jSONObject.optString("sha256", "").trim(), jSONObject.optLong("sizeBytes", 0L), jSONObject.optString("changelogAr", "").trim(), jSONObject.optString("changelogEn", "").trim());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static HttpURLConnection openWithRedirects(String str, AtomicBoolean atomicBoolean, int i2) throws Exception {
        for (int i3 = 0; i3 <= 5; i3++) {
            if (atomicBoolean != null && atomicBoolean.get()) {
                throw new InterruptedException("Cancelled");
            }
            if (!isHttpsUrl(str)) {
                throw new SecurityException("Only HTTPS URLs are allowed");
            }
            URL url = new URL(str);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setInstanceFollowRedirects(false);
            httpURLConnection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            httpURLConnection.setReadTimeout(i2);
            httpURLConnection.setUseCaches(false);
            httpURLConnection.setRequestProperty("Cache-Control", "no-cache");
            httpURLConnection.setRequestProperty("User-Agent", "Fasih-Android");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307 || responseCode == 308) {
                String headerField = httpURLConnection.getHeaderField("Location");
                httpURLConnection.disconnect();
                if (TextUtils.isEmpty(headerField)) {
                    throw new IllegalStateException("Redirect missing Location");
                }
                str = new URL(url, headerField).toString();
            } else {
                if (responseCode < 200 || responseCode >= 300) {
                    httpURLConnection.disconnect();
                    throw new IllegalStateException("HTTP " + responseCode);
                }
                return httpURLConnection;
            }
        }
        throw new IllegalStateException("Too many redirects");
    }

    private static boolean isDownloadedApkValid(File file, UpdateInfo updateInfo) {
        try {
            if (updateInfo.sizeBytes > 0 && file.length() != updateInfo.sizeBytes) {
                return false;
            }
            if (TextUtils.isEmpty(updateInfo.sha256)) {
                return file.length() > 1024;
            }
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file), 16384);
            try {
                byte[] bArr = new byte[16384];
                while (true) {
                    int i2 = bufferedInputStream.read(bArr);
                    if (i2 != -1) {
                        messageDigest.update(bArr, 0, i2);
                    } else {
                        bufferedInputStream.close();
                        return bytesToHex(messageDigest.digest()).equalsIgnoreCase(updateInfo.sha256.trim());
                    }
                    return false;
                }
            } catch (Throwable th) {
                try {
                    bufferedInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long getConnectionContentLength(HttpURLConnection httpURLConnection) {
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

    /* JADX INFO: Access modifiers changed from: private */
    public static void cleanupOtherApks(File file, String str) {
        try {
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles == null) {
                return;
            }
            for (File file2 : fileArrListFiles) {
                if (file2 != null && file2.isFile() && file2.getName().endsWith(".apk") && !file2.getName().equals(str)) {
                    file2.delete();
                }
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void cleanupOldApks(Context context) {
        File[] fileArrListFiles;
        try {
            File file = new File(context.getFilesDir(), "updates");
            if (!file.isDirectory() || (fileArrListFiles = file.listFiles()) == null) {
                return;
            }
            long installedVersionCode = getInstalledVersionCode(context);
            PackageManager packageManager = context.getPackageManager();
            for (File file2 : fileArrListFiles) {
                if (file2 != null && file2.isFile()) {
                    String name = file2.getName();
                    if (name.endsWith(".part")) {
                        if (sPendingApkFile == null) {
                            file2.delete();
                        }
                    } else if (name.endsWith(".apk")) {
                        PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file2.getAbsolutePath(), 0);
                        if (packageArchiveInfo == null) {
                            file2.delete();
                        } else if ((Build.VERSION.SDK_INT >= 28 ? packageArchiveInfo.getLongVersionCode() : packageArchiveInfo.versionCode) <= installedVersionCode) {
                            file2.delete();
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    public static long getInstalledVersionCode(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode;
        } catch (Throwable th) {
            return 0L;
        }
    }

    public static String selectLocalizedChangelog(Context context, UpdateInfo updateInfo) {
        if (updateInfo == null) {
            return "";
        }
        boolean zIsArabicAppLocale = isArabicAppLocale(context);
        String str = zIsArabicAppLocale ? updateInfo.changelogAr : updateInfo.changelogEn;
        if (TextUtils.isEmpty(str)) {
            return zIsArabicAppLocale ? updateInfo.changelogEn : updateInfo.changelogAr;
        }
        return str;
    }

    public static boolean isArabicAppLocale(Context context) {
        String language;
        try {
            Configuration configuration = context.getResources().getConfiguration();
            if (Build.VERSION.SDK_INT >= 24 && !configuration.getLocales().isEmpty()) {
                language = configuration.getLocales().get(0).getLanguage();
            } else if (configuration.locale == null) {
                language = null;
            } else {
                language = configuration.locale.getLanguage();
            }
            if (TextUtils.isEmpty(language)) {
                language = Locale.getDefault().getLanguage();
            }
            return "ar".equalsIgnoreCase(language);
        } catch (Throwable th) {
            return "ar".equalsIgnoreCase(Locale.getDefault().getLanguage());
        }
    }

    private static boolean isNetworkAvailable(Context context) {
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
            if (connectivityManager == null) {
                return true;
            }
            Network activeNetwork = connectivityManager.getActiveNetwork();
            if (activeNetwork == null) {
                return false;
            }
            NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
            if (networkCapabilities != null && networkCapabilities.hasCapability(12)) {
                return true;
            }
            return false;
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isHttpsUrl(String str) {
        return str != null && str.toLowerCase(Locale.US).startsWith("https://");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isActivityUsable(Activity activity) {
        return (activity == null || activity.isFinishing() || activity.isDestroyed()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dismissActiveDialog() {
        try {
            if (sActiveDialog != null && sActiveDialog.isShowing()) {
                sActiveDialog.dismiss();
            }
        } catch (Throwable th) {
        }
        sActiveDialog = null;
    }

    private static int dp(Context context, int i2) {
        return Math.round(TypedValue.applyDimension(1, i2, context.getResources().getDisplayMetrics()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String bytesToHex(byte[] bArr) {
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
}
