package archive.essentials.mixin;

import archive.essentials.audio.MobAudio;
import net.minecraft.src.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class AudioTickMixin {
    @Inject(method="runTick()V", at=@At("HEAD"))
    private void essentials$audioTick(CallbackInfo ci) {
        MobAudio.tick();
    }
}
