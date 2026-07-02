package com.codeandcubes.core.image;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.anim.FrameTimeline;
import org.junit.jupiter.api.Test;

class GifDecoderTest {

    @Test
    void decodesTwoFrameAnimationWithColorsAndDelays() {
        FrameTimeline timeline = new GifDecoder().decode(TestBytes.twoFrameGif());
        assertEquals(1, timeline.width());
        assertEquals(1, timeline.height());
        assertEquals(2, timeline.frameCount());
        assertTrue(timeline.animated());

        assertEquals(0xFFFF0000, timeline.frame(0).argb()[0]);
        assertEquals(0xFF0000FF, timeline.frame(1).argb()[0]);
        assertEquals(100, timeline.frame(0).durationMillis());
        assertEquals(200, timeline.frame(1).durationMillis());
    }

    @Test
    void decodersFacadeRoutesGifToAnimatedTimeline() {
        FrameTimeline timeline = Decoders.decode(TestBytes.twoFrameGif());
        assertTrue(timeline.animated());
        assertEquals(2, timeline.frameCount());
    }

    @Test
    void netscapeExtensionEnablesLooping() {
        assertTrue(new GifDecoder().decode(TestBytes.twoFrameGifLooping()).loop());
    }

    @Test
    void missingNetscapeExtensionMeansNoLoop() {
        assertFalse(new GifDecoder().decode(TestBytes.twoFrameGif()).loop());
    }

    @Test
    void truncatedGifThrowsImageDecodeException() {
        assertThrows(ImageDecodeException.class, () -> new GifDecoder().decode(TestBytes.truncatedGif()));
    }
}
