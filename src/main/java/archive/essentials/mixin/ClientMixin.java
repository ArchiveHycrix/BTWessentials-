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
    private void essentials$world(WorldClient world,String name,CallbackInfo ci){Keys.reset();archive.essentials.carry.Link.reset();if(world!=null)archive.essentials.menu.Scene.release((Minecraft)(Object)this);}
    @Inject(method="clickMouse(I)V",at=@At("HEAD"),cancellable=true)
    private void essentials$use(int button,CallbackInfo ci){
        if(button==1&&archive.essentials.carry.Link.use((Minecraft)(Object)this,false,false))ci.cancel();
    }
    @Inject(method="startGame()V",at=@At("HEAD"))
    private void essentials$setup(CallbackInfo ci){archive.essentials.Startup.stage("Setting up display","Thiết lập hiển thị");}
    @Inject(method="refreshResources()V",at=@At("HEAD"))
    private void essentials$assets(CallbackInfo ci){archive.essentials.Startup.stage("Loading resources","Đang tải tài nguyên");}
    @Inject(method="refreshResources()V",at=@At("RETURN"))
    private void essentials$finalize(CallbackInfo ci){archive.essentials.Startup.stage("Preparing interface","Chuẩn bị giao diện");}
    @Inject(method={"startGame()V","shutdownMinecraftApplet()V"},at=@At("RETURN"))
    private void essentials$handoff(CallbackInfo ci){archive.essentials.Startup.close();}
    @Inject(method="displayCrashReport(Lnet/minecraft/src/CrashReport;)V",at=@At("HEAD"))
    private void essentials$crash(CrashReport report,CallbackInfo ci){archive.essentials.Startup.close();}
    @ModifyArg(method="runGameLoop()V",at=@At(value="INVOKE",target="Lorg/lwjgl/opengl/Display;sync(I)V",remap=false),index=0)
    private int essentials$cap(int fps){
        return ((Minecraft)(Object)this).currentScreen instanceof GuiMainMenu&&archive.essentials.Settings.CLIENT.yes(archive.essentials.Settings.Opt.DELUXE)
          ?archive.essentials.Settings.CLIENT.get(archive.essentials.Settings.Opt.CAP):fps;
    }
}
