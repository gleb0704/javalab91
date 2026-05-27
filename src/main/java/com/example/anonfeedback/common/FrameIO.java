package com.example.anonfeedback.common;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public final class FrameIO {
    public static final byte FORMAT_PLAIN = 0;
    public static final byte FORMAT_PROTOBUF = 1;
    private static final int MAX_FRAME_SIZE = 10 * 1024 * 1024;

    private FrameIO() {
    }

    public static Frame readFrame(InputStream inputStream) throws IOException {
        DataInputStream in = new DataInputStream(inputStream);
        byte format = in.readByte();
        int length = in.readInt();
        if (length < 0 || length > MAX_FRAME_SIZE) {
            throw new IOException("Недопустимый размер кадра: " + length);
        }
        byte[] payload = in.readNBytes(length);
        if (payload.length != length) {
            throw new EOFException("Кадр оборвался при чтении payload");
        }
        return new Frame(format, payload);
    }

    public static void writeFrame(OutputStream outputStream, byte format, byte[] payload) throws IOException {
        DataOutputStream out = new DataOutputStream(outputStream);
        out.writeByte(format);
        out.writeInt(payload.length);
        out.write(payload);
        out.flush();
    }

    public record Frame(byte format, byte[] payload) {
    }
}