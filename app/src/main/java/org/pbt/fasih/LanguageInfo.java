package org.pbt.fasih;

import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public final class LanguageInfo {
    private String name = null;
    private String alpha2_code = null;
    private String alpha3_code = null;
    private String alpha2_country_code = null;
    private String alpha3_country_code = null;
    private boolean pseudoEnglish = false;

    public String getAlpha2Code() {
        return this.alpha2_code;
    }

    public String getAlpha2CountryCode() {
        return TextUtils.isEmpty(this.alpha2_country_code) ? "ZZ" : this.alpha2_country_code;
    }

    public String getAlpha3Code() {
        return this.alpha3_code;
    }

    public String getAlpha3CountryCode() {
        return TextUtils.isEmpty(this.alpha3_country_code) ? "ZZZ" : this.alpha3_country_code;
    }

    public String getName() {
        return this.name;
    }

    public boolean getPseudoEnglish() {
        return this.pseudoEnglish;
    }

    public String getTag3() {
        if (TextUtils.isEmpty(this.alpha3_country_code)) {
            return this.alpha3_code;
        }
        return this.alpha3_code + "-" + this.alpha3_country_code.toUpperCase();
    }

    public void setAlpha2Code(String str) {
        this.alpha2_code = str;
    }

    public void setAlpha2CountryCode(String str) {
        this.alpha2_country_code = str;
    }

    public void setAlpha3Code(String str) {
        this.alpha3_code = str;
    }

    public void setAlpha3CountryCode(String str) {
        this.alpha3_country_code = str;
    }

    public void setName(String str) {
        this.name = str;
    }

    public void setPseudoEnglish(boolean z2) {
        this.pseudoEnglish = z2;
    }
}
