package org.pbt.fasih;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String UTTERANCE_ID = "rhvoice_utterance";
    private MaterialButton btnPlay;
    private TextInputEditText textInput;
    private TextToSpeech tts;
    private boolean ttsInitialized = false;
    private boolean isSpeakingState = false;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private String lastInputText = null;
    private String cachedProcessedText = null;
    private String lastTargetUtteranceId = null;

    /* JADX INFO: renamed from: org.pbt.fasih.MainActivity$1, reason: invalid class name */
    public class AnonymousClass1 extends UtteranceProgressListener {
        public AnonymousClass1() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onDone$1() {
            MainActivity.this.setPlayingState(false);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onError$2() {
            MainActivity.this.setPlayingState(false);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onStart$0() {
            MainActivity.this.setPlayingState(true);
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onDone(String str) {
            if (str == null || !str.equals(MainActivity.this.lastTargetUtteranceId)) {
                return;
            }
            MainActivity.this.runOnUiThread(new q(this, 2));
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onError(String str) {
            if (str == null || !str.equals(MainActivity.this.lastTargetUtteranceId)) {
                return;
            }
            MainActivity.this.runOnUiThread(new q(this, 1));
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onStart(String str) {
            MainActivity mainActivity = MainActivity.this;
            if (mainActivity.lastTargetUtteranceId == null) {
                return;
            }
            mainActivity.runOnUiThread(new q(this, 0));
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onStop(String str, boolean z2) {
            if (z2 || (str != null && str.equals(MainActivity.this.lastTargetUtteranceId))) {
                MainActivity.this.runOnUiThread(new q(this, 2));
            }
        }
    }

    private List<String> chunkTextForTTS(String str) {
        ArrayList arrayList = new ArrayList();
        if (str != null && !str.trim().isEmpty()) {
            String[] strArrSplit = str.split("(?<=[.،؛؟!?\\n])\\s*");
            StringBuilder sb = new StringBuilder();
            for (String str2 : strArrSplit) {
                if (!str2.trim().isEmpty()) {
                    if (str2.length() > 500) {
                        for (String str3 : str2.split("\\s+")) {
                            if (str3.length() + sb.length() + 1 > 500 && sb.length() > 0) {
                                arrayList.add(sb.toString().trim());
                                sb.setLength(0);
                            }
                            if (sb.length() > 0) {
                                sb.append(" ");
                            }
                            sb.append(str3);
                        }
                    } else {
                        if (str2.length() + sb.length() + 1 > 500 && sb.length() > 0) {
                            arrayList.add(sb.toString().trim());
                            sb.setLength(0);
                        }
                        if (sb.length() > 0) {
                            sb.append(" ");
                        }
                        sb.append(str2);
                    }
                }
            }
            if (sb.length() > 0) {
                arrayList.add(sb.toString().trim());
            }
            if (arrayList.isEmpty() && !str.trim().isEmpty()) {
                arrayList.add(str.trim());
            }
        }
        return arrayList;
    }

    private void initTTS() {
        TextToSpeech textToSpeech = new TextToSpeech(this, new TextToSpeech.OnInitListener() { // from class: org.pbt.fasih.o
            @Override // android.speech.tts.TextToSpeech.OnInitListener
            public final void onInit(int i2) {
                this.f5407a.lambda$initTTS$1(i2);
            }
        }, getPackageName());
        this.tts = textToSpeech;
        textToSpeech.setOnUtteranceProgressListener(new AnonymousClass1());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initTTS$1(int i2) {
        if (i2 != 0) {
            Log.e(TAG, "TTS Init failed with status: " + i2);
            CrashReporter.copyToClipboardDirect(this, "ArabicTTS_InitError", "MainActivity initTTS: Init failed with status: " + i2, true);
            UiToastHelper.show(this, R.string.err_tts_init_failed, 0);
            return;
        }
        int language = this.tts.setLanguage(new Locale("ara"));
        if (language == -1 || language == -2) {
            language = this.tts.setLanguage(new Locale("ar"));
        }
        if (language == -1 || language == -2) {
            language = this.tts.setLanguage(new Locale("ar", "EG"));
        }
        if (language >= 0) {
            this.ttsInitialized = true;
            TextToSpeech textToSpeech = this.tts;
            VoiceSelectorHelper.updateVoice(textToSpeech, this);
            VoiceSelectorHelper.onTtsReady(this, textToSpeech);
            return;
        }
        Log.e(TAG, "Language not supported by TTS engine");
        CrashReporter.copyToClipboardDirect(this, "ArabicTTS_InitError", "MainActivity initTTS: setLanguage(ara/ar/ar-EG) failed with code: " + language, true);
        UiToastHelper.show(this, R.string.err_arabic_not_supported, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0(View view) {
        if (this.isSpeakingState) {
            stopText();
        } else {
            speakText();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$speakText$2(String str) {
        if (this.ttsInitialized) {
            speakTextChunks(str);
        } else {
            setPlayingState(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$speakText$3(String str) {
        this.cachedProcessedText = str;
        this.lastInputText = str;
        runOnUiThread(new p(this, str, 0));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v3, types: [java.lang.CharSequence] */
    /* JADX WARN: Type inference failed for: r0v5 */
    /* JADX WARN: Type inference failed for: r0v6 */
    public void setPlayingState(boolean z2) {
        ?? text;
        this.isSpeakingState = z2;
        MaterialButton materialButton = this.btnPlay;
        if (materialButton == null) {
            return;
        }
        if (z2) {
            materialButton.setText(R.string.stop);
            this.btnPlay.setIconResource(R.drawable.ic_stop);
            PlayButtonHelper.updateState(this.btnPlay, null, true);
            return;
        }
        materialButton.setText(R.string.listen);
        MaterialButton materialButton2 = this.btnPlay;
        materialButton2.setIconResource(R.drawable.ic_play);
        TextInputEditText textInputEditText = this.textInput;
        if (textInputEditText != null) {
            text = textInputEditText;
            text = textInputEditText.getText();
        }
        text = textInputEditText;
        PlayButtonHelper.updateState(materialButton2, text, false);
    }

    private void speakText() {
        String str;
        if (!this.ttsInitialized) {
            Toast.makeText(this, R.string.msg_initializing, 0).show();
            initTTS();
            return;
        }
        String strTrim = this.textInput.getText() != null ? this.textInput.getText().toString().trim() : "";
        if (TextUtils.isEmpty(strTrim)) {
            this.textInput.setError(getString(R.string.err_enter_text));
            return;
        }
        setPlayingState(true);
        if (!strTrim.equals(this.lastInputText) || (str = this.cachedProcessedText) == null) {
            this.executorService.execute(new p(this, strTrim, 1));
        } else {
            speakTextChunks(str);
        }
    }

    private void speakTextChunks(String str) {
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech == null) {
            return;
        }
        textToSpeech.setSpeechRate(1.0f);
        TextToSpeech textToSpeech2 = this.tts;
        textToSpeech2.setPitch(1.0f);
        VoiceSelectorHelper.updateVoice(textToSpeech2, this);
        List<String> listChunkTextForTTS = chunkTextForTTS(str);
        if (listChunkTextForTTS.isEmpty()) {
            setPlayingState(false);
            return;
        }
        this.lastTargetUtteranceId = "fasih_utterance_" + (listChunkTextForTTS.size() - 1);
        int i2 = 0;
        while (i2 < listChunkTextForTTS.size()) {
            String str2 = listChunkTextForTTS.get(i2);
            String strG = D1.d.g(i2, "fasih_utterance_");
            HashMap<String, String> map = new HashMap<>();
            map.put("utteranceId", strG);
            int iSpeak = this.tts.speak(str2, i2 == 0 ? 0 : 1, map);
            if (iSpeak != 0) {
                CrashReporter.copyToClipboardDirect(this, "ArabicTTS_SpeakError", D1.d.f(iSpeak, i2, "MainActivity tts.speak returned code: ", " for chunk "), true);
                UiToastHelper.show(this, R.string.err_speech_start_failed, 0);
                setPlayingState(false);
                return;
            }
            i2++;
        }
    }

    private void stopText() {
        TextToSpeech textToSpeech;
        this.lastTargetUtteranceId = null;
        if (this.ttsInitialized && (textToSpeech = this.tts) != null) {
            textToSpeech.stop();
        }
        setPlayingState(false);
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
        }
        this.textInput = (TextInputEditText) findViewById(R.id.text_input);
        this.btnPlay = (MaterialButton) findViewById(R.id.btn_play);
        DictionaryManager.initEmojiAsync(this);
        try {
            startService(new Intent(this, (Class<?>) RHVoiceService.class));
        } catch (Throwable unused) {
        }
        initTTS();
        VoiceSelectorHelper.setup(this, (Spinner) findViewById(R.id.voice), this.tts);
        PlayButtonHelper.setup(this.btnPlay, this.textInput);
        MaterialButton materialButton = this.btnPlay;
        if (materialButton != null) {
            materialButton.setOnClickListener(new g(this, 2));
        }
        UpdateHelper.onMainActivityCreate(this);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_options, menu);
        return true;
    }

    @Override // p013f.AppCompatActivity, androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onDestroy() {
        this.executorService.shutdown();
        TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.stop();
            this.tts.shutdown();
        }
        UpdateHelper.onMainActivityDestroy(this);
        super.onDestroy();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_manage_voices) {
            startActivity(new Intent(this, (Class<?>) VoiceLanguagesActivity.class));
            return true;
        }
        if (itemId == R.id.action_settings) {
            startActivity(new Intent(this, (Class<?>) SettingsActivity.class));
            return true;
        }
        if (itemId == R.id.action_dictionary) {
            startActivity(new Intent(this, (Class<?>) DictionaryActivity.class));
            return true;
        }
        if (itemId == R.id.action_check_updates) {
            UpdateHelper.checkManually(this);
            return true;
        }
        if (itemId != R.id.action_about) {
            return super.onOptionsItemSelected(menuItem);
        }
        startActivity(new Intent(this, (Class<?>) AboutActivity.class));
        return true;
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onPause() {
        super.onPause();
        UpdateHelper.onMainActivityPause(this);
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, android.app.Activity
    public void onResume() {
        super.onResume();
        VoiceSelectorHelper.updateSecondaryVisibility(this);
        PlayButtonHelper.syncState(this.btnPlay, this.textInput, this.isSpeakingState);
        UpdateHelper.onMainActivityResume(this);
    }
}
