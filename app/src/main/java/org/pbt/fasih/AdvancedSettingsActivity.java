package org.pbt.fasih;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public class AdvancedSettingsActivity extends AppCompatActivity {
    private static final String[] BREATH_VALUES = {FasihQualityHelper.DEFAULT_BREATHINESS, "b6", "b12", "b20"};

    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_advanced_settings);
        Intent intent = getIntent();
        boolean z2 = intent != null && intent.getBooleanExtra(FasihQualityHelper.EXTRA_SECONDARY_MODE, false);
        if (z2 ? UnitsPackageHelper.isSecondaryUnitVoice(this) : UnitsPackageHelper.isPrimaryUnitVoice(this)) {
            finish();
            return;
        }
        boolean z3 = !z2 && (intent == null || intent.getBooleanExtra(FasihQualityHelper.EXTRA_SHOW_REPAIR, true));
        final String str = z2 ? FasihQualityHelper.PREF_SEC_CLARITY : FasihQualityHelper.PREF_CLARITY;
        final String str2 = z2 ? FasihQualityHelper.PREF_SEC_BREATHINESS : FasihQualityHelper.PREF_BREATHINESS;
        final String str3 = z2 ? FasihQualityHelper.PREF_SEC_MODULATION : FasihQualityHelper.PREF_MODULATION;
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.settings_toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
            materialToolbar.setTitle(R.string.advanced_settings_title);
            materialToolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.AdvancedSettingsActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    AdvancedSettingsActivity.this.finish();
                }
            });
        }
        final SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        SeekBar seekBar = (SeekBar) findViewById(R.id.seek_clarity);
        if (seekBar != null) {
            int i2 = defaultSharedPreferences.getInt(str, 50);
            if (i2 < 0) {
                i2 = 0;
            }
            if (i2 > 100) {
                i2 = 100;
            }
            seekBar.setProgress(i2);
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: org.pbt.fasih.AdvancedSettingsActivity.2
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar2, int i3, boolean z4) {
                    if (z4) {
                        defaultSharedPreferences.edit().putInt(str, i3).apply();
                        FasihQualityHelper.scheduleApply(AdvancedSettingsActivity.this);
                    }
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar2) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar2) {
                }
            });
        }
        final TextView textView = (TextView) findViewById(R.id.tv_breathiness_value);
        if (textView != null) {
            textView.setText(FasihQualityHelper.getBreathinessLabel(this, defaultSharedPreferences.getString(str2, FasihQualityHelper.DEFAULT_BREATHINESS)));
        }
        View viewFindViewById = findViewById(R.id.card_breathiness);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.AdvancedSettingsActivity.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    AdvancedSettingsActivity.this.showBreathinessDialog(defaultSharedPreferences, str2, textView);
                }
            });
        }
        CompoundButton compoundButton = (CompoundButton) findViewById(R.id.switch_modulation_postfilter);
        if (compoundButton != null) {
            compoundButton.setChecked(defaultSharedPreferences.getBoolean(str3, true));
            compoundButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: org.pbt.fasih.AdvancedSettingsActivity.4
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton2, boolean z4) {
                    defaultSharedPreferences.edit().putBoolean(str3, z4).apply();
                    FasihQualityHelper.scheduleApply(AdvancedSettingsActivity.this);
                }
            });
        }
        View viewFindViewById2 = findViewById(R.id.card_consonant_repair);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setVisibility(z3 ? 0 : 8);
        }
        CompoundButton compoundButton2 = (CompoundButton) findViewById(R.id.switch_consonant_repair);
        if (compoundButton2 != null) {
            if (z3) {
                compoundButton2.setChecked(defaultSharedPreferences.getBoolean("consonant_repair", false));
                compoundButton2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: org.pbt.fasih.AdvancedSettingsActivity.5
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public void onCheckedChanged(CompoundButton compoundButton3, boolean z4) {
                        defaultSharedPreferences.edit().putBoolean("consonant_repair", z4).apply();
                        FasihQualityHelper.scheduleApply(AdvancedSettingsActivity.this);
                    }
                });
            } else {
                compoundButton2.setOnCheckedChangeListener(null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBreathinessDialog(final SharedPreferences sharedPreferences, final String str, final TextView textView) {
        String string = sharedPreferences.getString(str, FasihQualityHelper.DEFAULT_BREATHINESS);
        int i2 = 0;
        for (int i3 = 0; i3 < BREATH_VALUES.length; i3++) {
            if (BREATH_VALUES[i3].equals(string)) {
                i2 = i3;
                break;
            }
        }
        final String[] strArr = {getString(R.string.breathiness_b0), getString(R.string.breathiness_b6), getString(R.string.breathiness_b12), getString(R.string.breathiness_b20)};
        new AlertDialog.Builder(this).setTitle(R.string.breathiness_title).setSingleChoiceItems(strArr, i2, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.AdvancedSettingsActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i4) {
                if (i4 >= 0 && i4 < AdvancedSettingsActivity.BREATH_VALUES.length) {
                    sharedPreferences.edit().putString(str, AdvancedSettingsActivity.BREATH_VALUES[i4]).apply();
                    if (textView != null) {
                        textView.setText(strArr[i4]);
                    }
                    FasihQualityHelper.scheduleApply(AdvancedSettingsActivity.this);
                }
                dialogInterface.dismiss();
            }
        }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }
}
