package com.codeandcubes.core.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.image.PixelData;
import org.junit.jupiter.api.Test;

class FrameTimelineTest {

    private static FrameTimeline threeFrames(boolean loop) {
        Frame[] frames = new Frame[]{
                new Frame(100, new int[]{0}),
                new Frame(200, new int[]{0}),
                new Frame(300, new int[]{0})
        };
        return new FrameTimeline(1, 1, frames, loop);
    }

    @Test
    void stillImageHasSingleFrameAndIsNotAnimated() {
        FrameTimeline timeline = FrameTimeline.still(new PixelData(2, 2, new int[]{1, 2, 3, 4}));
        assertEquals(1, timeline.frameCount());
        assertFalse(timeline.animated());
        assertEquals(0, timeline.frameIndexAtElapsed(999999));
    }

    @Test
    void frameIndexFollowsCumulativeDurations() {
        FrameTimeline timeline = threeFrames(true);
        assertTrue(timeline.animated());
        assertEquals(600, timeline.totalDurationMillis());
        assertEquals(0, timeline.frameIndexAtElapsed(0));
        assertEquals(0, timeline.frameIndexAtElapsed(99));
        assertEquals(1, timeline.frameIndexAtElapsed(100));
        assertEquals(1, timeline.frameIndexAtElapsed(299));
        assertEquals(2, timeline.frameIndexAtElapsed(300));
        assertEquals(2, timeline.frameIndexAtElapsed(599));
    }

    @Test
    void loopingWrapsAroundTotalDuration() {
        FrameTimeline timeline = threeFrames(true);
        assertEquals(0, timeline.frameIndexAtElapsed(600));
        assertEquals(0, timeline.frameIndexAtElapsed(650));
        assertEquals(1, timeline.frameIndexAtElapsed(700));
    }

    @Test
    void nonLoopingClampsToLastFrame() {
        FrameTimeline timeline = threeFrames(false);
        assertEquals(2, timeline.frameIndexAtElapsed(600));
        assertEquals(2, timeline.frameIndexAtElapsed(10_000));
    }
}
