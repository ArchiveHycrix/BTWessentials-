package archive.essentials.mixin;
import net.minecraft.src.*;
import archive.essentials.carry.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(NetClientHandler.class)
abstract class PacketMixin {
    @Inject(method="handleCustomPayload(Lnet/minecraft/src/Packet250CustomPayload;)V",at=@At("HEAD"),cancellable=true)
    private void essentials$receive(Packet250CustomPayload p,CallbackInfo ci){
        if(Channel.ID.equals(p.channel)){ci.cancel();Link.receive((NetClientHandler)(Object)this,p);}
    }
}
