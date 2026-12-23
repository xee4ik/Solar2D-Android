package com.app.solarm;

import android.hardware.Camera;
import android.security.KeyChain;
import android.security.keystore.KeyProperties;
import com.android.apksig.ApkSigner;
import com.android.apksig.apk.ApkUtils;
import com.app.solarm.Plugins;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.zhuoweizhang.chromosphere.CommandMain;
import org.eclipse.jdt.internal.compiler.util.Util;

/* loaded from: classes.dex */
public class Builder {
    public File androidJar;
    public String appName;
    public File cert;
    public File coronaJar;
    private List<File> dexFiles;
    public File key;
    public boolean landscape;
    public Log log;
    public File lua;
    public File luac;
    public File output;
    public String packageName;
    private Plugins.Content plugins;
    public File project;
    public File reader;
    public IconScaler scaler;
    public List<X509Certificate> signChain;
    public PrivateKey signKey;
    public File template;
    public int versionCode;
    public String versionName;
    public File work;
    public boolean javaSources = false;
    private final List<String[]> scripts = new ArrayList();
    private final Map<String, File> assets = new TreeMap();
    private final Set<String> permissions = new LinkedHashSet();
    private Settings settings = new Settings();

    public interface IconScaler {
        byte[] scale(File file, int i) throws IOException;
    }

    public interface Log {
        void line(String str);
    }

    public static void language(boolean z) {
        L.en = z;
    }

    public void build() throws Exception {
        if (!new File(this.project, "main.lua").isFile()) {
            throw new IOException(L.t("В корне папки нет main.lua", "No main.lua in the folder root"));
        }
        delete(this.work);
        File file = new File(this.work, "lua");
        if (!file.mkdirs()) {
            throw new IOException(L.t("Не удалось создать временную папку", "Could not create a temporary folder"));
        }
        this.permissions.clear();
        File file2 = new File(this.project, "build.settings");
        Settings readSettings = file2.isFile() ? readSettings(file2) : new Settings();
        this.settings = readSettings;
        for (Map.Entry<String, String> entry : readSettings.plugins().entrySet()) {
            Plugins.download(this, entry.getKey(), entry.getValue());
        }
        Settings settings = this.settings;
        this.permissions.addAll(Settings.strings(settings.table(settings.root, "android", false).get("usesPermissions")));
        this.scripts.clear();
        this.assets.clear();
        scan(this.project, "");
        Plugins.Content collect = Plugins.collect(this);
        this.plugins = collect;
        this.permissions.addAll(collect.permissions);
        for (Map.Entry<String, File> entry2 : this.plugins.lua.entrySet()) {
            this.scripts.add(new String[]{entry2.getValue().getAbsolutePath(), entry2.getKey()});
        }
        for (Map.Entry<String, File> entry3 : this.plugins.assets.entrySet()) {
            if (!this.assets.containsKey(entry3.getKey())) {
                this.assets.a(entry3.getKey(), entry3.getValue());
            }
        }
        this.dexFiles = JavaBuild.dex(this, this.plugins);
        this.log.line(String.valueOf(L.t("Компиляция Lua: файлов ", "Compiling Lua, files: ")) + this.scripts.size());
        HashSet hashSet = new HashSet();
        for (String[] strArr : this.scripts) {
            if (!hashSet.add(strArr[1])) {
                throw new IOException(String.valueOf(L.t("Два Lua-файла с одним именем: ", "Two Lua files with the same name: ")) + strArr[1]);
            }
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add("b");
        File file3 = new File(this.work, "resource.car");
        arrayList.add(file3.getAbsolutePath());
        for (String[] strArr2 : this.scripts) {
            File file4 = new File(file, strArr2[1]);
            compile(strArr2[0], file4);
            arrayList.add(file4.getAbsolutePath());
        }
        CommandMain.main((String[]) arrayList.toArray(new String[0]));
        if (!file3.isFile()) {
            throw new IOException(L.t("Не удалось создать resource.car", "Could not create resource.car"));
        }
        this.log.line(L.t("Упаковка APK...", "Packing APK..."));
        File file5 = new File(this.work, "unsigned.apk");
        pack(file5, file3);
        this.log.line(L.t("Подпись...", "Signing..."));
        File parentFile = this.output.getParentFile();
        if (!parentFile.isDirectory() && !parentFile.mkdirs()) {
            throw new IOException(String.valueOf(L.t("Не удалось создать ", "Could not create ")) + parentFile);
        }
        sign(file5, this.output);
        delete(this.work);
        this.log.line(String.valueOf(L.t("Готово: ", "Done: ")) + this.output.getAbsolutePath());
    }

    private void scan(File file, String str) throws IOException {
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            throw new IOException(String.valueOf(L.t("Нет доступа к папке ", "No access to folder ")) + file);
        }
        Arrays.sort(listFiles);
        for (File file2 : listFiles) {
            String name = file2.getName();
            String lowerCase = name.toLowerCase(Locale.ROOT);
            if (!name.startsWith(".") && !name.startsWith("__") && (!file2.isDirectory() || !str.isEmpty() || !name.equals("_plugins_"))) {
                if (file2.isDirectory()) {
                    scan(file2, String.valueOf(str) + name + "/");
                } else {
                    if (!str.isEmpty() || (!name.equals("main.lua") && !name.equals("build.settings"))) {
                        if (this.settings.excluded(String.valueOf(str) + name)) {
                        }
                    }
                    if (lowerCase.endsWith(".lua")) {
                        this.scripts.add(new String[]{file2.getAbsolutePath(), String.valueOf((String.valueOf(str) + name.substring(0, name.length() - 4)).replace('/', '.')) + ".lu"});
                    } else if (name.equals("build.settings") && str.isEmpty()) {
                        this.scripts.add(new String[]{file2.getAbsolutePath(), name});
                    } else if (!lowerCase.endsWith(".apk") && !lowerCase.endsWith(".aab") && !name.equals(ApkUtils.ANDROID_MANIFEST_ZIP_ENTRY_NAME)) {
                        this.assets.a("assets/" + str + name, file2);
                    }
                }
            }
        }
    }

    Settings readSettings(File file) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(this.lua.getAbsolutePath(), this.reader.getAbsolutePath(), "dump", file.getAbsolutePath());
        processBuilder.redirectErrorStream(true);
        Process start = processBuilder.start();
        byte[] readAll = readAll(start.getInputStream());
        if (start.waitFor() != 0) {
            throw new IOException(String.valueOf(L.t("Ошибка в ", "Error in ")) + file.getName() + ":\n" + new String(readAll, Util.UTF_8));
        }
        return Settings.parse(readAll);
    }

    List<String[]> readLua(String str, File file) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(this.lua.getAbsolutePath(), this.reader.getAbsolutePath(), str, file.getAbsolutePath());
        processBuilder.redirectErrorStream(true);
        Process start = processBuilder.start();
        String str2 = new String(readAll(start.getInputStream()), Util.UTF_8);
        if (start.waitFor() != 0) {
            throw new IOException(String.valueOf(L.t("Ошибка в ", "Error in ")) + file.getName() + ":\n" + str2);
        }
        ArrayList arrayList = new ArrayList();
        for (String str3 : str2.split("\n")) {
            String[] split = str3.trim().split("\t");
            if (split.length > 1) {
                arrayList.add(split);
            }
        }
        return arrayList;
    }

    private void compile(String str, File file) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(this.luac.getAbsolutePath(), "-s", "-o", file.getAbsolutePath(), str);
        processBuilder.redirectErrorStream(true);
        Process start = processBuilder.start();
        String trim = new String(readAll(start.getInputStream()), Util.UTF_8).trim();
        if (start.waitFor() == 0 && file.isFile()) {
            return;
        }
        throw new IOException(String.valueOf(L.t("Ошибка в Lua:\n", "Lua error:\n")) + trim);
    }

    private void pack(File file, File file2) throws Exception {
        Throwable th;
        Object obj;
        File file3 = new File(this.project, "icon.png");
        if (!file3.isFile()) {
            file3 = new File(this.project, "Icon.png");
        }
        try {
            ZipFile zipFile = new ZipFile(this.template);
            try {
                AlignedZip alignedZip = new AlignedZip(new FileOutputStream(file));
                try {
                    Enumeration<? extends ZipEntry> entries = zipFile.entries();
                    while (entries.hasMoreElements()) {
                        ZipEntry nextElement = entries.nextElement();
                        String name = nextElement.getName();
                        if (!nextElement.isDirectory()) {
                            byte[] readAll = readAll(zipFile.getInputStream(nextElement));
                            if (name.equals(ApkUtils.ANDROID_MANIFEST_ZIP_ENTRY_NAME)) {
                                obj = "resources.arsc";
                                readAll = Patcher.permissions(Patcher.manifest(readAll, this.packageName, this.appName, this.versionName, this.versionCode, this.landscape ? 6 : this.settings.screenOrientation(), this.landscape || this.settings.defaultSide().startsWith(Camera.Parameters.SCENE_MODE_LANDSCAPE)), this.permissions, this.packageName);
                            } else {
                                obj = "resources.arsc";
                                if (name.equals(obj)) {
                                    readAll = Patcher.resources(readAll, this.packageName);
                                } else if (file3.isFile() && name.startsWith("res/mipmap") && name.endsWith(".png")) {
                                    readAll = this.scaler.scale(file3, iconSize(name));
                                }
                            }
                            alignedZip.put(name, readAll, name.equals(obj) || isMedia(name));
                        }
                    }
                    for (int i = 0; i < this.dexFiles.size(); i++) {
                        alignedZip.put("classes" + (i + 2) + ".dex", readAll(new FileInputStream(this.dexFiles.get(i))), false);
                    }
                    for (Map.Entry<String, File> entry : this.plugins.libs.entrySet()) {
                        if (zipFile.getEntry(entry.getKey()) == null) {
                            alignedZip.put(entry.getKey(), readAll(new FileInputStream(entry.getValue())), false);
                        }
                    }
                    alignedZip.put("assets/resource.car", readAll(new FileInputStream(file2)), false);
                    for (Map.Entry<String, File> entry2 : this.assets.entrySet()) {
                        alignedZip.put(entry2.getKey(), readAll(new FileInputStream(entry2.getValue())), isMedia(entry2.getKey()));
                    }
                    alignedZip.close();
                    zipFile.close();
                } catch (Throwable th2) {
                    th = th2;
                    try {
                        alignedZip.close();
                        throw th;
                    } catch (Throwable th3) {
                        th = th3;
                        if (th == null) {
                            th = th;
                        } else if (th != th) {
                            try {
                                th.addSuppressed(th);
                            } catch (Throwable th4) {
                                th = th4;
                                if (th == null) {
                                    throw th;
                                }
                                if (th == th) {
                                    throw th;
                                }
                                th.addSuppressed(th);
                                throw th;
                            }
                        }
                        zipFile.close();
                        throw th;
                    }
                }
            } catch (Throwable th5) {
                th = th5;
                th = null;
            }
        } catch (Throwable th6) {
            th = th6;
            th = null;
        }
    }

    private static int iconSize(String str) {
        if (str.contains("xxxhdpi")) {
            return 192;
        }
        if (str.contains("xxhdpi")) {
            return 144;
        }
        if (str.contains("xhdpi")) {
            return 96;
        }
        if (str.contains("hdpi")) {
            return 72;
        }
        return str.contains("mdpi") ? 48 : 36;
    }

    private static boolean isMedia(String str) {
        return str.toLowerCase(Locale.ROOT).matches(".*\\.(png|jpg|jpeg|mp3|ogg|wav|m4a|aac|mp4|3gp|m4v|ttf|otf)");
    }

    private void sign(File file, File file2) throws Exception {
        List<X509Certificate> list;
        PrivateKey privateKey = this.signKey;
        if (privateKey != null) {
            list = this.signChain;
        } else {
            privateKey = KeyFactory.getInstance(KeyProperties.KEY_ALGORITHM_RSA).generatePrivate(new PKCS8EncodedKeySpec(readAll(new FileInputStream(this.key))));
            try {
                FileInputStream fileInputStream = new FileInputStream(this.cert);
                try {
                    List<X509Certificate> singletonList = Collections.singletonList((X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(fileInputStream));
                    fileInputStream.close();
                    list = singletonList;
                } catch (Throwable th) {
                    fileInputStream.close();
                    throw th;
                }
            } finally {
            }
        }
        new ApkSigner.Builder((List<ApkSigner.SignerConfig>) Collections.singletonList(new ApkSigner.SignerConfig.Builder(KeyChain.EXTRA_CERTIFICATE, privateKey, list).build())).setInputApk(file).setOutputApk(file2).setMinSdkVersion(21).setV1SigningEnabled(true).setV2SigningEnabled(true).build().sign();
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x002c  */
    /* JADX WARN: Removed duplicated region for block: B:22:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static byte[] readAll(java.io.InputStream r4) throws java.io.IOException {
        /*
            java.io.ByteArrayOutputStream r0 = new java.io.ByteArrayOutputStream     // Catch: java.lang.Throwable -> L22
            r0.<init>()     // Catch: java.lang.Throwable -> L22
            r1 = 65536(0x10000, float:9.1835E-41)
            byte[] r1 = new byte[r1]     // Catch: java.lang.Throwable -> L22
        L9:
            int r2 = r4.read(r1)     // Catch: java.lang.Throwable -> L22
            if (r2 > 0) goto L1d
            byte[] r0 = r0.toByteArray()     // Catch: java.lang.Throwable -> L22
            if (r4 == 0) goto L1c
            r4.close()     // Catch: java.lang.Throwable -> L19
            goto L1c
        L19:
            r4 = move-exception
            r0 = 0
            goto L2a
        L1c:
            return r0
        L1d:
            r3 = 0
            r0.write(r1, r3, r2)     // Catch: java.lang.Throwable -> L22
            goto L9
        L22:
            r0 = move-exception
            if (r4 == 0) goto L28
            r4.close()     // Catch: java.lang.Throwable -> L29
        L28:
            throw r0     // Catch: java.lang.Throwable -> L29
        L29:
            r4 = move-exception
        L2a:
            if (r0 == 0) goto L32
            if (r0 == r4) goto L31
            r0.addSuppressed(r4)
        L31:
            r4 = r0
        L32:
            throw r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.Builder.readAll(java.io.InputStream):byte[]");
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
