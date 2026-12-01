package org.pbt.fasih;

import N.C0018h;
import android.content.Context;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import java.util.concurrent.locks.Lock;
import q1.A;
import q1.C;
import q1.D;
import q1.z;

/* JADX INFO: loaded from: classes.dex */
abstract class DataWorker extends Worker {
    protected static final String TAG = "RHVoice.DataWorker";
    private static final D locks;
    private final DataManager dm;

    static {
        int iAvailableProcessors = Runtime.getRuntime().availableProcessors() * 4;
        C0018h c0018h = new C0018h(12);
        locks = iAvailableProcessors < 1024 ? new C(iAvailableProcessors, c0018h) : new z(iAvailableProcessors, c0018h);
    }

    public DataWorker(Context context, WorkerParameters workerParameters) {
        super(context, workerParameters);
        this.dm = new DataManager();
    }

    private DataPack getTarget() {
        LanguagePack languageById;
        androidx.work.f inputData = getInputData();
        if (inputData != null) {
            Object obj = inputData.f2449a.get("language_id");
            String str = obj instanceof String ? (String) obj : null;
            if (str != null && (languageById = this.dm.getLanguageById(str)) != null) {
                Object obj2 = inputData.f2449a.get("voice_id");
                String str2 = obj2 instanceof String ? (String) obj2 : null;
                return str2 == null ? languageById : languageById.findVoiceById(str2);
            }
        }
        return null;
    }

    @Override // androidx.work.Worker
    public final androidx.work.l doWork() {
        PackageDirectory packageDirectory = Repository.get().getPackageDirectory();
        if (packageDirectory == null) {
            return new androidx.work.j();
        }
        this.dm.setPackageDirectory(packageDirectory);
        DataPack target = getTarget();
        if (target == null) {
            return new androidx.work.i();
        }
        String str = target.getType() + "." + target.getId();
        A a2 = (A) locks;
        a2.getClass();
        int iHashCode = str.hashCode();
        int i2 = iHashCode ^ ((iHashCode >>> 20) ^ (iHashCode >>> 12));
        Lock lock = (Lock) a2.a(((i2 >>> 4) ^ ((i2 >>> 7) ^ i2)) & a2.f5451a);
        if (!lock.tryLock()) {
            return new androidx.work.j();
        }
        try {
            return doWork(target);
        } finally {
            lock.unlock();
        }
    }

    public abstract androidx.work.l doWork(DataPack dataPack);
}
