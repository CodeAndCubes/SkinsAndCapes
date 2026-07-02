package com.codeandcubes.mc1710;

import com.codeandcubes.core.platform.LiveTexture;
import com.codeandcubes.core.platform.Platform;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public final class ForgePlatform implements Platform {

    @Override
    public LiveTexture createLiveTexture(String name, int width, int height) {
        DynamicTexture texture = new DynamicTexture(width, height);
        ResourceLocation location = Minecraft.getMinecraft().getTextureManager()
                .getDynamicTextureLocation(name, texture);
        return new Live17Texture(location, texture);
    }

    @Override
    public void runOnRenderThread(Runnable action) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.func_152345_ab()) {
            action.run();
        } else {
            mc.func_152344_a(action);
        }
    }

    @Override
    public long nowNanos() {
        return System.nanoTime();
    }

    @Override
    public void registerClientTick(Runnable perTick) {
        FMLCommonHandler.instance().bus().register(new ClientTickBridge(perTick));
    }
}
