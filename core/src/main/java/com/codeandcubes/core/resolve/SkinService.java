package com.codeandcubes.core.resolve;

import com.codeandcubes.core.config.SkinConfig;
import com.codeandcubes.core.http.AssetLoader;
import com.codeandcubes.core.io.Sha1Hash;
import com.codeandcubes.core.platform.LiveTexture;
import com.codeandcubes.core.platform.Platform;
import com.codeandcubes.core.platform.ResolvedSkin;
import com.codeandcubes.core.platform.SkinAnimator;
import com.codeandcubes.core.skin.PreparedTexture;
import com.codeandcubes.core.skin.SkinEra;
import com.codeandcubes.core.skin.SkinModel;
import com.codeandcubes.core.skin.TexturePreparer;
import com.codeandcubes.core.source.ProfileResolver;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Function;

public final class SkinService {

    private final Platform platform;
    private final SkinConfig config;
    private final ProfileResolver profiles;
    private final AssetLoader assets;
    private final TexturePreparer preparer;
    private final Executor worker;

    private final Map<GameIdentity, Entry> entries = new ConcurrentHashMap<>();
    private final Map<String, Shared> textures = new HashMap<>();

    public SkinService(Platform platform, SkinConfig config, ProfileResolver profiles,
                       AssetLoader assets, Executor worker, SkinEra era) {
        this.platform = platform;
        this.config = config;
        this.profiles = profiles;
        this.assets = assets;
        this.preparer = new TexturePreparer(config.hdMaxResolution(), config.enableAnimation(), era);
        this.worker = worker;
        platform.registerClientTick(this::tick);
    }

    public ResolvedSkin resolved(GameIdentity identity) {
        Entry entry = entries.get(identity);
        return entry == null ? null : entry.resolved;
    }

    public void request(GameIdentity identity) {
        if (entries.putIfAbsent(identity, new Entry()) == null) {
            worker.execute(() -> load(identity));
        }
    }

    public void forget(GameIdentity identity) {
        platform.runOnRenderThread(() -> {
            Entry entry = entries.remove(identity);
            if (entry != null) {
                for (String key : entry.heldKeys) {
                    release(key);
                }
            }
        });
    }

    public void reload(GameIdentity identity) {
        forget(identity);
        request(identity);
    }

    private void load(GameIdentity identity) {
        UserProfile profile = profiles.resolve(identity);
        PreparedTexture skin = config.enableSkin()
                ? prepare(profile.skinUrl(), data -> preparer.prepareSkin(data, profile.model())) : null;
        PreparedTexture cape = config.enableCape() ? prepare(profile.capeUrl(), preparer::prepareCape) : null;
        PreparedTexture elytra = config.enableElytra() ? prepare(profile.elytraUrl(), preparer::prepareTexture) : null;
        SkinModel model = skin != null && skin.model() != null ? skin.model()
                : (profile.model() != null ? profile.model() : SkinModel.WIDE);
        Loaded loaded = new Loaded(profile.skinUrl(), skin, profile.capeUrl(), cape,
                profile.elytraUrl(), elytra, model);
        platform.runOnRenderThread(() -> install(identity, loaded));
    }

    private PreparedTexture prepare(String url, Function<byte[], PreparedTexture> decode) {
        byte[] data = fetch(url);
        if (data == null) {
            return null;
        }
        try {
            return decode.apply(data);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private byte[] fetch(String url) {
        if (url == null) {
            return null;
        }
        try {
            return assets.load(url);
        } catch (Exception e) {
            return null;
        }
    }

    private void install(GameIdentity identity, Loaded loaded) {
        Entry entry = entries.get(identity);
        if (entry == null) {
            return;
        }
        List<String> held = new ArrayList<>();
        Object skinId = acquire(loaded.skinUrl, loaded.skin, held);
        Object capeId = acquire(loaded.capeUrl, loaded.cape, held);
        Object elytraId = acquire(loaded.elytraUrl, loaded.elytra, held);
        entry.heldKeys = held;
        entry.resolved = new ResolvedSkin(skinId, capeId, elytraId, loaded.model);
    }

    private Object acquire(String url, PreparedTexture prepared, List<String> held) {
        if (url == null || prepared == null) {
            return null;
        }
        String key = prepared.timeline().width() + "x" + prepared.timeline().height() + ":" + url;
        Shared shared = textures.get(key);
        if (shared == null) {
            LiveTexture texture = platform.createLiveTexture(
                    Sha1Hash.hex(key), prepared.timeline().width(), prepared.timeline().height());
            shared = new Shared(new SkinAnimator(prepared.timeline(), texture, platform.nowNanos()));
            textures.put(key, shared);
        }
        shared.refCount++;
        held.add(key);
        return shared.animator.textureId();
    }

    private void release(String key) {
        Shared shared = textures.get(key);
        if (shared != null && --shared.refCount <= 0) {
            shared.animator.close();
            textures.remove(key);
        }
    }

    private void tick() {
        long now = platform.nowNanos();
        for (Shared shared : textures.values()) {
            shared.animator.tick(now);
        }
    }

    private static final class Entry {
        volatile ResolvedSkin resolved;
        List<String> heldKeys = new ArrayList<>();
    }

    private static final class Shared {
        final SkinAnimator animator;
        int refCount;

        Shared(SkinAnimator animator) {
            this.animator = animator;
        }
    }

    private static final class Loaded {
        final String skinUrl;
        final PreparedTexture skin;
        final String capeUrl;
        final PreparedTexture cape;
        final String elytraUrl;
        final PreparedTexture elytra;
        final SkinModel model;

        Loaded(String skinUrl, PreparedTexture skin, String capeUrl, PreparedTexture cape,
               String elytraUrl, PreparedTexture elytra, SkinModel model) {
            this.skinUrl = skinUrl;
            this.skin = skin;
            this.capeUrl = capeUrl;
            this.cape = cape;
            this.elytraUrl = elytraUrl;
            this.elytra = elytra;
            this.model = model;
        }
    }
}
