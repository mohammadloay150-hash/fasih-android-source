package org.pbt.fasih;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;

/* JADX INFO: loaded from: classes.dex */
public final class GeneralSettingsHelper {

    private static final class AllowScreenReaderListener implements CompoundButton.OnCheckedChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        AllowScreenReaderListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("allow_screen_reader_rate_pitch", z2).apply();
            int i2 = z2 ? 8 : 0;
            View viewFindViewById = this.activity.findViewById(R.id.card_seek_speed);
            if (viewFindViewById != null) {
                viewFindViewById.setVisibility(i2);
            }
            View viewFindViewById2 = this.activity.findViewById(R.id.card_seek_pitch);
            if (viewFindViewById2 != null) {
                viewFindViewById2.setVisibility(i2);
            }
            GeneralSettingsHelper.notifyChange(this.activity);
        }
    }

    private static final class EmojiListener implements CompoundButton.OnCheckedChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        EmojiListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean(DictionaryManager.PREF_READ_EMOJIS, z2).apply();
            GeneralSettingsHelper.notifyChange(this.activity);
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
                this.sp.edit().putInt("language.ara.pitch_int", i2).putString("language.ara.pitch", String.valueOf(i2 + 50)).apply();
                GeneralSettingsHelper.notifyChange(this.activity);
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
                this.sp.edit().putInt("language.ara.rate_int", i2).putString("language.ara.rate", String.valueOf(i2 + 50)).apply();
                GeneralSettingsHelper.notifyChange(this.activity);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    private static final class SukoonListener implements CompoundButton.OnCheckedChangeListener {
        private final Activity activity;
        private final SharedPreferences sp;

        SukoonListener(SharedPreferences sharedPreferences, Activity activity) {
            this.sp = sharedPreferences;
            this.activity = activity;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            this.sp.edit().putBoolean("pause_sukoon", z2).apply();
            GeneralSettingsHelper.notifyChange(this.activity);
        }
    }

    private static final class AutoUpdateListener implements CompoundButton.OnCheckedChangeListener {
        private final SharedPreferences sp;

        AutoUpdateListener(SharedPreferences sharedPreferences) {
            this.sp = sharedPreferences;
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
            SharedPreferences.Editor editorPutBoolean = this.sp.edit().putBoolean(UpdateHelper.PREF_AUTO_CHECK_UPDATES, z2);
            if (z2) {
                editorPutBoolean.remove(UpdateHelper.PREF_LAST_AUTO_CHECK_MS);
            }
            editorPutBoolean.apply();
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
                this.sp.edit().putInt("language.ara.volume_int", i2).putString("language.ara.volume", String.valueOf(i2)).apply();
                GeneralSettingsHelper.notifyChange(this.activity);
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
        updateToolbar(activity);
        SeekBar seekBar = (SeekBar) activity.findViewById(R.id.seek_speed);
        if (seekBar != null) {
            seekBar.setProgress(defaultSharedPreferences.getInt("language.ara.rate_int", 50));
            seekBar.setOnSeekBarChangeListener(new RateListener(defaultSharedPreferences, activity));
        }
        SeekBar seekBar2 = (SeekBar) activity.findViewById(R.id.seek_pitch);
        if (seekBar2 != null) {
            seekBar2.setProgress(defaultSharedPreferences.getInt("language.ara.pitch_int", 50));
            seekBar2.setOnSeekBarChangeListener(new PitchListener(defaultSharedPreferences, activity));
        }
        SeekBar seekBar3 = (SeekBar) activity.findViewById(R.id.seek_volume);
        if (seekBar3 != null) {
            seekBar3.setProgress(defaultSharedPreferences.getInt("language.ara.volume_int", 100));
            seekBar3.setOnSeekBarChangeListener(new VolumeListener(defaultSharedPreferences, activity));
        }
        CompoundButton compoundButton = (CompoundButton) activity.findViewById(R.id.switch_pause_sukoon);
        if (compoundButton != null) {
            compoundButton.setChecked(defaultSharedPreferences.getBoolean("pause_sukoon", true));
            compoundButton.setOnCheckedChangeListener(new SukoonListener(defaultSharedPreferences, activity));
        }
        CompoundButton compoundButton2 = (CompoundButton) activity.findViewById(R.id.switch_read_emojis);
        if (compoundButton2 != null) {
            compoundButton2.setChecked(defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true));
            compoundButton2.setOnCheckedChangeListener(new EmojiListener(defaultSharedPreferences, activity));
        }
        CompoundButton compoundButton3 = (CompoundButton) activity.findViewById(R.id.switch_allow_screen_reader_rate_pitch);
        if (compoundButton3 != null) {
            boolean z2 = defaultSharedPreferences.getBoolean("allow_screen_reader_rate_pitch", true);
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
        ConsonantRepairHelper.setupCard(activity);
        SettingsActivityHelper.setup(activity);
        CompoundButton compoundButton4 = (CompoundButton) activity.findViewById(R.id.switch_auto_check_updates);
        if (compoundButton4 != null) {
            compoundButton4.setChecked(defaultSharedPreferences.getBoolean(UpdateHelper.PREF_AUTO_CHECK_UPDATES, true));
            compoundButton4.setOnCheckedChangeListener(new AutoUpdateListener(defaultSharedPreferences));
        }
    }

    public static boolean isSeparateSecondaryActive(Activity activity) {
        if (activity == null || VoiceCatalog.getInstalledSecondaryVoices(activity).isEmpty()) {
            return false;
        }
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        return defaultSharedPreferences.getBoolean("use_bilingual", true) && defaultSharedPreferences.getBoolean("separate_secondary_settings", false);
    }

    public static void updateToolbar(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean zIsSeparateSecondaryActive = isSeparateSecondaryActive(activity);
        MaterialToolbar materialToolbar = (MaterialToolbar) activity.findViewById(R.id.settings_toolbar);
        if (materialToolbar != null) {
            materialToolbar.setTitle(zIsSeparateSecondaryActive ? R.string.primary_voice_settings : R.string.general_settings);
        }
        ConsonantRepairHelper.updateCard(activity);
        SettingsActivityHelper.updateSecondaryVisibility(activity);
    }

    public static void updateSettingsActivityUi(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean zIsSeparateSecondaryActive = isSeparateSecondaryActive(activity);
        TextView textView = (TextView) activity.findViewById(R.id.tv_general_settings_title);
        if (textView != null) {
            textView.setText(zIsSeparateSecondaryActive ? R.string.primary_voice_settings : R.string.general_settings);
        }
        View viewFindViewById = activity.findViewById(R.id.card_secondary_settings);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(zIsSeparateSecondaryActive ? 0 : 8);
        }
    }
}
