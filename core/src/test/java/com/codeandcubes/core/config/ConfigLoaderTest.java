package com.codeandcubes.core.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConfigLoaderTest {

    @Test
    void defaultConfigIsDisabledAndSafe() {
        SkinConfig config = ConfigLoader.parse(ConfigLoader.defaultConfigJson());
        assertTrue(config.loadlist().isEmpty());
        assertFalse(config.enableElytra());
        assertTrue(config.enableAnimation());
        assertEquals(512, config.hdMaxResolution());
        assertNull(config.loadlistUrl());
    }

    @Test
    void parsesDirectAndApiSources() {
        String json = "{"
                + "\"enableElytra\": true,"
                + "\"loadlistUrl\": \"https://x/list.json\","
                + "\"loadlist\": ["
                + "  {\"name\":\"D\",\"type\":\"direct\",\"priority\":50,\"skin\":\"https://s/{nickname}.png\",\"model\":\"slim\"},"
                + "  {\"name\":\"A\",\"type\":\"api\",\"priority\":150,\"url\":\"https://a/{nickname}\",\"format\":\"json\",\"json\":{\"skin\":\"a.b\"}}"
                + "]}";
        SkinConfig config = ConfigLoader.parse(json);
        assertTrue(config.enableElytra());
        assertEquals("https://x/list.json", config.loadlistUrl());
        assertEquals(2, config.loadlist().size());

        SourceConfig direct = config.loadlist().get(0);
        assertEquals(SourceType.DIRECT, direct.type());
        assertEquals(50, direct.priority());
        assertEquals("https://s/{nickname}.png", direct.skinTemplate());
        assertEquals("slim", direct.modelName());

        SourceConfig api = config.loadlist().get(1);
        assertEquals(SourceType.API, api.type());
        assertEquals(ApiFormat.JSON, api.apiFormat());
        assertEquals("a.b", api.jsonPaths().get("skin"));
        assertEquals("textures.cape.url", api.jsonPaths().get("cape"));
    }

    @Test
    void blankConfigFallsBackToDefaults() {
        assertEquals(90, ConfigLoader.parse("").cacheTtlSeconds());
    }

    @Test
    void malformedJsonFallsBackToDefaults() {
        SkinConfig config = ConfigLoader.parse("{ oops not json");
        assertTrue(config.loadlist().isEmpty());
        assertEquals(90, config.cacheTtlSeconds());
        assertTrue(ConfigLoader.parseLoadlist("<html>500</html>").isEmpty());
    }
}
