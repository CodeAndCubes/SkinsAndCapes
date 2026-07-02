package com.codeandcubes.core.source;

import com.codeandcubes.core.config.SourceConfig;
import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.UserProfile;
import com.codeandcubes.core.skin.SkinModel;

public final class DirectSource implements ProfileSource {

    private final SourceConfig config;

    public DirectSource(SourceConfig config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.name();
    }

    @Override
    public int priority() {
        return config.priority();
    }

    @Override
    public UserProfile resolve(GameIdentity identity) {
        String skin = UrlTemplate.expand(config.skinTemplate(), identity);
        String cape = UrlTemplate.expand(config.capeTemplate(), identity);
        String elytra = UrlTemplate.expand(config.elytraTemplate(), identity);
        SkinModel model = SkinModel.fromName(config.modelName());
        return new UserProfile(skin, cape, elytra, model);
    }
}
