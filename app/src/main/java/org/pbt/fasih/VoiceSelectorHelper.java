package org.pbt.fasih;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class VoiceSelectorHelper {
    private static final String DEFAULT_PRIMARY = "Zayd";
    private static final String DEFAULT_SECONDARY = "Bdl";
    private static final String PREF_PRIMARY_VOICE = "selected_voice";
    private static final String PREF_SECONDARY_VOICE = "selected_secondary_voice";
    private static WeakReference<TextToSpeech> sLastTts = new WeakReference<>(null);

    public static final class SecondaryVoiceEntry {
        public final String displayName;
        public final String engineName;

        SecondaryVoiceEntry(String str, String str2) {
            this.engineName = str;
            this.displayName = str2;
        }
    }

    private static List<SecondaryVoiceEntry> getInstalledSecondaryVoices(Context context) {
        ArrayList arrayList = new ArrayList();
        if (VoiceCatalog.getDataDir(context) == null) {
            arrayList.add(new SecondaryVoiceEntry(DEFAULT_SECONDARY, "BDL (English)"));
            return arrayList;
        }
        List<VoiceCatalog.InstalledVoice> installedSecondaryVoices = VoiceCatalog.getInstalledSecondaryVoices(context);
        for (int i2 = 0; i2 < installedSecondaryVoices.size(); i2++) {
            VoiceCatalog.InstalledVoice installedVoice = installedSecondaryVoices.get(i2);
            arrayList.add(new SecondaryVoiceEntry(installedVoice.engineName, installedVoice.displayName));
        }
        return arrayList;
    }

    public static String resolveSecondaryVoice(Context context) {
        if (context == null) {
            return DEFAULT_SECONDARY;
        }
        try {
            List<SecondaryVoiceEntry> installedSecondaryVoices = getInstalledSecondaryVoices(context);
            if (!installedSecondaryVoices.isEmpty()) {
                String string = PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_SECONDARY_VOICE, DEFAULT_SECONDARY);
                if (string != null && !string.trim().isEmpty()) {
                    for (int i2 = 0; i2 < installedSecondaryVoices.size(); i2++) {
                        if (installedSecondaryVoices.get(i2).engineName.equalsIgnoreCase(string.trim())) {
                            return installedSecondaryVoices.get(i2).engineName;
                        }
                    }
                }
                for (int i3 = 0; i3 < installedSecondaryVoices.size(); i3++) {
                    if (DEFAULT_SECONDARY.equalsIgnoreCase(installedSecondaryVoices.get(i3).engineName)) {
                        return installedSecondaryVoices.get(i3).engineName;
                    }
                }
                return installedSecondaryVoices.get(0).engineName;
            }
            return "";
        } catch (Throwable th) {
            return DEFAULT_SECONDARY;
        }
    }

    private static String matchInInstalledArabic(List<VoiceCatalog.InstalledVoice> list, String str) {
        if (str == null || list == null) {
            return null;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty()) {
            return null;
        }
        for (int i2 = 0; i2 < list.size(); i2++) {
            VoiceCatalog.InstalledVoice installedVoice = list.get(i2);
            if (installedVoice.engineName.equalsIgnoreCase(strTrim) || installedVoice.folderId.equalsIgnoreCase(strTrim) || installedVoice.displayName.equals(strTrim)) {
                return installedVoice.engineName;
            }
        }
        List<VoiceCatalogData.VoiceSpec> defaultArabicVoices = VoiceCatalogData.getDefaultArabicVoices();
        for (int i3 = 0; i3 < defaultArabicVoices.size(); i3++) {
            VoiceCatalogData.VoiceSpec voiceSpec = defaultArabicVoices.get(i3);
            if (voiceSpec.id.equalsIgnoreCase(strTrim) || voiceSpec.nameAr.equals(strTrim) || voiceSpec.nameEn.equalsIgnoreCase(strTrim)) {
                for (int i4 = 0; i4 < list.size(); i4++) {
                    VoiceCatalog.InstalledVoice installedVoice2 = list.get(i4);
                    if (installedVoice2.engineName.equalsIgnoreCase(voiceSpec.id) || installedVoice2.folderId.equalsIgnoreCase(voiceSpec.id)) {
                        return installedVoice2.engineName;
                    }
                }
            }
        }
        return null;
    }

    private static String matchKnownArabicFallback(String str) {
        if (str == null) {
            return null;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty()) {
            return null;
        }
        List<VoiceCatalogData.VoiceSpec> defaultArabicVoices = VoiceCatalogData.getDefaultArabicVoices();
        for (int i2 = 0; i2 < defaultArabicVoices.size(); i2++) {
            VoiceCatalogData.VoiceSpec voiceSpec = defaultArabicVoices.get(i2);
            if (voiceSpec.id.equalsIgnoreCase(strTrim) || voiceSpec.nameAr.equals(strTrim) || voiceSpec.nameEn.equalsIgnoreCase(strTrim)) {
                return voiceSpec.id;
            }
        }
        return null;
    }

    public static String resolveVoice(Context context, String str) {
        if (context != null) {
            try {
                List<VoiceCatalog.InstalledVoice> installedArabicVoices = VoiceCatalog.getInstalledArabicVoices(context);
                if (!installedArabicVoices.isEmpty()) {
                    String strMatchInInstalledArabic = matchInInstalledArabic(installedArabicVoices, PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_PRIMARY_VOICE, null));
                    if (strMatchInInstalledArabic != null) {
                        return strMatchInInstalledArabic;
                    }
                    String strMatchInInstalledArabic2 = matchInInstalledArabic(installedArabicVoices, str);
                    if (strMatchInInstalledArabic2 != null) {
                        return strMatchInInstalledArabic2;
                    }
                    return installedArabicVoices.get(0).engineName;
                }
            } catch (Throwable th) {
            }
        }
        String strMatchKnownArabicFallback = matchKnownArabicFallback(str);
        return strMatchKnownArabicFallback != null ? strMatchKnownArabicFallback : DEFAULT_PRIMARY;
    }

    public static void updateSecondaryVisibility(Activity activity) {
        if (activity == null) {
            return;
        }
        TextToSpeech textToSpeech = sLastTts.get();
        Spinner spinner = (Spinner) activity.findViewById(R.id.voice);
        if (spinner != null) {
            bindPrimarySpinner(activity, spinner, textToSpeech);
        }
        setupSecondary(activity);
        boolean z2 = BilingualHelper.isBilingual(activity) && !getInstalledSecondaryVoices(activity).isEmpty();
        View viewFindViewById = activity.findViewById(R.id.layout_secondary_voice);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(z2 ? 0 : 8);
        }
        updatePrimaryVoiceLabel(activity, spinner, z2);
    }

    public static void setup(Activity activity, Spinner spinner, TextToSpeech textToSpeech) {
        if (activity == null || spinner == null) {
            return;
        }
        if (textToSpeech != null) {
            sLastTts = new WeakReference<>(textToSpeech);
        }
        bindPrimarySpinner(activity, spinner, textToSpeech);
        setupSecondary(activity);
        boolean z2 = BilingualHelper.isBilingual(activity) && !getInstalledSecondaryVoices(activity).isEmpty();
        View viewFindViewById = activity.findViewById(R.id.layout_secondary_voice);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(z2 ? 0 : 8);
        }
        updatePrimaryVoiceLabel(activity, spinner, z2);
    }

    public static void onTtsReady(final Activity activity, final TextToSpeech textToSpeech) {
        if (activity == null) {
            return;
        }
        if (textToSpeech != null) {
            sLastTts = new WeakReference<>(textToSpeech);
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: org.pbt.fasih.VoiceSelectorHelper.1
            @Override // java.lang.Runnable
            public void run() {
                if (activity.isFinishing()) {
                    return;
                }
                Spinner spinner = (Spinner) activity.findViewById(R.id.voice);
                if (spinner != null) {
                    VoiceSelectorHelper.setup(activity, spinner, textToSpeech);
                }
                if (textToSpeech != null) {
                    VoiceSelectorHelper.updateVoice(textToSpeech, activity);
                }
            }
        });
    }

    private static void updatePrimaryVoiceLabel(Activity activity, Spinner spinner, boolean z2) {
        int i2 = z2 ? R.string.select_primary_voice_title : R.string.select_voice_title;
        TextView textView = (TextView) activity.findViewById(R.id.tv_primary_voice_label);
        if (textView != null) {
            textView.setText(i2);
        }
        if (spinner != null) {
            spinner.setContentDescription(activity.getString(i2));
        }
    }

    private static void bindPrimarySpinner(final Activity activity, Spinner spinner, final TextToSpeech textToSpeech) {
        final List<VoiceCatalog.InstalledVoice> installedArabicVoices = VoiceCatalog.getInstalledArabicVoices(activity);
        if (installedArabicVoices.isEmpty()) {
            return;
        }
        String[] strArr = new String[installedArabicVoices.size()];
        for (int i2 = 0; i2 < installedArabicVoices.size(); i2++) {
            strArr[i2] = installedArabicVoices.get(i2).displayName;
        }
        ArrayAdapter arrayAdapter = new ArrayAdapter(activity, android.R.layout.simple_spinner_item, strArr);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setOnItemSelectedListener(null);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        String strResolveVoice = resolveVoice(activity, null);
        int i3 = 0;
        while (i3 < installedArabicVoices.size()) {
            if (!installedArabicVoices.get(i3).engineName.equalsIgnoreCase(strResolveVoice)) {
                i3++;
            } else {
                spinner.setSelection(i3, false);
                spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: org.pbt.fasih.VoiceSelectorHelper.2
                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                        if (i4 < 0 || i4 >= installedArabicVoices.size()) {
                            return;
                        }
                        String str = ((VoiceCatalog.InstalledVoice) installedArabicVoices.get(i4)).engineName;
                        try {
                            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
                            if (!str.equalsIgnoreCase(defaultSharedPreferences.getString(VoiceSelectorHelper.PREF_PRIMARY_VOICE, ""))) {
                                defaultSharedPreferences.edit().putString(VoiceSelectorHelper.PREF_PRIMARY_VOICE, str).commit();
                                Activity activity2 = activity;
                                Intent intent = new Intent(RHVoiceService.ACTION_CONFIG_CHANGE);
                                p011e0.c.a(activity2).b(intent);
                                activity2.sendBroadcast(intent);
                            }
                        } catch (Throwable th) {
                        }
                        if (textToSpeech != null) {
                            VoiceSelectorHelper.updateVoice(textToSpeech, activity);
                        }
                    }

                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
            }
        }
        i3 = 0;
        spinner.setSelection(i3, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: org.pbt.fasih.VoiceSelectorHelper.2
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                if (i4 < 0 || i4 >= installedArabicVoices.size()) {
                    return;
                }
                String str = ((VoiceCatalog.InstalledVoice) installedArabicVoices.get(i4)).engineName;
                try {
                    SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
                    if (!str.equalsIgnoreCase(defaultSharedPreferences.getString(VoiceSelectorHelper.PREF_PRIMARY_VOICE, ""))) {
                        defaultSharedPreferences.edit().putString(VoiceSelectorHelper.PREF_PRIMARY_VOICE, str).commit();
                        Activity activity2 = activity;
                        Intent intent = new Intent(RHVoiceService.ACTION_CONFIG_CHANGE);
                        p011e0.c.a(activity2).b(intent);
                        activity2.sendBroadcast(intent);
                    }
                } catch (Throwable th) {
                }
                if (textToSpeech != null) {
                    VoiceSelectorHelper.updateVoice(textToSpeech, activity);
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
    }

    private static void setupSecondary(final Activity activity) {
        Spinner spinner = (Spinner) activity.findViewById(R.id.spinner_secondary_voice);
        if (spinner == null) {
            return;
        }
        final List<SecondaryVoiceEntry> installedSecondaryVoices = getInstalledSecondaryVoices(activity);
        String[] strArr = new String[installedSecondaryVoices.size()];
        for (int i2 = 0; i2 < installedSecondaryVoices.size(); i2++) {
            strArr[i2] = installedSecondaryVoices.get(i2).displayName;
        }
        ArrayAdapter arrayAdapter = new ArrayAdapter(activity, android.R.layout.simple_spinner_item, strArr);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setOnItemSelectedListener(null);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        if (installedSecondaryVoices.isEmpty()) {
            return;
        }
        String strResolveSecondaryVoice = resolveSecondaryVoice(activity);
        int i3 = 0;
        while (i3 < installedSecondaryVoices.size()) {
            if (!installedSecondaryVoices.get(i3).engineName.equalsIgnoreCase(strResolveSecondaryVoice)) {
                i3++;
            } else {
                spinner.setSelection(i3, false);
                spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: org.pbt.fasih.VoiceSelectorHelper.3
                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                        if (i4 >= 0 && i4 < installedSecondaryVoices.size()) {
                            try {
                                String str = ((SecondaryVoiceEntry) installedSecondaryVoices.get(i4)).engineName;
                                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
                                if (!str.equalsIgnoreCase(defaultSharedPreferences.getString(VoiceSelectorHelper.PREF_SECONDARY_VOICE, ""))) {
                                    defaultSharedPreferences.edit().putString(VoiceSelectorHelper.PREF_SECONDARY_VOICE, str).commit();
                                    Activity activity2 = activity;
                                    Intent intent = new Intent(RHVoiceService.ACTION_CONFIG_CHANGE);
                                    p011e0.c.a(activity2).b(intent);
                                    activity2.sendBroadcast(intent);
                                }
                            } catch (Throwable th) {
                            }
                        }
                    }

                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
            }
        }
        i3 = 0;
        spinner.setSelection(i3, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: org.pbt.fasih.VoiceSelectorHelper.3
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                if (i4 >= 0 && i4 < installedSecondaryVoices.size()) {
                    try {
                        String str = ((SecondaryVoiceEntry) installedSecondaryVoices.get(i4)).engineName;
                        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
                        if (!str.equalsIgnoreCase(defaultSharedPreferences.getString(VoiceSelectorHelper.PREF_SECONDARY_VOICE, ""))) {
                            defaultSharedPreferences.edit().putString(VoiceSelectorHelper.PREF_SECONDARY_VOICE, str).commit();
                            Activity activity2 = activity;
                            Intent intent = new Intent(RHVoiceService.ACTION_CONFIG_CHANGE);
                            p011e0.c.a(activity2).b(intent);
                            activity2.sendBroadcast(intent);
                        }
                    } catch (Throwable th) {
                    }
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
    }

    public static void updateVoice(TextToSpeech textToSpeech, Context context) {
        if (textToSpeech == null || context == null) {
            return;
        }
        try {
            String strResolveVoice = resolveVoice(context, null);
            Set<Voice> voices = textToSpeech.getVoices();
            if (voices != null) {
                for (Voice voice : voices) {
                    if (strResolveVoice.equalsIgnoreCase(voice.getName())) {
                        textToSpeech.setVoice(voice);
                        return;
                    }
                }
            }
        } catch (Throwable th) {
        }
    }
}
