package com.codeandcubes.core.skin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.codeandcubes.core.image.PixelData;
import org.junit.jupiter.api.Test;

class SkinNormalizerTest {

    @Test
    void expandsLegacyAndMirrorsRightLegToLeftLeg() {
        int[] pixels = new int[64 * 32];
        PixelData legacy = new PixelData(64, 32, pixels);
        legacy.setPixel(4, 20, 0xFF00FF00);

        PixelData modern = SkinNormalizer.toModern(legacy);
        assertEquals(64, modern.width());
        assertEquals(64, modern.height());
        assertEquals(0xFF00FF00, modern.pixel(23, 52));
    }

    @Test
    void alreadyModernSkinIsUnchanged() {
        PixelData square = new PixelData(64, 64, new int[64 * 64]);
        assertEquals(square, SkinNormalizer.toModern(square));
    }

    @Test
    void detectsSlimWhenArmGapIsEmpty() {
        PixelData skin = new PixelData(64, 64, new int[64 * 64]);
        assertEquals(SkinModel.SLIM, SkinNormalizer.detectModel(skin));
    }

    @Test
    void detectsWideWhenArmGapFilled() {
        int[] pixels = new int[64 * 64];
        PixelData skin = new PixelData(64, 64, pixels);
        skin.setPixel(54, 20, 0xFF123456);
        assertEquals(SkinModel.WIDE, SkinNormalizer.detectModel(skin));
    }
}
