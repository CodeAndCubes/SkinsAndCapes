package com.codeandcubes.core.image;

import com.codeandcubes.core.anim.FrameTimeline;

public final class Decoders {

    private static final PngDecoder PNG = new PngDecoder();
    private static final GifDecoder GIF = new GifDecoder();
    private static final ApngDecoder APNG = new ApngDecoder();

    private Decoders() {
    }

    public static FrameTimeline decode(byte[] data) {
        switch (ImageFormat.sniff(data)) {
            case GIF:
                return GIF.decode(data);
            case APNG:
                try {
                    return APNG.decode(data);
                } catch (ImageDecodeException e) {
                    return PNG.decode(data);
                }
            case PNG:
            case UNKNOWN:
            default:
                return PNG.decode(data);
        }
    }
}
