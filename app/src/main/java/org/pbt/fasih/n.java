package org.pbt.fasih;

import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class n implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5405a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Context f5406b;

    public /* synthetic */ n(Context context, int i2) {
        this.f5405a = i2;
        this.f5406b = context;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f5405a) {
            case 0:
                DictionaryManager.loadEmoji(this.f5406b);
                break;
            default:
                ((MyApplication) this.f5406b).lambda$onCreate$0();
                break;
        }
    }
}
