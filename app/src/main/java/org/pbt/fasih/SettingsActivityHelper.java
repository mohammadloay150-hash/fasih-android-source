package org.pbt.fasih;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import com.google.android.material.appbar.MaterialToolbar;

/* JADX INFO: loaded from: classes.dex */
public final class SettingsActivityHelper {
    private SettingsActivityHelper() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void notifyChange(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            activity.sendBroadcast(new Intent(RHVoiceService.ACTION_CONFIG_CHANGE));
        } catch (Throwable th) {
        }
    }

    public static void updateSecondaryVisibility(Activity activity) {
        int i2;
        if (activity == null) {
            return;
        }
        boolean z2 = true;
        boolean z3 = !VoiceCatalog.getInstalledSecondaryVoices(activity).isEmpty();
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        int i3 = 0;
        if (!z3 || !defaultSharedPreferences.getBoolean("use_bilingual", true)) {
            z2 = false;
        }
        View viewFindViewById = activity.findViewById(R.id.switch_use_bilingual);
        if (viewFindViewById != null) {
            Object parent = viewFindViewById.getParent();
            if (parent instanceof View) {
                View view = (View) parent;
                if (z3) {
                    i2 = 0;
                } else {
                    i2 = 8;
                }
                view.setVisibility(i2);
            }
        }
        View viewFindViewById2 = activity.findViewById(R.id.switch_separate_secondary);
        if (viewFindViewById2 != null) {
            Object parent2 = viewFindViewById2.getParent();
            if (parent2 instanceof View) {
                View view2 = (View) parent2;
                if (!z2) {
                    i3 = 8;
                }
                view2.setVisibility(i3);
            }
        }
    }

    public static void setup(final Activity activity) {
        if (activity == null) {
            return;
        }
        final SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        SeekBar seekBar = (SeekBar) activity.findViewById(R.id.seek_high_pass);
        if (seekBar != null) {
            seekBar.setProgress(defaultSharedPreferences.getInt("high_pass_filter", 0));
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: org.pbt.fasih.SettingsActivityHelper.1
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar2, int i2, boolean z2) {
                    if (z2) {
                        defaultSharedPreferences.edit().putInt("high_pass_filter", i2).apply();
                        SettingsActivityHelper.notifyChange(activity);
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
        CompoundButton compoundButton = (CompoundButton) activity.findViewById(R.id.switch_use_bilingual);
        if (compoundButton != null) {
            compoundButton.setChecked(defaultSharedPreferences.getBoolean("use_bilingual", true));
            compoundButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: org.pbt.fasih.SettingsActivityHelper.2
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton2, boolean z2) {
                    defaultSharedPreferences.edit().putBoolean("use_bilingual", z2).apply();
                    ArabicTextNormalizer.useBilingual = z2;
                    GeneralSettingsHelper.updateToolbar(activity);
                    SettingsActivityHelper.notifyChange(activity);
                }
            });
        }
        CompoundButton compoundButton2 = (CompoundButton) activity.findViewById(R.id.switch_separate_secondary);
        if (compoundButton2 != null) {
            compoundButton2.setChecked(defaultSharedPreferences.getBoolean("separate_secondary_settings", false));
            compoundButton2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: org.pbt.fasih.SettingsActivityHelper.3
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton3, boolean z2) {
                    defaultSharedPreferences.edit().putBoolean("separate_secondary_settings", z2).apply();
                    GeneralSettingsHelper.updateToolbar(activity);
                    SettingsActivityHelper.notifyChange(activity);
                }
            });
        }
        boolean zIsSeparateSecondaryActive = GeneralSettingsHelper.isSeparateSecondaryActive(activity);
        MaterialToolbar materialToolbar = (MaterialToolbar) activity.findViewById(R.id.settings_toolbar);
        if (materialToolbar != null) {
            materialToolbar.setTitle(zIsSeparateSecondaryActive ? R.string.primary_voice_settings : R.string.general_settings);
        }
        CompoundButton compoundButton3 = (CompoundButton) activity.findViewById(R.id.switch_use_48khz);
        if (compoundButton3 != null) {
            compoundButton3.setChecked(defaultSharedPreferences.getBoolean("use_48khz", false));
            compoundButton3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: org.pbt.fasih.SettingsActivityHelper.4
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton4, boolean z2) {
                    defaultSharedPreferences.edit().putBoolean("use_48khz", z2).apply();
                    SettingsActivityHelper.notifyChange(activity);
                }
            });
        }
        CompoundButton compoundButton4 = (CompoundButton) activity.findViewById(R.id.switch_boost_volume);
        if (compoundButton4 != null) {
            compoundButton4.setChecked(defaultSharedPreferences.getBoolean("boost_volume", false));
            compoundButton4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: org.pbt.fasih.SettingsActivityHelper.5
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton5, boolean z2) {
                    defaultSharedPreferences.edit().putBoolean("boost_volume", z2).apply();
                    SettingsActivityHelper.notifyChange(activity);
                }
            });
        }
        updateSecondaryVisibility(activity);
    }
}
