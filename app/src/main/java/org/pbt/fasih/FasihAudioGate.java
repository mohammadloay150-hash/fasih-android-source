package org.pbt.fasih;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class FasihAudioGate {
    private static final int BLOCK = 48;
    private static final double CEIL = 31783.989999999998d;
    private static final double RELEASE = 1.024d;
    private static final int SILENCE_TH = 50;
    private int sampleRate = 24000;
    private boolean leading = true;
    private final List<short[]> heldSilence = new ArrayList();
    private double[] heldBlock = null;
    private final double[] blockBufA = new double[BLOCK];
    private final double[] blockBufB = new double[BLOCK];
    private boolean useBufA = true;
    private double heldPeak = 0.0d;
    private double limiterGain = 1.0d;
    private double[] carry = new double[0];

    public synchronized void reset(int i2) {
        if (i2 <= 0) {
            i2 = 24000;
        }
        this.sampleRate = i2;
        this.leading = true;
        this.heldSilence.clear();
        this.heldBlock = null;
        this.useBufA = true;
        this.heldPeak = 0.0d;
        this.limiterGain = 1.0d;
        this.carry = new double[0];
    }

    public synchronized short[] processChunk(short[] sArr) {
        if (sArr != null) {
            if (sArr.length != 0) {
                short[] sArrGate = gate(sArr);
                if (sArrGate != null && sArrGate.length != 0) {
                    return limitLookahead(sArrGate);
                }
                return null;
            }
        }
        return null;
    }

    public synchronized short[] finishChunk(boolean z2) {
        short[] sArrBuildTail = buildTail(z2);
        short[] sArrLimitLookahead = (sArrBuildTail == null || sArrBuildTail.length <= 0) ? null : limitLookahead(sArrBuildTail);
        short[] sArrFlushLimiter = flushLimiter();
        if (!z2) {
            this.leading = true;
        }
        int length = sArrLimitLookahead != null ? sArrLimitLookahead.length : 0;
        int length2 = sArrFlushLimiter != null ? sArrFlushLimiter.length : 0;
        int i2 = length + length2;
        if (i2 == 0) {
            return null;
        }
        short[] sArr = new short[i2];
        if (length > 0) {
            System.arraycopy(sArrLimitLookahead, 0, sArr, 0, length);
        }
        if (length2 > 0) {
            System.arraycopy(sArrFlushLimiter, 0, sArr, length, length2);
        }
        return sArr;
    }

    private short[] gate(short[] sArr) {
        short s2 = -2147483648;
        short s3 = 2147483647;
        for (short s4 : sArr) {
            if (s4 > s2) {
                s2 = s4;
            }
            if (s4 < s3) {
                s3 = s4;
            }
        }
        boolean z2 = s2 < 50 && s3 > -50;
        if (this.leading) {
            if (z2) {
                return null;
            }
            int i2 = 0;
            while (true) {
                if (i2 >= sArr.length) {
                    i2 = 0;
                    break;
                }
                if (sArr[i2] >= 50 || sArr[i2] <= -50) {
                    break;
                }
                i2++;
            }
            int iMax = Math.max(0, i2 - (this.sampleRate / 125));
            this.leading = false;
            if (iMax != 0) {
                int length = sArr.length - iMax;
                short[] sArr2 = new short[length];
                System.arraycopy(sArr, iMax, sArr2, 0, length);
                sArr = sArr2;
            }
            return splitTrailingSilence(sArr);
        }
        if (z2) {
            this.heldSilence.add(sArr);
            return null;
        }
        if (!this.heldSilence.isEmpty()) {
            int length2 = sArr.length;
            int size = this.heldSilence.size();
            for (int i3 = 0; i3 < size; i3++) {
                length2 += this.heldSilence.get(i3).length;
            }
            short[] sArr3 = new short[length2];
            int length3 = 0;
            for (short[] sArr4 : this.heldSilence) {
                System.arraycopy(sArr4, 0, sArr3, length3, sArr4.length);
                length3 += sArr4.length;
            }
            System.arraycopy(sArr, 0, sArr3, length3, sArr.length);
            this.heldSilence.clear();
            sArr = sArr3;
        }
        return splitTrailingSilence(sArr);
    }

    private short[] splitTrailingSilence(short[] sArr) {
        int length = sArr.length - 1;
        while (length >= 0 && sArr[length] < 50 && sArr[length] > -50) {
            length--;
        }
        if (length >= sArr.length - 1) {
            return sArr;
        }
        int i2 = length + 1;
        short[] sArr2 = new short[i2];
        System.arraycopy(sArr, 0, sArr2, 0, i2);
        int length2 = sArr.length - i2;
        short[] sArr3 = new short[length2];
        System.arraycopy(sArr, i2, sArr3, 0, length2);
        this.heldSilence.add(sArr3);
        return sArr2;
    }

    private short[] buildTail(boolean z2) {
        if (this.heldSilence.isEmpty()) {
            return null;
        }
        int i2 = (this.sampleRate * (z2 ? 60 : 15)) / 1000;
        if (i2 <= 0) {
            this.heldSilence.clear();
            return null;
        }
        int size = this.heldSilence.size();
        int length = 0;
        for (int i3 = 0; i3 < size; i3++) {
            length += this.heldSilence.get(i3).length;
        }
        int iMin = Math.min(length, i2);
        short[] sArr = new short[iMin];
        int i4 = 0;
        for (short[] sArr2 : this.heldSilence) {
            int iMin2 = Math.min(sArr2.length, iMin - i4);
            if (iMin2 <= 0) {
                break;
            }
            System.arraycopy(sArr2, 0, sArr, i4, iMin2);
            i4 += iMin2;
        }
        this.heldSilence.clear();
        return sArr;
    }

    private int emitHeld(double d2, short[] sArr, int i2) {
        double[] dArr = this.heldBlock;
        if (dArr == null || dArr.length == 0) {
            return i2;
        }
        double dMin = Math.min(this.limiterGain, CEIL / Math.max(this.heldPeak, 1.0E-9d));
        double dMin2 = Math.min(Math.min(1.0d, CEIL / Math.max(Math.max(this.heldPeak, d2), 1.0E-9d)), Math.min(RELEASE * dMin, 1.0d));
        double length = (dMin2 - dMin) / ((double) dArr.length);
        int i3 = 0;
        while (i3 < dArr.length) {
            dMin += length;
            long jRound = Math.round(dArr[i3] * dMin);
            if (jRound > 32767) {
                jRound = 32767;
            } else if (jRound < -32768) {
                jRound = -32768;
            }
            sArr[i2] = (short) jRound;
            i3++;
            i2++;
        }
        this.limiterGain = dMin2;
        return i2;
    }

    private static double blockPeak(double[] dArr, int i2) {
        double d2 = 0.0d;
        for (int i3 = 0; i3 < i2; i3++) {
            double dAbs = Math.abs(dArr[i3]);
            if (dAbs > d2) {
                d2 = dAbs;
            }
        }
        return d2;
    }

    public synchronized short[] limitLookahead(short[] sArr) {
        if (sArr != null) {
            if (sArr.length != 0) {
                int length = this.carry.length;
                int length2 = sArr.length + length;
                int i2 = (length2 / BLOCK) * BLOCK;
                int length3 = (this.heldBlock != null ? this.heldBlock.length : 0) + i2;
                short[] sArrCopyOf = new short[length3];
                int iEmitHeld = 0;
                for (int i3 = 0; i3 < i2; i3 += BLOCK) {
                    double[] dArr = this.useBufA ? this.blockBufA : this.blockBufB;
                    this.useBufA = !this.useBufA;
                    for (int i4 = 0; i4 < BLOCK; i4++) {
                        int i5 = i3 + i4;
                        dArr[i4] = i5 < length ? this.carry[i5] : sArr[i5 - length];
                    }
                    double dBlockPeak = blockPeak(dArr, BLOCK);
                    iEmitHeld = emitHeld(dBlockPeak, sArrCopyOf, iEmitHeld);
                    this.heldBlock = dArr;
                    this.heldPeak = dBlockPeak;
                }
                int i6 = length2 - i2;
                double[] dArr2 = new double[i6];
                for (int i7 = 0; i7 < i6; i7++) {
                    int i8 = i2 + i7;
                    dArr2[i7] = i8 < length ? this.carry[i8] : sArr[i8 - length];
                }
                this.carry = dArr2;
                if (iEmitHeld == 0) {
                    return null;
                }
                if (iEmitHeld != length3) {
                    sArrCopyOf = Arrays.copyOf(sArrCopyOf, iEmitHeld);
                }
                return sArrCopyOf;
            }
        }
        return null;
    }

    public synchronized short[] flushLimiter() {
        int length = (this.heldBlock != null ? this.heldBlock.length : 0) + this.carry.length;
        if (length == 0) {
            this.carry = new double[0];
            this.heldBlock = null;
            this.heldPeak = 0.0d;
            return null;
        }
        short[] sArrCopyOf = new short[length];
        double[] dArr = this.carry;
        this.carry = new double[0];
        double dBlockPeak = dArr.length > 0 ? blockPeak(dArr, dArr.length) : 0.0d;
        int iEmitHeld = emitHeld(dBlockPeak, sArrCopyOf, 0);
        this.heldBlock = dArr;
        this.heldPeak = dBlockPeak;
        int iEmitHeld2 = emitHeld(0.0d, sArrCopyOf, iEmitHeld);
        this.heldBlock = null;
        this.heldPeak = 0.0d;
        if (iEmitHeld2 == 0) {
            return null;
        }
        if (iEmitHeld2 != length) {
            sArrCopyOf = Arrays.copyOf(sArrCopyOf, iEmitHeld2);
        }
        return sArrCopyOf;
    }
}
