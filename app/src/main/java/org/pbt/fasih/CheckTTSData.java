package org.pbt.fasih;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import java.util.ArrayList;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class CheckTTSData extends Activity {
    private static final String TAG = "RHVoiceCheckDataActivity";

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ArrayList<String> arrayList = new ArrayList<>();
        ArrayList<String> arrayList2 = new ArrayList<>();
        arrayList.add("ara");
        arrayList.add("ar");
        arrayList.add("ara-EGY");
        arrayList.add("ar-EG");
        arrayList.add("ara-SAU");
        arrayList.add("ar-SA");
        Locale locale = Locale.getDefault();
        arrayList.add(locale.getISO3Language());
        arrayList.add(locale.getLanguage());
        arrayList.add(locale.toLanguageTag());
        Intent intent = new Intent();
        intent.putStringArrayListExtra("availableVoices", arrayList);
        intent.putStringArrayListExtra("unavailableVoices", arrayList2);
        setResult(1, intent);
        finish();
    }
}
