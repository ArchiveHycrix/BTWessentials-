package archive.essentials;

import api.client.debug.DebugRegistryUtils;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;
import java.util.logging.Logger;
import net.minecraft.src.*;
import archive.essentials.input.Keys;
import archive.essentials.skin.Skins;
import archive.essentials.overlay.DisplayInfo;

public final class Client {
    public static final Logger LOG=Logger.getLogger("BTW Essentials");
    public static Path home;
    private static boolean initialized;
    public interface Info { int essentials$fps(); ServerData essentials$server(); }
    public static void install(){
        archive.essentials.audio.MobAudio.initialize(FabricLoader.getInstance().getGameDir());
        setup(FabricLoader.getInstance().getGameDir());
        var section = DebugRegistryUtils.registerSection(
            new ResourceLocation("archive_essentials", "position"), DebugRegistryUtils.Side.LEFT);
        section.addEntry(Coordinates::lines);
    }
    public static void setup(Path game) {
        home=game.resolve("btw-essentials");
        LOG.info("BTW Essentials 1.2.0 client initialized. Local data at "+home);
    }
    public static void tick(Minecraft mc) {
        if (home==null) return;
        if (!initialized && mc.gameSettings!=null && mc.getTextureManager()!=null) {
            initialized=true;
            Keys.diagnose(mc);
            Skins.restore(mc);
            LOG.info("HUD and settings ready");
        }
        Keys.tick(mc);
    }
}
