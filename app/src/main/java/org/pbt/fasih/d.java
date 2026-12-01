package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class d implements n1.d {

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final /* synthetic */ int f5386f;
    public final /* synthetic */ LanguagePack g;

    public /* synthetic */ d(LanguagePack languagePack, int i2) {
        this.f5386f = i2;
        this.g = languagePack;
    }

    @Override // n1.d
    public final Object apply(Object obj) {
        switch (this.f5386f) {
            case 0:
                return this.g.findVoiceById((String) obj);
            case 1:
                return this.g.lambda$getAccents$2((AccentTag) obj);
            case 2:
                return this.g.lambda$getAccent$4((AccentTag) obj);
            default:
                return this.g.lambda$iterVoices$0((VoiceResource) obj);
        }
    }
}
