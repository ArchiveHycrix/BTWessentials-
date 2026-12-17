package archive.essentials.audio;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;
import java.util.logging.Logger;
import javax.net.ssl.HttpsURLConnection;

public final class SoundFiles {
    static final Logger LOG = Logger.getLogger("BTW Essentials Audio");
    private static final String HOST = "https://resources.download.minecraft.net/";
    private final Path game;
    private final List<Path> roots;
    private final BooleanSupplier current;

    public SoundFiles(Path game, Path assets, BooleanSupplier current) {
        this.game = game;
        this.current = current;
        Set<Path> paths = new LinkedHashSet<>();
        paths.add(assets.toAbsolutePath().normalize());
        paths.add(game.resolve("assets").toAbsolutePath().normalize());
        if (assets.endsWith("virtual/legacy")) paths.add(assets.toAbsolutePath().getParent().getParent());
        roots = List.copyOf(paths);
    }

    public Path find(SoundAsset asset) throws IOException {
        Path cached = asset.cached(game);
        if (asset.valid(cached)) return cached;
        if (Files.exists(cached)) LOG.warning("Size/SHA-1 mismatch in cache: " + asset.name());
        for (Path root : roots) {
            for (String prefix : List.of("sound", "virtual/legacy/sound", "minecraft/sound")) {
                Path file = root.resolve(prefix).resolve(asset.name());
                if (asset.valid(file)) return file;
            }
            Path object = root.resolve("objects").resolve(asset.hash().substring(0, 2)).resolve(asset.hash());
            if (asset.valid(object)) return object;
        }
        return null;
    }

    private void fetch(SoundAsset asset) throws IOException {
        String hash = asset.hash();
        HttpsURLConnection connection = (HttpsURLConnection)URI.create(HOST + hash.substring(0, 2) + "/" + hash)
                .toURL().openConnection();
        connection.setConnectTimeout(6000);
        connection.setReadTimeout(12000);
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "BTW-Essentials/1.0.1 (Minecraft 1.6.4)");
        try {
            int code = connection.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            byte[] bytes;
            try (var input = connection.getInputStream()) {
                bytes = input.readNBytes(asset.size() + 1);
            }
            if (!asset.matches(bytes)) throw new IOException("Download size/SHA-1 mismatch");
            if (!current.getAsBoolean()) return;
            store(asset, bytes);
        } finally {
            connection.disconnect();
        }
    }

    void store(SoundAsset asset, byte[] bytes) throws IOException {
        if (!asset.matches(bytes)) throw new IOException("Size/SHA-1 mismatch: " + asset.name());
        Path dest = asset.cached(game);
        Files.createDirectories(dest.getParent());
        Path temp = Files.createTempFile(dest.getParent(), "download-", ".part");
        try {
            Files.write(temp, bytes);
            if (!asset.valid(temp)) throw new IOException("Cache write verification failed");
            try {
                Files.move(temp, dest, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public record Result(int downloaded, boolean offline, List<String> failed) {}

    /** The calling thread is the single scan coordinator. There are no permanent network threads. */
    public Result download(List<SoundAsset> missing, BiConsumer<SoundAsset, Path> ready) throws InterruptedException {
        if (missing.isEmpty()) return new Result(0, false, List.of());
        var queue = new ConcurrentLinkedQueue<>(new LinkedHashSet<>(missing));
        var failures = new ConcurrentLinkedQueue<String>();
        var offline = new AtomicBoolean();
        var completed = new AtomicInteger();
        var consecutiveFailures = new AtomicInteger();
        int workers = Math.min(4, queue.size());
        var pool = Executors.newFixedThreadPool(workers, task -> {
            Thread thread = new Thread(task, "BTW Essentials sound download");
            thread.setDaemon(true);
            return thread;
        });
        try {
            for (int i = 0; i < workers; i++) {
                pool.execute(() -> {
                    while (current.getAsBoolean() && !offline.get() && consecutiveFailures.get() < 8) {
                        SoundAsset asset = queue.poll();
                        if (asset == null) break;
                        for (int attempt = 0; attempt < 3 && current.getAsBoolean(); attempt++) {
                            try {
                                fetch(asset);
                                if (!current.getAsBoolean()) return;
                                ready.accept(asset, asset.cached(game));
                                completed.incrementAndGet();
                                consecutiveFailures.set(0);
                                break;
                            } catch (IOException | RuntimeException error) {
                                boolean unreachable = error instanceof UnknownHostException ||
                                        error instanceof NoRouteToHostException || error instanceof ConnectException;
                                if (unreachable || attempt == 2) {
                                    if (unreachable || error instanceof SocketTimeoutException && completed.get() == 0)
                                        offline.set(true);
                                    if (consecutiveFailures.incrementAndGet() <= 5)
                                        LOG.warning(asset.name() + " download failed: " + error);
                                    failures.add(asset.name());
                                    break;
                                }
                                try { Thread.sleep(250L << attempt); }
                                catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                            }
                        }
                    }
                });
            }
            pool.shutdown();
            while (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                if (!current.getAsBoolean()) pool.shutdownNow();
            }
        } finally {
            pool.shutdownNow();
        }
        for (SoundAsset pending : queue) failures.add(pending.name());
        return new Result(completed.get(), offline.get(), List.copyOf(failures));
    }
}
