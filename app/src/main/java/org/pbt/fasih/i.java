package org.pbt.fasih;

import android.content.DialogInterface;
import com.google.android.material.textfield.TextInputEditText;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class i implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ DictionaryActivity f5391a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ TextInputEditText f5392b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ TextInputEditText f5393c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ int f5394d;

    public /* synthetic */ i(DictionaryActivity dictionaryActivity, TextInputEditText textInputEditText, TextInputEditText textInputEditText2, int i2) {
        this.f5391a = dictionaryActivity;
        this.f5392b = textInputEditText;
        this.f5393c = textInputEditText2;
        this.f5394d = i2;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i2) {
        this.f5391a.lambda$showEditDialog$6(this.f5392b, this.f5393c, this.f5394d, dialogInterface, i2);
    }
}
