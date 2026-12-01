package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final class CoreLogger implements Logger {
    private static final String BASE_TAG = "RHVoiceCore";
    public static final CoreLogger instance = new CoreLogger();

    /* JADX INFO: renamed from: org.pbt.fasih.CoreLogger$1, reason: invalid class name */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$org$pbt$rh$ar$LogLevel;

        static {
            int[] iArr = new int[LogLevel.values().length];
            $SwitchMap$org$pbt$rh$ar$LogLevel = iArr;
            try {
                iArr[LogLevel.ERROR.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$org$pbt$rh$ar$LogLevel[LogLevel.WARNING.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$org$pbt$rh$ar$LogLevel[LogLevel.INFO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$org$pbt$rh$ar$LogLevel[LogLevel.DEBUG.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    private CoreLogger() {
    }

    @Override // org.pbt.fasih.Logger
    public void log(String str, LogLevel logLevel, String str2) {
    }
}
