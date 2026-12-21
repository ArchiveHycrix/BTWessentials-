package archive.essentials.mixin;
import archive.essentials.Client;
import archive.essentials.input.*;
import net.minecraft.src.*;
import org.lwjgl.input.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class ClientMixin implements Client.Info {
    @Shadow private static int debugFPS;
    @Shadow private ServerData currentServerData;
    public int essentials$fps(){return debugFPS;}
    public ServerData essentials$server(){return currentServerData;}
    @Inject(method="runTick()V",at=@At("HEAD"))
    private void essentials$begin(CallbackInfo ci){Client.tick((Minecraft)(Object)this);}
    @Inject(method="runTick()V",at=@At("RETURN"))
    private void essentials$end(CallbackInfo ci){Keys.finish((Minecraft)(Object)this);}
    @Inject(method="runTick()V",at=@At(value="INVOKE",target="Lnet/minecraft/src/KeyBinding;onTick(I)V",ordinal=1))
    private void essentials$key(CallbackInfo ci){Keys.press((Minecraft)(Object)this,Keyboard.getEventKey());}
    @Redirect(method="runTick()V",at=@At(value="INVOKE",target="Lorg/lwjgl/input/Mouse;getEventDWheel()I",remap=false))
    private int essentials$wheel(){return Zoom.wheel((Minecraft)(Object)this,Mouse.getEventDWheel());}
    @Inject(method="displayGuiScreen(Lnet/minecraft/src/GuiScreen;)V",at=@At("HEAD"))
    private void essentials$gui(GuiScreen screen,CallbackInfo ci){if(screen!=null) Keys.reset();}
    @Inject(method="loadWorld(Lnet/minecraft/src/WorldClient;Ljava/lang/String;)V",at=@At("HEAD"))
    private void essentials$world(WorldClient world,String name,CallbackInfo ci){Keys.reset();}
}
