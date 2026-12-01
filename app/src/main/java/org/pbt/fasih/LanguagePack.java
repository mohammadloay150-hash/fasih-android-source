package org.pbt.fasih;

import N.C0018h;
import android.content.Context;
import j$.util.Objects;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedSet;
import o1.AbstractC0356d;
import o1.AbstractC0361i;
import o1.L;
import o1.M;
import p031m.C0298a;

/* JADX INFO: loaded from: classes.dex */
public final class LanguagePack extends DataPack {
    private final LanguageResource res;

    public LanguagePack(LanguageResource languageResource) {
        this.res = languageResource;
    }

    private static /* synthetic */ boolean lambda$getAccent$3(String str, String str2, AccentTag accentTag) {
        return accentTag.country3.equals(str) && accentTag.variant.equals(str2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ VoiceAccent lambda$getAccent$4(AccentTag accentTag) {
        return new VoiceAccent(this, accentTag);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ VoiceAccent lambda$getAccents$2(AccentTag accentTag) {
        return new VoiceAccent(this, accentTag);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ VoicePack lambda$iterVoices$0(VoiceResource voiceResource) {
        return new VoicePack(this, voiceResource);
    }

    public VoicePack findVoice(String str) {
        VoiceResource voiceResource = this.res.voiceIndexByName.get(str);
        if (voiceResource == null) {
            return null;
        }
        return new VoicePack(this, voiceResource);
    }

    public VoicePack findVoiceById(String str) {
        VoiceResource voiceResource = this.res.voiceIndexById.get(str);
        if (voiceResource == null) {
            return null;
        }
        return new VoicePack(this, voiceResource);
    }

    public VoiceAccent getAccent(String str, String str2) {
        n1.f hVar;
        Iterator it = AbstractC0356d.a(getAccentTags()).b().iterator();
        it.getClass();
        while (it.hasNext()) {
            Object next = it.next();
            if (lambda$getAccent$3(str, str2, (AccentTag) next)) {
                next.getClass();
                hVar = new n1.h(next);
                return (VoiceAccent) hVar.e(new d(this, 2)).d();
            }
        }
        hVar = n1.a.f5225a;
        return (VoiceAccent) hVar.e(new d(this, 2)).d();
    }

    public Set<AccentTag> getAccentTags() {
        Iterable iterableB = iterVoices().d(new C0018h(5)).b();
        int i2 = AbstractC0361i.f5326c;
        if (iterableB instanceof Collection) {
            Collection collection = (Collection) iterableB;
            if ((collection instanceof AbstractC0361i) && !(collection instanceof SortedSet)) {
                AbstractC0361i abstractC0361i = (AbstractC0361i) collection;
                if (!abstractC0361i.f()) {
                    return abstractC0361i;
                }
            }
            Object[] array = collection.toArray();
            return AbstractC0361i.h(array.length, array);
        }
        Iterator it = iterableB.iterator();
        if (!it.hasNext()) {
            return L.f5305j;
        }
        Object next = it.next();
        if (!it.hasNext()) {
            return new M(next);
        }
        C0298a c0298a = new C0298a();
        android.support.v4.media.session.b.d(4, "initialCapacity");
        c0298a.f4976c = new Object[4];
        c0298a.f4974a = 0;
        c0298a.c(next);
        while (it.hasNext()) {
            c0298a.c(it.next());
        }
        int i3 = c0298a.f4974a;
        if (i3 == 0) {
            return L.f5305j;
        }
        if (i3 == 1) {
            Object obj = ((Object[]) c0298a.f4976c)[0];
            Objects.requireNonNull(obj);
            return new M(obj);
        }
        AbstractC0361i abstractC0361iH = AbstractC0361i.h(i3, (Object[]) c0298a.f4976c);
        c0298a.f4974a = abstractC0361iH.size();
        c0298a.f4975b = true;
        return abstractC0361iH;
    }

    public List<VoiceAccent> getAccents() {
        return AbstractC0356d.a(getAccentTags()).d(new d(this, 1)).c();
    }

    @Override // org.pbt.fasih.DataPack
    public String getBaseFileName() {
        return D1.d.h("RHVoice-language-", getName());
    }

    public String getCode() {
        return this.res.lang3code;
    }

    @Override // org.pbt.fasih.DataPack
    public String getDisplayName() {
        return new Locale(this.res.lang2code).getDisplayName();
    }

    @Override // org.pbt.fasih.DataPack
    public boolean getEnabled(Context context) {
        if (this.res.lang3code.equals("eng")) {
            return true;
        }
        Iterator<VoicePack> it = getVoices().iterator();
        while (it.hasNext()) {
            if (it.next().getEnabled(context)) {
                return true;
            }
        }
        return false;
    }

    public String getOldCode() {
        return this.res.lang2code;
    }

    public List<String> getPaths(Context context) {
        String path;
        ArrayList arrayList = new ArrayList();
        String path2 = getPath(context);
        if (path2 != null) {
            for (VoicePack voicePack : getVoices()) {
                if (voicePack.getEnabled(context) && (path = voicePack.getPath(context)) != null) {
                    arrayList.add(path);
                }
            }
            if (!arrayList.isEmpty() || this.res.lang3code.equals("eng")) {
                arrayList.add(path2);
                return arrayList;
            }
        }
        return arrayList;
    }

    @Override // org.pbt.fasih.DataPack
    public String getTestMessage() {
        return this.res.testMessage;
    }

    @Override // org.pbt.fasih.DataPack
    public String getType() {
        return ImportConfigService.EXTRA_LANGUAGE;
    }

    public List<VoicePack> getVoices() {
        return iterVoices().c();
    }

    public boolean hasEnabledVoice(Context context) {
        Iterator it = iterVoices().iterator();
        while (it.hasNext()) {
            if (((VoicePack) it.next()).getEnabled(context)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasVoiceWithId(String str) {
        return this.res.voiceIndexById.containsKey(str);
    }

    public boolean hasVoiceWithName(String str) {
        return this.res.voiceIndexByName.containsKey(str);
    }

    public boolean hasVoices() {
        return !this.res.voices.isEmpty();
    }

    public AbstractC0356d iterVoices() {
        return AbstractC0356d.a(this.res.voices).d(new d(this, 3));
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyDownloadDone(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onLanguageDownloadDone(this);
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyDownloadStart(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onLanguageDownloadStart(this);
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyInstallation(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onLanguageInstallation(this);
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyRemoval(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onLanguageRemoval(this);
    }

    @Override // org.pbt.fasih.DataPack
    public LanguageResource getRes() {
        return this.res;
    }
}
