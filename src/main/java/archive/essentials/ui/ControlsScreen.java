package archive.essentials.ui;
import archive.essentials.input.Keys;
import net.minecraft.src.*;
import static archive.essentials.input.Keys.*;
import static org.lwjgl.input.Keyboard.*;

final class ControlsScreen extends Page {
    private int waiting=-1;
    private final String[] conflicts=new String[BINDS.length];
    ControlsScreen(GuiScreen parent){super(parent,"Controls");}
    private int row(int i){return top+13+i*21;}
    @Override public void initGui(){
        super.initGui();
        for(int i=0;i<BINDS.length;i++){
            conflicts[i]=conflict(mc,i);
            int k=code(mc,BINDS[i]);
            String label=k==0?archive.essentials.Text.tr("Unbound","Chưa gán"):GameSettings.getKeyDisplayString(k);
            if(label==null)label="?";
            button(i,cx-34,row(i),116,i==waiting?archive.essentials.Text.tr("§e> Press a key <","§e> Nhấn phím <"):(conflicts[i].isEmpty()?"":"§c")+fit(label,108));
            button(i+10,cx+86,row(i),64,"Reset");
        }
        button(20,cx-152,top+194,150,"Reset All");
        button(21,cx+2,top+194,150,archive.essentials.Text.tr("Done","Xong"));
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
        if(b.id<BINDS.length){waiting=b.id;initGui();}
        else if(b.id<10+BINDS.length)change(b.id-10,BINDS[b.id-10].initial);
        else if(b.id==20){for(var k:BINDS)cfg.set(k,k.initial);waiting=-1;initGui();}
        else done();
    }
    @Override public void onGuiClosed(){super.onGuiClosed();Keys.diagnose(mc);KeyBinding.unPressAllKeys();}
    @Override public void drawScreen(int x,int y,float t){
        drawDefaultBackground();title(top);
        String hint=waiting>=0?archive.essentials.Text.tr("Del: unbind   Esc: cancel","Del: bỏ gán   Esc: hủy"):archive.essentials.Text.tr("Red keys share another control. Hover to inspect.","Phím đỏ bị trùng. Rê chuột để xem.");
        for(int i=0;i<BINDS.length;i++){
            drawString(fontRenderer,fit(archive.essentials.Text.local(LABELS[i]),108),cx-148,row(i)+6,i<3||i==5?0x96dcff:0xffdc92);
            if(waiting<0 && y>=row(i)&&y<row(i)+20&&!conflicts[i].isEmpty())hint=archive.essentials.Text.tr("Shared with ","Trùng với ")+conflicts[i];
        }
        drawCenteredString(fontRenderer,fit(hint,304),cx,top+182,0xcccccc);
        super.drawScreen(x,y,t);
    }
}
