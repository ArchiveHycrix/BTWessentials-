package archive.essentials;

import api.AddonHandler;
import api.BTWAddon;
import api.client.debug.DebugRegistryUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.ResourceLocation;

public final class Essentials extends BTWAddon {
    @Override public void initialize() {
        Settings.CLIENT.load(FabricLoader.getInstance().getConfigDir().resolve("archive-essentials.properties"));
        var section = DebugRegistryUtils.registerSection(
            new ResourceLocation("archive_essentials", "position"), DebugRegistryUtils.Side.LEFT);
        section.addEntry(Coordinates::lines);
        AddonHandler.logMessage("BTW Essentials 1.0.0 (Archive.Essentials) initialized");
    }
}
