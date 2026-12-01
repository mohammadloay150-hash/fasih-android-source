package org.pbt.fasih;

import android.content.Context;
import androidx.work.WorkerParameters;

/* JADX INFO: loaded from: classes.dex */
public class ConfirmNetworkDataWorker extends DataWorker {
    public ConfirmNetworkDataWorker(Context context, WorkerParameters workerParameters) {
        super(context, workerParameters);
    }

    @Override // org.pbt.fasih.DataWorker
    public androidx.work.l doWork(DataPack dataPack) {
        return dataPack.getSyncFlag(getApplicationContext()) == 2 ? new androidx.work.k(getInputData()) : new androidx.work.i();
    }
}
