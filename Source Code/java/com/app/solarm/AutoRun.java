package com.app.solarm;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;

/** Синхронизация + запуск: запускает симулятор после его установки. */
public final class AutoRun {
    private static final String SIM = "com.app.solarm.sim";

    private static File dir() {
        return new File(Environment.getExternalStorageDirectory(), "Solar-Mide");
    }

    public static void arm(Activity a, File project) {
        SharedPreferences p = a.getSharedPreferences("autorun", Context.MODE_PRIVATE);
        p.edit().clear().commit();
        if (project == null || !new File(project, "main.lua").isFile()) return;
        try {
            dir().mkdirs();
            write(new File(dir(), "simulator.cfg"), project.getAbsolutePath() + "\n");
            write(new File(dir(), "autorun.flag"), "1");
            p.edit().putLong("at", System.currentTimeMillis()).commit();
        } catch (Exception ignored) {
        }
    }

    /** Отметка «пользователь заходил в Solar-Mide»: по ней симулятор перезапускается. */
    public static void stamp() {
        try {
            dir().mkdirs();
            write(new File(dir(), "ide.stamp"), String.valueOf(System.currentTimeMillis()));
        } catch (Exception ignored) {
        }
    }

    public static void resume(Activity a) {
        stamp();
        SharedPreferences p = a.getSharedPreferences("autorun", Context.MODE_PRIVATE);
        long at = p.getLong("at", 0);
        if (at == 0) return;
        try {
            // ждём, пока симулятор действительно переустановится
            if (a.getPackageManager().getPackageInfo(SIM, 0).lastUpdateTime < at) return;
            p.edit().clear().commit();
            // флага нет: симулятор уже открыли кнопкой в установщике
            if (System.currentTimeMillis() - at > 600000 || !new File(dir(), "autorun.flag").delete()) return;
            Intent i = a.getPackageManager().getLaunchIntentForPackage(SIM);
            if (i != null) a.startActivity(i);
        } catch (Exception ignored) {
        }
    }

    private static void write(File f, String s) throws java.io.IOException {
        OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8");
        try {
            w.write(s);
        } finally {
            w.close();
        }
    }
}
