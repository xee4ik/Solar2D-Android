package plugin.device;

import android.os.Build;
import java.util.Locale;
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
        NamedJavaFunction[] functions = { new Model(), new Android(), new Language() };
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

    static class Model implements NamedJavaFunction {
        @Override
        public String getName() { return "model"; }

        @Override
        public int invoke(LuaState L) {
            L.pushString(Build.MANUFACTURER + " " + Build.MODEL);
            return 1;
        }
    }

    static class Android implements NamedJavaFunction {
        @Override
        public String getName() { return "android"; }

        @Override
        public int invoke(LuaState L) {
            L.pushInteger(Build.VERSION.SDK_INT);
            return 1;
        }
    }

    static class Language implements NamedJavaFunction {
        @Override
        public String getName() { return "language"; }

        @Override
        public int invoke(LuaState L) {
            L.pushString(Locale.getDefault().getLanguage());
            return 1;
        }
    }

}
