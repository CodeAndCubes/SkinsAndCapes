package com.codeandcubes.core.skin;

import java.util.Locale;

public enum SkinModel {

    WIDE,
    SLIM;

    public String vanillaName() {
        return this == SLIM ? "slim" : "default";
    }

    public static SkinModel fromName(String name) {
        if (name == null) {
            return null;
        }
        String n = name.trim().toLowerCase(Locale.ROOT);
        if (n.equals("slim") || n.equals("thin") || n.equals("alex")) {
            return SLIM;
        }
        if (n.equals("default") || n.equals("wide") || n.equals("classic") || n.equals("steve")) {
            return WIDE;
        }
        return null;
    }
}
