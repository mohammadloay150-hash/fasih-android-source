package org.pbt.fasih;

import java.util.Arrays;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class AccentTag {
    public final String country2;
    public final String country3;
    public final String language2;
    public final String language3;
    public final String variant;

    public AccentTag(String str, String str2, String str3, String str4, String str5) {
        this.language3 = str;
        this.country3 = str3;
        this.language2 = str2;
        this.country2 = str4;
        this.variant = str5;
    }

    public Locale createLocale() {
        if (this.country2.isEmpty()) {
            return new Locale(this.language2);
        }
        return this.variant.isEmpty() ? new Locale(this.language2, this.country2) : new Locale(this.language2, this.country2, this.variant);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AccentTag)) {
            return false;
        }
        AccentTag accentTag = (AccentTag) obj;
        return D0.f.o(this.language3, accentTag.language3) && D0.f.o(this.country3, accentTag.country3) && D0.f.o(this.variant, accentTag.variant);
    }

    public String getDisplayName() {
        return createLocale().getDisplayName();
    }

    public int hashCode() {
        return Arrays.hashCode(new Object[]{this.language3, this.country3, this.variant});
    }

    public String toString3() {
        if (this.country3.isEmpty()) {
            return this.language3;
        }
        if (this.variant.isEmpty()) {
            return this.language3 + "-" + this.country3;
        }
        return this.language3 + "-" + this.country3 + "-" + this.variant;
    }
}
