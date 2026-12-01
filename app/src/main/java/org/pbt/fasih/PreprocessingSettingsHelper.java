package org.pbt.fasih;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Spinner;

/* JADX INFO: loaded from: classes.dex */
public final class PreprocessingSettingsHelper {

    static final class DiacritizeListener implements CompoundButton.OnCheckedChangeListener {
        final Activity activity;
        final SharedPreferences sp;

        DiacritizeListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("diacritize_arabic", z2).apply();
            PreprocessingSettingsHelper.updateUi(this.activity);
            PreprocessingSettingsHelper.notifyChange(this.activity);
        }
    }

    static final class SukoonListener implements CompoundButton.OnCheckedChangeListener {
        final Activity activity;
        final SharedPreferences sp;

        SukoonListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("pause_sukoon", z2).apply();
            PreprocessingSettingsHelper.notifyChange(this.activity);
        }
    }

    private PreprocessingSettingsHelper() {
    }

    public static void notifyChange(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            Intent intent = new Intent(RHVoiceService.ACTION_CONFIG_CHANGE);
            p011e0.c.a(activity).b(intent);
            activity.sendBroadcast(intent);
        } catch (Throwable th) {
        }
    }

    public static void setup(Activity activity) {
        if (activity == null) {
            return;
        }
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        CompoundButton compoundButton = (CompoundButton) activity.findViewById(R.id.switch_diacritize_arabic);
        boolean z2 = true;
        if (compoundButton != null) {
            compoundButton.setChecked(defaultSharedPreferences.getBoolean("diacritize_arabic", true));
            compoundButton.setOnCheckedChangeListener(new DiacritizeListener(defaultSharedPreferences, activity));
        }
        Spinner spinner = (Spinner) activity.findViewById(R.id.spinner_diacritizer_model);
        if (spinner != null) {
            DiacritizerModelHelper.setupModelSpinner(activity, spinner, R.string.diacritizer_model_rawi, R.string.diacritizer_model_barq);
            z2 = true;
        }
        CompoundButton compoundButton2 = (CompoundButton) activity.findViewById(R.id.switch_pause_sukoon);
        if (compoundButton2 != null) {
            compoundButton2.setChecked(defaultSharedPreferences.getBoolean("pause_sukoon", z2));
            compoundButton2.setOnCheckedChangeListener(new SukoonListener(defaultSharedPreferences, activity));
        }
        updateUi(activity);
    }

    public static void updateUi(Activity activity) {
        if (activity == null) {
            return;
        }
        int i2 = PreferenceManager.getDefaultSharedPreferences(activity).getBoolean("diacritize_arabic", true) ? 0 : 8;
        View viewFindViewById = activity.findViewById(R.id.card_diacritizer_model);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(i2);
        }
        View viewFindViewById2 = activity.findViewById(R.id.card_pause_sukoon);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setVisibility(i2);
        }
    }
}
