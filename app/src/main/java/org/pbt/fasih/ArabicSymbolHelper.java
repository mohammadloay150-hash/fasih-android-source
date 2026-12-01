package org.pbt.fasih;

import android.content.Context;
import android.os.Process;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class ArabicSymbolHelper {
    private static final String DIGITS = "0-9\\u0660-\\u0669\\u06F0-\\u06F9";
    private static final Pattern PAT_INVISIBLE = Pattern.compile("[\\u00AD\\u061C\\u200B\\u200C\\u200E\\u200F\\u202A-\\u202E\\u2060-\\u2069\\uFEFF]+");
    private static final Pattern PAT_WEIRD_SPACES = Pattern.compile("[\\u00A0\\u2000-\\u200A\\u202F\\u205F\\u3000]+");
    private static final Pattern PAT_DECORATIVE = Pattern.compile("[~\\u301C\\uFF5E\\u0640\\uFD3E\\uFD3F\\u06DD\\u06DE\\u06E9^`|\\u00A6\\u2022\\u2023\\u2043\\u204C\\u204D\\u2219\\u2500-\\u25FF\\u2605\\u2606\\u2610-\\u2612\\u2720-\\u2757\\u2765-\\u2767\\u2794-\\u27BE]");
    private static final Pattern PAT_DIVIDER_RUNS = Pattern.compile("(?:[-=*#_\\\\<>]{3,}|/{3,}|\\.{4,})");
    private static final Pattern PAT_EDGE_UNDERSCORE = Pattern.compile("(?<!\\S)_+|_+(?!\\S)");
    private static final Pattern PAT_LEADING_PLUS = Pattern.compile("(?<![\\p{L}\\p{N}_+])\\+\\s*(?=[0-9\\u0660-\\u0669\\u06F0-\\u06F9])");
    private static final Pattern PAT_STRAY_ZWJ_VS = Pattern.compile("[\\u200C\\u200D\\uFE0E\\uFE0F]+");
    private static final Pattern PAT_MULTI_SPACE = Pattern.compile("[ \\t]{2,}");
    private static final Pattern PAT_LEAD_BOUNDARY_PUNCT = Pattern.compile("^[\\s,\\u060C;\\u061B:]+|^(?:[.!?\\u061F]+)(?:\\s+|$)");
    private static final Pattern PAT_WAAHID_DIAC = Pattern.compile("(?<=^|[^\\p{L}])\\u0648[\\u064B-\\u065F\\u0670]*(?:\\u0627[\\u064B-\\u065F\\u0670]+\\u062D([\\u064B-\\u065F\\u0670]*)|[\\u0623\\u0625][\\u064B-\\u065F\\u0670]*\\u062D\\u0650)\\u062F");
    private static final Pattern PAT_ITHN_DIAC = Pattern.compile("(?<=^|[^\\p{L}])[\\u0627\\u0623\\u0625][\\u064B-\\u065F\\u0670]*\\u062B[\\u064B-\\u065F\\u0670]*\\u0646([\\u064B-\\u065F\\u0670]*(?:\\u0627[\\u064B-\\u065F\\u0670]*\\u0646|\\u062A[\\u064B-\\u065F\\u0670]*\\u0627[\\u064B-\\u065F\\u0670]*\\u0646|\\u0627|\\u062A[\\u064B-\\u065F\\u0670]*\\u0627)(?![\\p{L}]))");
    private static final String[] DIGIT_WORDS = {"صِفْر", "وَاحِد", "إِثْنَان", "ثَلَاثَة", "أَرْبَعَة", "خَمْسَة", "سِتَّة", "سَبْعَة", "ثَمَانِيَة", "تِسْعَة"};
    private static final Object WARM_LOCK = new Object();
    private static final Map<TTSEngine, Set<String>> WARMED_VOICES = new WeakHashMap();
    private static final AtomicBoolean PREWARM_RUNNING = new AtomicBoolean(false);
    private static volatile String PENDING_PRIORITY_VOICE = null;
    private static final TTSClient DISCARD_CLIENT = new TTSClient() { // from class: org.pbt.fasih.ArabicSymbolHelper.1
        @Override // org.pbt.fasih.TTSClient
        public boolean playSpeech(short[] sArr) {
            return true;
        }

        @Override // org.pbt.fasih.TTSClient
        public boolean setSampleRate(int i2) {
            return true;
        }
    };

    public static boolean isPunctuationOnlyChunk(String str) {
        return EmojiPipelineHelper.isPunctuationOnlyChunk(str);
    }

    private ArabicSymbolHelper() {
    }

    public static String getSingleDigitName(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        String strTrim = cleanInvisible(str).trim();
        if (strTrim.length() != 1) {
            return null;
        }
        char cCharAt = strTrim.charAt(0);
        if (cCharAt >= '0' && cCharAt <= '9') {
            return DIGIT_WORDS[cCharAt - '0'];
        }
        if (cCharAt >= 1632 && cCharAt <= 1641) {
            return DIGIT_WORDS[cCharAt - 1632];
        }
        if (cCharAt < 1776 || cCharAt > 1785) {
            return null;
        }
        return DIGIT_WORDS[cCharAt - 1776];
    }

    public static String stripLeadingBoundaryPunctuation(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return PAT_LEAD_BOUNDARY_PUNCT.matcher(str).replaceFirst("");
    }

    public static String fixPostDiacritizerNumbers(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        if (str.indexOf(1581) >= 0) {
            Matcher matcher = PAT_WAAHID_DIAC.matcher(str);
            StringBuffer stringBuffer = new StringBuffer();
            while (matcher.find()) {
                matcher.appendReplacement(stringBuffer, "وَاح" + Matcher.quoteReplacement(matcher.group(1) != null ? matcher.group(1) : "ِ") + "د");
            }
            matcher.appendTail(stringBuffer);
            str = stringBuffer.toString();
        }
        if (str.indexOf(1579) >= 0) {
            return PAT_ITHN_DIAC.matcher(str).replaceAll("إِثْن$1");
        }
        return str;
    }

    public static String cleanInvisible(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return PAT_WEIRD_SPACES.matcher(PAT_INVISIBLE.matcher(str).replaceAll("")).replaceAll(" ");
    }

    public static String cleanPostEmoji(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return PAT_MULTI_SPACE.matcher(PAT_STRAY_ZWJ_VS.matcher(str).replaceAll("")).replaceAll(" ");
    }

    public static boolean containsLatin(String str) {
        if (str == null) {
            return false;
        }
        for (int i2 = 0; i2 < str.length(); i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 'a' && cCharAt <= 'z') {
                return true;
            }
            if (cCharAt >= 'A' && cCharAt <= 'Z') {
                return true;
            }
        }
        return false;
    }

    public static String preprocessContinuous(String str) {
        return preprocessContinuous(str, true);
    }

    public static String preprocessContinuous(String str, boolean z2) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String strReplaceAll = PAT_EDGE_UNDERSCORE.matcher(EmojiPipelineHelper.stripDecorativePreservingEmojis(PAT_DIVIDER_RUNS.matcher(cleanInvisible(str).replace("ـ", "")).replaceAll(" "), PAT_DECORATIVE)).replaceAll(" ");
        if (z2) {
            Matcher matcher = PAT_LEADING_PLUS.matcher(strReplaceAll);
            if (matcher.find()) {
                strReplaceAll = matcher.replaceAll(" زَائِدٌ ");
            }
        }
        return PAT_MULTI_SPACE.matcher(strReplaceAll).replaceAll(" ");
    }

    private static String normalizeVoiceKey(String str) {
        return str == null ? "" : str.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean isVoiceWarmed(TTSEngine tTSEngine, String str) {
        String strNormalizeVoiceKey = normalizeVoiceKey(str);
        boolean z2 = false;
        if (tTSEngine == null || strNormalizeVoiceKey.isEmpty()) {
            return false;
        }
        synchronized (WARM_LOCK) {
            Set<String> set = WARMED_VOICES.get(tTSEngine);
            if (set != null && set.contains(strNormalizeVoiceKey)) {
                z2 = true;
            }
        }
        return z2;
    }

    private static void markVoiceWarmed(TTSEngine tTSEngine, String str) {
        String strNormalizeVoiceKey = normalizeVoiceKey(str);
        if (tTSEngine == null || strNormalizeVoiceKey.isEmpty()) {
            return;
        }
        synchronized (WARM_LOCK) {
            Set<String> hashSet = WARMED_VOICES.get(tTSEngine);
            if (hashSet == null) {
                hashSet = new HashSet<>();
                WARMED_VOICES.put(tTSEngine, hashSet);
            }
            hashSet.add(strNormalizeVoiceKey);
        }
    }

    private static String sampleTextForVoice(TTSEngine tTSEngine, String str) {
        try {
            List<VoiceInfo> voices = tTSEngine.getVoices();
            if (voices == null) {
                return "ا";
            }
            for (VoiceInfo voiceInfo : voices) {
                if (voiceInfo != null && str.equalsIgnoreCase(voiceInfo.getName())) {
                    LanguageInfo language = voiceInfo.getLanguage();
                    if (language == null) {
                        return "ا";
                    }
                    String alpha2Code = language.getAlpha2Code();
                    String name = language.getName();
                    if (alpha2Code != null && !"ar".equalsIgnoreCase(alpha2Code)) {
                        return "a";
                    }
                    if (name == null || name.toLowerCase(Locale.ROOT).startsWith("arabic")) {
                        return "ا";
                    }
                    return "a";
                }
            }
            return "ا";
        } catch (Throwable th) {
            return "ا";
        }
    }

    public static boolean warmUpSingleVoice(TTSEngine tTSEngine, String str) {
        if (tTSEngine == null || str == null || str.trim().isEmpty()) {
            return false;
        }
        String strTrim = str.trim();
        if (isVoiceWarmed(tTSEngine, strTrim)) {
            return false;
        }
        try {
            SynthesisParameters synthesisParameters = new SynthesisParameters();
            synthesisParameters.setVoiceProfile(strTrim);
            synthesisParameters.setRate(1.0d);
            synthesisParameters.setPitch(1.0d);
            synthesisParameters.setVolume(0.0d);
            tTSEngine.speak(sampleTextForVoice(tTSEngine, strTrim), synthesisParameters, DISCARD_CLIENT);
            markVoiceWarmed(tTSEngine, strTrim);
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    public static void warmUpVoice(Context context, TTSEngine tTSEngine) {
        if (tTSEngine == null) {
            return;
        }
        try {
            String strResolveVoice = VoiceSelectorHelper.resolveVoice(context, null);
            if (strResolveVoice == null || strResolveVoice.isEmpty()) {
                strResolveVoice = "Zayd";
            }
            warmUpSingleVoice(tTSEngine, strResolveVoice);
            String strResolveSecondaryVoice = VoiceSelectorHelper.resolveSecondaryVoice(context);
            if (strResolveSecondaryVoice != null && !strResolveSecondaryVoice.isEmpty() && !strResolveSecondaryVoice.equalsIgnoreCase(strResolveVoice)) {
                warmUpSingleVoice(tTSEngine, strResolveSecondaryVoice);
            }
        } catch (Throwable th) {
        }
    }

    public static List<String> getUnwarmedVoices(Context context, TTSEngine tTSEngine, String str) {
        if (tTSEngine == null) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet();
        if (str != null && !str.trim().isEmpty()) {
            linkedHashSet.add(str.trim());
        }
        if (context != null) {
            try {
                String strResolveVoice = VoiceSelectorHelper.resolveVoice(context, null);
                if (strResolveVoice != null && !strResolveVoice.isEmpty()) {
                    linkedHashSet.add(strResolveVoice);
                }
                String strResolveSecondaryVoice = VoiceSelectorHelper.resolveSecondaryVoice(context);
                if (strResolveSecondaryVoice != null && !strResolveSecondaryVoice.isEmpty()) {
                    linkedHashSet.add(strResolveSecondaryVoice);
                }
            } catch (Throwable th) {
            }
        }
        ArrayList arrayList = new ArrayList();
        for (String str2 : linkedHashSet) {
            if (!isVoiceWarmed(tTSEngine, str2)) {
                arrayList.add(str2);
            }
        }
        return arrayList;
    }

    public static void scheduleAllVoicesWarmup(final RHVoiceService rHVoiceService, final RHVoiceService.TtsManager ttsManager, String str) {
        if (rHVoiceService == null || ttsManager == null) {
            return;
        }
        if (str != null && !str.trim().isEmpty()) {
            PENDING_PRIORITY_VOICE = str.trim();
        }
        if (!PREWARM_RUNNING.compareAndSet(false, true)) {
            return;
        }
        Thread thread = new Thread(new Runnable() { // from class: org.pbt.fasih.ArabicSymbolHelper.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Process.setThreadPriority(10);
                } catch (Throwable th) {
                }
                try {
                    Method method = ttsManager.getClass().getMethod("acquireForPrewarm", new Class[0]);
                    long jCurrentTimeMillis = System.currentTimeMillis() + 30000;
                    Thread.sleep(500L);
                    int i2 = 0;
                    while (System.currentTimeMillis() < jCurrentTimeMillis && i2 < 4 && ttsManager.isEngineReady()) {
                        if (rHVoiceService.isSpeaking()) {
                            Thread.sleep(250L);
                        } else {
                            String str2 = ArabicSymbolHelper.PENDING_PRIORITY_VOICE;
                            ArabicSymbolHelper.PENDING_PRIORITY_VOICE = null;
                            try {
                                RHVoiceService.Tts tts = (RHVoiceService.Tts) method.invoke(ttsManager, new Object[0]);
                                if (tts != null) {
                                    try {
                                        if (tts.engine != null) {
                                            List<String> unwarmedVoices = ArabicSymbolHelper.getUnwarmedVoices(rHVoiceService, tts.engine, str2);
                                            if (unwarmedVoices.isEmpty()) {
                                                if (tts != null) {
                                                    ttsManager.release(tts);
                                                    break;
                                                }
                                                break;
                                            } else {
                                                ArabicSymbolHelper.warmUpSingleVoice(tts.engine, unwarmedVoices.get(0));
                                                i2++;
                                                if (tts != null) {
                                                    ttsManager.release(tts);
                                                }
                                                Thread.sleep(80L);
                                            }
                                        }
                                    } catch (Throwable th2) {
                                        if (tts != null) {
                                            ttsManager.release(tts);
                                        }
                                        throw th2;
                                    }
                                }
                                Thread.sleep(200L);
                                if (tts != null) {
                                    ttsManager.release(tts);
                                }
                            } catch (Throwable th3) {
                            }
                        }
                    }
                    ArabicSymbolHelper.PREWARM_RUNNING.set(false);
                    if (ArabicSymbolHelper.PENDING_PRIORITY_VOICE == null || !ttsManager.isEngineReady()) {
                        return;
                    }
                } catch (Throwable th4) {
                    ArabicSymbolHelper.PREWARM_RUNNING.set(false);
                    if (ArabicSymbolHelper.PENDING_PRIORITY_VOICE == null || !ttsManager.isEngineReady()) {
                        return;
                    }
                }
                String str3 = ArabicSymbolHelper.PENDING_PRIORITY_VOICE;
                ArabicSymbolHelper.PENDING_PRIORITY_VOICE = null;
                ArabicSymbolHelper.scheduleAllVoicesWarmup(rHVoiceService, ttsManager, str3);
            }
        }, "RHVoice-AllVoiceWarm");
        thread.setDaemon(true);
        thread.start();
    }

    public static void boostAudioThread() {
        boostAudioThreadPriority();
    }

    public static int boostAudioThreadPriority() {
        try {
            int threadPriority = Process.getThreadPriority(Process.myTid());
            if (threadPriority > -16) {
                Process.setThreadPriority(-16);
            }
            return threadPriority;
        } catch (Throwable th) {
            return 0;
        }
    }

    public static void restoreThreadPriority(int i2) {
        if (i2 != -16) {
            try {
                Process.setThreadPriority(i2);
            } catch (Throwable th) {
            }
        }
    }
}
