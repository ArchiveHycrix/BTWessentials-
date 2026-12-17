package archive.essentials.mixin;

import archive.essentials.Settings;
import archive.essentials.render.*;
import net.minecraft.src.*;
import java.util.List;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(RenderGlobal.class)
abstract class WorldViewMixin {
    @Shadow private List<WorldRenderer> worldRenderersToUpdate;
    @Unique private final ChunkScheduler essentials$scheduler = new ChunkScheduler();
    @Redirect(method="checkOcclusionQueryResult(II)V", at=@At(value="FIELD", target="Lnet/minecraft/src/WorldRenderer;isVisible:Z", opcode=181))
    private void essentials$consumeResult(WorldRenderer section, boolean result) {
        section.isVisible = ((OcclusionState)section).essentials$visible(result);
    }
    // CE also reads cached visibility when advanced OpenGL is off and issues no queries.
    @Redirect(method="renderSortedRenderers(IIID)I", at=@At(value="FIELD", target="Lnet/minecraft/src/WorldRenderer;isVisible:Z", opcode=180))
    private boolean essentials$drawVisible(WorldRenderer section) {
        if (section.isVisible || !Settings.CLIENT.on(Settings.Option.CHUNKS)) return section.isVisible;
        GameSettings options = Minecraft.getMinecraft().gameSettings;
        return !options.advancedOpengl || options.anaglyph;
    }
    @Inject(method="updateRenderers(Lnet/minecraft/src/EntityLivingBase;Z)Z", at=@At("HEAD"), cancellable=true)
    private void essentials$budget(EntityLivingBase eye, boolean visibleOnly, CallbackInfoReturnable<Boolean> ci) {
        if (Settings.CLIENT.on(Settings.Option.FPS)) ci.setReturnValue(essentials$scheduler.rebuild(worldRenderersToUpdate, eye, visibleOnly));
    }
    @Unique private boolean essentials$cacheValid;
    @Unique private int essentials$chunkX, essentials$chunkZ;
    @Unique private boolean essentials$exists;
    @Inject(method="renderEntities(Lnet/minecraft/src/Vec3;Lnet/minecraft/src/ICamera;F)V", at=@At("HEAD"))
    private void essentials$newFrame(Vec3 eye, ICamera camera, float partial, CallbackInfo ci) {
        essentials$cacheValid = false;
    }
    @Redirect(method="renderEntities(Lnet/minecraft/src/Vec3;Lnet/minecraft/src/ICamera;F)V",
        at=@At(value="INVOKE",target="Lnet/minecraft/src/WorldClient;blockExists(III)Z"))
    private boolean essentials$loaded(WorldClient world, int x, int y, int z) {
        if (y != 0 || !Settings.CLIENT.on(Settings.Option.FPS) || !Settings.CLIENT.on(Settings.Option.ENTITIES))
            return world.blockExists(x, y, z);
        int cx = x >> 4, cz = z >> 4;
        if (!essentials$cacheValid || cx != essentials$chunkX || cz != essentials$chunkZ) {
            essentials$exists = world.blockExists(x, y, z);
            essentials$chunkX = cx;
            essentials$chunkZ = cz;
            essentials$cacheValid = true;
        }
        return essentials$exists;
    }
    @Inject(method="clipRenderersByFrustum(Lnet/minecraft/src/ICamera;F)V", at=@At("HEAD"))
    private void essentials$camera(ICamera camera, float partial, CallbackInfo ci) {
        ParticleVisibility.camera = camera instanceof Frustrum f ? f : null;
    }
}
