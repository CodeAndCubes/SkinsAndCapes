package com.codeandcubes.core.source;

import com.codeandcubes.core.config.SourceConfig;
import com.codeandcubes.core.http.HttpClient;
import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.UserProfile;
import com.codeandcubes.core.skin.SkinModel;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public final class ApiSource implements ProfileSource {

    private final SourceConfig config;
    private final HttpClient http;

    public ApiSource(SourceConfig config, HttpClient http) {
        this.config = config;
        this.http = http;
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
    public UserProfile resolve(GameIdentity identity) throws Exception {
        String url = UrlTemplate.expand(config.apiUrl(), identity);
        if (url == null || url.isEmpty()) {
            return UserProfile.empty();
        }
        switch (config.apiFormat()) {
            case REDIRECT:
                return new UserProfile(url, null, null, SkinModel.fromName(config.modelName()));
            case TEXT: {
                String body = http.getText(url).trim();
                if (body.isEmpty()) {
                    return UserProfile.empty();
                }
                return new UserProfile(body, null, null, SkinModel.fromName(config.modelName()));
            }
            case JSON:
            default:
                return parseJson(http.getText(url));
        }
    }

    private UserProfile parseJson(String body) {
        JsonElement rootEl = new JsonParser().parse(body);
        if (!rootEl.isJsonObject()) {
            return UserProfile.empty();
        }
        JsonObject root = rootEl.getAsJsonObject();
        String skin = JsonPath.getString(root, config.jsonPaths().get("skin"));
        String cape = JsonPath.getString(root, config.jsonPaths().get("cape"));
        String elytra = JsonPath.getString(root, config.jsonPaths().get("elytra"));
        String modelText = JsonPath.getString(root, config.jsonPaths().get("model"));
        SkinModel apiModel = modelText != null ? SkinModel.fromName(modelText) : null;
        SkinModel model = apiModel != null ? apiModel : SkinModel.fromName(config.modelName());
        return new UserProfile(skin, cape, elytra, model);
    }
}
