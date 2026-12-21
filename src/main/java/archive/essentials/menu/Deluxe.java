package archive.essentials.menu;
import net.minecraft.src.*;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.input.*;
import archive.essentials.skin.*;
import archive.essentials.ui.*;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;
import static archive.essentials.Text.tr;
import static org.lwjgl.opengl.GL11.*;
import static java.lang.Math.*;

public final class Deluxe extends Gui {
    private static final ResourceLocation STEVE=new ResourceLocation("btw","textures/entity/player/wide/steve.png");
    private static String version(String id,String fallback){
        return FabricLoader.getInstance().getModContainer(id).map(v->v.getMetadata().getVersion().getFriendlyString()).orElse(fallback);
    }
    private static final String FOOT="Minecraft "+version("minecraft","1.6.4")+" | BTW CE "+version("btw","3.1.1");
    private static final String BRAND="Better Than Wolves Deluxe";
    private final Scene scene=new Scene();
    private final GuiScreen owner;
    private final Stone[] buttons=new Stone[6];
    private int width,height,cx,feet,start,btnw,bh,left,focus=-1,anchor,lastX,lastY;
    private double angle=14,head,tilt;
    private boolean dragging;
    public Deluxe(GuiScreen page){owner=page;}
    public void layout(java.util.List list){
        width=owner.width;height=owner.height;
        int area=min(width,(int)(height*1.88));
        left=round(area*.088f);btnw=max(102,round(area*.235f));bh=max(18,round(height*.072f));
        int gap=max(2,round(height*.013f));
        start=min(round(height*.39f),height-24-5*(gap+bh));
        cx=width-round(area*.264f);feet=(int)(height*.736);
        int sw=max(94,round(area*.155f));
        String[] labels={I18n.getString("menu.singleplayer"),I18n.getString("menu.multiplayer"),"Mods",I18n.getString("menu.options"),I18n.getString("menu.quit"),tr("Options Skin","Chọn skin")};
        list.clear();
        for(int i=0;i<6;i++){
            buttons[i]=i==5?new Stone(i,cx-sw/2,feet+6,sw,max(17,bh*4/5),labels[i]):
                new Stone(i,left,start+i*(bh+gap),btnw,bh,labels[i]);
            list.add(buttons[i]);
        }
        dragging=false;focus=-1;
    }
    public void action(GuiButton b){
        Minecraft mc=Minecraft.getMinecraft();
        switch(b.id){
            case 0->mc.displayGuiScreen(new GuiSelectWorld(owner));
            case 1->mc.displayGuiScreen(new GuiMultiplayer(owner));
            case 2->mc.displayGuiScreen(new ModsScreen(owner));
            case 3->mc.displayGuiScreen(new GuiOptions(owner,mc.gameSettings,true));
            case 4->mc.shutdown();
            case 5->mc.displayGuiScreen(new SkinScreen(owner));
        }
    }
    public void key(int k){
        Minecraft mc=Minecraft.getMinecraft();
        if(k==Keyboard.KEY_L)mc.displayGuiScreen(new GuiLanguage(owner,mc.gameSettings,mc.getLanguageManager()));
        if(k==Keyboard.KEY_TAB||k==Keyboard.KEY_DOWN||k==Keyboard.KEY_RIGHT)focus=(focus+1)%6;
        if(k==Keyboard.KEY_UP||k==Keyboard.KEY_LEFT)focus=focus<0?5:(focus+5)%6;
        if((k==Keyboard.KEY_RETURN||k==Keyboard.KEY_SPACE||k==Keyboard.KEY_NUMPADENTER)&&focus>=0){
            mc.sndManager.playSoundFX("random.click",1,1);action(buttons[focus]);
        }
    }
    public boolean press(int x,int y,int b){
        if(b==0&&CLIENT.yes(MODEL)&&abs(x-cx)<height*.14&&y>height*.24&&y<=feet){
            dragging=true;anchor=x;return true;
        }
        return false;
    }
    private static void text(FontRenderer f,String label,float cx,float cy,float k,int color){
        glPushMatrix();glTranslatef(cx,cy,0);glScalef(k,k,1);
        f.drawStringWithShadow(label,-f.getStringWidth(label)/2,-4,color);glPopMatrix();
    }
    public void draw(int x,int y){
        Minecraft mc=Minecraft.getMinecraft();
        if(x!=lastX||y!=lastY){focus=-1;lastX=x;lastY=y;}
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try{
            scene.draw(width,height,x,y);
            scene.panel(left-8,start-8,btnw+16,buttons[4].yPosition-start+bh+16);
            double logoW=min(btnw*1.14,(start-14)*1.45);
            Scene.sprite("logo",left+(btnw-logoW)/2,Math.max(7,(start-logoW*775/1186)*.46),logoW,logoW*775/1186,1);
            if(CLIENT.yes(MODEL)){
                double delta=scene.dt,blend=1-exp(-delta*7);
                if(dragging&&!Mouse.isButtonDown(0)){dragging=false;angle=IEEEremainder(angle,360);}
                if(dragging){angle+=(x-anchor)*1.65;anchor=x;}else angle+=(14-angle)*blend*.51;
                double u=CLIENT.yes(TRACKING)&&!dragging?max(-1,min(1,(x-cx)*3d/width)):0;
                double v=CLIENT.yes(TRACKING)&&!dragging?max(-1,min(1,(y-height*.35)*3/height)):0;
                head+=(u-head)*blend;tilt+=(v-tilt)*blend;
                float breath=CLIENT.yes(IDLE)?(float)sin(scene.clock*1.8):0;
                float scale=height*.45f/32;
                Scene.sprite("shadow",cx-scale*14,feet-scale*2.4,scale*28,scale*5,.92f);
                glDepthMask(true);glClear(GL_DEPTH_BUFFER_BIT);
                Layers.get(Skins.slim()).pose(mc,Skins.texture()==null?STEVE:Skins.texture(),cx,feet-round(24*scale),scale*(1+.002f*breath),
                        (float)(angle-head*8),(float)head*-.47f,(float)tilt*.27f,breath);
                glDisable(GL_DEPTH_TEST);
            }
            for(Stone b:buttons)b.drawButton(mc,x,y);
            float k=max(.75f,min(height/351f,width/530f));
            text(mc.fontRenderer,FOOT,6+mc.fontRenderer.getStringWidth(FOOT)*k/2,height-8*k,k,0xeee7dd);
            text(mc.fontRenderer,BRAND,width-6-mc.fontRenderer.getStringWidth(BRAND)*k/2,height-8*k,k,0xeee7dd);
        }finally{glPopMatrix();glPopAttrib();}
    }
    private final class Stone extends GuiButton {
        Stone(int i,int x,int y,int w,int h,String label){super(i,x,y,w,h,label);}
        public void drawButton(Minecraft mc,int x,int y){
            boolean hover=focus<0?mousePressed(mc,x,y):focus==id;
            Scene.sprite(hover?"button1":"button0",xPosition,yPosition,width,height,1);
            if(id==5)Scene.sprite("shirt",xPosition+height*.22,yPosition+height*.13,height*.72,height*.72,1);
            float ratio=min(height*.484f/9,(width-(id==5?height+8:7))/(float)max(1,mc.fontRenderer.getStringWidth(displayString)));
            text(mc.fontRenderer,displayString,xPosition+width/2f+(id==5?height*.37f:0),yPosition+height*.5f,ratio,hover?0xffff9a:0xffffff);
        }
    }
}
