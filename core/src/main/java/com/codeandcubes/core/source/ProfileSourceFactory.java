package com.codeandcubes.core.source;

import com.codeandcubes.core.config.SourceConfig;
import com.codeandcubes.core.http.HttpClient;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ProfileSourceFactory {

    private ProfileSourceFactory() {
    }

    public static List<ProfileSource> build(List<SourceConfig> configs, HttpClient http) {
        List<ProfileSource> sources = new ArrayList<>();
        for (SourceConfig config : configs) {
            switch (config.type()) {
                case API:
                    sources.add(new ApiSource(config, http));
                    break;
                case DIRECT:
                default:
                    sources.add(new DirectSource(config));
                    break;
            }
        }
        sources.sort(Comparator.comparingInt(ProfileSource::priority));
        return sources;
    }
}
