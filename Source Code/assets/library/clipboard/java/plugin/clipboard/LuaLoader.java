package plugin.clipboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import com.ansca.corona.CoronaActivity;
import com.ansca.corona.CoronaEnvironment;
import com.naef.jnlua.JavaFunction;
import com.naef.jnlua.LuaState;
import com.naef.jnlua.NamedJavaFunction;

public class LuaLoader implements JavaFunction {
    @Override
    public int invoke(LuaState L) {
        NamedJavaFunction[] functions = { new Copy(), new Paste() };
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

    static CoronaActivity activity() { return CoronaEnvironment.getCoronaActivity(); }

    static class Copy implements NamedJavaFunction {
        @Override
        public String getName() { return "copy"; }

        @Override
        public int invoke(LuaState L) {
            final String text = L.checkString(1);
            ui(new Runnable() {
                public void run() {
                    ClipboardManager m = (ClipboardManager) activity().getSystemService(Context.CLIPBOARD_SERVICE);
                    m.setPrimaryClip(ClipData.newPlainText("text", text));
                }
            });
            return 0;
        }
    }

    static class Paste implements NamedJavaFunction {
        @Override
        public String getName() { return "paste"; }

        @Override
        public int invoke(LuaState L) {
            final String[] result = { null };
            ui(new Runnable() {
                public void run() {
                    ClipboardManager m = (ClipboardManager) activity().getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = m.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0) {
                        CharSequence s = clip.getItemAt(0).coerceToText(activity());
                        if (s != null) result[0] = s.toString();
                    }
                }
            });
            if (result[0] == null) L.pushNil(); else L.pushString(result[0]);
            return 1;
        }
    }

}
