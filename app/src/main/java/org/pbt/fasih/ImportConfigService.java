package org.pbt.fasih;

import android.app.IntentService;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public final class ImportConfigService extends IntentService {
    public static final String ACTION_IMPORT_CONFIG_FILE = "org.rhvoice.action.IMPORT_CONFIG_FILE";
    public static final String ACTION_IMPORT_USER_DICT = "org.rhvoice.action.IMPORT_USER_DICT";
    public static final String EXTRA_LANGUAGE = "language";

    public ImportConfigService() {
        super("RHVoice.ImportConfigService");
    }

    private void importConfigFile(Intent intent) {
        intent.getData();
        File configFile = Config.getConfigFile(this);
        configFile.getParentFile().mkdirs();
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(intent.getData());
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(configFile);
                try {
                    DataPack.copyBytes(inputStreamOpenInputStream, fileOutputStream, null);
                    fileOutputStream.close();
                    if (inputStreamOpenInputStream != null) {
                        inputStreamOpenInputStream.close();
                    }
                    p011e0.c.a(this).b(new Intent(RHVoiceService.ACTION_CONFIG_CHANGE));
                } catch (Throwable th) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                if (inputStreamOpenInputStream != null) {
                    try {
                        inputStreamOpenInputStream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (IOException unused) {
            configFile.delete();
        }
    }

    /* JADX WARN: Code duplicated, block: B:40:0x008b A[Catch: IOException -> 0x00b7, TRY_ENTER, TRY_LEAVE, TryCatch #3 {IOException -> 0x00b7, blocks: (B:35:0x0072, B:40:0x008b, B:58:0x00b6, B:57:0x00b3, B:53:0x00ad, B:36:0x007e, B:38:0x0086, B:51:0x00aa, B:50:0x00a7), top: B:74:0x0072, inners: #10, #15 }] */
    /* JADX WARN: Code duplicated, block: B:67:0x00c4  */
    /* JADX WARN: Code duplicated, block: B:92:0x00bd A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v1, types: [java.lang.AutoCloseable] */
    /* JADX WARN: Type inference failed for: r9v2 */
    private void importUserDict(Intent intent) throws Throwable {
        File file;
        String string;
        InputStream inputStreamOpenInputStream;
        FileOutputStream fileOutputStream;
        Throwable th;
        Cursor cursorQuery;
        Uri data = intent.getData();
        File langDictsDir = Config.getLangDictsDir(this, intent.getStringExtra(EXTRA_LANGUAGE));
        langDictsDir.mkdirs();
        ?? r9 = 0;
        try {
            try {
                try {
                    cursorQuery = getContentResolver().query(data, new String[]{"_display_name"}, null, null, null);
                    try {
                        if (!cursorQuery.moveToFirst() || cursorQuery.isNull(0)) {
                            try {
                                cursorQuery.close();
                                string = null;
                            } catch (RuntimeException e2) {
                                throw e2;
                            }
                        } else {
                            string = cursorQuery.getString(0);
                            try {
                                cursorQuery.close();
                            } catch (RuntimeException e3) {
                                throw e3;
                            } catch (Exception unused) {
                            }
                        }
                    } catch (Exception e4) {
                        e = e4;
                        Log.w("DocumentFile", "Failed query: " + e);
                        if (cursorQuery != null) {
                            try {
                                cursorQuery.close();
                            } catch (RuntimeException e5) {
                                throw e5;
                            }
                        }
                        string = null;
                        file = new File(langDictsDir, string);
                        inputStreamOpenInputStream = getContentResolver().openInputStream(intent.getData());
                        fileOutputStream = new FileOutputStream(file);
                        try {
                            DataPack.copyBytes(inputStreamOpenInputStream, fileOutputStream, null);
                            fileOutputStream.close();
                            if (inputStreamOpenInputStream != null) {
                                inputStreamOpenInputStream.close();
                            }
                            p011e0.c.a(this).b(new Intent(RHVoiceService.ACTION_CONFIG_CHANGE));
                        } catch (Throwable th2) {
                            try {
                                fileOutputStream.close();
                                throw th2;
                            } catch (Throwable th3) {
                                th2.addSuppressed(th3);
                                throw th2;
                            }
                        }
                    }
                } catch (Throwable th4) {
                    th = th4;
                    r9 = data;
                    if (r9 != 0) {
                        throw th;
                    }
                    try {
                        r9.close();
                        throw th;
                    } catch (RuntimeException e6) {
                        throw e6;
                    } catch (Exception unused2) {
                        throw th;
                    }
                }
            } catch (Exception e7) {
                e = e7;
                cursorQuery = null;
            } catch (Throwable th5) {
                th = th5;
                if (r9 != 0) {
                    throw th;
                }
                r9.close();
                throw th;
            }
        } catch (Exception unused3) {
        }
        file = new File(langDictsDir, string);
        try {
            inputStreamOpenInputStream = getContentResolver().openInputStream(intent.getData());
            try {
                fileOutputStream = new FileOutputStream(file);
                DataPack.copyBytes(inputStreamOpenInputStream, fileOutputStream, null);
                fileOutputStream.close();
                if (inputStreamOpenInputStream != null) {
                    inputStreamOpenInputStream.close();
                }
                p011e0.c.a(this).b(new Intent(RHVoiceService.ACTION_CONFIG_CHANGE));
            } catch (Throwable th6) {
                if (inputStreamOpenInputStream == null) {
                    throw th6;
                }
                try {
                    inputStreamOpenInputStream.close();
                    throw th6;
                } catch (Throwable th7) {
                    th6.addSuppressed(th7);
                    throw th6;
                }
            }
        } catch (IOException unused4) {
            file.delete();
        }
    }

    @Override // android.app.IntentService
    public void onHandleIntent(Intent intent) throws Throwable {
        String action = intent.getAction();
        action.getClass();
        if (action.equals(ACTION_IMPORT_CONFIG_FILE)) {
            importConfigFile(intent);
        } else if (action.equals(ACTION_IMPORT_USER_DICT)) {
            importUserDict(intent);
        }
    }
}
