package com.app.solarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.app.solarm.Builder;
import com.app.solarm.FilePick;
import com.app.solarm.ProjectTemplates;
import com.app.solarm.SignKeys;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.eclipse.jdt.internal.compiler.util.Util;

/* loaded from: classes.dex */
class BuildUi {
    static final String SIM_PACKAGE = "com.app.solarm.sim";
    static boolean building;

    /* renamed from: a, reason: collision with root package name */
    private final Activity f1665a;
    private final Runnable changed;

    /* JADX INFO: Access modifiers changed from: private */
    interface Added {
        void done(String str);
    }

    static /* synthetic */ void lambda$5() {
    }

    BuildUi(Activity activity, Runnable runnable) {
        this.f1665a = activity;
        this.changed = runnable;
    }

    private EditText field(LinearLayout linearLayout, String str, String str2) {
        TextView textView = new TextView(this.f1665a);
        textView.setText(str);
        linearLayout.addView(textView);
        EditText editText = new EditText(this.f1665a);
        editText.setText(str2);
        editText.setSingleLine();
        linearLayout.addView(editText);
        return editText;
    }

    private void fillKeys(final LinearLayout linearLayout, final String[] strArr) {
        linearLayout.removeAllViews();
        ArrayList<String> arrayList = new ArrayList();
        arrayList.add("");
        arrayList.addAll(SignKeys.list(this.f1665a));
        if (!arrayList.contains(strArr[0])) {
            strArr[0] = "";
        }
        final ArrayList arrayList2 = new ArrayList();
        for (final String str : arrayList) {
            LinearLayout linearLayout2 = new LinearLayout(this.f1665a);
            linearLayout2.setGravity(16);
            final RadioButton radioButton = new RadioButton(this.f1665a);
            radioButton.setText(str.isEmpty() ? L.t("Тестовый", "Test key") : str);
            radioButton.setChecked(str.equals(strArr[0]));
            radioButton.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    BuildUi.lambda$0(strArr, str, arrayList2, radioButton, view);
                }
            });
            arrayList2.add(radioButton);
            linearLayout2.addView(radioButton, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (!str.isEmpty()) {
                TextView textView = new TextView(this.f1665a);
                textView.setText(L.t("Убрать", "Remove"));
                textView.setTextColor(Color.GRAY);
                textView.setPadding(24, 24, 8, 24);
                textView.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda1
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        BuildUi.this.m1958lambda$1$comappsolarmBuildUi(str, strArr, linearLayout, view);
                    }
                });
                linearLayout2.addView(textView);
            }
            linearLayout.addView(linearLayout2);
        }
        TextView textView2 = new TextView(this.f1665a);
        textView2.setText(L.t("Добавить ключ...", "Add a key..."));
        textView2.setPadding(8, 24, 8, 24);
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                BuildUi.this.m1970lambda$3$comappsolarmBuildUi(strArr, linearLayout, view);
            }
        });
        linearLayout.addView(textView2);
    }

    static /* synthetic */ void lambda$0(String[] strArr, String str, List list, RadioButton radioButton, View view) {
        strArr[0] = str;
        Iterator it = list.iterator();
        while (it.hasNext()) {
            RadioButton radioButton2 = (RadioButton) it.next();
            radioButton2.setChecked(radioButton2 == radioButton);
        }
    }

    /* renamed from: lambda$1$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1958lambda$1$comappsolarmBuildUi(final String str, final String[] strArr, final LinearLayout linearLayout, View view) {
        new AlertDialog.Builder(this.f1665a).setTitle(L.t("Убрать ключ из списка?", "Remove the key from the list?")).setMessage(L.t("Файл, который вы выбирали, не удаляется. Чтобы использовать ключ снова, добавьте его заново.", "The file you picked is not deleted. To use the key again, add it again.")).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(L.t("Убрать", "Remove"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BuildUi.this.m1966lambda$2$comappsolarmBuildUi(str, strArr, linearLayout, dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$2$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1966lambda$2$comappsolarmBuildUi(String str, String[] strArr, LinearLayout linearLayout, DialogInterface dialogInterface, int i) {
        SignKeys.remove(this.f1665a, str);
        if (str.equals(strArr[0])) {
            strArr[0] = "";
        }
        fillKeys(linearLayout, strArr);
    }

    /* renamed from: lambda$3$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1970lambda$3$comappsolarmBuildUi(final String[] strArr, final LinearLayout linearLayout, View view) {
        addKey(new Added() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda3
            @Override // com.app.solarm.BuildUi.Added
            public final void done(String str) {
                BuildUi.this.m1971lambda$4$comappsolarmBuildUi(strArr, linearLayout, str);
            }
        }, new Runnable() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                BuildUi.lambda$5();
            }
        });
    }

    /* renamed from: lambda$4$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1971lambda$4$comappsolarmBuildUi(String[] strArr, LinearLayout linearLayout, String str) {
        strArr[0] = str;
        fillKeys(linearLayout, strArr);
    }

    private void addKey(final Added added, final Runnable runnable) {
        FilePick.show(this.f1665a, L.t("Файл ключа (.jks, .p12)", "Key file (.jks, .p12)"), new FilePick.Callback() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda6
            @Override // com.app.solarm.FilePick.Callback
            public final void picked(File file) {
                BuildUi.this.m1972lambda$6$comappsolarmBuildUi(runnable, added, file);
            }
        });
    }

    /* renamed from: lambda$6$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1972lambda$6$comappsolarmBuildUi(final Runnable runnable, final Added added, final File file) {
        LinearLayout linearLayout = new LinearLayout(this.f1665a);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(48, 16, 48, 0);
        final EditText field = field(linearLayout, L.t("Имя ключа (alias)", "Key alias"), "");
        final EditText field2 = field(linearLayout, L.t("Пароль хранилища", "Keystore password"), "");
        field2.setInputType(129);
        final EditText field3 = field(linearLayout, L.t("Пароль ключа (если такой же, оставьте пустым)", "Key password (leave empty if the same)"), "");
        field3.setInputType(129);
        new AlertDialog.Builder(this.f1665a).setTitle(file.getName()).setView(linearLayout).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda19
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                Runnable.this.run();
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda20
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                Runnable.this.run();
            }
        }).setPositiveButton(L.t("Добавить", "Add"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda21
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BuildUi.this.m1973lambda$9$comappsolarmBuildUi(file, field, field2, field3, added, runnable, dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$9$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1973lambda$9$comappsolarmBuildUi(File file, EditText editText, EditText editText2, EditText editText3, Added added, final Runnable runnable, DialogInterface dialogInterface, int i) {
        try {
            added.done(SignKeys.add(this.f1665a, file, editText.getText().toString().trim(), editText2.getText().toString(), editText3.getText().toString()));
        } catch (Exception e) {
            new AlertDialog.Builder(this.f1665a).setTitle(L.t("Ключ не добавлен", "Key not added")).setMessage(String.valueOf(e.getMessage())).setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda15
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface2, int i2) {
                    Runnable.this.run();
                }
            }).show();
        }
    }

    void askSimulator(final File file) {
        if (file == null || building) {
            return;
        }
        new AlertDialog.Builder(this.f1665a).setTitle(L.t("Синхронизировать симулятор?", "Sync the simulator?")).setMessage(L.t("Синхронизация нужна после изменения config.lua, build.settings, _plugins_ или если это первый запуск", "Sync is needed after changing config.lua, build.settings, _plugins_ or on the first run")).setPositiveButton(L.t("Синхронизация", "Sync"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda10
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BuildUi.this.m1959lambda$11$comappsolarmBuildUi(file, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Запуск", "Run"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda11
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BuildUi.this.m1960lambda$12$comappsolarmBuildUi(file, dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$11$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1959lambda$11$comappsolarmBuildUi(File file, DialogInterface dialogInterface, int i) {
        syncSimulator(file);
    }

    /* renamed from: lambda$12$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1960lambda$12$comappsolarmBuildUi(File file, DialogInterface dialogInterface, int i) {
        runSimulator(file);
    }

    private void syncSimulator(final File file) {
        final AlertDialog show = new AlertDialog.Builder(this.f1665a).setMessage(L.t("Подготовка...", "Preparing...")).setCancelable(false).show();
        new Thread(new Runnable() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                BuildUi.this.m1961lambda$13$comappsolarmBuildUi(file, show);
            }
        }, "sim-prepare").start();
    }

    /* renamed from: lambda$13$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1961lambda$13$comappsolarmBuildUi(File file, final AlertDialog alertDialog) {
        final String valueOf;
        final File file2 = null;
        try {
            file2 = prepareSimulator(file);
            valueOf = null;
        } catch (Throwable th) {
            valueOf = String.valueOf(th);
        }
        this.f1665a.runOnUiThread(new Runnable() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                BuildUi.this.m1962lambda$14$comappsolarmBuildUi(alertDialog, valueOf, file2);
            }
        });
    }

    /* renamed from: lambda$14$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1962lambda$14$comappsolarmBuildUi(AlertDialog alertDialog, String str, File file) {
        alertDialog.dismiss();
        if (str != null) {
            new AlertDialog.Builder(this.f1665a).setTitle(L.t("Не удалось подготовить симулятор", "Could not prepare the simulator")).setMessage(str).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
        } else {
            start(file, "Solar-Mide Sim", SIM_PACKAGE, "1.0", (int) (System.currentTimeMillis() / 1000), false, "");
        }
    }

    private File prepareSimulator(File file) throws IOException {
        File file2 = new File(this.f1665a.getCacheDir(), "sim_project");
        MainActivity.delete(file2);
        if (!file2.mkdirs()) {
            throw new IOException(file2.getPath());
        }
        String[] strArr = {"config.lua", "build.settings"};
        boolean z = false;
        for (int i = 0; i < 2; i++) {
            String str = strArr[i];
            File file3 = new File(file, str);
            if (file3.isFile()) {
                copyTree(file3, new File(file2, str));
            } else {
                z = true;
            }
        }
        if (z) {
            File file4 = new File(this.f1665a.getCacheDir(), "sim_defaults");
            MainActivity.delete(file4);
            ProjectTemplates.create(file4, new ProjectTemplates.Opener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda13
                @Override // com.app.solarm.ProjectTemplates.Opener
                public final InputStream open(String str2) {
                    return BuildUi.this.m1963lambda$15$comappsolarmBuildUi(str2);
                }
            });
            for (int i2 = 0; i2 < 2; i2++) {
                String str2 = strArr[i2];
                if (!new File(file2, str2).isFile()) {
                    copyTree(new File(file4, str2), new File(file2, str2));
                }
            }
            MainActivity.delete(file4);
        }
        File file5 = new File(file, "_plugins_");
        if (file5.isDirectory()) {
            copyTree(file5, new File(file2, "_plugins_"));
        }
        copyAsset("sim/plugin", new File(file2, "_plugins_"));
        String[] strArr2 = {"main.lua", "rocket.png", "back.png", "icon.png"};
        for (int i3 = 0; i3 < 4; i3++) {
            String str3 = strArr2[i3];
            copyAsset("sim/" + str3, new File(file2, str3));
        }
        return file2;
    }

    /* renamed from: lambda$15$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ InputStream m1963lambda$15$comappsolarmBuildUi(String str) throws IOException {
        return this.f1665a.getAssets().open("project/" + str);
    }

    private void copyAsset(String str, File file) throws IOException {
        String[] list = this.f1665a.getAssets().list(str);
        if (list != null && list.length > 0) {
            if (!file.isDirectory() && !file.mkdirs()) {
                throw new IOException(file.getPath());
            }
            for (String str2 : list) {
                copyAsset(String.valueOf(str) + "/" + str2, new File(file, str2));
            }
            return;
        }
        Throwable th = null;
        try {
            InputStream open = this.f1665a.getAssets().open(str);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    fileOutputStream.write(Builder.readAll(open));
                    fileOutputStream.close();
                    if (open != null) {
                        open.close();
                    }
                } catch (Throwable th2) {
                    fileOutputStream.close();
                    throw th2;
                }
            } finally {
            }
        } finally {
        }
    }

    private static void copyTree(File file, File file2) throws IOException {
        if (file.isDirectory()) {
            if (!file2.isDirectory() && !file2.mkdirs()) {
                throw new IOException(file2.getPath());
            }
            File[] listFiles = file.listFiles();
            if (listFiles != null) {
                for (File file3 : listFiles) {
                    copyTree(file3, new File(file2, file3.getName()));
                }
                return;
            }
            return;
        }
        Throwable th = null;
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                try {
                    byte[] bArr = new byte[65536];
                    while (true) {
                        int read = fileInputStream.read(bArr);
                        if (read <= 0) {
                            fileInputStream.close();
                            return;
                        }
                        fileOutputStream.write(bArr, 0, read);
                    }
                } finally {
                    fileOutputStream.close();
                }
            } catch (Throwable th2) {
                if (0 == 0) {
                    th = th2;
                } else if (null != th2) {
                    th.addSuppressed(th2);
                }
                fileInputStream.close();
                throw th;
            }
        } catch (Throwable th3) {
            if (0 == 0) {
                throw th3;
            }
            if (null != th3) {
                th.addSuppressed(th3);
            }
            throw null;
        }
    }

    private void runSimulator(File file) {
        if (!new File(file, "main.lua").isFile()) {
            Toast.makeText(this.f1665a, L.t("В корне проекта нет main.lua", "No main.lua in the project root"), 1).show();
            return;
        }
        Intent launchIntentForPackage = this.f1665a.getPackageManager().getLaunchIntentForPackage(SIM_PACKAGE);
        if (launchIntentForPackage == null) {
            Toast.makeText(this.f1665a, L.t("Симулятор не установлен. Нажмите «Синхронизация».", "The simulator is not installed. Press Sync."), 1).show();
            return;
        }
        try {
            File file2 = new File(Environment.getExternalStorageDirectory(), "Solar-Mide/simulator.cfg");
            File parentFile = file2.getParentFile();
            if (!parentFile.isDirectory() && !parentFile.mkdirs()) {
                throw new IOException(parentFile.getPath());
            }
            try {
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file2), Util.UTF_8);
                try {
                    outputStreamWriter.write(String.valueOf(file.getAbsolutePath()) + "\n");
                    outputStreamWriter.close();
                    this.f1665a.startActivity(launchIntentForPackage);
                } catch (Throwable th) {
                    outputStreamWriter.close();
                    throw th;
                }
            } finally {
            }
        } catch (IOException e) {
            Toast.makeText(this.f1665a, String.valueOf(L.t("Не удалось записать настройки запуска: ", "Could not write the launch settings: ")) + e.getMessage(), 1).show();
        }
    }

    void askOptions(final File file) {
        if (file == null || building) {
            return;
        }
        LinearLayout linearLayout = new LinearLayout(this.f1665a);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(48, 16, 48, 0);
        final SharedPreferences sharedPreferences = this.f1665a.getSharedPreferences(file.getAbsolutePath().replace('/', '_'), 0);
        final EditText field = field(linearLayout, L.t("Название", "Name"), sharedPreferences.getString("name", file.getName()));
        final EditText field2 = field(linearLayout, L.t("Имя пакета", "Package name"), sharedPreferences.getString("pkg", "com.example.mygame"));
        final EditText field3 = field(linearLayout, L.t("Версия", "Version"), sharedPreferences.getString("ver", "1.0"));
        final EditText field4 = field(linearLayout, L.t("Номер сборки", "Build number"), sharedPreferences.getString("code", "1"));
        field4.setInputType(2);
        final CheckBox checkBox = new CheckBox(this.f1665a);
        checkBox.setText(L.t("Горизонтальный экран", "Landscape screen"));
        checkBox.setChecked(sharedPreferences.getBoolean("land", false));
        linearLayout.addView(checkBox);
        TextView textView = new TextView(this.f1665a);
        textView.setText(L.t("Ключ подписи", "Signing key"));
        textView.setPadding(0, 24, 0, 0);
        linearLayout.addView(textView);
        LinearLayout linearLayout2 = new LinearLayout(this.f1665a);
        linearLayout2.setOrientation(1);
        linearLayout.addView(linearLayout2);
        final String[] strArr = {sharedPreferences.getString("key", "")};
        fillKeys(linearLayout2, strArr);
        ScrollView scrollView = new ScrollView(this.f1665a);
        scrollView.addView(linearLayout);
        new AlertDialog.Builder(this.f1665a).setTitle(L.t("Параметры сборки", "Build options")).setView(scrollView).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(L.t("Собрать", "Build"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda22
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BuildUi.this.m1964lambda$16$comappsolarmBuildUi(field, field2, field3, field4, sharedPreferences, checkBox, strArr, file, dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$16$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1964lambda$16$comappsolarmBuildUi(EditText editText, EditText editText2, EditText editText3, EditText editText4, SharedPreferences sharedPreferences, CheckBox checkBox, String[] strArr, File file, DialogInterface dialogInterface, int i) {
        int i2;
        String trim = editText.getText().toString().trim();
        String trim2 = editText2.getText().toString().trim();
        String trim3 = editText3.getText().toString().trim();
        try {
            i2 = Integer.parseInt(editText4.getText().toString().trim());
        } catch (NumberFormatException unused) {
            i2 = 0;
        }
        if (trim.isEmpty() || trim3.isEmpty() || i2 < 1 || !trim2.matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+")) {
            Toast.makeText(this.f1665a, L.t("Проверьте поля. Пакет вида com.name.game, латиницей", "Check the fields. Package looks like com.name.game, Latin letters"), 1).show();
        } else {
            sharedPreferences.edit().putString("name", trim).putString("pkg", trim2).putString("ver", trim3).putString("code", String.valueOf(i2)).putBoolean("land", checkBox.isChecked()).putString("key", strArr[0]).apply();
            start(file, trim, trim2, trim3, i2, checkBox.isChecked(), strArr[0]);
        }
    }

    private File extract(String str) throws IOException {
        File file = new File(this.f1665a.getFilesDir(), str);
        Throwable th = null;
        try {
            InputStream open = this.f1665a.getAssets().open(str);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    byte[] bArr = new byte[65536];
                    while (true) {
                        int read = open.read(bArr);
                        if (read <= 0) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, read);
                    }
                    if (open != null) {
                        open.close();
                    }
                    return file;
                } finally {
                    fileOutputStream.close();
                }
            } finally {
            }
        } finally {
        }
    }

    private void start(File file, String str, String str2, String str3, int i, boolean z, final String str4) {
        final TextView textView = new TextView(this.f1665a);
        textView.setPadding(48, 16, 48, 16);
        textView.setTextIsSelectable(true);
        ScrollView scrollView = new ScrollView(this.f1665a);
        scrollView.addView(textView);
        AlertDialog show = new AlertDialog.Builder(this.f1665a).setTitle(L.t("Сборка", "Build")).setView(scrollView).setCancelable(false).setPositiveButton(L.t("Установить", "Install"), (DialogInterface.OnClickListener) null).setNegativeButton(L.t("Закрыть", "Close"), (DialogInterface.OnClickListener) null).show();
        final Button button = show.getButton(-1);
        final Button button2 = show.getButton(-2);
        button.setEnabled(false);
        button2.setEnabled(false);
        final Builder builder = new Builder();
        builder.project = file;
        builder.javaSources = true;
        builder.appName = str;
        builder.packageName = str2;
        builder.versionName = str3;
        builder.versionCode = i;
        builder.landscape = z;
        builder.work = new File(this.f1665a.getCacheDir(), "work");
        builder.output = new File(Environment.getExternalStorageDirectory(), "Solar2DBuilds/" + str.replaceAll("[\\\\/:*?\"<>|]", "_") + ".apk");
        builder.luac = new File(this.f1665a.getApplicationInfo().nativeLibraryDir, "libluac.so");
        builder.lua = new File(this.f1665a.getApplicationInfo().nativeLibraryDir, "libluarun.so");
        builder.log = new Builder.Log() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda7
            @Override // com.app.solarm.Builder.Log
            public final void line(String str5) {
                BuildUi.this.m1965lambda$17$comappsolarmBuildUi(textView, str5);
            }
        };
        builder.scaler = new Builder.IconScaler() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda8
            @Override // com.app.solarm.Builder.IconScaler
            public final byte[] scale(File file2, int i2) {
                return BuildUi.lambda$19(file2, i2);
            }
        };
        building = true;
        this.changed.run();
        this.f1665a.getWindow().addFlags(128);
        new Thread(null, new Runnable() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                BuildUi.this.m1967lambda$20$comappsolarmBuildUi(builder, str4, button2, button);
            }
        }, "build", 8388608L).start();
    }

    /* renamed from: lambda$17$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1965lambda$17$comappsolarmBuildUi(final TextView textView, final String str) {
        this.f1665a.runOnUiThread(new Runnable() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                TextView.this.append(String.valueOf(str) + "\n");
            }
        });
    }

    static /* synthetic */ byte[] lambda$19(File file, int i) throws IOException {
        Bitmap decodeFile = BitmapFactory.decodeFile(file.getAbsolutePath());
        if (decodeFile == null) {
            throw new IOException(L.t("icon.png не открывается как картинка", "icon.png cannot be opened as an image"));
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Bitmap.createScaledBitmap(decodeFile, i, i, true).compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    /* renamed from: lambda$20$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1967lambda$20$comappsolarmBuildUi(final Builder builder, String str, final Button button, final Button button2) {
        boolean z;
        try {
            builder.template = extract("template.zip");
            builder.reader = extract("read.lua");
            builder.androidJar = extract("android.jar");
            builder.coronaJar = extract("corona.jar");
            builder.key = extract("testkey.pk8");
            builder.cert = extract("testkey.x509.pem");
            if (!str.isEmpty()) {
                SignKeys.Loaded open = SignKeys.open(this.f1665a, str);
                builder.signKey = open.key;
                builder.signChain = open.chain;
                builder.log.line(String.valueOf(L.t("Подпись: ключ ", "Signing: key ")) + str);
            } else {
                builder.log.line(L.t("Подпись: тестовый ключ", "Signing: test key"));
            }
            builder.build();
            z = true;
        } catch (Throwable th) {
            th.printStackTrace();
            StringWriter stringWriter = new StringWriter();
            th.printStackTrace(new PrintWriter(stringWriter));
            builder.log.line(String.valueOf(L.t("\nОШИБКА: ", "\nERROR: ")) + th.getMessage() + L.t("\n\nПодробности:\n", "\n\nDetails:\n") + stringWriter);
            z = false;
        }
        final boolean z2 = z;
        this.f1665a.runOnUiThread(new Runnable() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                BuildUi.this.m1968lambda$21$comappsolarmBuildUi(button, button2, z2, builder);
            }
        });
    }

    /* renamed from: lambda$21$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1968lambda$21$comappsolarmBuildUi(Button button, Button button2, boolean z, final Builder builder) {
        building = false;
        this.f1665a.getWindow().clearFlags(128);
        button.setEnabled(true);
        button2.setEnabled(z);
        if (z) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.BuildUi$$ExternalSyntheticLambda12
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    BuildUi.this.m1969lambda$22$comappsolarmBuildUi(builder, view);
                }
            });
        }
        this.changed.run();
    }

    /* renamed from: lambda$22$com-app-solarm-BuildUi, reason: not valid java name */
    /* synthetic */ void m1969lambda$22$comappsolarmBuildUi(Builder builder, View view) {
        install(builder.output);
    }

    private void install(File file) {
        ApkProvider.apk = file;
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.setDataAndType(Uri.parse("content://com.app.solarm.apk/game.apk"), "application/vnd.android.package-archive");
        intent.addFlags(1);
        try {
            this.f1665a.startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(this.f1665a, L.t("Откройте APK из папки Solar2DBuilds", "Open the APK from the Solar2DBuilds folder"), 1).show();
        }
    }
}
