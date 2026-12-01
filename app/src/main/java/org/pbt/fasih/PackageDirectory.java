package org.pbt.fasih;

import N.C0018h;
import j$.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import o1.AbstractC0359g;
import o1.C0355c;
import o1.F;
import o1.K;

/* JADX INFO: loaded from: classes.dex */
public final class PackageDirectory {
    public Map<String, Map<String, String>> defaultVoices;
    public transient Map<String, LanguageResource> languageIndexByCode;
    public transient Map<String, LanguageResource> languageIndexById;
    public transient Map<String, LanguageResource> languageIndexByName;
    public List<LanguageResource> languages;
    public transient Instant nextUpdateTime;
    public long ttl = 86400;
    public long localTtl = 0;

    public PackageDirectory() {
        C0355c c0355c = AbstractC0359g.f5322b;
        this.languages = F.f5286e;
        this.defaultVoices = K.g;
    }

    public void index() {
        this.languageIndexByName = android.support.v4.media.session.b.W(this.languages, new C0018h(8));
        this.languageIndexById = android.support.v4.media.session.b.W(this.languages, new C0018h(9));
        this.languageIndexByCode = android.support.v4.media.session.b.W(this.languages, new C0018h(10));
        Iterator<LanguageResource> it = this.languages.iterator();
        while (it.hasNext()) {
            it.next().index();
        }
    }
}
