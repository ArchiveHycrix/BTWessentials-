package archive.essentials.menu;
import net.minecraft.src.*;
import java.util.HashMap;
import org.lwjgl.opengl.Display;
import static java.lang.Math.*;
import static org.lwjgl.opengl.GL11.*;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;

/** Render in a 1200 x 675 coordinate space. Depth displacement is continuous at shorelines. */
public final class Scene {
    private static final HashMap<String,ResourceLocation> textures=new HashMap<>();
    static ResourceLocation tex(String name){return textures.computeIfAbsent(name,k->new ResourceLocation("archive_essentials",k+".png"));}
    static void bind(String name){
        glEnable(GL_TEXTURE_2D);Minecraft.getMinecraft().getTextureManager().bindTexture(tex(name));
    }
    public static void quad(double x,double y,double w,double h,double a,double b,double c,double d){
        glBegin(GL_QUADS);
        glTexCoord2d(a,b);glVertex2d(x,y);glTexCoord2d(a,d);glVertex2d(x,y+h);
        glTexCoord2d(c,d);glVertex2d(x+w,y+h);glTexCoord2d(c,b);glVertex2d(x+w,y);
        glEnd();
    }
    static void sprite(String n,double x,double y,double w,double h,float alpha){
        bind(n);glColor4f(1,1,1,alpha);quad(x,y,w,h,0,0,1,1);
    }
    static final String[] cube={"panorama_0","panorama_1","panorama_2","panorama_3","panorama_4","panorama_5"};
    static final String[] cloud={"cloud0","cloud1","cloud2","cloud3"};
    static final int[] cloudX={384,627,791,940},cloudY={39,15,82,115},cw={103,147,127,81},ch={39,59,45,34};
    static final int[] lamps={78,552,159,468,203,330,288,400,349,448,1006,345,1114,359,959,416,1147,361,96,285,735,432};
    private long prev;
    private double time,mx,my;
    public static void release(Minecraft mc){
        // Static resources are re-created by TextureManager when the title is revisited.
        var manager=mc.getTextureManager();if(manager==null)return;
        for(ResourceLocation id:textures.values()){
            TextureObject t=manager.getTexture(id);
            if(t instanceof SimpleTexture && t!=TextureUtil.missingTexture){
                manager.mapTextureObjects.remove(id);
                glDeleteTextures(t.getGlTextureId());
            }
        }
        textures.clear();
    }
    private boolean animate;
    private int quality;
    private double scale,ox,oy;
    public double dt,clock;
    public void draw(int w,int h,int x,int y){
        long now=System.nanoTime();dt=prev==0||!Display.isVisible()?0:min(.05,(now-prev)*1e-9);prev=now;
        clock+=dt;quality=CLIENT.get(QUALITY);int mode=CLIENT.get(SCENE);animate=CLIENT.yes(MOTION)&&mode==0;
        if(CLIENT.yes(MOTION))time+=dt;
        double k=animate&&CLIENT.yes(PARALLAX)?.625:0;
        mx+=((x*2d/w-1)*k-mx)*(1-exp(-dt*5));my+=((y*2d/h-1)*k-my)*(1-exp(-dt*5));
        glDisable(GL_CULL_FACE);glDisable(GL_LIGHTING);glDisable(GL_DEPTH_TEST);glDepthMask(false);
        glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);glDisable(GL_ALPHA_TEST);
        if(mode==2){panorama(w,h);return;}
        scale=max(w/1200d,h/675d)*(animate?1.045:1);ox=(w-1200*scale)/2;oy=(h-675*scale)/2;
        glPushMatrix();
        glTranslated(ox,oy,0);glScaled(scale,scale,1);
        if(!animate)sprite("lake",0,0,1200,675,1);
        else {
            plate();
            for(int i=0;i<4;i++){
                double cx=(cloudX[i]+150+(CLIENT.yes(CLOUDS)?time*(1.2+i*.51):0))%1350-150;
                sprite(cloud[i],cx+mx*5,cloudY[i]+my*5,cw[i],ch[i],1);
            }
            glPushMatrix();glTranslated(mx*14,my*14,0);
            blades();wheel();flow();smoke();glPopMatrix();
            if(CLIENT.yes(LIGHTS))for(int i=0;i<lamps.length;i+=2){
                int u=lamps[i],v=lamps[i+1];double rad=(i>8?23:16);
                sprite("glow",u+mx*depth(u,v)-rad,v+my*depth(u,v)-rad,2*rad,2*rad,(float)(.35+.11*sin(time*3+i)+.06*sin(time*7+i*2)));
            }
            if(CLIENT.yes(FIREFLIES))sparks();
        }
        glPopMatrix();glColor4f(1,1,1,1);
    }
    private static double ramp(double x){return min(1,max(0,x));}
    private double depth(double x,double y){
        double edge=max(ramp((340-x)/160),ramp((x-840)/140));
        double z=2+5*ramp((y-155)/100)+3*ramp((y-255)/100);
        z+=(14-z)*edge*ramp(y/97);return z+(20-z)*ramp((y-477)/145);
    }
    private void plate(){
        bind("plate");glColor4f(1,1,1,1);
        int step=quality==0?50:quality==1?30:20;
        boolean waves=CLIENT.yes(WATER),shimmer=CLIENT.yes(REFLECTIONS),plants=CLIENT.yes(TREES);
        for(int y=0;y<675;y+=15){
            glBegin(GL_QUAD_STRIP);
            for(int x=0;x<=1200;x+=step)for(int n=0;n<=1;n++){
                int j=y+n*15;double z=depth(x,j),u=x,v=j;
                boolean lake=j>=465&&j<631&&x>365&&x<865&&j<585+max(0,75-abs(x-510)*.5);
                if(waves&&lake){u+=sin(j*.73+x*.05+time*1.7)*1.25;v+=.72*cos(j*.53+x*.08+time*2.4);}
                if(plants&&((j>=502&&j<564&&x<240)||(j>600&&j<658&&x>800)||(x>1050&&j<100)||(j>308&&j<436&&x<210))){
                    u+=1.4*sin(.055*x+time*1.9)*sin(PI*(j%60)/60);
                }
                glTexCoord2d(u/1200,v/675);glVertex2d(x+mx*z,j+my*z);
            }
            glEnd();
        }
        if(shimmer){
            glDisable(GL_TEXTURE_2D);glBegin(GL_QUADS);
            for(int i=0;i<14+quality*10;i++){
                double cy=458+(i*31%108),cx=(i%3==0?735:435)+12*sin(i*9.2+time*.7);
                double z=depth(cx,cy);glColor4d(1,.8,.25,.15+.13*sin(i*2+time*2.7));
                rect(cx+mx*z,cy+my*z,3+i%16,.65);
            }
            glEnd();
        }
    }
    static void rect(double x,double y,double w,double h){
        glVertex2d(x,y);glVertex2d(x+w,y);glVertex2d(x+w,y+h);glVertex2d(x,y+h);
    }
    private static void solid(int c,double x,double y,double w,double h){
        glColor3ub((byte)(c>>16),(byte)(c>>8),(byte)c);rect(x,y,w,h);
    }
    private void blades(){
        glDisable(GL_TEXTURE_2D);glPushMatrix();glTranslated(121.5,191.5,0);
        glScaled(.65,1,1);glRotated(34+(CLIENT.yes(WINDMILL)?time*10:0),0,0,1);
        for(int i=0;i<4;i++){
            glRotated(90,0,0,1);glBegin(GL_QUADS);
            solid(0x35190e,-4,-96,7,98);solid(0xb7692b,-2,-95,2,94);
            solid(0x693720,1,-93,24,70);solid(0xf5c3a1,2,-91,21,66);
            for(int n=0;n<=6;n++){
                solid(0x865437,-5,-93+n*11,32,1.6);
                solid(0xd29058,-4,-93+n*11,3,1.5);
            }
            solid(0xb37b5e,12,-95,1,73);solid(0x582912,24,-95,2,73);
            glEnd();
        }
        glBegin(GL_QUADS);solid(0x371a0b,-11,-8,22,16);solid(0x986132,-8,-6,16,12);solid(0x492815,-4,-3,8,6);glEnd();glPopMatrix();
    }
    private void wheel(){
        glDisable(GL_TEXTURE_2D);
        int count=quality==0?2:5;
        for(int layer=count;layer>=0;layer--){
            glPushMatrix();glTranslated(1077-21d*layer/count,430+layer*1d,0);
            glScaled(.79,1,1);glRotated(CLIENT.yes(WHEEL_MILL)?-time*15:0,0,0,1);
            for(int i=0;i<16;i++){
                glRotated(22.5,0,0,1);glBegin(GL_QUADS);
                if(i%2==0&&layer==0){solid(0x45220e,-5,-52,10,53);solid(0x945323,-4,-52,6,53);solid(0xc07b3b,-3,-50,1,46);}
                solid(layer==0?0x623115:0x391c0d,-12,-59,24,11);
                solid(layer==0?0xa85c2d:0x78411f,-11,-59,22,3);solid(0x3a2111,-10,-56,2,2);
                if(layer==0){
                    solid(0x794521,-9,-55,18,3);solid(0x4d2715,-8,-51,15,1);
                    solid(0xb47239,8,-56,2,2);
                }else{
                    solid(0x4c2a18,-11,-58,3,9);
                    solid(0xcd8042,-11,-59,3,2);
                }
                glEnd();
            }
            glPopMatrix();
        }
        glBegin(GL_QUADS);solid(0x4c2a12,1069,428,15,55);solid(0x9b5e28,1070,428,4,55);
        solid(0x663616,1067,420,22,19);solid(0xb37434,1069,422,17,14);solid(0x311b10,1075,426,6,6);glEnd();
    }
    private void flow(){
        if(!CLIENT.yes(FALLS))return;
        glDisable(GL_TEXTURE_2D);glBegin(GL_QUADS);
        for(int i=0;i<16+quality*10;i++){
            double t=(time*.78+i*.618)%1;
            glColor4d(.72,.89,1,.32*sin(t*PI));rect(983+19*pow(1-t,5)+i%21,382+t*94,1+i%2,5+i%8);
            glColor4d(.9,.98,1,.56*(1-t));rect(993+(i%13-6)*4*t,481-36*t*(1-t),2,1.5);
            if(i%2==0){glColor4d(.6,.8,1,.15*sin(t*PI));rect(758+i%7,270+t*55,1.5,5);}
        }
        glEnd();
    }
    private void smoke(){
        if(!CLIENT.yes(SMOKE))return;
        bind("spark");for(int i=0;i<7+quality*3;i++){
            double t=(time*.21+i*.38197)%1,r=7+22*t;
            glColor4d(.92,.87,.84,.75*(1-t));quad(1083+t*42-r/2,253-t*71-r/2,r,r,0,0,1,1);
        }
    }
    private void sparks(){
        bind("glow");
        for(int i=0;i<5+quality*6;i++){
            double x=367+(i*127)%430+8*cos(i+time*.7),y=380+i*59%234+9*sin(i*3+time*.56);
            glColor4d(1,1,.6,.6+.36*sin(i+time*1.7));quad(x-4,y-4,8,8,0,0,1,1);
            quad(x-1.5,y-1.5,3,3,0,0,1,1);
        }
    }
    private void panorama(int w,int h){
        glMatrixMode(GL_PROJECTION);glPushMatrix();glLoadIdentity();double aspect=(double)w/h;
        glFrustum(-.063*aspect,.063*aspect,-.063,.063,.1,6);
        glMatrixMode(GL_MODELVIEW);glPushMatrix();glLoadIdentity();
        glScaled(1,-1,-1);glRotated(time*2.6,0,1,0);
        glColor4f(1,1,1,1);
        for(int n=0;n<6;n++){
            glPushMatrix();if(n<4)glRotatef(n*90,0,1,0);else glRotatef(n==4?90:-90,1,0,0);
            glTranslatef(0,0,1);bind(cube[n]);quad(-1,-1,2,2,.002,.002,.998,.998);glPopMatrix();
        }
        glPopMatrix();glMatrixMode(GL_PROJECTION);glPopMatrix();glMatrixMode(GL_MODELVIEW);
    }
    public void panel(int x,int y,int w,int h){
        if(!CLIENT.yes(PANEL))return;
        if(CLIENT.yes(BLUR)&&CLIENT.get(SCENE)!=2){
            bind("blur");glColor4f(1,1,1,.82f);
            quad(x,y,w,h,(x-ox)/scale/1200,(y-oy)/scale/675,(x+w-ox)/scale/1200,(y+h-oy)/scale/675);
        }
        sprite("panel",x-10,y-12,w+20,h+24,.70f);
    }
}
