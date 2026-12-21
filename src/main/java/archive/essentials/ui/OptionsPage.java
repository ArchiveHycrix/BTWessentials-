package archive.essentials.ui;
import archive.essentials.*;
import archive.essentials.Settings.Opt;
import archive.essentials.Settings.Option;
import archive.essentials.overlay.DisplayInfo;
import archive.essentials.input.Keys;
import net.minecraft.src.*;
import static archive.essentials.Settings.Opt.*;

final class OptionsPage extends Page {
    private final int page;
    private final Object[] options;
    private final String[] names;
    private static final String[] POSITION_NAMES={"Top Left","Top Right","Bottom Left","Bottom Right"};
    OptionsPage(GuiScreen parent,int page,String title){
        super(parent,title);this.page=page;
        options=switch(page){
            case 0 -> new Object[]{Option.CHUNKS,ZOOM,STRENGTH,WHEEL,SMOOTH,SENSITIVITY};
            case 1 -> new Object[]{Option.FPS,Option.ENTITIES,Option.PARTICLES,Option.CHUNKS};
            case 2 -> new Object[]{Option.JUMP,SPRINT_TOGGLE,SNEAK_TOGGLE,STATUS};
            case 6 -> new Object[]{FPS,XYZ,SHADOW,BACKGROUND,SCALE,POSITION,PRECISION};
            default -> new Object[]{BETTER,Option.COORDS,DEBUG_BG,METRICS,MEMORY,RENDER,WORLD,VERSIONS};
        };
        names=switch(page){
            case 0 -> new String[]{"Chunk Rendering Fix","Zoom","Zoom Strength","Wheel Zoom","Smooth Camera","Zoom Sensitivity"};
            case 1 -> new String[]{"FPS Optimization","Optimize Entities","Optimize Particles","Chunk Rendering Fix"};
            case 2 -> new String[]{"Auto Jump","Sprint","Sneak","Movement Status"};
            case 6 -> new String[]{"Show FPS","Show XYZ","Text Shadow","Background","HUD Scale","Position","XYZ Precision"};
            default -> new String[]{"Better F3","Restore XYZ","Background","FPS / Frame Time","JVM Memory","Renderer","World Info","Versions"};
        };
    }
    private String value(Object item){
        if(item instanceof Option old)return cfg.on(old)?"ON":"OFF";
        Opt k=(Opt)item;int v=cfg.get(k);
        return switch(k){
            case SPRINT_TOGGLE,SNEAK_TOGGLE -> v==0?"Hold":"Toggle";
            case POSITION -> POSITION_NAMES[v];
            case SCALE,SENSITIVITY -> v+"%";
            case STRENGTH -> v+"x";
            case PRECISION -> ""+v;
            default -> v==0?"OFF":"ON";
        };
    }
    @Override public void initGui(){
        super.initGui();
        int y=top+41;
        if(page==0){buttonList.add(new BrightnessSlider(80,cx-100,y));y+=26;}
        for(int i=0;i<options.length;i++){
            Object item=options[i];
            GuiButton b=button(i,cx-152+i%2*154,y+i/2*24,150,fit(Text.local(names[i]),135-fontRenderer.getStringWidth(Text.local(value(item))))+": "+Text.local(value(item)));
            if(item==Option.ENTITIES||item==Option.PARTICLES)b.enabled=cfg.on(Option.FPS);
            if(page==0 && i>1)b.enabled=cfg.yes(ZOOM);
        }
        button(90,cx-152,top+180,150,"Reset to Defaults");
        button(91,cx+2,top+180,150,"Done");
    }
    @Override protected void actionPerformed(GuiButton b){
        if(b.id==91){done();return;}
        if(b.id==80)return;
        if(b.id==90){
            Settings defaults=new Settings();
            for(Object o:options)if(o instanceof Option old){
                if(cfg.on(old)!=defaults.on(old))cfg.toggle(old);
            }else{Opt k=(Opt)o;cfg.set(k,k.initial);}
            if(page==0)cfg.brightness(20);
        }else{
            Object o=options[b.id];
            if(o instanceof Option old)cfg.toggle(old);
            else{
                Opt k=(Opt)o;int step=k==SCALE?25:k==SENSITIVITY?5:1;
                int next=cfg.get(k)+(GuiScreen.isShiftKeyDown()?-step:step);
                cfg.set(k,next>k.max?k.min:next<k.min?k.max:next);
            }
        }
        Keys.reset();DisplayInfo.refresh();initGui();
    }
    @Override public void drawScreen(int x,int y,float t){
        drawDefaultBackground();title(top+13);
        String hint=switch(page){
            case 1 -> "FPS Optimization prioritizes visible chunks.";
            case 2 -> "Change keys in Controls.";
            case 7 -> "Use 1 and 2 to turn debug pages.";
            default -> "Shift + click to decrease a value.";
        };
        drawCenteredString(fontRenderer,Text.local(hint),cx,top+151,0xaaaaaa);
        super.drawScreen(x,y,t);
    }
}
