package com.codeandcubes.core.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

public final class ConfigLoader {

    private ConfigLoader() {
    }

    public static SkinConfig parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            return SkinConfig.defaults();
        }
        JsonElement rootEl;
        try {
            rootEl = new JsonParser().parse(json);
        } catch (RuntimeException e) {
            return SkinConfig.defaults();
        }
        if (!rootEl.isJsonObject()) {
            return SkinConfig.defaults();
        }
        JsonObject root = rootEl.getAsJsonObject();
        SkinConfig.Builder b = SkinConfig.builder()
                .enableSkin(getBool(root, "enableSkin", true))
                .enableCape(getBool(root, "enableCape", true))
                .enableElytra(getBool(root, "enableElytra", false))
                .enableAnimation(getBool(root, "enableAnimation", true))
                .cacheTtlSeconds(getInt(root, "cacheTtlSeconds", 90))
                .assetCacheDays(getInt(root, "assetCacheDays", 30))
                .hdMaxResolution(getInt(root, "hdMaxResolution", 512))
                .userAgent(getString(root, "userAgent", "SkinsAndCapes"))
                .loadlistUrl(emptyToNull(getString(root, "loadlistUrl", null)));
        for (SourceConfig source : parseSources(root.get("loadlist"))) {
            b.addSource(source);
        }
        return b.build();
    }

    public static List<SourceConfig> parseLoadlist(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        JsonElement el;
        try {
            el = new JsonParser().parse(json);
        } catch (RuntimeException e) {
            return new ArrayList<>();
        }
        if (el.isJsonArray()) {
            return parseSources(el);
        }
        if (el.isJsonObject()) {
            return parseSources(el.getAsJsonObject().get("loadlist"));
        }
        return new ArrayList<>();
    }

    private static List<SourceConfig> parseSources(JsonElement listEl) {
        List<SourceConfig> out = new ArrayList<>();
        if (listEl == null || !listEl.isJsonArray()) {
            return out;
        }
        JsonArray array = listEl.getAsJsonArray();
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                out.add(parseSource(el.getAsJsonObject()));
            }
        }
        return out;
    }

    private static SourceConfig parseSource(JsonObject o) {
        JsonObject jsonMap = (o.has("json") && o.get("json").isJsonObject()) ? o.getAsJsonObject("json") : null;
        return SourceConfig.builder(getString(o, "name", "source"))
                .type(SourceType.fromName(getString(o, "type", "direct")))
                .priority(getInt(o, "priority", 100))
                .skinTemplate(getString(o, "skin", null))
                .capeTemplate(getString(o, "cape", null))
                .elytraTemplate(getString(o, "elytra", null))
                .modelName(getString(o, "model", null))
                .apiUrl(getString(o, "url", null))
                .apiFormat(ApiFormat.fromName(getString(o, "format", "json")))
                .jsonPath("skin", pathOr(jsonMap, "skin", "textures.skin.url"))
                .jsonPath("cape", pathOr(jsonMap, "cape", "textures.cape.url"))
                .jsonPath("elytra", pathOr(jsonMap, "elytra", "textures.elytra.url"))
                .jsonPath("model", pathOr(jsonMap, "model", "textures.skin.model"))
                .build();
    }

    public static String defaultConfigJson() {
        return DEFAULT_JSON;
    }

    private static String pathOr(JsonObject jsonMap, String key, String fallback) {
        if (jsonMap != null && jsonMap.has(key) && jsonMap.get(key).isJsonPrimitive()) {
            return jsonMap.get(key).getAsString();
        }
        return fallback;
    }

    private static String emptyToNull(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value;
    }

    private static boolean getBool(JsonObject o, String key, boolean fallback) {
        return (o.has(key) && o.get(key).isJsonPrimitive()) ? o.get(key).getAsBoolean() : fallback;
    }

    private static int getInt(JsonObject o, String key, int fallback) {
        try {
            return (o.has(key) && o.get(key).isJsonPrimitive()) ? o.get(key).getAsInt() : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String getString(JsonObject o, String key, String fallback) {
        return (o.has(key) && o.get(key).isJsonPrimitive()) ? o.get(key).getAsString() : fallback;
    }

    private static final String DEFAULT_JSON = "{\n"
            + "  \"_readme\": \"SkinsAndCapes config. Add your skin/cape sources to 'loadlist'. Placeholders: {nickname}, {uuid}, {uuid_dashed}. While 'loadlist' is empty the mod changes nothing and vanilla skins are kept. See '_examples' for the two source shapes.\",\n"
            + "  \"enableSkin\": true,\n"
            + "  \"enableCape\": true,\n"
            + "  \"enableElytra\": false,\n"
            + "  \"enableAnimation\": true,\n"
            + "  \"cacheTtlSeconds\": 90,\n"
            + "  \"assetCacheDays\": 30,\n"
            + "  \"hdMaxResolution\": 512,\n"
            + "  \"userAgent\": \"SkinsAndCapes\",\n"
            + "  \"loadlistUrl\": \"\",\n"
            + "  \"loadlist\": [],\n"
            + "  \"_examples\": [\n"
            + "    {\n"
            + "      \"name\": \"DirectExample\",\n"
            + "      \"type\": \"direct\",\n"
            + "      \"priority\": 100,\n"
            + "      \"skin\": \"https://your-server.example/skins/{nickname}.png\",\n"
            + "      \"cape\": \"https://your-server.example/capes/{nickname}.png\",\n"
            + "      \"model\": \"auto\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"name\": \"ApiExample\",\n"
            + "      \"type\": \"api\",\n"
            + "      \"priority\": 200,\n"
            + "      \"url\": \"https://your-server.example/api/profile/{nickname}\",\n"
            + "      \"format\": \"json\",\n"
            + "      \"json\": { \"skin\": \"textures.skin.url\", \"cape\": \"textures.cape.url\", \"model\": \"textures.skin.model\" }\n"
            + "    }\n"
            + "  ]\n"
            + "}\n";
}
