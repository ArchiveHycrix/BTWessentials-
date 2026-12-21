package archive.essentials;

import archive.essentials.render.Brightness;
import java.nio.file.*;
import java.util.*;

public final class RegressionChecks {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        archive.essentials.audio.AudioChecks.run();
        QualityChecks.run();
        ClarityChecks.run();
        var curve = new Brightness();
        int[] colors = new int[256];
        for (int i = 0; i < 256; i++) colors[i] = 0xff000000 | i << 16 | i << 8 | i;
        var copy = colors.clone();
        check(curve.apply(colors, 0) == colors, "zero brightness must pass through");
        for (int level = 1; level <= 100; ++level) {
            int[] result = curve.apply(colors, level);
            check(result[0] == colors[0] && result[255] == colors[255], "darkness and white");
            int previous = 0;
            for (int i = 1; i < 256; i++) {
                int v = result[i] & 255;
                check(v >= i && v >= previous && v-i <= 42, "monotonic bounded luminance");
                check((result[i] >>> 24) == 255, "alpha");
                previous = v;
            }
        }
        check(Arrays.equals(colors, copy), "original texture must remain intact");
        colors[0] = 0xff111313;
        check(curve.apply(colors, 100)[0] == colors[0], "custom palette at zero light");
        Path dir = Files.createTempDirectory("btw-settings"), file = dir.resolve("prefs.properties");
        try {
            var settings = new Settings();
            settings.load(file);
            check(!settings.on(Settings.Option.JUMP) && settings.brightness()==20, "defaults");
            for (Settings.Option option : Settings.Option.values()) settings.toggle(option);
            settings.brightness(63);
            settings.save();
            var restored = new Settings();
            restored.load(file);
            for (Settings.Option option : Settings.Option.values()) check(restored.on(option)==settings.on(option), option.name());
            check(restored.brightness()==63, "roundtrip");
            restored.brightness(900); check(restored.brightness()==100, "upper bound");
            restored.brightness(-1); check(restored.brightness()==0, "lower bound");
            restored.reset(); restored.save();
            settings.load(file); check(settings.brightness()==20 && !settings.on(Settings.Option.JUMP), "saved reset");
            Files.writeString(file, "brightness=93\nautoJump=true\ncoordinates=false\nparticles=false\n");
            settings.load(file);
            check(settings.brightness()==93 && settings.on(Settings.Option.JUMP) &&
                !settings.on(Settings.Option.COORDS) && !settings.on(Settings.Option.PARTICLES), "1.0.0 preferences");
            check(settings.on(Settings.Option.MOB_SOUNDS) && settings.on(Settings.Option.AUTO_DOWNLOAD), "new audio defaults");
        } finally { Files.deleteIfExists(file.resolveSibling("prefs.properties.pre120")); Files.deleteIfExists(file); Files.deleteIfExists(dir); }
        System.out.println("Passed brightness and configuration regressions.");
    }
}
