package archive.essentials.overlay;
import archive.essentials.Client;
import static archive.essentials.Text.tr;
import archive.essentials.Settings;
import static archive.essentials.Settings.Opt.*;
import static archive.essentials.Settings.CLIENT;
import api.client.debug.*;
import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import java.util.*;

public final class DisplayInfo {
    private static long prev, sample, nextDebug;
    private static double ms,avg;
    private static int frames;
    private static String fpsText="",xyzText="",gpu;
    private static int fps=-1,precision=-1;
    private static long x,y,z;
    private static final String[] FORMAT={"","%.1f / %.1f / %.1f","%.2f / %.2f / %.2f","%.3f / %.3f / %.3f"};
    private static final List<String> left=new ArrayList<>(), right=new ArrayList<>();
    private static final int[] page={0,0};
    private static final boolean[] held={false,false};
    private static boolean broken;
    private static int oldWidth,lastW,lastH,guiScale;
    private static ScaledResolution cached;
    private static ScaledResolution resolution(Minecraft mc){
        if(cached==null || mc.displayWidth!=lastW || mc.displayHeight!=lastH || guiScale!=mc.gameSettings.guiScale){
            lastW=mc.displayWidth;lastH=mc.displayHeight;guiScale=mc.gameSettings.guiScale;
            cached=new ScaledResolution(mc.gameSettings,lastW,lastH);
        }
        return cached;
    }
    public static void frame(){
        long now=System.nanoTime();
        if(prev!=0) ms=(now-prev)*1e-6;
        prev=now;
        if(sample==0) sample=now;
        frames++;
        if(now-sample>=2000000000L){
            avg=frames*1e9/(now-sample);sample=now;frames=0;
        }
    }
    public static void refresh(){nextDebug=0;precision=-1;}
    public static String coords(EntityPlayer p,int digits) {
        double a=p.posX,b=p.boundingBox.minY,c=p.posZ;
        int scale=digits==0?1:digits==1?10:digits==2?100:1000;
        long i=digits==0?MathHelper.floor_double(a):Math.round(a*scale);
        long j=digits==0?MathHelper.floor_double(b):Math.round(b*scale);
        long k=digits==0?MathHelper.floor_double(c):Math.round(c*scale);
        if(i!=x||j!=y||k!=z||precision!=digits){
            x=i;y=j;z=k;precision=digits;
            xyzText="XYZ: "+(digits==0?i+" / "+j+" / "+k:String.format(java.util.Locale.ROOT,FORMAT[digits],a,b,c));
        }
        return xyzText;
    }
    public static boolean show(Minecraft mc){
        return mc.thePlayer!=null && mc.theWorld!=null && !mc.gameSettings.hideGUI && mc.currentScreen==null &&
            (mc.gameSettings.debugScreenState & 1)==0;
    }
    private static int actualWidth;
    public static int hudWidth(){return actualWidth;}
    public static void hud(Minecraft mc) {
        actualWidth=0;
        normalHud(mc);
        TargetHud.render(mc,resolution(mc));
    }
    private static void normalHud(Minecraft mc) {
        if(!show(mc))return;
        EntityPlayer p=mc.thePlayer;
        String status=CLIENT.yes(STATUS)?(p.isSneaking()?archive.essentials.Text.tr("Sneaking","Đang cúi"):p.isSprinting()?archive.essentials.Text.tr("Sprinting","Đang chạy"):null):null;
        boolean f=CLIENT.yes(FPS),c=CLIENT.yes(XYZ);
        int lines=(f?1:0)+(c?1:0)+(status!=null?1:0);
        if(lines==0)return;
        int value=((Client.Info)mc).essentials$fps();
        if(fps!=value){fps=value;fpsText="FPS: "+value;}
        FontRenderer font=mc.fontRenderer;
        String pos=c?coords(p,CLIENT.get(PRECISION)):null;
        ScaledResolution res=resolution(mc);
        int w=res.getScaledWidth(),h=res.getScaledHeight(),corner=CLIENT.get(POSITION);
        int len=Math.max(f?font.getStringWidth(fpsText):0,Math.max(c?font.getStringWidth(pos):0,status==null?0:font.getStringWidth(status)));
        actualWidth=len+6;float zoom=Math.min(CLIENT.get(SCALE)/100f,(w-10f)/Math.max(1,len));
        int margin=corner>=2 && len*zoom+9>w/2-98?Math.min(103,63+10*Math.max(0,(int)Math.ceil(p.getMaxHealth()/20f)-1)):0;
        if(corner==2)margin=Math.max(margin,52);
        int top=corner<2?4:Math.max(4,h-margin-4-(int)Math.ceil(zoom*lines*10));
        GL11.glPushMatrix();
        try{
            GL11.glTranslatef((corner&1)==0?4:w-4-len*zoom,top,0);
            GL11.glScalef(zoom,zoom,1);
            if(CLIENT.yes(BACKGROUND)) Gui.drawRect(-2,-2,len+2,lines*10,0x88000000);
            int row=0;
            if(f){font.drawString(fpsText,0,row,0xffffff,CLIENT.yes(SHADOW));row+=10;}
            if(c){font.drawString(pos,0,row,0xffffff,CLIENT.yes(SHADOW));row+=10;}
            if(status!=null)font.drawString(status,0,row,0xffffff,CLIENT.yes(SHADOW));
        } finally {GL11.glPopMatrix();}
    }
    private static void rebuild(Minecraft mc){
        left.clear();right.clear();
        var p=mc.thePlayer;
        boolean ext=mc.gameSettings.extendedDebugInfo;
        int a=MathHelper.floor_double(p.posX),b=MathHelper.floor_double(p.boundingBox.minY),c=MathHelper.floor_double(p.posZ);
        if(CLIENT.yes(VERSIONS)){
            left.add("§bMinecraft 1.6.4   §fBTW CE 3.1.1"); left.add("BTW Essentials 1.2.0");
        }
        if(CLIENT.yes(METRICS)){
            left.add(tr("§bPerformance","§bHiệu năng"));
            left.add("FPS: "+((Client.Info)mc).essentials$fps()+tr("  Avg: ","  TB: ")+(avg==0?"...":Math.round(avg))+"  "+(Math.round(ms*10)/10.0)+" ms");
        }
        if(CLIENT.on(Settings.Option.COORDS)){
            left.add(tr("§bPlayer","§bNgười chơi"));
            left.add(coords(p,2));
            left.add(tr("Block: ","Khối: ")+a+" / "+b+" / "+c);
            left.add(tr("Chunk: ","Vùng: ")+(a>>4)+" / "+(b>>4)+" / "+(c>>4));
            String dir=switch(MathHelper.floor_double(p.rotationYaw/90.0+0.5)&3){
                case 0 -> tr("South (+Z)","Nam (+Z)"); case 1 -> tr("West (-X)","Tây (-X)"); case 2 -> tr("North (-Z)","Bắc (-Z)"); default -> tr("East (+X)","Đông (+X)");};
            left.add(tr("Facing: ","Hướng: ")+dir+"  "+Math.round(p.rotationYaw%360)+" / "+Math.round(p.rotationPitch));
        }
        if(CLIENT.yes(WORLD)){
            left.add(tr("§bWorld","§bThế giới"));
            var biome=mc.theWorld.getBiomeGenForCoords(a,c);
            left.add(tr("Biome: ","Quần xã: ")+(biome!=null?biome.biomeName:"?"));
            String name=switch(p.dimension){case 0->"Overworld";case -1->"Nether";case 1->"The End";default->mc.getWorldProviderName();};
            left.add(tr("Dimension: ","Chiều: ")+name+" ("+p.dimension+")");
            left.add(tr("Light: ","Ánh sáng: ")+mc.theWorld.getBlockLightValue(a,b,c)+" ("+mc.theWorld.getBlockNaturalLightValue(a,b,c)+tr(" sky, "," trời, ")+mc.theWorld.getBlockLightValueNoSky(a,b,c)+tr(" block)"," khối)"));
        }
        if(CLIENT.yes(MEMORY)){
            Runtime vm=Runtime.getRuntime();long used=(vm.totalMemory()-vm.freeMemory())>>20;
            right.add("§bJVM  "+System.getProperty("java.version"));
            right.add(tr("Used: ","Đã dùng: ")+used+" / "+(vm.maxMemory()>>20)+" MiB");
            right.add(tr("Allocated: ","Đã cấp: ")+(vm.totalMemory()>>20)+" MiB");
        }
        if(CLIENT.yes(RENDER)){
            if(gpu==null)gpu=GL11.glGetString(GL11.GL_RENDERER);
            right.add(tr("§bRenderer","§bKết xuất"));if(gpu!=null)right.add(gpu);
            right.add(mc.debugInfoRenders());right.add(mc.getEntityDebug());right.add(mc.debugInfoEntities());
        }
        // Keep CE's extra sections, time, mob caps, help, targets and other addons.
        for(var side:DebugRegistryUtils.Side.values()){
            var dest=side==DebugRegistryUtils.Side.LEFT?left:right;
            for(DebugInfoSection section:DebugRegistryUtils.getSortedSections(side)){
                var id=section.getID();
                if(id.equals(DebugRegistry.specsSectionID)||id.equals(new ResourceLocation("archive_essentials","position")))continue;
                for(String line:section.getLines(mc,ext)){
                    if(id.equals(DebugRegistry.mcSectionID) && (line.contains("Minecraft 1.6.4") || line.equals(mc.getWorldProviderName()) ||
                        line.startsWith("Chunks:") || line.startsWith("Entities:") || line.startsWith("Particles:"))) continue;
                    if(id.equals(DebugRegistry.extendedGeneralSectionID) && (line.startsWith("XYZ:")||line.startsWith("Biome:")||line.startsWith("Chunk:")||line.startsWith("Light:")||line.startsWith("Facing:")))continue;
                    dest.add(line);
                }
            }
        }
    }
    private static void wrap(FontRenderer f,List<String> lines,int width){
        List<String> temp=new ArrayList<>();
        for(String s:lines){
            while(f.getStringWidth(s)>width){
                String part=f.trimStringToWidth(s,width);
                if(part.isEmpty())break;
                int split=part.lastIndexOf(' ');
                if(split>part.length()*2/3)part=part.substring(0,split);
                temp.add(part);s=s.substring(part.length()).stripLeading();
            }
            if(!s.isEmpty())temp.add(s);
        }
        lines.clear();lines.addAll(temp);
    }
    private static void column(FontRenderer f,List<String> list,int side,int w,int h){
        int count=Math.max(1,(h-19)/10),pages=Math.max(1,(list.size()+count-1)/count);
        boolean key=Minecraft.getMinecraft().currentScreen==null && Keyboard.isKeyDown(2+side);
        if(key&&!held[side])page[side]+=GuiScreen.isShiftKeyDown()?-1:1;
        held[side]=key;
        int first=(page[side]=Math.floorMod(page[side],pages))*count;
        for(int i=0;i<count && first+i<list.size();i++)line(f,list.get(first+i),side,w,4+i*10);
        if(pages>1)line(f,"["+(side+1)+"] "+(page[side]+1)+"/"+pages,side,w,h-12);
    }
    private static void line(FontRenderer f,String s,int side,int w,int y){
        int length=f.getStringWidth(s),x=side==0?4:w-length-4;
        if(CLIENT.yes(DEBUG_BG))Gui.drawRect(x-2,y-1,x+length+2,y+9,0x98000000);
        f.drawStringWithShadow(s,x,y,0xffffff);
    }
    public static boolean debug(Minecraft mc){
        if(broken || mc.thePlayer==null || !CLIENT.yes(BETTER) || CLIENT.get(F3_KEY)==0 || (mc.gameSettings.debugScreenState&1)==0)return false;
        try{
            ScaledResolution r=resolution(mc);
            int w=r.getScaledWidth(),h=r.getScaledHeight();
            long now=System.nanoTime();
            if(now>=nextDebug||oldWidth!=w){
                rebuild(mc);wrap(mc.fontRenderer,left,w/2-10);wrap(mc.fontRenderer,right,w/2-10);
                oldWidth=w;nextDebug=now+150000000;
            }
            column(mc.fontRenderer,left,0,w,h);column(mc.fontRenderer,right,1,w,h);return true;
        }catch(RuntimeException ex){broken=true;Client.LOG.warning("Using CE debug overlay: "+ex);return false;}
    }
}
