package com.codeandcubes.core.skin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.anim.FrameTimeline;
import com.codeandcubes.core.image.TestBytes;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class TexturePreparerTest {

    private static byte[] png(int w, int h, int argb) throws Exception {
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                image.setRGB(x, y, argb);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    @Test
    void modernEraExpandsLegacySkinToSquareWithModel() throws Exception {
        PreparedTexture prepared = new TexturePreparer(512, true, SkinEra.MODERN).prepareSkin(png(64, 32, 0xFF808080), null);
        assertNotNull(prepared);
        assertEquals(64, prepared.timeline().width());
        assertEquals(64, prepared.timeline().height());
        assertEquals(SkinModel.WIDE, prepared.model());
    }

    @Test
    void legacyEraCropsModernSkinToTwoToOne() throws Exception {
        PreparedTexture prepared = new TexturePreparer(512, true, SkinEra.LEGACY).prepareSkin(png(64, 64, 0xFF204060), null);
        assertNotNull(prepared);
        assertEquals(64, prepared.timeline().width());
        assertEquals(32, prepared.timeline().height());
    }

    @Test
    void legacyEraKeepsLegacySkinUnchanged() throws Exception {
        PreparedTexture prepared = new TexturePreparer(512, true, SkinEra.LEGACY).prepareSkin(png(64, 32, 0xFF204060), null);
        assertEquals(64, prepared.timeline().width());
        assertEquals(32, prepared.timeline().height());
    }

    @Test
    void oversizedTextureRejected() throws Exception {
        assertNull(new TexturePreparer(32, true, SkinEra.MODERN).prepareTexture(png(64, 64, 0xFFFFFFFF)));
    }

    @Test
    void requestedModelOverridesDetection() throws Exception {
        PreparedTexture prepared = new TexturePreparer(512, true, SkinEra.MODERN)
                .prepareSkin(png(64, 64, 0xFFFFFFFF), SkinModel.SLIM);
        assertEquals(SkinModel.SLIM, prepared.model());
    }

    @Test
    void animationDisabledCollapsesToSingleFrame() {
        PreparedTexture prepared = new TexturePreparer(512, false, SkinEra.MODERN).prepareTexture(TestBytes.twoFrameGif());
        assertNotNull(prepared);
        assertFalse(prepared.timeline().animated());
        assertEquals(1, prepared.timeline().frameCount());
    }

    @Test
    void animationEnabledKeepsFrames() {
        assertTrue(new TexturePreparer(512, true, SkinEra.MODERN).prepareTexture(TestBytes.twoFrameGif()).timeline().animated());
    }

    @Test
    void skinAndCapeHaveIndependentLayouts() throws Exception {
        TexturePreparer preparer = new TexturePreparer(0, true, SkinEra.MODERN);
        for (int scale : new int[] {1, 2, 4}) {
            int width = 64 * scale;
            for (int height : new int[] {width / 2, width}) {
                BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                image.setRGB(3 * scale, 17 * scale - 1, 0xFF123456);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(image, "png", out);
                byte[] data = out.toByteArray();
                PreparedTexture skin = preparer.prepareSkin(data, null);
                assertEquals(width, skin.timeline().height());
                if (width != height) {
                    assertEquals(SkinModel.WIDE, skin.model());
                }
                PreparedTexture cape = preparer.prepareCape(data);
                assertEquals(width, cape.timeline().width());
                assertEquals(width / 2, cape.timeline().height());
                assertEquals(0xFF123456, cape.timeline().frame(0).argb()[(17 * scale - 1) * width + 3 * scale]);
            }
        }
    }

    @Test
    void keepsSquareCapeWithVisibleLowerHalfAndHonorsSizeLimit() throws Exception {
        byte[] data = png(64, 64, 0xFF112233);
        assertEquals(64, new TexturePreparer(0, true, SkinEra.MODERN).prepareCape(data).timeline().height());
        assertNull(new TexturePreparer(32, true, SkinEra.MODERN).prepareCape(data));
    }

    @Test
    void animatedCapeUsesOneLayoutAcrossFrames() {
        int[] pixels = new int[64 * 64];
        Frame first = new Frame(80, pixels);
        pixels[16 * 64 + 1] = 0xFF123456;
        Frame second = new Frame(120, pixels);
        TexturePreparer preparer = new TexturePreparer(0, true, SkinEra.MODERN);
        FrameTimeline padded = new FrameTimeline(64, 64, new Frame[]{first, second}, true);
        FrameTimeline cape = preparer.prepareCape(padded).timeline();
        assertEquals(32, cape.height());
        assertEquals(2, cape.frameCount());
        assertTrue(cape.loop());
        assertEquals(80, cape.frame(0).durationMillis());
        assertEquals(120, cape.frame(1).durationMillis());
        assertEquals(0xFF123456, cape.frame(1).argb()[16 * 64 + 1]);

        pixels[32 * 64] = 0xFF123456;
        FrameTimeline full = new FrameTimeline(64, 64, new Frame[]{first, new Frame(120, pixels)}, true);
        assertEquals(64, preparer.prepareCape(full).timeline().height());
    }
}
