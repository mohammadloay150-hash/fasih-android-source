package org.pbt.fasih;

import N.C0018h;
import java.util.List;
import java.util.Map;
import o1.AbstractC0359g;
import o1.C0355c;
import o1.F;

/* JADX INFO: loaded from: classes.dex */
public class LanguageResource extends TtsResource {
    public boolean pseudoEnglish;
    public transient Map<String, VoiceResource> voiceIndexById;
    public transient Map<String, VoiceResource> voiceIndexByName;
    public List<VoiceResource> voices;
    public String lang2code = "";
    public String lang3code = "";
    public String testMessage = "";

    public LanguageResource() {
        C0355c c0355c = AbstractC0359g.f5322b;
        this.voices = F.f5286e;
    }

    public final void index() {
        this.voiceIndexById = android.support.v4.media.session.b.W(this.voices, new C0018h(6));
        this.voiceIndexByName = android.support.v4.media.session.b.W(this.voices, new C0018h(7));
    }
}
