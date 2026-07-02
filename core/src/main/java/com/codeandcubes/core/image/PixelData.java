package com.codeandcubes.core.image;

public final class PixelData {

    private final int width;
    private final int height;
    private final int[] argb;

    public PixelData(int width, int height, int[] argb) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("size " + width + "x" + height);
        }
        if (argb.length != width * height) {
            throw new IllegalArgumentException("length " + argb.length + " != " + (width * height));
        }
        this.width = width;
        this.height = height;
        this.argb = argb;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int[] argb() {
        return argb;
    }

    public int pixel(int x, int y) {
        return argb[y * width + x];
    }

    public void setPixel(int x, int y, int value) {
        argb[y * width + x] = value;
    }

    public PixelData copy() {
        return new PixelData(width, height, argb.clone());
    }
}
