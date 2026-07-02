package com.codeandcubes.core.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class JsonPathTest {

    private static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    @Test
    void readsNestedObjectField() {
        JsonObject root = parse("{\"textures\":{\"skin\":{\"url\":\"http://x/s.png\"}}}");
        assertEquals("http://x/s.png", JsonPath.getString(root, "textures.skin.url"));
    }

    @Test
    void readsArrayIndex() {
        JsonObject root = parse("{\"a\":{\"b\":[{\"c\":\"x\"},{\"c\":\"y\"}]}}");
        assertEquals("y", JsonPath.getString(root, "a.b[1].c"));
    }

    @Test
    void returnsNullForMissingPath() {
        JsonObject root = parse("{\"a\":1}");
        assertNull(JsonPath.getString(root, "a.b.c"));
        assertNull(JsonPath.getString(root, "missing"));
        assertNull(JsonPath.getString(root, "a[5]"));
    }
}
