package org.pbt.fasih;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Build;
import android.text.Html;
import android.text.Spanned;
import android.util.Base64;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/* JADX INFO: loaded from: classes.dex */
public abstract class DataPack {
    private static final String TAG = "RHVoiceDataPack";

    private void checkIfStopped(IDataSyncCallback iDataSyncCallback) throws IOException {
        if (iDataSyncCallback.isTaskStopped()) {
            throw new IOException("Cancelled");
        }
    }

    private void cleanup(Context context, int i2) {
        delete(getDownloadsDir(context));
        String packageName = getPackageName();
        File installationDir = i2 > 0 ? getInstallationDir(context, i2) : null;
        File[] fileArrListFiles = getDataDir(context).listFiles();
        if (fileArrListFiles == null) {
            return;
        }
        for (File file : fileArrListFiles) {
            if (file.getName().startsWith(packageName) && (installationDir == null || !installationDir.getPath().equals(file.getPath()))) {
                safeDelete(context, file);
            }
        }
    }

    public static final boolean close(Closeable closeable) {
        if (closeable == null) {
            return true;
        }
        try {
            closeable.close();
            return true;
        } catch (IOException unused) {
            return false;
        }
    }

    public static final void copyBytes(InputStream inputStream, OutputStream outputStream, IDataSyncCallback iDataSyncCallback) throws IOException {
        byte[] bArr = new byte[8092];
        while (true) {
            int i2 = inputStream.read(bArr);
            if (i2 == -1) {
                outputStream.flush();
                return;
            }
            if (i2 > 0) {
                outputStream.write(bArr, 0, i2);
            }
            if (iDataSyncCallback != null && iDataSyncCallback.isTaskStopped()) {
                outputStream.flush();
                throw new IOException("Cancelled");
            }
        }
    }

    private void downloadFile(Context context, IDataSyncCallback iDataSyncCallback) throws Throwable {
        InputStream inputStream;
        HttpURLConnection httpURLConnection;
        checkIfStopped(iDataSyncCallback);
        String link = getLink(context);
        if (!iDataSyncCallback.isConnected()) {
            throw new IOException("No connection");
        }
        if (!mkdir(getDownloadsDir(context)).booleanValue()) {
            throw new IOException("Unable to create downloads directory");
        }
        File tempDownloadFile = getTempDownloadFile(context);
        BufferedOutputStream bufferedOutputStream = null;
        try {
            long length = tempDownloadFile.exists() ? tempDownloadFile.length() : 0L;
            httpURLConnection = (HttpURLConnection) new URL(link).openConnection();
            try {
                httpURLConnection.setConnectTimeout(60000);
                httpURLConnection.setReadTimeout(60000);
                httpURLConnection.setRequestProperty("Accept-Encoding", "identity");
                if (length > 0) {
                    httpURLConnection.setRequestProperty("Range", "bytes=" + length + "-");
                }
                httpURLConnection.connect();
                checkIfStopped(iDataSyncCallback);
                int responseCode = httpURLConnection.getResponseCode();
                if (length > 0 && responseCode == 416) {
                    tempDownloadFile.delete();
                    throw new IOException("Range not satisfiable");
                }
                if (responseCode != 200 && (length <= 0 || responseCode != 206)) {
                    throw new IOException("Http Status: " + responseCode);
                }
                inputStream = httpURLConnection.getInputStream();
                try {
                    checkIfStopped(iDataSyncCallback);
                    BufferedOutputStream bufferedOutputStream2 = new BufferedOutputStream(new FileOutputStream(tempDownloadFile, responseCode == 206));
                    try {
                        copyBytes(inputStream, bufferedOutputStream2, iDataSyncCallback);
                        close(bufferedOutputStream2);
                        close(inputStream);
                        httpURLConnection.disconnect();
                        verifyFile(tempDownloadFile);
                        if (tempDownloadFile.renameTo(getDownloadFile(context))) {
                            return;
                        }
                        tempDownloadFile.delete();
                        throw new IOException("Unable to rename the file");
                    } catch (Throwable th) {
                        th = th;
                        bufferedOutputStream = bufferedOutputStream2;
                        close(bufferedOutputStream);
                        close(inputStream);
                        if (httpURLConnection != null) {
                            httpURLConnection.disconnect();
                        }
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            } catch (Throwable th3) {
                th = th3;
                inputStream = null;
            }
        } catch (Throwable th4) {
            th = th4;
            inputStream = null;
            httpURLConnection = null;
        }
    }

    private File getDownloadFile(Context context) {
        return new File(getDownloadsDir(context), getDownloadFileName());
    }

    private String getDownloadFileName() {
        return getBaseFileName() + "-v" + getVersionString() + ".zip";
    }

    private File getDownloadsDir(Context context) {
        return context.getDir("downloads-" + getType() + "-" + getId(), 0);
    }

    public static androidx.work.o getNetworkTypeSetting(Context context) {
        return getPrefs(context).getBoolean("wifi_only", false) ? androidx.work.o.f2498c : androidx.work.o.f2497b;
    }

    public static final SharedPreferences getPrefs(Context context) {
        return android.support.v4.media.session.b.y(context);
    }

    private File getTempDownloadFile(Context context) {
        return new File(getDownloadsDir(context), D1.d.j(new StringBuilder(), getDownloadFileName(), ".tmp"));
    }

    private String getWorkName() {
        return "org.pbt.fasih." + getType() + '.' + getId();
    }

    private InputStream open(Context context, IDataSyncCallback iDataSyncCallback) {
        try {
            return openResource(context);
        } catch (Exception unused) {
            return openLink(context, iDataSyncCallback);
        }
    }

    private InputStream openLink(Context context, IDataSyncCallback iDataSyncCallback) throws Throwable {
        File downloadFile = getDownloadFile(context);
        if (downloadFile.exists()) {
            verifyFile(downloadFile);
        } else {
            downloadFile(context, iDataSyncCallback);
        }
        return new FileInputStream(downloadFile);
    }

    private InputStream openResource(Context context) throws IOException {
        PackageInfo packageInfo = getPackageInfo(context);
        if (packageInfo == null) {
            throw new IOException("No package for " + getName());
        }
        if (packageInfo.versionCode != getVersionCode()) {
            throw new IOException("Version mismatch for " + getName());
        }
        try {
            Resources resources = context.createPackageContext(packageInfo.packageName, 0).getResources();
            int identifier = resources.getIdentifier("data", "raw", packageInfo.packageName);
            if (identifier != 0) {
                return resources.openRawResource(identifier);
            }
            throw new IOException("Resource not found");
        } catch (PackageManager.NameNotFoundException e2) {
            throw new IOException(e2);
        }
    }

    private void verifyFile(File file) throws Throwable {
        String str = getRes().dataMd5;
        if (str.isEmpty()) {
            return;
        }
        try {
            byte[] bArrDecode = Base64.decode(str, 0);
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            BufferedInputStream bufferedInputStream = null;
            try {
                BufferedInputStream bufferedInputStream2 = new BufferedInputStream(new FileInputStream(file));
                try {
                    byte[] bArr = new byte[8092];
                    while (true) {
                        int i2 = bufferedInputStream2.read(bArr);
                        if (i2 == -1) {
                            break;
                        } else if (i2 > 0) {
                            messageDigest.update(bArr, 0, i2);
                        }
                    }
                    close(bufferedInputStream2);
                    if (MessageDigest.isEqual(bArrDecode, messageDigest.digest())) {
                        close(null);
                        return;
                    } else {
                        file.delete();
                        throw new IOException("Bad file");
                    }
                } catch (Throwable th) {
                    th = th;
                    bufferedInputStream = bufferedInputStream2;
                }
            } catch (Throwable th2) {
                th = th2;
            }
            close(bufferedInputStream);
            throw th;
        } catch (NoSuchAlgorithmException | Exception unused) {
        }
    }

    public boolean canBeInstalledFromPackage(Context context) {
        PackageInfo packageInfo = getPackageInfo(context);
        return packageInfo != null && packageInfo.versionCode == getVersionCode();
    }

    public final boolean clean(File file) {
        if (!file.isDirectory()) {
            return false;
        }
        for (File file2 : file.listFiles()) {
            if (!delete(file2)) {
                return false;
            }
        }
        return true;
    }

    public final boolean delete(File file) {
        if (!file.exists()) {
            return true;
        }
        if (file.isDirectory()) {
            for (File file2 : file.listFiles()) {
                if (!delete(file2)) {
                    return false;
                }
            }
        }
        return file.delete();
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        TtsResource res = getRes();
        TtsResource res2 = ((DataPack) obj).getRes();
        if (res.name.equalsIgnoreCase(res2.name)) {
            Version version = res.version;
            int i2 = version.major;
            Version version2 = res2.version;
            if (i2 == version2.major && version.minor == version2.minor) {
                return true;
            }
        }
        return false;
    }

    public Spanned getAttribution(Context context) throws Throwable {
        String textFile = readTextFile(context, "attrib.html");
        if (textFile == null) {
            return null;
        }
        return Build.VERSION.SDK_INT >= 24 ? L.c.a(textFile, 63) : Html.fromHtml(textFile);
    }

    public abstract String getBaseFileName();

    public final File getDataDir(Context context) {
        return context.getDir("data", 0).getAbsoluteFile();
    }

    public abstract String getDisplayName();

    public abstract boolean getEnabled(Context context);

    public final String getId() {
        return getRes().getId();
    }

    public final File getInstallationDir(Context context, int i2) {
        return new File(getDataDir(context), String.format("%s.%d", getPackageName(), Integer.valueOf(i2)));
    }

    public final Version getInstalledVersion(Context context) {
        String path = getPath(context);
        if (path == null) {
            return null;
        }
        try {
            return getVersion(new File(path));
        } catch (IOException unused) {
            return null;
        }
    }

    public final String getLink(Context context) {
        return getRes().dataUrl;
    }

    public final String getName() {
        return getRes().name;
    }

    public final PackageInfo getPackageInfo(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(getPackageName(), 0);
            if (context.getApplicationInfo().uid != packageInfo.applicationInfo.uid) {
                return null;
            }
            return packageInfo;
        } catch (PackageManager.NameNotFoundException unused) {
            return null;
        }
    }

    public final String getPackageName() {
        return "org.pbt.fasih." + getType() + "." + getId();
    }

    public final String getPath(Context context) {
        int i2;
        File installationDir = getInstallationDir(context, getVersionCode());
        if (installationDir.exists()) {
            return installationDir.getPath();
        }
        int i3 = getPrefs(context).getInt(getVersionKey(), 0);
        if (i3 > 0 && i3 != getVersionCode()) {
            File installationDir2 = getInstallationDir(context, i3);
            if (installationDir2.exists()) {
                return installationDir2.getPath();
            }
        }
        PackageInfo packageInfo = getPackageInfo(context);
        if (packageInfo != null && (i2 = packageInfo.versionCode) != i3 && i2 != getVersionCode()) {
            File installationDir3 = getInstallationDir(context, packageInfo.versionCode);
            if (installationDir3.exists()) {
                return installationDir3.getPath();
            }
        }
        return null;
    }

    public abstract TtsResource getRes();

    public long getSyncFlag(Context context) {
        return getSyncFlag(context, false);
    }

    public final File getTempDir(Context context) {
        return context.getDir("tmp-" + getType() + "-" + getId(), 0);
    }

    public abstract String getTestMessage();

    public abstract String getType();

    public final Version getVersion(File file) {
        InputStreamReader inputStreamReader = new InputStreamReader(new BufferedInputStream(new FileInputStream(new File(file, getType() + ".info"))), "utf-8");
        try {
            Properties properties = new Properties();
            properties.load(inputStreamReader);
            String property = properties.getProperty("format");
            if (property == null) {
                return null;
            }
            String property2 = properties.getProperty("revision");
            if (property2 == null) {
                return null;
            }
            try {
                Version version = new Version();
                version.major = Integer.parseInt(property);
                version.minor = Integer.parseInt(property2);
                return version;
            } catch (NumberFormatException unused) {
                return null;
            }
        } finally {
            close(inputStreamReader);
        }
    }

    public final int getVersionCode(int i2, int i3) {
        return (i3 * 10) + (i2 * 1000);
    }

    public final String getVersionKey() {
        return getType() + "." + getId() + ".version";
    }

    public final String getVersionString() {
        Version version = getRes().version;
        return version.major + "." + version.minor;
    }

    public boolean install(Context context, IDataSyncCallback iDataSyncCallback) throws Throwable {
        ZipInputStream zipInputStream;
        if (isUpToDate(context)) {
            return true;
        }
        File tempDir = getTempDir(context);
        if (!mkdir(tempDir).booleanValue() || !clean(tempDir)) {
            return false;
        }
        BufferedOutputStream bufferedOutputStream = null;
        try {
            notifyDownloadStart(iDataSyncCallback);
            zipInputStream = new ZipInputStream(new BufferedInputStream(open(context, iDataSyncCallback)));
            while (true) {
                try {
                    ZipEntry nextEntry = zipInputStream.getNextEntry();
                    if (nextEntry == null) {
                        close(zipInputStream);
                        notifyDownloadDone(iDataSyncCallback);
                        int versionCode = getVersionCode(tempDir);
                        if (versionCode == getVersionCode() && getEnabled(context) && tempDir.renameTo(getInstallationDir(context, versionCode))) {
                            getPrefs(context).edit().putInt(getVersionKey(), versionCode).commit();
                            cleanup(context, versionCode);
                            notifyInstallation(iDataSyncCallback);
                            context.sendBroadcast(new Intent("android.speech.tts.engine.TTS_DATA_INSTALLED"));
                            close(null);
                            close(null);
                            delete(tempDir);
                            return true;
                        }
                        close(null);
                        close(null);
                        break;
                    }
                    checkIfStopped(iDataSyncCallback);
                    File file = new File(tempDir, nextEntry.getName());
                    if (!nextEntry.isDirectory()) {
                        if (mkdir(file.getParentFile()).booleanValue()) {
                            BufferedOutputStream bufferedOutputStream2 = new BufferedOutputStream(new FileOutputStream(file));
                            try {
                                copyBytes(zipInputStream, bufferedOutputStream2, null);
                                close(bufferedOutputStream2);
                                zipInputStream.closeEntry();
                            } catch (IOException unused) {
                                bufferedOutputStream = bufferedOutputStream2;
                            } catch (Throwable th) {
                                th = th;
                                bufferedOutputStream = bufferedOutputStream2;
                                close(bufferedOutputStream);
                                close(zipInputStream);
                                delete(tempDir);
                                throw th;
                            }
                        }
                        close(bufferedOutputStream);
                        close(zipInputStream);
                        break;
                    }
                    if (!mkdir(file).booleanValue()) {
                        close(bufferedOutputStream);
                        close(zipInputStream);
                        break;
                    }
                    zipInputStream.closeEntry();
                } catch (IOException unused2) {
                } catch (Throwable th2) {
                    th = th2;
                }
            }
        } catch (IOException unused3) {
            zipInputStream = null;
        } catch (Throwable th3) {
            th = th3;
            zipInputStream = null;
        }
        delete(tempDir);
        return false;
    }

    public final boolean isInstalled(Context context) {
        return getPath(context) != null;
    }

    public final boolean isUpToDate(Context context) {
        return getInstallationDir(context, getVersionCode()).exists();
    }

    public final Boolean mkdir(File file) {
        return file.isDirectory() ? Boolean.TRUE : Boolean.valueOf(file.mkdirs());
    }

    public abstract void notifyDownloadDone(IDataSyncCallback iDataSyncCallback);

    public abstract void notifyDownloadStart(IDataSyncCallback iDataSyncCallback);

    public abstract void notifyInstallation(IDataSyncCallback iDataSyncCallback);

    public abstract void notifyRemoval(IDataSyncCallback iDataSyncCallback);

    public String readTextFile(Context context, String str) throws Throwable {
        BufferedReader bufferedReader;
        String path = getPath(context);
        BufferedReader bufferedReader2 = null;
        if (path == null) {
            return null;
        }
        try {
            bufferedReader = new BufferedReader(new FileReader(new File(new File(path), str)));
            try {
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        String string = sb.toString();
                        close(bufferedReader);
                        return string;
                    }
                    sb.append(line);
                    sb.append('\n');
                }
            } catch (IOException unused) {
                close(bufferedReader);
                return null;
            } catch (Throwable th) {
                th = th;
                bufferedReader2 = bufferedReader;
                close(bufferedReader2);
                throw th;
            }
        } catch (IOException unused2) {
            bufferedReader = null;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public final boolean safeDelete(Context context, File file) {
        if (!file.exists()) {
            return true;
        }
        if (!file.isDirectory()) {
            return delete(file);
        }
        File tempDir = getTempDir(context);
        if (delete(tempDir) && file.renameTo(tempDir)) {
            return delete(tempDir);
        }
        return false;
    }

    public final void scheduleSync(Context context, boolean z2) {
        long syncFlag = getSyncFlag(context);
        if (syncFlag == 0) {
            return;
        }
        int i2 = z2 ? 1 : 2;
        androidx.work.p pVar = new androidx.work.p(0, DataSyncWorker.class);
        ((LinkedHashSet) pVar.f2513c).add(DataManager.WORK_TAG);
        androidx.work.e workInput = setWorkInput(new androidx.work.e());
        workInput.getClass();
        androidx.work.f fVar = new androidx.work.f(workInput.f2446a);
        androidx.work.f.b(fVar);
        ((D0.p) pVar.f2512b).f140e = fVar;
        androidx.work.q qVar = (androidx.work.q) pVar.b();
        p049v0.o oVarY0 = p049v0.o.y0();
        if (oVarY0 == null) {
            throw new IllegalStateException("WorkManager is not initialized properly.  The most likely cause is that you disabled WorkManagerInitializer in your manifest but forgot to call WorkManager#initialize in your Application#onCreate or a ContentProvider.");
        }
        String workName = getWorkName();
        List listSingletonList = Collections.singletonList(qVar);
        if (listSingletonList.isEmpty()) {
            throw new IllegalArgumentException("beginUniqueWork needs at least one OneTimeWorkRequest.");
        }
        p049v0.k kVar = new p049v0.k(oVarY0, workName, i2, listSingletonList, null);
        if (syncFlag == 2) {
            androidx.work.p pVar2 = new androidx.work.p(0, ConfirmNetworkDataWorker.class);
            ((LinkedHashSet) pVar2.f2513c).add(DataManager.WORK_TAG);
            List listSingletonList2 = Collections.singletonList((androidx.work.q) pVar2.b());
            if (!listSingletonList2.isEmpty()) {
                kVar = new p049v0.k(oVarY0, workName, 2, listSingletonList2, Collections.singletonList(kVar));
            }
            androidx.work.p pVar3 = new androidx.work.p(0, NetworkDataSyncWorker.class);
            ((LinkedHashSet) pVar3.f2513c).add(DataManager.WORK_TAG);
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            androidx.work.o networkTypeSetting = getNetworkTypeSetting(context);
            D1.e.e(networkTypeSetting, "networkType");
            ((D0.p) pVar3.f2512b).f144j = new androidx.work.d(networkTypeSetting, false, false, false, false, -1L, -1L, Build.VERSION.SDK_INT >= 24 ? v1.i.f(linkedHashSet) : v1.t.f6193a);
            List listSingletonList3 = Collections.singletonList((androidx.work.q) pVar3.b());
            if (!listSingletonList3.isEmpty()) {
                kVar = new p049v0.k(kVar.g, kVar.f6118h, 2, listSingletonList3, Collections.singletonList(kVar));
            }
        }
        kVar.r0();
    }

    public androidx.work.e setWorkInput(androidx.work.e eVar) {
        eVar.f2446a.put(getType() + "_id", getId());
        return eVar;
    }

    public boolean sync(Context context, IDataSyncCallback iDataSyncCallback) throws Throwable {
        if (!getEnabled(context)) {
            if (isInstalled(context)) {
                uninstall(context, iDataSyncCallback);
            } else {
                cleanup(context, 0);
            }
            return true;
        }
        if (!isUpToDate(context)) {
            boolean zInstall = install(context, iDataSyncCallback);
            if (getEnabled(context)) {
                return zInstall;
            }
            if (zInstall) {
                uninstall(context, iDataSyncCallback);
            } else {
                cleanup(context, 0);
            }
        }
        return true;
    }

    public String toString() {
        return getDisplayName();
    }

    public void uninstall(Context context, IDataSyncCallback iDataSyncCallback) {
        cleanup(context, 0);
        getPrefs(context).edit().remove(getVersionKey()).commit();
        notifyRemoval(iDataSyncCallback);
        context.sendBroadcast(new Intent("android.speech.tts.engine.TTS_DATA_INSTALLED"));
    }

    public long getSyncFlag(Context context, boolean z2) {
        if (!getEnabled(context)) {
            return isInstalled(context) ? 1L : 0L;
        }
        if (isUpToDate(context)) {
            return 0L;
        }
        return (z2 && canBeInstalledFromPackage(context)) ? 1L : 2L;
    }

    public final int getVersionCode() {
        Version version = getRes().version;
        return getVersionCode(version.major, version.minor);
    }

    public final int getVersionCode(File file) {
        Version version = getVersion(file);
        if (file == null) {
            return 0;
        }
        return getVersionCode(version.major, version.minor);
    }
}
