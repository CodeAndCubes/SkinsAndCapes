package com.codeandcubes.core.anim;

import com.codeandcubes.core.image.PixelData;

public final class FrameTimeline {

    private final int width;
    private final int height;
    private final Frame[] frames;
    private final boolean loop;
    private final long totalDurationMillis;
    private final long[] endTimes;

    public FrameTimeline(int width, int height, Frame[] frames, boolean loop) {
        if (frames.length == 0) {
            throw new IllegalArgumentException("empty timeline");
        }
        this.width = width;
        this.height = height;
        this.frames = frames;
        this.loop = loop;
        long acc = 0;
        long[] ends = new long[frames.length];
        for (int i = 0; i < frames.length; i++) {
            acc += Math.max(0, frames[i].durationMillis());
            ends[i] = acc;
        }
        this.endTimes = ends;
        this.totalDurationMillis = acc;
    }

    public static FrameTimeline still(PixelData image) {
        Frame[] frames = new Frame[]{new Frame(0, image.argb())};
        return new FrameTimeline(image.width(), image.height(), frames, false);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int frameCount() {
        return frames.length;
    }

    public boolean loop() {
        return loop;
    }

    public boolean animated() {
        return frames.length > 1;
    }

    public long totalDurationMillis() {
        return totalDurationMillis;
    }

    public Frame frame(int index) {
        return frames[index];
    }

    public int frameIndexAtElapsed(long elapsedMillis) {
        if (frames.length <= 1 || totalDurationMillis <= 0) {
            return 0;
        }
        long t;
        if (loop) {
            t = elapsedMillis % totalDurationMillis;
            if (t < 0) {
                t += totalDurationMillis;
            }
        } else if (elapsedMillis >= totalDurationMillis) {
            return frames.length - 1;
        } else if (elapsedMillis < 0) {
            return 0;
        } else {
            t = elapsedMillis;
        }
        int lo = 0;
        int hi = frames.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (t < endTimes[mid]) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        return lo;
    }
}
