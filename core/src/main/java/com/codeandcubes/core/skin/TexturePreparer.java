package com.codeandcubes.core.skin;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.anim.FrameTimeline;
import com.codeandcubes.core.image.Decoders;
import com.codeandcubes.core.image.PixelData;

public final class TexturePreparer {

    private final int hdMaxResolution;
    private final boolean animate;
    private final SkinEra era;

    public TexturePreparer(int hdMaxResolution, boolean animate, SkinEra era) {
        this.hdMaxResolution = hdMaxResolution;
        this.animate = animate;
        this.era = era;
    }

    public PreparedTexture prepareSkin(byte[] data, SkinModel requested) {
        FrameTimeline normalized = collapseIfStatic(normalizeSkin(Decoders.decode(data)));
        if (exceedsCap(normalized)) {
            return null;
        }
        SkinModel model = requested;
        if (model == null) {
            model = SkinNormalizer.detectModel(frameZero(normalized));
        }
        if (model == null) {
            model = SkinModel.WIDE;
        }
        return new PreparedTexture(normalized, model);
    }

    public PreparedTexture prepareTexture(byte[] data) {
        FrameTimeline timeline = collapseIfStatic(Decoders.decode(data));
        if (exceedsCap(timeline)) {
            return null;
        }
        return new PreparedTexture(timeline, null);
    }

    private FrameTimeline normalizeSkin(FrameTimeline decoded) {
        PixelData convertedFirst = convert(frameZero(decoded));
        if (convertedFirst.width() == decoded.width() && convertedFirst.height() == decoded.height()) {
            return decoded;
        }
        Frame[] frames = new Frame[decoded.frameCount()];
        for (int i = 0; i < frames.length; i++) {
            PixelData source = new PixelData(decoded.width(), decoded.height(), decoded.frame(i).argb());
            frames[i] = new Frame(decoded.frame(i).durationMillis(), convert(source).argb());
        }
        return new FrameTimeline(convertedFirst.width(), convertedFirst.height(), frames, decoded.loop());
    }

    private PixelData convert(PixelData image) {
        return era == SkinEra.LEGACY ? SkinNormalizer.toLegacy(image) : SkinNormalizer.toModern(image);
    }

    private FrameTimeline collapseIfStatic(FrameTimeline timeline) {
        if (animate || !timeline.animated()) {
            return timeline;
        }
        return FrameTimeline.still(frameZero(timeline));
    }

    private boolean exceedsCap(FrameTimeline timeline) {
        return hdMaxResolution > 0
                && (timeline.width() > hdMaxResolution || timeline.height() > hdMaxResolution);
    }

    private static PixelData frameZero(FrameTimeline timeline) {
        return new PixelData(timeline.width(), timeline.height(), timeline.frame(0).argb());
    }
}
