package archive.essentials;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.src.Minecraft;
import net.minecraft.src.MathHelper;

final class Coordinates {
    private static final String[] DIRECTIONS = {"South (+Z)", "West (-X)", "North (-Z)", "East (+X)"};
    static Optional<String> lines(Minecraft mc, boolean extended) {
        var p = mc.thePlayer;
        if (p == null || !Settings.CLIENT.on(Settings.Option.COORDS)) return Optional.empty();
        double feet = p.boundingBox.minY;
        int x = MathHelper.floor_double(p.posX), y = MathHelper.floor_double(feet), z = MathHelper.floor_double(p.posZ);
        String block = "Block: " + x + " / " + y + " / " + z;
        if (extended) return Optional.of(block);
        int facing = MathHelper.floor_double(p.rotationYaw / 90.0 + 0.5) & 3;
        return Optional.of(String.format(Locale.ROOT,
            "XYZ: %.2f / %.2f / %.2f%n%s%nChunk: %d / %d%nFacing: %s",
            p.posX, feet, p.posZ, block, x >> 4, z >> 4, DIRECTIONS[facing]).replace("\r", ""));
    }
}
