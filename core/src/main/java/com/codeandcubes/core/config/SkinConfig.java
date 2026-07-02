package com.codeandcubes.core.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SkinConfig {

    private final boolean enableSkin;
    private final boolean enableCape;
    private final boolean enableElytra;
    private final boolean enableAnimation;
    private final int cacheTtlSeconds;
    private final int assetCacheDays;
    private final int hdMaxResolution;
    private final String userAgent;
    private final String loadlistUrl;
    private final List<SourceConfig> loadlist;

    private SkinConfig(Builder b) {
        this.enableSkin = b.enableSkin;
        this.enableCape = b.enableCape;
        this.enableElytra = b.enableElytra;
        this.enableAnimation = b.enableAnimation;
        this.cacheTtlSeconds = b.cacheTtlSeconds;
        this.assetCacheDays = b.assetCacheDays;
        this.hdMaxResolution = b.hdMaxResolution;
        this.userAgent = b.userAgent;
        this.loadlistUrl = b.loadlistUrl;
        this.loadlist = Collections.unmodifiableList(new ArrayList<>(b.loadlist));
    }

    public boolean enableSkin() {
        return enableSkin;
    }

    public boolean enableCape() {
        return enableCape;
    }

    public boolean enableElytra() {
        return enableElytra;
    }

    public boolean enableAnimation() {
        return enableAnimation;
    }

    public int cacheTtlSeconds() {
        return cacheTtlSeconds;
    }

    public int assetCacheDays() {
        return assetCacheDays;
    }

    public int hdMaxResolution() {
        return hdMaxResolution;
    }

    public String userAgent() {
        return userAgent;
    }

    public String loadlistUrl() {
        return loadlistUrl;
    }

    public List<SourceConfig> loadlist() {
        return loadlist;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static SkinConfig defaults() {
        return builder().build();
    }

    public static final class Builder {

        private boolean enableSkin = true;
        private boolean enableCape = true;
        private boolean enableElytra = false;
        private boolean enableAnimation = true;
        private int cacheTtlSeconds = 90;
        private int assetCacheDays = 30;
        private int hdMaxResolution = 512;
        private String userAgent = "SkinsAndCapes";
        private String loadlistUrl;
        private final List<SourceConfig> loadlist = new ArrayList<>();

        public Builder enableSkin(boolean value) {
            this.enableSkin = value;
            return this;
        }

        public Builder enableCape(boolean value) {
            this.enableCape = value;
            return this;
        }

        public Builder enableElytra(boolean value) {
            this.enableElytra = value;
            return this;
        }

        public Builder enableAnimation(boolean value) {
            this.enableAnimation = value;
            return this;
        }

        public Builder cacheTtlSeconds(int value) {
            this.cacheTtlSeconds = value;
            return this;
        }

        public Builder assetCacheDays(int value) {
            this.assetCacheDays = value;
            return this;
        }

        public Builder hdMaxResolution(int value) {
            this.hdMaxResolution = value;
            return this;
        }

        public Builder userAgent(String value) {
            this.userAgent = value;
            return this;
        }

        public Builder loadlistUrl(String value) {
            this.loadlistUrl = value;
            return this;
        }

        public Builder addSource(SourceConfig source) {
            this.loadlist.add(source);
            return this;
        }

        public SkinConfig build() {
            return new SkinConfig(this);
        }
    }
}
