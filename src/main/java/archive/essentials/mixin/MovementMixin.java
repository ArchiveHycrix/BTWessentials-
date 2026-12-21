package archive.essentials.mixin;
import archive.essentials.input.Keys;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(MovementInputFromOptions.class)
abstract class MovementMixin {
    @Redirect(method="updatePlayerMoveState()V",at=@At(value="FIELD",target="Lnet/minecraft/src/KeyBinding;pressed:Z",ordinal=5))
    private boolean essentials$sneak(KeyBinding key){return Keys.sneak(key.pressed);}
    @Inject(method="updatePlayerMoveState()V",at=@At("RETURN"))
    private void essentials$slow(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        archive.essentials.carry.Link.slow((MovementInput)(Object)this);
    }
}
