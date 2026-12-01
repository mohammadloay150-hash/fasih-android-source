package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
interface IDataSyncCallback {
    boolean isConnected();

    boolean isTaskStopped();

    void onLanguageDownloadDone(LanguagePack languagePack);

    void onLanguageDownloadStart(LanguagePack languagePack);

    void onLanguageInstallation(LanguagePack languagePack);

    void onLanguageRemoval(LanguagePack languagePack);

    void onVoiceDownloadDone(VoicePack voicePack);

    void onVoiceDownloadStart(VoicePack voicePack);

    void onVoiceInstallation(VoicePack voicePack);

    void onVoiceRemoval(VoicePack voicePack);
}
