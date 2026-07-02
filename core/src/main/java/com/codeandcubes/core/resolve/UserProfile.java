package com.codeandcubes.core.resolve;

import com.codeandcubes.core.skin.SkinModel;

public final class UserProfile {

    private static final UserProfile EMPTY = new UserProfile(null, null, null, null);

    private final String skinUrl;
    private final String capeUrl;
    private final String elytraUrl;
    private final SkinModel model;

    public UserProfile(String skinUrl, String capeUrl, String elytraUrl, SkinModel model) {
        this.skinUrl = skinUrl;
        this.capeUrl = capeUrl;
        this.elytraUrl = elytraUrl;
        this.model = model;
    }

    public static UserProfile empty() {
        return EMPTY;
    }

    public String skinUrl() {
        return skinUrl;
    }

    public String capeUrl() {
        return capeUrl;
    }

    public String elytraUrl() {
        return elytraUrl;
    }

    public SkinModel model() {
        return model;
    }

    public boolean hasSkin() {
        return skinUrl != null;
    }

    public boolean hasCape() {
        return capeUrl != null;
    }

    public boolean hasElytra() {
        return elytraUrl != null;
    }

    public boolean isEmpty() {
        return skinUrl == null && capeUrl == null && elytraUrl == null && model == null;
    }

    public UserProfile mix(UserProfile lower) {
        if (lower == null) {
            return this;
        }
        return new UserProfile(
                skinUrl != null ? skinUrl : lower.skinUrl,
                capeUrl != null ? capeUrl : lower.capeUrl,
                elytraUrl != null ? elytraUrl : lower.elytraUrl,
                model != null ? model : lower.model);
    }
}
