package org.pbt.fasih;

import android.content.Context;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import o1.AbstractC0356d;
import o1.C0362j;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceAccent {
    private final LanguagePack lang;
    private final AccentTag tag;

    public VoiceAccent(LanguagePack languagePack, AccentTag accentTag) {
        this.lang = languagePack;
        this.tag = accentTag;
    }

    private static /* synthetic */ boolean lambda$isInstalled$1(Context context, VoicePack voicePack) {
        return voicePack.isInstalled(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$iterVoices$0(VoicePack voicePack) {
        return this.tag.equals(voicePack.getAccentTag());
    }

    public Locale createLocale() {
        return this.tag.createLocale();
    }

    public String getDisplayName() {
        return this.tag.getDisplayName();
    }

    public LanguagePack getLanguage() {
        return this.lang;
    }

    public AccentTag getTag() {
        return this.tag;
    }

    public List<VoicePack> getVoices() {
        return iterVoices().c();
    }

    /* JADX WARN: Code duplicated, block: B:11:0x0028 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:13:0x002a A[RETURN] */
    public boolean isInstalled(Context context) {
        Iterator it = iterVoices().b().iterator();
        int i2 = 0;
        while (it.hasNext()) {
            if (lambda$isInstalled$1(context, (VoicePack) it.next())) {
                if (i2 != -1) {
                    return true;
                }
                return false;
            }
            i2++;
        }
        i2 = -1;
        if (i2 != -1) {
            return true;
        }
        return false;
    }

    public AbstractC0356d iterVoices() {
        AbstractC0356d abstractC0356dIterVoices = this.lang.iterVoices();
        h hVar = new h(this);
        Iterable iterableB = abstractC0356dIterVoices.b();
        iterableB.getClass();
        return AbstractC0356d.a(new C0362j(iterableB, hVar, 0));
    }

    public String toString() {
        return getDisplayName();
    }
}
