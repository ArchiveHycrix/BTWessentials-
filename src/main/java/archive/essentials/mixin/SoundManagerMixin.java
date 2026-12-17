package archive.essentials.mixin;

import archive.essentials.audio.MobAudio;
import java.io.File;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundManager.class)
abstract class SoundManagerMixin {
    @Shadow @Final private File fileAssets;
    @Shadow @Final private SoundPool soundPoolSounds;

    // CE has now loaded its sound mappings and refreshed all three pools.
    @Inject(method="onResourceManagerReload(Lnet/minecraft/src/ResourceManager;)V", at=@At("RETURN"))
    private void essentials$audioReload(ResourceManager resources, CallbackInfo ci) {
        MobAudio.attach(soundPoolSounds, fileAssets.toPath());
    }
}
