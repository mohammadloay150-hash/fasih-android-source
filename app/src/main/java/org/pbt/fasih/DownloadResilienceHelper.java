package org.pbt.fasih;

import android.content.Context;
import android.net.TrafficStats;
import android.text.TextUtils;
import android.util.Log;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;

public final class DownloadResilienceHelper {
    private static final String TAG = "Fasih.Download";
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int PER_IP_CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final int IO_BUFFER_SIZE = 65536;
    private static final int MAX_REDIRECTS = 6;
    private static final int MAX_ATTEMPTS = 5;
    private static final ConcurrentHashMap<AtomicBoolean, HttpURLConnection> ACTIVE_CONNS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<AtomicBoolean, CopyOnWriteArrayList<Socket>> ACTIVE_SOCKETS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<AtomicBoolean, Thread> ACTIVE_THREADS = new ConcurrentHashMap<>();

    private DownloadResilienceHelper() {
    }

    private static void trackSocket(AtomicBoolean cancelled, Socket s) {
        if (cancelled != null && s != null) {
            CopyOnWriteArrayList<Socket> list = ACTIVE_SOCKETS.get(cancelled);
            if (list == null) {
                CopyOnWriteArrayList<Socket> created = new CopyOnWriteArrayList<>();
                CopyOnWriteArrayList<Socket> prev = ACTIVE_SOCKETS.putIfAbsent(cancelled, created);
                list = (prev != null) ? prev : created;
            }
            list.add(s);
        }
    }

    public static void abortActiveConnection(AtomicBoolean cancelled) {
        if (cancelled == null) {
            return;
        }
        Thread wt = ACTIVE_THREADS.remove(cancelled);
        if (wt != null) {
            try {
                wt.interrupt();
            } catch (Throwable ignored) {
            }
        }
        final CopyOnWriteArrayList<Socket> socks = ACTIVE_SOCKETS.remove(cancelled);
        final HttpURLConnection conn = ACTIVE_CONNS.remove(cancelled);
        if ((socks != null && !socks.isEmpty()) || conn != null) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    if (socks != null) {
                        for (Socket sock : socks) {
                            try { sock.close(); } catch (Throwable ignored) {}
                        }
                    }
                    if (conn != null) {
                        try { conn.disconnect(); } catch (Throwable ignored) {}
                    }
                }
            }, "Fasih-AbortConn").start();
        }
    }

    public static boolean downloadFileWithResume(
            String urlStr,
            File outFile,
            String sha256,
            String md5,
            long expectedCatalogSize,
            boolean bypassCache,
            AtomicBoolean cancelled,
            VoiceManagerHelper.ProgressCallback cb) {
        if (TextUtils.isEmpty(urlStr) || outFile == null) {
            return false;
        }
        File parent = outFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        int lastUiPct = -1;
        TrafficStats.setThreadStatsTag(0xF51A);
        if (cancelled != null) {
            ACTIVE_THREADS.put(cancelled, Thread.currentThread());
        }
        try {
            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                if (cancelled != null && cancelled.get()) {
                    outFile.delete();
                    return false;
                }
                HttpURLConnection conn = null;
                BufferedInputStream bis = null;
                FileOutputStream fos = null;
                try {
                    long existingLen = outFile.isFile() ? outFile.length() : 0L;
                    conn = openWithRedirectsAndRange(urlStr, existingLen, cancelled);
                    if (cancelled != null && conn != null) {
                        ACTIVE_CONNS.put(cancelled, conn);
                    }
                    int code = conn.getResponseCode();
                    if (code == 416 && existingLen > 0L) {
                        if (cancelled != null) {
                            ACTIVE_CONNS.remove(cancelled, conn);
                        }
                        conn.disconnect();
                        conn = null;
                        outFile.delete();
                        existingLen = 0L;
                        conn = openWithRedirectsAndRange(urlStr, 0L, cancelled);
                        if (cancelled != null && conn != null) {
                            ACTIVE_CONNS.put(cancelled, conn);
                        }
                        code = conn.getResponseCode();
                    }
                    if (code < 200 || code >= 300) {
                        throw new IOException("HTTP " + code);
                    }

                    boolean append = (code == 206 && existingLen > 0L);
                    long serverTotal = -1L;
                    if (append) {
                        serverTotal = parseContentRangeTotal(conn.getHeaderField("Content-Range"));
                        if (serverTotal <= 0L) {
                            long partLen = getContentLength(conn);
                            if (partLen > 0L) {
                                serverTotal = existingLen + partLen;
                            }
                        }
                    } else {
                        if (outFile.exists()) {
                            outFile.delete();
                        }
                        existingLen = 0L;
                        serverTotal = getContentLength(conn);
                    }

                    long progressTotal = serverTotal > 0L ? serverTotal : expectedCatalogSize;
                    bis = new BufferedInputStream(conn.getInputStream(), IO_BUFFER_SIZE);
                    fos = new FileOutputStream(outFile, append);
                    byte[] buf = new byte[IO_BUFFER_SIZE];
                    long downloaded = existingLen;
                    int n;
                    while ((n = bis.read(buf)) != -1) {
                        if (cancelled != null && cancelled.get()) {
                            outFile.delete();
                            return false;
                        }
                        fos.write(buf, 0, n);
                        downloaded += n;
                        if (progressTotal > 0L && cb != null) {
                            int pct = (int) Math.min(99L, (downloaded * 100L) / progressTotal);
                            if (pct != lastUiPct) {
                                lastUiPct = pct;
                                cb.onProgress(pct);
                            }
                        }
                    }
                    fos.flush();
                    fos.close();
                    fos = null;
                    bis.close();
                    bis = null;

                    if (cancelled != null && cancelled.get()) {
                        outFile.delete();
                        return false;
                    }
                    if (downloaded <= 0L) {
                        throw new IOException("Empty download");
                    }
                    if (serverTotal > 0L && downloaded != serverTotal) {
                        if (downloaded > serverTotal) {
                            outFile.delete();
                        }
                        throw new IOException("Truncated download " + downloaded + " / " + serverTotal);
                    }
                    return true;
                } catch (Throwable t) {
                    if (cancelled != null && cancelled.get()) {
                        outFile.delete();
                        return false;
                    }
                    Log.w(TAG, "Download attempt " + attempt + "/" + MAX_ATTEMPTS + " failed for " + urlStr, t);
                    if (attempt < MAX_ATTEMPTS) {
                        try {
                            long backoffMs = attempt == 1 ? 400L : Math.min(3500L, attempt * 1000L);
                            Thread.sleep(backoffMs);
                        } catch (InterruptedException ie) {
                            if (cancelled != null && cancelled.get()) {
                                outFile.delete();
                            }
                            return false;
                        }
                    }
                } finally {
                    if (fos != null) {
                        try { fos.close(); } catch (Throwable ignored) {}
                    }
                    if (bis != null) {
                        try { bis.close(); } catch (Throwable ignored) {}
                    }
                    if (conn != null) {
                        if (cancelled != null) {
                            ACTIVE_CONNS.remove(cancelled, conn);
                        }
                        try { conn.disconnect(); } catch (Throwable ignored) {}
                    }
                }
            }
            outFile.delete();
            return false;
        } finally {
            if (cancelled != null) {
                ACTIVE_THREADS.remove(cancelled, Thread.currentThread());
                ACTIVE_SOCKETS.remove(cancelled);
                ACTIVE_CONNS.remove(cancelled);
            }
            TrafficStats.clearThreadStatsTag();
        }
    }

    private static HttpURLConnection openWithRedirectsAndRange(
            String urlStr,
            long rangeStart,
            AtomicBoolean cancelled) throws Exception {
        String current = urlStr;
        SSLSocketFactory fastSsl = null;
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (cancelled != null && cancelled.get()) {
                throw new InterruptedException("Cancelled");
            }
            URL u = new URL(current);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            if (conn instanceof HttpsURLConnection) {
                if (fastSsl == null) {
                    fastSsl = new FastDualStackSSLSocketFactory(((HttpsURLConnection) conn).getSSLSocketFactory(), cancelled);
                }
                ((HttpsURLConnection) conn).setSSLSocketFactory(fastSsl);
            }
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(true);
            conn.setRequestProperty("Accept-Encoding", "identity");
            conn.setRequestProperty("Connection", "keep-alive");
            conn.setRequestProperty("User-Agent", "Fasih-Android");
            if (rangeStart > 0L) {
                conn.setRequestProperty("Range", "bytes=" + rangeStart + "-");
            }
            if (cancelled != null) {
                ACTIVE_CONNS.put(cancelled, conn);
            }
            try {
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    if (cancelled != null) {
                        ACTIVE_CONNS.remove(cancelled, conn);
                    }
                    conn.disconnect();
                    if (TextUtils.isEmpty(loc)) {
                        throw new IOException("Redirect without location");
                    }
                    current = new URL(u, loc).toString();
                    continue;
                }
                if ((code >= 200 && code < 300) || code == 416) {
                    return conn;
                }
                if (cancelled != null) {
                    ACTIVE_CONNS.remove(cancelled, conn);
                }
                conn.disconnect();
                throw new IOException("HTTP " + code);
            } catch (Throwable t) {
                if (cancelled != null) {
                    ACTIVE_CONNS.remove(cancelled, conn);
                }
                try { conn.disconnect(); } catch (Throwable ignored) {}
                if (t instanceof Exception) {
                    throw (Exception) t;
                }
                throw new IOException(t);
            }
        }
        throw new IOException("Too many redirects");
    }

    private static final class FastDualStackSSLSocketFactory extends SSLSocketFactory {
        private final SSLSocketFactory delegate;
        private final AtomicBoolean cancelled;

        FastDualStackSSLSocketFactory(SSLSocketFactory delegate, AtomicBoolean cancelled) {
            this.delegate = delegate;
            this.cancelled = cancelled;
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return delegate.getDefaultCipherSuites();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return delegate.getSupportedCipherSuites();
        }

        @Override
        public Socket createSocket() throws IOException {
            if (cancelled != null && cancelled.get()) {
                throw new IOException("Cancelled");
            }
            Socket s = delegate.createSocket();
            configureSocket(s);
            trackSocket(cancelled, s);
            return s;
        }

        @Override
        public Socket createSocket(Socket s, String host, int port, boolean autoClose) throws IOException {
            if (cancelled != null && cancelled.get()) {
                throw new IOException("Cancelled");
            }
            trackSocket(cancelled, s);
            configureSocket(s);
            Socket ssl = delegate.createSocket(s, host, port, autoClose);
            trackSocket(cancelled, ssl);
            return ssl;
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            Socket tcp = connectBestAddress(host, port);
            Socket ssl = delegate.createSocket(tcp, host, port, true);
            trackSocket(cancelled, ssl);
            return ssl;
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException {
            Socket tcp = connectBestAddress(host, port);
            Socket ssl = delegate.createSocket(tcp, host, port, true);
            trackSocket(cancelled, ssl);
            return ssl;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (cancelled != null && cancelled.get()) {
                throw new IOException("Cancelled");
            }
            Socket sock = delegate.createSocket(host, port);
            configureSocket(sock);
            trackSocket(cancelled, sock);
            return sock;
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
            if (cancelled != null && cancelled.get()) {
                throw new IOException("Cancelled");
            }
            Socket sock = delegate.createSocket(address, port, localAddress, localPort);
            configureSocket(sock);
            trackSocket(cancelled, sock);
            return sock;
        }

        private Socket connectBestAddress(String host, int port) throws IOException {
            InetAddress[] all = InetAddress.getAllByName(host);
            List<InetAddress> ordered = new ArrayList<>(all.length);
            for (InetAddress addr : all) {
                if (addr instanceof Inet4Address) {
                    ordered.add(addr);
                }
            }
            for (InetAddress addr : all) {
                if (!(addr instanceof Inet4Address)) {
                    ordered.add(addr);
                }
            }
            IOException lastEx = null;
            for (int i = 0; i < ordered.size(); i++) {
                if (cancelled != null && cancelled.get()) {
                    throw new IOException("Cancelled");
                }
                Socket tcp = new Socket();
                trackSocket(cancelled, tcp);
                try {
                    configureSocket(tcp);
                    tcp.connect(new InetSocketAddress(ordered.get(i), port), PER_IP_CONNECT_TIMEOUT_MS);
                    return tcp;
                } catch (IOException ex) {
                    lastEx = ex;
                    try { tcp.close(); } catch (Throwable ignored) {}
                }
            }
            if (lastEx != null) {
                throw lastEx;
            }
            throw new IOException("No addresses resolved for " + host);
        }

        private static void configureSocket(Socket s) {
            try {
                s.setTcpNoDelay(true);
                s.setReceiveBufferSize(262144);
            } catch (Throwable ignored) {
            }
        }
    }

    private static long parseContentRangeTotal(String header) {
        if (TextUtils.isEmpty(header)) {
            return -1L;
        }
        int slash = header.lastIndexOf('/');
        if (slash < 0 || slash + 1 >= header.length()) {
            return -1L;
        }
        String totalStr = header.substring(slash + 1).trim();
        if ("*".equals(totalStr)) {
            return -1L;
        }
        try {
            return Long.parseLong(totalStr);
        } catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    private static long getContentLength(HttpURLConnection conn) {
        if (conn == null) {
            return -1L;
        }
        long len = conn.getContentLengthLong();
        if (len > 0L) {
            return len;
        }
        String h = conn.getHeaderField("Content-Length");
        if (!TextUtils.isEmpty(h)) {
            try {
                return Long.parseLong(h.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return -1L;
    }

    public static void extractZipVerified(File zipFile, File destDir, AtomicBoolean cancelled) throws IOException {
        if (zipFile == null || !zipFile.isFile() || zipFile.length() <= 0L) {
            throw new IOException("Invalid zip file");
        }
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        String destCanonical = destDir.getCanonicalPath();
        byte[] buf = new byte[IO_BUFFER_SIZE];
        int entries = 0;
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile), IO_BUFFER_SIZE))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (cancelled != null && cancelled.get()) {
                    return;
                }
                String name = entry.getName();
                if (TextUtils.isEmpty(name)) {
                    continue;
                }
                File out = new File(destDir, name);
                String outCanonical = out.getCanonicalPath();
                if (!outCanonical.equals(destCanonical) && !outCanonical.startsWith(destCanonical + File.separator)) {
                    throw new IOException("Zip traversal blocked: " + name);
                }
                if (entry.isDirectory()) {
                    out.mkdirs();
                } else {
                    File parent = out.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        int r;
                        while ((r = zis.read(buf)) != -1) {
                            if (cancelled != null && cancelled.get()) {
                                return;
                            }
                            fos.write(buf, 0, r);
                        }
                        fos.flush();
                    }
                    entries++;
                }
                zis.closeEntry();
            }
        }
        if (entries == 0) {
            throw new IOException("Empty or corrupt zip archive");
        }
    }

    public static String formatActiveItemSubtitle(Context ctx, String displayName, VoiceDownloadService.TaskInfo task) {
        if (ctx == null || task == null) {
            return displayName != null ? displayName : "";
        }
        if (task.queued) {
            int resId = task.isUpdate ? R.string.voice_state_queued_update : R.string.voice_state_queued_download;
            return ctx.getString(resId, displayName);
        }
        int resId = task.isUpdate ? R.string.voice_state_updating : R.string.voice_state_downloading;
        return ctx.getString(resId, displayName, task.progress);
    }
}
