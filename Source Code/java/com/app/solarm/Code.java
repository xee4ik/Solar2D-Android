package com.app.solarm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.eclipse.jdt.internal.core.ExternalJavaProject;
import org.eclipse.jdt.internal.core.JavaElement;

/* loaded from: classes.dex */
class Code {
    static final int COMMENT = 3;
    static final int KEYWORD = 1;
    static final int NUMBER = 4;
    static final int PLAIN = 0;
    static final int STRING = 2;
    static final int WORD = 5;
    private static final Set<String> LUA = set("and break do else elseif end false for function if in local nil not or repeat return then true until while");
    private static final Set<String> JAVA = set("abstract boolean break byte case catch char class continue default do double else enum extends false final finally float for if implements import instanceof int interface long new null package private protected public return short static super switch synchronized this throw throws true try void volatile while");
    private static final String API = "print pairs ipairs tostring tonumber type require pcall error assert unpack select setmetatable getmetatable next math.abs math.ceil math.floor math.max math.min math.random math.randomseed math.sqrt math.sin math.cos math.atan2 math.pi math.huge string.format string.sub string.len string.find string.gsub string.match string.gmatch string.upper string.lower string.rep string.byte string.char table.insert table.remove table.concat table.sort os.time os.date os.clock io.open io.close display.newRect display.newCircle display.newText display.newImageRect display.newImage display.newRoundedRect display.newGroup display.newPolygon display.newLine display.newSprite display.newContainer display.newSnapshot display.newEmbossedText display.newMesh display.remove display.contentCenterX display.contentCenterY display.contentWidth display.contentHeight display.actualContentWidth display.actualContentHeight display.screenOriginX display.screenOriginY display.setDefault display.setStatusBar display.HiddenStatusBar display.getCurrentStage display.save display.capture display.safeScreenOriginY display.safeActualContentHeight display.contentScaleX display.contentScaleY transition.to transition.from transition.cancel transition.pause transition.resume transition.blink timer.performWithDelay timer.cancel timer.pause timer.resume easing.linear easing.inQuad easing.outQuad easing.inOutQuad easing.outBack easing.outExpo native.newTextField native.newTextBox native.showAlert native.newWebView native.newFont native.systemFont native.systemFontBold native.setKeyboardFocus native.requestExit system.pathForFile system.getInfo system.getTimer system.DocumentsDirectory system.ResourceDirectory system.TemporaryDirectory system.openURL system.vibrate system.activate Runtime:addEventListener Runtime:removeEventListener addEventListener removeEventListener dispatchEvent physics.start physics.stop physics.addBody physics.setGravity physics.setDrawMode physics.newJoint composer.gotoScene composer.newScene composer.removeScene composer.getSceneName widget.newButton widget.newScrollView widget.newTableView widget.newSwitch audio.loadSound audio.loadStream audio.play audio.stop audio.pause audio.dispose audio.setVolume graphics.newMask graphics.newImageSheet graphics.newTexture graphics.defineEffect network.request network.download json.encode json.decode lfs.dir lfs.mkdir lfs.attributes setFillColor setStrokeColor setTextColor strokeWidth removeSelf insert anchorX anchorY anchorChildren isVisible isHitTestable xScale yScale rotation alpha contentToLocal localToContent toFront toBack setMask maskScaleX maskScaleY";
    private static final List<String> API_ORDER = Arrays.asList(API.split(ExternalJavaProject.EXTERNAL_PROJECT_NAME));

    Code() {
    }

    static class Token {
        final int end;
        final int start;
        final int type;

        Token(int i, int i2, int i3) {
            this.start = i;
            this.end = i2;
            this.type = i3;
        }
    }

    private static Set<String> set(String str) {
        return new HashSet(Arrays.asList(str.split(ExternalJavaProject.EXTERNAL_PROJECT_NAME)));
    }

    private static boolean wordStart(char c) {
        return Character.isLetter(c) || c == '_';
    }

    private static boolean wordPart(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    /* JADX WARN: Removed duplicated region for block: B:74:0x00eb  */
    /* JADX WARN: Removed duplicated region for block: B:77:0x00ed  */
    /* JADX WARN: Removed duplicated region for block: B:86:0x0035  */
    /* JADX WARN: Removed duplicated region for block: B:88:0x0041  */
    /* JADX WARN: Removed duplicated region for block: B:95:0x0037  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static java.util.List<com.app.solarm.Code.Token> tokens(java.lang.CharSequence r11, boolean r12) {
        /*
            Method dump skipped, instructions count: 258
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.Code.tokens(java.lang.CharSequence, boolean):java.util.List");
    }

    private static int longEnd(String str, int i) {
        if (i < str.length() && str.charAt(i) == '[') {
            int i2 = i + 1;
            int i3 = i2;
            while (i3 < str.length() && str.charAt(i3) == '=') {
                i3++;
            }
            if (i3 < str.length() && str.charAt(i3) == '[') {
                StringBuilder sb = new StringBuilder("]");
                while (i2 < i3) {
                    sb.append('=');
                    i2++;
                }
                sb.append(JavaElement.JEM_TYPE_PARAMETER);
                int indexOf = str.indexOf(sb.toString(), i3 + 1);
                return indexOf < 0 ? str.length() : sb.length() + indexOf;
            }
        }
        return -1;
    }

    static int wordBegin(CharSequence charSequence, int i) {
        int i2 = i;
        while (i2 > 0) {
            char charAt = charSequence.charAt(i2 - 1);
            if (!wordPart(charAt) && charAt != '.' && charAt != ':') {
                break;
            }
            i2--;
        }
        while (i2 < i && !wordStart(charSequence.charAt(i2))) {
            i2++;
        }
        return i2;
    }

    static class Suggestion {
        final int from;
        final String text;

        Suggestion(int i, String str) {
            this.from = i;
            this.text = str;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:48:0x01b3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static java.util.List<com.app.solarm.Code.Suggestion> suggest(java.lang.CharSequence r19, int r20, boolean r21, java.util.List<com.app.solarm.Code.Token> r22) {
        /*
            Method dump skipped, instructions count: 488
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.app.solarm.Code.suggest(java.lang.CharSequence, int, boolean, java.util.List):java.util.List");
    }

    private static List<String> ranked(final Map<String, Integer> map, String str, final List<String> list) {
        ArrayList arrayList = new ArrayList();
        for (String str2 : map.keySet()) {
            if (str2.toLowerCase(Locale.ROOT).startsWith(str)) {
                arrayList.add(str2);
            }
        }
        Collections.sort(arrayList, new Comparator() { // from class: com.app.solarm.Code$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return Code.lambda$6(List.this, map, (String) obj, (String) obj2);
            }
        });
        return arrayList;
    }

    static /* synthetic */ int lambda$6(List list, Map map, String str, String str2) {
        int indexOf = list.indexOf(str);
        int indexOf2 = list.indexOf(str2);
        if (indexOf < 0) {
            indexOf = list.size();
        }
        if (indexOf2 < 0) {
            indexOf2 = list.size();
        }
        if (indexOf != indexOf2) {
            return indexOf - indexOf2;
        }
        int intValue = ((Integer) map.get(str2)).intValue() - ((Integer) map.get(str)).intValue();
        return intValue != 0 ? intValue : str.length() != str2.length() ? str.length() - str2.length() : str.compareTo(str2);
    }

    private static void add(List<Suggestion> list, Set<String> set, int i, String str, String str2) {
        if (list.size() >= 40 || str.equals(str2) || !set.add(str)) {
            return;
        }
        list.add(new Suggestion(i, str));
    }

    static List<Integer> find(String str, String str2) {
        ArrayList arrayList = new ArrayList();
        int length = str2.length();
        if (length == 0) {
            return arrayList;
        }
        int i = 0;
        while (true) {
            int i2 = i + length;
            if (i2 > str.length()) {
                return arrayList;
            }
            if (str.regionMatches(true, i, str2, 0, length)) {
                arrayList.add(Integer.valueOf(i));
                i = i2;
            } else {
                i++;
            }
        }
    }
}
