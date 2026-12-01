package org.pbt.fasih;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import android.content.Context;
import android.util.Log;
import android.util.LruCache;
import com.planetblindtech.barq.barq;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ArabicDiacritizer {
    private static final int CACHE_SIZE = 1500;
    private static final LruCache<String, String> DIACRITICS_CACHE = new LruCache<>(CACHE_SIZE);
    private static final long MAX_RAWI_BYTES = 12000000;
    private static final long MIN_RAWI_BYTES = 5000000;
    private static final String MODEL_ASSET = "model/rawi_ensemble.onnx";
    private static final String TAG = "ArabicDiacritizer";
    private static final String TANWEEN_SET = "ًٌٍ";
    private static final String VOCAB_ASSET = "model/vocab.json";
    private final Context context;
    private barq barqEngine = null;
    private OrtEnvironment ortEnv = null;
    private OrtSession ortSession = null;
    private final Object inferLock = new Object();
    private Map<String, Integer> charToIdx = new HashMap();
    private Map<Integer, String> idxToDiac = new HashMap();
    private boolean isLoaded = false;

    public String diacritizeWhole(String str) {
        return LongTextSafetyHelper.diacritizePreservingContext(this, str);
    }

    public ArabicDiacritizer(Context context) {
        this.context = context;
    }

    private void releaseBarqLocked() {
        barq barqVar = this.barqEngine;
        if (barqVar != null) {
            DiacritizerModelHelper.closeBarq(barqVar);
            this.barqEngine = null;
        }
    }

    private void releaseRawiLocked() {
        try {
            if (this.ortSession != null) {
                this.ortSession.close();
            }
            if (this.ortEnv != null) {
                this.ortEnv.close();
            }
        } catch (Exception e2) {
            Log.w(TAG, "Error releasing ONNX resources", e2);
        }
        this.ortSession = null;
        this.ortEnv = null;
        this.isLoaded = false;
    }

    public synchronized boolean isLoaded() {
        if (DiacritizerModelHelper.isBarqSelected(this.context)) {
            return DiacritizerModelHelper.isBarqOpen(this.barqEngine);
        }
        return this.isLoaded && this.ortSession != null;
    }

    public void warmup() {
        if (isLoaded()) {
            try {
                diacritizeWhole("بسم");
                Log.d(TAG, "Diacritizer warmup completed");
            } catch (Throwable th) {
                Log.w(TAG, "Diacritizer warmup ignored", th);
            }
        }
    }

    public synchronized boolean load() {
        boolean z2;
        if (DiacritizerModelHelper.isBarqSelected(this.context)) {
            releaseRawiLocked();
            if (DiacritizerModelHelper.isBarqOpen(this.barqEngine)) {
                return true;
            }
            barq barqVarLoadBarq = DiacritizerModelHelper.loadBarq(this.context);
            this.barqEngine = barqVarLoadBarq;
            return DiacritizerModelHelper.isBarqOpen(barqVarLoadBarq);
        }
        releaseBarqLocked();
        if (this.isLoaded && this.ortSession != null) {
            return true;
        }
        try {
            if (this.charToIdx.isEmpty() || this.idxToDiac.isEmpty()) {
                JSONObject jSONObjectLoadVocab = loadVocab();
                if (jSONObjectLoadVocab == null) {
                    Log.e(TAG, "Failed to load vocab.json");
                    return false;
                }
                JSONObject jSONObject = jSONObjectLoadVocab.getJSONObject("char_to_idx");
                Iterator<String> itKeys = jSONObject.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    this.charToIdx.put(next, Integer.valueOf(jSONObject.getInt(next)));
                }
                JSONObject jSONObject2 = jSONObjectLoadVocab.getJSONObject("diac_to_idx");
                Iterator<String> itKeys2 = jSONObject2.keys();
                while (itKeys2.hasNext()) {
                    String next2 = itKeys2.next();
                    this.idxToDiac.put(Integer.valueOf(jSONObject2.getInt(next2)), next2);
                }
            }
            int i2 = 2;
            int iMax = Math.max(2, Runtime.getRuntime().availableProcessors());
            if (iMax <= 2) {
                i2 = 1;
            } else if (iMax > 4) {
                i2 = 3;
            }
            this.ortEnv = OrtEnvironment.getEnvironment();
            OrtSession.SessionOptions sessionOptions = new OrtSession.SessionOptions();
            sessionOptions.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.EXTENDED_OPT);
            sessionOptions.setExecutionMode(OrtSession.SessionOptions.ExecutionMode.SEQUENTIAL);
            sessionOptions.setInterOpNumThreads(1);
            try {
                sessionOptions.addConfigEntry("session.intra_op.allow_spinning", "0");
            } catch (Throwable th) {
            }
            try {
                sessionOptions.setIntraOpNumThreads(1);
                sessionOptions.addXnnpack(Collections.singletonMap("intra_op_num_threads", String.valueOf(i2)));
                z2 = true;
            } catch (Throwable th2) {
                try {
                    sessionOptions.setIntraOpNumThreads(i2);
                } catch (Throwable th3) {
                }
                z2 = false;
            }
            File file = new File(new File(this.context.getFilesDir(), "model"), "rawi_ensemble.onnx");
            File file2 = new File(this.context.getCacheDir(), "rawi_ensemble.onnx");
            if (!file.exists() || file.length() < MIN_RAWI_BYTES || file.length() > MAX_RAWI_BYTES) {
                if (file2.exists() && file2.length() >= MIN_RAWI_BYTES && file2.length() <= MAX_RAWI_BYTES) {
                    file = file2;
                } else {
                    Log.i(TAG, "Extracting ONNX model from assets...");
                    copyAssetToFile(MODEL_ASSET, file);
                }
            }
            this.ortSession = this.ortEnv.createSession(file.getAbsolutePath(), sessionOptions);
            this.isLoaded = true;
            Log.i(TAG, "Rawi Diacritizer loaded (xnn=" + z2 + ", threads=" + i2 + ", cores=" + iMax + ")");
            return true;
        } catch (Exception e2) {
            Log.e(TAG, "Error loading Rawi diacritizer", e2);
            this.isLoaded = false;
            return false;
        }
    }

    private String diacritizeWithBarq(String str) {
        barq barqVar = this.barqEngine;
        if (!DiacritizerModelHelper.isBarqOpen(barqVar)) {
            load();
            barqVar = this.barqEngine;
        }
        String strDiacritizeBarq = DiacritizerModelHelper.diacritizeBarq(barqVar, str);
        return (strDiacritizeBarq == null && load()) ? DiacritizerModelHelper.diacritizeBarq(this.barqEngine, str) : strDiacritizeBarq;
    }

    public String diacritize(String str) {
        return diacritizeWhole(str);
    }

    public String diacritizeSingleWindow(String str) {
        OnnxTensor onnxTensorCreateTensor;
        OrtSession.Result resultRun;
        String str2;
        if ((!isLoaded() && !load()) || str == null || str.trim().isEmpty()) {
            return str;
        }
        String strMakeCacheKey = DiacritizerModelHelper.makeCacheKey(this.context, str);
        synchronized (DIACRITICS_CACHE) {
            String str3 = DIACRITICS_CACHE.get(strMakeCacheKey);
            if (str3 != null) {
                return str3;
            }
            if (DiacritizerModelHelper.isBarqSelected(this.context)) {
                String strDiacritizeWithBarq = diacritizeWithBarq(str);
                if (strDiacritizeWithBarq == null) {
                    return str;
                }
                synchronized (DIACRITICS_CACHE) {
                    DIACRITICS_CACHE.put(strMakeCacheKey, strDiacritizeWithBarq);
                }
                return strDiacritizeWithBarq;
            }
            StringBuilder sb = new StringBuilder(str.length());
            for (int i2 = 0; i2 < str.length(); i2++) {
                char cCharAt = str.charAt(i2);
                if (!isArabicDiacriticMark(cCharAt)) {
                    sb.append(cCharAt);
                }
            }
            String string = sb.toString();
            if (string.isEmpty()) {
                return str;
            }
            long[] jArr = new long[string.length()];
            int iUnkForVocab = unkForVocab();
            for (int i3 = 0; i3 < string.length(); i3++) {
                jArr[i3] = this.charToIdx.getOrDefault(String.valueOf(mapCharForVocab(string.charAt(i3))), Integer.valueOf(iUnkForVocab)).intValue();
            }
            long[][] jArr2 = {jArr};
            try {
                synchronized (this.inferLock) {
                    onnxTensorCreateTensor = OnnxTensor.createTensor(this.ortEnv, jArr2);
                    resultRun = this.ortSession.run(Collections.singletonMap("input", onnxTensorCreateTensor));
                }
                long[] jArrExtractIds = extractIds(resultRun.get(0).getValue());
                onnxTensorCreateTensor.close();
                resultRun.close();
                if (jArrExtractIds == null) {
                    return str;
                }
                StringBuilder sb2 = new StringBuilder();
                for (int i4 = 0; i4 < string.length(); i4++) {
                    char cCharAt2 = string.charAt(i4);
                    sb2.append(cCharAt2);
                    if (i4 < jArrExtractIds.length && Character.isLetter(cCharAt2) && (str2 = this.idxToDiac.get(Integer.valueOf((int) jArrExtractIds[i4]))) != null && !str2.isEmpty()) {
                        sb2.append(str2);
                    }
                }
                String string2 = sb2.toString();
                synchronized (DIACRITICS_CACHE) {
                    DIACRITICS_CACHE.put(strMakeCacheKey, string2);
                }
                return string2;
            } catch (Exception e2) {
                Log.e(TAG, "Error during whole-string diacritization", e2);
                return str;
            }
        }
    }

    private static boolean isArabicDiacriticMark(char c2) {
        return (c2 >= 1611 && c2 <= 1618) || c2 == 1619 || c2 == 1620 || c2 == 1621 || c2 == 1648 || c2 == 1600;
    }

    private int unkForVocab() {
        return this.charToIdx.getOrDefault("<UNK>", 1).intValue();
    }

    private static long[] extractIds(Object obj) {
        int i2 = 0;
        if (obj instanceof long[][]) {
            return ((long[][]) obj)[0];
        }
        if (obj instanceof long[]) {
            return (long[]) obj;
        }
        if (obj instanceof int[][]) {
            int[] iArr = ((int[][]) obj)[0];
            long[] jArr = new long[iArr.length];
            while (i2 < iArr.length) {
                jArr[i2] = iArr[i2];
                i2++;
            }
            return jArr;
        }
        if (obj instanceof int[]) {
            int[] iArr2 = (int[]) obj;
            long[] jArr2 = new long[iArr2.length];
            while (i2 < iArr2.length) {
                jArr2[i2] = iArr2[i2];
                i2++;
            }
            return jArr2;
        }
        return null;
    }

    private char mapCharForVocab(char c2) {
        if (c2 == 1571 || c2 == 1573 || c2 == 1570 || c2 == 1649) {
            return (char) 1575;
        }
        if (c2 == 1572) {
            return (char) 1608;
        }
        if (c2 == 1574) {
            return (char) 1610;
        }
        return c2;
    }

    private JSONObject loadVocab() {
        try {
            InputStream inputStreamOpen = this.context.getAssets().open(VOCAB_ASSET);
            try {
                int iAvailable = inputStreamOpen.available();
                byte[] bArr = new byte[iAvailable];
                int i2 = 0;
                while (i2 < iAvailable) {
                    int i3 = inputStreamOpen.read(bArr, i2, iAvailable - i2);
                    if (i3 == -1) {
                        break;
                    }
                    i2 += i3;
                }
                JSONObject jSONObject = new JSONObject(new String(bArr, StandardCharsets.UTF_8));
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                return jSONObject;
            } catch (Throwable th) {
                if (inputStreamOpen != null) {
                    try {
                        inputStreamOpen.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Exception e2) {
            Log.e(TAG, "Error reading vocab.json from assets", e2);
            return null;
        }
    }

    private void copyAssetToFile(String str, File file) throws IOException {
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        File file2 = new File(file.getAbsolutePath() + ".tmp");
        BufferedInputStream bufferedInputStream = new BufferedInputStream(this.context.getAssets().open(str), 65536);
        try {
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file2), 65536);
            try {
                byte[] bArr = new byte[65536];
                while (true) {
                    int i2 = bufferedInputStream.read(bArr);
                    if (i2 == -1) {
                        break;
                    } else {
                        bufferedOutputStream.write(bArr, 0, i2);
                    }
                    try {
                        bufferedInputStream.close();
                    } catch (Throwable th) {
                        th.addSuppressed(th);
                    }
                    throw th;
                }
                bufferedOutputStream.flush();
                bufferedOutputStream.close();
                bufferedInputStream.close();
                if (file.exists()) {
                    file.delete();
                }
                if (!file2.renameTo(file)) {
                    file2.delete();
                }
            } catch (Throwable th2) {
                try {
                    bufferedOutputStream.close();
                } catch (Throwable th3) {
                    th2.addSuppressed(th3);
                }
                throw th2;
            }
        } catch (Throwable th4) {
            bufferedInputStream.close();
            throw th4;
        }
    }

    public static class CharWithDiac {
        char baseChar;
        String diacritics;

        public CharWithDiac(char c2, String str) {
            this.baseChar = c2;
            this.diacritics = str;
        }
    }

    private static List<CharWithDiac> parseCharsWithDiac(String str) {
        ArrayList arrayList = new ArrayList();
        int length = str.length();
        int i2 = 0;
        while (i2 < length) {
            char cCharAt = str.charAt(i2);
            i2++;
            StringBuilder sb = new StringBuilder();
            while (i2 < length && isDiacriticChar(str.charAt(i2))) {
                sb.append(str.charAt(i2));
                i2++;
            }
            arrayList.add(new CharWithDiac(cCharAt, sb.toString()));
        }
        return arrayList;
    }

    private static boolean isDiacriticChar(char c2) {
        return (c2 >= 1611 && c2 <= 1618) || c2 == 1619 || c2 == 1648;
    }

    private static boolean isTanween(char c2) {
        return TANWEEN_SET.indexOf(c2) != -1;
    }

    private static boolean isAlifChar(char c2) {
        return c2 == 1575 || c2 == 1609;
    }

    private static boolean anyTanween(String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (isTanween(str.charAt(i2))) {
                return true;
            }
        }
        return false;
    }

    private static String dropTanween(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (!isTanween(str.charAt(i2))) {
                sb.append(str.charAt(i2));
            }
        }
        return sb.toString();
    }

    private static String keepTanween(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (isTanween(str.charAt(i2))) {
                sb.append(str.charAt(i2));
            }
        }
        return sb.toString();
    }

    private static String dropShortVowels(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt != 1614 && cCharAt != 1615 && cCharAt != 1616) {
                sb.append(cCharAt);
            }
        }
        return sb.toString();
    }

    private static void dedupeTanweenAlif(List<CharWithDiac> list) {
        int size = list.size();
        int i2 = 0;
        while (true) {
            int i3 = size - 1;
            if (i2 < i3) {
                CharWithDiac charWithDiac = list.get(i2);
                i2++;
                CharWithDiac charWithDiac2 = list.get(i2);
                if (i2 == i3 && isAlifChar(charWithDiac2.baseChar)) {
                    boolean zAnyTanween = anyTanween(charWithDiac.diacritics);
                    boolean zAnyTanween2 = anyTanween(charWithDiac2.diacritics);
                    if (zAnyTanween && zAnyTanween2) {
                        charWithDiac.diacritics = dropTanween(charWithDiac.diacritics);
                    } else if (zAnyTanween && !zAnyTanween2) {
                        String strKeepTanween = keepTanween(charWithDiac.diacritics);
                        charWithDiac.diacritics = dropTanween(charWithDiac.diacritics);
                        charWithDiac2.diacritics = dropShortVowels(charWithDiac2.diacritics) + strKeepTanween;
                    }
                }
            } else {
                return;
            }
        }
    }

    public static String mergeUserDiacritics(String str, String str2) {
        if (str == null || str2 == null || str.isEmpty() || str2.isEmpty()) {
            return str2;
        }
        List<CharWithDiac> charsWithDiac = parseCharsWithDiac(str);
        List<CharWithDiac> charsWithDiac2 = parseCharsWithDiac(str2);
        int i2 = 0;
        if (charsWithDiac.size() != charsWithDiac2.size()) {
            String[] strArrSplit = str.split(" ", -1);
            String[] strArrSplit2 = str2.split(" ", -1);
            if (strArrSplit.length > 1 && strArrSplit.length == strArrSplit2.length) {
                StringBuilder sb = new StringBuilder();
                while (i2 < strArrSplit.length) {
                    if (i2 > 0) {
                        sb.append(" ");
                    }
                    sb.append(mergeUserDiacritics(strArrSplit[i2], strArrSplit2[i2]));
                    i2++;
                }
                return sb.toString();
            }
            return str2;
        }
        ArrayList<CharWithDiac> arrayList = new ArrayList();
        while (i2 < charsWithDiac.size()) {
            CharWithDiac charWithDiac = charsWithDiac.get(i2);
            arrayList.add(new CharWithDiac(charWithDiac.baseChar, ArabicTextNormalizer.sanitizeCharVowels(charWithDiac.baseChar, !charWithDiac.diacritics.isEmpty() ? charWithDiac.diacritics : charsWithDiac2.get(i2).diacritics)));
            i2++;
        }
        dedupeTanweenAlif(arrayList);
        StringBuilder sb2 = new StringBuilder();
        for (CharWithDiac charWithDiac2 : arrayList) {
            sb2.append(charWithDiac2.baseChar);
            if (!charWithDiac2.diacritics.isEmpty()) {
                sb2.append(charWithDiac2.diacritics);
            }
        }
        return Normalizer.normalize(sb2.toString(), Normalizer.Form.NFC);
    }

    public synchronized void release() {
        releaseBarqLocked();
        releaseRawiLocked();
    }
}
