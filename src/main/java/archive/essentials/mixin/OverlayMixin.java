package archive.essentials.mixin;
import archive.essentials.overlay.DisplayInfo;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GuiIngame.class)
abstract class OverlayMixin {
    @Shadow @Final private Minecraft mc;
    @Shadow protected abstract void renderSpecialElements();
    @Inject(method="renderDebugOverlay()V",at=@At("HEAD"),cancellable=true)
    private void essentials$debug(CallbackInfo ci){
        if(DisplayInfo.debug(mc)){renderSpecialElements();ci.cancel();}
    }
    @Inject(method="renderGameOverlay(FZII)V",at=@At("RETURN"))
    private void essentials$hud(float t,boolean active,int x,int y,CallbackInfo ci){DisplayInfo.hud(mc);}
}
