package org.pbt.fasih;

import android.text.TextUtils;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class TTSEngine {
    private long data;

    static {
        System.loadLibrary("RHVoice_jni");
        onClassInit();
    }

    public TTSEngine(String str, String str2, String[] strArr, String str3, Logger logger) {
        onInit(str, str2, strArr, str3, logger);
    }

    private native boolean doConfigure(String str, String str2);

    private native String doGetCachedPackageDir();

    private native String doGetPackageDirFromServer();

    private native VoiceInfo[] doGetVoices();

    private native void doSpeak(String str, SynthesisParameters synthesisParameters, TTSClient tTSClient);

    private static native void onClassInit();

    private native void onInit(String str, String str2, String[] strArr, String str3, Logger logger);

    private native void onShutdown();

    public static String sanitizeUtf16(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(str.length());
        int length = str.length();
        int i2 = 0;
        while (i2 < length) {
            char cCharAt = str.charAt(i2);
            if (Character.isHighSurrogate(cCharAt)) {
                int i3 = i2 + 1;
                if (i3 >= length || !Character.isLowSurrogate(str.charAt(i3))) {
                    sb.append(' ');
                } else {
                    sb.append(cCharAt);
                    sb.append(str.charAt(i3));
                    i2 = i3;
                }
            } else if (Character.isLowSurrogate(cCharAt)) {
                sb.append(' ');
            } else {
                sb.append(cCharAt);
            }
            i2++;
        }
        return sb.toString();
    }

    public boolean configure(String str, String str2) {
        if (TextUtils.isEmpty(str) || TextUtils.isEmpty(str2)) {
            return false;
        }
        return doConfigure(str, str2);
    }

    public String getCachedPackageDir() {
        return doGetCachedPackageDir();
    }

    public String getPackageDirFromServer() {
        return doGetPackageDirFromServer();
    }

    public List<VoiceInfo> getVoices() {
        return Arrays.asList(doGetVoices());
    }

    public void shutdown() {
        onShutdown();
    }

    public void speak(String str, SynthesisParameters synthesisParameters, TTSClient tTSClient) throws RHVoiceException {
        if (synthesisParameters.getVoiceProfile() == null) {
            throw new RHVoiceException("Voice not set");
        }
        String strSanitizeUtf16 = sanitizeUtf16(str);
        if (strSanitizeUtf16.trim().isEmpty()) {
            return;
        }
        try {
            doSpeak(strSanitizeUtf16, synthesisParameters, tTSClient);
        } catch (RHVoiceException e2) {
            if (e2.getMessage() != null && e2.getMessage().contains("Invalid UTF-16")) {
                String strReplaceAll = strSanitizeUtf16.replaceAll("[\\uD800-\\uDFFF]", " ");
                if (!strReplaceAll.trim().isEmpty()) {
                    doSpeak(strReplaceAll, synthesisParameters, tTSClient);
                    return;
                }
            }
            throw e2;
        }
    }

    public TTSEngine(String str, String str2, List<String> list, String str3, Logger logger) {
        this(str, str2, (String[]) list.toArray(new String[list.size()]), str3, logger);
    }

    public TTSEngine() {
        this("", "", new String[0], "", (Logger) null);
    }
}
