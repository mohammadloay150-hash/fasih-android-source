package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class u implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5418a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Repository f5419b;

    public /* synthetic */ u(Repository repository, int i2) {
        this.f5418a = i2;
        this.f5419b = repository;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f5418a) {
            case 0:
                this.f5419b.initCerts();
                break;
            default:
                this.f5419b.scheduleUpdates();
                break;
        }
    }
}
