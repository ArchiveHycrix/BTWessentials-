package archive.essentials.audio;

import archive.essentials.Settings;
import static archive.essentials.Settings.Option.*;
import static archive.essentials.audio.SoundFiles.LOG;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.src.SoundPool;

/** Only the client tick touches Minecraft's resource manager and SoundPool. */
public final class MobAudio {
    public enum Phase {
        OFF("Restoration OFF"), CHECKING("Checking Sound Assets..."), DOWNLOADING("Downloading Sound Assets..."),
        REGISTERING("Registering Sounds..."), READY("Sound Assets Ready"), MISSING("Missing Sound Assets"),
        OFFLINE("Offline Mode"), FAILED("Download Failed");
        public final String label;
        Phase(String text) { label = text; }
    }

    private static Path game, assets;
    private static SoundRegistry registry;
    private static List<SoundAsset> catalog = List.of();
    private static List<String> nativeNames = List.of();
    private static volatile Pass active;
    private static Phase phase = Phase.OFF;
    private static int available, nativeCount;
    private static final ThreadPoolExecutor WORK = new ThreadPoolExecutor(0, 1, 2, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), task -> {
            Thread t = new Thread(task, "BTW Essentials sound scan");
            t.setDaemon(true);
            return t;
        });

    private MobAudio() {}

    public static void initialize(Path directory) {
        game = directory;
        try {
            catalog = SoundAsset.catalog();
            nativeNames = SoundAsset.lines("native.txt");
            LOG.info("Minecraft 1.6.4 index " + SoundAsset.INDEX + ", " + catalog.size() +
                    " variants. Cache: " + game.resolve("btw-essentials/legacy/sound"));
            if (registry != null) apply();
        } catch (Exception e) {
            phase = Phase.FAILED;
            LOG.warning("Unable to load legacy sound index: " + e);
        }
    }

    public static void attach(SoundPool pool, Path directory) {
        active = null;
        assets = directory;
        registry = new SoundRegistry((SoundRegistry.Access)pool);
        LOG.info("Effects pool refreshed. --assetsDir=" + directory + ", checking sound/, virtual/legacy, objects and active packs");
        if (game != null) apply();
    }

    public static void reportMissing(SoundRegistry.Access pool, String id) {
        if (phase != Phase.OFF && active == null && registry != null && id != null &&
                (id.startsWith("mob.") || id.startsWith("btw:entity."))) registry.missing(pool, id);
    }

    public static Phase phase() { return phase; }
    public static String summary() {
        return "Legacy: " + available + "/" + catalog.size() + "    BTW: " + nativeCount + "/" + nativeNames.size();
    }
    public static boolean busy() { return active != null; }
    public static void apply() { start(Settings.CLIENT.on(AUTO_DOWNLOAD)); }
    public static void repair() { start(true); }
    public static void reload() { start(false); }

    private static void start(boolean download) {
        active = null;
        if (registry == null || catalog.isEmpty()) { phase = Phase.FAILED; return; }
        registry.detach();
        available = nativeCount = 0;
        if (!Settings.CLIENT.on(MOB_SOUNDS)) { phase = Phase.OFF; return; }
        phase = Phase.CHECKING;
        active = new Pass(download);
    }

    public static void tick() {
        Pass pass = active;
        if (pass == null) return;
        try {
            pass.update();
        } catch (Exception e) {
            LOG.warning("Could not register restored audio: " + e);
            active = null;
            phase = Phase.FAILED;
        }
    }

    private record Found(SoundAsset asset, Path file) {}

    private static final class Pass {
        final boolean download;
        final SoundFiles files = new SoundFiles(game, assets, () -> active == this);
        final List<SoundAsset> lookup = new ArrayList<>();
        final Set<String> unresolved = new LinkedHashSet<>();
        final Queue<Found> pending = new ConcurrentLinkedQueue<>();
        int index;
        boolean submitted;
        volatile boolean network;
        volatile SoundFiles.Result result;
        Pass(boolean download) { this.download = download; }

        void update() {
            if (!submitted) {
                // Small batches keep legacy pack I/O on its owning thread without scanning every frame.
                long until = System.nanoTime() + 1_500_000;
                int count = nativeNames.size() + catalog.size();
                for (int n = 0; n < 16 && index < count; n++, index++) {
                    if (n > 0 && System.nanoTime() >= until) return;
                    if (index < nativeNames.size()) {
                        String name = nativeNames.get(index);
                        if (registry.existing(name, null)) nativeCount++;
                        else unresolved.add(name);
                    } else {
                        SoundAsset asset = catalog.get(index - nativeNames.size());
                        if (registry.existing(asset.name(), asset)) available++;
                        else {
                            lookup.add(asset);
                            unresolved.add(asset.name());
                        }
                    }
                }
                if (index < count) return;
                submitted = true;
                LOG.info("Existing resources: " + summary() + ". Checking " + lookup.size() + " local fallbacks");
                WORK.execute(this::scan);
            }
            if (network) phase = Phase.DOWNLOADING;
            if (result != null || !network && !pending.isEmpty()) phase = Phase.REGISTERING;
            for (int i = 0; i < 32; ++i) {
                Found item = pending.poll();
                if (item == null) break;
                try {
                    registry.local(item.asset(), item.file());
                    unresolved.remove(item.asset().name());
                    available++;
                } catch (Exception e) {
                    LOG.warning("Registration failed for " + item.asset().name() + ": " + e);
                }
            }
            if (result != null && pending.isEmpty()) {
                registry.aliases();
                if (unresolved.isEmpty()) phase = Phase.READY;
                else if (result.offline()) phase = Phase.OFFLINE;
                else phase = result.failed().isEmpty() ? Phase.MISSING : Phase.FAILED;
                LOG.info(phase.label + " — " + summary() + ", downloaded=" + result.downloaded() +
                        ", added pool entries (including numbered keys)=" + registry.count() +
                        ", unresolved=" + unresolved.size() + " " + unresolved.stream().limit(16).toList() +
                        (unresolved.size() > 16 ? " (first 16)" : ""));
                active = null;
            }
        }

        void scan() {
            if (active != this) return;
            try {
                List<SoundAsset> missing = new ArrayList<>();
                for (SoundAsset asset : lookup) {
                    if (active != this) return;
                    Path file = null;
                    try { file = files.find(asset); }
                    catch (IOException e) { LOG.warning("Local sound unavailable: " + e); }
                    if (file != null) pending.add(new Found(asset, file));
                    else missing.add(asset);
                }
                LOG.info("Validated locally=" + (lookup.size()-missing.size()) + ", missing=" + missing.size() +
                        ", network permitted=" + download);
                network = download && !missing.isEmpty();
                result = network ? files.download(missing, (asset, path) -> pending.add(new Found(asset, path)))
                                 : new SoundFiles.Result(0, false, List.of());
            } catch (Exception e) {
                LOG.warning("Sound verification interrupted: " + e);
                result = new SoundFiles.Result(0, false, List.of("scan"));
            }
        }
    }
}
