package com.codeandcubes.mc1122;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.platform.LiveTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public final class Live1122Texture implements LiveTexture {

    private final ResourceLocation location;
    private final DynamicTexture texture;

    public Live1122Texture(ResourceLocation location, DynamicTexture texture) {
        this.location = location;
        this.texture = texture;
    }

    @Override
    public Object id() {
        return location;
    }

    @Override
    public void uploadFrame(Frame frame, int width, int height) {
        int[] target = texture.getTextureData();
        int[] argb = frame.argb();
        System.arraycopy(argb, 0, target, 0, Math.min(target.length, argb.length));
        texture.updateDynamicTexture();
    }

    @Override
    public void close() {
        Minecraft.getMinecraft().getTextureManager().deleteTexture(location);
    }
}
