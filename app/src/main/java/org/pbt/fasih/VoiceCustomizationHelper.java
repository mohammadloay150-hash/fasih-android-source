package org.pbt.fasih;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class VoiceCustomizationHelper {

    private static final class VoiceOption {
        final String key;
        final String label;

        VoiceOption(String str, String str2) {
            this.key = str;
            this.label = str2;
        }
    }

    private static final class EmojisCardListener implements View.OnClickListener {
        private final Activity activity;

        EmojisCardListener(Activity activity) {
            this.activity = activity;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            VoiceCustomizationHelper.showEmojisDialog(this.activity);
        }
    }

    private static final class NumbersCardListener implements View.OnClickListener {
        private final Activity activity;

        NumbersCardListener(Activity activity) {
            this.activity = activity;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            VoiceCustomizationHelper.showNumbersDialog(this.activity);
        }
    }

    public static void syncSettings(Context context) {
    }

    public static double calculatePrimaryRate(Context context, double d2, double d3) {
        boolean z2 = true;
        if (context != null) {
            try {
                z2 = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("allow_screen_reader_rate_pitch", true);
            } catch (Throwable th) {
            }
        }
        if (z2) {
            d2 = d3;
        }
        if (d2 < 0.2d) {
            d2 = 0.2d;
        }
        if (d2 > 8.0d) {
            return 8.0d;
        }
        return d2;
    }

    public static double calculatePrimaryPitch(Context context, double d2, double d3) {
        boolean z2 = true;
        if (context != null) {
            try {
                z2 = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("allow_screen_reader_rate_pitch", true);
            } catch (Throwable th) {
            }
        }
        if (z2) {
            d2 = d3;
        }
        if (d2 < 0.3d) {
            d2 = 0.3d;
        }
        if (d2 > 2.5d) {
            return 2.5d;
        }
        return d2;
    }

    public static String formatNumber(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return LeadingZeroHelper.formatCardinalPreservingLeadingZeros(ArabicTextNormalizer.foldDigits(str));
    }

    public static String formatEnglishDigitsIfNeeded(String str) {
        if (str == null) {
            return null;
        }
        return ArabicTextNormalizer.foldDigits(str);
    }

    public static boolean tryAddEntry(Context context, DictionaryManager.UserDict userDict, String str, String str2) {
        String strTrim = str != null ? str.trim() : "";
        String strTrim2 = str2 != null ? str2.trim() : "";
        if (strTrim.isEmpty() || strTrim2.isEmpty()) {
            if (context != null) {
                Toast.makeText(context, R.string.dict_err_empty_fields, 0).show();
            }
            return false;
        }
        if (strTrim.equals(strTrim2)) {
            if (context != null) {
                Toast.makeText(context, R.string.dict_err_same_text, 0).show();
            }
            return false;
        }
        if (userDict != null) {
            String strNormalizeForDuplicateCheck = UserDictEngine.normalizeForDuplicateCheck(strTrim);
            List<DictionaryManager.UserEntry> all = userDict.getAll();
            if (all != null) {
                for (int i2 = 0; i2 < all.size(); i2++) {
                    DictionaryManager.UserEntry userEntry = all.get(i2);
                    if (userEntry != null) {
                        String strNormalizeForDuplicateCheck2 = UserDictEngine.normalizeForDuplicateCheck(userEntry.getOriginal());
                        if (strTrim.equals(userEntry.getOriginal()) || (!strNormalizeForDuplicateCheck.isEmpty() && strNormalizeForDuplicateCheck.equals(strNormalizeForDuplicateCheck2))) {
                            if (context != null) {
                                Toast.makeText(context, R.string.dict_err_duplicate, 0).show();
                            }
                            return false;
                        }
                    }
                }
            }
            userDict.add(strTrim, strTrim2);
            return true;
        }
        return true;
    }

    public static boolean tryUpdateEntry(Context context, DictionaryManager.UserDict userDict, int i2, String str, String str2) {
        DictionaryManager.UserEntry userEntry;
        String strTrim = str != null ? str.trim() : "";
        String strTrim2 = str2 != null ? str2.trim() : "";
        if (strTrim.isEmpty() || strTrim2.isEmpty()) {
            if (context != null) {
                Toast.makeText(context, R.string.dict_err_empty_fields, 0).show();
            }
            return false;
        }
        if (strTrim.equals(strTrim2)) {
            if (context != null) {
                Toast.makeText(context, R.string.dict_err_same_text, 0).show();
            }
            return false;
        }
        if (userDict != null) {
            String strNormalizeForDuplicateCheck = UserDictEngine.normalizeForDuplicateCheck(strTrim);
            List<DictionaryManager.UserEntry> all = userDict.getAll();
            if (all != null) {
                for (int i3 = 0; i3 < all.size(); i3++) {
                    if (i3 != i2 && (userEntry = all.get(i3)) != null) {
                        String strNormalizeForDuplicateCheck2 = UserDictEngine.normalizeForDuplicateCheck(userEntry.getOriginal());
                        if (strTrim.equals(userEntry.getOriginal()) || (!strNormalizeForDuplicateCheck.isEmpty() && strNormalizeForDuplicateCheck.equals(strNormalizeForDuplicateCheck2))) {
                            if (context != null) {
                                Toast.makeText(context, R.string.dict_err_duplicate, 0).show();
                            }
                            return false;
                        }
                    }
                }
            }
            userDict.update(i2, strTrim, strTrim2);
            return true;
        }
        return true;
    }

    private static List<VoiceOption> buildVoiceOptions(Context context) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new VoiceOption("context_auto", context != null ? context.getString(R.string.voice_context_auto) : "Read according to text context (default)"));
        if (context != null) {
            List<VoiceCatalog.InstalledVoice> installedAllVoices = VoiceCatalog.getInstalledAllVoices(context);
            for (int i2 = 0; i2 < installedAllVoices.size(); i2++) {
                VoiceCatalog.InstalledVoice installedVoice = installedAllVoices.get(i2);
                arrayList.add(new VoiceOption(installedVoice.engineName, installedVoice.displayWithLanguage));
            }
        }
        return arrayList;
    }

    public static String getDisplayName(Context context, String str) {
        List<VoiceOption> listBuildVoiceOptions = buildVoiceOptions(context);
        if (str != null && !"context_auto".equalsIgnoreCase(str)) {
            for (int i2 = 1; i2 < listBuildVoiceOptions.size(); i2++) {
                if (listBuildVoiceOptions.get(i2).key.equalsIgnoreCase(str)) {
                    return listBuildVoiceOptions.get(i2).label;
                }
            }
        }
        return listBuildVoiceOptions.get(0).label;
    }

    public static String getDisplayName(String str) {
        return getDisplayName(null, str);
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
        View viewFindViewById = activity.findViewById(R.id.card_numbers_voice);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(new NumbersCardListener(activity));
        }
        View viewFindViewById2 = activity.findViewById(R.id.card_emojis_voice);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setOnClickListener(new EmojisCardListener(activity));
        }
        updateUi(activity);
    }

    private static View buildNoteHeader(Activity activity, int i2, int i3) {
        View viewInflate = LayoutInflater.from(activity).inflate(R.layout.dialog_note_header, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_dialog_note_title);
        if (textView != null) {
            textView.setText(i2);
        }
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.tv_dialog_note_body);
        if (textView2 != null) {
            textView2.setText(i3);
        }
        return viewInflate;
    }

    public static void showEmojisDialog(final Activity activity) {
        if (activity == null) {
            return;
        }
        final List<VoiceOption> listBuildVoiceOptions = buildVoiceOptions(activity);
        String string = PreferenceManager.getDefaultSharedPreferences(activity).getString("voice_for_emojis", "context_auto");
        CharSequence[] charSequenceArr = new CharSequence[listBuildVoiceOptions.size()];
        int i2 = 0;
        for (int i3 = 0; i3 < listBuildVoiceOptions.size(); i3++) {
            charSequenceArr[i3] = listBuildVoiceOptions.get(i3).label;
            if (listBuildVoiceOptions.get(i3).key.equalsIgnoreCase(string)) {
                i2 = i3;
            }
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setCustomTitle(buildNoteHeader(activity, R.string.emojis_voice_title, R.string.emoji_voice_dialog_note));
        builder.setSingleChoiceItems(charSequenceArr, i2, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.VoiceCustomizationHelper.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i4) {
                if (i4 >= 0 && i4 < listBuildVoiceOptions.size()) {
                    PreferenceManager.getDefaultSharedPreferences(activity).edit().putString("voice_for_emojis", ((VoiceOption) listBuildVoiceOptions.get(i4)).key).apply();
                    VoiceCustomizationHelper.updateUi(activity);
                    VoiceCustomizationHelper.notifyChange(activity);
                }
                if (dialogInterface != null) {
                    dialogInterface.dismiss();
                }
            }
        });
        builder.setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null);
        builder.show();
    }

    public static void showNumbersDialog(final Activity activity) {
        if (activity == null) {
            return;
        }
        final List<VoiceOption> listBuildVoiceOptions = buildVoiceOptions(activity);
        String string = PreferenceManager.getDefaultSharedPreferences(activity).getString("voice_for_numbers", "context_auto");
        CharSequence[] charSequenceArr = new CharSequence[listBuildVoiceOptions.size()];
        int i2 = 0;
        for (int i3 = 0; i3 < listBuildVoiceOptions.size(); i3++) {
            charSequenceArr[i3] = listBuildVoiceOptions.get(i3).label;
            if (listBuildVoiceOptions.get(i3).key.equalsIgnoreCase(string)) {
                i2 = i3;
            }
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(R.string.numbers_voice_title);
        builder.setSingleChoiceItems(charSequenceArr, i2, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.VoiceCustomizationHelper.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i4) {
                if (i4 >= 0 && i4 < listBuildVoiceOptions.size()) {
                    PreferenceManager.getDefaultSharedPreferences(activity).edit().putString("voice_for_numbers", ((VoiceOption) listBuildVoiceOptions.get(i4)).key).apply();
                    VoiceCustomizationHelper.updateUi(activity);
                    VoiceCustomizationHelper.notifyChange(activity);
                }
                if (dialogInterface != null) {
                    dialogInterface.dismiss();
                }
            }
        });
        builder.setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null);
        builder.show();
    }

    public static void updateUi(Activity activity) {
        if (activity == null) {
            return;
        }
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        boolean z2 = defaultSharedPreferences.getBoolean(DictionaryManager.PREF_READ_EMOJIS, true);
        View viewFindViewById = activity.findViewById(R.id.card_emojis_voice);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(z2 ? 0 : 8);
        }
        String str = activity.getString(R.string.numbers_voice_title) + ": " + getDisplayName(activity, defaultSharedPreferences.getString("voice_for_numbers", "context_auto"));
        TextView textView = (TextView) activity.findViewById(R.id.tv_numbers_voice_title);
        if (textView != null) {
            textView.setText(str);
        }
        String str2 = activity.getString(R.string.emojis_voice_title) + ": " + getDisplayName(activity, defaultSharedPreferences.getString("voice_for_emojis", "context_auto"));
        TextView textView2 = (TextView) activity.findViewById(R.id.tv_emojis_voice_title);
        if (textView2 != null) {
            textView2.setText(str2);
        }
    }
}
