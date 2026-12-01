package org.pbt.fasih;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public class SettingsActivity extends AppCompatActivity implements View.OnClickListener {
    private void openTtsSettings() {
        try {
            Intent intent = new Intent("com.android.settings.TTS_SETTINGS");
            intent.setFlags(268435456);
            startActivity(intent);
        } catch (Exception e2) {
            try {
                Intent intent2 = new Intent("android.settings.ACCESSIBILITY_SETTINGS");
                intent2.setFlags(268435456);
                startActivity(intent2);
            } catch (Exception e3) {
            }
        }
    }

    public static void show(Context context) {
        Intent intent = new Intent(context, (Class<?>) SettingsActivity.class);
        intent.addFlags(268435456);
        context.startActivity(intent);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == null) {
            return;
        }
        int id = view.getId();
        if (id == R.id.btn_enable_engine) {
            openTtsSettings();
            return;
        }
        if (id == R.id.btn_general_settings) {
            startActivity(new Intent(this, (Class<?>) GeneralSettingsActivity.class));
            return;
        }
        if (id == R.id.btn_voice_customization) {
            startActivity(new Intent(this, (Class<?>) VoiceCustomizationActivity.class));
            return;
        }
        if (id == R.id.btn_preprocessing_settings) {
            startActivity(new Intent(this, (Class<?>) PreprocessingSettingsActivity.class));
        } else if (id == R.id.card_secondary_settings || id == R.id.btn_secondary_settings) {
            startActivity(new Intent(this, (Class<?>) SecondaryVoiceSettingsActivity.class));
        }
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_settings);
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.settings_toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
            materialToolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.SettingsActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.finish();
                }
            });
        }
        View viewFindViewById = findViewById(R.id.btn_enable_engine);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(this);
        }
        View viewFindViewById2 = findViewById(R.id.btn_general_settings);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setOnClickListener(this);
        }
        View viewFindViewById3 = findViewById(R.id.btn_voice_customization);
        if (viewFindViewById3 != null) {
            viewFindViewById3.setOnClickListener(this);
        }
        View viewFindViewById4 = findViewById(R.id.btn_preprocessing_settings);
        if (viewFindViewById4 != null) {
            viewFindViewById4.setOnClickListener(this);
        }
        View viewFindViewById5 = findViewById(R.id.card_secondary_settings);
        if (viewFindViewById5 != null) {
            viewFindViewById5.setOnClickListener(this);
        }
        View viewFindViewById6 = findViewById(R.id.btn_secondary_settings);
        if (viewFindViewById6 != null) {
            viewFindViewById6.setOnClickListener(this);
        }
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onResume() {
        super.onResume();
        GeneralSettingsHelper.updateSettingsActivityUi(this);
    }
}
