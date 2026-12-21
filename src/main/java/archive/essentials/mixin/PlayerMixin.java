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
    @Redirect(method="onLivingUpdate()V",at=@At(value="INVOKE",target="Lnet/minecraft/src/EntityPlayerSP;isUsingSpecialKey()Z",ordinal=0))
    private boolean essentials$previous(EntityPlayerSP player){return false;}
    @Redirect(method="onLivingUpdate()V",at=@At(value="INVOKE",target="Lnet/minecraft/src/EntityPlayerSP;isUsingSpecialKey()Z",ordinal=1))
    private boolean essentials$start(EntityPlayerSP player){return archive.essentials.input.Keys.sprintRequest(player);}
    @Redirect(method="onLivingUpdate()V",at=@At(value="INVOKE",target="Lnet/minecraft/src/EntityPlayerSP;isUsingSpecialKey()Z",ordinal=2))
    private boolean essentials$stop(EntityPlayerSP player){return false;}
}
