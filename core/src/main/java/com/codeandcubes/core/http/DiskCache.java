package com.codeandcubes.core.http;

import com.codeandcubes.core.io.Sha1Hash;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class DiskCache {

    private final File root;

    public DiskCache(File root) {
        this.root = root;
    }

    public File fileFor(String url) {
        String hash = Sha1Hash.hex(url);
        return new File(new File(root, hash.substring(0, 2)), hash);
    }

    public byte[] read(String url) {
        File file = fileFor(url);
        if (!file.isFile()) {
            return null;
        }
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            return null;
        }
    }

    public void write(String url, byte[] data) {
        File file = fileFor(url);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        File tmp = null;
        try {
            tmp = File.createTempFile(file.getName() + "-", ".tmp", parent);
            Files.write(tmp.toPath(), data);
            try {
                Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicUnsupported) {
                Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            if (tmp != null) {
                tmp.delete();
            }
        }
    }

    public long ageMillis(String url, long nowMillis) {
        File file = fileFor(url);
        if (!file.isFile()) {
            return Long.MAX_VALUE;
        }
        long modified = file.lastModified();
        return modified <= 0 ? Long.MAX_VALUE : Math.max(0, nowMillis - modified);
    }

    public boolean has(String url) {
        return fileFor(url).isFile();
    }

    public int prune(long maxAgeMillis, long nowMillis) {
        File[] shards = root.listFiles();
        if (shards == null) {
            return 0;
        }
        int removed = 0;
        for (File shard : shards) {
            File[] files = shard.listFiles();
            if (files == null) {
                continue;
            }
            for (File file : files) {
                long modified = file.lastModified();
                if (modified > 0 && nowMillis - modified > maxAgeMillis && file.delete()) {
                    removed++;
                }
            }
        }
        return removed;
    }
}
