package com.codeandcubes.core.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SourceConfig {

    private final String name;
    private final SourceType type;
    private final int priority;
    private final String skinTemplate;
    private final String capeTemplate;
    private final String elytraTemplate;
    private final String modelName;
    private final String apiUrl;
    private final ApiFormat apiFormat;
    private final Map<String, String> jsonPaths;

    private SourceConfig(Builder b) {
        this.name = b.name;
        this.type = b.type;
        this.priority = b.priority;
        this.skinTemplate = b.skinTemplate;
        this.capeTemplate = b.capeTemplate;
        this.elytraTemplate = b.elytraTemplate;
        this.modelName = b.modelName;
        this.apiUrl = b.apiUrl;
        this.apiFormat = b.apiFormat;
        this.jsonPaths = Collections.unmodifiableMap(new LinkedHashMap<>(b.jsonPaths));
    }

    public String name() {
        return name;
    }

    public SourceType type() {
        return type;
    }

    public int priority() {
        return priority;
    }

    public String skinTemplate() {
        return skinTemplate;
    }

    public String capeTemplate() {
        return capeTemplate;
    }

    public String elytraTemplate() {
        return elytraTemplate;
    }

    public String modelName() {
        return modelName;
    }

    public String apiUrl() {
        return apiUrl;
    }

    public ApiFormat apiFormat() {
        return apiFormat;
    }

    public Map<String, String> jsonPaths() {
        return jsonPaths;
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static final class Builder {

        private final String name;
        private SourceType type = SourceType.DIRECT;
        private int priority = 100;
        private String skinTemplate;
        private String capeTemplate;
        private String elytraTemplate;
        private String modelName;
        private String apiUrl;
        private ApiFormat apiFormat = ApiFormat.JSON;
        private final Map<String, String> jsonPaths = new LinkedHashMap<>();

        private Builder(String name) {
            this.name = name;
        }

        public Builder type(SourceType value) {
            this.type = value;
            return this;
        }

        public Builder priority(int value) {
            this.priority = value;
            return this;
        }

        public Builder skinTemplate(String value) {
            this.skinTemplate = value;
            return this;
        }

        public Builder capeTemplate(String value) {
            this.capeTemplate = value;
            return this;
        }

        public Builder elytraTemplate(String value) {
            this.elytraTemplate = value;
            return this;
        }

        public Builder modelName(String value) {
            this.modelName = value;
            return this;
        }

        public Builder apiUrl(String value) {
            this.apiUrl = value;
            return this;
        }

        public Builder apiFormat(ApiFormat value) {
            this.apiFormat = value;
            return this;
        }

        public Builder jsonPath(String field, String path) {
            if (field != null && path != null) {
                this.jsonPaths.put(field, path);
            }
            return this;
        }

        public SourceConfig build() {
            return new SourceConfig(this);
        }
    }
}
