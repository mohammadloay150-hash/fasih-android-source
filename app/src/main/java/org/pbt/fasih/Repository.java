package org.pbt.fasih;

import D0.e;
import D0.o;
import D0.q;
import D1.d;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.support.v4.media.session.b;
import androidx.fragment.app.C0053q;
import androidx.lifecycle.A;
import androidx.lifecycle.B;
import androidx.work.C0109b;
import androidx.work.impl.WorkDatabase;
import androidx.work.r;
import androidx.work.u;
import androidx.work.v;
import j$.time.Instant;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import s1.y;

/* JADX INFO: loaded from: classes.dex */
final class Repository {
    private static final String TAG = "RHVoice.Repository";
    private static volatile Repository instance;
    private final Context context;
    private final TTSEngine engine;
    private final q1.u exec;
    private final s1.j jsonAdapter;
    private final y moshi;
    private volatile PackageDirectory pkgDir;
    private final B pkgDirLiveData;

    private Repository(Context context) {
        q1.u yVar;
        Context applicationContext = context.getApplicationContext();
        this.context = applicationContext;
        try {
            this.engine = new TTSEngine("", Config.getDir(applicationContext).getAbsolutePath(), new String[0], PackageClient.getPath(applicationContext), CoreLogger.instance);
            this.pkgDirLiveData = new B();
            y yVar2 = new y(new s1.v(0));
            this.moshi = yVar2;
            s1.j jVarB = yVar2.b(PackageDirectory.class, t1.f.f5892a, null);
            this.jsonAdapter = jVarB instanceof t1.a ? jVarB : new t1.a(jVarB);
            ExecutorService executorServiceNewSingleThreadExecutor = Executors.newSingleThreadExecutor();
            if (executorServiceNewSingleThreadExecutor instanceof q1.u) {
                yVar = (q1.u) executorServiceNewSingleThreadExecutor;
            } else {
                yVar = executorServiceNewSingleThreadExecutor instanceof ScheduledExecutorService ? new q1.y((ScheduledExecutorService) executorServiceNewSingleThreadExecutor) : new q1.v(executorServiceNewSingleThreadExecutor);
            }
            this.exec = yVar;
            ((q1.v) yVar).b(new u(this, 0));
            initialLoad();
        } catch (Exception e2) {
            throw new IllegalStateException(e2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean doCheck() {
        PackageDirectory packageDirectory = getPackageDirectory();
        if (packageDirectory == null || !packageDirectory.nextUpdateTime.isAfter(Instant.now())) {
            return updateFromServer();
        }
        return true;
    }

    public static Repository get() {
        return instance;
    }

    private String getPackageDirFromResources() throws IOException {
        InputStreamReader inputStreamReader = new InputStreamReader(this.context.getResources().openRawResource(R.raw.packages), "utf-8");
        try {
            StringBuilder sb = new StringBuilder();
            char[] cArr = new char[2048];
            while (true) {
                int i2 = inputStreamReader.read(cArr);
                if (i2 == -1) {
                    String string = sb.toString();
                    inputStreamReader.close();
                    return string;
                }
                sb.append(cArr, 0, i2);
            }
        } catch (Throwable th) {
            try {
                inputStreamReader.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initCerts() {
        File file = new File(new File(PackageClient.getPath(this.context)), "cacert.pem");
        File file2 = new File(file.getPath() + ".tmp");
        try {
            InputStream inputStreamOpenRawResource = this.context.getResources().openRawResource(R.raw.cacert);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                try {
                    DataPack.copyBytes(inputStreamOpenRawResource, fileOutputStream, null);
                    fileOutputStream.close();
                    if (inputStreamOpenRawResource != null) {
                        inputStreamOpenRawResource.close();
                    }
                    file2.renameTo(file);
                } catch (Throwable th) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                if (inputStreamOpenRawResource != null) {
                    try {
                        inputStreamOpenRawResource.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (IOException unused) {
        }
    }

    private void initialLoad() {
        try {
            String cachedPackageDir = this.engine.getCachedPackageDir();
            if (cachedPackageDir == null) {
                cachedPackageDir = getPackageDirFromResources();
            }
            parse(cachedPackageDir);
            scheduleUpdates();
        } catch (Exception unused) {
        }
    }

    public static void initialize(Context context) {
        if (instance != null) {
            throw new IllegalStateException();
        }
        instance = new Repository(context);
    }

    private boolean parse(String str) {
        if (str == null) {
            return false;
        }
        s1.j jVar = this.jsonAdapter;
        jVar.getClass();
        J1.a aVar = new J1.a();
        aVar.u(str, 0, str.length());
        s1.o oVar = new s1.o(aVar);
        Object objA = jVar.a(oVar);
        if (oVar.B() != 10) {
            throw new C0053q("JSON document was not fully consumed.");
        }
        PackageDirectory packageDirectory = (PackageDirectory) objA;
        packageDirectory.nextUpdateTime = Instant.now().plusSeconds(packageDirectory.localTtl);
        packageDirectory.index();
        this.pkgDir = packageDirectory;
        this.pkgDirLiveData.f(packageDirectory);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scheduleUpdates() {
        long j2;
        PackageDirectory packageDirectory = getPackageDirectory();
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("dir", 0);
        long j3 = packageDirectory.ttl;
        long j4 = sharedPreferences.getLong("ttl", 0L);
        androidx.work.d dVar = new androidx.work.d(androidx.work.o.f2497b, false, false, false, false, -1L, -1L, Build.VERSION.SDK_INT >= 24 ? v1.i.f(new LinkedHashSet()) : v1.t.f6193a);
        TimeUnit timeUnit = TimeUnit.SECONDS;
        D1.e.e(timeUnit, "repeatIntervalTimeUnit");
        androidx.work.p pVar = new androidx.work.p(1, PackageDirectoryWorker.class);
        D0.p pVar2 = (D0.p) pVar.f2512b;
        long millis = timeUnit.toMillis(j3);
        pVar2.getClass();
        String str = D0.p.f135u;
        if (millis < 900000) {
            androidx.work.n.d().g(str, "Interval duration lesser than minimum allowed value; Changed to 900000");
        }
        long j5 = millis < 900000 ? 900000L : millis;
        if (millis < 900000) {
            millis = 900000;
        }
        if (j5 < 900000) {
            androidx.work.n.d().g(str, "Interval duration lesser than minimum allowed value; Changed to 900000");
        }
        pVar2.f142h = j5 < 900000 ? 900000L : j5;
        if (millis < 300000) {
            androidx.work.n.d().g(str, "Flex duration lesser than minimum allowed value; Changed to 300000");
        }
        if (millis > pVar2.f142h) {
            androidx.work.n.d().g(str, "Flex duration greater than interval duration; Changed to " + j5);
        }
        long j6 = pVar2.f142h;
        if (r14 > j6) {
            throw new IllegalArgumentException("Cannot coerce value to an empty range: maximum " + j6 + " is less than minimum 300000.");
        }
        if (millis < 300000) {
            j2 = 300000;
        } else {
            j2 = millis > j6 ? j6 : millis;
        }
        pVar2.f143i = j2;
        ((D0.p) pVar.f2512b).f144j = dVar;
        if (j3 != j4) {
            long j7 = packageDirectory.localTtl;
            if (j7 != 0) {
                ((D0.p) pVar.f2512b).g = timeUnit.toMillis(j7);
                if (Long.MAX_VALUE - System.currentTimeMillis() <= ((D0.p) pVar.f2512b).g) {
                    throw new IllegalArgumentException("The given initial delay is too large and will cause an overflow!");
                }
            }
        }
        final androidx.work.v vVar = (androidx.work.v) pVar.b();
        char c2 = j3 == j4 ? (char) 2 : (char) 1;
        final p049v0.o oVarZ0 = p049v0.o.z0(this.context);
        if (c2 == 3) {
            final D0.e eVar = new D0.e();
            final p049v0.r rVar = new p049v0.r(vVar, oVarZ0, eVar);
            ((E0.p) oVarZ0.f6134i.f170b).execute(new Runnable() { // from class: v0.p
                @Override // java.lang.Runnable
                public final void run() {
                    o oVar = oVarZ0;
                    e eVar2 = eVar;
                    r rVar2 = rVar;
                    v vVar2 = vVar;
                    q qVarT = oVar.f6133h.t();
                    ArrayList arrayListK = qVarT.k("dir.packages.rhvoice.org");
                    if (arrayListK.size() > 1) {
                        eVar2.e(new r(new UnsupportedOperationException("Can't apply UPDATE policy to the chains of work.")));
                        return;
                    }
                    o oVar2 = (o) (arrayListK.isEmpty() ? null : arrayListK.get(0));
                    if (oVar2 == null) {
                        rVar2.a();
                        return;
                    }
                    String str2 = oVar2.f133a;
                    D0.p pVarJ = qVarT.j(str2);
                    if (pVarJ == null) {
                        eVar2.e(new r(new IllegalStateException(d.i("WorkSpec with ", str2, ", that matches a name \"dir.packages.rhvoice.org\", wasn't found"))));
                        return;
                    }
                    if (!pVarJ.d()) {
                        eVar2.e(new r(new UnsupportedOperationException("Can't update OneTimeWorker to Periodic Worker. Update operation must preserve worker's type.")));
                        return;
                    }
                    if (oVar2.f134b == 6) {
                        qVarT.c(str2);
                        rVar2.a();
                        return;
                    }
                    D0.p pVarB = D0.p.b(vVar2.f2515b, oVar2.f133a, 0, null, null, 0, 0L, 0, 1048574);
                    try {
                        f fVar = oVar.f6136k;
                        D1.e.d(fVar, "processor");
                        WorkDatabase workDatabase = oVar.f6133h;
                        D1.e.d(workDatabase, "workDatabase");
                        C0109b c0109b = oVar.g;
                        D1.e.d(c0109b, "configuration");
                        List list = oVar.f6135j;
                        D1.e.d(list, "schedulers");
                        b.Y(fVar, workDatabase, c0109b, list, pVarB, vVar2.f2516c);
                        eVar2.e(u.f2504a);
                    } catch (Throwable th) {
                        eVar2.e(new r(th));
                    }
                }
            });
        } else {
            new p049v0.k(oVarZ0, "dir.packages.rhvoice.org", c2 == 2 ? 2 : 1, Collections.singletonList(vVar), null).r0();
        }
        sharedPreferences.edit().putLong("ttl", j3).commit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateFromServer() {
        try {
            String packageDirFromServer = this.engine.getPackageDirFromServer();
            PackageDirectory packageDirectory = getPackageDirectory();
            boolean z2 = parse(packageDirFromServer);
            if (z2 && packageDirectory != null && packageDirectory.ttl != getPackageDirectory().ttl) {
                Context context = this.context;
                (Build.VERSION.SDK_INT >= 28 ? D.d.a(context) : new G0.b(1, new Handler(context.getMainLooper()))).execute(new u(this, 1));
            }
            return z2;
        } catch (Exception unused) {
            return false;
        }
    }

    public q1.t check() {
        return ((q1.v) this.exec).a(new v(this, 1));
    }

    public DataManager createDataManager() {
        DataManager dataManager = new DataManager();
        dataManager.setPackageDirectory(getPackageDirectory());
        return dataManager;
    }

    public PackageDirectory getPackageDirectory() {
        return this.pkgDir;
    }

    public A getPackageDirectoryLiveData() {
        return this.pkgDirLiveData;
    }

    public q1.t refresh() {
        return ((q1.v) this.exec).a(new v(this, 0));
    }
}
