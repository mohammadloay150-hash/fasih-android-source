package org.pbt.fasih;

/* JADX INFO: loaded from: classes.dex */
public class TtsResource {
    public String name = "";
    public Version version = new Version();
    public String dataUrl = "";
    public String dataMd5 = "";
    public String id = null;

    public final String getId() {
        String str = this.id;
        return str != null ? str : this.name.toLowerCase().replace("-", "_");
    }
}
