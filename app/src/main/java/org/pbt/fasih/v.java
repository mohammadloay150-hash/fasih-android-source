package org.pbt.fasih;

import java.util.concurrent.Callable;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class v implements Callable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5420a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Repository f5421b;

    public /* synthetic */ v(Repository repository, int i2) {
        this.f5420a = i2;
        this.f5421b = repository;
    }

    @Override // java.util.concurrent.Callable
    public final Object call() {
        switch (this.f5420a) {
            case 0:
                return Boolean.valueOf(this.f5421b.updateFromServer());
            default:
                return Boolean.valueOf(this.f5421b.doCheck());
        }
    }
}
