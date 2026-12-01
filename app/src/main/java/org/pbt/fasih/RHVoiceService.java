package org.pbt.fasih;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.speech.tts.SynthesisCallback;
import android.speech.tts.SynthesisRequest;
import android.speech.tts.TextToSpeechService;
import android.speech.tts.Voice;
import android.util.Log;
import androidx.lifecycle.AbstractC0073o;
import androidx.lifecycle.EnumC0071m;
import androidx.lifecycle.InterfaceC0077t;
import androidx.lifecycle.S;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public final class RHVoiceService extends TextToSpeechService implements InterfaceC0077t {
    public static final String ACTION_CHECK_DATA = "org.pbt.fasih.ACTION_CHECK_DATA";
    public static final String ACTION_CONFIG_CHANGE = "org.pbt.fasih.ACTION_CONFIG_CHANGE";
    private static final long IDLE_RELEASE_DELAY_MS = 1800000;
    public static final String KEY_PARAM_TEST_VOICE = "org.pbt.fasih.param_test_voice";
    private static final String TAG = "FasihTTS";
    private ArabicDiacritizer diacritizer;
    private Handler handler;
    private DictionaryManager.UserDict userDictionary;
    private final TtsManager ttsManager = new TtsManager(0);
    private volatile boolean speaking = false;
    private List<String> paths = new ArrayList();
    private final Object initLock = new Object();
    private volatile boolean isInitComplete = false;
    private volatile CountDownLatch initLatch = new CountDownLatch(1);
    private final Runnable idleReleaseRunnable = new RunnableC0367r(this, 2);
    private final ExecutorService prefetchExecutor = Executors.newSingleThreadExecutor(new s());
    private volatile Future<?> currentPrefetchFuture = null;
    private final S lifecycleDispatcher = new S(this);
    private final BroadcastReceiver configReceiver = new BroadcastReceiver() { // from class: org.pbt.fasih.RHVoiceService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (RHVoiceService.this.userDictionary != null) {
                RHVoiceService.this.userDictionary.load();
            }
            RHVoiceService rHVoiceService = RHVoiceService.this;
            rHVoiceService.syncDiacritizerModel();
            if (ConsonantRepairHelper.shouldReloadEngine(rHVoiceService, intent)) {
                ConsonantRepairHelper.submitReload(new RunnableC0367r(rHVoiceService, 3));
            } else {
                rHVoiceService.kickVoiceWarmup(null);
            }
        }
    };

    public static class TtsManager {
        private boolean done;
        private Tts tts;
        private boolean warming;

        public /* synthetic */ TtsManager(int i2) {
            this();
        }

        private void waitWhileWarmingLocked() {
            while (!this.done && this.warming) {
                try {
                    wait(50L);
                } catch (InterruptedException unused) {
                    return;
                }
            }
        }

        public synchronized Tts acquireForPrewarm() {
            Tts tts;
            if (this.done || (tts = this.tts) == null || tts.engine == null || tts.voices.isEmpty()) {
                return null;
            }
            this.warming = true;
            return new Tts(this.tts, true);
        }

        public synchronized Tts acquireForSynthesis() {
            Tts tts;
            waitWhileWarmingLocked();
            if (!this.done && (tts = this.tts) != null && tts.engine != null && !tts.voices.isEmpty()) {
                return new Tts(this.tts, true);
            }
            return null;
        }

        public synchronized void destroy() {
            TTSEngine tTSEngine;
            try {
                this.done = true;
                Tts tts = this.tts;
                if (tts != null && (tTSEngine = tts.engine) != null) {
                    tTSEngine.shutdown();
                }
                this.warming = false;
                this.tts = null;
                notifyAll();
            } catch (Throwable th) {
                throw th;
            }
        }

        public synchronized Tts get() {
            Tts tts = this.tts;
            if (tts == null) {
                return null;
            }
            return new Tts(tts, false);
        }

        public synchronized boolean isEngineReady() {
            Tts tts;
            return (this.done || (tts = this.tts) == null || (tts.engine == null && !this.warming) || tts.voices.isEmpty()) ? false : true;
        }

        public synchronized void release(Tts tts) {
            Tts tts2;
            if (tts != null) {
                try {
                    TTSEngine tTSEngine = tts.engine;
                    if (tTSEngine != null) {
                        if (this.done || !((tts2 = this.tts) == null || tts2.engine == null)) {
                            tTSEngine.shutdown();
                        } else {
                            this.tts = new Tts(tts, true);
                        }
                        this.warming = false;
                        notifyAll();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            throw new IllegalArgumentException();
        }

        public synchronized void reset(Tts tts) {
            TTSEngine tTSEngine;
            try {
                if (tts == null) {
                    throw new IllegalArgumentException();
                }
                Tts tts2 = this.tts;
                if (tts2 != null && (tTSEngine = tts2.engine) != null) {
                    tTSEngine.shutdown();
                }
                this.tts = tts;
            } catch (Throwable th) {
                throw th;
            }
        }

        public synchronized void unload() {
            TTSEngine tTSEngine;
            Tts tts = this.tts;
            if (tts != null && (tTSEngine = tts.engine) != null) {
                try {
                    tTSEngine.shutdown();
                } catch (Throwable unused) {
                }
                this.tts.engine = null;
            }
            this.warming = false;
            notifyAll();
        }

        private TtsManager() {
        }
    }

    private void cancelIdleRelease() {
        Handler handler = this.handler;
        if (handler != null) {
            handler.removeCallbacks(this.idleReleaseRunnable);
        }
    }

    private void ensureModelsReadySynchronous() {
        CountDownLatch countDownLatch;
        ArabicDiacritizer arabicDiacritizer;
        synchronized (this.initLock) {
            if (this.isInitComplete && this.ttsManager.isEngineReady() && (arabicDiacritizer = this.diacritizer) != null && arabicDiacritizer.isLoaded()) {
                return;
            }
            try {
                AssetExtractor.copyAssets(getApplicationContext());
                DictionaryManager.loadDefault(getApplicationContext());
                if (this.diacritizer == null) {
                    this.diacritizer = new ArabicDiacritizer(getApplicationContext());
                }
                if (!this.diacritizer.isLoaded()) {
                    this.diacritizer.load();
                }
                initializeEngine();
                this.isInitComplete = true;
                countDownLatch = this.initLatch;
            } catch (Throwable th) {
                try {
                    Log.e(TAG, "ensureModelsReadySynchronous error", th);
                    countDownLatch = this.initLatch;
                } catch (Throwable th2) {
                    this.initLatch.countDown();
                    throw th2;
                }
            }
            countDownLatch.countDown();
            kickVoiceWarmup(null);
        }
    }

    private double extractRequestPitch(SynthesisRequest synthesisRequest, int i2) {
        if (synthesisRequest == null) {
            return 1.0d;
        }
        if (i2 > 0 && i2 != 100) {
            return normalizeParamValue(i2);
        }
        Bundle params = synthesisRequest.getParams();
        if (params != null) {
            String[] strArr = {"pitch", "speechPitch", "speech_pitch"};
            for (int i3 = 0; i3 < 3; i3++) {
                String str = strArr[i3];
                if (params.containsKey(str)) {
                    Object obj = params.get(str);
                    if (obj instanceof Number) {
                        double dDoubleValue = ((Number) obj).doubleValue();
                        if (dDoubleValue > 0.0d && Math.abs(dDoubleValue - 1.0d) > 0.001d) {
                            return normalizeParamValue(dDoubleValue);
                        }
                    } else if (obj instanceof String) {
                        try {
                            double d2 = Double.parseDouble((String) obj);
                            if (d2 > 0.0d && Math.abs(d2 - 1.0d) > 0.001d) {
                                return normalizeParamValue(d2);
                            }
                        } catch (NumberFormatException unused) {
                            continue;
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        if (i2 > 0) {
            return normalizeParamValue(i2);
        }
        return 1.0d;
    }

    private double extractRequestRate(SynthesisRequest synthesisRequest, int i2) {
        if (synthesisRequest == null) {
            return 1.0d;
        }
        if (i2 > 0 && i2 != 100) {
            return normalizeRateValue(i2);
        }
        Bundle params = synthesisRequest.getParams();
        if (params != null) {
            String[] strArr = {"rate", "speechRate", "speech_rate", "speed"};
            for (int i3 = 0; i3 < 4; i3++) {
                String str = strArr[i3];
                if (params.containsKey(str)) {
                    Object obj = params.get(str);
                    if (obj instanceof Number) {
                        double dDoubleValue = ((Number) obj).doubleValue();
                        if (dDoubleValue > 0.0d && Math.abs(dDoubleValue - 1.0d) > 0.001d) {
                            return normalizeRateValue(dDoubleValue);
                        }
                    } else if (obj instanceof String) {
                        try {
                            double d2 = Double.parseDouble((String) obj);
                            if (d2 > 0.0d && Math.abs(d2 - 1.0d) > 0.001d) {
                                return normalizeRateValue(d2);
                            }
                        } catch (NumberFormatException unused) {
                            continue;
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        if (i2 > 0) {
            return normalizeRateValue(i2);
        }
        return 1.0d;
    }

    private double extractRequestVolume(SynthesisRequest synthesisRequest) {
        double d2 = 1.0d;
        if (synthesisRequest == null) {
            return 1.0d;
        }
        Bundle params = synthesisRequest.getParams();
        if (params != null) {
            String[] strArr = {"volume", "volume", "speech_volume", "speechVolume"};
            for (int i2 = 0; i2 < 4; i2++) {
                String str = strArr[i2];
                if (params.containsKey(str)) {
                    Object obj = params.get(str);
                    if (obj instanceof Number) {
                        double dDoubleValue = ((Number) obj).doubleValue();
                        if (dDoubleValue >= 0.0d) {
                            return normalizeParamValue(dDoubleValue);
                        }
                    } else if (obj instanceof String) {
                        try {
                            double d3 = Double.parseDouble((String) obj);
                            if (d3 >= 0.0d) {
                                return normalizeParamValue(d3);
                            }
                            continue;
                        } catch (NumberFormatException unused) {
                            continue;
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        return d2;
    }

    private void initializeEngine() {
        if (this.ttsManager.isEngineReady()) {
            return;
        }
        AssetExtractor.copyAssets(this);
        this.paths = VoiceCatalog.buildDynamicResourcePaths(this);
        Tts tts = new Tts();
        try {
            TTSEngine tTSEngine = new TTSEngine("", Config.getDir(this).getAbsolutePath(), this.paths, "", CoreLogger.instance);
            tts.engine = tTSEngine;
            List<VoiceInfo> voices = tTSEngine.getVoices();
            if (voices.isEmpty()) {
                Log.e(TAG, "No voices found");
                CrashReporter.copyToClipboardDirect(this, "ArabicTTS_InitError", "RHVoiceService.initialize Error: No voices found in paths " + this.paths, false);
                tts.engine.shutdown();
                return;
            }
            for (VoiceInfo voiceInfo : voices) {
                AndroidVoiceInfo androidVoiceInfo = new AndroidVoiceInfo(voiceInfo);
                tts.voices.add(androidVoiceInfo);
                tts.voiceIndex.put(androidVoiceInfo.getName().toLowerCase(), androidVoiceInfo);
                LanguageInfo language = voiceInfo.getLanguage();
                tts.languageIndex.put(language.getAlpha3Code(), language);
            }
            ArabicSymbolHelper.warmUpVoice(this, tts.engine);
            this.ttsManager.reset(tts);
        } catch (Throwable th) {
            Log.e(TAG, "Engine init failed", th);
            CrashReporter.captureError(this, "RHVoiceService.initializeEngine", th);
        }
    }

    private static boolean isPunctuationOnly(String str) {
        return EmojiPipelineHelper.isPunctuationOnly(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0() {
        synchronized (this.initLock) {
            try {
                if (this.speaking) {
                    scheduleIdleRelease(IDLE_RELEASE_DELAY_MS);
                    return;
                }
                Log.i(TAG, "Releasing TTS engine and diacritizer after 3 minutes idle to save RAM and battery");
                ArabicDiacritizer arabicDiacritizer = this.diacritizer;
                if (arabicDiacritizer != null) {
                    arabicDiacritizer.release();
                }
                this.ttsManager.unload();
                this.isInitComplete = false;
                this.initLatch = new CountDownLatch(1);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$1() {
        new Thread(new RunnableC0367r(this, 1), "RHVoice-IdleRelease").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ Thread lambda$new$3(Runnable runnable) {
        Thread thread = new Thread(runnable, "RHVoice-Prefetch");
        thread.setDaemon(true);
        thread.setPriority(8);
        return thread;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ String lambda$onSynthesizeText$4(String str) {
        ArabicSymbolHelper.boostAudioThread();
        try {
            String strProcessArabicText = processArabicText(str, false);
            if (strProcessArabicText != null) {
                return strProcessArabicText.replace("ـ", "");
            }
            return null;
        } catch (Exception unused) {
            return str.replace("ـ", "");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ String lambda$onSynthesizeText$5(String str) {
        ArabicSymbolHelper.boostAudioThread();
        try {
            String strProcessArabicText = processArabicText(str, false);
            if (strProcessArabicText != null) {
                return strProcessArabicText.replace("ـ", "");
            }
            return null;
        } catch (Exception unused) {
            return str.replace("ـ", "");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$triggerModelPreload$2() {
        ArabicDiacritizer arabicDiacritizer;
        ArabicSymbolHelper.boostAudioThread();
        synchronized (this.initLock) {
            try {
                if (this.isInitComplete && this.ttsManager.isEngineReady() && (arabicDiacritizer = this.diacritizer) != null && arabicDiacritizer.isLoaded()) {
                    return;
                }
                long jCurrentTimeMillis = System.currentTimeMillis();
                try {
                    AssetExtractor.copyAssets(getApplicationContext());
                    DictionaryManager.loadDefault(getApplicationContext());
                    DictionaryManager.initEmojiAsync(getApplicationContext());
                    if (this.diacritizer == null) {
                        this.diacritizer = new ArabicDiacritizer(getApplicationContext());
                    }
                    if (this.diacritizer.load()) {
                        this.diacritizer.warmup();
                    }
                    initializeEngine();
                    this.isInitComplete = true;
                    Log.i(TAG, "Models preloaded and warmed up in " + (System.currentTimeMillis() - jCurrentTimeMillis) + "ms");
                    this.initLatch.countDown();
                    kickVoiceWarmup(null);
                } catch (Throwable th) {
                    try {
                        Log.e(TAG, "Preload failed", th);
                        this.initLatch.countDown();
                    } catch (Throwable th2) {
                        this.initLatch.countDown();
                        scheduleIdleRelease(IDLE_RELEASE_DELAY_MS);
                        throw th2;
                    }
                }
                scheduleIdleRelease(IDLE_RELEASE_DELAY_MS);
            } catch (Throwable th3) {
                throw th3;
            }
        }
    }

    private double normalizeParamValue(double d2) {
        if (d2 < 0.0d) {
            return 1.0d;
        }
        return d2 >= 10.0d ? d2 / 100.0d : d2;
    }

    private double normalizeRateValue(double d2) {
        if (d2 <= 0.0d) {
            return 1.0d;
        }
        return d2 >= 10.0d ? d2 / 100.0d : d2;
    }

    private String processArabicText(String str) {
        return processArabicText(str, false);
    }

    private void scheduleIdleRelease(long j2) {
        Handler handler = this.handler;
        if (handler != null) {
            handler.removeCallbacks(this.idleReleaseRunnable);
            this.handler.postDelayed(this.idleReleaseRunnable, j2);
        }
    }

    private void triggerModelPreload() {
        cancelIdleRelease();
        new Thread(new RunnableC0367r(this, 0), "RHVoice-Preload").start();
    }

    public String diacritizeArabicChunk(String str) {
        return FasihPrepHelper.diacritizeChunk(this, this.diacritizer, str);
    }

    @Override // androidx.lifecycle.InterfaceC0077t
    public AbstractC0073o getLifecycle() {
        return this.lifecycleDispatcher.f1953a;
    }

    public boolean isSpeaking() {
        return this.speaking;
    }

    public void kickVoiceWarmup(String str) {
        ArabicSymbolHelper.scheduleAllVoicesWarmup(this, this.ttsManager, str);
    }

    @Override // android.speech.tts.TextToSpeechService, android.app.Service
    public IBinder onBind(Intent intent) {
        cancelIdleRelease();
        triggerModelPreload();
        this.lifecycleDispatcher.a(EnumC0071m.ON_START);
        return super.onBind(intent);
    }

    @Override // android.speech.tts.TextToSpeechService, android.app.Service
    public void onCreate() {
        this.userDictionary = new DictionaryManager.UserDict(this);
        p011e0.c cVarA = p011e0.c.a(this);
        BroadcastReceiver broadcastReceiver = this.configReceiver;
        IntentFilter intentFilter = new IntentFilter(ACTION_CONFIG_CHANGE);
        synchronized (cVarA.f3084b) {
            try {
                p011e0.b bVar = new p011e0.b(intentFilter, broadcastReceiver);
                ArrayList arrayList = (ArrayList) cVarA.f3084b.get(broadcastReceiver);
                if (arrayList == null) {
                    arrayList = new ArrayList(1);
                    cVarA.f3084b.put(broadcastReceiver, arrayList);
                }
                arrayList.add(bVar);
                for (int i2 = 0; i2 < intentFilter.countActions(); i2++) {
                    String action = intentFilter.getAction(i2);
                    ArrayList arrayList2 = (ArrayList) cVarA.f3085c.get(action);
                    if (arrayList2 == null) {
                        arrayList2 = new ArrayList(1);
                        cVarA.f3085c.put(action, arrayList2);
                    }
                    arrayList2.add(bVar);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        this.diacritizer = new ArabicDiacritizer(this);
        this.handler = new Handler(Looper.getMainLooper());
        this.lifecycleDispatcher.a(EnumC0071m.ON_CREATE);
        this.paths = VoiceCatalog.buildDynamicResourcePaths(this);
        super.onCreate();
        triggerModelPreload();
    }

    @Override // android.speech.tts.TextToSpeechService, android.app.Service
    public void onDestroy() {
        cancelIdleRelease();
        try {
            p011e0.c.a(this).c(this.configReceiver);
        } catch (Exception unused) {
        }
        ArabicDiacritizer arabicDiacritizer = this.diacritizer;
        if (arabicDiacritizer != null) {
            arabicDiacritizer.release();
            this.diacritizer = null;
        }
        this.prefetchExecutor.shutdownNow();
        Handler handler = this.handler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        this.ttsManager.destroy();
        S s2 = this.lifecycleDispatcher;
        s2.a(EnumC0071m.ON_STOP);
        s2.a(EnumC0071m.ON_DESTROY);
        super.onDestroy();
    }

    @Override // android.speech.tts.TextToSpeechService
    public String onGetDefaultVoiceNameFor(String str, String str2, String str3) {
        return VoiceSelectorHelper.resolveVoice(this, null);
    }

    @Override // android.speech.tts.TextToSpeechService
    public String[] onGetLanguage() {
        Locale locale = Locale.getDefault();
        return new String[]{locale.getISO3Language(), locale.getISO3Country(), locale.getVariant()};
    }

    @Override // android.speech.tts.TextToSpeechService
    public List<Voice> onGetVoices() {
        return VoiceCatalog.buildAndroidTtsVoices(this);
    }

    @Override // android.speech.tts.TextToSpeechService
    public int onIsLanguageAvailable(String str, String str2, String str3) {
        return 2;
    }

    @Override // android.speech.tts.TextToSpeechService
    public int onIsValidVoiceName(String str) {
        return VoiceCatalog.isValidInstalledVoiceName(this, str);
    }

    @Override // android.speech.tts.TextToSpeechService
    public int onLoadLanguage(String str, String str2, String str3) {
        return onIsLanguageAvailable(str, str2, str3);
    }

    @Override // android.speech.tts.TextToSpeechService
    public int onLoadVoice(String str) {
        String strResolveVoice = VoiceSelectorHelper.resolveVoice(this, str);
        try {
            android.support.v4.media.session.b.y(getApplicationContext()).edit().putString("selected_voice", strResolveVoice).commit();
        } catch (Throwable unused) {
        }
        kickVoiceWarmup(strResolveVoice);
        return 0;
    }

    @Override // android.app.Service
    public void onStart(Intent intent, int i2) {
        this.lifecycleDispatcher.a(EnumC0071m.ON_START);
        super.onStart(intent, i2);
    }

    @Override // android.speech.tts.TextToSpeechService
    public void onStop() {
        this.speaking = false;
        Future<?> future = this.currentPrefetchFuture;
        if (future != null) {
            future.cancel(true);
            this.currentPrefetchFuture = null;
        }
    }

    @Override // android.speech.tts.TextToSpeechService
    public void onSynthesizeText(SynthesisRequest synthesisRequest, SynthesisCallback synthesisCallback) {
        ArabicDiacritizer arabicDiacritizer;
        SynthesisCallback synthesisCallback2;
        boolean z2;
        int i2;
        int i3;
        boolean z3;
        String strReplace;
        Future<?> futureSubmit;
        String strReplace2;
        Future<?> future;
        Future<?> future2;
        int pauseAfterChunk;
        ArabicSymbolHelper.boostAudioThread();
        cancelIdleRelease();
        if (!this.isInitComplete || !this.ttsManager.isEngineReady()) {
            try {
                this.initLatch.await(8L, TimeUnit.SECONDS);
            } catch (InterruptedException unused) {
            }
            if (!this.ttsManager.isEngineReady() || (arabicDiacritizer = this.diacritizer) == null || !arabicDiacritizer.isLoaded()) {
                ensureModelsReadySynchronous();
            }
        }
        Tts ttsAcquireForSynthesis = this.ttsManager.acquireForSynthesis();
        String str = TAG;
        if (ttsAcquireForSynthesis == null) {
            Log.e(TAG, "Engine not ready");
            synthesisCallback.error();
            return;
        }
        try {
            this.speaking = true;
            String text = synthesisRequest.getText();
            if (text != null) {
                DictionaryManager.UserDict userDict = this.userDictionary;
                if (userDict != null) {
                    text = userDict.applyReplacements(text);
                }
                text = DictionaryManager.applyDefaultRulesProtected(text);
            }
            SynthesisParameters synthesisParameters = new SynthesisParameters();
            synthesisParameters.setVoiceProfile(VoiceSelectorHelper.resolveVoice(this, synthesisRequest.getVoiceName()));
            SharedPreferences sharedPreferencesY = android.support.v4.media.session.b.y(getApplicationContext());
            int i4 = 100;
            try {
                try {
                    i2 = Integer.parseInt(sharedPreferencesY.getString("language.ara.rate", "100"));
                } catch (Exception unused2) {
                    i2 = sharedPreferencesY.getInt("language.ara.rate", 100);
                }
            } catch (Exception unused3) {
                i2 = 100;
            }
            try {
                try {
                    i3 = Integer.parseInt(sharedPreferencesY.getString("language.ara.pitch", "100"));
                } catch (Exception unused4) {
                    i3 = sharedPreferencesY.getInt("language.ara.pitch", 100);
                }
            } catch (Exception unused5) {
                i3 = 100;
            }
            try {
                try {
                    i4 = Integer.parseInt(sharedPreferencesY.getString("language.ara.volume", "100"));
                } catch (Exception unused6) {
                    i4 = sharedPreferencesY.getInt("language.ara.volume", 100);
                }
            } catch (Exception unused7) {
            }
            double d2 = ((double) i2) / 100.0d;
            double d3 = ((double) i3) / 100.0d;
            double d4 = ((double) i4) / 100.0d;
            double dExtractRequestRate = extractRequestRate(synthesisRequest, synthesisRequest.getSpeechRate());
            double dExtractRequestPitch = extractRequestPitch(synthesisRequest, synthesisRequest.getPitch());
            BilingualHelper.lastRequestRate = dExtractRequestRate;
            BilingualHelper.lastRequestPitch = dExtractRequestPitch;
            double dExtractRequestVolume = extractRequestVolume(synthesisRequest);
            VoiceCustomizationHelper.syncSettings(this);
            double dCalculatePrimaryRate = VoiceCustomizationHelper.calculatePrimaryRate(this, d2, dExtractRequestRate);
            double dCalculatePrimaryPitch = VoiceCustomizationHelper.calculatePrimaryPitch(this, d3, dExtractRequestPitch);
            str = TAG;
            boolean z4 = true;
            double d5 = d4 * dExtractRequestVolume;
            if (d5 < 0.0d) {
                d5 = 0.0d;
            }
            if (d5 > 4.0d) {
                d5 = 4.0d;
            }
            synthesisParameters.setRate(dCalculatePrimaryRate);
            synthesisParameters.setPitch(dCalculatePrimaryPitch);
            synthesisParameters.setVolume(d5);
            if (text == null || !(text.startsWith("<speak") || text.contains("<prosody") || text.contains("</prosody>"))) {
                z3 = false;
            } else {
                synthesisParameters.setSSMLMode(true);
                z3 = true;
            }
            synthesisCallback2 = synthesisCallback;
            try {
                Player player = new Player(synthesisCallback2);
                player.setSampleRate(24000);
                if (!VoiceManagerHelper.tryHandleTestVoice(this, synthesisRequest, ttsAcquireForSynthesis.engine, player, synthesisParameters)) {
                    boolean z5 = (text == null || !(text.length() == 1 || text.trim().length() == 1 || text.trim().isEmpty() || ArabicTextNormalizer.getSingleCharName(text) != null)) ? false : !EmojiPipelineHelper.shouldBypassSingleCharForCustomEmojiVoice(this, text);
                    if (z3) {
                        try {
                            text = processArabicText(text, z5);
                        } catch (Exception e2) {
                            Log.e(TAG, "Preprocessing failed", e2);
                        }
                        if (text != null) {
                            text = text.replace("ـ", "");
                        }
                        LongTextSafetyHelper.synthesizeSafely(this, ttsAcquireForSynthesis.engine, player, text, synthesisParameters);
                    } else if (text != null) {
                        if (z5) {
                            try {
                                text = processArabicText(text, true);
                            } catch (Exception e3) {
                                Log.e(TAG, "Preprocessing failed", e3);
                            }
                            if (text != null) {
                                text = text.replace("ـ", "");
                            }
                            LongTextSafetyHelper.synthesizeSafely(this, ttsAcquireForSynthesis.engine, player, text, synthesisParameters);
                        } else {
                            ArrayList<String> arrayListPrepareAndRegister = PausePunctuationHelper.prepareAndRegister(player, text, this);
                            if (!arrayListPrepareAndRegister.isEmpty()) {
                                try {
                                    strReplace = processArabicText(arrayListPrepareAndRegister.get(0), false);
                                } catch (Exception unused8) {
                                    strReplace = arrayListPrepareAndRegister.get(0);
                                }
                                if (strReplace != null) {
                                    strReplace = strReplace.replace("ـ", "");
                                }
                                Future<?> future3 = null;
                                if (arrayListPrepareAndRegister.size() > 1) {
                                    final String str2 = arrayListPrepareAndRegister.get(1);
                                    final int i5 = 0;
                                    futureSubmit = this.prefetchExecutor.submit(new Callable(this) { // from class: org.pbt.fasih.t

                                        /* JADX INFO: renamed from: b, reason: collision with root package name */
                                        public final /* synthetic */ RHVoiceService f5416b;

                                        {
                                            this.f5416b = this;
                                        }

                                        @Override // java.util.concurrent.Callable
                                        public final Object call() {
                                            switch (i5) {
                                                case 0:
                                                    return this.f5416b.lambda$onSynthesizeText$4(str2);
                                                default:
                                                    return this.f5416b.lambda$onSynthesizeText$5(str2);
                                            }
                                        }
                                    });
                                    this.currentPrefetchFuture = futureSubmit;
                                } else {
                                    futureSubmit = null;
                                }
                                int i6 = 0;
                                while (i6 < arrayListPrepareAndRegister.size()) {
                                    if (!this.speaking) {
                                        if (futureSubmit != null) {
                                            futureSubmit.cancel(z4);
                                        }
                                        this.currentPrefetchFuture = future3;
                                        break;
                                    }
                                    if (i6 == 0) {
                                        future = future3;
                                        future2 = futureSubmit;
                                        strReplace2 = strReplace;
                                    } else {
                                        if (futureSubmit != null) {
                                            try {
                                                strReplace2 = (String) futureSubmit.get();
                                            } catch (Exception unused9) {
                                                strReplace2 = arrayListPrepareAndRegister.get(i6);
                                            }
                                        } else {
                                            strReplace2 = processArabicText(arrayListPrepareAndRegister.get(i6), false);
                                        }
                                        if (strReplace2 != null) {
                                            strReplace2 = strReplace2.replace("ـ", "");
                                        }
                                        int i7 = i6 + 1;
                                        if (i7 < arrayListPrepareAndRegister.size()) {
                                            final String str3 = arrayListPrepareAndRegister.get(i7);
                                            final int i8 = 1;
                                            Future<?> futureSubmit2 = this.prefetchExecutor.submit(new Callable(this) { // from class: org.pbt.fasih.t

                                                /* JADX INFO: renamed from: b, reason: collision with root package name */
                                                public final /* synthetic */ RHVoiceService f5416b;

                                                {
                                                    this.f5416b = this;
                                                }

                                                @Override // java.util.concurrent.Callable
                                                public final Object call() {
                                                    switch (i8) {
                                                        case 0:
                                                            return this.f5416b.lambda$onSynthesizeText$4(str3);
                                                        default:
                                                            return this.f5416b.lambda$onSynthesizeText$5(str3);
                                                    }
                                                }
                                            });
                                            this.currentPrefetchFuture = futureSubmit2;
                                            future2 = futureSubmit2;
                                            future = null;
                                        } else {
                                            future = future3;
                                            this.currentPrefetchFuture = future;
                                            future2 = future;
                                        }
                                    }
                                    if (strReplace2 != null && !strReplace2.trim().isEmpty()) {
                                        LongTextSafetyHelper.synthesizeSafely(this, ttsAcquireForSynthesis.engine, player, strReplace2, synthesisParameters);
                                        if (i6 + 1 < arrayListPrepareAndRegister.size() && this.speaking && (pauseAfterChunk = PausePunctuationHelper.getPauseAfterChunk(player, i6)) > 23) {
                                            player.finishSegment();
                                            player.playSilenceMs(pauseAfterChunk - 20);
                                        }
                                    }
                                    i6++;
                                    futureSubmit = future2;
                                    future3 = future;
                                    z4 = true;
                                    th = th;
                                    try {
                                        Log.e(str, "Synthesis error", th);
                                        CrashReporter.captureError(this, "RHVoiceService.onSynthesizeText", th);
                                        synthesisCallback2.error();
                                        z2 = false;
                                        this.speaking = z2;
                                    } finally {
                                        this.speaking = false;
                                        this.ttsManager.release(ttsAcquireForSynthesis);
                                        scheduleIdleRelease(IDLE_RELEASE_DELAY_MS);
                                    }
                                }
                            }
                        }
                    }
                }
                if (player != null) {
                    player.finish();
                }
                synthesisCallback2.done();
                z2 = false;
            } catch (Throwable th) {
                th = th;
                Log.e(str, "Synthesis error", th);
                CrashReporter.captureError(this, "RHVoiceService.onSynthesizeText", th);
                synthesisCallback2.error();
                z2 = false;
            }
        } catch (Throwable th2) {
            th = th2;
            synthesisCallback2 = synthesisCallback;
        }
        this.speaking = z2;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        scheduleIdleRelease(600000L);
        return super.onUnbind(intent);
    }

    public void reloadEngineAfterRepair() {
        boolean z2;
        synchronized (this.initLock) {
            Context applicationContext = getApplicationContext();
            if (applicationContext == null) {
                applicationContext = this;
            }
            ConsonantRepairHelper.syncIfNeeded(applicationContext);
            z2 = this.isInitComplete;
            if (z2) {
                this.ttsManager.unload();
                initializeEngine();
            }
        }
        if (z2) {
            kickVoiceWarmup(null);
        }
    }

    public void syncDiacritizerModel() {
        ArabicDiacritizer arabicDiacritizer = this.diacritizer;
        if (arabicDiacritizer == null || arabicDiacritizer.isLoaded()) {
            return;
        }
        triggerModelPreload();
    }

    private String processArabicText(String str, boolean z2) {
        VoiceCustomizationHelper.syncSettings(this);
        if (str == null) {
            return null;
        }
        if (z2 && !UserDictEngine.isSinglePlaceholder(str)) {
            String singleDigitName = ArabicSymbolHelper.getSingleDigitName(str);
            if (singleDigitName != null) {
                return singleDigitName;
            }
            String singleCharName = ArabicTextNormalizer.getSingleCharName(str);
            if (singleCharName != null && !singleCharName.isEmpty()) {
                String strMaybeDiacritizeSingleSymbol = EmojiPipelineHelper.maybeDiacritizeSingleSymbol(this, singleCharName);
                return strMaybeDiacritizeSingleSymbol != null ? strMaybeDiacritizeSingleSymbol : FasihPrepHelper.markWasl(FasihPrepHelper.pausalEnding(FasihPrepHelper.alifFatha(singleCharName)));
            }
        }
        if (str.trim().isEmpty()) {
            return str;
        }
        boolean zEnterChunkTracked = PausePunctuationHelper.enterChunkTracked(str);
        if (!z2) {
            try {
                str = ArabicSymbolHelper.cleanInvisible(str);
            } finally {
                PausePunctuationHelper.exitChunk(zEnterChunkTracked);
            }
        }
        boolean z3 = android.support.v4.media.session.b.y(getApplicationContext()).getBoolean("use_bilingual", true);
        ArabicTextNormalizer.useBilingual = z3;
        return z3 ? BilingualHelper.processMixed(this, str) : FasihPrepHelper.processSingleFallback(this, this.diacritizer, str, z2);
    }

    public static class Tts {
        public TTSEngine engine;
        public Map<String, LanguageInfo> languageIndex;
        public Map<String, AndroidVoiceInfo> voiceIndex;
        public List<AndroidVoiceInfo> voices;

        public Tts() {
            this.engine = null;
            this.voices = new ArrayList();
            this.languageIndex = new HashMap();
            this.voiceIndex = new HashMap();
        }

        public Tts(Tts tts, boolean z2) {
            this.engine = null;
            this.voices = new ArrayList();
            this.languageIndex = new HashMap();
            this.voiceIndex = new HashMap();
            this.voices = tts.voices;
            this.languageIndex = tts.languageIndex;
            this.voiceIndex = tts.voiceIndex;
            if (z2) {
                this.engine = tts.engine;
                tts.engine = null;
            }
        }
    }

    public class Player implements TTSClient, SegmentFinishable {
        private final AudioFilter audioFilter;
        private final SynthesisCallback callback;
        private ByteBuffer reusableBuffer;
        private byte[] reusableBytes;
        private int sampleRate;
        private final AudioPostFilter postFilter = new AudioPostFilter();
        private final FasihAudioGate audioGate = new FasihAudioGate();

        public Player(SynthesisCallback synthesisCallback) {
            this.callback = synthesisCallback;
            this.audioFilter = new AudioFilter(RHVoiceService.this.getApplicationContext(), 24000);
        }

        public void finish() {
            short[] sArrFinish;
            short[] sArrProcessChunk;
            AudioFilter audioFilter = this.audioFilter;
            if (audioFilter != null && (sArrFinish = audioFilter.finish()) != null && sArrFinish.length > 0 && (sArrProcessChunk = this.audioGate.processChunk(sArrFinish)) != null && sArrProcessChunk.length > 0) {
                writeOutput(sArrProcessChunk);
            }
            short[] sArrFinishChunk = this.audioGate.finishChunk(true);
            if (sArrFinishChunk != null && sArrFinishChunk.length > 0) {
                writeOutput(sArrFinishChunk);
            }
            PausePunctuationHelper.clearSession(this);
        }

        @Override // org.pbt.fasih.SegmentFinishable
        public void finishSegment() {
            short[] sArrFinishChunk = this.audioGate.finishChunk(false);
            if (sArrFinishChunk == null || sArrFinishChunk.length <= 0) {
                return;
            }
            writeOutput(sArrFinishChunk);
        }

        public void playSilenceMs(int i2) {
            int i3;
            int iMin;
            if (i2 > 0 && RHVoiceService.this.speaking && (i3 = this.sampleRate) > 0 && (iMin = (i3 * Math.min(i2, 1500)) / 1000) > 0) {
                writeOutput(new short[iMin]);
            }
        }

        @Override // org.pbt.fasih.TTSClient
        public boolean playSpeech(short[] sArr) {
            short[] sArrProcessChunk;
            if (!RHVoiceService.this.speaking) {
                return false;
            }
            if (sArr == null || sArr.length == 0) {
                return true;
            }
            this.postFilter.process(sArr);
            AudioFilter audioFilter = this.audioFilter;
            if (audioFilter != null) {
                sArr = audioFilter.process(sArr);
            }
            if (sArr == null || sArr.length <= 0 || (sArrProcessChunk = this.audioGate.processChunk(sArr)) == null || sArrProcessChunk.length <= 0) {
                return true;
            }
            return writeOutput(sArrProcessChunk);
        }

        @Override // org.pbt.fasih.TTSClient
        public boolean setSampleRate(int i2) {
            if (this.sampleRate != 0) {
                return true;
            }
            AudioFilter audioFilter = this.audioFilter;
            if (audioFilter != null) {
                i2 = audioFilter.getEffectiveSampleRate(i2);
            }
            this.sampleRate = i2;
            this.postFilter.reset();
            this.audioGate.reset(this.sampleRate);
            this.callback.start(this.sampleRate, 2, 1);
            return true;
        }

        private boolean writeOutput(short[] sArr) {
            if (!RHVoiceService.this.speaking) {
                return false;
            }
            if (sArr != null && sArr.length != 0) {
                int length = sArr.length * 2;
                ByteBuffer byteBuffer = this.reusableBuffer;
                if (byteBuffer == null || byteBuffer.capacity() < length) {
                    ByteBuffer byteBufferAllocate = ByteBuffer.allocate(length);
                    this.reusableBuffer = byteBufferAllocate;
                    byteBufferAllocate.order(ByteOrder.LITTLE_ENDIAN);
                    this.reusableBytes = this.reusableBuffer.array();
                }
                this.reusableBuffer.clear();
                this.reusableBuffer.asShortBuffer().put(sArr);
                int maxBufferSize = this.callback.getMaxBufferSize();
                int i2 = 0;
                while (i2 < length) {
                    if (!RHVoiceService.this.speaking) {
                        return false;
                    }
                    int iMin = Math.min(maxBufferSize, length - i2);
                    if (this.callback.audioAvailable(this.reusableBytes, i2, iMin) != 0) {
                        return false;
                    }
                    i2 += iMin;
                }
                return true;
            }
            return true;
        }
    }
}
