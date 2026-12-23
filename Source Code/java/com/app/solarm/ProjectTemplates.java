package com.app.solarm;

import android.hardware.Camera;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

/* loaded from: classes.dex */
class ProjectTemplates {

    interface Opener {
        InputStream open(String str) throws IOException;
    }

    ProjectTemplates() {
    }

    static void create(File file, Opener opener) throws IOException {
        if (!file.mkdirs()) {
            throw new IOException(file.getPath());
        }
        write(new File(file, "config.lua"), "application =\n{\n    content =\n    {\n        width = 320,\n        height = 480,\n        scale = \"letterbox\",\n    },\n}\n");
        Settings settings = new Settings();
        Map<Object, Object> table = settings.table(settings.root, MediaStore.MediaColumns.ORIENTATION, true);
        table.a("default", Camera.Parameters.SCENE_MODE_PORTRAIT);
        Settings.putList(table, "supported", Arrays.asList(Camera.Parameters.SCENE_MODE_PORTRAIT));
        write(new File(file, "build.settings"), settings.toLua());
        Throwable th = null;
        try {
            InputStream open = opener.open("blank.lua");
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "main.lua"));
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

    private static void write(File file, String str) throws IOException {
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
}
