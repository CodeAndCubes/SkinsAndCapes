package com.codeandcubes.fabric1201.mixin;

import com.codeandcubes.core.platform.ResolvedSkin;
import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.SkinService;
import com.codeandcubes.core.skin.SkinModel;
import com.codeandcubes.fabric1201.SkinsAndCapesClient;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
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

    @Inject(method = "getSkinTextureLocation()Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void skinsandcapes$skin(CallbackInfoReturnable<ResourceLocation> cir) {
        SkinService service = SkinsAndCapesClient.SERVICE;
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

    @Inject(method = "getCloakTextureLocation()Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void skinsandcapes$cape(CallbackInfoReturnable<ResourceLocation> cir) {
        SkinService service = SkinsAndCapesClient.SERVICE;
        if (service == null) {
            return;
        }
        ResolvedSkin resolved = service.resolved(skinsandcapes$identity());
        if (resolved != null && resolved.hasCape()) {
            cir.setReturnValue((ResourceLocation) resolved.capeTextureId());
        }
    }

    @Inject(method = "getModelName()Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
    private void skinsandcapes$model(CallbackInfoReturnable<String> cir) {
        SkinService service = SkinsAndCapesClient.SERVICE;
        if (service == null) {
            return;
        }
        ResolvedSkin resolved = service.resolved(skinsandcapes$identity());
        if (resolved != null && resolved.hasSkin()) {
            cir.setReturnValue(resolved.model() == SkinModel.SLIM ? "slim" : "default");
        }
    }
}
