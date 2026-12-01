package org.pbt.fasih;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import com.planetblindtech.barq.barq;

/* JADX INFO: loaded from: classes.dex */
public final class DiacritizerModelHelper {
    public static final String MODEL_BARQ = "barq";
    public static final String MODEL_RAWI = "rawi";
    public static final String PREF_DIACRITIZER_MODEL = "diacritizer_model";
    private static final String TAG = "ArabicDiacritizer";

    private DiacritizerModelHelper() {
    }

    public static String getSelectedModel(Context context) {
        if (context == null) {
            return MODEL_RAWI;
        }
        try {
            Context applicationContext = context.getApplicationContext();
            if (applicationContext != null) {
                context = applicationContext;
            }
            String string = PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_DIACRITIZER_MODEL, MODEL_RAWI);
            return (string == null || !MODEL_BARQ.equalsIgnoreCase(string.trim())) ? MODEL_RAWI : MODEL_BARQ;
        } catch (Throwable th) {
        }
    }

    public static boolean isBarqSelected(Context context) {
        return MODEL_BARQ.equals(getSelectedModel(context));
    }

    public static String makeCacheKey(Context context, String str) {
        return getSelectedModel(context) + ":" + str;
    }

    public static void setupModelSpinner(final Activity activity, Spinner spinner, int i2, int i3) {
        if (activity == null || spinner == null) {
            return;
        }
        ArrayAdapter arrayAdapter = new ArrayAdapter(activity, android.R.layout.simple_spinner_item, new String[]{activity.getString(i2), activity.getString(i3)});
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setOnItemSelectedListener(null);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        spinner.setSelection(isBarqSelected(activity) ? 1 : 0, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: org.pbt.fasih.DiacritizerModelHelper.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                String str = i4 == 1 ? DiacritizerModelHelper.MODEL_BARQ : DiacritizerModelHelper.MODEL_RAWI;
                try {
                    SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
                    if (!str.equalsIgnoreCase(defaultSharedPreferences.getString(DiacritizerModelHelper.PREF_DIACRITIZER_MODEL, DiacritizerModelHelper.MODEL_RAWI))) {
                        defaultSharedPreferences.edit().putString(DiacritizerModelHelper.PREF_DIACRITIZER_MODEL, str).commit();
                        PreprocessingSettingsHelper.notifyChange(activity);
                    }
                } catch (Throwable th) {
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
    }

    public static barq loadBarq(Context context) {
        if (context == null) {
            return null;
        }
        try {
            Context applicationContext = context.getApplicationContext();
            if (applicationContext != null) {
                context = applicationContext;
            }
            barq barqVarFromAssets = barq.fromAssets(context);
            if (barqVarFromAssets != null && barqVarFromAssets.isOpen()) {
                Log.i(TAG, "Barq Diacritizer loaded successfully (vocab=" + barqVarFromAssets.getVocabSize() + ", neural=" + barqVarFromAssets.hasNeuralIrab() + ")");
                return barqVarFromAssets;
            }
        } catch (Throwable th) {
            Log.e(TAG, "Error loading Barq diacritizer", th);
        }
        return null;
    }

    public static void closeBarq(barq barqVar) {
        if (barqVar != null) {
            try {
                barqVar.close();
            } catch (Throwable th) {
                Log.w(TAG, "Error releasing Barq resources", th);
            }
        }
    }

    public static boolean isBarqOpen(barq barqVar) {
        if (barqVar != null) {
            try {
                return barqVar.isOpen();
            } catch (Throwable th) {
                return false;
            }
        }
        return false;
    }

    public static String diacritizeBarq(barq barqVar, String str) {
        if (barqVar == null || str == null || str.isEmpty()) {
            return null;
        }
        try {
            return barqVar.diacritize(str);
        } catch (Throwable th) {
            Log.e(TAG, "Error during Barq diacritization", th);
            return null;
        }
    }
}
