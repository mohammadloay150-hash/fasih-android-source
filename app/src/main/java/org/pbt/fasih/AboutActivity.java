package org.pbt.fasih;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes.dex */
public class AboutActivity extends AppCompatActivity {
    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$1(View view) {
        openUrl("https://youtube.com/@planetblindtech?si=PLR4cp13TihMeBNH");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$2(View view) {
        openUrl("https://t.me/mohammad_loay222");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$3(View view) {
        try {
            Intent intent = new Intent("android.intent.action.SENDTO");
            intent.setData(Uri.parse("mailto:planetblindtec@gmail.com"));
            startActivity(intent);
        } catch (Exception unused) {
        }
    }

    private void openUrl(String str) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
            intent.setFlags(268435456);
            startActivity(intent);
        } catch (Exception unused) {
        }
    }

    @Override // androidx.fragment.app.AbstractActivityC0057v, androidx.activity.ComponentActivity, C.m, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_about);
        MaterialToolbar materialToolbar = (MaterialToolbar) findViewById(R.id.about_toolbar);
        if (materialToolbar != null) {
            setSupportActionBar(materialToolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().m(true);
                getSupportActionBar().n();
            }
            final int i2 = 0;
            materialToolbar.setNavigationOnClickListener(new View.OnClickListener(this) { // from class: org.pbt.fasih.a

                /* JADX INFO: renamed from: b, reason: collision with root package name */
                public final /* synthetic */ AboutActivity f5379b;

                {
                    this.f5379b = this;
                }

                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    switch (i2) {
                        case 0:
                            this.f5379b.lambda$onCreate$0(view);
                            break;
                        case 1:
                            this.f5379b.lambda$onCreate$1(view);
                            break;
                        case 2:
                            this.f5379b.lambda$onCreate$2(view);
                            break;
                        default:
                            this.f5379b.lambda$onCreate$3(view);
                            break;
                    }
                }
            });
        }
        MaterialButton materialButton = (MaterialButton) findViewById(R.id.btn_youtube);
        if (materialButton != null) {
            final int i3 = 1;
            materialButton.setOnClickListener(new View.OnClickListener(this) { // from class: org.pbt.fasih.a

                /* JADX INFO: renamed from: b, reason: collision with root package name */
                public final /* synthetic */ AboutActivity f5379b;

                {
                    this.f5379b = this;
                }

                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    switch (i3) {
                        case 0:
                            this.f5379b.lambda$onCreate$0(view);
                            break;
                        case 1:
                            this.f5379b.lambda$onCreate$1(view);
                            break;
                        case 2:
                            this.f5379b.lambda$onCreate$2(view);
                            break;
                        default:
                            this.f5379b.lambda$onCreate$3(view);
                            break;
                    }
                }
            });
        }
        MaterialButton materialButton2 = (MaterialButton) findViewById(R.id.btn_telegram);
        if (materialButton2 != null) {
            final int i4 = 2;
            materialButton2.setOnClickListener(new View.OnClickListener(this) { // from class: org.pbt.fasih.a

                /* JADX INFO: renamed from: b, reason: collision with root package name */
                public final /* synthetic */ AboutActivity f5379b;

                {
                    this.f5379b = this;
                }

                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    switch (i4) {
                        case 0:
                            this.f5379b.lambda$onCreate$0(view);
                            break;
                        case 1:
                            this.f5379b.lambda$onCreate$1(view);
                            break;
                        case 2:
                            this.f5379b.lambda$onCreate$2(view);
                            break;
                        default:
                            this.f5379b.lambda$onCreate$3(view);
                            break;
                    }
                }
            });
        }
        MaterialButton materialButton3 = (MaterialButton) findViewById(R.id.btn_email);
        if (materialButton3 != null) {
            final int i5 = 3;
            materialButton3.setOnClickListener(new View.OnClickListener(this) { // from class: org.pbt.fasih.a

                /* JADX INFO: renamed from: b, reason: collision with root package name */
                public final /* synthetic */ AboutActivity f5379b;

                {
                    this.f5379b = this;
                }

                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    switch (i5) {
                        case 0:
                            this.f5379b.lambda$onCreate$0(view);
                            break;
                        case 1:
                            this.f5379b.lambda$onCreate$1(view);
                            break;
                        case 2:
                            this.f5379b.lambda$onCreate$2(view);
                            break;
                        default:
                            this.f5379b.lambda$onCreate$3(view);
                            break;
                    }
                }
            });
        }
    }
}
