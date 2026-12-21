package archive.essentials.mixin;
import archive.essentials.carry.Link;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ItemRenderer.class)
abstract class CarryRenderMixin {
    @Inject(method="renderItemInFirstPerson(F)V",at=@At("RETURN"))
    private void essentials$hands(float partial,CallbackInfo ci){
        archive.essentials.carry.HeldModel.draw(true);
    }
}
