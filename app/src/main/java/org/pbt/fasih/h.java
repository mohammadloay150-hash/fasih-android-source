package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class h implements DictionaryActivity.OnItemLongClickListener, androidx.activity.result.b {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ Object f5390a;

    public /* synthetic */ h(Object obj) {
        this.f5390a = obj;
    }

    @Override // androidx.activity.result.b
    public void a(Object obj) {
        ((DictionaryActivity) this.f5390a).lambda$new$0((androidx.activity.result.a) obj);
    }

    @Override // org.pbt.fasih.DictionaryActivity.OnItemLongClickListener
    public void onItemLongClick(int i2) {
        ((DictionaryActivity) this.f5390a).showEntryOptionsDialog(i2);
    }
}
