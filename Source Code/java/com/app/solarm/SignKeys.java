package com.app.solarm;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.KeyChain;
import android.security.keystore.KeyProperties;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import org.eclipse.jdt.internal.compiler.util.Util;

/* loaded from: classes.dex */
class SignKeys {

    static class Loaded {
        List<X509Certificate> chain;
        PrivateKey key;

        Loaded() {
        }
    }

    SignKeys() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("signkeys", 0);
    }

    static File dir(Context context) {
        File file = new File(context.getFilesDir(), "keys");
        file.mkdirs();
        return file;
    }

    static List<String> list(Context context) {
        ArrayList arrayList = new ArrayList();
        String[] list = dir(context).list();
        if (list != null) {
            for (String str : list) {
                if (prefs(context).contains(String.valueOf(str) + ".alias")) {
                    arrayList.add(str);
                }
            }
        }
        Collections.sort(arrayList, String.CASE_INSENSITIVE_ORDER);
        return arrayList;
    }

    static String add(Context context, File file, String str, String str2, String str3) throws Exception {
        load(file, str, str2, str3);
        String replaceAll = file.getName().replaceAll("[^\\p{L}\\p{N}._-]", "_");
        int i = 2;
        String str4 = replaceAll;
        while (new File(dir(context), str4).exists()) {
            str4 = String.valueOf(i) + "_" + replaceAll;
            i++;
        }
        Throwable th = null;
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(new File(dir(context), str4));
                try {
                    byte[] bArr = new byte[65536];
                    while (true) {
                        int read = fileInputStream.read(bArr);
                        if (read > 0) {
                            fileOutputStream.write(bArr, 0, read);
                        } else {
                            fileInputStream.close();
                            prefs(context).edit().putString(String.valueOf(str4) + ".alias", str).putString(String.valueOf(str4) + ".sp", str2).putString(String.valueOf(str4) + ".kp", str3).apply();
                            return str4;
                        }
                    }
                } finally {
                    fileOutputStream.close();
                }
            } catch (Throwable th2) {
                if (0 == 0) {
                    th = th2;
                } else if (null != th2) {
                    th.addSuppressed(th2);
                }
                fileInputStream.close();
                throw th;
            }
        } catch (Throwable th3) {
            if (0 == 0) {
                throw th3;
            }
            if (null != th3) {
                th.addSuppressed(th3);
            }
            throw null;
        }
    }

    static Loaded open(Context context, String str) throws Exception {
        SharedPreferences prefs = prefs(context);
        if (!prefs.contains(String.valueOf(str) + ".alias") || !new File(dir(context), str).isFile()) {
            throw new IOException(String.valueOf(L.t("Ключ не найден: ", "Key not found: ")) + str);
        }
        return load(new File(dir(context), str), prefs.getString(String.valueOf(str) + ".alias", ""), prefs.getString(String.valueOf(str) + ".sp", ""), prefs.getString(String.valueOf(str) + ".kp", ""));
    }

    static void remove(Context context, String str) {
        new File(dir(context), str).delete();
        prefs(context).edit().remove(String.valueOf(str) + ".alias").remove(String.valueOf(str) + ".sp").remove(String.valueOf(str) + ".kp").apply();
    }

    static Loaded load(File file, String str, String str2, String str3) throws Exception {
        String nextElement;
        byte[] readAll = Builder.readAll(new FileInputStream(file));
        if (str3 == null || str3.isEmpty()) {
            str3 = str2;
        }
        if (readAll.length > 4 && (readAll[0] & 255) == 254 && (readAll[1] & 255) == 237 && (readAll[2] & 255) == 254 && (readAll[3] & 255) == 237) {
            return loadJks(readAll, str, str2, str3);
        }
        if (readAll.length > 4 && (readAll[0] & 255) == 206 && (readAll[1] & 255) == 206) {
            throw new IOException(L.t("Формат JCEKS не поддерживается. Пересохраните ключ как .jks или .p12", "JCEKS is not supported. Save the key as .jks or .p12"));
        }
        Exception exc = null;
        String[] strArr = {KeyChain.EXTRA_PKCS12, "BKS"};
        for (int i = 0; i < 2; i++) {
            try {
                KeyStore keyStore = KeyStore.getInstance(strArr[i]);
                keyStore.load(new ByteArrayInputStream(readAll), str2.toCharArray());
                if (str == null || str.isEmpty()) {
                    Enumeration<String> aliases = keyStore.aliases();
                    while (aliases.hasMoreElements()) {
                        nextElement = aliases.nextElement();
                        if (keyStore.isKeyEntry(nextElement)) {
                            break;
                        }
                    }
                }
                nextElement = str;
                if (nextElement == null || !keyStore.isKeyEntry(nextElement)) {
                    throw new IOException(String.valueOf(L.t("В хранилище нет ключа с именем ", "No key with the name ")) + str);
                }
                Key key = keyStore.getKey(nextElement, str3.toCharArray());
                if (!(key instanceof PrivateKey)) {
                    throw new IOException(L.t("Неверный пароль ключа", "Wrong key password"));
                }
                Loaded loaded = new Loaded();
                loaded.key = (PrivateKey) key;
                loaded.chain = new ArrayList();
                Certificate[] certificateChain = keyStore.getCertificateChain(nextElement);
                for (Certificate certificate : certificateChain) {
                    loaded.chain.add((X509Certificate) certificate);
                }
                return loaded;
            } catch (Exception e) {
                if (exc == null) {
                    exc = e;
                }
            }
        }
        throw new IOException(String.valueOf(L.t("Не удалось открыть хранилище (пароль неверный или формат не поддерживается): ", "Could not open the keystore (wrong password or unsupported format): ")) + exc);
    }

    private static byte[] utf16(String str) {
        byte[] bArr = new byte[str.length() * 2];
        for (int i = 0; i < str.length(); i++) {
            int i2 = i * 2;
            bArr[i2] = (byte) (str.charAt(i) >> '\b');
            bArr[i2 + 1] = (byte) str.charAt(i);
        }
        return bArr;
    }

    private static Loaded loadJks(byte[] bArr, String str, String str2, String str3) throws Exception {
        PrivateKey privateKey;
        String str4 = str;
        if (bArr.length < 32) {
            throw new IOException(L.t("Файл ключа повреждён", "The key file is damaged"));
        }
        MessageDigest messageDigest = MessageDigest.getInstance(KeyProperties.DIGEST_SHA1);
        messageDigest.update(utf16(str2));
        messageDigest.update("Mighty Aphrodite".getBytes(Util.UTF_8));
        int i = 20;
        int i2 = 0;
        messageDigest.update(bArr, 0, bArr.length - 20);
        if (!MessageDigest.isEqual(messageDigest.digest(), Arrays.copyOfRange(bArr, bArr.length - 20, bArr.length))) {
            throw new IOException(L.t("Неверный пароль хранилища или файл повреждён", "Wrong keystore password or damaged file"));
        }
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(bArr, 0, bArr.length - 20));
        dataInputStream.readInt();
        int readInt = dataInputStream.readInt();
        int i3 = 2;
        int i4 = 1;
        if (readInt != 1 && readInt != 2) {
            throw new IOException(L.t("Неизвестная версия JKS", "Unknown JKS version"));
        }
        int readInt2 = dataInputStream.readInt();
        String lowerCase = str4 == null ? "" : str4.toLowerCase(Locale.ROOT);
        int i5 = 0;
        byte[] bArr2 = null;
        ArrayList arrayList = null;
        while (i5 < readInt2) {
            int readInt3 = dataInputStream.readInt();
            String readUTF = dataInputStream.readUTF();
            dataInputStream.readLong();
            if (readInt3 == i4) {
                byte[] bArr3 = new byte[dataInputStream.readInt()];
                dataInputStream.readFully(bArr3);
                int readInt4 = dataInputStream.readInt();
                ArrayList arrayList2 = new ArrayList();
                for (int i6 = 0; i6 < readInt4; i6++) {
                    if (readInt == 2) {
                        dataInputStream.readUTF();
                    }
                    byte[] bArr4 = new byte[dataInputStream.readInt()];
                    dataInputStream.readFully(bArr4);
                    arrayList2.add(bArr4);
                }
                if (bArr2 == null && (lowerCase.isEmpty() || readUTF.toLowerCase(Locale.ROOT).equals(lowerCase))) {
                    bArr2 = bArr3;
                    arrayList = arrayList2;
                }
                i3 = 2;
            } else if (readInt3 == i3) {
                if (readInt == i3) {
                    dataInputStream.readUTF();
                }
                dataInputStream.skipBytes(dataInputStream.readInt());
            } else {
                throw new IOException(L.t("Файл ключа повреждён", "The key file is damaged"));
            }
            i5++;
            str4 = str;
            i = 20;
            i2 = 0;
            i4 = 1;
        }
        if (bArr2 == null) {
            throw new IOException(String.valueOf(L.t("В хранилище нет ключа с именем ", "No key with the name ")) + str4);
        }
        int[] tl = tl(bArr2, tl(bArr2, i2)[i4]);
        int[] tl2 = tl(bArr2, tl[i4] + tl[i3]);
        int i7 = tl2[i4];
        byte[] copyOfRange = Arrays.copyOfRange(bArr2, i7, tl2[i3] + i7);
        if (copyOfRange.length < 41) {
            throw new IOException(L.t("Файл ключа повреждён", "The key file is damaged"));
        }
        byte[] copyOfRange2 = Arrays.copyOfRange(copyOfRange, i2, i);
        byte[] copyOfRange3 = Arrays.copyOfRange(copyOfRange, i, copyOfRange.length - i);
        byte[] copyOfRange4 = Arrays.copyOfRange(copyOfRange, copyOfRange.length - i, copyOfRange.length);
        byte[] utf16 = utf16(str3);
        byte[] bArr5 = new byte[copyOfRange3.length];
        int i8 = i2;
        while (i8 < copyOfRange3.length) {
            messageDigest.update(utf16);
            messageDigest.update(copyOfRange2);
            copyOfRange2 = messageDigest.digest();
            int i9 = i2;
            while (i9 < copyOfRange2.length && i8 < copyOfRange3.length) {
                bArr5[i8] = (byte) (copyOfRange3[i8] ^ copyOfRange2[i9]);
                i9++;
                i8++;
            }
        }
        messageDigest.update(utf16);
        messageDigest.update(bArr5);
        if (!MessageDigest.isEqual(messageDigest.digest(), copyOfRange4)) {
            throw new IOException(L.t("Неверный пароль ключа", "Wrong key password"));
        }
        String[] strArr = {KeyProperties.KEY_ALGORITHM_RSA, KeyProperties.KEY_ALGORITHM_EC, "DSA"};
        while (true) {
            if (i2 >= 3) {
                privateKey = null;
                break;
            }
            try {
                privateKey = KeyFactory.getInstance(strArr[i2]).generatePrivate(new PKCS8EncodedKeySpec(bArr5));
                break;
            } catch (Exception unused) {
                i2++;
            }
        }
        if (privateKey == null) {
            throw new IOException(L.t("Тип ключа не поддерживается", "Unsupported key type"));
        }
        Loaded loaded = new Loaded();
        loaded.key = privateKey;
        loaded.chain = new ArrayList();
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            loaded.chain.add((X509Certificate) certificateFactory.generateCertificate(new ByteArrayInputStream((byte[]) it.next())));
        }
        if (loaded.chain.isEmpty()) {
            throw new IOException(L.t("У ключа нет сертификата", "The key has no certificate"));
        }
        return loaded;
    }

    private static int[] tl(byte[] bArr, int i) {
        int i2 = bArr[i] & 255;
        int i3 = bArr[i + 1] & 255;
        int i4 = i + 2;
        if (i3 >= 128) {
            int i5 = i3 & 127;
            i3 = 0;
            int i6 = 0;
            while (i6 < i5) {
                i3 = (i3 << 8) | (bArr[i4] & 255);
                i6++;
                i4++;
            }
        }
        return new int[]{i2, i4, i3};
    }
}
