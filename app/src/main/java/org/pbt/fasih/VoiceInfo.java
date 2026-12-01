package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceInfo {
    private String id;
    private String name = null;
    private LanguageInfo language = null;

    public String getId() {
        return this.id;
    }

    public LanguageInfo getLanguage() {
        return this.language;
    }

    public String getName() {
        return this.name;
    }

    public void setId(String str) {
        this.id = str;
    }

    public void setLanguage(LanguageInfo languageInfo) {
        this.language = languageInfo;
    }

    public void setName(String str) {
        this.name = str;
    }
}
