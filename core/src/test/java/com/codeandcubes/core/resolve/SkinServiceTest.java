package com.codeandcubes.core.resolve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codeandcubes.core.anim.Frame;
import com.codeandcubes.core.config.SkinConfig;
import com.codeandcubes.core.http.AssetLoader;
import com.codeandcubes.core.image.TestBytes;
import com.codeandcubes.core.platform.LiveTexture;
import com.codeandcubes.core.platform.Platform;
import com.codeandcubes.core.platform.ResolvedSkin;
import com.codeandcubes.core.skin.SkinEra;
import com.codeandcubes.core.skin.SkinModel;
import com.codeandcubes.core.source.ProfileResolver;
import com.codeandcubes.core.source.ProfileSource;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class SkinServiceTest {

    static final class FakeTexture implements LiveTexture {
        final String id;
        Frame lastFrame;
        int uploads;
        boolean closed;

        FakeTexture(String id) {
            this.id = id;
        }

        @Override
        public Object id() {
            return id;
        }

        @Override
        public void uploadFrame(Frame frame, int width, int height) {
            this.lastFrame = frame;
            this.uploads++;
        }

        @Override
        public void close() {
            this.closed = true;
        }
    }

    static final class FakePlatform implements Platform {
        long now;
        Runnable tick;
        int createCount;
        final List<FakeTexture> created = new ArrayList<>();

        @Override
        public LiveTexture createLiveTexture(String name, int width, int height) {
            createCount++;
            FakeTexture texture = new FakeTexture(name);
            created.add(texture);
            return texture;
        }

        @Override
        public void runOnRenderThread(Runnable action) {
            action.run();
        }

        @Override
        public long nowNanos() {
            return now;
        }

        @Override
        public void registerClientTick(Runnable perTick) {
            this.tick = perTick;
        }
    }

    private static ProfileSource fixedSkin(String url) {
        return fixedProfile(new UserProfile(url, null, null, null));
    }

    private static ProfileSource fixedProfile(UserProfile profile) {
        return new ProfileSource() {
            @Override
            public String name() {
                return "fixed";
            }

            @Override
            public int priority() {
                return 100;
            }

            @Override
            public UserProfile resolve(GameIdentity identity) {
                return profile;
            }
        };
    }

    private static SkinService service(FakePlatform platform, AssetLoader loader, ProfileSource source) {
        return new SkinService(platform, SkinConfig.defaults(),
                new ProfileResolver(Collections.singletonList(source)), loader, Runnable::run, SkinEra.MODERN);
    }

    @Test
    void resolvesSkinAndDrivesAnimation() {
        FakePlatform platform = new FakePlatform();
        Map<String, byte[]> assets = new HashMap<>();
        assets.put("u1", TestBytes.twoFrameGif());
        AssetLoader loader = url -> {
            byte[] bytes = assets.get(url);
            if (bytes == null) {
                throw new IOException("not found");
            }
            return bytes;
        };
        SkinService service = service(platform, loader, fixedSkin("u1"));

        GameIdentity identity = GameIdentity.of("Notch");
        service.request(identity);

        ResolvedSkin resolved = service.resolved(identity);
        assertNotNull(resolved);
        assertTrue(resolved.hasSkin());
        assertEquals(SkinModel.WIDE, resolved.model());
        assertEquals(1, platform.createCount);

        FakeTexture texture = platform.created.get(0);
        assertEquals(resolved.skinTextureId(), texture.id());
        assertTrue(texture.uploads >= 1);

        platform.now = 150_000_000L;
        platform.tick.run();
        assertEquals(0xFF0000FF, texture.lastFrame.argb()[0]);
    }

    @Test
    void sharedUrlIsDedupedAndClosedWhenLastHolderForgets() {
        FakePlatform platform = new FakePlatform();
        Map<String, byte[]> assets = new HashMap<>();
        assets.put("u1", TestBytes.twoFrameGif());
        AssetLoader loader = assets::get;
        SkinService service = service(platform, loader, fixedSkin("u1"));

        GameIdentity a = GameIdentity.of("A");
        GameIdentity b = GameIdentity.of("B");
        service.request(a);
        service.request(b);
        assertEquals(1, platform.createCount);

        FakeTexture texture = platform.created.get(0);
        service.forget(a);
        assertFalse(texture.closed);
        service.forget(b);
        assertTrue(texture.closed);
    }

    @Test
    void missingSkinStillReturnsResolvedWithoutTextures() {
        FakePlatform platform = new FakePlatform();
        AssetLoader loader = url -> {
            throw new IOException("not found");
        };
        SkinService service = service(platform, loader, fixedSkin("u1"));

        GameIdentity identity = GameIdentity.of("Ghost");
        service.request(identity);

        ResolvedSkin resolved = service.resolved(identity);
        assertNotNull(resolved);
        assertFalse(resolved.hasSkin());
        assertEquals(0, platform.createCount);
    }

    @Test
    void sameUrlCanBackDifferentSkinAndCapeLayouts() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB), "png", out);
        FakePlatform platform = new FakePlatform();
        ProfileSource source = fixedProfile(new UserProfile("shared", "shared", null, null));
        SkinService service = service(platform, url -> out.toByteArray(), source);
        GameIdentity id = GameIdentity.of("Player");
        service.request(id);

        assertEquals(2, platform.createCount);
        assertEquals(64 * 64, platform.created.get(0).lastFrame.argb().length);
        assertEquals(64 * 32, platform.created.get(1).lastFrame.argb().length);
        service.forget(id);
        assertTrue(platform.created.get(0).closed);
        assertTrue(platform.created.get(1).closed);
    }
}
