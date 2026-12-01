package org.pbt.fasih;

import android.os.Bundle;
import android.view.View;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public class PreprocessingSettingsActivity extends AppCompatActivity {
    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_preprocessing_settings);
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.settings_toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
            materialToolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.PreprocessingSettingsActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    PreprocessingSettingsActivity.this.onBackPressed();
                }
            });
        }
        PreprocessingSettingsHelper.setup(this);
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onResume() {
        super.onResume();
        PreprocessingSettingsHelper.updateUi(this);
    }
}
