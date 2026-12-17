package archive.essentials.audio;

import java.io.*;
import java.net.*;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.src.SoundPoolEntry;

/** Client-thread-only edits of the effects pool. CE continues to pick variants and play sources. */
public final class SoundRegistry {
    public interface Access {
        Map<String, List<SoundPoolEntry>> essentials$entries();
        URL essentials$url(String name) throws MalformedURLException;
    }

    private record Change(String id, SoundPoolEntry added, SoundPoolEntry replaced) {}
    private static final Pattern TRAILING_DIGITS = Pattern.compile("[0-9]+$");
    private final Access pool;
    private final Map<String, List<SoundPoolEntry>> entries;
    private final List<Change> changes = new ArrayList<>();
    private final Set<String> logged = new HashSet<>();
    private final Set<String> invalid = new HashSet<>();

    SoundRegistry(Access pool) {
        this.pool = pool;
        entries = pool.essentials$entries();
    }

    static String specific(String name) {
        return name.substring(0, name.length()-4).replace('/', '.');
    }
    static String group(String name) {
        return TRAILING_DIGITS.matcher(specific(name)).replaceFirst("");
    }

    // The engine can already have a valid pack override, or just an unusable registration.
    // Query the same mcsounddomain URL that the legacy codec would open.
    boolean existing(String name, SoundAsset expected) {
        String id = group(name);
        SoundPoolEntry original = null;
        for (SoundPoolEntry e : entries.getOrDefault(id, List.of())) {
            if (e.getSoundName().equals(name)) { original = e; break; }
        }
        try {
            URL url = original == null ? pool.essentials$url(name) : original.getSoundUrl();
            String protocol = url.getProtocol();
            if (!protocol.equals("mcsounddomain") && !protocol.equals("file") &&
                    !url.toExternalForm().startsWith("jar:file:")) return original != null;
            try (var in = url.openStream()) {
                byte[] bytes = in.readNBytes(8_388_609);
                if (!(expected != null && expected.matches(bytes)) && !Vorbis.valid(bytes)) {
                    warn(name, "Invalid Ogg/Vorbis data or checksum");
                    invalid.add(name);
                    return false;
                }
            }
            if (original == null) add(name, new SoundPoolEntry(name, url));
            return true;
        } catch (Exception e) {
            if (original != null || expected == null || !(e instanceof FileNotFoundException))
                warn(name, "Resource lookup failed: " + e);
            if (original != null) invalid.add(name);
            return false;
        }
    }

    void local(SoundAsset asset, Path path) throws IOException {
        URL source = path.toUri().toURL();
        add(asset.name(), new SoundPoolEntry("essentials/" + asset.name(), monitored(source, asset.name())));
    }

    // Report file-open failures from the codec, once per resource, without changing its stream.
    private URL monitored(URL source, String name) throws MalformedURLException {
        return new URL(null, source.toExternalForm(), new URLStreamHandler() {
            @Override protected URLConnection openConnection(URL url) {
                return new URLConnection(url) {
                    @Override public void connect() {}
                    @Override public InputStream getInputStream() throws IOException {
                        try { return source.openStream(); }
                        catch (IOException error) {
                            warn(name, "Playback stream failed: " + error);
                            throw error;
                        }
                    }
                };
            }
        });
    }

    void missing(Access requester, String id) {
        if (requester == pool) warn(id, "Unknown or unavailable sound identifier during playback");
    }

    private synchronized void warn(String name, String reason) {
        if (logged.size() < 8 && logged.add(name)) SoundFiles.LOG.warning(name + " — " + reason);
    }

    private void add(String name, SoundPoolEntry entry) {
        String id = group(name);
        put(id, name, entry);
        String variant = specific(name);
        if (!id.equals(variant)) put(variant, name, entry);
    }

    private void put(String id, String name, SoundPoolEntry entry) {
        List<SoundPoolEntry> list = entries.computeIfAbsent(id, key -> new ArrayList<>());
        for (int i = 0; i < list.size(); i++) {
            var old = list.get(i);
            if (old.getSoundName().equals(entry.getSoundName())) return;
            if (old.getSoundName().equals(name)) {
                if (invalid.contains(name)) {
                    list.set(i, entry);
                    changes.add(new Change(id, entry, old));
                }
                return;
            }
        }
        list.add(entry);
        changes.add(new Change(id, entry, null));
    }

    void aliases() {
        alias("mob.villager.hurt", "mob.villager.hit");
        alias("mob.ghast.affectionate scream", "mob.ghast.affectionate_scream");
    }

    private void alias(String alias, String target) {
        if (entries.containsKey(alias)) return;
        for (var item : entries.getOrDefault(target, List.of())) put(alias, item.getSoundName(), item);
    }

    void detach() {
        for (var change : changes) {
            var list = entries.get(change.id());
            if (list == null) continue;
            int index = list.indexOf(change.added());
            if (index < 0) continue;
            if (change.replaced() == null) list.remove(index);
            else list.set(index, change.replaced());
            if (list.isEmpty()) entries.remove(change.id());
        }
        changes.clear();
        invalid.clear();
    }

    int count() { return changes.size(); }
}
