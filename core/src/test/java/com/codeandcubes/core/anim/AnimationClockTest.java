package com.codeandcubes.core.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AnimationClockTest {

    private static long millis(long value) {
        return value * 1_000_000L;
    }

    private static FrameTimeline timeline() {
        Frame[] frames = new Frame[]{
                new Frame(100, new int[]{0}),
                new Frame(100, new int[]{0}),
                new Frame(100, new int[]{0})
        };
        return new FrameTimeline(1, 1, frames, true);
    }

    @Test
    void advanceReturnsTrueOnlyWhenFrameChanges() {
        AnimationClock clock = new AnimationClock(timeline(), 0L);
        assertFalse(clock.advance(millis(50)));
        assertEquals(0, clock.currentIndex());
        assertTrue(clock.advance(millis(120)));
        assertEquals(1, clock.currentIndex());
        assertFalse(clock.advance(millis(150)));
        assertTrue(clock.advance(millis(230)));
        assertEquals(2, clock.currentIndex());
    }
}
