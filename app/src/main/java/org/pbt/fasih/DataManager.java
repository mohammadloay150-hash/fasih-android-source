package org.pbt.fasih;

import N.C0018h;
import android.content.Context;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import o1.AbstractC0356d;
import o1.C0354b;

/* JADX INFO: loaded from: classes.dex */
public final class DataManager {
    private static final String TAG = "RHVoice.DataManager";
    public static final String WORK_PREFIX_STRING = "org.pbt.fasih";
    public static final String WORK_TAG = "org.pbt.fasih.data";
    private PackageDirectory dir;

    public DataManager() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ LanguagePack lambda$iterLanguages$0(LanguageResource languageResource) {
        return new LanguagePack(languageResource);
    }

    public void autoInstallVoice(Context context, String str, String str2) {
        LanguagePack languageByCode;
        n1.f hVar;
        if (TextUtils.isEmpty(str) || (languageByCode = getLanguageByCode(str)) == null || !languageByCode.hasVoices() || languageByCode.hasEnabledVoice(context)) {
            return;
        }
        n1.f defaultVoice = getDefaultVoice(languageByCode, str2);
        Iterator it = languageByCode.iterVoices().b().iterator();
        if (it.hasNext()) {
            Object next = it.next();
            next.getClass();
            hVar = new n1.h(next);
        } else {
            hVar = n1.a.f5225a;
        }
        ((VoicePack) defaultVoice.c(hVar).a()).setEnabled(context, true);
    }

    public List<VoiceAccent> getAccents() {
        AbstractC0356d abstractC0356dD = iterLanguages().d(new C0018h(4));
        abstractC0356dD.getClass();
        return new C0354b(1, abstractC0356dD).c();
    }

    public n1.f getDefaultVoice(LanguagePack languagePack, String str) {
        int i2 = 0;
        String oldCode = languagePack.getOldCode();
        n1.f hVar = n1.a.f5225a;
        Map<String, String> map = this.dir.defaultVoices.get(oldCode);
        if (map == null || map.isEmpty()) {
            return hVar;
        }
        String str2 = "*";
        if (!TextUtils.isEmpty(str)) {
            String upperCase = str.toUpperCase();
            if (map.containsKey(upperCase)) {
                str2 = upperCase;
            }
        }
        Iterable[] iterableArr = {(map.containsKey(str2) ? AbstractC0356d.a(new o1.p(map.get(str2), new String[0])) : AbstractC0356d.a(Collections.EMPTY_LIST)).b(), map.values()};
        for (int i3 = 0; i3 < 2; i3++) {
            iterableArr[i3].getClass();
        }
        Iterator it = new C0354b(2, iterableArr).b().iterator();
        it.getClass();
        while (it.hasNext()) {
            Object next = it.next();
            if (languagePack.hasVoiceWithId((String) next)) {
                next.getClass();
                hVar = new n1.h(next);
                break;
            }
        }
        return hVar.e(new d(languagePack, i2));
    }

    public LanguagePack getLanguageByCode(String str) {
        LanguageResource languageResource;
        PackageDirectory packageDirectory = this.dir;
        if (packageDirectory == null || (languageResource = packageDirectory.languageIndexByCode.get(str)) == null) {
            return null;
        }
        return new LanguagePack(languageResource);
    }

    public LanguagePack getLanguageById(String str) {
        LanguageResource languageResource;
        PackageDirectory packageDirectory = this.dir;
        if (packageDirectory == null || (languageResource = packageDirectory.languageIndexById.get(str)) == null) {
            return null;
        }
        return new LanguagePack(languageResource);
    }

    public LanguagePack getLanguageByName(String str) {
        LanguageResource languageResource;
        PackageDirectory packageDirectory = this.dir;
        if (packageDirectory == null || (languageResource = packageDirectory.languageIndexByName.get(str)) == null) {
            return null;
        }
        return new LanguagePack(languageResource);
    }

    public List<LanguagePack> getLanguages() {
        return iterLanguages().c();
    }

    public List<String> getPaths(Context context) {
        ArrayList arrayList = new ArrayList();
        Iterator<LanguagePack> it = getLanguages().iterator();
        while (it.hasNext()) {
            arrayList.addAll(it.next().getPaths(context));
        }
        return arrayList;
    }

    public List<VoiceInfo> getVoices(Context context) throws Throwable {
        Throwable th;
        TTSEngine tTSEngine = null;
        try {
            try {
                TTSEngine tTSEngine2 = new TTSEngine("", Config.getDir(context).getAbsolutePath(), getPaths(context), PackageClient.getPath(context), CoreLogger.instance);
                try {
                    List<VoiceInfo> voices = tTSEngine2.getVoices();
                    tTSEngine2.shutdown();
                    return voices;
                } catch (RHVoiceException unused) {
                    tTSEngine = tTSEngine2;
                    List<VoiceInfo> list = Collections.EMPTY_LIST;
                    if (tTSEngine != null) {
                        tTSEngine.shutdown();
                    }
                    return list;
                } catch (Throwable th2) {
                    th = th2;
                    tTSEngine = tTSEngine2;
                    if (tTSEngine == null) {
                        throw th;
                    }
                    tTSEngine.shutdown();
                    throw th;
                }
            } catch (Throwable th3) {
                th = th3;
            }
        } catch (RHVoiceException unused2) {
        }
    }

    public boolean hasDir() {
        return this.dir != null;
    }

    public AbstractC0356d iterLanguages() {
        PackageDirectory packageDirectory = this.dir;
        return packageDirectory == null ? AbstractC0356d.a(Collections.EMPTY_LIST) : AbstractC0356d.a(packageDirectory.languages).d(new C0018h(3));
    }

    public void scheduleSync(Context context, boolean z2) {
        for (LanguagePack languagePack : getLanguages()) {
            languagePack.scheduleSync(context, z2);
            Iterator<VoicePack> it = languagePack.getVoices().iterator();
            while (it.hasNext()) {
                it.next().scheduleSync(context, z2);
            }
        }
    }

    public void setPackageDirectory(PackageDirectory packageDirectory) {
        this.dir = packageDirectory;
    }

    public DataManager(PackageDirectory packageDirectory) {
        this.dir = packageDirectory;
    }
}
