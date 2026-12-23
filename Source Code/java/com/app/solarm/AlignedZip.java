package com.app.solarm;

import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.eclipse.jdt.internal.compiler.codegen.Opcodes;
import org.eclipse.jdt.internal.compiler.util.Util;

/* loaded from: classes.dex */
class AlignedZip implements Closeable {
    private long written;
    private final ZipOutputStream zip;

    AlignedZip(OutputStream outputStream) {
        this.zip = new ZipOutputStream(new Counter(new BufferedOutputStream(outputStream)));
    }

    private class Counter extends FilterOutputStream {
        Counter(OutputStream outputStream) {
            super(outputStream);
        }

        @Override // java.io.FilterOutputStream, java.io.OutputStream
        public void write(int i) throws IOException {
            this.out.write(i);
            AlignedZip.this.written++;
        }

        @Override // java.io.FilterOutputStream, java.io.OutputStream
        public void write(byte[] bArr, int i, int i2) throws IOException {
            this.out.write(bArr, i, i2);
            AlignedZip.this.written += i2;
        }
    }

    void put(String str, byte[] bArr, boolean z) throws IOException {
        ZipEntry zipEntry = new ZipEntry(str);
        zipEntry.setTime(315619200000L);
        if (z) {
            CRC32 crc32 = new CRC32();
            crc32.update(bArr);
            zipEntry.setMethod(0);
            zipEntry.setSize(bArr.length);
            zipEntry.setCompressedSize(bArr.length);
            zipEntry.setCrc(crc32.getValue());
        }
        this.zip.flush();
        if (z) {
            int i = 4;
            while ((i + ((this.written + 30) + str.getBytes(Util.UTF_8).length)) % 4 != 0) {
                i++;
            }
            byte[] bArr2 = new byte[i];
            bArr2[0] = Opcodes.OPC_saload;
            bArr2[1] = -39;
            bArr2[2] = (byte) (i - 4);
            zipEntry.setExtra(bArr2);
        }
        this.zip.putNextEntry(zipEntry);
        this.zip.write(bArr);
        this.zip.closeEntry();
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        this.zip.close();
    }
}
