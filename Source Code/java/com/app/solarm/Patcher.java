package com.app.solarm;

import android.hardware.Camera;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.eclipse.jdt.internal.compiler.codegen.Opcodes;
import org.eclipse.jdt.internal.compiler.util.Util;

/* loaded from: classes.dex */
class Patcher {
    static final String PACKAGE = "com.placeholder.solarpkg";

    Patcher() {
    }

    static byte[] manifest(byte[] bArr, String str, String str2, String str3, int i, int i2, boolean z) throws IOException {
        short s;
        String replace;
        int i3;
        int i4;
        ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        int i5 = 8;
        short s2 = 1;
        if (order.getShort(8) != 1) {
            throw new IOException(L.t("Неизвестный формат манифеста", "Unknown manifest format"));
        }
        int i6 = order.getInt(12);
        int i7 = order.getInt(16);
        int i8 = order.getInt(20);
        int i9 = 0;
        boolean z2 = (order.getInt(24) & 256) != 0;
        short s3 = 28;
        int i10 = order.getInt(28) + 8;
        if (i8 != 0) {
            throw new IOException(L.t("Неожиданные стили в манифесте", "Unexpected styles in the manifest"));
        }
        String[] strArr = new String[i7];
        int i11 = 0;
        while (true) {
            s = 65535;
            if (i11 >= i7) {
                break;
            }
            int i12 = i6;
            int i13 = order.getInt(36 + (i11 * 4)) + i10;
            if (z2) {
                int i14 = i13 + ((bArr[i13] & Opcodes.OPC_ior) == 0 ? 1 : 2);
                int i15 = i14 + 1;
                int i16 = bArr[i14] & 255;
                if ((i16 & 128) != 0) {
                    i4 = 8;
                    i16 = ((i16 & 127) << 8) | (bArr[i15] & 255);
                    i15++;
                } else {
                    i4 = 8;
                }
                strArr[i11] = new String(bArr, i15, i16, Util.UTF_8);
            } else {
                i4 = 8;
                strArr[i11] = new String(bArr, i13 + 2, (order.getShort(i13) & 65535) * 2, "UTF-16LE");
            }
            i11++;
            i5 = i4;
            i6 = i12;
            s2 = 1;
            i9 = 0;
            s3 = 28;
        }
        int i17 = i5 + i6;
        int i18 = i17;
        while (i18 + 8 <= bArr.length) {
            int i19 = order.getShort(i18) & s;
            int i20 = order.getInt(i18 + 4);
            if (i19 == 258) {
                int i21 = i18 + 16;
                short s4 = order.getShort(i21 + 8);
                short s5 = order.getShort(i21 + 10);
                short s6 = order.getShort(i21 + 12);
                int i22 = 0;
                while (i22 < s6) {
                    int i23 = i21 + s4 + (i22 * s5);
                    String str4 = strArr[order.getInt(i23 + 4)];
                    int i24 = i6;
                    if (str4.equals("versionCode")) {
                        i3 = i21;
                        order.putInt(i23 + 16, i);
                    } else {
                        i3 = i21;
                    }
                    if (str4.equals("screenOrientation")) {
                        order.putInt(i23 + 16, i2);
                    }
                    i22++;
                    i6 = i24;
                    i21 = i3;
                }
            }
            i18 += i20;
            i6 = i6;
            i5 = 8;
            s2 = 1;
            i9 = 0;
            s3 = 28;
            s = 65535;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int[] iArr = new int[i7];
        for (int i25 = i9; i25 < i7; i25++) {
            String str5 = strArr[i25];
            if (str5.equals("__APPNAME__")) {
                replace = str2;
            } else if (str5.equals("__VERSIONNAME__")) {
                replace = str3;
            } else {
                replace = (str5.equals(Camera.Parameters.SCENE_MODE_PORTRAIT) && z) ? Camera.Parameters.SCENE_MODE_LANDSCAPE : str5.replace(PACKAGE, str);
            }
            iArr[i25] = byteArrayOutputStream.size();
            byteArrayOutputStream.write(replace.length() & 255);
            byteArrayOutputStream.write(replace.length() >> i5);
            byteArrayOutputStream.write(replace.getBytes("UTF-16LE"));
            byteArrayOutputStream.write(i9);
            byteArrayOutputStream.write(i9);
        }
        while (byteArrayOutputStream.size() % 4 != 0) {
            byteArrayOutputStream.write(i9);
        }
        int i26 = (i7 * 4) + s3;
        int size = byteArrayOutputStream.size() + i26;
        int length = (bArr.length - i6) + size;
        ByteBuffer order2 = ByteBuffer.allocate(length).order(ByteOrder.LITTLE_ENDIAN);
        order2.put(bArr, i9, 4).putInt(length);
        order2.putShort(s2).putShort(s3).putInt(size).putInt(i7).putInt(i9).putInt(i9).putInt(i26).putInt(i9);
        while (i9 < i7) {
            order2.putInt(iArr[i9]);
            i9++;
        }
        order2.put(byteArrayOutputStream.toByteArray());
        order2.put(bArr, i17, (bArr.length - i5) - i6);
        return order2.array();
    }

    /* JADX WARN: Multi-variable type inference failed */
    static byte[] permissions(byte[] bArr, Set<String> set, String str) throws IOException {
        ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        int i = order.getInt(12);
        char c = 16;
        int i2 = order.getInt(16);
        short s = 28;
        int i3 = order.getInt(28) + 8;
        if ((order.getInt(24) & 256) != 0) {
            throw new IOException(L.t("Манифест должен быть в UTF-16", "The manifest must be UTF-16"));
        }
        ArrayList arrayList = new ArrayList();
        int i4 = 0;
        int i5 = 0;
        while (i5 < i2) {
            int i6 = i;
            int i7 = order.getInt(36 + (i5 * 4)) + i3;
            arrayList.add(new String(bArr, i7 + 2, (order.getShort(i7) & 65535) * 2, "UTF-16LE"));
            i5++;
            c = c;
            i = i6;
            s = 28;
            i4 = 0;
        }
        HashSet hashSet = new HashSet();
        int i8 = i + 8;
        int i9 = -1;
        int i10 = -1;
        int i11 = i4;
        int i12 = i11;
        int i13 = i8;
        while (i13 + 8 <= bArr.length) {
            int i14 = i;
            int i15 = order.getShort(i13) & 65535;
            if ((i15 == 258 || i15 == 259) && ((String) arrayList.get(order.getInt(i13 + 20))).equals("uses-permission")) {
                if (i15 == 258) {
                    hashSet.add((String) arrayList.get(order.getInt(i13 + 16 + order.getShort(i13 + 24) + 8)));
                    if (i9 < 0) {
                        i12 = order.getInt(i13 + 4);
                        i9 = i13;
                    }
                } else if (i10 < 0) {
                    i11 = order.getInt(i13 + 4);
                    i10 = i13;
                }
            }
            i13 += order.getInt(i13 + 4);
            i = i14;
            s = 28;
            i4 = 0;
        }
        if (i9 < 0 || i10 < 0) {
            throw new IOException(L.t("В манифесте нет образца разрешения", "The manifest has no sample permission"));
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String replace = it.next().replace("PACKAGE_NAME", str);
            if (hashSet.add(replace)) {
                byte[] copyOfRange = Arrays.copyOfRange(bArr, i9, i9 + i12);
                int i16 = i;
                ByteBuffer order2 = ByteBuffer.wrap(copyOfRange).order(ByteOrder.LITTLE_ENDIAN);
                int i17 = order2.getShort(24) + 16;
                order2.putInt(i17 + 8, arrayList.size());
                order2.putInt(i17 + 16, arrayList.size());
                arrayList.add(replace);
                byteArrayOutputStream.write(copyOfRange);
                byteArrayOutputStream.write(bArr, i10, i11);
                it = it;
                i = i16;
                s = 28;
                i4 = 0;
            } else {
                s = 28;
            }
        }
        if (byteArrayOutputStream.size() == 0) {
            return bArr;
        }
        ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
        int size = arrayList.size();
        int[] iArr = new int[size];
        for (int i18 = i4; i18 < size; i18++) {
            String str2 = (String) arrayList.get(i18);
            iArr[i18] = byteArrayOutputStream2.size();
            byteArrayOutputStream2.write(str2.length() & 255);
            byteArrayOutputStream2.write(str2.length() >> 8);
            byteArrayOutputStream2.write(str2.getBytes("UTF-16LE"));
            byteArrayOutputStream2.write(i4);
            byteArrayOutputStream2.write(i4);
        }
        while (byteArrayOutputStream2.size() % 4 != 0) {
            byteArrayOutputStream2.write(i4);
        }
        int i19 = (size * 4) + s;
        int size2 = byteArrayOutputStream2.size() + i19;
        int length = (bArr.length - i) + size2 + byteArrayOutputStream.size();
        ByteBuffer order3 = ByteBuffer.allocate(length).order(ByteOrder.LITTLE_ENDIAN);
        order3.put(bArr, i4, 4).putInt(length);
        order3.putShort((short) 1).putShort(s).putInt(size2).putInt(size).putInt(i4).putInt(i4).putInt(i19).putInt(i4);
        while (i4 < size) {
            order3.putInt(iArr[i4]);
            i4++;
        }
        order3.put(byteArrayOutputStream2.toByteArray());
        order3.put(bArr, i8, (i9 - 8) - i);
        order3.put(byteArrayOutputStream.toByteArray());
        order3.put(bArr, i9, bArr.length - i9);
        return order3.array();
    }

    static byte[] resources(byte[] bArr, String str) throws IOException {
        byte[] bArr2 = (byte[]) bArr.clone();
        ByteBuffer order = ByteBuffer.wrap(bArr2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = order.getShort(2); i + 8 <= bArr2.length; i += order.getInt(i + 4)) {
            if (order.getShort(i) == 512) {
                byte[] bytes = str.getBytes("UTF-16LE");
                if (bytes.length > 254) {
                    throw new IOException(L.t("Слишком длинное имя пакета", "Package name is too long"));
                }
                int i2 = 0;
                while (i2 < 256) {
                    bArr2[i + 12 + i2] = i2 < bytes.length ? bytes[i2] : (byte) 0;
                    i2++;
                }
                return bArr2;
            }
        }
        throw new IOException(L.t("Пакет в ресурсах не найден", "Package not found in resources"));
    }
}
