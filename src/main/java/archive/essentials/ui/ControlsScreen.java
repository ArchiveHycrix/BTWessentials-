package archive.essentials.ui;
import archive.essentials.input.Keys;
import net.minecraft.src.*;
import static archive.essentials.input.Keys.*;
import static org.lwjgl.input.Keyboard.*;

final class ControlsScreen extends Page {
    private int waiting=-1;
    private final String[] conflicts=new String[5];
    ControlsScreen(GuiScreen parent){super(parent,"Controls");}
    private int row(int i){return top+37+i*22+(i>=3?16:0);}
    @Override public void initGui(){
        super.initGui();
        for(int i=0;i<BINDS.length;i++){
            conflicts[i]=conflict(mc,i);
            int k=code(mc,BINDS[i]);
            String label=k==0?"Unbound":GameSettings.getKeyDisplayString(k);
            if(label==null)label="?";
            button(i,cx-34,row(i),116,i==waiting?"§e> Press a key <":(conflicts[i].isEmpty()?"":"§c")+fit(label,108));
            button(i+10,cx+86,row(i),64,"Reset");
        }
        button(20,cx-152,top+189,150,"Reset All");
        button(21,cx+2,top+189,150,"Done");
    }
    private void change(int i,int key){
        cfg.set(BINDS[i],key);waiting=-1;Keys.reset();initGui();
    }
    @Override protected void keyTyped(char c,int key){
        if(waiting<0){super.keyTyped(c,key);return;}
        if(key==KEY_ESCAPE){waiting=-1;initGui();}
        else if(key!=0)change(waiting,key==KEY_DELETE||key==KEY_BACK?0:key);
    }
    @Override public void handleKeyboardInput(){
        if(waiting>=0){if(getEventKeyState())keyTyped(getEventCharacter(),getEventKey());}
        else super.handleKeyboardInput();
    }
    @Override protected void actionPerformed(GuiButton b){
        if(b.id<5){waiting=b.id;initGui();}
        else if(b.id<15)change(b.id-10,BINDS[b.id-10].initial);
        else if(b.id==20){for(var k:BINDS)cfg.set(k,k.initial);waiting=-1;initGui();}
        else done();
    }
    @Override public void onGuiClosed(){super.onGuiClosed();Keys.diagnose(mc);KeyBinding.unPressAllKeys();}
    @Override public void drawScreen(int x,int y,float t){
        drawDefaultBackground();title(top+1);
        drawString(fontRenderer,"Interface & Camera",cx-149,top+23,0x77ddff);
        drawString(fontRenderer,"Movement",cx-149,top+105,0x77ddff);
        String hint=waiting>=0?"Del: unbind   Esc: cancel":"Red keys share another control. Hover to inspect.";
        for(int i=0;i<5;i++){
            drawString(fontRenderer,LABELS[i],cx-148,row(i)+6,0xffffff);
            if(waiting<0 && y>=row(i)&&y<row(i)+20&&!conflicts[i].isEmpty())hint="Shared with "+conflicts[i];
        }
        drawCenteredString(fontRenderer,fit(hint,304),cx,top+170,0xcccccc);
        super.drawScreen(x,y,t);
    }
}
