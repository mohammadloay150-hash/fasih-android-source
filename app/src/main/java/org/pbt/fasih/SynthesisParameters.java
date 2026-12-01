package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public final class SynthesisParameters {
    private String voiceProfile;
    private boolean ssml_mode = false;
    private double rate = 1.0d;
    private double pitch = 1.0d;
    private double volume = 1.0d;

    public double getPitch() {
        return this.pitch;
    }

    public double getRate() {
        return this.rate;
    }

    public boolean getSSMLMode() {
        return this.ssml_mode;
    }

    public String getVoiceProfile() {
        return this.voiceProfile;
    }

    public double getVolume() {
        return this.volume;
    }

    public void setPitch(double d2) {
        this.pitch = d2;
    }

    public void setRate(double d2) {
        this.rate = d2;
    }

    public void setSSMLMode(boolean z2) {
        this.ssml_mode = z2;
    }

    public void setVoiceProfile(String str) {
        this.voiceProfile = str;
    }

    public void setVolume(double d2) {
        this.volume = d2;
    }
}
