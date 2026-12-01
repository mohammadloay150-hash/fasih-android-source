package org.pbt.fasih;

import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public final class StreamingPcmResampler {
    private static final int TAIL_KEEP = 3;
    private boolean finished;
    private float[] history;
    private int historyFrames;
    private final boolean identity;
    private double nextPosition;
    private final int sourceChannels;
    private final int sourceRate;
    private final double sourceStep;
    private boolean started;
    private final int targetChannels;
    private final int targetRate;

    public StreamingPcmResampler(int i2, int i3, int i4, int i5) {
        this.sourceRate = Math.max(1, i2);
        this.sourceChannels = Math.max(1, i3);
        this.targetRate = Math.max(1, i4);
        this.targetChannels = Math.max(1, i5);
        this.sourceStep = ((double) this.sourceRate) / ((double) this.targetRate);
        this.identity = this.sourceRate == this.targetRate && this.sourceChannels == this.targetChannels;
        this.history = new float[0];
        this.historyFrames = 0;
        this.nextPosition = 0.0d;
        this.started = false;
        this.finished = false;
    }

    public short[] process(short[] sArr) {
        int i2 = 0;
        if (this.finished || sArr == null || sArr.length == 0) {
            return new short[0];
        }
        if (this.identity) {
            return sArr;
        }
        int length = sArr.length / this.sourceChannels;
        if (length <= 0) {
            return new short[0];
        }
        appendInputFrames(sArr, length);
        if (!this.started) {
            this.started = true;
            this.nextPosition = 0.0d;
        }
        double dMax = Math.max(0.0d, this.historyFrames - 2);
        if (this.nextPosition >= dMax) {
            return new short[0];
        }
        int iMax = Math.max(1, ((int) Math.ceil((dMax - this.nextPosition) / this.sourceStep)) + 1);
        short[] sArrCopyOf = new short[this.targetChannels * iMax];
        while (this.nextPosition < dMax) {
            if (i2 >= iMax) {
                iMax *= 2;
                sArrCopyOf = Arrays.copyOf(sArrCopyOf, this.targetChannels * iMax);
            }
            emitInterpolatedFrame(sArrCopyOf, i2, this.nextPosition);
            i2++;
            this.nextPosition += this.sourceStep;
        }
        compactHistory();
        if (i2 == iMax) {
            return sArrCopyOf;
        }
        return Arrays.copyOf(sArrCopyOf, i2 * this.targetChannels);
    }

    public short[] finish() {
        if (this.finished) {
            return new short[0];
        }
        this.finished = true;
        if (this.identity || this.historyFrames == 0) {
            return new short[0];
        }
        double d2 = this.historyFrames;
        if (this.nextPosition < d2) {
            int iMax = Math.max(1, ((int) Math.ceil((d2 - this.nextPosition) / this.sourceStep)) + 1);
            short[] sArrCopyOf = new short[this.targetChannels * iMax];
            int i2 = 0;
            while (this.nextPosition < d2) {
                if (i2 >= iMax) {
                    iMax *= 2;
                    sArrCopyOf = Arrays.copyOf(sArrCopyOf, this.targetChannels * iMax);
                }
                emitInterpolatedFrame(sArrCopyOf, i2, this.nextPosition);
                i2++;
                this.nextPosition += this.sourceStep;
            }
            this.history = new float[0];
            this.historyFrames = 0;
            if (i2 == iMax) {
                return sArrCopyOf;
            }
            return Arrays.copyOf(sArrCopyOf, i2 * this.targetChannels);
        }
        return new short[0];
    }

    private void appendInputFrames(short[] sArr, int i2) {
        int i3 = (this.historyFrames + i2) * this.targetChannels;
        if (this.history.length < i3) {
            this.history = Arrays.copyOf(this.history, Math.max(i3, (this.history.length * 2) + (this.targetChannels * i2)));
        }
        int i4 = this.historyFrames * this.targetChannels;
        for (int i5 = 0; i5 < i2; i5++) {
            int i6 = this.sourceChannels * i5;
            int i7 = (this.targetChannels * i5) + i4;
            if (this.sourceChannels == 1 && this.targetChannels == 2) {
                float f2 = sArr[i6];
                this.history[i7] = f2;
                this.history[i7 + 1] = f2;
            } else if (this.sourceChannels >= 2 && this.targetChannels == 1) {
                double d2 = 0.0d;
                for (int i8 = 0; i8 < this.sourceChannels; i8++) {
                    d2 += (double) sArr[i6 + i8];
                }
                this.history[i7] = (float) (d2 / ((double) this.sourceChannels));
            } else {
                for (int i9 = 0; i9 < this.targetChannels; i9++) {
                    this.history[i7 + i9] = sArr[Math.min(i9, this.sourceChannels - 1) + i6];
                }
            }
        }
        this.historyFrames += i2;
    }

    private void emitInterpolatedFrame(short[] sArr, int i2, double d2) {
        StreamingPcmResampler streamingPcmResampler = this;
        int iFloor = (int) Math.floor(d2);
        double d3 = d2 - ((double) iFloor);
        int iClampFrame = streamingPcmResampler.clampFrame(iFloor - 1);
        int iClampFrame2 = streamingPcmResampler.clampFrame(iFloor);
        int iClampFrame3 = streamingPcmResampler.clampFrame(iFloor + 1);
        int iClampFrame4 = streamingPcmResampler.clampFrame(iFloor + 2);
        double d4 = d3 * d3;
        double d5 = d4 * d3;
        int i3 = streamingPcmResampler.targetChannels * i2;
        int i4 = 0;
        while (i4 < streamingPcmResampler.targetChannels) {
            double d6 = streamingPcmResampler.history[(streamingPcmResampler.targetChannels * iClampFrame) + i4];
            int i5 = iClampFrame;
            int i6 = iClampFrame2;
            double d7 = streamingPcmResampler.history[(streamingPcmResampler.targetChannels * iClampFrame2) + i4];
            int i7 = i3;
            double d8 = d3;
            double d9 = streamingPcmResampler.history[(streamingPcmResampler.targetChannels * iClampFrame3) + i4];
            int i8 = iClampFrame3;
            int i9 = iClampFrame4;
            double d10 = (-0.5d) * d6;
            double d11 = ((double) streamingPcmResampler.history[(streamingPcmResampler.targetChannels * iClampFrame4) + i4]) * 0.5d;
            long jRound = Math.round(((((d10 + (d7 * 1.5d)) - (1.5d * d9)) + d11) * d5) + ((((d6 - (2.5d * d7)) + (2.0d * d9)) - d11) * d4) + ((d10 + (d9 * 0.5d)) * d8) + d7);
            if (jRound > 32767) {
                jRound = 32767;
            } else if (jRound < -32768) {
                jRound = -32768;
            }
            sArr[i7 + i4] = (short) jRound;
            i4++;
            streamingPcmResampler = this;
            iClampFrame = i5;
            iClampFrame2 = i6;
            iClampFrame4 = i9;
            d3 = d8;
            iClampFrame3 = i8;
            i3 = i7;
        }
    }

    private int clampFrame(int i2) {
        if (i2 < 0) {
            return 0;
        }
        int i3 = this.historyFrames - 1;
        return i2 > i3 ? i3 : i2;
    }

    private void compactHistory() {
        int iFloor = ((int) Math.floor(this.nextPosition)) - 3;
        if (iFloor <= 0) {
            return;
        }
        int i2 = this.historyFrames - iFloor;
        if (i2 > 0) {
            System.arraycopy(this.history, this.targetChannels * iFloor, this.history, 0, this.targetChannels * i2);
            this.historyFrames = i2;
        } else {
            this.historyFrames = 0;
        }
        this.nextPosition -= (double) iFloor;
    }
}
