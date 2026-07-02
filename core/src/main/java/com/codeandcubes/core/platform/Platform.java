package com.codeandcubes.core.platform;

public interface Platform {

    LiveTexture createLiveTexture(String name, int width, int height);

    void runOnRenderThread(Runnable action);

    long nowNanos();

    void registerClientTick(Runnable perTick);
}
