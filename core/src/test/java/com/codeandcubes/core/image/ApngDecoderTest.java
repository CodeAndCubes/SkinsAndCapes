package com.codeandcubes.core.image;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.anim.FrameTimeline;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import org.junit.jupiter.api.Test;

class ApngDecoderTest {

    private static final byte[] SIGNATURE = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    private static byte[] be32(int v) {
        return new byte[]{(byte) (v >>> 24), (byte) (v >>> 16), (byte) (v >>> 8), (byte) v};
    }

    private static byte[] be16(int v) {
        return new byte[]{(byte) (v >>> 8), (byte) v};
    }

    private static byte[] zlib(byte[] raw) {
        Deflater deflater = new Deflater();
        deflater.setInput(raw);
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[64];
        while (!deflater.finished()) {
            int n = deflater.deflate(buffer);
            out.write(buffer, 0, n);
        }
        deflater.end();
        return out.toByteArray();
    }

    private static void chunk(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
        out.write(be32(data.length), 0, 4);
        out.write(typeBytes, 0, 4);
        out.write(data, 0, data.length);
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);
        out.write(be32((int) crc.getValue()), 0, 4);
    }

    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            out.write(part, 0, part.length);
        }
        return out.toByteArray();
    }

    private static byte[] ihdr() {
        return concat(be32(1), be32(1), new byte[]{8, 6, 0, 0, 0});
    }

    private static byte[] fctl(int seq, int delayNum) {
        return concat(be32(seq), be32(1), be32(1), be32(0), be32(0), be16(delayNum), be16(10), new byte[]{0, 0});
    }

    private static byte[] scanline(int r, int g, int b, int a) {
        return new byte[]{0, (byte) r, (byte) g, (byte) b, (byte) a};
    }

    private static byte[] twoFrameApng() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(SIGNATURE, 0, SIGNATURE.length);
        chunk(out, "IHDR", ihdr());
        chunk(out, "acTL", concat(be32(2), be32(0)));
        chunk(out, "fcTL", fctl(0, 1));
        chunk(out, "IDAT", zlib(scanline(0xFF, 0x00, 0x00, 0xFF)));
        chunk(out, "fcTL", fctl(1, 2));
        chunk(out, "fdAT", concat(be32(2), zlib(scanline(0x00, 0x00, 0xFF, 0xFF))));
        chunk(out, "IEND", new byte[0]);
        return out.toByteArray();
    }

    @Test
    void sniffsApng() {
        assertEquals(ImageFormat.APNG, ImageFormat.sniff(twoFrameApng()));
    }

    @Test
    void decodesTwoFrameApngWithColorsAndDelays() {
        FrameTimeline timeline = new ApngDecoder().decode(twoFrameApng());
        assertEquals(1, timeline.width());
        assertEquals(1, timeline.height());
        assertEquals(2, timeline.frameCount());
        assertTrue(timeline.animated());
        assertEquals(0xFFFF0000, timeline.frame(0).argb()[0]);
        assertEquals(0xFF0000FF, timeline.frame(1).argb()[0]);
        assertEquals(100, timeline.frame(0).durationMillis());
        assertEquals(200, timeline.frame(1).durationMillis());
    }

    @Test
    void decodersFacadeRoutesApngToAnimatedTimeline() {
        FrameTimeline timeline = Decoders.decode(twoFrameApng());
        assertTrue(timeline.animated());
        assertEquals(2, timeline.frameCount());
    }
}
