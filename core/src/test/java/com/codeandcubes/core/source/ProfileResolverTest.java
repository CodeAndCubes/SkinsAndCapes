package com.codeandcubes.core.source;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.UserProfile;
import com.codeandcubes.core.skin.SkinModel;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ProfileResolverTest {

    private static ProfileSource fixed(String name, int priority, UserProfile profile) {
        return new ProfileSource() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public int priority() {
                return priority;
            }

            @Override
            public UserProfile resolve(GameIdentity identity) {
                return profile;
            }
        };
    }

    private static ProfileSource throwing(int priority) {
        return new ProfileSource() {
            @Override
            public String name() {
                return "throwing";
            }

            @Override
            public int priority() {
                return priority;
            }

            @Override
            public UserProfile resolve(GameIdentity identity) throws Exception {
                throw new IllegalStateException("boom");
            }
        };
    }

    @Test
    void waterfallMergesByPriorityAndSkipsFailingSources() {
        ProfileSource skinOnly = fixed("skin", 100, new UserProfile("skinUrl", null, null, SkinModel.SLIM));
        ProfileSource capeOnly = fixed("cape", 200, new UserProfile(null, "capeUrl", null, null));
        ProfileResolver resolver = new ProfileResolver(Arrays.asList(capeOnly, throwing(50), skinOnly));

        UserProfile result = resolver.resolve(GameIdentity.of("Notch"));
        assertEquals("skinUrl", result.skinUrl());
        assertEquals("capeUrl", result.capeUrl());
        assertEquals(SkinModel.SLIM, result.model());
    }

    @Test
    void modelOnlyProfileStillContributesModel() {
        ProfileSource modelOnly = fixed("model", 10, new UserProfile(null, null, null, SkinModel.SLIM));
        ProfileSource skinLower = fixed("skin", 20, new UserProfile("skinUrl", null, null, null));
        ProfileResolver resolver = new ProfileResolver(Arrays.asList(skinLower, modelOnly));

        UserProfile result = resolver.resolve(GameIdentity.of("Notch"));
        assertEquals("skinUrl", result.skinUrl());
        assertEquals(SkinModel.SLIM, result.model());
    }

    @Test
    void higherPrioritySkinWins() {
        ProfileSource primary = fixed("primary", 10, new UserProfile("primarySkin", null, null, null));
        ProfileSource secondary = fixed("secondary", 20, new UserProfile("secondarySkin", "cape", null, null));
        ProfileResolver resolver = new ProfileResolver(Arrays.asList(secondary, primary));

        UserProfile result = resolver.resolve(GameIdentity.of("Notch"));
        assertEquals("primarySkin", result.skinUrl());
        assertEquals("cape", result.capeUrl());
    }
}
