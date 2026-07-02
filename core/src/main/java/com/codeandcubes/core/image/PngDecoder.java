package com.codeandcubes.core.image;

import com.codeandcubes.core.anim.FrameTimeline;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

public final class PngDecoder implements ImageDecoder {

    @Override
    public FrameTimeline decode(byte[] data) {
        return FrameTimeline.still(Images.toPixelData(read(data)));
    }

    public static BufferedImage read(byte[] data) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
            if (image == null) {
                throw new ImageDecodeException("unsupported image data");
            }
            return image;
        } catch (IOException e) {
            throw new ImageDecodeException("failed to read image", e);
        }
    }
}
