package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class p implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5408a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ MainActivity f5409b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ String f5410c;

    public /* synthetic */ p(MainActivity mainActivity, String str, int i2) {
        this.f5408a = i2;
        this.f5409b = mainActivity;
        this.f5410c = str;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f5408a) {
            case 0:
                this.f5409b.lambda$speakText$2(this.f5410c);
                break;
            default:
                this.f5409b.lambda$speakText$3(this.f5410c);
                break;
        }
    }
}
