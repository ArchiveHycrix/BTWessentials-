package archive.essentials;

import java.io.*;
import java.nio.file.*;
import java.util.EnumSet;
import java.util.Properties;
import java.util.logging.*;

public final class Settings {
    public enum Option {
        CHUNKS("chunkFix", "Chunk Rendering Fix", true),
        COORDS("coordinates", "Restore XYZ Coordinates", true),
        JUMP("autoJump", "Auto Jump", false),
        FPS("optimization", "FPS Optimization", true),
        ENTITIES("entities", "Entity Rendering Optimization", true),
        PARTICLES("particles", "Particle Optimization", true),
        MOB_SOUNDS("mobSounds", "Mob Sound Restoration", true),
        AUTO_DOWNLOAD("autoDownload", "Automatic Sound Download", true);
        final String key;
        public final String label;
        final boolean initial;
        Option(String key, String label, boolean initial) {
            this.key = key;
            this.label = label;
            this.initial = initial;
        }
    }
    public static final Settings CLIENT = new Settings();
    private static final Logger LOG = Logger.getLogger("BTW Essentials");
    private final EnumSet<Option> enabled = EnumSet.noneOf(Option.class);
    private Path file;
    private int brightness;
    public Settings() { reset(); }
    public boolean on(Option option) { return enabled.contains(option); }
    public void toggle(Option option) { if (!enabled.remove(option)) enabled.add(option); }
    public int brightness() { return brightness; }
    public void brightness(int value) { brightness = Math.max(0, Math.min(100, value)); }
    public void reset() {
        enabled.clear();
        for (Option option : Option.values()) if (option.initial) enabled.add(option);
        brightness = 20;
    }
    public void load(Path path) {
        file = path;
        reset();
        if (!Files.exists(path)) return;
        Properties values = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            values.load(reader);
            for (Option option : Option.values()) {
                String value = values.getProperty(option.key);
                if ("true".equalsIgnoreCase(value)) enabled.add(option);
                if ("false".equalsIgnoreCase(value)) enabled.remove(option);
            }
            brightness(Integer.parseInt(values.getProperty("brightness", "20")));
        } catch (IOException | IllegalArgumentException ex) {
            LOG.log(Level.WARNING, "Cannot read all settings from " + path, ex);
        }
    }
    public void save() {
        if (file == null) return;
        Properties values = new Properties();
        for (Option option : Option.values()) values.setProperty(option.key, Boolean.toString(on(option)));
        values.setProperty("brightness", Integer.toString(brightness));
        try {
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(), "essentials", ".tmp");
            try {
                try (var writer = Files.newBufferedWriter(temp)) { values.store(writer, "BTW Essentials 1.0.1"); }
                try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
                catch (AtomicMoveNotSupportedException ex) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
            } finally { Files.deleteIfExists(temp); }
        } catch (IOException ex) { LOG.log(Level.WARNING, "Cannot save " + file, ex); }
    }
}
