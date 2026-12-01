package org.pbt.fasih;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.FileProvider;
import androidx.fragment.app.E;
import androidx.recyclerview.widget.D;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.c0;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import androidx.appcompat.app.AppCompatActivity;
import p013f.C0115f;
import p013f.DialogC0119j;
import p031m.InterfaceC0309d1;

/* JADX INFO: loaded from: classes.dex */
public class DictionaryActivity extends AppCompatActivity implements DictionaryItemActions {
    private static final String TAG = "DictionaryActivity";
    private EntryAdapter adapter;
    private DictionaryManager.UserDict dictionary;
    private RecyclerView rvEntries;
    private TextToSpeech tts;
    private TextView tvEmpty;
    private String currentSearchQuery = "";
    private List<DictionaryManager.IndexedUserEntry> displayedEntries = new ArrayList();
    private final androidx.activity.result.c importLauncher = registerForActivityResult(new E(2), new h(this));

    public static class EntryAdapter extends D {
        private List<DictionaryManager.IndexedUserEntry> items = new ArrayList();
        private final OnItemLongClickListener listener;

        public static class VH extends c0 {
            final TextView tvOriginal;
            final TextView tvReplacement;

            public VH(View view, OnItemLongClickListener onItemLongClickListener) {
                super(view);
                this.tvOriginal = (TextView) view.findViewById(R.id.tv_original);
                this.tvReplacement = (TextView) view.findViewById(R.id.tv_replacement);
                DictionaryItemHelper.bindViewHolder(view, this, onItemLongClickListener);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ boolean lambda$new$0(OnItemLongClickListener onItemLongClickListener, View view) {
                int adapterPosition = getAdapterPosition();
                if (adapterPosition == -1 || onItemLongClickListener == null) {
                    return false;
                }
                onItemLongClickListener.onItemLongClick(adapterPosition);
                return true;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public /* synthetic */ void lambda$new$1(OnItemLongClickListener onItemLongClickListener, View view) {
                int adapterPosition = getAdapterPosition();
                if (adapterPosition == -1 || onItemLongClickListener == null) {
                    return;
                }
                onItemLongClickListener.onItemLongClick(adapterPosition);
            }
        }

        public EntryAdapter(OnItemLongClickListener onItemLongClickListener) {
            this.listener = onItemLongClickListener;
        }

        @Override // androidx.recyclerview.widget.D
        public int getItemCount() {
            return this.items.size();
        }

        public void submitList(List<DictionaryManager.IndexedUserEntry> list) {
            this.items = new ArrayList(list);
            notifyDataSetChanged();
        }

        @Override // androidx.recyclerview.widget.D
        public void onBindViewHolder(VH vh, int i2) {
            DictionaryManager.UserEntry entry = this.items.get(i2).getEntry();
            vh.tvOriginal.setText(entry.getOriginal());
            vh.tvReplacement.setText("← " + entry.getReplacement());
        }

        @Override // androidx.recyclerview.widget.D
        public VH onCreateViewHolder(ViewGroup viewGroup, int i2) {
            return new VH(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_dictionary_entry, viewGroup, false), this.listener);
        }
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(int i2);
    }

    private void confirmDeleteAll() {
        if (this.dictionary.getAll().isEmpty()) {
            Toast.makeText(this, R.string.dict_export_empty, 0).show();
            return;
        }
        W0.b bVar = new W0.b(this);
        C0115f c0115f = bVar.f3294a;
        c0115f.f3250d = c0115f.f3247a.getText(R.string.dict_delete_all);
        c0115f.f3252f = c0115f.f3247a.getText(R.string.dict_delete_all_confirm);
        bVar.b(R.string.dict_delete, new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.e
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                this.f5387a.lambda$confirmDeleteAll$4(dialogInterface, i2);
            }
        }).a().create().show();
    }

    private void exportDictionary() {
        File file = this.dictionary.getFile();
        if (file == null || !file.exists() || file.length() == 0) {
            Toast.makeText(this, R.string.dict_export_empty, 0).show();
            return;
        }
        if (this.dictionary.getAll().isEmpty()) {
            Toast.makeText(this, R.string.dict_export_empty, 0).show();
            return;
        }
        try {
            Uri uriD = FileProvider.d(this, getApplicationContext().getPackageName() + ".fileprovider", file);
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("application/json");
            intent.putExtra("android.intent.extra.STREAM", uriD);
            intent.addFlags(1);
            startActivity(Intent.createChooser(intent, getString(R.string.dict_export)));
        } catch (Exception e2) {
            Log.e(TAG, "Export failed", e2);
            Toast.makeText(this, R.string.dict_import_fail, 0).show();
        }
    }

    private void handleImportUri(Uri uri) {
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
            try {
                if (inputStreamOpenInputStream == null) {
                    speakError();
                    if (inputStreamOpenInputStream == null) {
                        return;
                    }
                } else if (this.dictionary.importEntries(inputStreamOpenInputStream) < 0) {
                    speakError();
                } else {
                    refreshList();
                    notifyDictionaryChanged();
                    Toast.makeText(this, R.string.dict_import_success, 0).show();
                }
                inputStreamOpenInputStream.close();
            } catch (Throwable th) {
                if (inputStreamOpenInputStream != null) {
                    try {
                        inputStreamOpenInputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Exception e2) {
            Log.e(TAG, "Import failed", e2);
            speakError();
        }
    }

    private void handleIncomingIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        String action = intent.getAction();
        Uri data = intent.getData();
        if (!"android.intent.action.VIEW".equals(action) || data == null) {
            return;
        }
        handleImportUri(data);
        intent.setAction(null);
        intent.setData(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$confirmDeleteAll$4(DialogInterface dialogInterface, int i2) {
        this.dictionary.clearAll();
        refreshList();
        notifyDictionaryChanged();
        Toast.makeText(this, R.string.dict_cleared, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void lambda$new$0(androidx.activity.result.a aVar) {
        Intent intent;
        Uri data;
        if (aVar.f1232a != -1 || (intent = aVar.f1233b) == null || (data = intent.getData()) == null) {
            return;
        }
        handleImportUri(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$onCreate$1(int i2) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$2(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$3(View view) {
        showAddDialog();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showAddDialog$5(TextInputEditText textInputEditText, TextInputEditText textInputEditText2, DialogInterface dialogInterface, int i2) {
        if (VoiceCustomizationHelper.tryAddEntry(this, this.dictionary, textInputEditText.getText() != null ? textInputEditText.getText().toString().trim() : "", textInputEditText2.getText() != null ? textInputEditText2.getText().toString().trim() : "")) {
            refreshList();
            notifyDictionaryChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showEditDialog$6(TextInputEditText textInputEditText, TextInputEditText textInputEditText2, int i2, DialogInterface dialogInterface, int i3) {
        if (VoiceCustomizationHelper.tryUpdateEntry(this, this.dictionary, i2, textInputEditText.getText() != null ? textInputEditText.getText().toString().trim() : "", textInputEditText2.getText() != null ? textInputEditText2.getText().toString().trim() : "")) {
            refreshList();
            notifyDictionaryChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showEntryOptionsDialog$7(int i2, DictionaryManager.UserEntry userEntry, DialogInterface dialogInterface, int i3) {
        if (i3 == 0) {
            showEditDialog(i2, userEntry);
        } else if (i3 == 1) {
            this.dictionary.delete(i2);
            refreshList();
            notifyDictionaryChanged();
        }
    }

    private void notifyDictionaryChanged() {
        try {
            p011e0.c.a(this).b(new Intent(RHVoiceService.ACTION_CONFIG_CHANGE));
        } catch (Exception unused) {
        }
    }

    private void openImportPicker() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("application/json");
        intent.putExtra("android.intent.extra.MIME_TYPES", new String[]{"application/json", "application/octet-stream", "text/plain"});
        try {
            this.importLauncher.a(intent);
        } catch (Exception e2) {
            Log.e(TAG, "Cannot open file picker", e2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshList() {
        DictionaryManager.UserDict userDict = this.dictionary;
        String str = this.currentSearchQuery;
        if (str == null) {
            str = "";
        }
        List<DictionaryManager.IndexedUserEntry> listSearch = userDict.search(str);
        this.displayedEntries = listSearch;
        this.adapter.submitList(listSearch);
        if (this.displayedEntries.isEmpty()) {
            this.rvEntries.setVisibility(8);
            this.tvEmpty.setVisibility(0);
        } else {
            this.rvEntries.setVisibility(0);
            this.tvEmpty.setVisibility(8);
        }
    }

    private void showAddDialog() {
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_dictionary_entry, (ViewGroup) null);
        TextInputEditText textInputEditText = (TextInputEditText) viewInflate.findViewById(R.id.et_original);
        TextInputEditText textInputEditText2 = (TextInputEditText) viewInflate.findViewById(R.id.et_replacement);
        W0.b bVar = new W0.b(this);
        C0115f c0115f = bVar.f3294a;
        c0115f.f3250d = c0115f.f3247a.getText(R.string.dict_add);
        DialogC0119j dialogC0119jCreate = bVar.d(viewInflate).b(R.string.dict_save, null).a().create();
        dialogC0119jCreate.show();
        DictionaryDialogHelper.bindAddSave(this, dialogC0119jCreate, textInputEditText, textInputEditText2, this.dictionary);
    }

    private void showEditDialog(int i2, DictionaryManager.UserEntry userEntry) {
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_dictionary_entry, (ViewGroup) null);
        TextInputEditText textInputEditText = (TextInputEditText) viewInflate.findViewById(R.id.et_original);
        TextInputEditText textInputEditText2 = (TextInputEditText) viewInflate.findViewById(R.id.et_replacement);
        textInputEditText.setText(userEntry.getOriginal());
        textInputEditText2.setText(userEntry.getReplacement());
        W0.b bVar = new W0.b(this);
        C0115f c0115f = bVar.f3294a;
        c0115f.f3250d = c0115f.f3247a.getText(R.string.dict_edit);
        DialogC0119j dialogC0119jCreate = bVar.d(viewInflate).b(R.string.dict_save, null).a().create();
        dialogC0119jCreate.show();
        DictionaryDialogHelper.bindEditSave(this, dialogC0119jCreate, textInputEditText, textInputEditText2, this.dictionary, i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showEntryOptionsDialog(int i2) {
        if (i2 < 0 || i2 >= this.displayedEntries.size()) {
            return;
        }
        DictionaryManager.IndexedUserEntry indexedUserEntry = this.displayedEntries.get(i2);
        final int index = indexedUserEntry.getIndex();
        final DictionaryManager.UserEntry entry = indexedUserEntry.getEntry();
        CharSequence[] charSequenceArr = {getString(R.string.dict_edit), getString(R.string.dict_delete)};
        W0.b bVarC = new W0.b(this).c(entry.getOriginal());
        DialogInterface.OnClickListener onClickListener = new DialogInterface.OnClickListener() { // from class: org.pbt.fasih.j
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                this.f5395a.lambda$showEntryOptionsDialog$7(index, entry, dialogInterface, i3);
            }
        };
        C0115f c0115f = bVarC.f3294a;
        c0115f.f3257l = charSequenceArr;
        c0115f.f3259n = onClickListener;
        bVarC.a().create().show();
    }

    private void speakError() {
        String string = getString(R.string.dict_import_fail);
        Toast.makeText(this, string, 1).show();
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.speak(string, 0, null, "dict_import_error");
        }
    }

    @Override // org.pbt.fasih.DictionaryItemActions
    public void deleteAt(int i2) {
        if (i2 < 0 || i2 >= this.displayedEntries.size()) {
            return;
        }
        this.dictionary.delete(this.displayedEntries.get(i2).getIndex());
        refreshList();
        notifyDictionaryChanged();
        Toast.makeText(this, R.string.dict_deleted, 0).show();
    }

    @Override // org.pbt.fasih.DictionaryItemActions
    public void editAt(int i2) {
        if (i2 < 0 || i2 >= this.displayedEntries.size()) {
            return;
        }
        DictionaryManager.IndexedUserEntry indexedUserEntry = this.displayedEntries.get(i2);
        showEditDialog(indexedUserEntry.getIndex(), indexedUserEntry.getEntry());
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_dictionary);
        this.dictionary = new DictionaryManager.UserDict(this);
        this.tts = new TextToSpeech(this, new f());
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.dictionary_toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().m(true);
            }
            materialToolbar.setNavigationOnClickListener(new g(this, 0));
        }
        this.rvEntries = (RecyclerView) findViewById(R.id.rv_entries);
        this.tvEmpty = (TextView) findViewById(R.id.tv_empty);
        MaterialButton materialButton = (MaterialButton) findViewById(R.id.btn_add_entry);
        this.adapter = new EntryAdapter(new h(this));
        this.rvEntries.setLayoutManager(new LinearLayoutManager(1));
        this.rvEntries.setAdapter(this.adapter);
        if (materialButton != null) {
            materialButton.setOnClickListener(new g(this, 1));
        }
        refreshList();
        handleIncomingIntent(getIntent());
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        SearchView searchView;
        getMenuInflater().inflate(R.menu.dictionary_options, menu);
        MenuItem menuItemFindItem = menu.findItem(R.id.action_search);
        if (menuItemFindItem == null || (searchView = (SearchView) menuItemFindItem.getActionView()) == null) {
            return true;
        }
        searchView.setQueryHint(getString(R.string.dict_search_hint));
        searchView.setOnQueryTextListener(new InterfaceC0309d1() { // from class: org.pbt.fasih.DictionaryActivity.1
            @Override // p031m.InterfaceC0309d1
            public boolean onQueryTextChange(String str) {
                DictionaryActivity.this.currentSearchQuery = str != null ? str.trim() : "";
                DictionaryActivity.this.refreshList();
                return true;
            }

            @Override // p031m.InterfaceC0309d1
            public boolean onQueryTextSubmit(String str) {
                DictionaryActivity.this.currentSearchQuery = str != null ? str.trim() : "";
                DictionaryActivity.this.refreshList();
                return true;
            }
        });
        menuItemFindItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() { // from class: org.pbt.fasih.DictionaryActivity.2
            @Override // android.view.MenuItem.OnActionExpandListener
            public boolean onMenuItemActionCollapse(MenuItem menuItem) {
                DictionaryActivity.this.currentSearchQuery = "";
                DictionaryActivity.this.refreshList();
                return true;
            }

            @Override // android.view.MenuItem.OnActionExpandListener
            public boolean onMenuItemActionExpand(MenuItem menuItem) {
                return true;
            }
        });
        return true;
    }

    @Override // p013f.AppCompatActivity, androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onDestroy() {
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.stop();
            this.tts.shutdown();
        }
        super.onDestroy();
    }

    public void onDictionarySaved() {
        refreshList();
        notifyDictionaryChanged();
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, android.app.Activity
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_export) {
            exportDictionary();
            return true;
        }
        if (itemId == R.id.action_import) {
            openImportPicker();
            return true;
        }
        if (itemId != R.id.action_delete_all) {
            return super.onOptionsItemSelected(menuItem);
        }
        confirmDeleteAll();
        return true;
    }
}
