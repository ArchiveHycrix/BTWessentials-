package archive.essentials.mixin;

import archive.essentials.Settings;
import archive.essentials.render.OcclusionState;
import net.minecraft.src.WorldRenderer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class SectionMixin implements OcclusionState {
    @Unique private boolean essentials$obsoleteQuery;
    @Inject(method="setPosition(III)V", at=@At(value="INVOKE", target="Lnet/minecraft/src/WorldRenderer;setDontDraw()V"))
    private void essentials$relocated(int x, int y, int z, CallbackInfo ci) {
        var section = (WorldRenderer)(Object)this;
        if (Settings.CLIENT.on(Settings.Option.CHUNKS)) {
            essentials$obsoleteQuery = section.isWaitingOnOcclusionQuery;
            section.isVisible = true;
        }
    }
    @Override public boolean essentials$visible(boolean result) {
        boolean obsolete = essentials$obsoleteQuery;
        essentials$obsoleteQuery = false;
        return result || (obsolete && Settings.CLIENT.on(Settings.Option.CHUNKS));
    }
}
