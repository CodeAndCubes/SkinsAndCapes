package com.codeandcubes.fabric1211.mixin;

import com.codeandcubes.core.platform.ResolvedSkin;
import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.SkinService;
import com.codeandcubes.core.skin.SkinModel;
import com.codeandcubes.fabric1211.SkinsAndCapesClient;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerInfo.class)
public abstract class MixinPlayerInfo {

    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin skinsandcapes$getSkin(PlayerSkin original) {
        SkinService service = SkinsAndCapesClient.SERVICE;
        if (service == null) {
            return original;
        }
        GameProfile profile = ((PlayerInfo) (Object) this).getProfile();
        GameIdentity identity = new GameIdentity(profile.getName(), profile.getId());
        service.request(identity);
        ResolvedSkin resolved = service.resolved(identity);
        if (resolved == null) {
            return original;
        }
        ResourceLocation texture = resolved.hasSkin()
                ? (ResourceLocation) resolved.skinTextureId()
                : original.texture();
        ResourceLocation cape = resolved.hasCape()
                ? (ResourceLocation) resolved.capeTextureId()
                : original.capeTexture();
        ResourceLocation elytra = resolved.hasElytra()
                ? (ResourceLocation) resolved.elytraTextureId()
                : original.elytraTexture();
        PlayerSkin.Model model = resolved.hasSkin()
                ? (resolved.model() == SkinModel.SLIM ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE)
                : original.model();
        return new PlayerSkin(texture, original.textureUrl(), cape, elytra, model, original.secure());
    }
}
