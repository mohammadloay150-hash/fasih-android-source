package org.pbt.fasih;

import android.content.Context;
import androidx.work.WorkerParameters;

/* JADX INFO: loaded from: classes.dex */
public class NetworkDataSyncWorker extends DataSyncWorker {
    public NetworkDataSyncWorker(Context context, WorkerParameters workerParameters) {
        super(context, workerParameters);
    }

    @Override // org.pbt.fasih.DataSyncWorker, org.pbt.fasih.DataWorker
    public androidx.work.l doWork(DataPack dataPack) {
        return doSync(dataPack) ? new androidx.work.k(androidx.work.f.f2448c) : new androidx.work.j();
    }

    @Override // org.pbt.fasih.DataSyncWorker, org.pbt.fasih.IDataSyncCallback
    public boolean isConnected() {
        return true;
    }
}
