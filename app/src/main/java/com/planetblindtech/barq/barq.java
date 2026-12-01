package com.planetblindtech.barq;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.pbt.fasih.DiacritizerModelHelper;

/* JADX INFO: loaded from: classes.dex */
public final class barq implements Closeable, AutoCloseable {
    private static final String DEFAULT_ASSET_NAME = "barq.tash";
    private static final int IO_BUFFER_BYTES = 65536;
    private static final String MODEL_CACHE_DIR = "barq_models";
    public static final int V7W_CORE_BG_C = 106;
    public static final int V7W_CORE_BG_L = 104;
    public static final int V7W_CORE_BG_R = 105;
    public static final int V7W_CTR3 = 102;
    public static final int V7W_IRAB2 = 109;
    public static final int V7W_NGRAM_LEFT = 100;
    public static final int V7W_P2_IRAB1_SCALE = 110;
    public static final int V7W_P2_SYN_SCALE = 111;
    public static final int V7W_RBG = 101;
    public static final int V7W_SKIP1 = 103;
    public static final int V7W_TRANS3 = 107;
    public static final int V7W_VALENCY = 108;
    public static final int V8W_EXP_REFUND = 205;
    public static final int V8W_LEX_END_DAMP = 206;
    public static final int V8W_NEURAL_CRF = 201;
    public static final int V8W_NEURAL_END = 200;
    public static final int V8W_NEURAL_FAM = 202;
    public static final int V8W_NEURAL_PRON = 204;
    public static final int V8W_NEURAL_TAN = 203;
    public static final int V8W_SYN_KEEP = 207;
    public static final int W_BIGRAM = 1;
    public static final int W_CONSTRAINT = 11;
    public static final int W_EXPAND_PEN = 10;
    public static final int W_IRAB_TREE = 4;
    public static final int W_LEX = 0;
    public static final int W_MORPH_TREE = 12;
    public static final int W_OOV_TREE = 3;
    public static final int W_PROCLITIC_PEN = 7;
    public static final int W_RELAXED_PEN = 9;
    public static final int W_RULE = 5;
    public static final int W_SUFFIX_PEN = 8;
    public static final int W_TRANS = 2;
    public static final int W_UNARY_RULE = 6;
    private volatile long handle;
    private final ReentrantReadWriteLock lock;

    private static native long nativeCreate(String str);

    private static native void nativeDestroy(long j2);

    private static native String nativeDiacritize(long j2, String str);

    private static native String[] nativeDiacritizeBatch(long j2, String[] strArr);

    private static native int nativeGetWeight(long j2, int i2);

    private static native boolean nativeHasNeuralIrab(long j2);

    private static native void nativeSetRestoreSpelling(long j2, boolean z2);

    private static native boolean nativeSetWeight(long j2, int i2, int i3);

    private static native int nativeVocabSize(long j2);

    static {
        System.loadLibrary(DiacritizerModelHelper.MODEL_BARQ);
    }

    public barq(String str) {
        this.lock = new ReentrantReadWriteLock();
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException("modelPath must not be null or empty");
        }
        long jNativeCreate = nativeCreate(str);
        if (jNativeCreate == 0) {
            throw new IllegalStateException("Failed to load BARQ model: " + str);
        }
        this.handle = jNativeCreate;
    }

    public barq(File file) {
        this(requireFilePath(file));
    }

    private static String requireFilePath(File file) {
        if (file == null) {
            throw new IllegalArgumentException("modelFile must not be null");
        }
        return file.getAbsolutePath();
    }

    public static barq open(String str) {
        return new barq(str);
    }

    public static barq fromAssets(Context context) throws IOException {
        return fromAssets(context, DEFAULT_ASSET_NAME);
    }

    /* JADX WARN: Code duplicated, block: B:70:0x0128 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static barq fromAssets(Context context, String str) throws IOException {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null");
        }
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException("assetName must not be null or empty");
        }
        File file = new File(context.getFilesDir(), MODEL_CACHE_DIR);
        if (!file.exists() && !file.mkdirs() && !file.isDirectory()) {
            throw new IOException("Unable to create model cache directory: " + file);
        }
        String name = new File(str).getName();
        File file2 = new File(file, name);
        File file3 = new File(file, name + ".size");
        AssetManager assets = context.getAssets();
        if (isCacheValid(file2, file3, probeAssetLength(assets, str))) {
            return new barq(file2);
        }
        File file4 = new File(file, name + ".tmp");
        byte[] bArr = new byte[IO_BUFFER_BYTES];
        try {
            InputStream inputStreamOpen = assets.open(str);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file4, false);
                long j2 = 0;
                while (true) {
                    try {
                        int i2 = inputStreamOpen.read(bArr);
                        if (i2 == -1) {
                            break;
                        }
                        if (i2 > 0) {
                            fileOutputStream.write(bArr, 0, i2);
                            j2 += (long) i2;
                        }
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                    if (inputStreamOpen != null) {
                        try {
                            inputStreamOpen.close();
                        } catch (Throwable th3) {
                            th.addSuppressed(th3);
                        }
                    }
                    throw th;
                }
                fileOutputStream.getFD().sync();
                fileOutputStream.close();
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                if (file2.exists() && !file2.delete()) {
                    file4.delete();
                    throw new IOException("Unable to replace cached model file: " + file2);
                }
                if (!file4.renameTo(file2)) {
                    file4.delete();
                    throw new IOException("Unable to move temporary model file into place: " + file2);
                }
                writeSizeMarker(file3, j2);
                return new barq(file2);
            } catch (Throwable th4) {
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                throw th4;
            }
        } catch (IOException e2) {
            file4.delete();
            throw e2;
        }
    }

    private static long probeAssetLength(AssetManager assetManager, String str) {
        try {
            AssetFileDescriptor assetFileDescriptorOpenFd = assetManager.openFd(str);
            try {
                long length = assetFileDescriptorOpenFd.getLength();
                if (assetFileDescriptorOpenFd != null) {
                    assetFileDescriptorOpenFd.close();
                }
                return length;
            } catch (Throwable th) {
                if (assetFileDescriptorOpenFd != null) {
                    try {
                        assetFileDescriptorOpenFd.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException e2) {
            return -1L;
        }
    }

    private static boolean isCacheValid(File file, File file2, long j2) {
        if (!file.isFile() || file.length() <= 0) {
            return false;
        }
        if (j2 > 0) {
            return file.length() == j2;
        }
        if (!file2.isFile()) {
            return false;
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file2);
            try {
                byte[] bArr = new byte[64];
                int i2 = fileInputStream.read(bArr);
                if (i2 > 0) {
                    long j3 = Long.parseLong(new String(bArr, 0, i2, StandardCharsets.UTF_8).trim());
                    boolean z2 = j3 > 0 && file.length() == j3;
                    fileInputStream.close();
                    return z2;
                }
                fileInputStream.close();
                return false;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException | NumberFormatException e2) {
            return false;
        }
        return false;
    }

    private static void writeSizeMarker(File file, long j2) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file, false);
            try {
                fileOutputStream.write(Long.toString(j2).getBytes(StandardCharsets.UTF_8));
                fileOutputStream.getFD().sync();
                fileOutputStream.close();
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e2) {
        }
    }

    private long ensureOpen() {
        long j2 = this.handle;
        if (j2 == 0) {
            throw new IllegalStateException("BARQ engine has been closed");
        }
        return j2;
    }

    public boolean isOpen() {
        return this.handle != 0;
    }

    public String diacritize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        this.lock.readLock().lock();
        try {
            return nativeDiacritize(ensureOpen(), str);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    public String[] diacritizeBatch(String[] strArr) {
        if (strArr == null) {
            return null;
        }
        if (strArr.length == 0) {
            return new String[0];
        }
        this.lock.readLock().lock();
        try {
            return nativeDiacritizeBatch(ensureOpen(), strArr);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    public List<String> diacritizeLines(List<String> list) {
        if (list == null) {
            return null;
        }
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        String[] strArrDiacritizeBatch = diacritizeBatch((String[]) list.toArray(new String[0]));
        ArrayList arrayList = new ArrayList(strArrDiacritizeBatch.length);
        Collections.addAll(arrayList, strArrDiacritizeBatch);
        return arrayList;
    }

    public static String stripDiacritics(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        int length = str.length();
        StringBuilder sb = new StringBuilder(length);
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if ((cCharAt < 1611 || cCharAt > 1618) && cCharAt != 1648 && cCharAt != 1600) {
                sb.append(cCharAt);
            }
        }
        return sb.toString();
    }

    public int getVocabSize() {
        this.lock.readLock().lock();
        try {
            return nativeVocabSize(ensureOpen());
        } finally {
            this.lock.readLock().unlock();
        }
    }

    public boolean hasNeuralIrab() {
        this.lock.readLock().lock();
        try {
            return nativeHasNeuralIrab(ensureOpen());
        } finally {
            this.lock.readLock().unlock();
        }
    }

    public int getWeight(int i2) {
        this.lock.readLock().lock();
        try {
            return nativeGetWeight(ensureOpen(), i2);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    public boolean setWeight(int i2, int i3) {
        this.lock.writeLock().lock();
        try {
            return nativeSetWeight(ensureOpen(), i2, i3);
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public void setRestoreSpelling(boolean z2) {
        this.lock.writeLock().lock();
        try {
            nativeSetRestoreSpelling(ensureOpen(), z2);
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        this.lock.writeLock().lock();
        try {
            long j2 = this.handle;
            if (j2 != 0) {
                this.handle = 0L;
                nativeDestroy(j2);
            }
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    protected void finalize() throws Throwable {
        try {
            close();
        } finally {
            super.finalize();
        }
    }
}
