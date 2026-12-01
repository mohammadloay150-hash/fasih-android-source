package org.pbt.fasih;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/* JADX INFO: loaded from: classes.dex */
public final class AudioFilter {
    public static volatile String activeVoice;
    private final PcmProcessor processor;
    private final StreamingPcmResampler resampler;
    private final PcmProcessor secProcessor;
    private final boolean separateSecondary;
    private final boolean use48khz;

    /* JADX WARN: Code duplicated, block: B:34:0x0069  */
    /* JADX WARN: Code duplicated, block: B:35:0x006b  */
    /* JADX WARN: Code duplicated, block: B:39:0x0077  */
    /* JADX WARN: Code duplicated, block: B:42:0x0082 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:48:0x008f  */
    /* JADX WARN: Code duplicated, block: B:49:0x0098  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v10 */
    /* JADX WARN: Type inference failed for: r3v11 */
    /* JADX WARN: Type inference failed for: r3v13 */
    /* JADX WARN: Type inference failed for: r3v14 */
    /* JADX WARN: Type inference failed for: r3v15 */
    /* JADX WARN: Type inference failed for: r3v16 */
    /* JADX WARN: Type inference failed for: r3v17 */
    /* JADX WARN: Type inference failed for: r3v18 */
    /* JADX WARN: Type inference failed for: r3v19 */
    /* JADX WARN: Type inference failed for: r3v2 */
    /* JADX WARN: Type inference failed for: r3v20 */
    /* JADX WARN: Type inference failed for: r3v21 */
    /* JADX WARN: Type inference failed for: r3v3 */
    /* JADX WARN: Type inference failed for: r3v4 */
    /* JADX WARN: Type inference failed for: r3v7, types: [boolean] */
    /* JADX WARN: Type inference failed for: r3v8 */
    /* JADX WARN: Type inference failed for: r3v9, types: [boolean] */
    public AudioFilter(Context context, int i2) {
        boolean z2;
        int i3;
        int i4;
        boolean z3;
        ?? r3;
        boolean z4;
        ?? r4;
        int i5;
        boolean z5;
        ?? r5;
        int i6;
        ?? r6;
        StreamingPcmResampler streamingPcmResampler;
        boolean z6 = false;
        if (context == null) {
            z5 = false;
            z2 = false;
            i3 = 0;
            r5 = 0;
            z4 = false;
            i5 = 0;
        } else {
            try {
                SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
                z2 = defaultSharedPreferences.getBoolean("boost_volume", false);
                try {
                    i3 = defaultSharedPreferences.getInt("high_pass_filter", 0);
                    try {
                        r4 = defaultSharedPreferences.getBoolean("use_48khz", false);
                        try {
                            z3 = defaultSharedPreferences.getBoolean("separate_secondary_settings", false);
                            try {
                                z4 = defaultSharedPreferences.getBoolean("sec_boost_volume", false);
                                try {
                                    i5 = defaultSharedPreferences.getInt("sec_high_pass_filter", 0);
                                    try {
                                        z5 = defaultSharedPreferences.getBoolean("sec_use_48khz", false);
                                        z6 = z3 ? 1 : 0;
                                        r5 = r4;
                                    } catch (Throwable th) {
                                        z5 = false;
                                        z6 = z3;
                                        r5 = r4;
                                    }
                                } catch (Throwable th2) {
                                    i5 = 0;
                                }
                            } catch (Throwable th3) {
                                z4 = false;
                                r4 = r4;
                                i5 = z4 ? 1 : 0;
                                z5 = false;
                                z6 = z3;
                                r5 = r4;
                                this.separateSecondary = z6;
                                if (z2) {
                                    i6 = 100;
                                } else {
                                    i6 = 50;
                                }
                                this.processor = new PcmProcessor(i2, 1, i6, i3);
                                this.secProcessor = new PcmProcessor(i2, 1, z4 ? 100 : 50, i5);
                                String str = activeVoice;
                                r6 = r5;
                                r6 = r5;
                                if (z6) {
                                    r6 = r5;
                                    r6 = z5;
                                }
                                r6 = r5;
                                this.use48khz = r6;
                                if (r6 != 0) {
                                    streamingPcmResampler = new StreamingPcmResampler(i2, 1, 48000, 1);
                                } else {
                                    streamingPcmResampler = null;
                                }
                                this.resampler = streamingPcmResampler;
                            }
                        } catch (Throwable th4) {
                            z3 = false;
                            r3 = r4;
                            z4 = z3 ? 1 : 0;
                            r4 = r3;
                            i5 = z4 ? 1 : 0;
                            z5 = false;
                            z6 = z3;
                            r5 = r4;
                            this.separateSecondary = z6;
                            if (z2) {
                                i6 = 100;
                            } else {
                                i6 = 50;
                            }
                            this.processor = new PcmProcessor(i2, 1, i6, i3);
                            this.secProcessor = new PcmProcessor(i2, 1, z4 ? 100 : 50, i5);
                            String str2 = activeVoice;
                            r6 = r5;
                            r6 = r5;
                            if (z6) {
                                r6 = r5;
                                r6 = z5;
                            }
                            r6 = r5;
                            this.use48khz = r6;
                            if (r6 != 0) {
                                streamingPcmResampler = new StreamingPcmResampler(i2, 1, 48000, 1);
                            } else {
                                streamingPcmResampler = null;
                            }
                            this.resampler = streamingPcmResampler;
                        }
                    } catch (Throwable th5) {
                        i4 = 0;
                        z3 = i4 == true ? 1 : 0;
                        r3 = i4;
                        z4 = z3 ? 1 : 0;
                        r4 = r3;
                        i5 = z4 ? 1 : 0;
                        z5 = false;
                        z6 = z3;
                        r5 = r4;
                        this.separateSecondary = z6;
                        if (z2) {
                            i6 = 100;
                        } else {
                            i6 = 50;
                        }
                        this.processor = new PcmProcessor(i2, 1, i6, i3);
                        this.secProcessor = new PcmProcessor(i2, 1, z4 ? 100 : 50, i5);
                        String str3 = activeVoice;
                        r6 = r5;
                        r6 = r5;
                        if (z6) {
                            r6 = r5;
                            r6 = z5;
                        }
                        r6 = r5;
                        this.use48khz = r6;
                        if (r6 != 0) {
                            streamingPcmResampler = new StreamingPcmResampler(i2, 1, 48000, 1);
                        } else {
                            streamingPcmResampler = null;
                        }
                        this.resampler = streamingPcmResampler;
                    }
                } catch (Throwable th6) {
                    i3 = 0;
                    i4 = i3;
                    z3 = i4 == true ? 1 : 0;
                    r3 = i4;
                    z4 = z3 ? 1 : 0;
                    r4 = r3;
                    i5 = z4 ? 1 : 0;
                    z5 = false;
                    z6 = z3;
                    r5 = r4;
                    this.separateSecondary = z6;
                    if (z2) {
                        i6 = 100;
                    } else {
                        i6 = 50;
                    }
                    this.processor = new PcmProcessor(i2, 1, i6, i3);
                    this.secProcessor = new PcmProcessor(i2, 1, z4 ? 100 : 50, i5);
                    String str4 = activeVoice;
                    r6 = r5;
                    r6 = r5;
                    if (z6) {
                        r6 = r5;
                        r6 = z5;
                    }
                    r6 = r5;
                    this.use48khz = r6;
                    if (r6 != 0) {
                        streamingPcmResampler = new StreamingPcmResampler(i2, 1, 48000, 1);
                    } else {
                        streamingPcmResampler = null;
                    }
                    this.resampler = streamingPcmResampler;
                }
            } catch (Throwable th7) {
                z2 = false;
                i3 = 0;
            }
        }
        this.separateSecondary = z6;
        if (z2) {
            i6 = 100;
        } else {
            i6 = 50;
        }
        this.processor = new PcmProcessor(i2, 1, i6, i3);
        this.secProcessor = new PcmProcessor(i2, 1, z4 ? 100 : 50, i5);
        String str5 = activeVoice;
        r6 = r5;
        r6 = r5;
        if (z6 && str5 != null && !BilingualHelper.isArabicVoice(str5)) {
            r6 = r5;
            r6 = z5;
        }
        r6 = r5;
        this.use48khz = r6;
        if (r6 != 0) {
            streamingPcmResampler = new StreamingPcmResampler(i2, 1, 48000, 1);
        } else {
            streamingPcmResampler = null;
        }
        this.resampler = streamingPcmResampler;
    }

    public short[] finish() {
        if (!this.use48khz || this.resampler == null) {
            return new short[0];
        }
        return this.resampler.finish();
    }

    public int getEffectiveSampleRate(int i2) {
        if (this.use48khz) {
            return 48000;
        }
        return i2;
    }

    public boolean is48khz() {
        return this.use48khz;
    }

    public short[] process(short[] sArr) {
        if (sArr == null || sArr.length == 0) {
            return sArr;
        }
        String str = activeVoice;
        short[] sArrProcess = ((this.separateSecondary && (str != null && !BilingualHelper.isArabicVoice(str))) ? this.secProcessor : this.processor).process(sArr);
        if (this.use48khz && this.resampler != null) {
            return this.resampler.process(sArrProcess);
        }
        return sArrProcess;
    }
}
