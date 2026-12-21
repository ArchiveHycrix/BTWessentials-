package archive.essentials.ui;
import net.minecraft.src.*;

public final class EnhancementsScreen extends Page {
    public EnhancementsScreen(GuiScreen parent){super(parent,"BTW Essentials");}
    private static final String[] LABELS={"Graphics","Performance","Gameplay","Audio","Skin Manager","Controls","HUD Settings","Debug Settings","BTW Notes","","","Main Menu","Animated Background","Information HUD","Carry On","Loading Screen"};
    @Override public void initGui(){
        super.initGui();
        for(int i=0;i<8;i++)button(i,cx-152+(i%2)*154,top+30+(i/2)*22,150,LABELS[i]);
        for(int i=0;i<6;i++){int id=i==0?8:i+10;button(id,cx-152+i%2*154,top+118+i/2*22,150,LABELS[id]);}
        button(10,cx-152,top+193,150,"Reset to Defaults");
        button(9,cx+2,top+193,150,archive.essentials.Text.tr("Done","Xong"));
    }
    @Override protected void actionPerformed(GuiButton b){
        if(b.id==10){
            cfg.reset();
            archive.essentials.skin.Skins.clear();
            archive.essentials.overlay.DisplayInfo.refresh();
            archive.essentials.input.Keys.reset();
            archive.essentials.audio.MobAudio.apply();
            b.displayString=archive.essentials.Text.tr("Defaults Restored","Đã đặt lại");
            return;
        }
        if(b.id==9){done();return;}
        if(b.id>=11){mc.displayGuiScreen(new ClarityOptions(this,b.id,LABELS[b.id]));return;}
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
        drawCenteredString(fontRenderer,"v1.2.0",cx,top+17,0xaaaaaa);
        super.drawScreen(x,y,tick);
    }
}
