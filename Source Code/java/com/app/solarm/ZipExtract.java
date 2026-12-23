package com.app.solarm;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import org.eclipse.jdt.internal.core.JavaElement;

/* loaded from: classes.dex */
class ZipExtract {

    interface Progress {
        void step(int i, int i2);
    }

    ZipExtract() {
    }

    static class Plan {
        int entries;
        final List<String> replaced = new ArrayList();

        Plan() {
        }
    }

    private static ZipFile open(File file) throws IOException {
        try {
            return new ZipFile(file);
        } catch (IllegalArgumentException | ZipException e) {
            try {
                return new ZipFile(file, Charset.forName("IBM866"));
            } catch (Throwable unused) {
                if (e instanceof IOException) {
                    throw ((IOException) e);
                }
                throw new IOException(L.t("Не удалось прочитать имена файлов в архиве", "Could not read the file names in the archive"));
            }
        }
    }

    private static String clean(String str) {
        String replace = str.replace(JavaElement.JEM_ESCAPE, '/');
        while (replace.startsWith("/")) {
            replace = replace.substring(1);
        }
        return replace;
    }

    private static File resolve(File file, String str) throws IOException {
        String clean = clean(str);
        if (clean.isEmpty()) {
            return null;
        }
        File file2 = new File(file, clean);
        if ((String.valueOf(file2.getCanonicalPath()) + File.separator).startsWith(String.valueOf(file.getCanonicalPath()) + File.separator)) {
            return file2;
        }
        throw new IOException(String.valueOf(L.t("Небезопасный путь в архиве: ", "Unsafe path in the archive: ")) + str);
    }

    static Plan plan(File file, File file2, String str) throws IOException {
        Plan plan = new Plan();
        try {
            ZipFile open = open(file);
            try {
                Enumeration<? extends ZipEntry> entries = open.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry nextElement = entries.nextElement();
                    File resolve = resolve(file2, nextElement.getName());
                    if (resolve != null) {
                        plan.entries++;
                        String str2 = String.valueOf(str) + clean(nextElement.getName());
                        if (nextElement.isDirectory()) {
                            if (resolve.exists() && !resolve.isDirectory()) {
                                plan.replaced.add(str2);
                            }
                        } else if (resolve.isDirectory()) {
                            plan.replaced.add(String.valueOf(str2) + "/");
                        } else if (resolve.isFile() && !resolve.getCanonicalFile().equals(file.getCanonicalFile())) {
                            plan.replaced.add(str2);
                        }
                    }
                }
                if (open != null) {
                    open.close();
                }
                return plan;
            } finally {
            }
        } finally {
        }
    }

    static int extract(File file, File file2, Progress progress) throws IOException {
        Throwable th;
        Throwable th2;
        if (!file2.isDirectory() && !file2.mkdirs()) {
            throw new IOException(String.valueOf(L.t("Не удалось создать папку ", "Could not create the folder ")) + file2.getName());
        }
        try {
            ZipFile open = open(file);
            try {
                int size = open.size();
                byte[] bArr = new byte[65536];
                Enumeration<? extends ZipEntry> entries = open.entries();
                int i = 0;
                int i2 = 0;
                while (entries.hasMoreElements()) {
                    ZipEntry nextElement = entries.nextElement();
                    File resolve = resolve(file2, nextElement.getName());
                    i2++;
                    if (progress != null) {
                        progress.step(i2, size);
                    }
                    if (resolve != null) {
                        if (nextElement.isDirectory()) {
                            if (resolve.exists() && !resolve.isDirectory()) {
                                MainActivity.delete(resolve);
                            }
                            if (!resolve.isDirectory() && !resolve.mkdirs()) {
                                throw new IOException(String.valueOf(L.t("Не удалось создать папку ", "Could not create the folder ")) + resolve.getName());
                            }
                        } else if (!resolve.getCanonicalFile().equals(file.getCanonicalFile())) {
                            if (resolve.isDirectory()) {
                                MainActivity.delete(resolve);
                            }
                            File parentFile = resolve.getParentFile();
                            if (parentFile != null && !parentFile.isDirectory() && !parentFile.mkdirs()) {
                                throw new IOException(String.valueOf(L.t("Не удалось создать папку ", "Could not create the folder ")) + parentFile.getName());
                            }
                            try {
                                InputStream inputStream = open.getInputStream(nextElement);
                                try {
                                    FileOutputStream fileOutputStream = new FileOutputStream(resolve);
                                    while (true) {
                                        try {
                                            int read = inputStream.read(bArr);
                                            if (read <= 0) {
                                                break;
                                            }
                                            fileOutputStream.write(bArr, 0, read);
                                        } catch (Throwable th3) {
                                            th2 = th3;
                                            try {
                                                fileOutputStream.close();
                                                throw th2;
                                            } catch (Throwable th4) {
                                                th = th4;
                                                if (th2 == null) {
                                                    th2 = th;
                                                } else if (th2 != th) {
                                                    try {
                                                        th2.addSuppressed(th);
                                                    } catch (Throwable th5) {
                                                        th = th5;
                                                        if (th2 == null) {
                                                            throw th;
                                                        }
                                                        if (th2 == th) {
                                                            throw th2;
                                                        }
                                                        th2.addSuppressed(th);
                                                        throw th2;
                                                    }
                                                }
                                                if (inputStream == null) {
                                                    throw th2;
                                                }
                                                inputStream.close();
                                                throw th2;
                                            }
                                        }
                                    }
                                    fileOutputStream.close();
                                    if (inputStream != null) {
                                        inputStream.close();
                                    }
                                    if (nextElement.getTime() > 0) {
                                        resolve.setLastModified(nextElement.getTime());
                                    }
                                    i++;
                                } catch (Throwable th6) {
                                    th = th6;
                                    th2 = null;
                                }
                            } catch (Throwable th7) {
                                th = th7;
                                th2 = null;
                            }
                        }
                    }
                }
                if (open != null) {
                    open.close();
                }
                return i;
            } catch (Throwable th8) {
                th = th8;
                if (open == null) {
                    throw th;
                }
                try {
                    open.close();
                    throw th;
                } catch (Throwable th9) {
                    th = th9;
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
        } catch (Throwable th10) {
            th = th10;
            th = null;
        }
    }
}
