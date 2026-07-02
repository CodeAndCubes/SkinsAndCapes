package com.codeandcubes.core.anim;

public final class AnimationClock {

    private final FrameTimeline timeline;
    private final long startNanos;
    private int currentIndex;

    public AnimationClock(FrameTimeline timeline, long startNanos) {
        this.timeline = timeline;
        this.startNanos = startNanos;
        this.currentIndex = 0;
    }

    public boolean advance(long nowNanos) {
        long elapsedMillis = (nowNanos - startNanos) / 1_000_000L;
        int index = timeline.frameIndexAtElapsed(elapsedMillis);
        if (index != currentIndex) {
            currentIndex = index;
            return true;
        }
        return false;
    }

    public int currentIndex() {
        return currentIndex;
    }
}
