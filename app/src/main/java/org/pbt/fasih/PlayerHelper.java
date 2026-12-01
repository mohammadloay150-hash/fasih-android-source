package org.pbt.fasih;

import android.speech.tts.SynthesisCallback;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* JADX INFO: loaded from: classes.dex */
public class PlayerHelper {
    public static boolean writeSamples(RHVoiceService rHVoiceService, SynthesisCallback synthesisCallback, ByteBuffer[] byteBufferArr, byte[][] bArr, short[] sArr) {
        if (rHVoiceService != null && !rHVoiceService.isSpeaking()) {
            return false;
        }
        if (sArr == null || sArr.length == 0) {
            return true;
        }
        int length = sArr.length * 2;
        ByteBuffer byteBufferAllocate = byteBufferArr[0];
        if (byteBufferAllocate == null || byteBufferAllocate.capacity() < length) {
            byteBufferAllocate = ByteBuffer.allocate(length);
            byteBufferAllocate.order(ByteOrder.LITTLE_ENDIAN);
            byteBufferArr[0] = byteBufferAllocate;
            bArr[0] = byteBufferAllocate.array();
        }
        byteBufferAllocate.clear();
        byteBufferAllocate.asShortBuffer().put(sArr);
        int maxBufferSize = synthesisCallback.getMaxBufferSize();
        byte[] bArr2 = bArr[0];
        int i2 = 0;
        while (i2 < length) {
            if (rHVoiceService != null && !rHVoiceService.isSpeaking()) {
                return false;
            }
            int iMin = Math.min(maxBufferSize, length - i2);
            if (synthesisCallback.audioAvailable(bArr2, i2, iMin) != 0) {
                return false;
            }
            i2 += iMin;
        }
        return true;
    }
}
