package com.codeandcubes.fabric1211;

import com.codeandcubes.core.platform.LiveTexture;
import com.codeandcubes.core.platform.Platform;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class FabricPlatform implements Platform {

    @Override
    public LiveTexture createLiveTexture(String name, int width, int height) {
        DynamicTexture texture = new DynamicTexture(new NativeImage(width, height, true));
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath("skinsandcapes", name);
        Minecraft.getInstance().getTextureManager().register(location, texture);
        return new Live1211Texture(location, texture);
    }

    @Override
    public void runOnRenderThread(Runnable action) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread()) {
            action.run();
        } else {
            mc.execute(action);
        }
    }

    @Override
    public long nowNanos() {
        return System.nanoTime();
    }

    @Override
    public void registerClientTick(Runnable perTick) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> perTick.run());
    }
}
