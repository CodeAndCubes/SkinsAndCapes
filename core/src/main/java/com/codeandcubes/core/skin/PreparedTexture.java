package com.codeandcubes.core.skin;

import com.codeandcubes.core.anim.FrameTimeline;

public final class PreparedTexture {

    private final FrameTimeline timeline;
    private final SkinModel model;

    public PreparedTexture(FrameTimeline timeline, SkinModel model) {
        this.timeline = timeline;
        this.model = model;
    }

    public FrameTimeline timeline() {
        return timeline;
    }

    public SkinModel model() {
        return model;
    }
}
