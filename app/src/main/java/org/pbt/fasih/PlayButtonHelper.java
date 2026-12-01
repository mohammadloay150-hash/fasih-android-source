package org.pbt.fasih;

import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: classes.dex */
public final class PlayButtonHelper {
    private static final int COLOR_DISABLED_BG = -13418155;
    private static final int COLOR_DISABLED_ON = -7035976;
    private static final int COLOR_PRIMARY_BG = -13058568;
    private static final int COLOR_PRIMARY_ON = -15788246;
    private static final int COLOR_STOP_BG = -1096636;
    private static final int COLOR_STOP_ON = -1;
    private static final int[][] BUTTON_STATES = {new int[]{-16842910}, new int[0]};
    private static final Map<View, Boolean> SPEAKING_MAP = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<View, EditText> EDIT_MAP = Collections.synchronizedMap(new WeakHashMap());

    private PlayButtonHelper() {
    }

    private static void applyMaterialButtonColors(MaterialButton materialButton, boolean z2) {
        int i2 = z2 ? COLOR_STOP_BG : COLOR_PRIMARY_BG;
        int i3 = z2 ? COLOR_STOP_ON : COLOR_PRIMARY_ON;
        ColorStateList colorStateList = new ColorStateList(BUTTON_STATES, new int[]{COLOR_DISABLED_BG, i2});
        ColorStateList colorStateList2 = new ColorStateList(BUTTON_STATES, new int[]{COLOR_DISABLED_ON, i3});
        materialButton.setBackgroundTintList(colorStateList);
        materialButton.setTextColor(colorStateList2);
        materialButton.setIconTint(colorStateList2);
        materialButton.refreshDrawableState();
        materialButton.invalidate();
    }

    public static void forceToolbarWhiteTitle(Toolbar toolbar) {
        if (toolbar == null) {
            return;
        }
        toolbar.setTitleTextColor(COLOR_STOP_ON);
        int childCount = toolbar.getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = toolbar.getChildAt(i2);
            if (childAt instanceof TextView) {
                ((TextView) childAt).setTextColor(COLOR_STOP_ON);
            }
        }
    }

    public static void setup(final View view, EditText editText) {
        if (view == null || editText == null) {
            return;
        }
        EDIT_MAP.put(view, editText);
        SPEAKING_MAP.put(view, Boolean.FALSE);
        updateState(view, editText.getText(), false);
        editText.addTextChangedListener(new TextWatcher() { // from class: org.pbt.fasih.PlayButtonHelper.1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                PlayButtonHelper.updateState(view, editable, Boolean.TRUE.equals(PlayButtonHelper.SPEAKING_MAP.get(view)));
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
            }
        });
    }

    public static void syncState(View view, EditText editText, boolean z2) {
        if (view == null) {
            return;
        }
        if (editText != null) {
            EDIT_MAP.put(view, editText);
        }
        updateState(view, editText != null ? editText.getText() : null, z2);
    }

    public static void updateState(View view, CharSequence charSequence, boolean z2) {
        EditText editText;
        if (view == null) {
            return;
        }
        SPEAKING_MAP.put(view, Boolean.valueOf(z2));
        if (charSequence == null && !z2 && (editText = EDIT_MAP.get(view)) != null) {
            charSequence = editText.getText();
        }
        boolean z3 = true;
        boolean z4 = charSequence != null && charSequence.toString().trim().length() > 0;
        if (!z2 && !z4) {
            z3 = false;
        }
        view.setEnabled(z3);
        view.setClickable(z3);
        view.setAlpha(z3 ? 1.0f : 0.45f);
        if (view instanceof MaterialButton) {
            applyMaterialButtonColors((MaterialButton) view, z2);
        }
    }
}
