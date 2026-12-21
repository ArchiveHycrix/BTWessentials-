package archive.essentials.mixin;
import net.minecraft.src.*;
import archive.essentials.carry.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(NetServerHandler.class)
abstract class ServerMixin {
    @Shadow public EntityPlayerMP playerEntity;
    @Unique private final Authority essentials$server=new Authority();
    @Inject(method="networkTick()V",at=@At("HEAD"))
    private void essentials$sync(CallbackInfo ci){essentials$server.tick(playerEntity);}
    @Inject(method="handleCustomPayload(Lnet/minecraft/src/Packet250CustomPayload;)V",at=@At("HEAD"),cancellable=true)
    private void essentials$receive(Packet250CustomPayload p,CallbackInfo ci){
        if(Channel.ID.equals(p.channel)){ci.cancel();essentials$server.receive(playerEntity,p);}
    }
}
