package com.app.solarm;

import android.hardware.usb.UsbManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.eclipse.jdt.internal.compiler.util.SuffixConstants;

/* loaded from: classes.dex */
class PluginLibrary {
    static final String[] BUILT_IN = {"clipboard", "toaster", "share", "battery", UsbManager.EXTRA_DEVICE, "brightness"};

    PluginLibrary() {
    }

    static boolean validName(String str) {
        return !Arrays.asList(BUILT_IN).contains(str) && str.matches("[A-Za-z0-9_\\-][A-Za-z0-9_.\\-]*");
    }

    static void copy(File file, File file2, String str) throws IOException {
        File file3 = new File(file2, str);
        if (file3.exists()) {
            throw new IOException("exists");
        }
        copyTree(file, file3);
        if (str.equals(file.getName())) {
            return;
        }
        retarget(file3, file.getName(), str);
    }

    static void rename(File file, String str) throws IOException {
        File file2 = new File(file.getParentFile(), str);
        if (file2.exists() || !file.renameTo(file2)) {
            throw new IOException("rename");
        }
        retarget(file2, file.getName(), str);
    }

    private static void retarget(File file, String str, String str2) throws IOException {
        File file2 = new File(file, "java/plugin/" + str);
        if (file2.isDirectory()) {
            File file3 = new File(file, "java/plugin/" + str2);
            if (!file2.renameTo(file3)) {
                throw new IOException("rename");
            }
            fix(file3, str, str2);
        }
    }

    private static void fix(File file, String str, String str2) throws IOException {
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            return;
        }
        for (File file2 : listFiles) {
            if (file2.isDirectory()) {
                fix(file2, str, str2);
            } else if (file2.getName().endsWith(SuffixConstants.SUFFIX_STRING_java)) {
                String str3 = new String(Builder.readAll(new FileInputStream(file2)), StandardCharsets.UTF_8);
                String replace = str3.replace("package plugin." + str + ";", "package plugin." + str2 + ";");
                if (replace.equals(str3)) {
                    continue;
                } else {
                    Throwable th = null;
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(file2);
                        try {
                            fileOutputStream.write(replace.getBytes(StandardCharsets.UTF_8));
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th = th2;
                            fileOutputStream.close();
                            throw th;
                        }
                    } finally {
                    }
                }
            } else {
                continue;
            }
        }
    }

    private static void copyTree(File file, File file2) throws IOException {
        if (file.isDirectory()) {
            if (!file2.mkdirs()) {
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
                    fileOutputStream.write(Builder.readAll(fileInputStream));
                    fileOutputStream.close();
                    fileInputStream.close();
                } catch (Throwable th2) {
                    fileOutputStream.close();
                    throw th2;
                }
            } catch (Throwable th3) {
                if (0 == 0) {
                    th = th3;
                } else if (null != th3) {
                    th.addSuppressed(th3);
                }
                fileInputStream.close();
                throw th;
            }
        } catch (Throwable th4) {
            if (0 == 0) {
                throw th4;
            }
            if (null != th4) {
                th.addSuppressed(th4);
            }
            throw null;
        }
    }

    static List<File> list(File file) {
        ArrayList arrayList = new ArrayList();
        File[] listFiles = file.listFiles();
        if (listFiles != null) {
            for (File file2 : listFiles) {
                if (file2.isDirectory() && !file2.getName().startsWith(".")) {
                    arrayList.add(file2);
                }
            }
        }
        Collections.sort(arrayList, new Comparator() { // from class: com.app.solarm.PluginLibrary$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = ((File) obj).getName().compareToIgnoreCase(((File) obj2).getName());
                return compareToIgnoreCase;
            }
        });
        return arrayList;
    }
}
