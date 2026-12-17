package archive.essentials.audio;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public final class AudioChecks {
    private static void check(boolean passed, String label) {
        if (!passed) throw new AssertionError(label);
    }
    public static void run() throws Exception {
        var all = SoundAsset.catalog();
        check(all.size() == 354 && all.stream().mapToInt(SoundAsset::size).sum() == 4239803, "legacy metadata");
        check(all.stream().filter(a -> a.name().startsWith("mob/villager/")).count() == 17, "villager inventory");
        check(SoundAsset.lines("native.txt").size() == 34, "CE inventory");
        byte[] data = new byte[64];
        new Random(1).nextBytes(data);
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(data));
        for (String bad : List.of("../a.ogg", "/a/b.ogg", "a/../b.ogg", "a/b.ogg.part", "a/C.ogg", "a/b.ogg:stream")) {
            try {
                new SoundAsset(bad, hash, data.length);
                throw new AssertionError(bad);
            } catch (IllegalArgumentException expected) {}
        }
        check(!Vorbis.valid(data), "invalid Vorbis");
        Path dir = Files.createTempDirectory("essentials-local");
        try {
            var asset = new SoundAsset("mob/cow/say1.ogg", hash, data.length);
            var cache = new SoundFiles(dir, dir.resolve("assets"), () -> true);
            Path file = asset.cached(dir);
            check(cache.find(asset) == null, "empty cache");
            cache.store(asset, data);
            check(file.equals(cache.find(asset)), "valid cache");
            byte[] bad = data.clone();
            bad[7] ^= 1;
            try {
                cache.store(asset, bad);
                throw new AssertionError("corrupt download accepted");
            } catch (IOException expected) {}
            check(asset.valid(file), "failed write must preserve cache");
            Files.write(file, bad);
            check(cache.find(asset) == null, "hash mismatch at same size");
            Files.write(file, new byte[1]);
            check(!asset.valid(file), "short read");
            cache.store(asset, data);
            check(asset.valid(file), "cache repaired");
            Files.delete(file);
            Path object = dir.resolve("assets/objects").resolve(hash.substring(0, 2)).resolve(hash);
            Files.createDirectories(object.getParent());
            Files.write(object, data);
            check(object.equals(cache.find(asset)), "hashed object reuse");
            try (var files = Files.walk(dir)) {
                check(files.noneMatch(p -> p.toString().endsWith(".part")), "no partial files");
            }
        } finally {
            try (var files = Files.walk(dir)) {
                for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
        System.out.println("Passed legacy inventory, path safety, cache and integrity checks.");
    }
}
