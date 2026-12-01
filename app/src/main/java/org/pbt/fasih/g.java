package org.pbt.fasih;

import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class g implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f5388a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ AppCompatActivity f5389b;

    public /* synthetic */ g(AppCompatActivity abstractActivityC0122m, int i2) {
        this.f5388a = i2;
        this.f5389b = abstractActivityC0122m;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        switch (this.f5388a) {
            case 0:
                ((DictionaryActivity) this.f5389b).lambda$onCreate$2(view);
                break;
            case 1:
                ((DictionaryActivity) this.f5389b).lambda$onCreate$3(view);
                break;
            default:
                ((MainActivity) this.f5389b).lambda$onCreate$0(view);
                break;
        }
    }
}
