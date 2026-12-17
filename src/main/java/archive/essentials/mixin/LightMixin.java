package archive.essentials.mixin;

import archive.essentials.Settings;
import archive.essentials.render.Brightness;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
abstract class LightMixin {
    @Shadow private boolean lightmapUpdateNeeded;
    @Unique private final Brightness essentials$curve = new Brightness();
    @Unique private int essentials$previous = -1;
    @Inject(method="updateCameraAndRender(F)V", at=@At("HEAD"))
    private void essentials$refresh(float partial, CallbackInfo ci) {
        int level = Settings.CLIENT.brightness();
        if (essentials$previous != level) {
            essentials$previous = level;
            lightmapUpdateNeeded = true;
        }
    }
    @ModifyArg(method="modUpdateLightmapOverworld(Lnet/minecraft/src/WorldClient;F)V",
        at=@At(value="INVOKE",target="Lnet/minecraft/src/TextureUtil;uploadTexture(I[III)V"), index=1)
    private int[] essentials$overworld(int[] colors) {
        return essentials$curve.apply(colors, Settings.CLIENT.brightness());
    }
    @Redirect(method="updateLightmap(F)V", at=@At(value="INVOKE",
        target="Lnet/minecraft/src/DynamicTexture;updateDynamicTexture()V"), require=2)
    private void essentials$other(DynamicTexture texture) {
        int level = Settings.CLIENT.brightness();
        if (level == 0) texture.updateDynamicTexture();
        else TextureUtil.uploadTexture(texture.getGlTextureId(), essentials$curve.apply(texture.getTextureData(), level), 16, 16);
    }
}
