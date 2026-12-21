package archive.essentials.ui;

import archive.essentials.*;
import archive.essentials.notes.*;
import archive.essentials.notes.Notebook.Note;
import static archive.essentials.Settings.Opt.WORLD_NOTES;
import static org.lwjgl.input.Keyboard.*;
import org.lwjgl.input.Mouse;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.src.*;

public final class NotesScreen extends Page {
    private Notebook book;
    private final Editor editor=new Editor();
    private List<Note> notes=new ArrayList<>();
    private int index=-1,first,rows,listRows,l,r,split,area,saveTicks;
    private boolean dirty,confirm,dragging,world,ready,ctrlEvent,shiftEvent;
    private String worldId,status="";
    private GuiTextField titleField;
    public NotesScreen(GuiScreen parent){super(parent,"BTW Notes");}
    private String worldKey(){
        if(mc.theWorld==null)return null;
        var server=mc.getIntegratedServer();
        if(server!=null && server.getFolderName()!=null)return "local:"+server.getFolderName();
        var data=((Client.Info)mc).essentials$server();
        return data!=null && data.serverIP!=null?"server:"+data.serverIP:null;
    }
    @Override public void initGui(){
        super.initGui();enableRepeatEvents(true);
        int span=Math.min(340,cx-5);
        l=cx-span;r=cx+span;split=l+Math.max(88,span*2/7);area=57;
        rows=(height-area-54)/11;listRows=(height-111)/13;
        String prev=titleField==null?"":titleField.getText();
        titleField=new GuiTextField(fontRenderer,split+5,27,r-split-6,19);
        titleField.setMaxStringLength(80);titleField.setText(prev);
        editor.layout(r-split-17,rows,c->fontRenderer.getCharWidth((char)c));
        if(!ready){
            worldId=worldKey();world=worldId!=null && cfg.yes(WORLD_NOTES);ready=true;load();
        }
        buttons();
    }
    private void buttons(){
        buttonList.clear();
        if(confirm){
            button(10,cx-102,height/2+4,100,"Delete");
            button(11,cx+2,height/2+4,100,"Cancel");return;
        }
        button(0,l,26,split-l,world?"World":"Global").enabled=worldId!=null;
        button(1,l,height-50,split-l,"New Note").enabled=book!=null;
        int w=((split-l-2)/2)&~1;button(2,l,height-27,w,"Rename").enabled=index>=0;
        button(3,l+w+2,height-27,w,"Delete").enabled=index>=0;
        int a=split+5,room=r-a;
        button(4,a,height-27,room/4,"Save").enabled=index>=0;
        button(5,a+room/4+2,height-27,room*2/5,"Insert XYZ").enabled=index>=0 && mc.thePlayer!=null;
        button(6,a+room*2/3,height-27,room/3,archive.essentials.Text.tr("Done","Xong"));
    }
    private void error(Exception e){status=archive.essentials.Text.tr("§cNote I/O failed. Check folder.","§cLỗi ghi chú. Kiểm tra thư mục.");Client.LOG.warning("Local notes: "+e);}
    private void load(){
        book=null;notes=new ArrayList<>();first=0;index=-1;
        try{
            book=new Notebook(Client.home.resolve("notes"),world?worldId:null);
            notes=book.list();select(notes.isEmpty()?-1:0);
            if(book.recovered+book.unreadable>0)status=archive.essentials.Text.tr("Recovered ","Khôi phục ")+book.recovered+archive.essentials.Text.tr("  Skipped ","  Bỏ qua ")+book.unreadable;
        }catch(Exception ex){book=null;select(-1);error(ex);}
    }
    private void select(int i){
        index=i;status="";dirty=false;
        titleField.setText(i<0?"":notes.get(i).title());titleField.setFocused(false);
        editor.set(i<0?"":notes.get(i).body());
        if(i>=0)first=Math.max(0,Math.min(i,Math.max(first,i-listRows+1)));
        scrollList(0);buttons();
    }
    private void changed(){dirty=true;saveTicks=24;status=archive.essentials.Text.tr("Editing","Đang sửa");}
    private boolean save(){
        if(index<0 || !dirty)return true;
        String title=titleField.getText().strip();
        if(title.isBlank())title=archive.essentials.Text.tr("Untitled","Chưa đặt tên");
        Note n=new Note(notes.get(index).id(),title,editor.text);
        try{
            book.save(n);notes.set(index,n);dirty=false;status=archive.essentials.Text.tr("§aSaved","§aĐã lưu");return true;
        }catch(Exception e){error(e);saveTicks=-1;return false;}
    }
    private void rename(){titleField.setFocused(true);titleField.setCursorPositionEnd();titleField.setSelectionPos(0);}
    @Override protected void actionPerformed(GuiButton b){
        if(b.id==11){confirm=false;buttons();return;}
        if(b.id==2){rename();return;}
        if(b.id==5 && mc.thePlayer!=null){
            var p=mc.thePlayer;
            String prefix=editor.first()>0 && editor.text.charAt(editor.first()-1)!='\n'?"\n":"";
            editor.replace(prefix+"X: "+MathHelper.floor_double(p.posX)+"\nY: "+MathHelper.floor_double(p.boundingBox.minY)+"\nZ: "+MathHelper.floor_double(p.posZ)+"\n");
            titleField.setFocused(false);changed();return;
        }
        if(!save())return;
        switch(b.id){
            case 0 -> {world=!world;cfg.set(WORLD_NOTES,world?1:0);load();}
            case 1 -> {notes.add(new Note(UUID.randomUUID(),archive.essentials.Text.tr("Note ","Ghi chú ")+(notes.size()+1),""));select(notes.size()-1);changed();rename();}
            case 3 -> {confirm=true;titleField.setFocused(false);buttons();}
            case 4 -> status=dirty?status:archive.essentials.Text.tr("§aSaved","§aĐã lưu");
            case 6 -> done();
            case 10 -> {
                try{book.delete(notes.get(index).id());notes.remove(index);confirm=false;select(Math.min(index,notes.size()-1));}
                catch(Exception ex){confirm=false;buttons();error(ex);}
            }
        }
    }
    @Override public void updateScreen(){
        if(!org.lwjgl.opengl.Display.isActive()){ctrlEvent=false;shiftEvent=false;}
        titleField.updateCursorCounter();
        if(dirty && saveTicks>0 && --saveTicks==0)save();
    }
    @Override public void onGuiClosed(){save();enableRepeatEvents(false);KeyBinding.unPressAllKeys();super.onGuiClosed();}
    @Override protected void done(){if(save())super.done();}
    // Consume text here to keep the legacy EMI shortcut handler out of note editing.
    @Override public void handleKeyboardInput(){
        int k=getEventKey();char c=getEventCharacter();
        // LWJGL may report the final keyboard state for all events in a single frame.
        if(k==KEY_LCONTROL||k==KEY_RCONTROL)ctrlEvent=getEventKeyState();
        if(k==KEY_LSHIFT||k==KEY_RSHIFT)shiftEvent=getEventKeyState();
        if(getEventKeyState()||k==0 && c>=32 && !java.lang.Character.isISOControl(c))keyTyped(c,k);
    }
    @Override protected void keyTyped(char c,int key){
        if(key==KEY_ESCAPE){if(confirm){confirm=false;buttons();}else done();return;}
        if(confirm || index<0)return;
        boolean shift=shiftEvent||isShiftKeyDown(),ctrl=ctrlEvent||isCtrlKeyDown()||c==1||c==3||c==22||c==24;
        if(ctrl && key==0)key=switch(c){case 1->KEY_A;case 3->KEY_C;case 22->KEY_V;case 24->KEY_X;default->0;};
        if(ctrl && key==KEY_S){save();return;}
        if(key==KEY_TAB || titleField.isFocused()&&(key==KEY_RETURN||key==KEY_NUMPADENTER)){
            titleField.setFocused(!titleField.isFocused());return;
        }
        if(titleField.isFocused()){
            String before=titleField.getText();
            if(ctrl)c=switch(key){case KEY_A->1;case KEY_C->3;case KEY_V->22;case KEY_X->24;default->c;};
            titleField.textboxKeyTyped(c,key);
            if(!before.equals(titleField.getText()))changed();return;
        }
        if(ctrl)switch(key){
            case KEY_A -> {editor.anchor=0;editor.move(editor.text.length(),true);return;}
            case KEY_C,KEY_X -> {
                if(editor.first()!=editor.last()){
                    setClipboardString(editor.selected());
                    if(key==KEY_X){editor.replace("");changed();}
                }return;
            }
            case KEY_V -> {String clip=getClipboardString();if(!clip.isEmpty()){editor.replace(clip);changed();}return;}
        }
        switch(key){
            case KEY_LEFT,KEY_RIGHT -> {
                boolean back=key==KEY_LEFT;
                int to=!shift && editor.first()!=editor.last()?(back?editor.first():editor.last()):editor.step(back?-1:1,ctrl);
                editor.move(to,shift);return;
            }
            case KEY_UP,KEY_DOWN,KEY_PRIOR,KEY_NEXT -> {
                editor.vertical(key==KEY_UP?-1:key==KEY_DOWN?1:key==KEY_PRIOR?-rows:rows,shift);return;
            }
            case KEY_HOME,KEY_END -> {
                var row=editor.lines.get(editor.line());
                editor.move(key==KEY_HOME?(ctrl?0:row.start()):(ctrl?editor.text.length():row.end()),shift);return;
            }
            case KEY_RETURN,KEY_NUMPADENTER -> editor.replace("\n");
            case KEY_BACK,KEY_DELETE -> {
                if(editor.first()==editor.last())editor.anchor=editor.step(key==KEY_BACK?-1:1,ctrl);
                editor.replace("");
            }
            default -> {if(c<32||c==127||c=='§'||ctrl)return;editor.replace(String.valueOf(c));}
        }
        changed();
    }
    private void scrollList(int n){first=Math.max(0,Math.min(notes.size()-listRows,first+n));}
    @Override public void handleMouseInput(){
        super.handleMouseInput();
        int d=-Integer.signum(Mouse.getEventDWheel())*3;
        if(d!=0&&!confirm){
            if(Mouse.getEventX()*width/mc.displayWidth<split)scrollList(d);else editor.scrollBy(d);
        }
    }
    @Override protected void mouseClicked(int x,int y,int k){
        dragging=false;
        if(!confirm && k==0){
            if(x>=l && x<split && y>=52 && y<52+listRows*13){
                int i=first+(y-52)/13;if(i<notes.size() && save())select(i);return;
            }
            if(index>=0){
                titleField.mouseClicked(x,y,k);
                if(x>=split+5&&x<r&&y>=area-4&&y<area+rows*11){
                    dragging=true;editor.move(editor.find(editor.scroll+Math.max(0,y-area)/11,x-split-10),isShiftKeyDown());return;
                }
            }
        }
        super.mouseClicked(x,y,k);
    }
    @Override protected void mouseClickMove(int x,int y,int k,long t){
        if(dragging)editor.move(editor.find(editor.scroll+Math.floorDiv(y-area,11),x-split-10),true);
    }
    @Override public void drawScreen(int x,int y,float t){
        drawDefaultBackground();title(9);
        drawRect(l,50,split,height-53,0x95000000);drawRect(split+5,50,r,height-53,0xbb000000);
        for(int i=0;i<listRows && first+i<notes.size();i++){
            int py=52+i*13;
            if(index==first+i)drawRect(l+1,py,split-1,py+12,0x995581ae);
            drawString(fontRenderer,fit(notes.get(first+i).title(),split-l-7),l+4,py+2,0xffffff);
        }
        if(index>=0){
            titleField.drawTextBox();
            int left=split+10;
            for(int i=0;i<rows && editor.scroll+i<editor.lines.size();i++){
                var row=editor.lines.get(i+editor.scroll);int py=area+11*i;
                if(editor.last()>row.start()&&editor.first()<row.end()){
                    int a=editor.offset(row,editor.first()),b=editor.offset(row,editor.last());
                    drawRect(left+a,py-1,left+b,py+9,0xff375e92);
                }
                fontRenderer.drawString(row.value(),left,py,0xeeeeee);
                if(!titleField.isFocused() && editor.line()==i+editor.scroll && (System.currentTimeMillis()/500)%2==0){
                    int pos=left+editor.offset(row,editor.cursor);drawRect(pos,py-1,pos+1,py+9,0xffffffff);
                }
            }
            if(editor.lines.size()>rows){
                int h=rows*11,bar=Math.max(3,h*rows/editor.lines.size());
                int py=area+(h-bar)*editor.scroll/(editor.lines.size()-rows);
                drawRect(r-3,py,r-1,py+bar,0xff999999);
            }
        }else drawString(fontRenderer,archive.essentials.Text.tr("Select New Note to begin.","Chọn Tạo ghi chú để bắt đầu."),split+12,area,0xcccccc);
        String info=status.isEmpty()?archive.essentials.Text.tr("Ctrl+S   Save    |    Tab   Switch field","Ctrl+S   Lưu    |    Tab   Đổi ô"):status;
        drawString(fontRenderer,fit(info,r-split-9),split+6,height-44,0xbbbbbb);
        if(confirm){
            drawRect(0,0,width,height,0x99000000);
            drawRect(cx-126,height/2-37,cx+126,height/2+33,0xff262626);
            drawCenteredString(fontRenderer,archive.essentials.Text.tr("Delete this note?","Xóa ghi chú này?"),cx,height/2-28,0xffaaaa);
            drawCenteredString(fontRenderer,fit(notes.get(index).title(),230),cx,height/2-14,0xffffff);
        }
        super.drawScreen(x,y,t);
    }
}
