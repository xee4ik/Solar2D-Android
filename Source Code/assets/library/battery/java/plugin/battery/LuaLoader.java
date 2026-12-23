package plugin.battery;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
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
        NamedJavaFunction[] functions = { new Level(), new Charging() };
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

    static class Level implements NamedJavaFunction {
        @Override
        public String getName() { return "level"; }

        @Override
        public int invoke(LuaState L) {
            Intent i = activity().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int level = i == null ? -1 : i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = i == null ? -1 : i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            L.pushNumber(level < 0 || scale <= 0 ? -1 : level * 100.0 / scale);
            return 1;
        }
    }

    static class Charging implements NamedJavaFunction {
        @Override
        public String getName() { return "charging"; }

        @Override
        public int invoke(LuaState L) {
            Intent i = activity().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int status = i == null ? -1 : i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            L.pushBoolean(status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL);
            return 1;
        }
    }

}
