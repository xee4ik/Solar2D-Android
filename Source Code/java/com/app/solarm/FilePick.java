package com.app.solarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Environment;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.eclipse.jdt.internal.core.ClasspathEntry;

/* loaded from: classes.dex */
class FilePick {

    interface Callback {
        void picked(File file);
    }

    FilePick() {
    }

    /* JADX WARN: Code restructure failed: missing block: B:48:0x00a3, code lost:
    
        if (r0.endsWith(".jdk") != false) goto L49;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String format(java.io.File r10) {
        /*
            long r0 = r10.length()
            r2 = 32
            int r0 = (r0 > r2 ? 1 : (r0 == r2 ? 0 : -1))
            r1 = 0
            if (r0 < 0) goto Lc4
            long r2 = r10.length()
            r4 = 2097152(0x200000, double:1.036131E-317)
            int r0 = (r2 > r4 ? 1 : (r2 == r4 ? 0 : -1))
            if (r0 <= 0) goto L18
            goto Lc4
        L18:
            java.lang.String r0 = r10.getName()
            java.util.Locale r2 = java.util.Locale.ROOT
            java.lang.String r0 = r0.toLowerCase(r2)
            java.io.FileInputStream r2 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> Lb9
            r2.<init>(r10)     // Catch: java.lang.Throwable -> Lb9
            r10 = 4
            byte[] r3 = new byte[r10]     // Catch: java.lang.Throwable -> Laf
            int r4 = r2.read(r3)     // Catch: java.lang.Throwable -> Laf
            if (r4 >= r10) goto L34
            r2.close()     // Catch: java.lang.Throwable -> Lb9
            return r1
        L34:
            r10 = 0
            r4 = r3[r10]     // Catch: java.lang.Throwable -> Laf
            r5 = r4 & 255(0xff, float:3.57E-43)
            r6 = 254(0xfe, float:3.56E-43)
            r7 = 1
            if (r5 != r6) goto L5a
            r5 = r3[r7]     // Catch: java.lang.Throwable -> Laf
            r5 = r5 & 255(0xff, float:3.57E-43)
            r8 = 237(0xed, float:3.32E-43)
            if (r5 != r8) goto L5a
            r5 = 2
            r5 = r3[r5]     // Catch: java.lang.Throwable -> Laf
            r5 = r5 & 255(0xff, float:3.57E-43)
            if (r5 != r6) goto L5a
            r5 = 3
            r5 = r3[r5]     // Catch: java.lang.Throwable -> Laf
            r5 = r5 & 255(0xff, float:3.57E-43)
            if (r5 != r8) goto L5a
            r2.close()     // Catch: java.lang.Throwable -> Lb9
            java.lang.String r10 = "JKS"
            return r10
        L5a:
            r4 = r4 & 255(0xff, float:3.57E-43)
            r5 = 48
            if (r4 != r5) goto L7b
            r3 = r3[r7]     // Catch: java.lang.Throwable -> Laf
            r4 = r3 & 255(0xff, float:3.57E-43)
            r5 = 130(0x82, float:1.82E-43)
            if (r4 == r5) goto L7a
            r4 = r3 & 255(0xff, float:3.57E-43)
            r5 = 128(0x80, float:1.8E-43)
            if (r4 == r5) goto L7a
            r4 = r3 & 255(0xff, float:3.57E-43)
            r5 = 129(0x81, float:1.81E-43)
            if (r4 == r5) goto L7a
            r3 = r3 & 255(0xff, float:3.57E-43)
            r4 = 131(0x83, float:1.84E-43)
            if (r3 != r4) goto L7b
        L7a:
            r10 = r7
        L7b:
            if (r10 == 0) goto Lab
            java.lang.String r10 = ".p12"
            boolean r10 = r0.endsWith(r10)     // Catch: java.lang.Throwable -> Laf
            if (r10 != 0) goto La5
            java.lang.String r10 = ".pfx"
            boolean r10 = r0.endsWith(r10)     // Catch: java.lang.Throwable -> Laf
            if (r10 != 0) goto La5
            java.lang.String r10 = ".keystore"
            boolean r10 = r0.endsWith(r10)     // Catch: java.lang.Throwable -> Laf
            if (r10 != 0) goto La5
            java.lang.String r10 = ".jks"
            boolean r10 = r0.endsWith(r10)     // Catch: java.lang.Throwable -> Laf
            if (r10 != 0) goto La5
            java.lang.String r10 = ".jdk"
            boolean r10 = r0.endsWith(r10)     // Catch: java.lang.Throwable -> Laf
            if (r10 == 0) goto Lab
        La5:
            r2.close()     // Catch: java.lang.Throwable -> Lb9
            java.lang.String r10 = "PKCS12"
            return r10
        Lab:
            r2.close()     // Catch: java.lang.Throwable -> Lb9
            return r1
        Laf:
            r10 = move-exception
            r2.close()     // Catch: java.lang.Throwable -> Lb4
            throw r10     // Catch: java.lang.Throwable -> Lb4
        Lb4:
            r0 = move-exception
            r9 = r0
            r0 = r10
            r10 = r9
            goto Lbb
        Lb9:
            r10 = move-exception
            r0 = r1
        Lbb:
            if (r0 == 0) goto Lc3
            if (r0 == r10) goto Lc2
            r0.addSuppressed(r10)     // Catch: java.io.IOException -> Lc4
        Lc2:
            r10 = r0
        Lc3:
            throw r10     // Catch: java.io.IOException -> Lc4
        Lc4:
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.FilePick.format(java.io.File):java.lang.String");
    }

    static void show(Activity activity, String str, Callback callback) {
        browse(activity, str, Environment.getExternalStorageDirectory(), callback);
    }

    private static void browse(final Activity activity, final String str, File file, final Callback callback) {
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            Toast.makeText(activity, L.t("Нет доступа к папке. Дайте приложению доступ ко всем файлам.", "No access to the folder. Give the app access to all files."), 1).show();
            return;
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        ArrayList<File> arrayList = new ArrayList();
        final HashMap hashMap = new HashMap();
        for (File file2 : listFiles) {
            if (!file2.getName().startsWith(".")) {
                if (file2.isDirectory()) {
                    arrayList.add(file2);
                } else {
                    String format = format(file2);
                    if (format != null) {
                        hashMap.a(file2, format);
                    }
                }
            }
        }
        Collections.sort(arrayList, new Comparator() { // from class: com.app.solarm.FilePick$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = ((File) obj).getName().compareToIgnoreCase(((File) obj2).getName());
                return compareToIgnoreCase;
            }
        });
        ArrayList<File> arrayList2 = new ArrayList(hashMap.keySet());
        Collections.sort(arrayList2, new Comparator() { // from class: com.app.solarm.FilePick$$ExternalSyntheticLambda1
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return FilePick.lambda$1(Map.this, (File) obj, (File) obj2);
            }
        });
        final ArrayList arrayList3 = new ArrayList();
        final ArrayList arrayList4 = new ArrayList();
        File parentFile = file.getParentFile();
        if (parentFile != null && parentFile.canRead()) {
            arrayList3.add(parentFile);
            arrayList4.add(new String[]{ClasspathEntry.DOT_DOT, ""});
        }
        for (File file3 : arrayList) {
            arrayList3.add(file3);
            arrayList4.add(new String[]{String.valueOf(file3.getName()) + "/", ""});
        }
        for (File file4 : arrayList2) {
            arrayList3.add(file4);
            arrayList4.add(new String[]{file4.getName(), String.valueOf((String) hashMap.get(file4)) + "   " + simpleDateFormat.format(new Date(file4.lastModified()))});
        }
        ListView listView = new ListView(activity);
        listView.setAdapter((ListAdapter) new ArrayAdapter<String[]>(activity, android.R.layout.simple_list_item_2, android.R.id.text1, arrayList4) { // from class: com.app.solarm.FilePick.1
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                View view2 = super.getView(i, view, viewGroup);
                TextView textView = (TextView) view2.findViewById(android.R.id.text1);
                TextView textView2 = (TextView) view2.findViewById(android.R.id.text2);
                textView.setText(((String[]) arrayList4.get(i))[0]);
                textView2.setText(((String[]) arrayList4.get(i))[1]);
                textView2.setVisibility(((String[]) arrayList4.get(i))[1].isEmpty() ? 8 : 0);
                return view2;
            }
        });
        final AlertDialog create = new AlertDialog.Builder(activity).setTitle(String.valueOf(str) + "\n" + file.getAbsolutePath()).setView(listView).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).create();
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.app.solarm.FilePick$$ExternalSyntheticLambda2
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                FilePick.lambda$2(List.this, create, activity, str, callback, adapterView, view, i, j);
            }
        });
        create.show();
    }

    static /* synthetic */ int lambda$1(Map map, File file, File file2) {
        int compareTo = ((String) map.get(file)).compareTo((String) map.get(file2));
        return compareTo != 0 ? compareTo : Long.compare(file2.lastModified(), file.lastModified());
    }

    static /* synthetic */ void lambda$2(List list, AlertDialog alertDialog, Activity activity, String str, Callback callback, AdapterView adapterView, View view, int i, long j) {
        File file = (File) list.get(i);
        alertDialog.dismiss();
        if (file.isDirectory()) {
            browse(activity, str, file, callback);
        } else {
            callback.picked(file);
        }
    }
}
