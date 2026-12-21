package archive.essentials.mixin;
import net.minecraft.src.*;
import archive.essentials.menu.Deluxe;
import archive.essentials.Settings;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GuiMainMenu.class)
abstract class TitleMixin extends GuiScreen {
    @Unique private Deluxe essentials$menu;
    @Unique private boolean essentials$failed;
    @Inject(method="initGui()V",at=@At("HEAD"),cancellable=true)
    private void essentials$layout(CallbackInfo ci){
        if(!essentials$failed&&Settings.CLIENT.yes(Settings.Opt.DELUXE)&&!mc.isDemo()){
            if(essentials$menu==null){
                if(archive.essentials.menu.Scene.class.getResource("/assets/archive_essentials/plate.png")==null||
                   archive.essentials.menu.Scene.class.getResource("/assets/archive_essentials/logo.png")==null)return;
                essentials$menu=new Deluxe(this);
            }
            essentials$menu.layout(buttonList);ci.cancel();
        }else essentials$menu=null;
    }
    @Inject(method="drawScreen(IIF)V",at=@At("HEAD"),cancellable=true)
    private void essentials$draw(int x,int y,float tick,CallbackInfo ci){
        if(essentials$menu==null)return;
        try{essentials$menu.draw(x,y);ci.cancel();}
        catch(RuntimeException|LinkageError e){
            essentials$failed=true;archive.essentials.Client.LOG.warning("Using classic title: "+e);
            buttonList.clear();initGui();
        }
    }
    @Inject(method="actionPerformed(Lnet/minecraft/src/GuiButton;)V",at=@At("HEAD"),cancellable=true)
    private void essentials$action(GuiButton b,CallbackInfo ci){if(essentials$menu!=null){ci.cancel();essentials$menu.action(b);}}
    @Inject(method="keyTyped(CI)V",at=@At("HEAD"),cancellable=true)
    private void essentials$key(char c,int k,CallbackInfo ci){if(essentials$menu!=null){ci.cancel();essentials$menu.key(k);}}
    @Inject(method="mouseClicked(III)V",at=@At("HEAD"),cancellable=true)
    private void essentials$mouse(int x,int y,int b,CallbackInfo ci){
        if(essentials$menu!=null){ci.cancel();if(!essentials$menu.press(x,y,b))super.mouseClicked(x,y,b);}
    }
}
