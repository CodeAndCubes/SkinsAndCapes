package com.codeandcubes.mc1201;

import com.codeandcubes.core.config.ConfigLoader;
import com.codeandcubes.core.config.SkinConfig;
import com.codeandcubes.core.http.AssetStore;
import com.codeandcubes.core.http.DiskCache;
import com.codeandcubes.core.http.HttpClient;
import com.codeandcubes.core.resolve.SkinService;
import com.codeandcubes.core.skin.SkinEra;
import com.codeandcubes.core.source.ProfileResolver;
import com.codeandcubes.core.source.ProfileSourceFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Mod(SkinsAndCapes.MODID)
public final class SkinsAndCapes {

    public static final String MODID = "skinsandcapes";

    public static volatile SkinService SERVICE;

    public SkinsAndCapes() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        File configDir = FMLPaths.CONFIGDIR.get().toFile();
        SkinConfig config = loadConfig(new File(configDir, "skinsandcapes.json"));

        File baseDir = new File(configDir.getParentFile(), "SkinsAndCapes");
        DiskCache cache = new DiskCache(new File(baseDir, "cache"));
        cache.prune(config.assetCacheDays() * 86400000L, System.currentTimeMillis());

        HttpClient http = new HttpClient(config.userAgent());
        AssetStore assets = new AssetStore(http, cache, config.cacheTtlSeconds() * 1000L,
                System::currentTimeMillis);
        ProfileResolver profiles = new ProfileResolver(ProfileSourceFactory.build(config.loadlist(), http));

        ExecutorService worker = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "SkinsAndCapes-loader");
            thread.setDaemon(true);
            return thread;
        });

        SERVICE = new SkinService(new ForgePlatform(), config, profiles, assets, worker, SkinEra.MODERN);
    }

    private static SkinConfig loadConfig(File file) {
        try {
            if (!file.exists()) {
                File parent = file.getParentFile();
                if (parent != null) {
                    parent.mkdirs();
                }
                Files.write(file.toPath(), ConfigLoader.defaultConfigJson().getBytes(StandardCharsets.UTF_8));
            }
            String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            return ConfigLoader.parse(json);
        } catch (Exception e) {
            return ConfigLoader.parse(ConfigLoader.defaultConfigJson());
        }
    }
}
