package com.app.solarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.eclipse.jdt.internal.core.ClasspathEntry;

/* loaded from: classes.dex */
public class SettingsActivity extends Activity {
    private static final String[][] KNOWN = {new String[]{"INTERNET", "Интернет", "Internet"}, new String[]{"ACCESS_NETWORK_STATE", "Состояние сети", "Network state"}, new String[]{"ACCESS_WIFI_STATE", "Состояние Wi-Fi", "Wi-Fi state"}, new String[]{"CAMERA", "Камера", "Camera"}, new String[]{"RECORD_AUDIO", "Микрофон", "Microphone"}, new String[]{"VIBRATE", "Вибрация", "Vibration"}, new String[]{"WAKE_LOCK", "Не давать устройству засыпать", "Keep the device awake"}, new String[]{"ACCESS_FINE_LOCATION", "Точное местоположение", "Precise location"}, new String[]{"ACCESS_COARSE_LOCATION", "Примерное местоположение", "Approximate location"}, new String[]{"READ_EXTERNAL_STORAGE", "Чтение файлов (до Android 13)", "Read files (before Android 13)"}, new String[]{"WRITE_EXTERNAL_STORAGE", "Запись файлов (до Android 10)", "Write files (before Android 10)"}, new String[]{"MANAGE_EXTERNAL_STORAGE", "Доступ ко всем файлам", "All files access"}, new String[]{"READ_MEDIA_IMAGES", "Чтение картинок", "Read images"}, new String[]{"READ_MEDIA_VIDEO", "Чтение видео", "Read video"}, new String[]{"READ_MEDIA_AUDIO", "Чтение аудио", "Read audio"}, new String[]{"POST_NOTIFICATIONS", "Уведомления", "Notifications"}, new String[]{"RECEIVE_BOOT_COMPLETED", "Запуск после перезагрузки", "Start after reboot"}, new String[]{"FOREGROUND_SERVICE", "Фоновая служба", "Foreground service"}, new String[]{"BLUETOOTH_CONNECT", "Bluetooth-устройства", "Bluetooth devices"}, new String[]{"BLUETOOTH_SCAN", "Поиск по Bluetooth", "Bluetooth scanning"}, new String[]{"NFC", "NFC", "NFC"}, new String[]{"READ_CONTACTS", "Чтение контактов", "Read contacts"}, new String[]{"REQUEST_INSTALL_PACKAGES", "Установка APK", "Install APK"}};
    private static final String PREFIX = "android.permission.";
    private File file;
    private String loaded;
    private String original;
    private LinearLayout permissionList;
    private LinearLayout pluginList;
    private Settings settings;
    private Spinner start;
    private final CheckBox[] sides = new CheckBox[4];
    private final Map<String, String> plugins = new TreeMap();
    private final Set<String> permissions = new LinkedHashSet();
    private final Set<String> excludeAll = new LinkedHashSet();
    private final Set<String> excludeAndroid = new LinkedHashSet();

    private static String[] sideNames() {
        return new String[]{L.t("Портрет", "Portrait"), L.t("Портрет вверх ногами", "Portrait upside down"), L.t("Альбомная (вправо)", "Landscape (right)"), L.t("Альбомная (влево)", "Landscape (left)")};
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        L.en = Ui.english(this);
        this.file = new File(getIntent().getStringExtra(ClasspathEntry.TAG_PATH));
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        String str = this.original;
        if (str == null || !str.equals(content())) {
            load();
        }
    }

    private String content() {
        try {
            return new String(Builder.readAll(new FileInputStream(this.file)), StandardCharsets.UTF_8);
        } catch (IOException unused) {
            return "";
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:45:0x028a  */
    /* JADX WARN: Removed duplicated region for block: B:49:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void load() {
        /*
            Method dump skipped, instructions count: 723
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.SettingsActivity.load():void");
    }

    /* renamed from: lambda$0$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2043lambda$0$comappsolarmSettingsActivity(View view) {
        onBackPressed();
    }

    /* renamed from: lambda$1$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2044lambda$1$comappsolarmSettingsActivity(View view) {
        save();
    }

    /* renamed from: lambda$2$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2053lambda$2$comappsolarmSettingsActivity(View view) {
        addPlugin();
    }

    /* renamed from: lambda$3$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2054lambda$3$comappsolarmSettingsActivity(View view) {
        addPermission();
    }

    private TextView label(String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        return textView;
    }

    private void section(LinearLayout linearLayout, String str) {
        TextView label = label(str, 17, -18432);
        label.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 4));
        linearLayout.addView(label);
        linearLayout.addView(Ui.line(this));
    }

    private void excluded(LinearLayout linearLayout, String str, final Set<String> set, List<String> list) {
        View label = label(str, 13, -4473925);
        label.setPadding(0, Ui.dp(this, 8), 0, 0);
        linearLayout.addView(label);
        set.clear();
        set.addAll(list);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout.addView(linearLayout2);
        showRules(linearLayout2, set);
        Button button = new Button(this);
        button.setText(L.t("Добавить исключение", "Add exclusion"));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.this.m2055lambda$4$comappsolarmSettingsActivity(linearLayout2, set, view);
            }
        });
        linearLayout.addView(button);
    }

    /* renamed from: lambda$4$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2055lambda$4$comappsolarmSettingsActivity(LinearLayout linearLayout, Set set, View view) {
        addRule(linearLayout, set);
    }

    /* JADX WARN: Removed duplicated region for block: B:17:0x0099  */
    /* JADX WARN: Removed duplicated region for block: B:20:0x00a4  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void showRules(final android.widget.LinearLayout r11, final java.util.Set<java.lang.String> r12) {
        /*
            Method dump skipped, instructions count: 264
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.SettingsActivity.showRules(android.widget.LinearLayout, java.util.Set):void");
    }

    /* renamed from: lambda$5$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2056lambda$5$comappsolarmSettingsActivity(Set set, String str, LinearLayout linearLayout, View view) {
        set.remove(str);
        showRules(linearLayout, set);
    }

    private void addRule(final LinearLayout linearLayout, final Set<String> set) {
        new AlertDialog.Builder(this).setTitle(L.t("Что не класть в игру", "What to keep out")).setItems(new String[]{L.t("Файлы проекта", "Project files"), L.t("Папки проекта", "Project folders"), L.t("Маска (например *.psd)", "Mask (e.g. *.psd)")}, new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2057lambda$6$comappsolarmSettingsActivity(linearLayout, set, dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$6$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2057lambda$6$comappsolarmSettingsActivity(LinearLayout linearLayout, Set set, DialogInterface dialogInterface, int i) {
        if (i == 2) {
            customRule(linearLayout, set);
        } else {
            pickRules(linearLayout, set, i == 1);
        }
    }

    private void pickRules(final LinearLayout linearLayout, final Set<String> set, boolean z) {
        String str;
        String str2;
        String str3;
        String str4;
        ArrayList arrayList = new ArrayList();
        find(this.file.getParentFile(), "", z, arrayList);
        ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList3 = new ArrayList();
        for (String str5 : arrayList) {
            String str6 = z ? String.valueOf(str5) + "/**" : str5;
            if (!set.contains(str6)) {
                arrayList2.add(str5);
                arrayList3.add(str6);
            }
        }
        if (arrayList3.isEmpty()) {
            if (z) {
                str3 = "Подходящих папок нет";
                str4 = "No suitable folders";
            } else {
                str3 = "Подходящих файлов нет";
                str4 = "No suitable files";
            }
            Toast.makeText(this, L.t(str3, str4), 0).show();
            return;
        }
        final boolean[] zArr = new boolean[arrayList3.size()];
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (z) {
            str = "Папки";
            str2 = "Folders";
        } else {
            str = "Файлы";
            str2 = "Files";
        }
        builder.setTitle(L.t(str, str2)).setMultiChoiceItems((CharSequence[]) arrayList2.toArray(new String[0]), zArr, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda9
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public final void onClick(DialogInterface dialogInterface, int i, boolean z2) {
                SettingsActivity.lambda$7(zArr, dialogInterface, i, z2);
            }
        }).setPositiveButton(L.t("Добавить", "Add"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda10
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2058lambda$8$comappsolarmSettingsActivity(zArr, set, arrayList3, linearLayout, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    static /* synthetic */ void lambda$7(boolean[] zArr, DialogInterface dialogInterface, int i, boolean z) {
        zArr[i] = z;
    }

    /* renamed from: lambda$8$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2058lambda$8$comappsolarmSettingsActivity(boolean[] zArr, Set set, List list, LinearLayout linearLayout, DialogInterface dialogInterface, int i) {
        for (int i2 = 0; i2 < zArr.length; i2++) {
            if (zArr[i2]) {
                set.add((String) list.get(i2));
            }
        }
        showRules(linearLayout, set);
    }

    private void find(File file, String str, boolean z, List<String> list) {
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            return;
        }
        Arrays.sort(listFiles);
        for (File file2 : listFiles) {
            String name = file2.getName();
            if (!name.startsWith(".") && !name.startsWith("__") && (!str.isEmpty() || (!name.equals("_plugins_") && !name.equals("main.lua") && !name.equals("build.settings")))) {
                if (file2.isDirectory()) {
                    if (z) {
                        list.add(String.valueOf(str) + name);
                    }
                    find(file2, String.valueOf(str) + name + "/", z, list);
                } else if (!z) {
                    list.add(String.valueOf(str) + name);
                }
            }
        }
    }

    private void customRule(final LinearLayout linearLayout, final Set<String> set) {
        final EditText editText = new EditText(this);
        editText.setHint("*.psd");
        editText.setSingleLine(true);
        editText.setInputType(524289);
        new AlertDialog.Builder(this).setTitle(L.t("Маска", "Mask")).setMessage(L.t("* — любые символы, ** — любые папки", "* means any characters, ** means any folders")).setView(editText).setPositiveButton(L.t("Добавить", "Add"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda11
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2059lambda$9$comappsolarmSettingsActivity(editText, set, linearLayout, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$9$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2059lambda$9$comappsolarmSettingsActivity(EditText editText, Set set, LinearLayout linearLayout, DialogInterface dialogInterface, int i) {
        String trim = editText.getText().toString().trim();
        if (!trim.isEmpty()) {
            set.add(trim);
        }
        showRules(linearLayout, set);
    }

    private void showPlugins() {
        String str;
        String str2;
        this.pluginList.removeAllViews();
        for (final Map.Entry<String, String> entry : this.plugins.entrySet()) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setGravity(16);
            linearLayout.setMinimumHeight(Ui.dp(this, 48));
            linearLayout.addView(Ui.icon(this, R.drawable.ic_piece, 34, null));
            final File file = new File(new File(this.file.getParentFile(), "_plugins_"), entry.getKey());
            StringBuilder sb = new StringBuilder(String.valueOf(entry.getValue().isEmpty() ? L.t("свой", "own") : entry.getValue()));
            if (file.isDirectory()) {
                str = " · есть в проекте";
                str2 = " · in the project";
            } else {
                str = " · скачается при сборке";
                str2 = " · downloads on build";
            }
            sb.append(L.t(str, str2));
            TextView label = label(String.valueOf(entry.getKey()) + "\n" + sb.toString(), 14, -1);
            label.setPadding(Ui.dp(this, 8), Ui.dp(this, 4), 0, Ui.dp(this, 4));
            linearLayout.addView(label, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView label2 = label("✕", 20, -30080);
            label2.setGravity(17);
            label2.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda12
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SettingsActivity.this.m2045lambda$10$comappsolarmSettingsActivity(entry, file, view);
                }
            });
            linearLayout.addView(label2, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
            this.pluginList.addView(linearLayout);
        }
        if (this.plugins.isEmpty()) {
            this.pluginList.addView(label(L.t("Плагинов нет", "No plugins"), 14, -4473925));
        }
    }

    /* renamed from: lambda$10$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2045lambda$10$comappsolarmSettingsActivity(Map.Entry entry, File file, View view) {
        removePlugin((String) entry.getKey(), file);
    }

    private void removePlugin(final String str, File file) {
        String str2;
        if (file.isDirectory()) {
            str2 = String.valueOf(L.t("\n\nПапка ", "\n\nThe folder ")) + "_plugins_/" + str + L.t(" останется, и плагин всё равно попадёт в сборку. ", " stays, so the plugin will still be in the build. ") + L.t("Чтобы убрать совсем, удалите эту папку в проводнике.", "To remove it completely, delete that folder in the explorer.");
        } else {
            str2 = "";
        }
        new AlertDialog.Builder(this).setTitle(L.t("Убрать плагин?", "Remove plugin?")).setMessage(String.valueOf(str) + str2).setPositiveButton(L.t("Убрать", "Remove"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda16
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2046lambda$11$comappsolarmSettingsActivity(str, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$11$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2046lambda$11$comappsolarmSettingsActivity(String str, DialogInterface dialogInterface, int i) {
        this.plugins.remove(str);
        showPlugins();
    }

    private void addPlugin() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(48, 16, 48, 0);
        final EditText editText = new EditText(this);
        editText.setHint(L.t("Имя, например plugin.notifications.v2", "Name, e.g. plugin.notifications.v2"));
        editText.setSingleLine(true);
        linearLayout.addView(editText);
        final EditText editText2 = new EditText(this);
        editText2.setHint("publisherId");
        editText2.setText("com.coronalabs");
        editText2.setSingleLine(true);
        linearLayout.addView(editText2);
        new AlertDialog.Builder(this).setTitle(L.t("Новый плагин", "New plugin")).setView(linearLayout).setPositiveButton(L.t("Добавить", "Add"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2047lambda$12$comappsolarmSettingsActivity(editText, editText2, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$12$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2047lambda$12$comappsolarmSettingsActivity(EditText editText, EditText editText2, DialogInterface dialogInterface, int i) {
        String trim = editText.getText().toString().trim();
        String trim2 = editText2.getText().toString().trim();
        if (!trim.matches("[A-Za-z0-9_\\-][A-Za-z0-9_.\\-]*") || !trim2.matches("[A-Za-z0-9_.\\-]*")) {
            Toast.makeText(this, L.t("Только латиница, цифры, точки и _", "Only Latin letters, digits, dots and _"), 1).show();
        } else {
            this.plugins.a(trim, trim2);
            showPlugins();
        }
    }

    private static String title(String str) {
        for (String[] strArr : KNOWN) {
            if ((PREFIX + strArr[0]).equals(str)) {
                return L.t(strArr[1], strArr[2]);
            }
        }
        return L.t("Другое разрешение", "Other permission");
    }

    private void showPermissions() {
        this.permissionList.removeAllViews();
        for (final String str : this.permissions) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setGravity(16);
            linearLayout.setMinimumHeight(Ui.dp(this, 48));
            linearLayout.addView(Ui.icon(this, R.drawable.ic_robot, 34, null));
            StringBuilder sb = new StringBuilder(String.valueOf(title(str)));
            sb.append("\n");
            sb.append(str.startsWith(PREFIX) ? str.substring(19) : str);
            TextView label = label(sb.toString(), 14, -1);
            label.setPadding(Ui.dp(this, 8), Ui.dp(this, 4), 0, Ui.dp(this, 4));
            linearLayout.addView(label, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView label2 = label("✕", 20, -30080);
            label2.setGravity(17);
            label2.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda18
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SettingsActivity.this.m2048lambda$13$comappsolarmSettingsActivity(str, view);
                }
            });
            linearLayout.addView(label2, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
            this.permissionList.addView(linearLayout);
        }
        if (this.permissions.isEmpty()) {
            this.permissionList.addView(label(L.t("Дополнительных разрешений нет", "No extra permissions"), 14, -4473925));
        }
    }

    /* renamed from: lambda$13$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2048lambda$13$comappsolarmSettingsActivity(String str, View view) {
        this.permissions.remove(str);
        showPermissions();
    }

    private void addPermission() {
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (String[] strArr : KNOWN) {
            if (!this.permissions.contains(PREFIX + strArr[0])) {
                arrayList.add(PREFIX + strArr[0]);
                arrayList2.add(String.valueOf(L.t(strArr[1], strArr[2])) + "\n" + strArr[0]);
            }
        }
        final boolean[] zArr = new boolean[arrayList.size()];
        new AlertDialog.Builder(this).setTitle(L.t("Разрешения", "Permissions")).setMultiChoiceItems((CharSequence[]) arrayList2.toArray(new String[0]), zArr, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda13
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public final void onClick(DialogInterface dialogInterface, int i, boolean z) {
                SettingsActivity.lambda$14(zArr, dialogInterface, i, z);
            }
        }).setPositiveButton(L.t("Добавить", "Add"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda14
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2049lambda$15$comappsolarmSettingsActivity(zArr, arrayList, dialogInterface, i);
            }
        }).setNeutralButton(L.t("Своё…", "Custom…"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda15
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2050lambda$16$comappsolarmSettingsActivity(dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    static /* synthetic */ void lambda$14(boolean[] zArr, DialogInterface dialogInterface, int i, boolean z) {
        zArr[i] = z;
    }

    /* renamed from: lambda$15$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2049lambda$15$comappsolarmSettingsActivity(boolean[] zArr, List list, DialogInterface dialogInterface, int i) {
        for (int i2 = 0; i2 < zArr.length; i2++) {
            if (zArr[i2]) {
                this.permissions.add((String) list.get(i2));
            }
        }
        showPermissions();
    }

    /* renamed from: lambda$16$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2050lambda$16$comappsolarmSettingsActivity(DialogInterface dialogInterface, int i) {
        customPermission();
    }

    private void customPermission() {
        final EditText editText = new EditText(this);
        editText.setHint(L.t("android.permission.ИМЯ", "android.permission.NAME"));
        editText.setSingleLine(true);
        editText.setInputType(524289);
        new AlertDialog.Builder(this).setTitle(L.t("Своё разрешение", "Custom permission")).setView(editText).setPositiveButton(L.t("Добавить", "Add"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda17
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsActivity.this.m2051lambda$17$comappsolarmSettingsActivity(editText, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$17$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2051lambda$17$comappsolarmSettingsActivity(EditText editText, DialogInterface dialogInterface, int i) {
        String trim = editText.getText().toString().trim();
        if (!trim.matches("[A-Za-z0-9_.]+")) {
            Toast.makeText(this, L.t("Только латиница, цифры, точки и _", "Only Latin letters, digits, dots and _"), 1).show();
            return;
        }
        Set<String> set = this.permissions;
        if (trim.indexOf(46) < 0) {
            trim = PREFIX + trim;
        }
        set.add(trim);
        showPermissions();
    }

    private String state() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.start.getSelectedItemPosition());
        for (CheckBox checkBox : this.sides) {
            sb.append(checkBox.isChecked());
        }
        sb.append(this.plugins);
        sb.append(this.permissions);
        sb.append(this.excludeAll);
        sb.append(this.excludeAndroid);
        return sb.toString();
    }

    private void save() {
        if (this.settings.unsupported) {
            Toast.makeText(this, String.valueOf(L.t("В файле есть функции или свой код, форма их потеряла бы. ", "The file has functions or custom code that the form would lose. ")) + L.t("Меняйте его как текст: нажмите на файл в проводнике", "Edit it as text: tap the file in the explorer"), 1).show();
            return;
        }
        write();
    }

    private void apply() {
        Map<Object, Object> map = this.settings.root;
        Map<Object, Object> table = this.settings.table(map, MediaStore.MediaColumns.ORIENTATION, true);
        table.a("default", Settings.SIDES[this.start.getSelectedItemPosition()]);
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < 4; i++) {
            if (this.sides[i].isChecked()) {
                arrayList.add(Settings.SIDES[i]);
            }
        }
        Settings.putList(table, "supported", arrayList);
        Map<Object, Object> table2 = this.settings.table(map, "plugins", false);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Map.Entry<String, String> entry : this.plugins.entrySet()) {
            Map<Object, Object> table3 = this.settings.table(table2, entry.getKey(), true);
            if (!entry.getValue().isEmpty()) {
                table3.a("publisherId", entry.getValue());
            }
            linkedHashMap.a(entry.getKey(), table3);
        }
        if (linkedHashMap.isEmpty()) {
            map.remove("plugins");
        } else {
            map.a("plugins", linkedHashMap);
        }
        group("android", "usesPermissions", new ArrayList(this.permissions));
        group("excludeFiles", "all", new ArrayList(this.excludeAll));
        group("excludeFiles", "android", new ArrayList(this.excludeAndroid));
    }

    private void group(String str, String str2, List<String> list) {
        Settings settings = this.settings;
        Map<Object, Object> table = settings.table(settings.root, str, !list.isEmpty());
        Settings.putList(table, str2, list);
        if (table.isEmpty()) {
            this.settings.root.remove(str);
        }
    }

    private void write() {
        apply();
        try {
            String lua = this.settings.toLua();
            put(this.file, lua);
            this.original = lua;
            this.loaded = state();
            Toast.makeText(this, L.t("Сохранено", "Saved"), 0).show();
        } catch (IOException e) {
            Toast.makeText(this, String.valueOf(L.t("Не сохранено: ", "Not saved: ")) + e.getMessage(), 1).show();
        }
    }

    private static void put(File file, String str) throws IOException {
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            try {
                outputStreamWriter.write(str);
            } finally {
                outputStreamWriter.close();
            }
        } finally {
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        String str = this.loaded;
        if (str == null || str.equals(state())) {
            finish();
        } else {
            new AlertDialog.Builder(this).setTitle(L.t("Выйти без сохранения?", "Leave without saving?")).setPositiveButton(L.t("Выйти", "Leave"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.SettingsActivity$$ExternalSyntheticLambda7
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    SettingsActivity.this.m2052lambda$18$comappsolarmSettingsActivity(dialogInterface, i);
                }
            }).setNegativeButton(L.t("Остаться", "Stay"), (DialogInterface.OnClickListener) null).show();
        }
    }

    /* renamed from: lambda$18$com-app-solarm-SettingsActivity, reason: not valid java name */
    /* synthetic */ void m2052lambda$18$comappsolarmSettingsActivity(DialogInterface dialogInterface, int i) {
        finish();
    }
}
