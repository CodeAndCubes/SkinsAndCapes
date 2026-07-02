package com.codeandcubes.core.platform;

import com.codeandcubes.core.skin.SkinModel;

public final class ResolvedSkin {

    private final Object skinTextureId;
    private final Object capeTextureId;
    private final Object elytraTextureId;
    private final SkinModel model;

    public ResolvedSkin(Object skinTextureId, Object capeTextureId, Object elytraTextureId, SkinModel model) {
        this.skinTextureId = skinTextureId;
        this.capeTextureId = capeTextureId;
        this.elytraTextureId = elytraTextureId;
        this.model = model;
    }

    public Object skinTextureId() {
        return skinTextureId;
    }

    public Object capeTextureId() {
        return capeTextureId;
    }

    public Object elytraTextureId() {
        return elytraTextureId;
    }

    public SkinModel model() {
        return model;
    }

    public boolean hasSkin() {
        return skinTextureId != null;
    }

    public boolean hasCape() {
        return capeTextureId != null;
    }

    public boolean hasElytra() {
        return elytraTextureId != null;
    }
}
