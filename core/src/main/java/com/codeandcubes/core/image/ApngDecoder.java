package com.codeandcubes.core.image;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.anim.FrameTimeline;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;

public final class ApngDecoder implements ImageDecoder {

    private static final byte[] SIGNATURE = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int MAX_DIMENSION = 4096;

    @Override
    public FrameTimeline decode(byte[] data) {
        try {
            return new State(data).run();
        } catch (ImageDecodeException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ImageDecodeException("failed to decode apng", e);
        }
    }

    private static final class Fctl {
        int width;
        int height;
        int xOffset;
        int yOffset;
        int delayMillis;
        int disposeOp;
        int blendOp;
    }

    private static final class State {

        private final byte[] d;
        private int pos = 8;

        private byte[] ihdr;
        private int canvasWidth;
        private int canvasHeight;
        private boolean loop = true;

        private int[] canvas;
        private int[] restoreCanvas;
        private Fctl current;
        private ByteArrayOutputStream frameData;

        private final List<Frame> frames = new ArrayList<>();

        State(byte[] d) {
            this.d = d;
        }

        FrameTimeline run() {
            if (d.length < 8) {
                throw new ImageDecodeException("apng: too short");
            }
            while (pos + 8 <= d.length) {
                int len = intAt(pos);
                String type = new String(d, pos + 4, 4, StandardCharsets.US_ASCII);
                int dataStart = pos + 8;
                if (len < 0 || dataStart + len + 4 > d.length + 4 || dataStart + len > d.length) {
                    break;
                }
                if (type.equals("IEND")) {
                    flushFrame();
                    break;
                } else if (type.equals("IHDR")) {
                    handleIhdr(dataStart, len);
                } else if (type.equals("acTL")) {
                    loop = intAt(dataStart + 4) == 0;
                } else if (type.equals("fcTL")) {
                    handleFctl(dataStart);
                } else if (type.equals("IDAT")) {
                    if (current != null && frameData != null) {
                        frameData.write(d, dataStart, len);
                    }
                } else if (type.equals("fdAT")) {
                    if (current != null && frameData != null && len >= 4) {
                        frameData.write(d, dataStart + 4, len - 4);
                    }
                }
                pos = dataStart + len + 4;
            }
            if (frames.isEmpty()) {
                return FrameTimeline.still(Images.toPixelData(PngDecoder.read(d)));
            }
            return new FrameTimeline(canvasWidth, canvasHeight, frames.toArray(new Frame[0]), loop);
        }

        private void handleIhdr(int start, int len) {
            ihdr = new byte[len];
            System.arraycopy(d, start, ihdr, 0, len);
            canvasWidth = intAt(start);
            canvasHeight = intAt(start + 4);
            if (canvasWidth <= 0 || canvasHeight <= 0
                    || canvasWidth > MAX_DIMENSION || canvasHeight > MAX_DIMENSION) {
                throw new ImageDecodeException("apng: unsupported dimensions");
            }
            canvas = new int[canvasWidth * canvasHeight];
        }

        private void handleFctl(int start) {
            if (current != null) {
                flushFrame();
            }
            Fctl fctl = new Fctl();
            fctl.width = intAt(start + 4);
            fctl.height = intAt(start + 8);
            fctl.xOffset = intAt(start + 12);
            fctl.yOffset = intAt(start + 16);
            int delayNum = u16At(start + 20);
            int delayDen = u16At(start + 22);
            int den = delayDen == 0 ? 100 : delayDen;
            int millis = (int) ((long) delayNum * 1000L / den);
            fctl.delayMillis = millis <= 10 ? 100 : millis;
            fctl.disposeOp = d[start + 24] & 0xFF;
            fctl.blendOp = d[start + 25] & 0xFF;
            current = fctl;
            frameData = new ByteArrayOutputStream();
        }

        private void flushFrame() {
            if (current == null || frameData == null || frameData.size() == 0 || canvas == null) {
                current = null;
                frameData = null;
                return;
            }
            int[] sub = decodeSubImage(current, frameData.toByteArray());

            if (current.disposeOp == 2) {
                restoreCanvas = canvas.clone();
            }
            composite(sub, current);
            frames.add(new Frame(current.delayMillis, canvas.clone()));

            if (current.disposeOp == 1) {
                clearRegion(current);
            } else if (current.disposeOp == 2 && restoreCanvas != null) {
                System.arraycopy(restoreCanvas, 0, canvas, 0, canvas.length);
            }

            current = null;
            frameData = null;
        }

        private int[] decodeSubImage(Fctl fctl, byte[] idatBytes) {
            byte[] png = buildFramePng(fctl, idatBytes);
            try {
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
                if (image == null) {
                    throw new ImageDecodeException("apng: frame not decodable");
                }
                int w = image.getWidth();
                int h = image.getHeight();
                int[] argb = new int[w * h];
                image.getRGB(0, 0, w, h, argb, 0, w);
                return argb;
            } catch (IOException e) {
                throw new ImageDecodeException("apng: frame read failed", e);
            }
        }

        private byte[] buildFramePng(Fctl fctl, byte[] idatBytes) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write(SIGNATURE, 0, SIGNATURE.length);
            byte[] frameIhdr = ihdr.clone();
            putInt(frameIhdr, 0, fctl.width);
            putInt(frameIhdr, 4, fctl.height);
            writeChunk(out, "IHDR", frameIhdr);
            writeChunk(out, "IDAT", idatBytes);
            writeChunk(out, "IEND", new byte[0]);
            return out.toByteArray();
        }

        private void composite(int[] sub, Fctl fctl) {
            for (int y = 0; y < fctl.height; y++) {
                int cy = fctl.yOffset + y;
                if (cy < 0 || cy >= canvasHeight) {
                    continue;
                }
                for (int x = 0; x < fctl.width; x++) {
                    int cx = fctl.xOffset + x;
                    if (cx < 0 || cx >= canvasWidth) {
                        continue;
                    }
                    int src = sub[y * fctl.width + x];
                    int index = cy * canvasWidth + cx;
                    canvas[index] = fctl.blendOp == 0 ? src : over(src, canvas[index]);
                }
            }
        }

        private void clearRegion(Fctl fctl) {
            for (int y = 0; y < fctl.height; y++) {
                int cy = fctl.yOffset + y;
                if (cy < 0 || cy >= canvasHeight) {
                    continue;
                }
                for (int x = 0; x < fctl.width; x++) {
                    int cx = fctl.xOffset + x;
                    if (cx < 0 || cx >= canvasWidth) {
                        continue;
                    }
                    canvas[cy * canvasWidth + cx] = 0;
                }
            }
        }

        private int intAt(int offset) {
            return ((d[offset] & 0xFF) << 24) | ((d[offset + 1] & 0xFF) << 16)
                    | ((d[offset + 2] & 0xFF) << 8) | (d[offset + 3] & 0xFF);
        }

        private int u16At(int offset) {
            return ((d[offset] & 0xFF) << 8) | (d[offset + 1] & 0xFF);
        }
    }

    private static int over(int src, int dst) {
        int sa = (src >>> 24) & 0xFF;
        if (sa == 0) {
            return dst;
        }
        if (sa == 255) {
            return src;
        }
        int da = (dst >>> 24) & 0xFF;
        int outA = sa + da * (255 - sa) / 255;
        if (outA == 0) {
            return 0;
        }
        int sr = (src >> 16) & 0xFF;
        int sg = (src >> 8) & 0xFF;
        int sb = src & 0xFF;
        int dr = (dst >> 16) & 0xFF;
        int dg = (dst >> 8) & 0xFF;
        int db = dst & 0xFF;
        int outR = (sr * sa + dr * da * (255 - sa) / 255) / outA;
        int outG = (sg * sa + dg * da * (255 - sa) / 255) / outA;
        int outB = (sb * sa + db * da * (255 - sa) / 255) / outA;
        return (outA << 24) | (outR << 16) | (outG << 8) | outB;
    }

    private static void writeChunk(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
        writeInt(out, data.length);
        out.write(typeBytes, 0, typeBytes.length);
        out.write(data, 0, data.length);
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);
        writeInt(out, (int) crc.getValue());
    }

    private static void writeInt(ByteArrayOutputStream out, int value) {
        out.write((value >>> 24) & 0xFF);
        out.write((value >>> 16) & 0xFF);
        out.write((value >>> 8) & 0xFF);
        out.write(value & 0xFF);
    }

    private static void putInt(byte[] target, int offset, int value) {
        target[offset] = (byte) ((value >>> 24) & 0xFF);
        target[offset + 1] = (byte) ((value >>> 16) & 0xFF);
        target[offset + 2] = (byte) ((value >>> 8) & 0xFF);
        target[offset + 3] = (byte) (value & 0xFF);
    }
}
