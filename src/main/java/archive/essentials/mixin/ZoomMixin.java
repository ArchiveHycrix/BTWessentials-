package archive.essentials.mixin;
import archive.essentials.input.Zoom;
import archive.essentials.overlay.DisplayInfo;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(EntityRenderer.class)
abstract class ZoomMixin {
    @Shadow private Minecraft mc;
    @Inject(method="updateCameraAndRender(F)V",at=@At("HEAD"))
    private void essentials$frame(float t,CallbackInfo ci) { Zoom.frame(mc); DisplayInfo.frame(); }
    @Inject(method="getFOVModifier(FZ)F",at=@At("RETURN"),cancellable=true)
    private void essentials$fov(float t,boolean world,CallbackInfoReturnable<Float> ci) {
        if(world) ci.setReturnValue(Zoom.fov(ci.getReturnValueF()));
    }
    @ModifyArg(method="updateCameraAndRender(F)V",at=@At(value="INVOKE",target="Lnet/minecraft/src/EntityClientPlayerMP;setAngles(FF)V"),index=0)
    private float essentials$x(float x){return Zoom.motion(x,true);}
    @ModifyArg(method="updateCameraAndRender(F)V",at=@At(value="INVOKE",target="Lnet/minecraft/src/EntityClientPlayerMP;setAngles(FF)V"),index=1)
    private float essentials$y(float y){return Zoom.motion(y,false);}
}
