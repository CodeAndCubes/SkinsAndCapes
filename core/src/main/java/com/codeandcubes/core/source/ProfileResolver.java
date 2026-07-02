package com.codeandcubes.core.source;

import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.UserProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ProfileResolver {

    private final List<ProfileSource> sources;

    public ProfileResolver(List<ProfileSource> sources) {
        List<ProfileSource> copy = new ArrayList<>(sources);
        copy.sort(Comparator.comparingInt(ProfileSource::priority));
        this.sources = copy;
    }

    public UserProfile resolve(GameIdentity identity) {
        UserProfile accumulated = UserProfile.empty();
        for (ProfileSource source : sources) {
            UserProfile profile;
            try {
                profile = source.resolve(identity);
            } catch (Exception e) {
                continue;
            }
            if (profile != null && !profile.isEmpty()) {
                accumulated = accumulated.mix(profile);
            }
        }
        return accumulated;
    }

    public List<ProfileSource> sources() {
        return sources;
    }
}
