package com.codeandcubes.core.resolve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.skin.SkinModel;
import org.junit.jupiter.api.Test;

class UserProfileTest {

    @Test
    void mixKeepsHigherPriorityFieldsAndFillsGaps() {
        UserProfile high = new UserProfile("skinA", null, null, SkinModel.SLIM);
        UserProfile low = new UserProfile("skinB", "capeB", "elytraB", SkinModel.WIDE);
        UserProfile merged = high.mix(low);
        assertEquals("skinA", merged.skinUrl());
        assertEquals("capeB", merged.capeUrl());
        assertEquals("elytraB", merged.elytraUrl());
        assertEquals(SkinModel.SLIM, merged.model());
    }

    @Test
    void emptyProfileIsEmpty() {
        assertTrue(UserProfile.empty().isEmpty());
        assertNull(UserProfile.empty().skinUrl());
    }
}
