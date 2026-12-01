package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class q implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5411a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ MainActivity.AnonymousClass1 f5412b;

    public /* synthetic */ q(MainActivity.AnonymousClass1 anonymousClass1, int i2) {
        this.f5411a = i2;
        this.f5412b = anonymousClass1;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f5411a) {
            case 0:
                this.f5412b.lambda$onStart$0();
                break;
            case 1:
                this.f5412b.lambda$onError$2();
                break;
            default:
                this.f5412b.lambda$onDone$1();
                break;
        }
    }
}
