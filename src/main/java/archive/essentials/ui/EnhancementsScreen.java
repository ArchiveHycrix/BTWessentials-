package archive.essentials.ui;
import net.minecraft.src.*;

public final class EnhancementsScreen extends Page {
    public EnhancementsScreen(GuiScreen parent){super(parent,"BTW Essentials");}
    private static final String[] LABELS={"Graphics","Performance","Gameplay","Audio","Skin Manager","Controls","HUD Settings","Debug Settings"};
    @Override public void initGui(){
        super.initGui();
        for(int i=0;i<8;i++)button(i,cx-152+(i%2)*154,top+37+(i/2)*24,150,LABELS[i]);
        button(8,cx-100,top+137,200,"BTW Notes");
        button(10,cx-152,top+176,150,"Reset to Defaults");
        button(9,cx+2,top+176,150,"Done");
    }
    @Override protected void actionPerformed(GuiButton b){
        if(b.id==10){
            cfg.reset();
            archive.essentials.skin.Skins.clear();
            archive.essentials.overlay.DisplayInfo.refresh();
            archive.essentials.input.Keys.reset();
            archive.essentials.audio.MobAudio.apply();
            b.displayString="Defaults Restored";
            return;
        }
        if(b.id==9){done();return;}
        mc.displayGuiScreen(switch(b.id){
            case 3 -> new AudioScreen(this);
            case 4 -> new SkinScreen(this);
            case 5 -> new ControlsScreen(this);
            case 8 -> new NotesScreen(this);
            default -> new OptionsPage(this,b.id,LABELS[b.id]);
        });
    }
    @Override public void drawScreen(int x,int y,float tick){
        drawDefaultBackground();title(top+3);
        drawCenteredString(fontRenderer,"v1.1.0",cx,top+17,0xaaaaaa);
        super.drawScreen(x,y,tick);
    }
}
