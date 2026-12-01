package org.pbt.fasih;

import N.C0018h;
import android.content.Context;
import androidx.work.WorkerParameters;

/* JADX INFO: loaded from: classes.dex */
public final class PackageDirectoryWorker extends androidx.work.m {
    private static final String TAG = "RHVoicePackageDirectoryWorker";

    public PackageDirectoryWorker(Context context, WorkerParameters workerParameters) {
        super(context, workerParameters);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static androidx.work.l lambda$startWork$0(Boolean bool) {
        return bool.booleanValue() ? new androidx.work.k(androidx.work.f.f2448c) : new androidx.work.j();
    }

    @Override // androidx.work.m
    public q1.t startWork() {
        if (Repository.get().getPackageDirectoryLiveData().f1903c <= 0) {
            return new q1.r(new androidx.work.k(androidx.work.f.f2448c));
        }
        q1.t tVarRefresh = Repository.get().refresh();
        C0018h c0018h = new C0018h(11);
        q1.p pVar = q1.p.f5494a;
        q1.o oVar = new q1.o();
        tVarRefresh.getClass();
        oVar.f5492h = tVarRefresh;
        oVar.f5493i = c0018h;
        tVarRefresh.c(oVar, pVar);
        return oVar;
    }
}
