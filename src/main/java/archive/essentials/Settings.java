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
    public enum Opt {
        ZOOM(1), STRENGTH(4,2,12), WHEEL(1), SMOOTH(0), SENSITIVITY(35,5,100),
        SPRINT_TOGGLE(0), SNEAK_TOGGLE(0), STATUS(0),
        FPS(1), XYZ(1), SHADOW(1), BACKGROUND(0), SCALE(100,50,200), POSITION(0,0,3), PRECISION(0,0,3),
        BETTER(1), DEBUG_BG(1), METRICS(1), MEMORY(1), RENDER(1), WORLD(1), VERSIONS(1),
        NOTES_KEY(49,0,255), ZOOM_KEY(46,0,255), F3_KEY(61,0,255), SPRINT_KEY(29,0,255), SNEAK_KEY(-1,-1,255),
        SLIM(0), WORLD_NOTES(0), PREVIEW_ANGLE(25,0,359);
        public final int initial,min,max;
        Opt(int v) { this(v,0,1); }
        Opt(int v,int low,int high) { initial=v; min=low; max=high; }
    }
    private final int[] options=new int[Opt.values().length];
    public int get(Opt key) { return options[key.ordinal()]; }
    public boolean yes(Opt key) { return get(key)!=0; }
    public void set(Opt key,int value) { options[key.ordinal()]=value<key.min||value>key.max?key.initial:value; }
    public void flip(Opt key) { set(key,yes(key)?0:1); }
    public String skin="";
    private Properties retained = new Properties();
    private Path file;
    private int brightness;
    public Settings() { reset(); }
    public boolean on(Option option) { return enabled.contains(option); }
    public void toggle(Option option) { if (!enabled.remove(option)) enabled.add(option); }
    public int brightness() { return brightness; }
    public void brightness(int value) { brightness = Math.max(0, Math.min(100, value)); }
    public void reset() {
        skin="";
        for (Opt k:Opt.values()) set(k,k.initial);
        enabled.clear();
        for (Option option : Option.values()) if (option.initial) enabled.add(option);
        brightness = 20;
    }
    public void load(Path path) {
        file = path;
        reset();
        retained=new Properties();
        if (!Files.exists(path)) return;
        Properties values = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            values.load(reader);
            retained=values;
            skin=values.getProperty("skin","");
            for (Opt k:Opt.values()) {
                try { set(k,Integer.parseInt(values.getProperty(k.name(),""+k.initial))); }
                catch (NumberFormatException ignored) { set(k,k.initial); }
            }
            for (Option option : Option.values()) {
                String value = values.getProperty(option.key);
                if ("true".equalsIgnoreCase(value)) enabled.add(option);
                if ("false".equalsIgnoreCase(value)) enabled.remove(option);
            }
            try { brightness(Integer.parseInt(values.getProperty("brightness", "20"))); }
            catch(NumberFormatException ignored) { brightness(20); }
            if (!"1.1.0".equals(values.getProperty("schema"))) {
                LOG.info("Migrating existing settings to 1.1.0");
                Path backup=path.resolveSibling(path.getFileName()+".pre110");
                if(!Files.exists(backup)) Files.copy(path,backup);
                save();
            }
        } catch (IOException | IllegalArgumentException ex) {
            LOG.log(Level.WARNING, "Cannot read all settings from " + path, ex);
        }
    }
    public void save() {
        if (file == null) return;
        Properties values = new Properties();
        values.putAll(retained);
        values.setProperty("schema","1.1.0");
        values.setProperty("skin",skin);
        for(Opt k:Opt.values()) values.setProperty(k.name(),""+get(k));
        for (Option option : Option.values()) values.setProperty(option.key, Boolean.toString(on(option)));
        values.setProperty("brightness", Integer.toString(brightness));
        try {
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(), "essentials", ".tmp");
            try {
                try (var writer = Files.newBufferedWriter(temp)) { values.store(writer, "BTW Essentials 1.1.0"); }
                try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
                catch (AtomicMoveNotSupportedException ex) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
            } finally { Files.deleteIfExists(temp); }
        } catch (IOException ex) { LOG.log(Level.WARNING, "Cannot save " + file, ex); }
    }
}
