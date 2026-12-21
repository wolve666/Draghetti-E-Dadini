package it.draghettiedadini.app;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Aggiornamento dentro l'app.
// Regola: l'APK sta SOLO nella cache privata (cacheDir/updates), un file alla volta,
// cancellato se il download fallisce o se l'aggiornamento è già installato. Mai nella cartella Download.
@CapacitorPlugin(name = "Updater")
public class UpdaterPlugin extends Plugin {
    private final ExecutorService ex = Executors.newSingleThreadExecutor();
    private volatile boolean cancel = false;

    private File dir() { return new File(getContext().getCacheDir(), "updates"); }
    private File apk() { return new File(dir(), "update.apk"); }

    private static void wipe(File d) {
        File[] fs = d.listFiles();
        if (fs != null) for (File f : fs) f.delete();
    }

    @Override
    public void load() {
        // pulizia all'avvio: se la versione installata è uguale o più nuova dell'APK in cache, l'APK non serve più
        ex.execute(() -> {
            try {
                File f = apk();
                File[] all = dir().listFiles();
                if (all != null) for (File x : all) if (!x.getName().equals("update.apk")) x.delete();
                if (!f.exists()) return;
                PackageManager pm = getContext().getPackageManager();
                PackageInfo inCache = pm.getPackageArchiveInfo(f.getPath(), 0);
                PackageInfo installed = pm.getPackageInfo(getContext().getPackageName(), 0);
                if (inCache == null || vc(inCache) <= vc(installed)) f.delete();
            } catch (Exception e) { wipe(dir()); }
        });
    }

    private static long vc(PackageInfo p) { return Build.VERSION.SDK_INT >= 28 ? p.getLongVersionCode() : p.versionCode; }

    @PluginMethod
    public void download(PluginCall c) {
        String url = c.getString("url");
        if (url == null) { c.reject("URL mancante"); return; }
        cancel = false;
        ex.execute(() -> {
            File d = dir();
            d.mkdirs();
            wipe(d); // un solo file alla volta: il nuovo download cancella il precedente
            File f = apk();
            HttpURLConnection con = null;
            try {
                URL u = new URL(url);
                int hops = 0;
                while (true) { // GitHub rimanda a un altro indirizzo per i file delle release
                    con = (HttpURLConnection) u.openConnection();
                    con.setInstanceFollowRedirects(false);
                    con.setConnectTimeout(20000);
                    con.setReadTimeout(30000);
                    int code = con.getResponseCode();
                    if (code >= 300 && code < 400 && hops++ < 5) { u = new URL(u, con.getHeaderField("Location")); con.disconnect(); continue; }
                    if (code != 200) throw new Exception("HTTP " + code);
                    break;
                }
                long total = con.getContentLengthLong(), done = 0;
                int lastPct = -1;
                try (InputStream in = con.getInputStream(); OutputStream out = new FileOutputStream(f)) {
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        if (cancel) throw new Exception("annullato");
                        out.write(buf, 0, n);
                        done += n;
                        int pct = total > 0 ? (int) (done * 100 / total) : -1;
                        if (pct != lastPct) {
                            lastPct = pct;
                            JSObject p = new JSObject();
                            p.put("pct", pct);
                            p.put("done", done);
                            p.put("total", total);
                            notifyListeners("progress", p);
                        }
                    }
                }
                JSObject r = new JSObject();
                r.put("bytes", done);
                c.resolve(r);
            } catch (Exception e) {
                f.delete(); // download annullato o fallito: niente file a metà
                c.reject("Download non riuscito: " + e.getMessage());
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }

    @PluginMethod
    public void cancel(PluginCall c) { cancel = true; c.resolve(); }

    @PluginMethod
    public void install(PluginCall c) {
        File f = apk();
        if (!f.exists()) { c.reject("Nessun aggiornamento scaricato"); return; }
        if (Build.VERSION.SDK_INT >= 26 && !getContext().getPackageManager().canRequestPackageInstalls()) {
            Intent s = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getContext().getPackageName()));
            s.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(s);
            JSObject r = new JSObject();
            r.put("needsPermission", true);
            c.resolve(r);
            return;
        }
        Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", f);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        c.resolve();
    }

    @PluginMethod
    public void clear(PluginCall c) { wipe(dir()); c.resolve(); }
}
