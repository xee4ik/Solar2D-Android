package plugin.share;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;
import com.ansca.corona.CoronaActivity;
import com.ansca.corona.CoronaEnvironment;
import com.naef.jnlua.JavaFunction;
import com.naef.jnlua.LuaState;
import com.naef.jnlua.NamedJavaFunction;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class LuaLoader implements JavaFunction {
    @Override
    public int invoke(LuaState L) {
        NamedJavaFunction[] functions = { new Text(), new FileShare() };
        L.register(L.toString(1), functions);
        return 1;
    }

    /** Выполняет код в потоке интерфейса и ждёт завершения. */
    static void ui(final Runnable job) {
        CoronaActivity activity = CoronaEnvironment.getCoronaActivity();
        if (activity == null) return;
        final CountDownLatch done = new CountDownLatch(1);
        activity.runOnUiThread(new Runnable() {
            public void run() {
                try { job.run(); } finally { done.countDown(); }
            }
        });
        try { done.await(2, TimeUnit.SECONDS); } catch (InterruptedException e) { }
    }

    /** Запускает код в потоке интерфейса, не задерживая Lua. */
    static void post(Runnable job) {
        CoronaActivity activity = CoronaEnvironment.getCoronaActivity();
        if (activity != null) activity.runOnUiThread(job);
    }

    static CoronaActivity activity() { return CoronaEnvironment.getCoronaActivity(); }

    static void chooser(final Intent send) {
        post(new Runnable() {
            public void run() {
                activity().startActivity(Intent.createChooser(send, null));
            }
        });
    }

    static class Text implements NamedJavaFunction {
        @Override
        public String getName() { return "text"; }

        @Override
        public int invoke(LuaState L) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, L.checkString(1));
            chooser(send);
            return 0;
        }
    }

    static class FileShare implements NamedJavaFunction {
        @Override
        public String getName() { return "file"; }

        @Override
        public int invoke(LuaState L) {
            java.io.File source = new java.io.File(L.checkString(1));
            String caption = L.isNoneOrNil(2) ? null : L.toString(2);
            String mime = L.isNoneOrNil(3) ? null : L.toString(3);
            if (!source.isFile()) {
                L.pushBoolean(false);
                L.pushString("file not found: " + source.getPath());
                return 2;
            }
            if (mime == null) mime = guess(source.getName());
            try {
                Uri uri = expose(source, mime);
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType(mime);
                send.putExtra(Intent.EXTRA_STREAM, uri);
                if (caption != null) send.putExtra(Intent.EXTRA_TEXT, caption); // Telegram ставит это как подпись
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                chooser(send);
                L.pushBoolean(true);
                return 1;
            } catch (Exception e) {
                L.pushBoolean(false);
                L.pushString(String.valueOf(e));
                return 2;
            }
        }
    }

    static String guess(String name) {
        int dot = name.lastIndexOf('.');
        String type = dot < 0 ? null
                : MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substring(dot + 1).toLowerCase(Locale.ROOT));
        return type == null ? "application/octet-stream" : type;
    }

    static void copy(java.io.File from, OutputStream out) throws IOException {
        InputStream in = new FileInputStream(from);
        try {
            byte[] buffer = new byte[16384];
            for (int n; (n = in.read(buffer)) > 0;) out.write(buffer, 0, n);
        } finally {
            in.close();
            out.close();
        }
    }

    /** Адрес, который сможет прочитать другое приложение. */
    static Uri expose(java.io.File source, String mime) throws IOException {
        CoronaActivity activity = activity();
        if (activity == null) throw new IOException("no activity");
        if (Build.VERSION.SDK_INT >= 29) {
            Uri collection;
            String dir;
            if (mime.startsWith("audio/")) {
                collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                dir = Environment.DIRECTORY_MUSIC;
            } else if (mime.startsWith("image/")) {
                collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                dir = Environment.DIRECTORY_PICTURES;
            } else if (mime.startsWith("video/")) {
                collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                dir = Environment.DIRECTORY_MOVIES;
            } else {
                collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
                dir = Environment.DIRECTORY_DOWNLOADS;
            }
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, source.getName());
            values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, dir + "/Solar2DShare");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            ContentResolver resolver = activity.getContentResolver();
            Uri uri = resolver.insert(collection, values);
            if (uri == null) throw new IOException("MediaStore refused the file");
            try {
                OutputStream out = resolver.openOutputStream(uri);
                if (out == null) throw new IOException("cannot write");
                copy(source, out);
            } catch (IOException e) {
                resolver.delete(uri, null, null);
                throw e;
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return uri;
        }
        // старый Android: копия во внешнем кэше и обычный путь к файлу
        java.io.File dir = activity.getExternalCacheDir();
        if (dir == null) throw new IOException("no external storage");
        java.io.File target = new java.io.File(dir, source.getName());
        copy(source, new java.io.FileOutputStream(target));
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
        return Uri.fromFile(target);
    }
}
