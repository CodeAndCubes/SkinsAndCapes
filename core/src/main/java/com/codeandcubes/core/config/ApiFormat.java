package com.codeandcubes.core.config;

import java.util.Locale;

public enum ApiFormat {

    JSON,
    TEXT,
    REDIRECT;

    public static ApiFormat fromName(String name) {
        if (name == null) {
            return JSON;
        }
        switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "text":
                return TEXT;
            case "redirect":
                return REDIRECT;
            default:
                return JSON;
        }
    }
}
