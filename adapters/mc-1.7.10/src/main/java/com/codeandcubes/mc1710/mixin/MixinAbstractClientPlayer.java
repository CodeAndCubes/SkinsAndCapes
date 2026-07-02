package com.codeandcubes.mc1710.mixin;

import com.codeandcubes.core.platform.ResolvedSkin;
import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.SkinService;
import com.codeandcubes.mc1710.SkinsAndCapes;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer {

    private GameIdentity skinsandcapes$identity() {
        GameProfile profile = ((AbstractClientPlayer) (Object) this).getGameProfile();
        return new GameIdentity(profile.getName(), profile.getId());
    }

    @Inject(method = "getLocationSkin()Lnet/minecraft/util/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void skinsandcapes$skin(CallbackInfoReturnable<ResourceLocation> cir) {
        SkinService service = SkinsAndCapes.SERVICE;
        if (service == null) {
            return;
        }
        GameIdentity identity = skinsandcapes$identity();
        service.request(identity);
        ResolvedSkin resolved = service.resolved(identity);
        if (resolved != null && resolved.hasSkin()) {
            cir.setReturnValue((ResourceLocation) resolved.skinTextureId());
        }
    }

    @Inject(method = "getLocationCape()Lnet/minecraft/util/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void skinsandcapes$cape(CallbackInfoReturnable<ResourceLocation> cir) {
        SkinService service = SkinsAndCapes.SERVICE;
        if (service == null) {
            return;
        }
        ResolvedSkin resolved = service.resolved(skinsandcapes$identity());
        if (resolved != null && resolved.hasCape()) {
            cir.setReturnValue((ResourceLocation) resolved.capeTextureId());
        }
    }

    @Inject(method = "func_152122_n()Z", at = @At("HEAD"), cancellable = true)
    private void skinsandcapes$hasCape(CallbackInfoReturnable<Boolean> cir) {
        SkinService service = SkinsAndCapes.SERVICE;
        if (service == null) {
            return;
        }
        ResolvedSkin resolved = service.resolved(skinsandcapes$identity());
        if (resolved != null && resolved.hasCape()) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
