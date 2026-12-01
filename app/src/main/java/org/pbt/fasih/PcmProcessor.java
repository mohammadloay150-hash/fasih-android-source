package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final class PcmProcessor {
    private static final double COMP_RANGE = 7000.0d;
    private static final double COMP_THRESHOLD = 20000.0d;
    private static final double MAX_HPF_HZ = 210.0d;
    private static final double MIN_HPF_HZ = 35.0d;
    private static final double SOFT_HEADROOM = 5800.0d;
    private static final double SOFT_KNEE = 26000.0d;
    private final double a1;
    private final double a2;
    private final double attackCoeff;

    /* JADX INFO: renamed from: b0, reason: collision with root package name */
    private final double f5376b0;
    private final double b1;
    private final double b2;
    final int channels;
    private final double[] env;
    final float gain;
    final boolean highPassEnabled;
    private final double[] prevHpSample;
    private final double releaseCoeff;
    final int sampleRate;
    private final double[] sibEnv;
    private final double sibReleaseCoeff;

    /* JADX INFO: renamed from: z1, reason: collision with root package name */
    private final double[] f5377z1;
    private final double[] z2;

    public PcmProcessor(int i2, int i3, int i4, int i5) {
        this.sampleRate = i2 <= 0 ? 24000 : i2;
        this.channels = i3 <= 0 ? 1 : i3;
        if (i4 == 50) {
            this.gain = 1.0f;
        } else if (i4 < 50) {
            this.gain = (float) Math.pow(((double) Math.max(0, i4)) / 50.0d, 1.8d);
        } else {
            this.gain = (((Math.min(100, i4) - 50) / 50.0f) * 1.85f) + 1.0f;
        }
        if (i5 > 0) {
            double dPow = Math.pow(6.0d, ((double) (Math.min(100, i5) - 1)) / 99.0d) * MIN_HPF_HZ;
            double d2 = ((double) this.sampleRate) * 0.4d;
            double d3 = ((dPow > d2 ? d2 : dPow) * 6.283185307179586d) / ((double) this.sampleRate);
            double dCos = Math.cos(d3);
            double dSin = Math.sin(d3) / Math.sqrt(2.0d);
            double d4 = dSin + 1.0d;
            double d5 = dCos + 1.0d;
            this.f5376b0 = (0.5d * d5) / d4;
            this.b1 = (-d5) / d4;
            this.b2 = this.f5376b0;
            this.a1 = (dCos * (-2.0d)) / d4;
            this.a2 = (1.0d - dSin) / d4;
            this.highPassEnabled = true;
        } else {
            this.f5376b0 = 1.0d;
            this.b1 = 0.0d;
            this.b2 = 0.0d;
            this.a1 = 0.0d;
            this.a2 = 0.0d;
            this.highPassEnabled = false;
        }
        this.f5377z1 = new double[this.channels];
        this.z2 = new double[this.channels];
        this.env = new double[this.channels];
        this.sibEnv = new double[this.channels];
        this.prevHpSample = new double[this.channels];
        this.attackCoeff = Math.exp((-1.0d) / (((double) this.sampleRate) * 4.0E-4d));
        this.releaseCoeff = Math.exp((-1.0d) / (((double) this.sampleRate) * 0.065d));
        this.sibReleaseCoeff = Math.exp((-1.0d) / (((double) this.sampleRate) * 0.008d));
    }

    public short[] process(short[] sArr) {
        double d2;
        double d3;
        if (sArr == null || sArr.length == 0) {
            return sArr;
        }
        if (this.gain == 1.0f && !this.highPassEnabled) {
            return sArr;
        }
        short[] sArr2 = new short[sArr.length];
        double d4 = this.gain;
        int i2 = 0;
        boolean z2 = d4 > 1.0d;
        while (i2 < sArr.length) {
            int i3 = i2 % this.channels;
            double d5 = sArr[i2];
            if (this.highPassEnabled) {
                double d6 = (this.f5376b0 * d5) + this.f5377z1[i3];
                double d7 = ((this.b1 * d5) - (this.a1 * d6)) + this.z2[i3];
                double d8 = (this.b2 * d5) - (this.a2 * d6);
                this.f5377z1[i3] = d7;
                this.z2[i3] = d8;
                d5 = d6;
            }
            double d9 = d5 * d4;
            if (z2) {
                double dAbs = Math.abs(d5 - this.prevHpSample[i3]) * 0.65d;
                this.prevHpSample[i3] = d5;
                double d10 = this.sibEnv[i3];
                if (dAbs > d10) {
                    d2 = dAbs + (this.attackCoeff * (d10 - dAbs));
                } else {
                    d2 = dAbs + (this.sibReleaseCoeff * (d10 - dAbs));
                }
                this.sibEnv[i3] = d2;
                double dAbs2 = Math.abs(d9);
                double dMax = Math.max(dAbs2, (0.85d * dAbs2) + (d2 * d4 * 0.25d));
                double d11 = this.env[i3];
                double d12 = dMax > d11 ? dMax + (this.attackCoeff * 0.25d * (d11 - dMax)) : dMax + (this.releaseCoeff * (d11 - dMax));
                this.env[i3] = d12;
                if (d12 <= COMP_THRESHOLD) {
                    d3 = 1.0d;
                } else {
                    double d13 = d12 - COMP_THRESHOLD;
                    d3 = (((d13 / (d13 + COMP_RANGE)) * COMP_RANGE) + COMP_THRESHOLD) / d12;
                }
                d9 *= d3;
            } else {
                d4 = d4;
            }
            double dAbs3 = Math.abs(d9);
            if (dAbs3 > SOFT_KNEE) {
                double dTanh = (Math.tanh((dAbs3 - SOFT_KNEE) / SOFT_HEADROOM) * SOFT_HEADROOM) + SOFT_KNEE;
                if (d9 < 0.0d) {
                    dTanh = -dTanh;
                }
                d9 = dTanh;
            }
            long jRound = Math.round(d9);
            if (jRound > 32767) {
                jRound = 32767;
            } else if (jRound < -32768) {
                jRound = -32768;
            }
            sArr2[i2] = (short) jRound;
            i2++;
            d4 = d4;
        }
        return sArr2;
    }
}
