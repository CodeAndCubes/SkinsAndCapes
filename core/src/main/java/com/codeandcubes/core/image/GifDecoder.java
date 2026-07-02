package com.codeandcubes.core.image;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.anim.FrameTimeline;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class GifDecoder implements ImageDecoder {

    private static final int MAX_STACK_SIZE = 4096;
    private static final int MAX_DIMENSION = 4096;
    private static final long MAX_PIXELS = 4096L * 4096L;

    @Override
    public FrameTimeline decode(byte[] data) {
        try {
            return new State(data).run();
        } catch (ImageDecodeException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ImageDecodeException("failed to decode gif", e);
        }
    }

    private static final class State {

        private final byte[] d;
        private int pos;

        private int width;
        private int height;
        private int[] globalColorTable;

        private int delayMillis;
        private int transparentIndex = -1;
        private int disposal;

        private int[] canvas;
        private int[] restoreCanvas;

        private final List<Frame> frames = new ArrayList<>();
        private boolean loop = false;

        State(byte[] d) {
            this.d = d;
        }

        FrameTimeline run() {
            readHeader();
            canvas = new int[width * height];
            readBlocks();
            if (frames.isEmpty()) {
                throw new ImageDecodeException("gif: no frames decoded");
            }
            return new FrameTimeline(width, height, frames.toArray(new Frame[0]), loop);
        }

        private int u8() {
            return d[pos++] & 0xFF;
        }

        private int u16() {
            int v = (d[pos] & 0xFF) | ((d[pos + 1] & 0xFF) << 8);
            pos += 2;
            return v;
        }

        private void readHeader() {
            if (d.length < 13) {
                throw new ImageDecodeException("gif: truncated header");
            }
            String signature = new String(d, 0, 3, StandardCharsets.US_ASCII);
            if (!signature.equals("GIF")) {
                throw new ImageDecodeException("gif: bad signature");
            }
            pos = 6;
            width = u16();
            height = u16();
            if (width <= 0 || height <= 0 || width > MAX_DIMENSION || height > MAX_DIMENSION
                    || (long) width * height > MAX_PIXELS) {
                throw new ImageDecodeException("gif: unsupported dimensions " + width + "x" + height);
            }
            int packed = u8();
            pos += 2;
            boolean hasGct = (packed & 0x80) != 0;
            int gctSize = 2 << (packed & 0x07);
            if (hasGct) {
                globalColorTable = readColorTable(gctSize);
            }
        }

        private int[] readColorTable(int size) {
            int[] table = new int[size];
            for (int i = 0; i < size; i++) {
                int r = u8();
                int g = u8();
                int b = u8();
                table[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
            return table;
        }

        private void readBlocks() {
            boolean done = false;
            while (!done && pos < d.length) {
                int block = u8();
                switch (block) {
                    case 0x2C:
                        readImage();
                        break;
                    case 0x21:
                        readExtension();
                        break;
                    case 0x3B:
                        done = true;
                        break;
                    case 0x00:
                        break;
                    default:
                        done = true;
                        break;
                }
            }
        }

        private void readExtension() {
            int label = u8();
            if (label == 0xF9) {
                readGraphicControl();
            } else if (label == 0xFF) {
                readApplicationExtension();
            } else {
                skipSubBlocks();
            }
        }

        private void readApplicationExtension() {
            int size = u8();
            if (size > 0 && pos + size <= d.length) {
                String id = new String(d, pos, Math.min(size, 11), StandardCharsets.US_ASCII);
                if (id.startsWith("NETSCAPE")) {
                    loop = true;
                }
            }
            pos = Math.min(d.length, pos + size);
            skipSubBlocks();
        }

        private void readGraphicControl() {
            u8();
            int packed = u8();
            disposal = (packed >> 2) & 0x07;
            boolean transparency = (packed & 0x01) != 0;
            int delay = u16();
            int tIndex = u8();
            transparentIndex = transparency ? tIndex : -1;
            delayMillis = delay * 10;
            skipSubBlocks();
        }

        private void skipSubBlocks() {
            int size;
            while (pos < d.length && (size = u8()) != 0) {
                pos = Math.min(d.length, pos + size);
            }
        }

        private byte[] readDataSubBlocks() {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int size;
            while (pos < d.length && (size = u8()) != 0) {
                int available = Math.min(size, d.length - pos);
                out.write(d, pos, available);
                pos += available;
                if (available < size) {
                    break;
                }
            }
            return out.toByteArray();
        }

        private void readImage() {
            int ix = u16();
            int iy = u16();
            int iw = u16();
            int ih = u16();
            if (iw <= 0 || ih <= 0 || (long) iw * ih > MAX_PIXELS) {
                throw new ImageDecodeException("gif: unsupported frame " + iw + "x" + ih);
            }
            int packed = u8();
            boolean hasLct = (packed & 0x80) != 0;
            boolean interlace = (packed & 0x40) != 0;
            int lctSize = 2 << (packed & 0x07);
            int[] active = hasLct ? readColorTable(lctSize) : globalColorTable;
            if (active == null) {
                throw new ImageDecodeException("gif: missing color table");
            }

            int minCodeSize = u8();
            byte[] lzw = readDataSubBlocks();
            int[] indices = lzwDecode(lzw, minCodeSize, iw * ih);

            if (disposal == 3) {
                restoreCanvas = canvas.clone();
            }

            drawFrame(indices, ix, iy, iw, ih, interlace, active);
            frames.add(new Frame(clampDelay(delayMillis), canvas));
            applyDisposal(ix, iy, iw, ih);

            transparentIndex = -1;
            delayMillis = 0;
            disposal = 0;
        }

        private void drawFrame(int[] indices, int ix, int iy, int iw, int ih, boolean interlace, int[] table) {
            if (interlace) {
                int[] starts = {0, 4, 2, 1};
                int[] increments = {8, 8, 4, 2};
                int srcRow = 0;
                for (int pass = 0; pass < 4; pass++) {
                    for (int line = starts[pass]; line < ih; line += increments[pass]) {
                        drawRow(indices, srcRow, ix, iy, iw, line, table);
                        srcRow++;
                    }
                }
            } else {
                for (int line = 0; line < ih; line++) {
                    drawRow(indices, line, ix, iy, iw, line, table);
                }
            }
        }

        private void drawRow(int[] indices, int srcRow, int ix, int iy, int iw, int destLine, int[] table) {
            int cy = iy + destLine;
            if (cy < 0 || cy >= height) {
                return;
            }
            int rowStart = srcRow * iw;
            for (int x = 0; x < iw; x++) {
                int index = indices[rowStart + x];
                if (index == transparentIndex || index >= table.length) {
                    continue;
                }
                int cx = ix + x;
                if (cx < 0 || cx >= width) {
                    continue;
                }
                canvas[cy * width + cx] = table[index];
            }
        }

        private void applyDisposal(int ix, int iy, int iw, int ih) {
            if (disposal == 2) {
                for (int y = 0; y < ih; y++) {
                    int cy = iy + y;
                    if (cy < 0 || cy >= height) {
                        continue;
                    }
                    for (int x = 0; x < iw; x++) {
                        int cx = ix + x;
                        if (cx < 0 || cx >= width) {
                            continue;
                        }
                        canvas[cy * width + cx] = 0x00000000;
                    }
                }
            } else if (disposal == 3 && restoreCanvas != null) {
                System.arraycopy(restoreCanvas, 0, canvas, 0, canvas.length);
            }
        }

        private int clampDelay(int millis) {
            return millis <= 10 ? 100 : millis;
        }

        private int[] lzwDecode(byte[] data, int minCodeSize, int pixelCount) {
            if (minCodeSize < 2 || minCodeSize > 8) {
                throw new ImageDecodeException("gif: bad lzw code size");
            }
            final int clear = 1 << minCodeSize;
            final int endOfInfo = clear + 1;
            int codeSize = minCodeSize + 1;
            int codeMask = (1 << codeSize) - 1;
            int available = clear + 2;

            int[] prefix = new int[MAX_STACK_SIZE];
            int[] suffix = new int[MAX_STACK_SIZE];
            int[] stack = new int[MAX_STACK_SIZE + 1];
            for (int i = 0; i < clear; i++) {
                suffix[i] = i;
            }

            int[] dest = new int[pixelCount];
            int datum = 0;
            int bits = 0;
            int bytePos = 0;
            int top = 0;
            int pi = 0;
            int first = 0;
            int oldCode = -1;

            while (pi < pixelCount) {
                if (top == 0) {
                    if (bits < codeSize) {
                        if (bytePos >= data.length) {
                            break;
                        }
                        datum += (data[bytePos] & 0xFF) << bits;
                        bits += 8;
                        bytePos++;
                        continue;
                    }
                    int code = datum & codeMask;
                    datum >>>= codeSize;
                    bits -= codeSize;

                    if (code == clear) {
                        codeSize = minCodeSize + 1;
                        codeMask = (1 << codeSize) - 1;
                        available = clear + 2;
                        oldCode = -1;
                        continue;
                    }
                    if (code == endOfInfo) {
                        break;
                    }
                    if (oldCode == -1) {
                        stack[top++] = suffix[code];
                        oldCode = code;
                        first = code;
                        continue;
                    }
                    int inCode = code;
                    if (code >= available) {
                        stack[top++] = first;
                        code = oldCode;
                    }
                    while (code >= clear) {
                        stack[top++] = suffix[code];
                        code = prefix[code];
                    }
                    first = suffix[code];
                    stack[top++] = first;
                    if (available < MAX_STACK_SIZE) {
                        prefix[available] = oldCode;
                        suffix[available] = first;
                        available++;
                        if ((available & codeMask) == 0 && available < MAX_STACK_SIZE) {
                            codeSize++;
                            codeMask += available;
                        }
                    }
                    oldCode = inCode;
                }
                top--;
                dest[pi++] = stack[top];
            }
            return dest;
        }
    }
}
