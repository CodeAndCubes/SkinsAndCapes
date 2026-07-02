package com.codeandcubes.mc1710.mixin;

import com.codeandcubes.mc1710.ModelPlayer17;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderPlayer.class)
public abstract class MixinRenderPlayer {

    @Redirect(
        method = "<init>()V",
        at = @At(value = "NEW", target = "(F)Lnet/minecraft/client/model/ModelBiped;", ordinal = 0)
    )
    private static ModelBiped skinsandcapes$mainModel(float scale) {
        return new ModelPlayer17(scale);
    }
}
