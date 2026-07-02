package com.codeandcubes.core.image;

import java.awt.image.BufferedImage;

public final class Images {

    private Images() {
    }

    public static PixelData toPixelData(BufferedImage image) {
        int w = image.getWidth();
        int h = image.getHeight();
        int[] argb = new int[w * h];
        image.getRGB(0, 0, w, h, argb, 0, w);
        return new PixelData(w, h, argb);
    }
}
