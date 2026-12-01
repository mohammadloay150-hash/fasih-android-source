package org.pbt.fasih;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class SampleTextActivity extends Activity {
    private final String TAG = "RHVoiceSampleTextActivity";

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Intent intent = getIntent();
        String stringExtra = intent != null ? intent.getStringExtra(ImportConfigService.EXTRA_LANGUAGE) : null;
        if (stringExtra == null) {
            Locale locale = Locale.getDefault();
            stringExtra = locale != null ? locale.getISO3Language() : "ara";
        }
        Resources resources = getResources();
        String[] stringArray = resources.getStringArray(R.array.sample_languages);
        String[] stringArray2 = resources.getStringArray(R.array.sample_messages);
        String str = stringArray2[0];
        if (stringExtra != null) {
            String lowerCase = stringExtra.toLowerCase(Locale.ROOT);
            for (int i2 = 0; i2 < stringArray.length; i2++) {
                if (stringArray[i2].equalsIgnoreCase(lowerCase) || (lowerCase.startsWith("ar") && stringArray[i2].startsWith("ar"))) {
                    str = stringArray2[i2];
                    break;
                }
            }
        }
        Intent intent2 = new Intent();
        intent2.putExtra("sampleText", str);
        setResult(-1, intent2);
        finish();
    }
}
