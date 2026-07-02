package com.codeandcubes.core.image;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.codeandcubes.core.anim.FrameTimeline;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ImageFormatTest {

    private static byte[] png() throws IOException {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, 0xFF102030);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    @Test
    void sniffsGif() {
        assertEquals(ImageFormat.GIF, ImageFormat.sniff(TestBytes.twoFrameGif()));
    }

    @Test
    void sniffsPng() throws IOException {
        assertEquals(ImageFormat.PNG, ImageFormat.sniff(png()));
    }

    @Test
    void sniffsApngByAnimationControlChunk() {
        byte[] apng = TestBytes.hex("89504E470D0A1A0A" + "00000000" + "6163544C");
        assertEquals(ImageFormat.APNG, ImageFormat.sniff(apng));
    }

    @Test
    void sniffsUnknown() {
        assertEquals(ImageFormat.UNKNOWN, ImageFormat.sniff(new byte[]{1, 2, 3, 4, 5, 6, 7, 8}));
    }

    @Test
    void pngDecoderReadsStaticImage() throws IOException {
        FrameTimeline timeline = new PngDecoder().decode(png());
        assertEquals(2, timeline.width());
        assertEquals(2, timeline.height());
        assertEquals(1, timeline.frameCount());
        assertEquals(0xFF102030, timeline.frame(0).argb()[0]);
    }
}
