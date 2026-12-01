package org.pbt.fasih;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class BilingualHelper {
    private static final String TAG = "ArabicTTS.Bilingual";
    private static final Pattern PAT_VOWEL_BEFORE_SHADDA = Pattern.compile("([\\u064B-\\u0650\\u0652]+)\\u0651");
    private static final Pattern PAT_DUP_DIAC = Pattern.compile("([\\u064B-\\u0652])\\1+");
    private static final Pattern PAT_INVISIBLE_TTS = Pattern.compile("[\\u00AD\\u061C\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u2069\\uFEFF]+");
    public static double lastRequestRate = 1.0d;
    public static double lastRequestPitch = 1.0d;

    public static SynthesisParameters getSecondaryParameters(Context context, SynthesisParameters synthesisParameters) {
        double d2;
        double d3;
        if (synthesisParameters == null) {
            return null;
        }
        if (context == null) {
            return synthesisParameters;
        }
        try {
            SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
            if (!defaultSharedPreferences.getBoolean("separate_secondary_settings", false)) {
                return synthesisParameters;
            }
            SynthesisParameters synthesisParameters2 = new SynthesisParameters();
            if (defaultSharedPreferences.getBoolean("sec_allow_screen_reader_rate_pitch", true)) {
                d2 = lastRequestRate;
                d3 = lastRequestPitch;
            } else {
                d2 = ((double) (defaultSharedPreferences.getInt("sec_speech_rate", 50) + 50)) / 100.0d;
                d3 = ((double) (defaultSharedPreferences.getInt("sec_speech_pitch", 50) + 50)) / 100.0d;
            }
            if (d2 < 0.2d) {
                d2 = 0.2d;
            }
            if (d2 > 8.0d) {
                d2 = 8.0d;
            }
            synthesisParameters2.setRate(d2);
            if (d3 < 0.3d) {
                d3 = 0.3d;
            }
            if (d3 > 2.5d) {
                d3 = 2.5d;
            }
            synthesisParameters2.setPitch(d3);
            double d4 = ((double) defaultSharedPreferences.getInt("sec_speech_volume", 100)) / 100.0d;
            if (d4 < 0.0d) {
                d4 = 0.0d;
            }
            if (d4 > 4.0d) {
                d4 = 4.0d;
            }
            synthesisParameters2.setVolume(d4);
            synthesisParameters2.setSSMLMode(synthesisParameters.getSSMLMode());
            synthesisParameters2.setVoiceProfile(VoiceSelectorHelper.resolveSecondaryVoice(context));
            return synthesisParameters2;
        } catch (Throwable th) {
            return synthesisParameters;
        }
    }

    public static boolean hasArabic(String str) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt >= 1536 && cCharAt <= 1791) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasDigit(String str) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            if (BilingualSegmenter.isDigit(str.charAt(i2))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasDigitOrEmoji(String str) {
        if (str == null) {
            return false;
        }
        return hasDigit(str) || hasEmoji(str);
    }

    public static boolean hasEmoji(String str) {
        return EmojiPipelineHelper.hasEmoji(str);
    }

    public static boolean hasLatin(String str) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            if (BilingualSegmenter.isLatinLetter(str.charAt(i2))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isArabicVoice(Context context, String str) {
        return VoiceCatalog.isArabicVoice(context, str);
    }

    public static boolean isArabicVoice(String str) {
        return isArabicVoice(null, str);
    }

    public static boolean isBilingual(Context context) {
        if (context == null) {
            return true;
        }
        try {
            return PreferenceManager.getDefaultSharedPreferences(context).getBoolean("use_bilingual", true);
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX WARN: Code duplicated, block: B:34:0x0084  */
    public static String processMixed(RHVoiceService rHVoiceService, String str) {
        boolean z2;
        boolean z3;
        boolean z4;
        String strResolveEngineVoiceName;
        String strPreprocessContinuous;
        VoiceCustomizationHelper.syncSettings(rHVoiceService);
        if (str == null || str.trim().isEmpty()) {
            return str;
        }
        String strSeparateAbd = FasihPrepHelper.separateAbd(ArabicTextNormalizer.normalizePresentationForms(UserDictEngine.prepareForPreprocessing(UserDictEngine.cleanBeforeDictionaries(KeyboardDiacriticHelper.expandInSsmlOrContext(str)))));
        boolean zShouldKeepDigitsForSecondary = shouldKeepDigitsForSecondary(rHVoiceService);
        if (rHVoiceService != null) {
            try {
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(rHVoiceService);
                z2 = defaultSharedPreferences.getBoolean("diacritize_arabic", true);
                try {
                    z4 = defaultSharedPreferences.getBoolean("pause_sukoon", true);
                    z3 = z2;
                } catch (Throwable th) {
                    z3 = z2;
                    z4 = true;
                }
            } catch (Throwable th2) {
                z2 = true;
            }
        } else {
            z4 = true;
            z3 = true;
        }
        if (rHVoiceService == null || !isBilingual(rHVoiceService)) {
            strResolveEngineVoiceName = "context_auto";
        } else {
            try {
                String string = PreferenceManager.getDefaultSharedPreferences(rHVoiceService).getString("voice_for_numbers", "context_auto");
                if (string == null || string.trim().isEmpty() || "context_auto".equalsIgnoreCase(string.trim()) || (strResolveEngineVoiceName = VoiceCatalog.resolveEngineVoiceName(rHVoiceService, string.trim())) == null || strResolveEngineVoiceName.isEmpty()) {
                    strResolveEngineVoiceName = "context_auto";
                }
            } catch (Throwable th3) {
            }
        }
        if (!"context_auto".equalsIgnoreCase(strResolveEngineVoiceName)) {
            strSeparateAbd = NumberRoutingHelper.routeNumbers(rHVoiceService, strSeparateAbd, strResolveEngineVoiceName, isArabicVoice(rHVoiceService, strResolveEngineVoiceName), z3, z4);
        }
        if (!hasArabic(strSeparateAbd)) {
            if (UserDictEngine.containsUserPlaceholder(strSeparateAbd) || zShouldKeepDigitsForSecondary || NumberRoutingHelper.hasAnySlot(strSeparateAbd)) {
                return strSeparateAbd;
            }
            if (!hasDigit(strSeparateAbd) || hasLatin(strSeparateAbd) || hasEmoji(strSeparateAbd)) {
                return EmojiPipelineHelper.processStandaloneEmojiInMixed(rHVoiceService, strSeparateAbd, z3, z4);
            }
            String strNormalize = ArabicTextNormalizer.normalize(strSeparateAbd, false);
            if (!hasArabic(strNormalize)) {
                return strSeparateAbd;
            }
            if (z3 && rHVoiceService != null) {
                strNormalize = rHVoiceService.diacritizeArabicChunk(strNormalize);
            }
            String strTanweenPost = FasihPrepHelper.tanweenPost(strNormalize);
            if (z4) {
                strTanweenPost = FasihPrepHelper.tanweenPost(FasihPrepHelper.pausalEnding(strTanweenPost));
            }
            return FasihPrepHelper.markWasl(strTanweenPost);
        }
        ArrayList arrayList = new ArrayList();
        String strProtectLatin = FasihPrepHelper.protectLatin(strSeparateAbd, zShouldKeepDigitsForSecondary ? "secondary" : "auto", arrayList);
        List<BilingualSegmenter.Segment> listSplit = BilingualSegmenter.split(rHVoiceService, strProtectLatin, "Zayd");
        if (listSplit == null || listSplit.isEmpty()) {
            return FasihPrepHelper.unprotectLatin(strProtectLatin, arrayList);
        }
        StringBuilder sb = new StringBuilder(strProtectLatin.length() + 16);
        int size = listSplit.size();
        for (int i2 = 0; i2 < size; i2++) {
            BilingualSegmenter.Segment segment = listSplit.get(i2);
            if (segment.text != null && segment.text.length() == 1 && NumberRoutingHelper.isSlotChar(segment.text.charAt(0))) {
                strPreprocessContinuous = segment.text;
            } else {
                boolean z5 = segment.isArabic;
                strPreprocessContinuous = segment.text;
                if (z5) {
                    String strNormalize2 = ArabicTextNormalizer.normalize(strPreprocessContinuous, false);
                    if (!ArabicTextNormalizer.isPreDiacritizedSpelling(strNormalize2)) {
                        if (z3 && rHVoiceService != null) {
                            strNormalize2 = rHVoiceService.diacritizeArabicChunk(strNormalize2);
                        }
                        strNormalize2 = FasihPrepHelper.tanweenPost(strNormalize2);
                        if (z4 && i2 == size - 1) {
                            strNormalize2 = FasihPrepHelper.tanweenPost(FasihPrepHelper.pausalEnding(strNormalize2));
                        }
                    }
                    strPreprocessContinuous = FasihPrepHelper.markWasl(strNormalize2);
                } else if (!hasEmoji(strPreprocessContinuous)) {
                    strPreprocessContinuous = ArabicSymbolHelper.preprocessContinuous(strPreprocessContinuous, !hasLatin(strPreprocessContinuous));
                }
            }
            sb.append(strPreprocessContinuous);
        }
        return FasihPrepHelper.unprotectLatin(sb.toString(), arrayList);
    }

    public static String sanitizeResolvedForTts(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String strReplaceAll = PAT_INVISIBLE_TTS.matcher(str).replaceAll("");
        if (strReplaceAll.indexOf(1600) >= 0) {
            strReplaceAll = strReplaceAll.replace("ـ", "");
        }
        if (strReplaceAll.indexOf(1617) >= 0) {
            strReplaceAll = PAT_VOWEL_BEFORE_SHADDA.matcher(strReplaceAll).replaceAll("ّ$1");
        }
        return hasArabic(strReplaceAll) ? PAT_DUP_DIAC.matcher(strReplaceAll).replaceAll("$1") : strReplaceAll;
    }

    public static boolean shouldKeepDigitsForSecondary(Context context) {
        if (context != null && isBilingual(context)) {
            try {
                String string = PreferenceManager.getDefaultSharedPreferences(context).getString("voice_for_numbers", "context_auto");
                return (string == null || string.isEmpty() || "context_auto".equalsIgnoreCase(string) || isArabicVoice(context, string)) ? false : true;
            } catch (Throwable th) {
            }
        }
        return false;
    }

    private static void speakChunk(TTSEngine tTSEngine, TTSClient tTSClient, String str, String str2, SynthesisParameters synthesisParameters) {
        if (str == null) {
            return;
        }
        String strSanitizeResolvedForTts = sanitizeResolvedForTts(NumberRoutingHelper.resolveAllSlots(UserDictEngine.resolveAllPlaceholders(str)));
        if ("Zayd".equalsIgnoreCase(str2)) {
            if (strSanitizeResolvedForTts.indexOf(1649) >= 0) {
                strSanitizeResolvedForTts = strSanitizeResolvedForTts.replace((char) 1649, (char) 1575);
            }
            if (strSanitizeResolvedForTts.indexOf(1611) >= 0) {
                strSanitizeResolvedForTts = strSanitizeResolvedForTts.replace("ًا", "ً").replace("اً", "ً");
            }
        }
        if (strSanitizeResolvedForTts.trim().isEmpty()) {
            return;
        }
        try {
            SynthesisParameters synthesisParameters2 = new SynthesisParameters();
            if (synthesisParameters != null) {
                synthesisParameters2.setRate(synthesisParameters.getRate());
                synthesisParameters2.setPitch(synthesisParameters.getPitch());
                synthesisParameters2.setVolume(synthesisParameters.getVolume());
                synthesisParameters2.setSSMLMode(synthesisParameters.getSSMLMode());
            }
            synthesisParameters2.setVoiceProfile(str2);
            AudioFilter.activeVoice = str2;
            tTSEngine.speak(strSanitizeResolvedForTts, synthesisParameters2, tTSClient);
        } catch (Exception e2) {
            Log.e(TAG, "Speech error", e2);
        }
    }

    public static void speakDirectChunk(TTSEngine tTSEngine, TTSClient tTSClient, String str, String str2, SynthesisParameters synthesisParameters) {
        speakChunk(tTSEngine, tTSClient, str, str2, synthesisParameters);
    }

    /* JADX WARN: Code duplicated, block: B:99:0x0145  */
    public static void synthesize(RHVoiceService rHVoiceService, TTSEngine tTSEngine, TTSClient tTSClient, String str, SynthesisParameters synthesisParameters) {
        String strResolveVoice;
        SynthesisParameters secondaryParameters;
        VoiceCustomizationHelper.syncSettings(rHVoiceService);
        if (str == null || str.trim().isEmpty() || tTSEngine == null || tTSClient == null) {
            return;
        }
        if (synthesisParameters == null || (strResolveVoice = synthesisParameters.getVoiceProfile()) == null || strResolveVoice.isEmpty() || !isArabicVoice(rHVoiceService, strResolveVoice)) {
            strResolveVoice = null;
        }
        if (strResolveVoice == null) {
            strResolveVoice = VoiceSelectorHelper.resolveVoice(rHVoiceService, null);
        }
        if (strResolveVoice == null || strResolveVoice.isEmpty() || !isArabicVoice(rHVoiceService, strResolveVoice)) {
            strResolveVoice = VoiceSelectorHelper.resolveVoice(rHVoiceService, null);
        }
        List<BilingualSegmenter.Segment> listSplit = BilingualSegmenter.split(rHVoiceService, str, strResolveVoice);
        if (listSplit == null || listSplit.isEmpty()) {
            speakChunk(tTSEngine, tTSClient, str, strResolveVoice, synthesisParameters);
            return;
        }
        int size = listSplit.size();
        for (int i2 = 0; i2 < size && (rHVoiceService == null || rHVoiceService.isSpeaking()); i2++) {
            BilingualSegmenter.Segment segment = listSplit.get(i2);
            String strPreprocessContinuous = segment.text;
            if (strPreprocessContinuous != null && !strPreprocessContinuous.trim().isEmpty()) {
                String strResolveSecondaryVoice = segment.voice != null ? segment.voice : segment.isArabic ? strResolveVoice : VoiceSelectorHelper.resolveSecondaryVoice(rHVoiceService);
                if (strResolveSecondaryVoice == null || strResolveSecondaryVoice.isEmpty()) {
                    strResolveSecondaryVoice = strResolveVoice;
                }
                if (strPreprocessContinuous.length() == 1 && NumberRoutingHelper.isSlotChar(strPreprocessContinuous.charAt(0))) {
                    String strResolveAllSlots = NumberRoutingHelper.resolveAllSlots(strPreprocessContinuous);
                    SynthesisParameters secondaryParameters2 = isArabicVoice(rHVoiceService, strResolveSecondaryVoice) ? synthesisParameters : getSecondaryParameters(rHVoiceService, synthesisParameters);
                    if (strResolveAllSlots != null && !strResolveAllSlots.trim().isEmpty() && !ArabicSymbolHelper.isPunctuationOnlyChunk(strResolveAllSlots)) {
                        speakChunk(tTSEngine, tTSClient, strResolveAllSlots, strResolveSecondaryVoice, secondaryParameters2);
                        if (tTSClient instanceof SegmentFinishable) {
                            ((SegmentFinishable) tTSClient).finishSegment();
                        }
                    }
                } else {
                    if (isArabicVoice(rHVoiceService, strResolveSecondaryVoice)) {
                        strPreprocessContinuous = EmojiPipelineHelper.replaceAndDiacritizeArabicEmojiChunk(rHVoiceService, strPreprocessContinuous);
                        if (hasDigit(strPreprocessContinuous)) {
                            strPreprocessContinuous = ArabicTextNormalizer.normalize(strPreprocessContinuous, false);
                        }
                        if (strPreprocessContinuous != null && strPreprocessContinuous.length() > 1 && ArabicTextNormalizer.getSingleCharName(strPreprocessContinuous) == null) {
                            strPreprocessContinuous = ArabicSymbolHelper.cleanPostEmoji(ArabicSymbolHelper.preprocessContinuous(strPreprocessContinuous, !hasLatin(strPreprocessContinuous)));
                        }
                        secondaryParameters = synthesisParameters;
                    } else {
                        secondaryParameters = getSecondaryParameters(rHVoiceService, synthesisParameters);
                        if (hasDigit(strPreprocessContinuous)) {
                            strPreprocessContinuous = VoiceCustomizationHelper.formatEnglishDigitsIfNeeded(strPreprocessContinuous);
                        }
                        if (strPreprocessContinuous != null && strPreprocessContinuous.length() > 1) {
                            boolean zHasEmoji = hasEmoji(strPreprocessContinuous);
                            strPreprocessContinuous = ArabicSymbolHelper.preprocessContinuous(strPreprocessContinuous, false);
                            if (!zHasEmoji) {
                                strPreprocessContinuous = ArabicSymbolHelper.cleanPostEmoji(strPreprocessContinuous);
                            }
                        }
                    }
                    String strResolveAllSlots2 = NumberRoutingHelper.resolveAllSlots(UserDictEngine.resolveAllPlaceholders(strPreprocessContinuous));
                    if (size > 1) {
                        if (i2 > 0) {
                            strResolveAllSlots2 = ArabicSymbolHelper.stripLeadingBoundaryPunctuation(strResolveAllSlots2);
                        }
                        if (!ArabicSymbolHelper.isPunctuationOnlyChunk(strResolveAllSlots2)) {
                            speakChunk(tTSEngine, tTSClient, strResolveAllSlots2, strResolveSecondaryVoice, secondaryParameters);
                            if (tTSClient instanceof SegmentFinishable) {
                                ((SegmentFinishable) tTSClient).finishSegment();
                            }
                        }
                    } else {
                        speakChunk(tTSEngine, tTSClient, strResolveAllSlots2, strResolveSecondaryVoice, secondaryParameters);
                        if (tTSClient instanceof SegmentFinishable) {
                            ((SegmentFinishable) tTSClient).finishSegment();
                        }
                    }
                }
            }
        }
        if (synthesisParameters != null) {
            synthesisParameters.setVoiceProfile(strResolveVoice);
        }
    }
}
