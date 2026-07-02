package com.codeandcubes.core.platform;

import com.codeandcubes.core.anim.AnimationClock;
import com.codeandcubes.core.anim.FrameTimeline;

public final class SkinAnimator {

    private final FrameTimeline timeline;
    private final AnimationClock clock;
    private final LiveTexture texture;

    public SkinAnimator(FrameTimeline timeline, LiveTexture texture, long startNanos) {
        this.timeline = timeline;
        this.texture = texture;
        this.clock = new AnimationClock(timeline, startNanos);
        texture.uploadFrame(timeline.frame(0), timeline.width(), timeline.height());
    }

    public void tick(long nowNanos) {
        if (timeline.animated() && clock.advance(nowNanos)) {
            texture.uploadFrame(timeline.frame(clock.currentIndex()), timeline.width(), timeline.height());
        }
    }

    public Object textureId() {
        return texture.id();
    }

    public boolean animated() {
        return timeline.animated();
    }

    public int width() {
        return timeline.width();
    }

    public int height() {
        return timeline.height();
    }

    public void close() {
        texture.close();
    }
}
