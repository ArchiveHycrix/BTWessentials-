package archive.essentials.mixin;

import archive.essentials.Settings;
import archive.essentials.render.ParticleVisibility;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
abstract class EffectsMixin {
    @Inject(method="renderParticles(Lnet/minecraft/src/Entity;F)V", at=@At("HEAD"))
    private void essentials$begin(Entity eye, float partial, CallbackInfo ci) {
        ParticleVisibility.active = ParticleVisibility.camera != null && Settings.CLIENT.on(Settings.Option.FPS)
            && Settings.CLIENT.on(Settings.Option.PARTICLES);
    }
    @Inject(method="renderParticles(Lnet/minecraft/src/Entity;F)V", at=@At("RETURN"))
    private void essentials$end(Entity eye, float partial, CallbackInfo ci) {
        ParticleVisibility.active = false;
    }
}
