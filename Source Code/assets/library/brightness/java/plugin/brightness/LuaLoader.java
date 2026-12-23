package plugin.brightness;

import android.view.WindowManager;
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
        NamedJavaFunction[] functions = { new Set(), new Reset() };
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

    static class Set implements NamedJavaFunction {
        @Override
        public String getName() { return "set"; }

        @Override
        public int invoke(LuaState L) {
            final float value = (float) Math.max(0.01, Math.min(1, L.checkNumber(1)));
            ui(new Runnable() {
                public void run() {
                    WindowManager.LayoutParams p = activity().getWindow().getAttributes();
                    p.screenBrightness = value;
                    activity().getWindow().setAttributes(p);
                }
            });
            return 0;
        }
    }

    static class Reset implements NamedJavaFunction {
        @Override
        public String getName() { return "reset"; }

        @Override
        public int invoke(LuaState L) {
            ui(new Runnable() {
                public void run() {
                    WindowManager.LayoutParams p = activity().getWindow().getAttributes();
                    p.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                    activity().getWindow().setAttributes(p);
                }
            });
            return 0;
        }
    }

}
