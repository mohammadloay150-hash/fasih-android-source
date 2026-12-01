package org.pbt.fasih;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.PopupMenu;
import androidx.recyclerview.widget.c0;

/* JADX INFO: loaded from: classes.dex */
public final class DictionaryItemHelper {
    private static final int MENU_DELETE = 2;
    private static final int MENU_EDIT = 1;

    private DictionaryItemHelper() {
    }

    public static void bindViewHolder(View view, final c0 c0Var, final DictionaryActivity.OnItemLongClickListener onItemLongClickListener) {
        if (view == null || c0Var == null) {
            return;
        }
        view.setOnClickListener(new View.OnClickListener() { // from class: org.pbt.fasih.DictionaryItemHelper.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                int adapterPosition = c0Var.getAdapterPosition();
                if (adapterPosition != -1) {
                    DictionaryItemHelper.performEdit(DictionaryItemHelper.resolveActions(view2.getContext()), onItemLongClickListener, adapterPosition);
                }
            }
        });
        view.setOnLongClickListener(new View.OnLongClickListener() { // from class: org.pbt.fasih.DictionaryItemHelper.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view2) {
                int adapterPosition = c0Var.getAdapterPosition();
                if (adapterPosition != -1) {
                    DictionaryItemHelper.showPopupMenu(view2, DictionaryItemHelper.resolveActions(view2.getContext()), onItemLongClickListener, adapterPosition);
                    return true;
                }
                return false;
            }
        });
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: org.pbt.fasih.DictionaryItemHelper.3
            @Override // android.view.View.AccessibilityDelegate
            public void onInitializeAccessibilityNodeInfo(View view2, AccessibilityNodeInfo accessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(view2, accessibilityNodeInfo);
                if (accessibilityNodeInfo != null) {
                    Context context = view2.getContext();
                    String string = context.getString(R.string.dict_edit);
                    String string2 = context.getString(R.string.dict_delete);
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(16, string));
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.tv_original, string));
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.tv_replacement, string2));
                }
            }

            @Override // android.view.View.AccessibilityDelegate
            public boolean performAccessibilityAction(View view2, int i2, Bundle bundle) {
                if (i2 == R.id.tv_original) {
                    int adapterPosition = c0Var.getAdapterPosition();
                    if (adapterPosition == -1) {
                        return false;
                    }
                    DictionaryItemHelper.performEdit(DictionaryItemHelper.resolveActions(view2.getContext()), onItemLongClickListener, adapterPosition);
                    return true;
                }
                if (i2 == R.id.tv_replacement) {
                    int adapterPosition2 = c0Var.getAdapterPosition();
                    if (adapterPosition2 == -1) {
                        return false;
                    }
                    DictionaryItemHelper.performDelete(DictionaryItemHelper.resolveActions(view2.getContext()), onItemLongClickListener, adapterPosition2);
                    return true;
                }
                return super.performAccessibilityAction(view2, i2, bundle);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static DictionaryItemActions resolveActions(Context context) {
        Object baseContext = context;
        while (baseContext instanceof ContextWrapper) {
            if (baseContext instanceof DictionaryItemActions) {
                return (DictionaryItemActions) baseContext;
            }
            baseContext = ((ContextWrapper) baseContext).getBaseContext();
        }
        if (baseContext instanceof DictionaryItemActions) {
            return (DictionaryItemActions) baseContext;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void performEdit(DictionaryItemActions dictionaryItemActions, DictionaryActivity.OnItemLongClickListener onItemLongClickListener, int i2) {
        if (dictionaryItemActions != null) {
            dictionaryItemActions.editAt(i2);
        } else if (onItemLongClickListener != null) {
            onItemLongClickListener.onItemLongClick(i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void performDelete(DictionaryItemActions dictionaryItemActions, DictionaryActivity.OnItemLongClickListener onItemLongClickListener, int i2) {
        if (dictionaryItemActions != null) {
            dictionaryItemActions.deleteAt(i2);
        } else if (onItemLongClickListener != null) {
            onItemLongClickListener.onItemLongClick(i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showPopupMenu(View view, final DictionaryItemActions dictionaryItemActions, final DictionaryActivity.OnItemLongClickListener onItemLongClickListener, final int i2) {
        PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
        Menu menu = popupMenu.getMenu();
        menu.add(0, 1, 0, R.string.dict_edit);
        menu.add(0, 2, 1, R.string.dict_delete);
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: org.pbt.fasih.DictionaryItemHelper.4
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem menuItem) {
                int itemId = menuItem.getItemId();
                if (itemId == 1) {
                    DictionaryItemHelper.performEdit(dictionaryItemActions, onItemLongClickListener, i2);
                    return true;
                }
                if (itemId == 2) {
                    DictionaryItemHelper.performDelete(dictionaryItemActions, onItemLongClickListener, i2);
                    return true;
                }
                return false;
            }
        });
        popupMenu.show();
    }
}
