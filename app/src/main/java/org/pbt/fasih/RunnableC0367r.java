package org.pbt.fasih;

/* JADX INFO: renamed from: org.pbt.fasih.r, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class RunnableC0367r implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5413a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ RHVoiceService f5414b;

    public /* synthetic */ RunnableC0367r(RHVoiceService rHVoiceService, int i2) {
        this.f5413a = i2;
        this.f5414b = rHVoiceService;
    }

    @Override // java.lang.Runnable
    public final void run() {
        int i2 = this.f5413a;
        if (i2 == 3) {
            this.f5414b.reloadEngineAfterRepair();
        }
        switch (i2) {
            case 0:
                this.f5414b.lambda$triggerModelPreload$2();
                break;
            case 1:
                this.f5414b.lambda$new$0();
                break;
            default:
                this.f5414b.lambda$new$1();
                break;
        }
    }
}
