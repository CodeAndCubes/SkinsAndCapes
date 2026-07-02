package com.codeandcubes.core.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.resolve.GameIdentity;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UrlTemplateTest {

    private static final UUID UID = UUID.fromString("853c80ef-3c37-49fd-aa49-938b674adae6");

    @Test
    void expandsNickname() {
        String result = UrlTemplate.expand("https://cc.example/skins/{nickname}.png", GameIdentity.of("Notch"));
        assertEquals("https://cc.example/skins/Notch.png", result);
    }

    @Test
    void expandsDashedAndDashlessUuid() {
        GameIdentity id = new GameIdentity("Notch", UID);
        assertEquals("https://cc.example/853c80ef3c3749fdaa49938b674adae6",
                UrlTemplate.expand("https://cc.example/{uuid}", id));
        assertEquals("https://cc.example/853c80ef-3c37-49fd-aa49-938b674adae6",
                UrlTemplate.expand("https://cc.example/{uuid_dashed}", id));
    }

    @Test
    void returnsNullWhenUuidRequiredButMissing() {
        assertNull(UrlTemplate.expand("https://cc.example/{uuid}.png", GameIdentity.of("Notch")));
        assertTrue(UrlTemplate.requiresUuid("x/{uuid_dashed}"));
    }
}
