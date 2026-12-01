package org.pbt.fasih;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;

/* JADX INFO: loaded from: classes.dex */
public final class SecondarySettingsHelper {

    private static final class AllowScreenReaderListener implements CompoundButton.OnCheckedChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        AllowScreenReaderListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("sec_allow_screen_reader_rate_pitch", z2).apply();
            int i2 = z2 ? 8 : 0;
            View viewFindViewById = this.activity.findViewById(R.id.card_seek_speed);
            if (viewFindViewById != null) {
                viewFindViewById.setVisibility(i2);
            }
            View viewFindViewById2 = this.activity.findViewById(R.id.card_seek_pitch);
            if (viewFindViewById2 != null) {
                viewFindViewById2.setVisibility(i2);
            }
            SecondarySettingsHelper.notifyChange(this.activity);
        }
    }

    private static final class BoostListener implements CompoundButton.OnCheckedChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        BoostListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("sec_boost_volume", z2).apply();
            SecondarySettingsHelper.notifyChange(this.activity);
        }
    }

    private static final class HighPassListener implements SeekBar.OnSeekBarChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        HighPassListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z2) {
            if (z2) {
                this.sp.edit().putInt("sec_high_pass_filter", i2).apply();
                SecondarySettingsHelper.notifyChange(this.activity);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    private static final class PitchListener implements SeekBar.OnSeekBarChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        PitchListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z2) {
            if (z2) {
                this.sp.edit().putInt("sec_speech_pitch", i2).putString("language.eng.pitch", String.valueOf(i2 + 50)).apply();
                SecondarySettingsHelper.notifyChange(this.activity);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    private static final class RateListener implements SeekBar.OnSeekBarChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        RateListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z2) {
            if (z2) {
                this.sp.edit().putInt("sec_speech_rate", i2).putString("language.eng.rate", String.valueOf(i2 + 50)).apply();
                SecondarySettingsHelper.notifyChange(this.activity);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    private static final class Use48kListener implements CompoundButton.OnCheckedChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        Use48kListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("sec_use_48khz", z2).apply();
            SecondarySettingsHelper.notifyChange(this.activity);
        }
    }

    private static final class VolumeListener implements SeekBar.OnSeekBarChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        VolumeListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z2) {
            if (z2) {
                this.sp.edit().putInt("sec_speech_volume", i2).putString("language.eng.volume", String.valueOf(i2)).apply();
                SecondarySettingsHelper.notifyChange(this.activity);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    public static void notifyChange(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            activity.sendBroadcast(new Intent(RHVoiceService.ACTION_CONFIG_CHANGE));
        } catch (Throwable th) {
        }
    }

    public static void setup(Activity activity) {
        if (activity == null) {
            return;
        }
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        SeekBar seekBar = (SeekBar) activity.findViewById(R.id.seek_speed);
        if (seekBar != null) {
            seekBar.setProgress(defaultSharedPreferences.getInt("sec_speech_rate", 50));
            seekBar.setOnSeekBarChangeListener(new RateListener(defaultSharedPreferences, activity));
        }
        SeekBar seekBar2 = (SeekBar) activity.findViewById(R.id.seek_pitch);
        if (seekBar2 != null) {
            seekBar2.setProgress(defaultSharedPreferences.getInt("sec_speech_pitch", 50));
            seekBar2.setOnSeekBarChangeListener(new PitchListener(defaultSharedPreferences, activity));
        }
        SeekBar seekBar3 = (SeekBar) activity.findViewById(R.id.seek_volume);
        if (seekBar3 != null) {
            seekBar3.setProgress(defaultSharedPreferences.getInt("sec_speech_volume", 100));
            seekBar3.setOnSeekBarChangeListener(new VolumeListener(defaultSharedPreferences, activity));
        }
        SeekBar seekBar4 = (SeekBar) activity.findViewById(R.id.seek_high_pass);
        if (seekBar4 != null) {
            seekBar4.setProgress(defaultSharedPreferences.getInt("sec_high_pass_filter", 0));
            seekBar4.setOnSeekBarChangeListener(new HighPassListener(defaultSharedPreferences, activity));
        }
        CompoundButton compoundButton = (CompoundButton) activity.findViewById(R.id.switch_use_48khz);
        if (compoundButton != null) {
            compoundButton.setChecked(defaultSharedPreferences.getBoolean("sec_use_48khz", false));
            compoundButton.setOnCheckedChangeListener(new Use48kListener(defaultSharedPreferences, activity));
        }
        CompoundButton compoundButton2 = (CompoundButton) activity.findViewById(R.id.switch_boost_volume);
        if (compoundButton2 != null) {
            compoundButton2.setChecked(defaultSharedPreferences.getBoolean("sec_boost_volume", false));
            compoundButton2.setOnCheckedChangeListener(new BoostListener(defaultSharedPreferences, activity));
        }
        CompoundButton compoundButton3 = (CompoundButton) activity.findViewById(R.id.switch_sec_allow_screen_reader_rate_pitch);
        if (compoundButton3 != null) {
            boolean z2 = defaultSharedPreferences.getBoolean("sec_allow_screen_reader_rate_pitch", true);
            compoundButton3.setChecked(z2);
            int i2 = z2 ? 8 : 0;
            View viewFindViewById = activity.findViewById(R.id.card_seek_speed);
            if (viewFindViewById != null) {
                viewFindViewById.setVisibility(i2);
            }
            View viewFindViewById2 = activity.findViewById(R.id.card_seek_pitch);
            if (viewFindViewById2 != null) {
                viewFindViewById2.setVisibility(i2);
            }
            compoundButton3.setOnCheckedChangeListener(new AllowScreenReaderListener(defaultSharedPreferences, activity));
        }
        FasihQualityHelper.setupSecondarySettingsCard(activity);
    }
}
