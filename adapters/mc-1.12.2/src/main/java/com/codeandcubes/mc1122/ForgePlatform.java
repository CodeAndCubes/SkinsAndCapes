package com.codeandcubes.mc1122;

import com.codeandcubes.core.platform.LiveTexture;
import com.codeandcubes.core.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;

public final class ForgePlatform implements Platform {

    @Override
    public LiveTexture createLiveTexture(String name, int width, int height) {
        DynamicTexture texture = new DynamicTexture(width, height);
        ResourceLocation location = Minecraft.getMinecraft().getTextureManager()
                .getDynamicTextureLocation(name, texture);
        return new Live1122Texture(location, texture);
    }

    @Override
    public void runOnRenderThread(Runnable action) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isCallingFromMinecraftThread()) {
            action.run();
        } else {
            mc.addScheduledTask(action);
        }
    }

    @Override
    public long nowNanos() {
        return System.nanoTime();
    }

    @Override
    public void registerClientTick(Runnable perTick) {
        MinecraftForge.EVENT_BUS.register(new ClientTickBridge(perTick));
    }
}
