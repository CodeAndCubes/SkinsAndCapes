package com.codeandcubes.core.skin;

import com.codeandcubes.core.image.PixelData;

public final class SkinNormalizer {

    private SkinNormalizer() {
    }

    public static boolean isLegacy(PixelData image) {
        return image.height() * 2 == image.width();
    }

    public static PixelData toLegacy(PixelData src) {
        int w = src.width();
        int h = src.height();
        if (h * 2 == w) {
            return src;
        }
        if (h != w || w % 64 != 0) {
            return src;
        }
        int legacyHeight = w / 2;
        int[] out = new int[w * legacyHeight];
        System.arraycopy(src.argb(), 0, out, 0, out.length);
        return new PixelData(w, legacyHeight, out);
    }

    public static PixelData toModern(PixelData src) {
        int w = src.width();
        if (src.height() == w) {
            return src;
        }
        if (src.height() * 2 != w || w % 64 != 0) {
            return src;
        }
        int r = w / 64;
        int[] in = src.argb();
        int[] out = new int[w * w];
        System.arraycopy(in, 0, out, 0, in.length);

        copyRect(in, out, w, r, 4, 16, 16, 32, 4, 4);
        copyRect(in, out, w, r, 8, 16, 16, 32, 4, 4);
        copyRect(in, out, w, r, 0, 20, 24, 32, 4, 12);
        copyRect(in, out, w, r, 4, 20, 16, 32, 4, 12);
        copyRect(in, out, w, r, 8, 20, 8, 32, 4, 12);
        copyRect(in, out, w, r, 12, 20, 16, 32, 4, 12);
        copyRect(in, out, w, r, 44, 16, -8, 32, 4, 4);
        copyRect(in, out, w, r, 48, 16, -8, 32, 4, 4);
        copyRect(in, out, w, r, 40, 20, 0, 32, 4, 12);
        copyRect(in, out, w, r, 44, 20, -8, 32, 4, 12);
        copyRect(in, out, w, r, 48, 20, -16, 32, 4, 12);
        copyRect(in, out, w, r, 52, 20, -8, 32, 4, 12);

        setAreaOpaque(out, w, r, 0, 0, 32, 16);
        setAreaOpaque(out, w, r, 16, 16, 40, 32);
        setAreaOpaque(out, w, r, 40, 16, 56, 32);
        setAreaOpaque(out, w, r, 0, 16, 16, 32);
        setAreaOpaque(out, w, r, 32, 48, 48, 64);
        setAreaOpaque(out, w, r, 16, 48, 32, 64);

        setAreaTransparentIfSolid(out, w, r, 32, 0, 64, 16);
        setAreaTransparentIfSolid(out, w, r, 16, 32, 40, 48);
        setAreaTransparentIfSolid(out, w, r, 40, 32, 56, 48);
        setAreaTransparentIfSolid(out, w, r, 0, 32, 16, 48);
        setAreaTransparentIfSolid(out, w, r, 48, 48, 64, 64);
        setAreaTransparentIfSolid(out, w, r, 0, 48, 16, 64);

        return new PixelData(w, w, out);
    }

    public static SkinModel detectModel(PixelData image) {
        int w = image.width();
        if (image.height() != w || w % 64 != 0) {
            return null;
        }
        int r = w / 64;
        int[] px = image.argb();
        int background = px[(20 * r) * w + (63 * r)];
        boolean backgroundTransparent = ((background >>> 24) & 0xFF) == 0;
        for (int y = 20 * r; y < 32 * r; y++) {
            int row = y * w;
            for (int x = 54 * r; x < 56 * r; x++) {
                int c = px[row + x];
                boolean matches = backgroundTransparent
                        ? (((c >>> 24) & 0xFF) == 0)
                        : (c == background);
                if (!matches) {
                    return SkinModel.WIDE;
                }
            }
        }
        return SkinModel.SLIM;
    }

    private static void copyRect(int[] in, int[] out, int w, int r,
                                 int x, int y, int dx, int dy, int rectW, int rectH) {
        int sx = x * r;
        int sy = y * r;
        int tx = (x + dx) * r;
        int ty = (y + dy) * r;
        int ww = rectW * r;
        int hh = rectH * r;
        for (int i = 0; i < hh; i++) {
            int srcRow = (sy + i) * w + sx;
            int dstRow = (ty + i) * w + tx;
            for (int j = 0; j < ww; j++) {
                out[dstRow + (ww - 1 - j)] = in[srcRow + j];
            }
        }
    }

    private static void setAreaOpaque(int[] px, int w, int r, int x0, int y0, int x1, int y1) {
        int ax0 = x0 * r;
        int ay0 = y0 * r;
        int ax1 = x1 * r;
        int ay1 = y1 * r;
        for (int y = ay0; y < ay1; y++) {
            int row = y * w;
            for (int x = ax0; x < ax1; x++) {
                px[row + x] |= 0xFF000000;
            }
        }
    }

    private static void setAreaTransparentIfSolid(int[] px, int w, int r, int x0, int y0, int x1, int y1) {
        int ax0 = x0 * r;
        int ay0 = y0 * r;
        int ax1 = x1 * r;
        int ay1 = y1 * r;
        for (int y = ay0; y < ay1; y++) {
            int row = y * w;
            for (int x = ax0; x < ax1; x++) {
                if (((px[row + x] >>> 24) & 0xFF) < 128) {
                    return;
                }
            }
        }
        for (int y = ay0; y < ay1; y++) {
            int row = y * w;
            for (int x = ax0; x < ax1; x++) {
                px[row + x] &= 0x00FFFFFF;
            }
        }
    }
}
