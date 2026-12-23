package com.app.solarm;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.Pack200;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.eclipse.jdt.internal.compiler.util.SuffixConstants;
import org.eclipse.jdt.internal.compiler.util.Util;
import org.eclipse.jdt.internal.core.ExternalJavaProject;
import org.eclipse.jdt.internal.core.JavadocConstants;

/* loaded from: classes.dex */
class Plugins {
    private static final String CATALOG = "https://raw.githubusercontent.com/solar2d/plugins.solar2d.com/master/plugins/";
    static final String DIR = "_plugins_";
    private static final String MARK = ".downloaded";

    Plugins() {
    }

    static class Content {
        final Map<String, File> lua = new TreeMap();
        final Map<String, File> assets = new TreeMap();
        final Map<String, File> libs = new TreeMap();
        final List<File> jars = new ArrayList();
        final List<File> dex = new ArrayList();

        /* renamed from: java, reason: collision with root package name */
        final List<File> f1666java = new ArrayList();
        final Set<String> permissions = new LinkedHashSet();

        Content() {
        }
    }

    static void download(Builder builder, String str, String str2) throws Exception {
        if (!str.matches("[A-Za-z0-9_.\\-]+") || str.startsWith(".")) {
            throw new IOException(String.valueOf(L.t("Странное имя плагина: ", "Strange plugin name: ")) + str);
        }
        File file = new File(new File(builder.project, DIR), str);
        if (file.isDirectory()) {
            return;
        }
        if (!str2.matches("[A-Za-z0-9_.\\-]+")) {
            throw new IOException(String.valueOf(L.t("У плагина ", "Plugin ")) + str + L.t(" не указан publisherId, и в ", " has no publisherId, and it is not in ") + DIR + L.t(" его нет", ""));
        }
        builder.log.line(String.valueOf(L.t("Скачиваю ", "Downloading ")) + str + " (" + str2 + ")...");
        try {
            String str3 = new String(fetch(CATALOG + str2 + "_" + str + ".json"), Util.UTF_8);
            String text = text(str3, "ghAccount");
            String text2 = text(str3, Pack200.Packer.LATEST);
            TreeMap treeMap = new TreeMap();
            Matcher matcher = Pattern.compile("\"([0-9]{4}\\.[0-9]+)\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(str3);
            while (matcher.find()) {
                ArrayList arrayList = new ArrayList();
                Matcher matcher2 = Pattern.compile("\"([^\"]+)\"").matcher(matcher.group(2));
                while (matcher2.find()) {
                    if (matcher2.group(1).equals("android") || matcher2.group(1).startsWith("lua")) {
                        arrayList.add(matcher2.group(1));
                    }
                }
                if (!arrayList.isEmpty()) {
                    treeMap.a(matcher.group(1), arrayList);
                }
            }
            if (treeMap.isEmpty()) {
                throw new IOException(String.valueOf(L.t("Плагин ", "Plugin ")) + str + L.t(" не поддерживает Android", " does not support Android"));
            }
            File file2 = new File(file.getParentFile(), "." + str + ".part");
            Builder.delete(file2);
            mkdirs(file2);
            Iterator it = ((List) treeMap.lastEntry().getValue()).iterator();
            while (it.hasNext()) {
                untar(new GZIPInputStream(new ByteArrayInputStream(fetch("https://github.com/" + text + "/" + str2 + "-" + str + "/releases/download/" + text2 + "/" + ((String) treeMap.lastKey()) + "-" + ((String) it.next()) + ".tgz"))), file2);
            }
            try {
                FileWriter fileWriter = new FileWriter(new File(file2, MARK));
                try {
                    fileWriter.write(String.valueOf(str2) + ExternalJavaProject.EXTERNAL_PROJECT_NAME + text2 + ExternalJavaProject.EXTERNAL_PROJECT_NAME + ((String) treeMap.lastKey()) + "\n");
                    fileWriter.close();
                    if (file2.renameTo(file)) {
                        return;
                    }
                    throw new IOException(String.valueOf(L.t("Не удалось сохранить плагин ", "Could not save plugin ")) + str);
                } catch (Throwable th) {
                    fileWriter.close();
                    throw th;
                }
            } finally {
            }
        } catch (FileNotFoundException unused) {
            throw new IOException(String.valueOf(L.t("Плагина ", "Plugin ")) + str + " (" + str2 + L.t(") нет в бесплатном каталоге Solar2D", ") is not in the free Solar2D directory"));
        }
    }

    private static String text(String str, String str2) throws IOException {
        Matcher matcher = Pattern.compile(JavadocConstants.ANCHOR_PREFIX_END + str2 + "\"\\s*:\\s*\"([A-Za-z0-9_.\\-]+)\"").matcher(str);
        if (!matcher.find()) {
            throw new IOException(String.valueOf(L.t("В каталоге нет поля ", "Missing field in the directory: ")) + str2);
        }
        return matcher.group(1);
    }

    private static byte[] fetch(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(20000);
        httpURLConnection.setReadTimeout(60000);
        try {
            if (httpURLConnection.getResponseCode() == 404) {
                throw new FileNotFoundException(str);
            }
            if (httpURLConnection.getResponseCode() != 200) {
                throw new IOException(String.valueOf(L.t("Ошибка ", "Error ")) + httpURLConnection.getResponseCode() + ": " + str);
            }
            return Builder.readAll(httpURLConnection.getInputStream());
        } catch (UnknownHostException unused) {
            throw new IOException(L.t("Нет интернета, а плагин ещё не скачан", "No internet, and the plugin is not downloaded yet"));
        }
    }

    private static void untar(InputStream inputStream, File file) throws IOException {
        String str;
        Throwable th = null;
        try {
            DataInputStream dataInputStream = new DataInputStream(inputStream);
            try {
                byte[] bArr = new byte[512];
                String str2 = null;
                while (true) {
                    try {
                        dataInputStream.readFully(bArr);
                        if (bArr[0] == 0) {
                            return;
                        }
                        String cString = cString(bArr, 0, 100);
                        String cString2 = cString(bArr, 345, 155);
                        if (!cString2.isEmpty() && cString(bArr, 257, 6).startsWith("ustar")) {
                            cString = String.valueOf(cString2) + "/" + cString;
                        }
                        String trim = cString(bArr, 124, 12).trim();
                        int parseInt = trim.isEmpty() ? 0 : Integer.parseInt(trim, 8);
                        byte[] bArr2 = new byte[parseInt];
                        dataInputStream.readFully(bArr2);
                        dataInputStream.readFully(new byte[(512 - (parseInt % 512)) % 512]);
                        char c = (char) bArr[156];
                        if (c == 'L') {
                            str2 = cString(bArr2, 0, parseInt);
                        } else {
                            if (str2 != null) {
                                str = null;
                            } else {
                                str = str2;
                                str2 = cString;
                            }
                            if (c == '0' || c == 0) {
                                File safe = safe(file, str2);
                                mkdirs(safe.getParentFile());
                                try {
                                    FileOutputStream fileOutputStream = new FileOutputStream(safe);
                                    try {
                                        fileOutputStream.write(bArr2);
                                        fileOutputStream.close();
                                    } catch (Throwable th2) {
                                        th = th2;
                                        fileOutputStream.close();
                                        throw th;
                                    }
                                } catch (Throwable th3) {
                                }
                            }
                            str2 = str;
                        }
                    } catch (EOFException unused) {
                        return;
                    }
                }
            } finally {
                dataInputStream.close();
            }
        } finally {
            if (th == null) {
                throw th3;
            }
            if (th != th3) {
                th.addSuppressed(th3);
            }
            Throwable th4 = th;
        }
    }

    private static String cString(byte[] bArr, int i, int i2) throws IOException {
        int i3 = i;
        while (i3 < i + i2 && bArr[i3] != 0) {
            i3++;
        }
        return new String(bArr, i, i3 - i, Util.UTF_8);
    }

    private static File safe(File file, String str) throws IOException {
        File file2 = new File(file, str);
        if (file2.getCanonicalPath().startsWith(String.valueOf(file.getCanonicalPath()) + File.separator)) {
            return file2;
        }
        throw new IOException(String.valueOf(L.t("Опасный путь в архиве: ", "Unsafe path in the archive: ")) + str);
    }

    static void mkdirs(File file) throws IOException {
        if (file.isDirectory() || file.mkdirs()) {
            return;
        }
        throw new IOException(String.valueOf(L.t("Не удалось создать ", "Could not create ")) + file);
    }

    static Content collect(Builder builder) throws Exception {
        Builder builder2 = builder;
        Content content = new Content();
        File[] listFiles = new File(builder2.project, DIR).listFiles();
        if (listFiles == null) {
            return content;
        }
        Arrays.sort(listFiles);
        int length = listFiles.length;
        int i = 0;
        int i2 = 0;
        while (i2 < length) {
            File file = listFiles[i2];
            if (file.isDirectory() && !file.getName().startsWith(".")) {
                builder2.log.line(String.valueOf(L.t("Плагин: ", "Plugin: ")) + file.getName());
                File file2 = new File(file, "metadata.lua");
                if (file2.isFile()) {
                    for (String[] strArr : builder2.readLua("metadata", file2)) {
                        if (strArr[i].equals("U")) {
                            content.permissions.add(strArr[1]);
                        }
                        if (strArr[i].equals("W")) {
                            builder2.log.line(L.t("  ВНИМАНИЕ: плагину нужны записи в манифесте, они не добавляются", "  WARNING: the plugin needs manifest entries, they are not added"));
                        }
                    }
                }
                if (new File(file, "corona.gradle").isFile()) {
                    builder2.log.line(L.t("  ВНИМАНИЕ: у плагина есть зависимости Gradle, они не скачиваются", "  WARNING: the plugin has Gradle dependencies, they are not downloaded"));
                }
                File[] listFiles2 = file.listFiles();
                if (listFiles2 != null) {
                    Arrays.sort(listFiles2);
                    int length2 = listFiles2.length;
                    for (int i3 = i; i3 < length2; i3++) {
                        File file3 = listFiles2[i3];
                        String name = file3.getName();
                        if (file3.isFile() && name.endsWith(".jar")) {
                            content.jars.add(file3);
                        }
                        if (file3.isFile() && name.endsWith(".aar")) {
                            aar(builder2, content, file3);
                        }
                        if (file3.isDirectory()) {
                            if (name.equals("lua") || name.equals("lua_51")) {
                                for (Map.Entry<String, File> entry : walk(file3, "").entrySet()) {
                                    String key = entry.getKey();
                                    if (key.endsWith(".lua")) {
                                        content.lua.a(String.valueOf(key.substring(0, key.length() - 4).replace('/', '.')) + ".lu", entry.getValue());
                                        builder2 = builder;
                                        listFiles = listFiles;
                                        content = content;
                                    } else {
                                        builder2 = builder;
                                    }
                                }
                            }
                            if (name.equals("dex")) {
                                for (File file4 : walk(file3, "").values()) {
                                    if (file4.getName().endsWith(".dex")) {
                                        content.dex.add(file4);
                                    }
                                }
                            }
                            if (name.equals(SuffixConstants.EXTENSION_java)) {
                                for (File file5 : walk(file3, "").values()) {
                                    if (file5.getName().endsWith(SuffixConstants.SUFFIX_STRING_java)) {
                                        content.f1666java.add(file5);
                                    }
                                }
                            }
                            if (name.equals("libs")) {
                                for (File file6 : walk(file3, "").values()) {
                                    if (file6.getName().endsWith(".jar")) {
                                        content.jars.add(file6);
                                    }
                                }
                            }
                            if (name.equals("jniLibs")) {
                                for (Map.Entry<String, File> entry2 : walk(file3, "").entrySet()) {
                                    addLib(content, entry2.getKey(), entry2.getValue());
                                }
                            }
                            if (name.equals("assets")) {
                                for (Map.Entry<String, File> entry3 : walk(file3, "").entrySet()) {
                                    content.assets.a("assets/" + entry3.getKey(), entry3.getValue());
                                }
                            }
                        }
                    }
                }
            }
            i2++;
            builder2 = builder;
            listFiles = listFiles;
            content = content;
            i = 0;
        }
        return content;
    }

    private static void addLib(Content content, String str, File file) {
        if ((str.startsWith("arm64-v8a/") || str.startsWith("armeabi-v7a/")) && str.endsWith(".so")) {
            content.libs.a("lib/" + str, file);
        }
    }

    private static void aar(Builder builder, Content content, File file) throws IOException {
        File file2 = new File(builder.work, "aar/" + file.getParentFile().getName() + "-" + file.getName());
        Throwable th = null;
        try {
            ZipFile zipFile = new ZipFile(file);
            try {
                Enumeration<? extends ZipEntry> entries = zipFile.entries();
                boolean z = false;
                while (entries.hasMoreElements()) {
                    ZipEntry nextElement = entries.nextElement();
                    String name = nextElement.getName();
                    if (!nextElement.isDirectory()) {
                        boolean z2 = true;
                        if (name.startsWith("res/")) {
                            z = true;
                        }
                        if (!name.equals("classes.jar") && (!name.startsWith("libs/") || !name.endsWith(".jar"))) {
                            z2 = false;
                        }
                        if (z2 || name.startsWith("jni/") || name.startsWith("assets/")) {
                            File safe = safe(file2, name);
                            mkdirs(safe.getParentFile());
                            try {
                                FileOutputStream fileOutputStream = new FileOutputStream(safe);
                                try {
                                    fileOutputStream.write(Builder.readAll(zipFile.getInputStream(nextElement)));
                                    fileOutputStream.close();
                                    if (z2) {
                                        content.jars.add(safe);
                                    } else if (name.startsWith("jni/")) {
                                        addLib(content, name.substring(4), safe);
                                    } else {
                                        content.assets.a(name, safe);
                                    }
                                } catch (Throwable th2) {
                                    th = th2;
                                    fileOutputStream.close();
                                    throw th;
                                }
                            } finally {
                            }
                        }
                    }
                }
                if (z) {
                    builder.log.line(String.valueOf(L.t("  ВНИМАНИЕ: в ", "  WARNING: ")) + file.getName() + L.t(" есть ресурсы res/, они не добавляются", " contains res/ resources, they are not added"));
                }
            } finally {
                zipFile.close();
            }
        } finally {
        }
    }

    private static Map<String, File> walk(File file, String str) {
        TreeMap treeMap = new TreeMap();
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            return treeMap;
        }
        for (File file2 : listFiles) {
            if (file2.isDirectory()) {
                treeMap.putAll(walk(file2, String.valueOf(str) + file2.getName() + "/"));
            } else {
                treeMap.a(String.valueOf(str) + file2.getName(), file2);
            }
        }
        return treeMap;
    }
}
