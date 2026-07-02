package com.codeandcubes.fabric1201;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.platform.LiveTexture;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class Live1201Texture implements LiveTexture {

    private final ResourceLocation location;
    private final DynamicTexture texture;

    public Live1201Texture(ResourceLocation location, DynamicTexture texture) {
        this.location = location;
        this.texture = texture;
    }

    @Override
    public Object id() {
        return location;
    }

    @Override
    public void uploadFrame(Frame frame, int width, int height) {
        NativeImage image = texture.getPixels();
        if (image == null) {
            return;
        }
        int[] abgr = frame.abgr();
        int index = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, abgr[index++]);
            }
        }
        texture.upload();
    }

    @Override
    public void close() {
        Minecraft.getInstance().getTextureManager().release(location);
    }
}
