package org.pbt.fasih;

import android.app.Dialog;
import android.view.View;
import android.widget.EditText;

/* JADX INFO: loaded from: classes.dex */
public final class DictionaryDialogHelper {
    private static final int BUTTON_POSITIVE_ID = 16908313;

    public static void bindAddSave(final DictionaryActivity dictionaryActivity, final Dialog dialog, final EditText editText, final EditText editText2, final DictionaryManager.UserDict userDict) {
        View viewFindViewById;
        if (dictionaryActivity == null || dialog == null || (viewFindViewById = dialog.findViewById(16908313)) == null) {
            return;
        }
        viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.DictionaryDialogHelper.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim;
                String strTrim2 = "";
                if (editText != null && editText.getText() != null) {
                    strTrim = editText.getText().toString().trim();
                } else {
                    strTrim = "";
                }
                if (editText2 != null && editText2.getText() != null) {
                    strTrim2 = editText2.getText().toString().trim();
                }
                if (VoiceCustomizationHelper.tryAddEntry(dictionaryActivity, userDict, strTrim, strTrim2)) {
                    try {
                        dictionaryActivity.getClass().getMethod("onDictionarySaved", new Class[0]).invoke(dictionaryActivity, new Object[0]);
                    } catch (Throwable th) {
                    }
                    dialog.dismiss();
                }
            }
        });
    }

    public static void bindEditSave(final DictionaryActivity dictionaryActivity, final Dialog dialog, final EditText editText, final EditText editText2, final DictionaryManager.UserDict userDict, final int i2) {
        View viewFindViewById;
        if (dictionaryActivity == null || dialog == null || (viewFindViewById = dialog.findViewById(16908313)) == null) {
            return;
        }
        viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.DictionaryDialogHelper.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim;
                String strTrim2 = "";
                if (editText != null && editText.getText() != null) {
                    strTrim = editText.getText().toString().trim();
                } else {
                    strTrim = "";
                }
                if (editText2 != null && editText2.getText() != null) {
                    strTrim2 = editText2.getText().toString().trim();
                }
                if (VoiceCustomizationHelper.tryUpdateEntry(dictionaryActivity, userDict, i2, strTrim, strTrim2)) {
                    try {
                        dictionaryActivity.getClass().getMethod("onDictionarySaved", new Class[0]).invoke(dictionaryActivity, new Object[0]);
                    } catch (Throwable th) {
                    }
                    dialog.dismiss();
                }
            }
        });
    }
}
