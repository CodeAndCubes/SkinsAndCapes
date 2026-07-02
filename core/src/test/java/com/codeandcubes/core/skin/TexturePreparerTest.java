package com.codeandcubes.core.skin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertNotNull(prepared.model());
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
}
