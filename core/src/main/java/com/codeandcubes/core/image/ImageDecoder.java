package com.codeandcubes.core.image;

import com.codeandcubes.core.anim.FrameTimeline;

public interface ImageDecoder {

    FrameTimeline decode(byte[] data);
}
