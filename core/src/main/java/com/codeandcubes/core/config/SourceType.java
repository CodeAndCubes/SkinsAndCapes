package com.codeandcubes.core.config;

import java.util.Locale;

public enum SourceType {

    DIRECT,
    API;

    public static SourceType fromName(String name) {
        if (name == null) {
            return DIRECT;
        }
        return name.trim().toLowerCase(Locale.ROOT).equals("api") ? API : DIRECT;
    }
}
