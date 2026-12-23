package com.app.solarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.app.solarm.MainActivity;
import com.app.solarm.NewProject;
import com.app.solarm.ZipExtract;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import org.eclipse.jdt.internal.compiler.util.SuffixConstants;
import org.eclipse.jdt.internal.compiler.util.Util;
import org.eclipse.jdt.internal.core.ClasspathEntry;
import org.eclipse.jdt.internal.core.ExternalJavaProject;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final String DOCS = "plugin.info";
    private static final int PICK = 2;
    private ArrayAdapter<String> adapter;
    private ImageView buildButton;
    private File copyTarget;
    private File folder;
    private File highlighted;
    private ListView list;
    private TextView pathView;
    private Button permission;
    private ImageView pluginButton;
    private File project;
    private boolean showStandard;
    private ImageView simButton;
    private final List<File> entries = new ArrayList();
    private final Runnable unflash = new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda20
        @Override // java.lang.Runnable
        public final void run() {
            MainActivity.this.m1990lambda$0$comappsolarmMainActivity();
        }
    };
    private boolean showOwn = true;

    /* JADX INFO: Access modifiers changed from: private */
    interface Named {
        void accept(String str);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        L.en = Ui.english(this);
        this.folder = Environment.getExternalStorageDirectory();
        int i = 0;
        String string = getPreferences(0).getString("folder", null);
        if (string != null && new File(string).isDirectory()) {
            this.folder = new File(string);
        }
        String string2 = getPreferences(0).getString("project", null);
        if (string2 != null) {
            this.project = new File(string2);
        }
        if (bundle != null && bundle.getString("copy") != null) {
            this.copyTarget = new File(bundle.getString("copy"));
        }
        LinearLayout screen = Ui.screen(this);
        addMenu((LinearLayout) screen.getChildAt(0));
        Button button = new Button(this);
        this.permission = button;
        button.setText(L.t("Разрешить доступ ко всем файлам", "Allow access to all files"));
        this.permission.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda46
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m1991lambda$1$comappsolarmMainActivity(view);
            }
        });
        screen.addView(this.permission);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        linearLayout.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 8), Ui.dp(this, 2));
        linearLayout.addView(Ui.icon(this, R.drawable.ic_arrow, 40, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda47
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m2001lambda$2$comappsolarmMainActivity(view);
            }
        }));
        TextView textView = new TextView(this);
        this.pathView = textView;
        textView.setTextColor(-1);
        this.pathView.setTextSize(14.0f);
        this.pathView.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 8), 0);
        linearLayout.addView(this.pathView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(Ui.icon(this, R.drawable.ic_draw, 36, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda48
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m2012lambda$3$comappsolarmMainActivity(view);
            }
        }));
        screen.addView(linearLayout);
        ListView listView = new ListView(this);
        this.list = listView;
        listView.setDivider(new ColorDrawable(-11908534));
        this.list.setDividerHeight(Math.max(1, Ui.dp(this, 1)));
        this.adapter = new ArrayAdapter<String>(this, i, new ArrayList()) { // from class: com.app.solarm.MainActivity.1
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i2, View view, ViewGroup viewGroup) {
                MainActivity mainActivity = MainActivity.this;
                return mainActivity.row((File) mainActivity.entries.get(i2), view);
            }
        };
        this.list.setDrawSelectorOnTop(true);
        this.list.setAdapter((ListAdapter) this.adapter);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda49
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i2, long j) {
                MainActivity.this.m2022lambda$4$comappsolarmMainActivity(adapterView, view, i2, j);
            }
        });
        this.list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda50
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public final boolean onItemLongClick(AdapterView adapterView, View view, int i2, long j) {
                return MainActivity.this.m2032lambda$5$comappsolarmMainActivity(adapterView, view, i2, j);
            }
        });
        screen.addView(this.list, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 8));
        ImageView icon = Ui.icon(this, R.drawable.ic_robot, 50, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda51
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m2039lambda$6$comappsolarmMainActivity(view);
            }
        });
        this.buildButton = icon;
        linearLayout2.addView(icon);
        ImageView icon2 = Ui.icon(this, R.drawable.ic_rocket, 50, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda52
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m2041lambda$8$comappsolarmMainActivity(view);
            }
        });
        this.simButton = icon2;
        linearLayout2.addView(icon2);
        linearLayout2.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        ImageView icon3 = Ui.icon(this, R.drawable.ic_add_piece, 46, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda53
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m1992lambda$10$comappsolarmMainActivity(view);
            }
        });
        this.pluginButton = icon3;
        linearLayout2.addView(icon3);
        linearLayout2.addView(Ui.icon(this, R.drawable.ic_add_folder, 46, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda54
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m1993lambda$11$comappsolarmMainActivity(view);
            }
        }));
        linearLayout2.addView(Ui.icon(this, R.drawable.ic_add_paper, 46, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda55
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m1994lambda$12$comappsolarmMainActivity(view);
            }
        }));
        screen.addView(linearLayout2);
        setContentView(screen);
    }

    /* renamed from: lambda$1$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1991lambda$1$comappsolarmMainActivity(View view) {
        requestAccess();
    }

    /* renamed from: lambda$2$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2001lambda$2$comappsolarmMainActivity(View view) {
        m1997lambda$15$comappsolarmMainActivity(this.folder.getParentFile());
    }

    /* renamed from: lambda$3$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2012lambda$3$comappsolarmMainActivity(View view) {
        askPath();
    }

    /* renamed from: lambda$4$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2022lambda$4$comappsolarmMainActivity(AdapterView adapterView, View view, int i, long j) {
        File file = this.entries.get(i);
        if (file.isDirectory()) {
            m1997lambda$15$comappsolarmMainActivity(file);
        } else {
            edit(file);
        }
    }

    /* renamed from: lambda$5$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ boolean m2032lambda$5$comappsolarmMainActivity(AdapterView adapterView, View view, int i, long j) {
        menu(this.entries.get(i));
        return true;
    }

    /* renamed from: lambda$6$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2039lambda$6$comappsolarmMainActivity(View view) {
        new BuildUi(this, new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2040lambda$7$comappsolarmMainActivity();
            }
        }).askOptions(this.project);
    }

    /* renamed from: lambda$7$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2040lambda$7$comappsolarmMainActivity() {
        m1997lambda$15$comappsolarmMainActivity(this.folder);
    }

    /* renamed from: lambda$8$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2041lambda$8$comappsolarmMainActivity(View view) {
        new BuildUi(this, new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda28
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2042lambda$9$comappsolarmMainActivity();
            }
        }).askSimulator(this.project);
    }

    /* renamed from: lambda$9$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2042lambda$9$comappsolarmMainActivity() {
        m1997lambda$15$comappsolarmMainActivity(this.folder);
    }

    /* renamed from: lambda$10$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1992lambda$10$comappsolarmMainActivity(View view) {
        askPlugin();
    }

    /* renamed from: lambda$11$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1993lambda$11$comappsolarmMainActivity(View view) {
        askCreate(true);
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        File file = this.copyTarget;
        if (file != null) {
            bundle.putString("copy", file.getAbsolutePath());
        }
    }

    private void addMenu(LinearLayout linearLayout) {
        linearLayout.getChildAt(1).setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this);
        textView.setText("⋮");
        textView.setTextColor(-1);
        textView.setTextSize(24.0f);
        textView.setGravity(17);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda29
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m1995lambda$13$comappsolarmMainActivity(view);
            }
        });
        linearLayout.addView(textView, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 46)));
    }

    /* renamed from: lambda$13$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1995lambda$13$comappsolarmMainActivity(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenu().add(0, 3, 0, L.t("Создать проект", "Create project"));
        popupMenu.getMenu().add(0, 1, 1, L.t("Выбор языка", "Language"));
        popupMenu.getMenu().add(0, 2, 2, L.t("Справка...", "Help..."));
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda43
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return MainActivity.this.m1996lambda$14$comappsolarmMainActivity(menuItem);
            }
        });
        popupMenu.show();
    }

    /* renamed from: lambda$14$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ boolean m1996lambda$14$comappsolarmMainActivity(MenuItem menuItem) {
        if (menuItem.getItemId() == 3) {
            NewProject.show(this, this.folder, new NewProject.Done() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda33
                @Override // com.app.solarm.NewProject.Done
                public final void created(File file) {
                    MainActivity.this.m1997lambda$15$comappsolarmMainActivity(file);
                }
            });
        } else if (menuItem.getItemId() == 1) {
            chooseLanguage();
        } else {
            showHelp();
        }
        return true;
    }

    private void showHelp() {
        String str;
        try {
            str = ExternalJavaProject.EXTERNAL_PROJECT_NAME + getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException unused) {
            str = "";
        }
        TextView textView = (TextView) new AlertDialog.Builder(this).setTitle("Solar-Mide" + str).setMessage(L.t("Solar-Mide: мобильная среда разработки Solar2D. Собирает проекты в APK прямо на телефоне.\n\nСБОРКА\nОткройте папку, где лежит main.lua, и нажмите кнопку сборки. Готовый APK появится в папке Solar2DBuilds. Значок игры берётся из icon.png в корне проекта.\n\nНАСТРОЙКИ\nЗначок книги рядом с build.settings: ориентация, плагины, разрешения и исключаемые файлы.\n\nПЛАГИНЫ\nСкачиваются в папку _plugins_ при первой сборке, дальше интернет не нужен. Внутри этой папки можно создать свой плагин на Java.\n\nРЕДАКТОР\nПодсветка и подсказки для Lua и Java, поиск по файлу кнопкой с лупой.\n\nАВТОРЫ\nПроект основан на SolarM builder:\ngithub.com/solarmoff-afk/SolarM-builder-plugin\nИконки: Muhamad Ulum", "Solar-Mide: a mobile IDE for Solar2D. Builds projects into APKs right on your phone.\n\nBUILDING\nOpen the folder that contains main.lua and press the build button. The APK appears in the Solar2DBuilds folder. The game icon is taken from icon.png in the project root.\n\nSETTINGS\nThe book icon next to build.settings: orientation, plugins, permissions and excluded files.\n\nPLUGINS\nThey are downloaded into _plugins_ on the first build, after that no internet is needed. Inside that folder you can create your own Java plugin.\n\nEDITOR\nHighlighting and suggestions for Lua and Java, search with the magnifier button.\n\nCREDITS\nBased on SolarM builder:\ngithub.com/solarmoff-afk/SolarM-builder-plugin\nIcons: Muhamad Ulum")).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show().findViewById(android.R.id.message);
        if (textView != null) {
            textView.setTextIsSelectable(true);
        }
    }

    private void chooseLanguage() {
        boolean z = L.en;
        new AlertDialog.Builder(this).setTitle(L.t("Выбор языка", "Language")).setSingleChoiceItems(new String[]{"Русский", "English"}, z ? 1 : 0, new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda26
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m1998lambda$16$comappsolarmMainActivity(dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$16$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1998lambda$16$comappsolarmMainActivity(DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        if (L.en == (i == 1)) {
            return;
        }
        getSharedPreferences("app", 0).edit().putBoolean("en", i == 1).apply();
        recreate();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.permission.setVisibility(hasAccess() ? 8 : 0);
        m1997lambda$15$comappsolarmMainActivity(this.folder);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.folder.equals(Environment.getExternalStorageDirectory()) || this.folder.getParentFile() == null) {
            super.onBackPressed();
        } else {
            m1997lambda$15$comappsolarmMainActivity(this.folder.getParentFile());
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        onResume();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View row(File file, View view) {
        LinearLayout linearLayout = (LinearLayout) view;
        int i = R.drawable.ic_paper;
        if (linearLayout == null) {
            linearLayout = new LinearLayout(this);
            linearLayout.setGravity(16);
            linearLayout.setMinimumHeight(Ui.dp(this, 48));
            linearLayout.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0);
            linearLayout.addView(Ui.icon(this, R.drawable.ic_paper, 34, null));
            TextView textView = new TextView(this);
            textView.setTextColor(-1);
            textView.setTextSize(16.0f);
            textView.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), 0, Ui.dp(this, 8));
            linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            ImageView icon = Ui.icon(this, R.drawable.ic_read, 34, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda8
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    MainActivity.this.m1999lambda$17$comappsolarmMainActivity(view2);
                }
            });
            icon.setFocusable(false);
            linearLayout.addView(icon);
            ImageView icon2 = Ui.icon(this, R.drawable.ic_badge, 34, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda9
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    MainActivity.this.m2000lambda$18$comappsolarmMainActivity(view2);
                }
            });
            icon2.setFocusable(false);
            linearLayout.addView(icon2);
        }
        String name = file.getName();
        String lowerCase = name.toLowerCase(Locale.ROOT);
        if (file.isDirectory()) {
            i = name.equals("_plugins_") ? R.drawable.ic_piece : R.drawable.ic_folder;
        } else if (lowerCase.endsWith(".lua")) {
            i = R.drawable.ic_game;
        } else if (lowerCase.matches(".*\\.(png|jpg|jpeg|gif|webp|bmp)")) {
            i = R.drawable.ic_photos;
        } else if (lowerCase.endsWith(SuffixConstants.SUFFIX_STRING_java)) {
            i = R.drawable.ic_file;
        }
        ((ImageView) linearLayout.getChildAt(0)).setImageResource(i);
        ((TextView) linearLayout.getChildAt(1)).setText(name);
        linearLayout.setBackgroundColor(file.equals(this.highlighted) ? 1711320501 : 0);
        linearLayout.getChildAt(2).setTag(file);
        linearLayout.getChildAt(2).setVisibility((file.isFile() && name.equals("build.settings")) ? 0 : 8);
        boolean z = file.isDirectory() && file.getParentFile() != null && file.getParentFile().equals(pluginsDir()) && new File(file, DOCS).isFile();
        linearLayout.getChildAt(3).setTag(file);
        linearLayout.getChildAt(3).setVisibility(z ? 0 : 8);
        return linearLayout;
    }

    /* renamed from: lambda$17$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1999lambda$17$comappsolarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) SettingsActivity.class).putExtra(ClasspathEntry.TAG_PATH, ((File) view.getTag()).getAbsolutePath()));
    }

    /* renamed from: lambda$18$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2000lambda$18$comappsolarmMainActivity(View view) {
        showDocs((File) view.getTag());
    }

    private boolean hasAccess() {
        return Build.VERSION.SDK_INT >= 30 ? Environment.isExternalStorageManager() : checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    private void requestAccess() {
        if (Build.VERSION.SDK_INT < 30) {
            requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
            return;
        }
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + getPackageName())));
        } catch (ActivityNotFoundException unused) {
            startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: open, reason: merged with bridge method [inline-methods] */
    public void m1997lambda$15$comappsolarmMainActivity(File file) {
        if (file == null) {
            return;
        }
        if (hasAccess() && new File(file, "main.lua").isFile() && this.project == null) {
            new File(file, "_plugins_").mkdir();
        }
        File[] listFiles = file.listFiles();
        if (listFiles == null && !file.equals(this.folder)) {
            Toast.makeText(this, L.t("Нет доступа к этой папке", "No access to this folder"), 0).show();
            return;
        }
        this.folder = file;
        getPreferences(0).edit().putString("folder", file.getAbsolutePath()).apply();
        this.entries.clear();
        if (listFiles != null) {
            this.entries.addAll(Arrays.asList(listFiles));
        }
        Collections.sort(this.entries, new Comparator() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda22
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return MainActivity.lambda$19((File) obj, (File) obj2);
            }
        });
        updateProject(file);
        ArrayList arrayList = new ArrayList();
        Iterator<File> it = this.entries.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getName());
        }
        this.adapter.clear();
        this.adapter.addAll(arrayList);
        this.pathView.setText(file.getAbsolutePath());
        this.buildButton.setVisibility(this.project != null ? 0 : 4);
        this.buildButton.setEnabled(!BuildUi.building);
        this.simButton.setVisibility(this.project != null ? 0 : 4);
        this.simButton.setEnabled(!BuildUi.building);
        this.pluginButton.setVisibility((this.project == null || !file.equals(new File(this.project, "_plugins_"))) ? 8 : 0);
    }

    static /* synthetic */ int lambda$19(File file, File file2) {
        return file.isDirectory() != file2.isDirectory() ? file.isDirectory() ? -1 : 1 : file.getName().compareToIgnoreCase(file2.getName());
    }

    /* JADX WARN: Code restructure failed: missing block: B:6:0x002b, code lost:
    
        if (r3.startsWith(java.lang.String.valueOf(r0) + "/") != false) goto L8;
     */
    /* JADX WARN: Code restructure failed: missing block: B:7:0x003a, code lost:
    
        r5.project = null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:9:0x0038, code lost:
    
        if (new java.io.File(r5.project, "main.lua").isFile() == false) goto L10;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateProject(java.io.File r6) {
        /*
            r5 = this;
            java.io.File r0 = r5.project
            r1 = 0
            java.lang.String r2 = "main.lua"
            if (r0 == 0) goto L3c
            java.lang.String r0 = r0.getAbsolutePath()
            java.lang.String r3 = r6.getAbsolutePath()
            boolean r4 = r3.equals(r0)
            if (r4 != 0) goto L2d
            java.lang.StringBuilder r4 = new java.lang.StringBuilder
            java.lang.String r0 = java.lang.String.valueOf(r0)
            r4.<init>(r0)
            java.lang.String r0 = "/"
            r4.append(r0)
            java.lang.String r0 = r4.toString()
            boolean r0 = r3.startsWith(r0)
            if (r0 == 0) goto L3a
        L2d:
            java.io.File r0 = new java.io.File
            java.io.File r3 = r5.project
            r0.<init>(r3, r2)
            boolean r0 = r0.isFile()
            if (r0 != 0) goto L3c
        L3a:
            r5.project = r1
        L3c:
            java.io.File r0 = r5.project
            if (r0 != 0) goto L4d
            java.io.File r0 = new java.io.File
            r0.<init>(r6, r2)
            boolean r0 = r0.isFile()
            if (r0 == 0) goto L4d
            r5.project = r6
        L4d:
            java.io.File r6 = r5.project
            if (r6 == 0) goto L63
            boolean r6 = r5.hasAccess()
            if (r6 == 0) goto L63
            java.io.File r6 = new java.io.File
            java.io.File r0 = r5.project
            java.lang.String r2 = "_plugins_"
            r6.<init>(r0, r2)
            r6.mkdir()
        L63:
            r6 = 0
            android.content.SharedPreferences r6 = r5.getPreferences(r6)
            android.content.SharedPreferences$Editor r6 = r6.edit()
            java.io.File r0 = r5.project
            if (r0 != 0) goto L71
            goto L75
        L71:
            java.lang.String r1 = r0.getAbsolutePath()
        L75:
            java.lang.String r0 = "project"
            android.content.SharedPreferences$Editor r6 = r6.putString(r0, r1)
            r6.apply()
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.MainActivity.updateProject(java.io.File):void");
    }

    private void toast(String str) {
        Toast.makeText(this, str, 1).show();
    }

    private void edit(File file) {
        if (file.length() > 524288) {
            toast(L.t("Файл больше 512 КБ, редактор его не откроет", "File is over 512 KB, the editor will not open it"));
            return;
        }
        Intent putExtra = new Intent(this, (Class<?>) EditorActivity.class).putExtra(ClasspathEntry.TAG_PATH, file.getAbsolutePath());
        File file2 = this.project;
        startActivity(putExtra.putExtra("project", file2 == null ? null : file2.getAbsolutePath()));
    }

    private void askName(String str, String str2, final Named named) {
        final EditText editText = new EditText(this);
        editText.setSingleLine();
        editText.setText(str2);
        new AlertDialog.Builder(this).setTitle(str).setView(editText).setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m2002lambda$20$comappsolarmMainActivity(editText, named, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$20$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2002lambda$20$comappsolarmMainActivity(EditText editText, Named named, DialogInterface dialogInterface, int i) {
        String trim = editText.getText().toString().trim();
        if (trim.isEmpty() || trim.equals(".") || trim.equals(ClasspathEntry.DOT_DOT) || trim.contains("/")) {
            toast(L.t("Такое имя не подходит", "This name is not allowed"));
        } else {
            named.accept(trim);
            m1997lambda$15$comappsolarmMainActivity(this.folder);
        }
    }

    private void askCreate(final boolean z) {
        String str;
        String str2;
        if (z) {
            str = "Новая папка";
            str2 = "New folder";
        } else {
            str = "Новый файл";
            str2 = "New file";
        }
        askName(L.t(str, str2), "", new Named() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda7
            @Override // com.app.solarm.MainActivity.Named
            public final void accept(String str3) {
                MainActivity.this.m2003lambda$21$comappsolarmMainActivity(z, str3);
            }
        });
    }

    /* JADX WARN: Code restructure failed: missing block: B:18:0x0026, code lost:
    
        if (r0.createNewFile() != false) goto L12;
     */
    /* renamed from: lambda$21$com-app-solarm-MainActivity, reason: not valid java name */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    /* synthetic */ void m2003lambda$21$comappsolarmMainActivity(boolean r3, java.lang.String r4) {
        /*
            r2 = this;
            java.io.File r0 = new java.io.File
            java.io.File r1 = r2.folder
            r0.<init>(r1, r4)
            boolean r4 = r0.exists()
            if (r4 == 0) goto L19
            java.lang.String r3 = "Уже есть"
            java.lang.String r4 = "Already exists"
            java.lang.String r3 = com.app.solarm.L.t(r3, r4)
            r2.toast(r3)
            return
        L19:
            if (r3 == 0) goto L22
            boolean r4 = r0.mkdir()     // Catch: java.io.IOException -> L3a
            if (r4 == 0) goto L2e
            goto L28
        L22:
            boolean r4 = r0.createNewFile()     // Catch: java.io.IOException -> L3a
            if (r4 == 0) goto L2e
        L28:
            if (r3 != 0) goto L5a
            r2.flash(r0)     // Catch: java.io.IOException -> L3a
            goto L5a
        L2e:
            java.lang.String r3 = "Не удалось создать"
            java.lang.String r4 = "Could not create"
            java.lang.String r3 = com.app.solarm.L.t(r3, r4)     // Catch: java.io.IOException -> L3a
            r2.toast(r3)     // Catch: java.io.IOException -> L3a
            goto L5a
        L3a:
            r3 = move-exception
            java.lang.StringBuilder r4 = new java.lang.StringBuilder
            java.lang.String r0 = "Не удалось создать: "
            java.lang.String r1 = "Could not create: "
            java.lang.String r0 = com.app.solarm.L.t(r0, r1)
            java.lang.String r0 = java.lang.String.valueOf(r0)
            r4.<init>(r0)
            java.lang.String r3 = r3.getMessage()
            r4.append(r3)
            java.lang.String r3 = r4.toString()
            r2.toast(r3)
        L5a:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.MainActivity.m2003lambda$21$comappsolarmMainActivity(boolean, java.lang.String):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: addFileMenu, reason: merged with bridge method [inline-methods] */
    public void m1994lambda$12$comappsolarmMainActivity(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenu().add(0, 1, 0, L.t("Текстовый файл", "Text file"));
        popupMenu.getMenu().add(0, 2, 1, L.t("Копировать файлы...", "Copy files..."));
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda2
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return MainActivity.this.m2004lambda$22$comappsolarmMainActivity(menuItem);
            }
        });
        popupMenu.show();
    }

    /* renamed from: lambda$22$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ boolean m2004lambda$22$comappsolarmMainActivity(MenuItem menuItem) {
        if (menuItem.getItemId() == 1) {
            askCreate(false);
        } else {
            this.copyTarget = this.folder;
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            try {
                startActivityForResult(Intent.createChooser(intent, L.t("Что копировать", "What to copy")), 2);
            } catch (ActivityNotFoundException unused) {
                toast(L.t("На телефоне нет приложения для выбора файлов", "No file picker app on this phone"));
            }
        }
        return true;
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i != 2 || i2 != -1 || intent == null || this.copyTarget == null) {
            return;
        }
        final ArrayList arrayList = new ArrayList();
        ClipData clipData = intent.getClipData();
        if (clipData != null) {
            for (int i3 = 0; i3 < clipData.getItemCount(); i3++) {
                arrayList.add(clipData.getItemAt(i3).getUri());
            }
        } else if (intent.getData() != null) {
            arrayList.add(intent.getData());
        }
        final File file = this.copyTarget;
        toast(String.valueOf(L.t("Копирую файлов: ", "Copying files: ")) + arrayList.size());
        new Thread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2005lambda$23$comappsolarmMainActivity(arrayList, file);
            }
        }).start();
    }

    /* renamed from: lambda$23$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2005lambda$23$comappsolarmMainActivity(final List list, File file) {
        File freeName;
        final StringBuilder sb = new StringBuilder();
        Iterator it = list.iterator();
        final int i = 0;
        while (it.hasNext()) {
            Uri uri = (Uri) it.next();
            String valueOf = String.valueOf(uri.getLastPathSegment());
            File file2 = null;
            th = null;
            th = null;
            th = null;
            th = null;
            th = null;
            th = null;
            Throwable th = null;
            try {
                valueOf = displayName(uri);
                freeName = freeName(file, valueOf);
            } catch (Exception e) {
                e = e;
            }
            try {
                InputStream openInputStream = getContentResolver().openInputStream(uri);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(freeName);
                    try {
                        byte[] bArr = new byte[65536];
                        while (true) {
                            int read = openInputStream.read(bArr);
                            if (read <= 0) {
                                break;
                            } else {
                                fileOutputStream.write(bArr, 0, read);
                            }
                        }
                        fileOutputStream.close();
                        if (openInputStream != null) {
                            openInputStream.close();
                        }
                        i++;
                    } catch (Throwable th2) {
                        th = th2;
                        fileOutputStream.close();
                        throw th;
                    }
                } catch (Throwable th3) {
                    if (th == null) {
                        th = th3;
                    } else if (th != th3) {
                        th.addSuppressed(th3);
                    }
                    if (openInputStream != null) {
                        openInputStream.close();
                    }
                    throw th;
                }
            } catch (Throwable th4) {
                th = th4;
                if (th != null) {
                    if (th != th) {
                        try {
                            th.addSuppressed(th);
                        } catch (Exception e2) {
                            e = e2;
                            file2 = freeName;
                            if (file2 != null) {
                                file2.delete();
                            }
                            sb.append(valueOf);
                            sb.append(":\n");
                            sb.append(e);
                            sb.append("\n\n");
                        }
                    }
                    th = th;
                }
                throw th;
            }
        }
        runOnUiThread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda31
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2006lambda$24$comappsolarmMainActivity(i, list, sb);
            }
        });
    }

    /* renamed from: lambda$24$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2006lambda$24$comappsolarmMainActivity(int i, List list, StringBuilder sb) {
        toast(String.valueOf(L.t("Скопировано: ", "Copied: ")) + i + L.t(" из ", " of ") + list.size());
        m1997lambda$15$comappsolarmMainActivity(this.folder);
        if (sb.length() > 0) {
            new AlertDialog.Builder(this).setTitle(L.t("Не скопировано", "Not copied")).setMessage(sb.toString()).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0039  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x003b  */
    /* JADX WARN: Removed duplicated region for block: B:7:0x002c A[Catch: all -> 0x0060, TRY_LEAVE, TryCatch #0 {all -> 0x0060, blocks: (B:3:0x0001, B:7:0x002c, B:34:0x0025, B:35:0x0028, B:27:0x0015, B:29:0x001b), top: B:2:0x0001, inners: #1 }] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0031  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private java.lang.String displayName(android.net.Uri r8) {
        /*
            r7 = this;
            r0 = 0
            android.content.ContentResolver r1 = r7.getContentResolver()     // Catch: java.lang.Throwable -> L60
            java.lang.String r2 = "_display_name"
            java.lang.String[] r3 = new java.lang.String[]{r2}     // Catch: java.lang.Throwable -> L60
            r4 = 0
            r5 = 0
            r6 = 0
            r2 = r8
            android.database.Cursor r1 = r1.query(r2, r3, r4, r5, r6)     // Catch: java.lang.Throwable -> L60
            if (r1 == 0) goto L29
            boolean r2 = r1.moveToFirst()     // Catch: java.lang.Throwable -> L21
            if (r2 == 0) goto L29
            r2 = 0
            java.lang.String r2 = r1.getString(r2)     // Catch: java.lang.Throwable -> L21
            goto L2a
        L21:
            r8 = move-exception
            r0 = r8
            if (r1 == 0) goto L28
            r1.close()     // Catch: java.lang.Throwable -> L60
        L28:
            throw r0     // Catch: java.lang.Throwable -> L60
        L29:
            r2 = r0
        L2a:
            if (r1 == 0) goto L2f
            r1.close()     // Catch: java.lang.Throwable -> L60
        L2f:
            if (r2 != 0) goto L35
            java.lang.String r2 = r8.getLastPathSegment()
        L35:
            java.lang.String r8 = "file"
            if (r2 != 0) goto L3b
            r0 = r8
            goto L47
        L3b:
            r0 = 47
            int r0 = r2.lastIndexOf(r0)
            int r0 = r0 + 1
            java.lang.String r0 = r2.substring(r0)
        L47:
            boolean r1 = r0.isEmpty()
            if (r1 != 0) goto L5f
            java.lang.String r1 = "."
            boolean r1 = r0.equals(r1)
            if (r1 != 0) goto L5f
            java.lang.String r1 = ".."
            boolean r1 = r0.equals(r1)
            if (r1 == 0) goto L5e
            goto L5f
        L5e:
            r8 = r0
        L5f:
            return r8
        L60:
            r8 = move-exception
            if (r0 == 0) goto L69
            if (r0 == r8) goto L68
            r0.addSuppressed(r8)
        L68:
            r8 = r0
        L69:
            throw r8
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.MainActivity.displayName(android.net.Uri):java.lang.String");
    }

    private static File freeName(File file, String str) {
        File file2 = new File(file, str);
        int lastIndexOf = str.lastIndexOf(46);
        String substring = lastIndexOf > 0 ? str.substring(0, lastIndexOf) : str;
        String substring2 = lastIndexOf > 0 ? str.substring(lastIndexOf) : "";
        int i = 2;
        while (file2.exists()) {
            file2 = new File(file, String.valueOf(substring) + " (" + i + ")" + substring2);
            i++;
        }
        return file2;
    }

    private void flash(final File file) {
        this.highlighted = file;
        this.list.post(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda44
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2007lambda$25$comappsolarmMainActivity(file);
            }
        });
        this.list.removeCallbacks(this.unflash);
        this.list.postDelayed(this.unflash, 2000L);
    }

    /* renamed from: lambda$25$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2007lambda$25$comappsolarmMainActivity(File file) {
        int indexOf = this.entries.indexOf(file);
        if (indexOf >= 0) {
            this.list.setSelection(indexOf);
        }
    }

    /* renamed from: lambda$0$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m1990lambda$0$comappsolarmMainActivity() {
        this.highlighted = null;
        this.adapter.notifyDataSetChanged();
    }

    private void showDocs(File file) {
        try {
            showDocs(file.getName(), new String(Builder.readAll(new FileInputStream(new File(file, DOCS))), Util.UTF_8));
        } catch (IOException unused) {
        }
    }

    private void showDocs(String str, String str2) {
        PluginDoc parse = PluginDoc.parse(str2);
        String str3 = L.en ? "en" : "ru";
        TextView textView = (TextView) new AlertDialog.Builder(this).setTitle(parse.name(str3, str)).setIcon(R.drawable.ic_book).setMessage(parse.body(str3)).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show().findViewById(android.R.id.message);
        if (textView != null) {
            textView.setTypeface(Typeface.MONOSPACE);
            textView.setTextSize(13.0f);
            textView.setTextIsSelectable(true);
        }
    }

    private String assetDocs(String str) {
        try {
            return new String(Builder.readAll(getAssets().open("library/" + str + "/" + DOCS)), Util.UTF_8);
        } catch (IOException unused) {
            return "";
        }
    }

    private File pluginsDir() {
        if (this.project == null) {
            return null;
        }
        return new File(this.project, "_plugins_");
    }

    private void menu(final File file) {
        boolean z = file.isDirectory() && file.getParentFile() != null && file.getParentFile().equals(pluginsDir());
        ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        arrayList.add(L.t("Переименовать", "Rename"));
        arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2008lambda$26$comappsolarmMainActivity(file);
            }
        });
        arrayList.add(L.t("Удалить", "Delete"));
        arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2010lambda$28$comappsolarmMainActivity(file);
            }
        });
        if (file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            final String substring = file.getName().substring(0, file.getName().length() - 4);
            arrayList.add(L.t("Извлечь сюда", "Extract here"));
            arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2011lambda$29$comappsolarmMainActivity(file);
                }
            });
            if (!substring.isEmpty()) {
                arrayList.add(String.valueOf(L.t("Извлечь в ", "Extract to ")) + substring + "/");
                arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda14
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m2013lambda$30$comappsolarmMainActivity(file, substring);
                    }
                });
            }
        }
        if (z) {
            arrayList.add(L.t("Добавить в библиотеку", "Add to library"));
            arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2014lambda$31$comappsolarmMainActivity(file);
                }
            });
            arrayList.add(L.t("Добавить в библиотеку как...", "Add to library as..."));
            arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2015lambda$32$comappsolarmMainActivity(file);
                }
            });
            arrayList.add(L.t("Документация", "Documentation"));
            arrayList2.add(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda17
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2017lambda$34$comappsolarmMainActivity(file);
                }
            });
        }
        new AlertDialog.Builder(this).setTitle(file.getName()).setItems((CharSequence[]) arrayList.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda18
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ((Runnable) List.this.get(i)).run();
            }
        }).show();
    }

    /* renamed from: lambda$26$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2008lambda$26$comappsolarmMainActivity(final File file) {
        askName(L.t("Переименовать", "Rename"), file.getName(), new Named() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda32
            @Override // com.app.solarm.MainActivity.Named
            public final void accept(String str) {
                MainActivity.this.m2009lambda$27$comappsolarmMainActivity(file, str);
            }
        });
    }

    /* renamed from: lambda$27$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2009lambda$27$comappsolarmMainActivity(File file, String str) {
        File file2 = new File(this.folder, str);
        if (file2.exists() || !file.renameTo(file2)) {
            toast(L.t("Не удалось переименовать", "Could not rename"));
        }
    }

    /* renamed from: lambda$29$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2011lambda$29$comappsolarmMainActivity(File file) {
        extractZip(file, this.folder, "");
    }

    /* renamed from: lambda$30$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2013lambda$30$comappsolarmMainActivity(File file, String str) {
        extractZip(file, new File(this.folder, str), String.valueOf(str) + "/");
    }

    /* renamed from: lambda$31$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2014lambda$31$comappsolarmMainActivity(File file) {
        m2016lambda$33$comappsolarmMainActivity(file, file.getName());
    }

    /* renamed from: lambda$32$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2015lambda$32$comappsolarmMainActivity(final File file) {
        askName(L.t("Добавить в библиотеку как...", "Add to library as..."), file.getName(), new Named() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda1
            @Override // com.app.solarm.MainActivity.Named
            public final void accept(String str) {
                MainActivity.this.m2016lambda$33$comappsolarmMainActivity(file, str);
            }
        });
    }

    /* renamed from: lambda$34$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2017lambda$34$comappsolarmMainActivity(File file) {
        File file2 = new File(file, DOCS);
        try {
            if (!file2.isFile()) {
                Throwable th = null;
                try {
                    OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file2), Util.UTF_8);
                    try {
                        outputStreamWriter.write("@name ru Название\n@name en Name\n\n@ru\nОписание\n\n@en\nDescription\n");
                        outputStreamWriter.close();
                    } catch (Throwable th2) {
                        outputStreamWriter.close();
                        throw th2;
                    }
                } catch (Throwable th3) {
                    if (0 == 0) {
                        throw th3;
                    }
                    if (null == th3) {
                        throw null;
                    }
                    th.addSuppressed(th3);
                    throw null;
                }
            }
            edit(file2);
        } catch (IOException e) {
            toast(e.getMessage());
        }
    }

    private AlertDialog busy(String str) {
        AlertDialog create = new AlertDialog.Builder(this).setMessage(str).setCancelable(false).create();
        create.show();
        return create;
    }

    private void extractZip(final File file, final File file2, final String str) {
        if (file2.exists() && !file2.isDirectory()) {
            toast(String.valueOf(L.t("Имя занято файлом: ", "The name is taken by a file: ")) + file2.getName());
        } else {
            final AlertDialog busy = busy(L.t("Проверка архива...", "Checking the archive..."));
            new Thread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda41
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2018lambda$36$comappsolarmMainActivity(file, file2, str, busy);
                }
            }, "zip-check").start();
        }
    }

    /* renamed from: lambda$36$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2018lambda$36$comappsolarmMainActivity(final File file, final File file2, String str, final AlertDialog alertDialog) {
        try {
            final ZipExtract.Plan plan = ZipExtract.plan(file, file2, str);
            runOnUiThread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda24
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2019lambda$37$comappsolarmMainActivity(alertDialog, plan, file, file2);
                }
            });
        } catch (Throwable th) {
            runOnUiThread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda25
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2021lambda$39$comappsolarmMainActivity(alertDialog, th);
                }
            });
        }
    }

    /* renamed from: lambda$37$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2019lambda$37$comappsolarmMainActivity(AlertDialog alertDialog, ZipExtract.Plan plan, final File file, final File file2) {
        alertDialog.dismiss();
        if (plan.replaced.isEmpty()) {
            runExtract(file, file2);
            return;
        }
        StringBuilder sb = new StringBuilder(String.valueOf(L.t("Будет заменено: ", "Will be replaced: ")) + plan.replaced.size() + "\n");
        for (int i = 0; i < plan.replaced.size() && i < 15; i++) {
            sb.append('\n');
            sb.append(plan.replaced.get(i));
        }
        if (plan.replaced.size() > 15) {
            sb.append(String.valueOf(L.t("\n... и ещё ", "\n... and ")) + (plan.replaced.size() - 15) + L.t("", " more"));
        }
        new AlertDialog.Builder(this).setTitle(L.t("Заменить файлы?", "Replace files?")).setMessage(sb.toString()).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(L.t("Заменить", "Replace"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda42
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                MainActivity.this.m2020lambda$38$comappsolarmMainActivity(file, file2, dialogInterface, i2);
            }
        }).show();
    }

    /* renamed from: lambda$38$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2020lambda$38$comappsolarmMainActivity(File file, File file2, DialogInterface dialogInterface, int i) {
        runExtract(file, file2);
    }

    /* renamed from: lambda$39$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2021lambda$39$comappsolarmMainActivity(AlertDialog alertDialog, Throwable th) {
        alertDialog.dismiss();
        new AlertDialog.Builder(this).setTitle(L.t("Архив не открывается", "The archive cannot be opened")).setMessage(String.valueOf(th.getMessage())).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
    }

    private void runExtract(final File file, final File file2) {
        final AlertDialog busy = busy(L.t("Извлечение...", "Extracting..."));
        new Thread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda45
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2023lambda$40$comappsolarmMainActivity(file, file2, busy);
            }
        }, "zip-extract").start();
    }

    /* renamed from: lambda$40$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2023lambda$40$comappsolarmMainActivity(File file, File file2, final AlertDialog alertDialog) {
        try {
            final int extract = ZipExtract.extract(file, file2, null);
            runOnUiThread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda39
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2024lambda$41$comappsolarmMainActivity(alertDialog, extract);
                }
            });
        } catch (Throwable th) {
            runOnUiThread(new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda40
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m2025lambda$42$comappsolarmMainActivity(alertDialog, th);
                }
            });
        }
    }

    /* renamed from: lambda$41$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2024lambda$41$comappsolarmMainActivity(AlertDialog alertDialog, int i) {
        alertDialog.dismiss();
        toast(String.valueOf(L.t("Извлечено файлов: ", "Files extracted: ")) + i);
        m1997lambda$15$comappsolarmMainActivity(this.folder);
    }

    /* renamed from: lambda$42$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2025lambda$42$comappsolarmMainActivity(AlertDialog alertDialog, Throwable th) {
        alertDialog.dismiss();
        m1997lambda$15$comappsolarmMainActivity(this.folder);
        new AlertDialog.Builder(this).setTitle(L.t("Не удалось извлечь", "Extraction failed")).setMessage(String.valueOf(th.getMessage())).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
    }

    private File library() {
        File file = new File(Environment.getExternalStorageDirectory(), "Solar-Mide/PluginLibrary");
        file.mkdirs();
        return file;
    }

    private void copyAsset(String str, File file) throws IOException {
        String[] list = getAssets().list(str);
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
            InputStream open = getAssets().open(str);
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

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: toLibrary, reason: merged with bridge method [inline-methods] */
    public void m2016lambda$33$comappsolarmMainActivity(File file, String str) {
        if (!PluginLibrary.validName(str)) {
            toast(L.t("Такое имя не подходит", "This name is not allowed"));
            return;
        }
        try {
            PluginLibrary.copy(file, library(), str);
            toast(L.t("Добавлено", "Added"));
        } catch (IOException unused) {
            toast(L.t("Уже есть", "Already exists"));
        }
    }

    private void pickFromLibrary() {
        this.showStandard = false;
        this.showOwn = true;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout);
        AlertDialog create = new AlertDialog.Builder(this).setView(scrollView).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).create();
        fillLibrary(linearLayout, create);
        create.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class Entry {
        File dir;
        String docs;
        String id;
        String title;

        private Entry() {
        }

        /* synthetic */ Entry(Entry entry) {
            this();
        }
    }

    private void fillLibrary(LinearLayout linearLayout, AlertDialog alertDialog) {
        Entry entry;
        linearLayout.removeAllViews();
        String str = L.en ? "en" : "ru";
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        String[] strArr = PluginLibrary.BUILT_IN;
        int length = strArr.length;
        int i = 0;
        while (true) {
            entry = null;
            if (i >= length) {
                break;
            }
            String str2 = strArr[i];
            Entry entry2 = new Entry(entry);
            entry2.id = str2;
            entry2.docs = assetDocs(str2);
            entry2.title = PluginDoc.parse(entry2.docs).name(str, str2);
            arrayList.add(entry2);
            i++;
        }
        Collections.sort(arrayList, new Comparator() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda3
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = ((MainActivity.Entry) obj).title.compareToIgnoreCase(((MainActivity.Entry) obj2).title);
                return compareToIgnoreCase;
            }
        });
        for (File file : PluginLibrary.list(library())) {
            if (!Arrays.asList(PluginLibrary.BUILT_IN).contains(file.getName())) {
                Entry entry3 = new Entry(entry);
                String name = file.getName();
                entry3.title = name;
                entry3.id = name;
                entry3.dir = file;
                File file2 = new File(file, DOCS);
                try {
                    entry3.docs = file2.isFile() ? new String(Builder.readAll(new FileInputStream(file2)), Util.UTF_8) : "";
                } catch (IOException unused) {
                    entry3.docs = "";
                }
                entry3.title = PluginDoc.parse(entry3.docs).name(str, file.getName());
                arrayList2.add(entry3);
            }
        }
        group(linearLayout, alertDialog, L.t("Стандартные", "Standard"), arrayList, this.showStandard, new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2026lambda$44$comappsolarmMainActivity();
            }
        });
        group(linearLayout, alertDialog, L.t("Ваши", "Yours"), arrayList2, this.showOwn, new Runnable() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m2027lambda$45$comappsolarmMainActivity();
            }
        });
    }

    /* renamed from: lambda$44$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2026lambda$44$comappsolarmMainActivity() {
        this.showStandard = !this.showStandard;
    }

    /* renamed from: lambda$45$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2027lambda$45$comappsolarmMainActivity() {
        this.showOwn = !this.showOwn;
    }

    private void group(final LinearLayout linearLayout, final AlertDialog alertDialog, String str, List<Entry> list, boolean z, final Runnable runnable) {
        TextView textView = new TextView(this);
        textView.setText((z ? "▾  " : "▸  ") + str + " (" + list.size() + ")");
        textView.setTextSize(15.0f);
        textView.setTextColor(-18432);
        textView.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), 0, Ui.dp(this, 12));
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda35
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m2028lambda$46$comappsolarmMainActivity(runnable, linearLayout, alertDialog, view);
            }
        });
        linearLayout.addView(textView);
        if (z) {
            for (final Entry entry : list) {
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.setGravity(16);
                linearLayout2.setMinimumHeight(Ui.dp(this, 48));
                linearLayout2.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 4), 0);
                linearLayout2.addView(Ui.icon(this, R.drawable.ic_piece, 34, null));
                TextView textView2 = new TextView(this);
                textView2.setText(entry.title);
                textView2.setTextSize(16.0f);
                textView2.setGravity(16);
                textView2.setPadding(Ui.dp(this, 8), 0, 0, 0);
                linearLayout2.addView(textView2, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1.0f));
                if (!entry.docs.isEmpty()) {
                    linearLayout2.addView(Ui.icon(this, R.drawable.ic_badge, 34, new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda36
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            MainActivity.this.m2029lambda$47$comappsolarmMainActivity(entry, view);
                        }
                    }));
                }
                linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda37
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.m2030lambda$48$comappsolarmMainActivity(entry, alertDialog, view);
                    }
                });
                if (entry.dir != null) {
                    linearLayout2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda38
                        @Override // android.view.View.OnLongClickListener
                        public final boolean onLongClick(View view) {
                            return MainActivity.this.m2031lambda$49$comappsolarmMainActivity(entry, linearLayout, alertDialog, view);
                        }
                    });
                }
                linearLayout.addView(linearLayout2);
            }
        }
    }

    /* renamed from: lambda$46$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2028lambda$46$comappsolarmMainActivity(Runnable runnable, LinearLayout linearLayout, AlertDialog alertDialog, View view) {
        runnable.run();
        fillLibrary(linearLayout, alertDialog);
    }

    /* renamed from: lambda$47$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2029lambda$47$comappsolarmMainActivity(Entry entry, View view) {
        showDocs(entry.id, entry.docs);
    }

    /* renamed from: lambda$48$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2030lambda$48$comappsolarmMainActivity(Entry entry, AlertDialog alertDialog, View view) {
        install(entry, alertDialog);
    }

    /* renamed from: lambda$49$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ boolean m2031lambda$49$comappsolarmMainActivity(final Entry entry, final LinearLayout linearLayout, final AlertDialog alertDialog, View view) {
        new AlertDialog.Builder(this).setTitle(entry.id).setItems(new String[]{L.t("Переименовать", "Rename"), L.t("Удалить", "Delete")}, new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda21
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m2033lambda$50$comappsolarmMainActivity(entry, linearLayout, alertDialog, dialogInterface, i);
            }
        }).show();
        return true;
    }

    /* renamed from: lambda$50$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2033lambda$50$comappsolarmMainActivity(final Entry entry, final LinearLayout linearLayout, final AlertDialog alertDialog, DialogInterface dialogInterface, int i) {
        if (i == 0) {
            askName(L.t("Переименовать", "Rename"), entry.id, new Named() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda27
                @Override // com.app.solarm.MainActivity.Named
                public final void accept(String str) {
                    MainActivity.this.m2034lambda$51$comappsolarmMainActivity(entry, linearLayout, alertDialog, str);
                }
            });
        } else {
            delete(entry.dir);
            fillLibrary(linearLayout, alertDialog);
        }
    }

    /* renamed from: lambda$51$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2034lambda$51$comappsolarmMainActivity(Entry entry, LinearLayout linearLayout, AlertDialog alertDialog, String str) {
        if (!PluginLibrary.validName(str)) {
            toast(L.t("Такое имя не подходит", "This name is not allowed"));
            return;
        }
        try {
            PluginLibrary.rename(entry.dir, str);
        } catch (IOException unused) {
            toast(L.t("Не удалось переименовать", "Could not rename"));
        }
        fillLibrary(linearLayout, alertDialog);
    }

    private void install(Entry entry, AlertDialog alertDialog) {
        File pluginsDir = pluginsDir();
        if (pluginsDir == null) {
            return;
        }
        pluginsDir.mkdirs();
        try {
            if (entry.dir != null) {
                PluginLibrary.copy(entry.dir, pluginsDir, entry.id);
            } else {
                if (new File(pluginsDir, entry.id).exists()) {
                    throw new IOException("exists");
                }
                copyAsset("library/" + entry.id, new File(pluginsDir, entry.id));
            }
            alertDialog.dismiss();
            m1997lambda$15$comappsolarmMainActivity(this.folder);
        } catch (IOException unused) {
            toast(L.t("Уже есть", "Already exists"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: confirmDelete, reason: merged with bridge method [inline-methods] */
    public void m2010lambda$28$comappsolarmMainActivity(final File file) {
        new AlertDialog.Builder(this).setTitle(String.valueOf(L.t("Удалить ", "Delete ")) + file.getName() + "?").setMessage(file.isDirectory() ? L.t("Папка удалится вместе со всем содержимым. Вернуть будет нельзя.", "The folder and everything in it will be deleted. This cannot be undone.") : L.t("Вернуть будет нельзя.", "This cannot be undone.")).setPositiveButton(L.t("Удалить", "Delete"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda30
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m2035lambda$52$comappsolarmMainActivity(file, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$52$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2035lambda$52$comappsolarmMainActivity(File file, DialogInterface dialogInterface, int i) {
        delete(file);
        if (file.exists()) {
            toast(L.t("Не всё удалилось", "Some items were not deleted"));
        }
        m1997lambda$15$comappsolarmMainActivity(this.folder);
    }

    static void delete(File file) {
        File[] listFiles;
        if (!Files.isSymbolicLink(file.toPath()) && (listFiles = file.listFiles()) != null) {
            for (File file2 : listFiles) {
                delete(file2);
            }
        }
        file.delete();
    }

    private void askPlugin() {
        if (this.project == null) {
            return;
        }
        new AlertDialog.Builder(this).setItems(new String[]{L.t("Новый...", "New..."), L.t("Из библиотеки...", "From library...")}, new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m2036lambda$53$comappsolarmMainActivity(dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$53$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2036lambda$53$comappsolarmMainActivity(DialogInterface dialogInterface, int i) {
        if (i == 0) {
            newPlugin();
        } else {
            pickFromLibrary();
        }
    }

    private void newPlugin() {
        askName(L.t("Имя плагина (латиницей)", "Plugin name (Latin letters)"), "myplugin", new Named() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda34
            @Override // com.app.solarm.MainActivity.Named
            public final void accept(String str) {
                MainActivity.this.m2037lambda$54$comappsolarmMainActivity(str);
            }
        });
    }

    /* renamed from: lambda$54$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2037lambda$54$comappsolarmMainActivity(String str) {
        if (!str.matches("[a-z][a-z0-9_]*")) {
            toast(L.t("Только маленькие латинские буквы, цифры и _", "Only lowercase Latin letters, digits and _"));
            return;
        }
        File file = new File(this.project, "_plugins_/" + str + "/java/plugin/" + str);
        File file2 = new File(file, "LuaLoader.java");
        if (file2.exists()) {
            toast(L.t("Такой плагин уже есть", "This plugin already exists"));
            return;
        }
        try {
            if (!file.isDirectory() && !file.mkdirs()) {
                throw new IOException(L.t("нет доступа", "no access"));
            }
            String replace = new String(Builder.readAll(getAssets().open("LuaLoader.java.txt")), Util.UTF_8).replace("__NAME__", str);
            try {
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file2), Util.UTF_8);
                try {
                    outputStreamWriter.write(replace);
                    edit(file2);
                } finally {
                    outputStreamWriter.close();
                }
            } finally {
            }
        } catch (IOException e) {
            toast(String.valueOf(L.t("Не удалось создать: ", "Could not create: ")) + e.getMessage());
        }
    }

    private void askPath() {
        final EditText editText = new EditText(this);
        editText.setText(this.folder.getAbsolutePath());
        new AlertDialog.Builder(this).setTitle(L.t("Путь к папке", "Folder path")).setView(editText).setPositiveButton(L.t("Открыть", "Open"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.MainActivity$$ExternalSyntheticLambda23
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m2038lambda$55$comappsolarmMainActivity(editText, dialogInterface, i);
            }
        }).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$55$com-app-solarm-MainActivity, reason: not valid java name */
    /* synthetic */ void m2038lambda$55$comappsolarmMainActivity(EditText editText, DialogInterface dialogInterface, int i) {
        File file = new File(editText.getText().toString().trim());
        if (file.isDirectory()) {
            m1997lambda$15$comappsolarmMainActivity(file);
        } else {
            Toast.makeText(this, L.t("Такой папки нет", "No such folder"), 0).show();
        }
    }
}
