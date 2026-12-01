package org.pbt.fasih;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class m implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ DictionaryActivity.EntryAdapter.VH f5403a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ DictionaryActivity.OnItemLongClickListener f5404b;

    public /* synthetic */ m(DictionaryActivity.EntryAdapter.VH vh, DictionaryActivity.OnItemLongClickListener onItemLongClickListener) {
        this.f5403a = vh;
        this.f5404b = onItemLongClickListener;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        this.f5403a.lambda$new$1(this.f5404b, view);
    }
}
