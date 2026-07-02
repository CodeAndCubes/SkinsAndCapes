package com.codeandcubes.core.source;

import com.codeandcubes.core.resolve.GameIdentity;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.UUID;

public final class UrlTemplate {

    public static final String NICKNAME = "{nickname}";
    public static final String UUID_NODASH = "{uuid}";
    public static final String UUID_DASHED = "{uuid_dashed}";

    private UrlTemplate() {
    }

    public static boolean requiresUuid(String template) {
        return template != null && (template.contains(UUID_NODASH) || template.contains(UUID_DASHED));
    }

    public static String expand(String template, GameIdentity identity) {
        if (template == null) {
            return null;
        }
        String result = template;
        if (result.contains(NICKNAME)) {
            result = result.replace(NICKNAME, encode(identity.nickname()));
        }
        if (result.contains(UUID_NODASH) || result.contains(UUID_DASHED)) {
            UUID uuid = identity.uuid();
            if (uuid == null) {
                return null;
            }
            String dashed = uuid.toString();
            result = result.replace(UUID_DASHED, dashed).replace(UUID_NODASH, dashed.replace("-", ""));
        }
        return result;
    }

    private static String encode(String value) {
        if (value == null) {
            return "";
        }
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return value;
        }
    }
}
