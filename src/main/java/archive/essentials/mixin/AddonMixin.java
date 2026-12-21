package archive.essentials.mixin;
import api.AddonHandler;
import archive.essentials.Startup;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=AddonHandler.class,remap=false)
abstract class AddonMixin {
    @Inject(method="setEMIModIDOverrides",at=@At("HEAD"),require=0)
    private static void essentials$addon(String id,CallbackInfo ci){
        if(Startup.tracking()&&id!=null&&!AddonHandler.modsInitialized){
            Startup.addon(FabricLoader.getInstance().getModContainer(id).map(c->c.getMetadata().getName()).orElse(id),AddonHandler.modList.size());
        }
    }
    @Inject(method="initializeMods",at={@At(value="INVOKE",target="Lbtw/BTWMod;initialize()V",shift=At.Shift.AFTER),
        @At(value="INVOKE",target="Lapi/BTWAddon;initialize()V",shift=At.Shift.AFTER)},require=0)
    private static void essentials$step(CallbackInfo ci){Startup.step();}
    @Inject(method="initializeMods",at=@At("RETURN"),require=0)
    private static void essentials$finish(CallbackInfo ci){Startup.stage("Preparing resources","Chuẩn bị tài nguyên");}
}
