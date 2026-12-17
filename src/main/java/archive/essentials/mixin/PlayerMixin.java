package archive.essentials.mixin;

import archive.essentials.AutoJump;
import net.minecraft.src.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
abstract class PlayerMixin {
    @Unique private final AutoJump essentials$jump = new AutoJump();
    @Redirect(method="updateEntityActionState()V", at=@At(value="FIELD", target="Lnet/minecraft/src/MovementInput;jump:Z"))
    private boolean essentials$jumpInput(net.minecraft.src.MovementInput input) {
        return essentials$jump.request((EntityPlayerSP)(Object)this) || input.jump;
    }
}
