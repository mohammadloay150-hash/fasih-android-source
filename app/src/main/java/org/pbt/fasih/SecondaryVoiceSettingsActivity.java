package org.pbt.fasih;

import android.os.Bundle;
import android.view.View;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public class SecondaryVoiceSettingsActivity extends AppCompatActivity {
    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_secondary_settings);
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.settings_toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
            materialToolbar.setTitle(R.string.secondary_voice_settings);
            materialToolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.SecondaryVoiceSettingsActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SecondaryVoiceSettingsActivity.this.finish();
                }
            });
        }
        SecondarySettingsHelper.setup(this);
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onResume() {
        super.onResume();
        FasihQualityHelper.updateSecondarySettingsCard(this);
    }
}
