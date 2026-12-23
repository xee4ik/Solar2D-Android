package com.app.solarm;

import com.android.tools.r8.CompilationMode;
import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.Diagnostic;
import com.android.tools.r8.DiagnosticsHandler;
import com.android.tools.r8.OutputMode;
import com.app.solarm.Plugins;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.eclipse.jdt.internal.compiler.batch.Main;
import org.eclipse.jdt.internal.compiler.util.SuffixConstants;
import org.eclipse.jdt.internal.compiler.util.Util;

/* loaded from: classes.dex */
class JavaBuild {
    JavaBuild() {
    }

    /* JADX WARN: Multi-variable type inference failed */
    static List<File> dex(Builder builder, Plugins.Content content) throws Exception {
        ArrayList arrayList = new ArrayList(content.dex);
        if (!content.f1666java.isEmpty() && !builder.javaSources) {
            throw new IOException(L.t("Плагины с исходниками Java собираются только в Solar-Mide", "Plugins with Java sources can only be built in Solar-Mide"));
        }
        if (content.f1666java.isEmpty() && content.jars.isEmpty()) {
            return arrayList;
        }
        ArrayList arrayList2 = new ArrayList();
        char c = 1;
        if (!content.f1666java.isEmpty()) {
            builder.log.line(String.valueOf(L.t("Компиляция Java: файлов ", "Compiling Java, files: ")) + content.f1666java.size());
            File file = new File(builder.work, "classes");
            Plugins.mkdirs(file);
            StringBuilder sb = new StringBuilder(builder.coronaJar.getAbsolutePath());
            for (File file2 : content.jars) {
                sb.append(File.pathSeparator);
                sb.append(file2.getAbsolutePath());
                c = 1;
            }
            String[] strArr = new String[14];
            strArr[0] = "-nowarn";
            strArr[c] = "-proc:none";
            strArr[2] = "-source";
            strArr[3] = "1.8";
            strArr[4] = "-target";
            strArr[5] = "1.8";
            strArr[6] = "-encoding";
            strArr[7] = Util.UTF_8;
            strArr[8] = "-bootclasspath";
            strArr[9] = builder.androidJar.getAbsolutePath();
            strArr[10] = "-classpath";
            strArr[11] = sb.toString();
            strArr[12] = "-d";
            strArr[13] = file.getAbsolutePath();
            ArrayList arrayList3 = new ArrayList(Arrays.asList(strArr));
            Iterator<File> it = content.f1666java.iterator();
            while (it.hasNext()) {
                arrayList3.add(it.next().getAbsolutePath());
            }
            StringWriter stringWriter = new StringWriter();
            PrintWriter printWriter = new PrintWriter(stringWriter);
            boolean compile = new Main(printWriter, printWriter, false, null, null).compile((String[]) arrayList3.toArray(new String[0]));
            printWriter.flush();
            if (!compile) {
                throw new IOException(String.valueOf(L.t("Ошибка в Java:\n", "Java error:\n")) + stringWriter);
            }
            File file3 = new File(builder.work, "own.jar");
            Throwable th = null;
            try {
                ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(file3));
                try {
                    zip(zipOutputStream, file, "");
                    zipOutputStream.close();
                    arrayList2.add(file3);
                } catch (Throwable th2) {
                    zipOutputStream.close();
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
        arrayList2.addAll(content.jars);
        File merge = merge(builder, arrayList2);
        builder.log.line(L.t("Сборка dex...", "Building dex..."));
        File file4 = new File(builder.work, "dex");
        Plugins.mkdirs(file4);
        final StringBuilder sb2 = new StringBuilder();
        D8Command.Builder addClasspathFiles = ((D8Command.Builder) D8Command.builder(new DiagnosticsHandler() { // from class: com.app.solarm.JavaBuild.1
            @Override // com.android.tools.r8.DiagnosticsHandler
            public void info(Diagnostic diagnostic) {
            }

            @Override // com.android.tools.r8.DiagnosticsHandler
            public void warning(Diagnostic diagnostic) {
            }

            @Override // com.android.tools.r8.DiagnosticsHandler
            public void error(Diagnostic diagnostic) {
                StringBuilder sb3 = StringBuilder.this;
                sb3.append(diagnostic.getDiagnosticMessage());
                sb3.append('\n');
            }
        }).setMode(CompilationMode.RELEASE).setMinApiLevel(21).setOutput(file4.toPath(), OutputMode.DexIndexed).addLibraryFiles(builder.androidJar.toPath())).addClasspathFiles(builder.coronaJar.toPath());
        addClasspathFiles.addProgramFiles(merge.toPath());
        try {
            D8.run((D8Command) addClasspathFiles.build());
            File[] listFiles = file4.listFiles();
            if (listFiles != null) {
                Arrays.sort(listFiles);
                for (File file5 : listFiles) {
                    if (file5.getName().endsWith(".dex")) {
                        arrayList.add(file5);
                    }
                }
            }
            return arrayList;
        } catch (Exception e) {
            throw new IOException(String.valueOf(L.t("Ошибка сборки dex:\n", "Dex build error:\n")) + ((Object) sb2) + e, e);
        }
    }

    private static File merge(Builder builder, List<File> list) throws IOException {
        File file = new File(builder.work, "merged.jar");
        HashSet hashSet = new HashSet();
        Throwable th = null;
        try {
            ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(file));
            try {
                Iterator<File> it = list.iterator();
                int i = 0;
                while (it.hasNext()) {
                    try {
                        ZipFile zipFile = new ZipFile(it.next());
                        try {
                            Enumeration<? extends ZipEntry> entries = zipFile.entries();
                            while (entries.hasMoreElements()) {
                                ZipEntry nextElement = entries.nextElement();
                                String name = nextElement.getName();
                                if (name.endsWith(SuffixConstants.SUFFIX_STRING_class) && !name.startsWith("META-INF/") && !name.endsWith("module-info.class")) {
                                    if (hashSet.add(name)) {
                                        zipOutputStream.putNextEntry(new ZipEntry(name));
                                        zipOutputStream.write(Builder.readAll(zipFile.getInputStream(nextElement)));
                                        zipOutputStream.closeEntry();
                                    } else {
                                        i++;
                                    }
                                }
                            }
                            zipFile.close();
                        } catch (Throwable th2) {
                            th = th2;
                            zipFile.close();
                            throw th;
                        }
                    } finally {
                    }
                }
                if (i > 0) {
                    builder.log.line(String.valueOf(L.t("Пропущено повторяющихся классов: ", "Duplicate classes skipped: ")) + i);
                }
                return file;
            } finally {
                zipOutputStream.close();
            }
        } finally {
        }
    }

    private static void zip(ZipOutputStream zipOutputStream, File file, String str) throws IOException {
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            return;
        }
        for (File file2 : listFiles) {
            if (file2.isDirectory()) {
                zip(zipOutputStream, file2, String.valueOf(str) + file2.getName() + "/");
            } else {
                zipOutputStream.putNextEntry(new ZipEntry(String.valueOf(str) + file2.getName()));
                zipOutputStream.write(Builder.readAll(new FileInputStream(file2)));
                zipOutputStream.closeEntry();
            }
        }
    }
}
