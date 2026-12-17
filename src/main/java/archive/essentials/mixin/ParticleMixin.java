package archive.essentials.mixin;

import archive.essentials.render.ParticleVisibility;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityFX.class)
abstract class ParticleMixin {
    @Inject(method="renderParticle(Lnet/minecraft/src/Tessellator;FFFFFF)V", at=@At("HEAD"), cancellable=true)
    private void essentials$cull(Tessellator tess, float t, float a, float b, float c, float d, float e, CallbackInfo ci) {
        if (!ParticleVisibility.active) return;
        var p = (EntityFX)(Object)this;
        // Vanilla billboard vertices are +/- scale times at most two camera basis components.
        double radius = 0.2 * Math.abs(p.particleScale) + 0.02;
        double x = p.prevPosX + (p.posX - p.prevPosX) * t;
        double y = p.prevPosY + (p.posY - p.prevPosY) * t;
        double z = p.prevPosZ + (p.posZ - p.prevPosZ) * t;
        if (!ParticleVisibility.camera.isBoxInFrustum(x-radius, y-radius, z-radius, x+radius, y+radius, z+radius))
            ci.cancel();
    }
}
