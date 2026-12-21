package archive.essentials.ui;
import archive.essentials.*;
import net.minecraft.src.*;

abstract class Page extends GuiScreen {
    protected final GuiScreen parent;
    protected final Settings cfg=Settings.CLIENT;
    protected int cx,top;
    private final String title;
    private boolean logged;
    Page(GuiScreen parent,String name){this.parent=parent;title=name;}
    @Override public void initGui(){
        buttonList.clear();cx=width/2;top=height/2-110;
        if(!logged){Client.LOG.fine("Opening "+title);logged=true;}
    }
    protected GuiButton button(int id,int x,int y,int w,String text){
        GuiButton b=new GuiButton(id,x,y,w,20,Text.local(text));buttonList.add(b);return b;
    }
    protected void done(){mc.displayGuiScreen(parent);}
    protected void title(int y){drawCenteredString(fontRenderer,Text.local(title),cx,y,0xffffff);}
    protected String fit(String str,int width){return fontRenderer.getStringWidth(str)<=width?str:fontRenderer.trimStringToWidth(str,Math.max(1,width-10))+"...";}
    @Override protected void keyTyped(char c,int key){if(key==1)done();}
    @Override public void onGuiClosed(){cfg.save();}
}
