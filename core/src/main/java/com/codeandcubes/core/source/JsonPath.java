package com.codeandcubes.core.source;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class JsonPath {

    private JsonPath() {
    }

    public static String getString(JsonObject root, String path) {
        JsonElement element = get(root, path);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
            return null;
        }
        return element.getAsString();
    }

    public static JsonElement get(JsonObject root, String path) {
        if (root == null || path == null || path.isEmpty()) {
            return null;
        }
        JsonElement current = root;
        for (String segment : path.split("\\.")) {
            if (current == null) {
                return null;
            }
            int bracket = segment.indexOf('[');
            String name = bracket >= 0 ? segment.substring(0, bracket) : segment;
            if (!name.isEmpty()) {
                if (!current.isJsonObject()) {
                    return null;
                }
                current = current.getAsJsonObject().get(name);
            }
            if (bracket >= 0) {
                current = resolveIndices(current, segment.substring(bracket));
            }
        }
        return current;
    }

    private static JsonElement resolveIndices(JsonElement start, String indexPart) {
        JsonElement current = start;
        for (String token : indexPart.split("]")) {
            String trimmed = token.startsWith("[") ? token.substring(1) : token;
            trimmed = trimmed.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int index;
            try {
                index = Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                return null;
            }
            if (current == null || !current.isJsonArray()) {
                return null;
            }
            JsonArray array = current.getAsJsonArray();
            if (index < 0 || index >= array.size()) {
                return null;
            }
            current = array.get(index);
        }
        return current;
    }
}
