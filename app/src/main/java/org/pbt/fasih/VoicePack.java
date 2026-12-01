package org.pbt.fasih;

import android.content.Context;
import android.content.Intent;
import android.speech.tts.Voice;
import java.util.Locale;
import java.util.Set;
import o1.AbstractC0361i;
import o1.L;
import o1.M;

/* JADX INFO: loaded from: classes.dex */
public final class VoicePack extends DataPack {
    private final LanguagePack lang;
    private final VoiceResource res;

    public VoicePack(LanguagePack languagePack, VoiceResource voiceResource) {
        this.lang = languagePack;
        this.res = voiceResource;
    }

    private String getEnabledKey() {
        return D1.d.i("voice.", getId(), ".enabled");
    }

    public Voice createAndroidVoice(Context context) {
        Set m2;
        Locale localeCreateLocale = getAccentTag().createLocale();
        if (isInstalled(context)) {
            int i2 = AbstractC0361i.f5326c;
            m2 = L.f5305j;
        } else {
            int i3 = AbstractC0361i.f5326c;
            m2 = new M("notInstalled");
        }
        return new Voice(getName(), localeCreateLocale, PausePunctuationHelper.PAUSE_MEDIUM_MS, PausePunctuationHelper.PAUSE_MEDIUM_MS, false, m2);
    }

    public AccentTag getAccentTag() {
        String code = this.lang.getCode();
        String oldCode = this.lang.getOldCode();
        VoiceResource voiceResource = this.res;
        return new AccentTag(code, oldCode, voiceResource.ctry3code, voiceResource.ctry2code, voiceResource.accent);
    }

    @Override // org.pbt.fasih.DataPack
    public String getBaseFileName() {
        return "RHVoice-voice-" + this.lang.getName() + "-" + getName();
    }

    public String getDemoUrl() {
        return this.res.demoUrl;
    }

    @Override // org.pbt.fasih.DataPack
    public String getDisplayName() {
        return getName();
    }

    @Override // org.pbt.fasih.DataPack
    public final boolean getEnabled(Context context) {
        return DataPack.getPrefs(context).getBoolean(getEnabledKey(), getPackageInfo(context) != null);
    }

    public LanguagePack getLanguage() {
        return this.lang;
    }

    @Override // org.pbt.fasih.DataPack
    public String getTestMessage() {
        return this.lang.getTestMessage();
    }

    @Override // org.pbt.fasih.DataPack
    public String getType() {
        return "voice";
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyDownloadDone(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onVoiceDownloadDone(this);
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyDownloadStart(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onVoiceDownloadStart(this);
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyInstallation(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onVoiceInstallation(this);
    }

    @Override // org.pbt.fasih.DataPack
    public void notifyRemoval(IDataSyncCallback iDataSyncCallback) {
        iDataSyncCallback.onVoiceRemoval(this);
    }

    public final void setEnabled(Context context, boolean z2) {
        boolean enabled = this.lang.getEnabled(context);
        boolean enabled2 = getEnabled(context);
        DataPack.getPrefs(context).edit().putBoolean(getEnabledKey(), z2).apply();
        if (z2 == enabled2) {
            return;
        }
        p011e0.c.a(context).b(new Intent(RHVoiceService.ACTION_CHECK_DATA));
        if (this.lang.getEnabled(context) != enabled) {
            this.lang.scheduleSync(context, true);
        }
        scheduleSync(context, true);
    }

    @Override // org.pbt.fasih.DataPack
    public androidx.work.e setWorkInput(androidx.work.e eVar) {
        this.lang.setWorkInput(eVar);
        return super.setWorkInput(eVar);
    }

    @Override // org.pbt.fasih.DataPack
    public VoiceResource getRes() {
        return this.res;
    }
}
