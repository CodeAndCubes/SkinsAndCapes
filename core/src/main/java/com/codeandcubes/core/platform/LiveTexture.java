package com.codeandcubes.core.platform;

import com.codeandcubes.core.anim.Frame;

public interface LiveTexture {

    Object id();

    void uploadFrame(Frame frame, int width, int height);

    void close();
}
