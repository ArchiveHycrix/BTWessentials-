package archive.essentials.mixin;
import archive.essentials.skin.Skins;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(AbstractClientPlayer.class)
abstract class SkinMixin {
    @Inject(method="getLocationSkin()Lnet/minecraft/src/ResourceLocation;",at=@At("HEAD"),cancellable=true)
    private void essentials$local(CallbackInfoReturnable<ResourceLocation> ci){
        if(Skins.active((Entity)(Object)this))ci.setReturnValue(Skins.texture());
    }
}
