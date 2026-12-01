package org.pbt.fasih;

import android.content.Context;
import android.content.Intent;
import androidx.work.WorkerParameters;

/* JADX INFO: loaded from: classes.dex */
public class DataSyncWorker extends DataWorker implements IDataSyncCallback {
    public static final String ACTION_LANGUAGE_INSTALLED = "org.rhvoice.action.voice_installed";
    public static final String ACTION_LANGUAGE_REMOVED = "org.rhvoice.action.voice_removed";
    public static final String ACTION_VOICE_DOWNLOADED = "org.pbt.fasih.action.voice_downloaded";
    public static final String ACTION_VOICE_INSTALLED = "org.pbt.fasih.action.voice_installed";
    public static final String ACTION_VOICE_REMOVED = "org.pbt.fasih.action.voice_removed";

    public DataSyncWorker(Context context, WorkerParameters workerParameters) {
        super(context, workerParameters);
    }

    public final boolean doSync(DataPack dataPack) throws Throwable {
        boolean zSync = dataPack.sync(getApplicationContext(), this);
        if (zSync) {
            p011e0.c.a(getApplicationContext()).b(new Intent(RHVoiceService.ACTION_CHECK_DATA));
        }
        return zSync;
    }

    @Override // org.pbt.fasih.DataWorker
    public androidx.work.l doWork(DataPack dataPack) throws Throwable {
        doSync(dataPack);
        return dataPack.getSyncFlag(getApplicationContext()) != 1 ? new androidx.work.k(getInputData()) : new androidx.work.j();
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public boolean isConnected() {
        return false;
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public final boolean isTaskStopped() {
        return isStopped();
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onLanguageDownloadDone(LanguagePack languagePack) {
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onLanguageDownloadStart(LanguagePack languagePack) {
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onLanguageInstallation(LanguagePack languagePack) {
        Intent intent = new Intent(ACTION_LANGUAGE_INSTALLED);
        intent.putExtra("name", languagePack.getName());
        p011e0.c.a(getApplicationContext()).b(intent);
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onLanguageRemoval(LanguagePack languagePack) {
        Intent intent = new Intent(ACTION_LANGUAGE_REMOVED);
        intent.putExtra("name", languagePack.getName());
        p011e0.c.a(getApplicationContext()).b(intent);
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onVoiceDownloadDone(VoicePack voicePack) {
        Intent intent = new Intent(ACTION_VOICE_DOWNLOADED);
        intent.putExtra("name", voicePack.getName());
        p011e0.c.a(getApplicationContext()).b(intent);
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onVoiceDownloadStart(VoicePack voicePack) {
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onVoiceInstallation(VoicePack voicePack) {
        Intent intent = new Intent(ACTION_VOICE_INSTALLED);
        intent.putExtra("name", voicePack.getName());
        p011e0.c.a(getApplicationContext()).b(intent);
    }

    @Override // org.pbt.fasih.IDataSyncCallback
    public void onVoiceRemoval(VoicePack voicePack) {
        Intent intent = new Intent(ACTION_VOICE_REMOVED);
        intent.putExtra("name", voicePack.getName());
        p011e0.c.a(getApplicationContext()).b(intent);
    }
}
