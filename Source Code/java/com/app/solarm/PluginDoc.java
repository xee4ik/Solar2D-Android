package com.app.solarm;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes.dex */
class PluginDoc {
    private final Map<String, String> names = new HashMap();
    private final Map<String, StringBuilder> parts = new LinkedHashMap();

    PluginDoc() {
    }

    static PluginDoc parse(String str) {
        PluginDoc pluginDoc = new PluginDoc();
        String str2 = "all";
        for (String str3 : str.replace("\r", "").split("\n", -1)) {
            String trim = str3.trim();
            if (trim.startsWith("@name ")) {
                String trim2 = trim.substring(6).trim();
                int indexOf = trim2.indexOf(32);
                if (indexOf > 0) {
                    pluginDoc.names.a(trim2.substring(0, indexOf).toLowerCase(Locale.ROOT), trim2.substring(indexOf + 1).trim());
                }
            } else if (trim.matches("@[A-Za-z]{2,8}")) {
                str2 = trim.substring(1).toLowerCase(Locale.ROOT);
            } else {
                StringBuilder sb = pluginDoc.parts.get(str2);
                if (sb == null) {
                    Map<String, StringBuilder> map = pluginDoc.parts;
                    StringBuilder sb2 = new StringBuilder();
                    map.a(str2, sb2);
                    sb = sb2;
                }
                sb.append(str3);
                sb.append('\n');
            }
        }
        return pluginDoc;
    }

    String name(String str, String str2) {
        String str3 = this.names.get(str);
        if (str3 == null) {
            str3 = this.names.get("en");
        }
        return (str3 == null || str3.isEmpty()) ? str2 : str3;
    }

    String body(String str) {
        StringBuilder sb = new StringBuilder();
        if (this.parts.containsKey("all")) {
            sb.append((CharSequence) this.parts.get("all"));
        }
        if (!this.parts.containsKey(str)) {
            str = this.parts.containsKey("en") ? "en" : null;
        }
        if (str == null) {
            Iterator<String> it = this.parts.keySet().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                String next = it.next();
                if (!next.equals("all")) {
                    str = next;
                    break;
                }
            }
        }
        if (str != null && !str.equals("all")) {
            sb.append((CharSequence) this.parts.get(str));
        }
        return sb.toString().trim();
    }
}
