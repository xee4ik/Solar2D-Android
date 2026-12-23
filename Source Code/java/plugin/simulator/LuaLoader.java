package plugin.simulator;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import com.ansca.corona.CoronaActivity;
import com.ansca.corona.CoronaEnvironment;
import com.ansca.corona.CoronaLua;
import com.ansca.corona.CoronaRuntime;
import com.ansca.corona.CoronaRuntimeTask;
import com.ansca.corona.CoronaRuntimeTaskDispatcher;
import com.naef.jnlua.JavaFunction;
import com.naef.jnlua.LuaState;
import com.naef.jnlua.NamedJavaFunction;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;

/* loaded from: /home/claude/dex/assets/sim/plugin/simulator/dex/classes.dex */
public class LuaLoader implements JavaFunction {
    public int invoke(LuaState luaState) {
        luaState.register(luaState.toString(1), new NamedJavaFunction[]{new HasAccess(), new RequestAccess(), new Sync(), new Restart(), new ExtDir(), new Init(), new Log(), new Open(), new Collapse(), new IsOpen(), new Alert()});
        return 1;
    }

    static CoronaActivity activity() {
        return CoronaEnvironment.getCoronaActivity();
    }

    static boolean access() {
        CoronaActivity activity = activity();
        if (activity == null) {
            return false;
        }
        return Build.VERSION.SDK_INT >= 30 ? Environment.isExternalStorageManager() : activity.checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE") == 0;
    }

    static class HasAccess implements NamedJavaFunction {
        public String getName() {
            return "hasAccess";
        }

        HasAccess() {
        }

        public int invoke(LuaState luaState) {
            luaState.pushBoolean(LuaLoader.access());
            return 1;
        }
    }

    static class RequestAccess implements NamedJavaFunction {
        public String getName() {
            return "requestAccess";
        }

        RequestAccess() {
        }

        public int invoke(LuaState luaState) {
            final CoronaActivity activity = LuaLoader.activity();
            if (activity == null) {
                return 0;
            }
            activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.RequestAccess.1
                @Override // java.lang.Runnable
                public void run() {
                    if (Build.VERSION.SDK_INT >= 30) {
                        activity.startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse("package:" + activity.getPackageName())));
                        return;
                    }
                    activity.requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
                }
            });
            return 0;
        }
    }

    static class ExtDir implements NamedJavaFunction {
        public String getName() {
            return "extDir";
        }

        ExtDir() {
        }

        public int invoke(LuaState luaState) {
            luaState.pushString(Environment.getExternalStorageDirectory().getPath());
            return 1;
        }
    }

    static void recreate() {
        final CoronaActivity activity = activity();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.1
            @Override // java.lang.Runnable
            public void run() {
                activity.recreate();
            }
        });
    }

    static class Restart implements NamedJavaFunction {
        public String getName() {
            return "restart";
        }

        Restart() {
        }

        public int invoke(LuaState luaState) {
            LuaLoader.recreate();
            return 0;
        }
    }

    static class Init implements NamedJavaFunction {
        public String getName() {
            return "init";
        }

        Init() {
        }

        public int invoke(LuaState luaState) {
            final CoronaActivity activity = LuaLoader.activity();
            if (activity == null) {
                return 0;
            }
            activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.Init.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Console.init(activity);
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
            });
            return 0;
        }
    }

    static class Log implements NamedJavaFunction {
        public String getName() {
            return "log";
        }

        Log() {
        }

        public int invoke(LuaState luaState) {
            final String luaState2 = luaState.isNoneOrNil(1) ? "" : luaState.toString(1);
            final String luaState3 = luaState.isNoneOrNil(2) ? "print" : luaState.toString(2);
            CoronaActivity activity = LuaLoader.activity();
            if (activity == null) {
                return 0;
            }
            activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.Log.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Console.add(luaState2, luaState3);
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
            });
            return 0;
        }
    }

    static class Open implements NamedJavaFunction {
        public String getName() {
            return "open";
        }

        Open() {
        }

        public int invoke(LuaState luaState) {
            CoronaActivity activity = LuaLoader.activity();
            if (activity == null) {
                return 0;
            }
            activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.Open.1
                @Override // java.lang.Runnable
                public void run() {
                    Console.expand();
                }
            });
            return 0;
        }
    }

    static class Collapse implements NamedJavaFunction {
        public String getName() {
            return "collapse";
        }

        Collapse() {
        }

        public int invoke(LuaState luaState) {
            CoronaActivity activity = LuaLoader.activity();
            if (activity == null) {
                return 0;
            }
            activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.Collapse.1
                @Override // java.lang.Runnable
                public void run() {
                    Console.collapse();
                }
            });
            return 0;
        }
    }

    static class IsOpen implements NamedJavaFunction {
        public String getName() {
            return "isOpen";
        }

        IsOpen() {
        }

        public int invoke(LuaState luaState) {
            luaState.pushBoolean(Console.open);
            return 1;
        }
    }

    static class Alert implements NamedJavaFunction {
        public String getName() {
            return "alert";
        }

        Alert() {
        }

        public int invoke(LuaState luaState) {
            final String luaState2 = luaState.isNoneOrNil(1) ? "" : luaState.toString(1);
            final String luaState3 = luaState.isNoneOrNil(2) ? "" : luaState.toString(2);
            final String luaState4 = luaState.isNoneOrNil(3) ? null : luaState.toString(3);
            final int newRef = CoronaLua.isListener(luaState, 4, "simulator") ? CoronaLua.newRef(luaState, 4) : -1;
            final CoronaRuntimeTaskDispatcher coronaRuntimeTaskDispatcher = new CoronaRuntimeTaskDispatcher(luaState);
            final CoronaActivity activity = LuaLoader.activity();
            if (activity == null) {
                return 0;
            }
            activity.runOnUiThread(new Runnable() { // from class: plugin.simulator.LuaLoader.Alert.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        AlertDialog.Builder builder = new AlertDialog.Builder(activity, 2);
                        builder.setTitle(luaState2).setMessage(luaState3).setCancelable(false);
                        String str = luaState4;
                        if (str != null) {
                            final CoronaRuntimeTaskDispatcher coronaRuntimeTaskDispatcher2 = coronaRuntimeTaskDispatcher;
                            final int i = newRef;
                            builder.setPositiveButton(str, new DialogInterface.OnClickListener() { // from class: plugin.simulator.LuaLoader.Alert.1.1
                                @Override // android.content.DialogInterface.OnClickListener
                                public void onClick(DialogInterface dialogInterface, int i2) {
                                    LuaLoader.send(coronaRuntimeTaskDispatcher2, i, "ok", null, 0, 0, 0);
                                }
                            });
                        }
                        builder.show();
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
            });
            return 0;
        }
    }

    static void send(CoronaRuntimeTaskDispatcher coronaRuntimeTaskDispatcher, final int i, final String str, final String str2, final int i2, final int i3, final int i4) {
        coronaRuntimeTaskDispatcher.send(new CoronaRuntimeTask() { // from class: plugin.simulator.LuaLoader.2
            public void executeUsing(CoronaRuntime coronaRuntime) {
                try {
                    LuaState luaState = coronaRuntime.getLuaState();
                    if (i == -1) {
                        return;
                    }
                    CoronaLua.newEvent(luaState, "simulator");
                    luaState.pushString(str);
                    luaState.setField(-2, "phase");
                    String str3 = str2;
                    if (str3 != null) {
                        luaState.pushString(str3);
                        luaState.setField(-2, "message");
                    }
                    luaState.pushInteger(i2);
                    luaState.setField(-2, "copied");
                    luaState.pushInteger(i3);
                    luaState.setField(-2, "deleted");
                    luaState.pushInteger(i4);
                    luaState.setField(-2, "total");
                    CoronaLua.dispatchEvent(luaState, i, 0);
                    CoronaLua.deleteRef(luaState, i);
                } catch (Exception unused) {
                }
            }
        });
    }

    static class Sync implements NamedJavaFunction {
        public String getName() {
            return "sync";
        }

        Sync() {
        }

        public int invoke(LuaState luaState) {
            final File file = new File(luaState.checkString(1));
            final File file2 = new File(luaState.checkString(2));
            final int newRef = CoronaLua.isListener(luaState, 3, "simulator") ? CoronaLua.newRef(luaState, 3) : -1;
            final CoronaRuntimeTaskDispatcher coronaRuntimeTaskDispatcher = new CoronaRuntimeTaskDispatcher(luaState);
            new Thread(null, new Runnable() { // from class: plugin.simulator.LuaLoader.Sync.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (!file.isDirectory()) {
                            throw new IOException("project folder not found: " + file.getPath());
                        }
                        int[] iArr = new int[3];
                        if (!file2.isDirectory() && !file2.mkdirs()) {
                            throw new IOException("cannot create " + file2.getPath());
                        }
                        LuaLoader.mirror(file, file2, true, iArr);
                        LuaLoader.send(coronaRuntimeTaskDispatcher, newRef, "done", null, iArr[0], iArr[1], iArr[2]);
                    } catch (Throwable th) {
                        LuaLoader.send(coronaRuntimeTaskDispatcher, newRef, "error", th.getMessage() != null ? th.getMessage() : String.valueOf(th), 0, 0, 0);
                    }
                }
            }, "simulator-sync", 2097152L).start();
            return 0;
        }
    }

    static boolean skip(String str, boolean z) {
        String lowerCase = str.toLowerCase(Locale.ROOT);
        return str.startsWith(".") || str.startsWith("__") || (z && str.equals("_plugins_")) || lowerCase.endsWith(".apk") || lowerCase.endsWith(".aab") || str.equals("AndroidManifest.xml");
    }

    static void mirror(File file, File file2, boolean z, int[] iArr) throws IOException {
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            throw new IOException("no access to " + file.getPath());
        }
        HashSet hashSet = new HashSet();
        for (File file3 : listFiles) {
            if (!skip(file3.getName(), z)) {
                hashSet.add(file3.getName());
                File file4 = new File(file2, file3.getName());
                if (file3.isDirectory()) {
                    if (file4.exists() && !file4.isDirectory()) {
                        delete(file4);
                    }
                    if (!file4.isDirectory() && !file4.mkdirs()) {
                        throw new IOException("cannot create " + file4.getPath());
                    }
                    mirror(file3, file4, false, iArr);
                } else {
                    iArr[2] = iArr[2] + 1;
                    if (file4.isDirectory()) {
                        delete(file4);
                    }
                    if (!file4.isFile() || file4.length() != file3.length() || file4.lastModified() != file3.lastModified()) {
                        copyFile(file3, file4);
                        iArr[0] = iArr[0] + 1;
                    }
                }
            }
        }
        File[] listFiles2 = file2.listFiles();
        if (listFiles2 != null) {
            for (File file5 : listFiles2) {
                if (!hashSet.contains(file5.getName())) {
                    delete(file5);
                    iArr[1] = iArr[1] + 1;
                }
            }
        }
    }

    static void copyFile(File file, File file2) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                byte[] bArr = new byte[65536];
                while (true) {
                    int read = fileInputStream.read(bArr);
                    if (read > 0) {
                        fileOutputStream.write(bArr, 0, read);
                    } else {
                        fileInputStream.close();
                        file2.setLastModified(file.lastModified());
                        return;
                    }
                }
            } finally {
                fileOutputStream.close();
            }
        } catch (Throwable th) {
            fileInputStream.close();
            throw th;
        }
    }

    static void delete(File file) {
        File[] listFiles = file.listFiles();
        if (listFiles != null) {
            for (File file2 : listFiles) {
                delete(file2);
            }
        }
        file.delete();
    }
}
