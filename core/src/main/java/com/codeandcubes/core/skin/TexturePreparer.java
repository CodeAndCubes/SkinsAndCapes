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
        FrameTimeline decoded = Decoders.decode(data);
        if (exceedsCap(decoded)) {
            return null;
        }
        FrameTimeline normalized = normalize(collapseIfStatic(decoded), era);
        SkinModel model = requested;
        if (model == null) {
            model = SkinNormalizer.detectModel(frameZero(decoded));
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

    public PreparedTexture prepareCape(byte[] data) {
        return prepareCape(Decoders.decode(data));
    }

    PreparedTexture prepareCape(FrameTimeline decoded) {
        if (exceedsCap(decoded)) {
            return null;
        }
        boolean padded = hasTransparentLowerHalf(decoded);
        FrameTimeline timeline = collapseIfStatic(decoded);
        return new PreparedTexture(padded ? normalize(timeline, SkinEra.LEGACY) : timeline, null);
    }

    private static boolean hasTransparentLowerHalf(FrameTimeline timeline) {
        if (timeline.width() != timeline.height() || timeline.width() % 64 != 0) {
            return false;
        }
        for (int i = 0; i < timeline.frameCount(); i++) {
            int[] pixels = timeline.frame(i).argb();
            for (int j = pixels.length / 2; j < pixels.length; j++) {
                if ((pixels[j] >>> 24) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static FrameTimeline normalize(FrameTimeline decoded, SkinEra target) {
        PixelData convertedFirst = convert(frameZero(decoded), target);
        if (convertedFirst.width() == decoded.width() && convertedFirst.height() == decoded.height()) {
            return decoded;
        }
        Frame[] frames = new Frame[decoded.frameCount()];
        frames[0] = new Frame(decoded.frame(0).durationMillis(), convertedFirst.argb());
        for (int i = 1; i < frames.length; i++) {
            PixelData source = new PixelData(decoded.width(), decoded.height(), decoded.frame(i).argb());
            frames[i] = new Frame(decoded.frame(i).durationMillis(), convert(source, target).argb());
        }
        return new FrameTimeline(convertedFirst.width(), convertedFirst.height(), frames, decoded.loop());
    }

    private static PixelData convert(PixelData image, SkinEra target) {
        return target == SkinEra.LEGACY ? SkinNormalizer.toLegacy(image) : SkinNormalizer.toModern(image);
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
