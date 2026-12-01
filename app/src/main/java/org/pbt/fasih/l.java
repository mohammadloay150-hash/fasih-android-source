package org.pbt.fasih;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class l implements View.OnLongClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ DictionaryActivity.EntryAdapter.VH f5401a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ DictionaryActivity.OnItemLongClickListener f5402b;

    public /* synthetic */ l(DictionaryActivity.EntryAdapter.VH vh, DictionaryActivity.OnItemLongClickListener onItemLongClickListener) {
        this.f5401a = vh;
        this.f5402b = onItemLongClickListener;
    }

    @Override // android.view.View.OnLongClickListener
    public final boolean onLongClick(View view) {
        return this.f5401a.lambda$new$0(this.f5402b, view);
    }
}
