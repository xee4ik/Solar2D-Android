package plugin.toaster;

import android.widget.Toast;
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
        NamedJavaFunction[] functions = { new Show() };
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

    static class Show implements NamedJavaFunction {
        @Override
        public String getName() { return "show"; }

        @Override
        public int invoke(LuaState L) {
            final String text = L.checkString(1);
            final boolean longer = !L.isNoneOrNil(2) && L.toBoolean(2);
            post(new Runnable() {
                public void run() {
                    Toast.makeText(activity(), text, longer ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
                }
            });
            return 0;
        }
    }

}
