package com.codeandcubes.core.http;

import java.io.IOException;
import java.util.function.LongSupplier;

public final class AssetStore implements AssetLoader {

    private final HttpClient http;
    private final DiskCache cache;
    private final long ttlMillis;
    private final LongSupplier clock;

    public AssetStore(HttpClient http, DiskCache cache, long ttlMillis, LongSupplier clock) {
        this.http = http;
        this.cache = cache;
        this.ttlMillis = ttlMillis;
        this.clock = clock;
    }

    @Override
    public byte[] load(String url) throws IOException {
        long now = clock.getAsLong();
        byte[] cached = cache.read(url);
        if (cached != null && cache.ageMillis(url, now) <= ttlMillis) {
            return cached;
        }
        try {
            byte[] fresh = http.getBytes(url);
            cache.write(url, fresh);
            return fresh;
        } catch (NotFoundException e) {
            throw e;
        } catch (IOException e) {
            if (cached != null) {
                return cached;
            }
            throw e;
        }
    }
}
