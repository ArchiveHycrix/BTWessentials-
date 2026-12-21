package archive.essentials;

import api.AddonHandler;
import api.BTWAddon;
import api.client.debug.DebugRegistryUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.ResourceLocation;

public final class Essentials extends BTWAddon {
    @Override public void initialize() {
        // CE defaults both flags to true and builds an overlong channel from our ID.
        // This optional addon negotiates its own versioned channel, BTE|Clarity1.
        isRequiredClientAndServer=false;
        shouldVersionCheck=false;
        Settings.CLIENT.load(FabricLoader.getInstance().getConfigDir().resolve("archive-essentials.properties"));
        if(FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT) Client.install();
        AddonHandler.logMessage("BTW Essentials 1.2.0 (Archive.Essentials) initialized");
    }
}
