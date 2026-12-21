package probe;
import net.minecraft.src.*;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import archive.essentials.Settings;
import static archive.essentials.Settings.Opt.*;
@Mixin(Minecraft.class)
abstract class Resize{
 @Shadow protected abstract void resize(int a,int b);
 @Unique int qa$t;
 @Inject(method="runTick()V",at=@At("RETURN"))
 private void qa$run(CallbackInfo ci){
  Minecraft m=(Minecraft)(Object)this;
  if(!(m.currentScreen instanceof GuiMainMenu))return;
  try{
   ++qa$t;
   if(qa$t==10)System.out.println("QA menu ready");
   if(qa$t<60||qa$t%6!=0)return;
   int index=(qa$t-60)/6;
   int[] widths={854,1024,1280,1366,1600,1920,2560,2520};
   int[] heights={480,768,720,768,900,1080,1440,1080};
   if(index>=32){
     if(index==32){Settings.CLIENT.set(SCENE,1);System.out.println("QA static");}
     if(index==47){Settings.CLIENT.set(SCENE,2);System.out.println("QA panorama");}
     if(index==62){Settings.CLIENT.set(SCENE,0);System.out.println("QA matrix done");m.shutdown();}
     return;
   }
   int i=index/4,scale=index%4;
   m.gameSettings.guiScale=scale;
   Settings.CLIENT.set(QUALITY,index%3);
   if(scale==0)Display.setDisplayMode(new DisplayMode(widths[i],heights[i]));
   resize(widths[i],heights[i]);
   GuiScreen screen=m.currentScreen;
   java.util.List buttons=((ListAccess)screen).qa$list();
   if(buttons.size()!=6)throw new AssertionError("Button count "+buttons.size());
   for(Object o:buttons){
    GuiButton b=(GuiButton)o;
    if(b.xPosition<0||b.yPosition<0||b.xPosition+b.width>screen.width||b.yPosition+b.height>screen.height||
       !b.mousePressed(m,b.xPosition+1,b.yPosition+1))throw new AssertionError("Bounds "+index);
    for(Object v:buttons){GuiButton c=(GuiButton)v;
      if(b!=c&&b.xPosition<c.xPosition+c.width&&c.xPosition<b.xPosition+b.width&&b.yPosition<c.yPosition+c.height&&c.yPosition<b.yPosition+b.height)
       throw new AssertionError("Overlap "+index);
    }
   }
   System.out.println("QA bounds PASS "+widths[i]+"x"+heights[i]+" scale "+scale+" logical "+screen.width+"x"+screen.height);
  }catch(Throwable e){e.printStackTrace();m.shutdown();}
 }
}
