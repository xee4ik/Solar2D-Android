package com.app.solarm;

import android.hardware.Camera;
import android.provider.MediaStore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import org.eclipse.jdt.internal.core.ExternalJavaProject;
import org.eclipse.jdt.internal.core.JavaElement;

/* loaded from: classes.dex */
class Settings {
    private static final String MARK = "SOLARM1\n";
    boolean extraGlobals;
    Map<Object, Object> root = new LinkedHashMap();
    boolean unsupported;
    static final String[] SIDES = {Camera.Parameters.SCENE_MODE_PORTRAIT, "portraitUpsideDown", "landscapeRight", "landscapeLeft"};
    private static final List<String> ORDER = Arrays.asList(MediaStore.MediaColumns.ORIENTATION, "default", "supported", "plugins", "publisherId", "excludeFiles", "all", "android", "iphone", "usesPermissions");

    Settings() {
    }

    static class Num {
        final String text;

        Num(String str) {
            this.text = str;
        }
    }

    static Settings parse(byte[] bArr) throws IOException {
        byte[] bytes = MARK.getBytes(StandardCharsets.UTF_8);
        int i = -1;
        for (int i2 = 0; bytes.length + i2 <= bArr.length && i < 0; i2++) {
            if (Arrays.equals(Arrays.copyOfRange(bArr, i2, bytes.length + i2), bytes)) {
                i = bytes.length + i2;
            }
        }
        if (i < 0) {
            throw new IOException(new String(bArr, StandardCharsets.UTF_8));
        }
        Settings settings = new Settings();
        int[] iArr = {i};
        iArr[0] = i + 1;
        settings.extraGlobals = bArr[i] == 49;
        Object read = settings.read(bArr, iArr);
        if (read instanceof Map) {
            settings.root = cast(read);
        }
        return settings;
    }

    private Object read(byte[] bArr, int[] iArr) throws IOException {
        int i;
        int i2 = iArr[0];
        int i3 = i2 + 1;
        iArr[0] = i3;
        char c = (char) bArr[i2];
        if (c != 'T') {
            if (c != 'S' && c != 'N') {
                if (c == 'B') {
                    iArr[0] = i3 + 1;
                    return bArr[i3] == 49;
                }
                if (c == 'X') {
                    this.unsupported = true;
                    return null;
                }
                throw new IOException(L.t("Не удалось прочитать build.settings", "Could not read build.settings"));
            }
            int i4 = 0;
            while (true) {
                i = iArr[0];
                int i5 = bArr[i];
                if (i5 == 58) {
                    break;
                }
                iArr[0] = i + 1;
                i4 = ((i4 * 10) + i5) - 48;
            }
            int i6 = i + 1;
            iArr[0] = i6;
            String str = new String(bArr, i6, i4, StandardCharsets.UTF_8);
            iArr[0] = iArr[0] + i4;
            return c == 'S' ? str : new Num(str);
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        while (true) {
            int i7 = iArr[0];
            if (bArr[i7] != 69) {
                Object read = read(bArr, iArr);
                Object read2 = read(bArr, iArr);
                if (read instanceof Num) {
                    read = number(((Num) read).text);
                }
                if (read != null && read2 != null) {
                    linkedHashMap.a(read, read2);
                }
            } else {
                iArr[0] = i7 + 1;
                return linkedHashMap;
            }
        }
    }

    private static Object number(String str) {
        try {
            return Long.valueOf(Long.parseLong(str));
        } catch (NumberFormatException unused) {
            return new Num(str);
        }
    }

    private static Map<Object, Object> cast(Object obj) {
        return (Map) obj;
    }

    Map<Object, Object> table(Map<Object, Object> map, String str, boolean z) {
        Object obj = map.get(str);
        if (obj instanceof Map) {
            return cast(obj);
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (z) {
            map.a(str, linkedHashMap);
        }
        return linkedHashMap;
    }

    static List<String> strings(Object obj) {
        ArrayList arrayList = new ArrayList();
        if (!(obj instanceof Map)) {
            return arrayList;
        }
        TreeMap treeMap = new TreeMap();
        for (Map.Entry<Object, Object> entry : cast(obj).entrySet()) {
            if ((entry.getKey() instanceof Long) && (entry.getValue() instanceof String)) {
                treeMap.a((Long) entry.getKey(), (String) entry.getValue());
            }
        }
        arrayList.addAll(treeMap.values());
        return arrayList;
    }

    static void putList(Map<Object, Object> map, String str, List<String> list) {
        if (list.isEmpty()) {
            map.remove(str);
            return;
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        int i = 0;
        while (i < list.size()) {
            int i2 = i + 1;
            linkedHashMap.a(Long.valueOf(i2), list.get(i));
            i = i2;
        }
        map.a(str, linkedHashMap);
    }

    Map<String, String> plugins() {
        TreeMap treeMap = new TreeMap();
        for (Map.Entry<Object, Object> entry : table(this.root, "plugins", false).entrySet()) {
            Object obj = entry.getValue() instanceof Map ? cast(entry.getValue()).get("publisherId") : null;
            treeMap.a(String.valueOf(entry.getKey()), obj instanceof String ? (String) obj : "");
        }
        return treeMap;
    }

    private static String side(String str) {
        return str.equals(Camera.Parameters.SCENE_MODE_LANDSCAPE) ? "landscapeRight" : str;
    }

    Set<String> supported() {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Iterator<String> it = strings(table(this.root, MediaStore.MediaColumns.ORIENTATION, false).get("supported")).iterator();
        while (it.hasNext()) {
            linkedHashSet.add(side(it.next()));
        }
        return linkedHashSet;
    }

    String defaultSide() {
        Object obj = table(this.root, MediaStore.MediaColumns.ORIENTATION, false).get("default");
        if (obj instanceof String) {
            return side((String) obj);
        }
        Set<String> supported = supported();
        return supported.isEmpty() ? Camera.Parameters.SCENE_MODE_PORTRAIT : supported.iterator().next();
    }

    int screenOrientation() {
        Set<String> supported = supported();
        supported.add(defaultSide());
        boolean contains = supported.contains(Camera.Parameters.SCENE_MODE_PORTRAIT);
        boolean contains2 = supported.contains("portraitUpsideDown");
        boolean contains3 = supported.contains("landscapeRight");
        boolean contains4 = supported.contains("landscapeLeft");
        if ((contains || contains2) && (contains3 || contains4)) {
            return 10;
        }
        if (contains3 && contains4) {
            return 6;
        }
        if (contains3) {
            return 0;
        }
        if (contains4) {
            return 8;
        }
        if (contains && contains2) {
            return 7;
        }
        return contains2 ? 9 : 1;
    }

    boolean excluded(String str) {
        Map<Object, Object> table = table(this.root, "excludeFiles", false);
        List<String> strings = strings(table.get("all"));
        strings.addAll(strings(table.get("android")));
        for (String str2 : strings) {
            if (glob(str2).matcher(str2.indexOf(47) < 0 ? str.substring(str.lastIndexOf(47) + 1) : str).matches()) {
                return true;
            }
        }
        return false;
    }

    private static Pattern glob(String str) {
        int i;
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        while (i2 < str.length()) {
            char charAt = str.charAt(i2);
            if (charAt == '*' && (i = i2 + 1) < str.length() && str.charAt(i) == '*') {
                i2 = i + 1;
                if (i2 < str.length() && str.charAt(i2) == '/') {
                    sb.append("(?:.*/)?");
                } else {
                    sb.append(".*");
                    i2 = i;
                }
            } else if (charAt == '*') {
                sb.append("[^/]*");
            } else if (charAt == '?') {
                sb.append("[^/]");
            } else {
                sb.append(Pattern.quote(String.valueOf(charAt)));
            }
            i2++;
        }
        return Pattern.compile(sb.toString());
    }

    String toLua() {
        StringBuilder sb = new StringBuilder("settings =\n");
        write(sb, this.root, "");
        sb.append('\n');
        return sb.toString();
    }

    private static void write(StringBuilder sb, Object obj, String str) {
        if (obj instanceof String) {
            quote(sb, (String) obj);
            return;
        }
        if (obj instanceof Num) {
            sb.append(((Num) obj).text);
            return;
        }
        if (!(obj instanceof Map)) {
            sb.append(obj);
            return;
        }
        Map<Object, Object> cast = cast(obj);
        if (cast.isEmpty()) {
            sb.append("{}");
            return;
        }
        String str2 = String.valueOf(str) + "    ";
        sb.append("{\n");
        long j = 1;
        while (cast.containsKey(Long.valueOf(j))) {
            sb.append(str2);
            write(sb, cast.get(Long.valueOf(j)), str2);
            sb.append(",\n");
            j++;
        }
        ArrayList arrayList = new ArrayList();
        for (Object obj2 : cast.keySet()) {
            if (obj2 instanceof Long) {
                Long l = (Long) obj2;
                if (l.longValue() >= 1 && l.longValue() < j) {
                }
            }
            arrayList.add(obj2);
        }
        Collections.sort(arrayList, new Comparator() { // from class: com.app.solarm.Settings$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj3, Object obj4) {
                return Settings.lambda$0(obj3, obj4);
            }
        });
        for (Object obj3 : arrayList) {
            sb.append(str2);
            if ((obj3 instanceof String) && identifier((String) obj3)) {
                sb.append(obj3);
            } else {
                sb.append('[');
                write(sb, obj3 instanceof Long ? new Num(obj3.toString()) : obj3, str2);
                sb.append(JavaElement.JEM_TYPE_PARAMETER);
            }
            sb.append(" = ");
            write(sb, cast.get(obj3), str2);
            sb.append(",\n");
        }
        sb.append(str);
        sb.append(JavaElement.JEM_ANNOTATION);
    }

    static /* synthetic */ int lambda$0(Object obj, Object obj2) {
        List<String> list = ORDER;
        int indexOf = list.indexOf(obj);
        int indexOf2 = list.indexOf(obj2);
        if (indexOf < 0) {
            indexOf = list.size();
        }
        if (indexOf2 < 0) {
            indexOf2 = list.size();
        }
        return indexOf != indexOf2 ? indexOf - indexOf2 : String.valueOf(obj).compareTo(String.valueOf(obj2));
    }

    private static boolean identifier(String str) {
        if (!str.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            return false;
        }
        StringBuilder sb = new StringBuilder(ExternalJavaProject.EXTERNAL_PROJECT_NAME);
        sb.append(str);
        sb.append(ExternalJavaProject.EXTERNAL_PROJECT_NAME);
        return !" and break do else elseif end false for function if in local nil not or repeat return then true until while ".contains(sb.toString());
    }

    private static void quote(StringBuilder sb, String str) {
        sb.append(JavaElement.JEM_STRING);
        for (int i = 0; i < str.length(); i++) {
            char charAt = str.charAt(i);
            if (charAt == '\"' || charAt == '\\') {
                sb.append(JavaElement.JEM_ESCAPE);
                sb.append(charAt);
            } else if (charAt < ' ') {
                sb.append(String.format("\\%03d", Integer.valueOf(charAt)));
            } else {
                sb.append(charAt);
            }
        }
        sb.append(JavaElement.JEM_STRING);
    }
}
