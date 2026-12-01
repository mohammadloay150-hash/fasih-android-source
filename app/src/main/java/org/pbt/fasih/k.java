package org.pbt.fasih;

import android.content.DialogInterface;
import com.google.android.material.textfield.TextInputEditText;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class k implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ DictionaryActivity f5398a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ TextInputEditText f5399b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ TextInputEditText f5400c;

    public /* synthetic */ k(DictionaryActivity dictionaryActivity, TextInputEditText textInputEditText, TextInputEditText textInputEditText2) {
        this.f5398a = dictionaryActivity;
        this.f5399b = textInputEditText;
        this.f5400c = textInputEditText2;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i2) {
        this.f5398a.lambda$showAddDialog$5(this.f5399b, this.f5400c, dialogInterface, i2);
    }
}
