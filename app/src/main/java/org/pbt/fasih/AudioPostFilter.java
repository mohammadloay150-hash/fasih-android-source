package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final class AudioPostFilter {
    private static final double HP_POLE = 0.9965d;
    private static final double INT16_MAX = 32767.0d;
    private static final double LIMIT_CEIL = 0.985d;
    private static final double LIMIT_KNEE = 0.85d;
    private static final double LIMIT_SPAN = 0.135d;

    /* JADX INFO: renamed from: x1, reason: collision with root package name */
    private double f5374x1 = 0.0d;

    /* JADX INFO: renamed from: y1, reason: collision with root package name */
    private double f5375y1 = 0.0d;

    private static double softLimit(double d2) {
        double dAbs = Math.abs(d2);
        if (dAbs <= LIMIT_KNEE) {
            return d2;
        }
        return ((Math.tanh((dAbs - LIMIT_KNEE) / LIMIT_SPAN) * LIMIT_SPAN) + LIMIT_KNEE) * (d2 < 0.0d ? -1.0d : 1.0d);
    }

    public void process(short[] sArr) {
        if (sArr == null || sArr.length == 0) {
            return;
        }
        try {
            double d2 = this.f5374x1;
            double d3 = this.f5375y1;
            int i2 = 0;
            while (i2 < sArr.length) {
                double d4 = sArr[i2];
                d3 = (d3 * HP_POLE) + (d4 - d2);
                long jRound = Math.round(softLimit(d3 / INT16_MAX) * INT16_MAX);
                if (jRound > 32767) {
                    jRound = 32767;
                } else if (jRound < -32768) {
                    jRound = -32768;
                }
                sArr[i2] = (short) jRound;
                i2++;
                d2 = d4;
            }
            this.f5374x1 = d2;
            this.f5375y1 = d3;
        } catch (Throwable th) {
        }
    }

    public void reset() {
        this.f5374x1 = 0.0d;
        this.f5375y1 = 0.0d;
    }
}
