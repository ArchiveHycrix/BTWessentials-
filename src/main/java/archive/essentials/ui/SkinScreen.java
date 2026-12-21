package archive.essentials.ui;
import archive.essentials.Client;
import archive.essentials.skin.*;
import static archive.essentials.Settings.Opt.*;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.EventQueue;
import java.io.File;
import java.util.List;
import net.minecraft.src.*;
import org.lwjgl.input.Mouse;

public final class SkinScreen extends Page {
    private List<String> entries=List.of();
    private Skins.Choice selected;
    private ResourceLocation preview;
    private String current,message="";
    private int angle,offset,rows,left,right,mid,start,drag,initial;
    private boolean narrow,dragging;
    private GuiButton apply,model;
    private volatile boolean choosing;
    private volatile File result;
    private volatile String notice;
    public SkinScreen(GuiScreen parent){
        super(parent,"Skin Manager");
        angle=cfg.get(PREVIEW_ANGLE);current=cfg.skin;narrow=cfg.yes(SLIM);
    }
    @Override public void initGui(){
        super.initGui();
        left=cx-Math.min(cx-6,225);right=width-left;mid=cx-12;start=33;
        rows=(height-132)/13;
        int bw=(right-left-6)/3;bw-=bw%2;
        int y=height-86;
        model=button(0,left,y,bw,"");
        button(1,left+bw+3,y,bw,"Import Skin");
        button(2,left+2*bw+6,y,bw,"Open Skin Folder");
        apply=button(3,left,y+22,bw,"Apply Skin");
        button(4,left+bw+3,y+22,bw,"Reset to Default");
        button(5,left+2*bw+6,y+22,bw,"Refresh Skin List");
        button(6,cx-80,height-28,160,archive.essentials.Text.tr("Done","Xong"));
        for(Object obj:buttonList){GuiButton b=(GuiButton)obj;if(fontRenderer.getStringWidth(b.displayString)>b.width-5)
            b.displayString=switch(b.id){case 2->"Open Folder";case 4->"Reset Default";case 5->"Refresh List";default->b.displayString;};}
        refresh(current.isEmpty()?"btw/steve":current);
    }
    private void refresh(String id){
        try{
            entries=Skins.files().list();
            choose(entries.contains(id)?id:"btw/steve",false);
            offset=Math.max(0,Math.min(entries.indexOf(current)-rows/2,entries.size()-rows));
        }catch(Exception e){error(e);}
    }
    private void error(Exception ex){
        message="§c"+(archive.essentials.Text.vi()?"Không đọc được skin. Kiểm tra PNG 64×64 hoặc 64×32.":ex.getMessage()==null?"Unable to read skin":ex.getMessage());
        Client.LOG.warning("Skin Manager: "+ex);
    }
    private void choose(String id,boolean useFolder){
        current=id;
        if(useFolder&&!id.startsWith("btw/"))narrow=id.startsWith("slim/");
        selected=null;preview=null;message="";
        try{
            var item=Skins.read(current,narrow);
            preview=Skins.preview(mc,item);selected=item;narrow=item.slim();
        }catch(Exception ex){error(ex);}
        model.displayString=archive.essentials.Text.tr("Model: ","Dáng: ")+(narrow?"Slim":"Wide");
        model.enabled=selected!=null&&selected.height()==64;
        apply.enabled=selected!=null;
    }
    private void pick(){
        if(choosing)return;
        choosing=true;
        EventQueue.invokeLater(()->{
            try{
                FileDialog dialog=new FileDialog((java.awt.Frame)null,"Import PNG Skin",FileDialog.LOAD);
                try{
                    dialog.setFile("*.png");dialog.setAlwaysOnTop(true);dialog.setVisible(true);
                    if(dialog.getFile()!=null)result=new File(dialog.getDirectory(),dialog.getFile());
                }finally{dialog.dispose();}
            }catch(Exception|LinkageError ex){notice=archive.essentials.Text.tr("§cUse Open Skin Folder and Refresh.","§cMở thư mục skin rồi làm mới.");Client.LOG.warning("File dialog: "+ex);}
            finally{choosing=false;}
        });
    }
    @Override public void updateScreen(){
        if(notice!=null){message=notice;notice=null;}
        if(!choosing&&result!=null){
            File file=result;result=null;
            try{
                String id=Skins.files().importFile(file.toPath(),narrow);
                if(!entries.contains(id))narrow=id.startsWith("slim/");
                refresh(id);
                if(selected!=null)message=archive.essentials.Text.tr("§aImported. Press Apply Skin.","§aĐã nhập. Bấm Áp dụng.");
            }catch(Exception ex){error(ex);}
        }
    }
    @Override protected void actionPerformed(GuiButton b){
        if(choosing)return;
        try{
            switch(b.id){
                case 0 -> {narrow=!narrow;choose(current,false);}
                case 1 -> pick();
                case 2 -> {
                    var dir=Skins.files().folder(narrow).toFile();
                    EventQueue.invokeLater(()->{try{Desktop.getDesktop().open(dir);}
                        catch(Exception ex){notice="Folder: btw-essentials/skins/"+dir.getName();}});
                }
                case 3 -> {Skins.apply(mc,selected,true);message=archive.essentials.Text.tr("§aSkin applied locally.","§aĐã áp dụng skin trên máy.");}
                case 4 -> {Skins.clear();narrow=false;refresh("btw/steve");message=archive.essentials.Text.tr("§aUsing the original BTW skin.","§aĐã dùng skin gốc của BTW.");}
                case 5 -> refresh(current);
                case 6 -> done();
            }
        }catch(Exception ex){error(ex);}
    }
    @Override public void handleMouseInput(){
        super.handleMouseInput();
        int wheel=Mouse.getEventDWheel();
        if(wheel!=0)offset=Math.max(0,Math.min(entries.size()-rows,offset-Integer.signum(wheel)*3));
    }
    @Override protected void mouseClicked(int x,int y,int key){
        if(key==0 && y>=start && y<start+13*rows && x>=left && x<mid){
            int i=offset+(y-start)/13;
            if(i<entries.size())choose(entries.get(i),true);
            return;
        }
        dragging=key==0 && x>=mid && x<right && y>22 && y<height-90;
        if(dragging){drag=x;initial=angle;}
        super.mouseClicked(x,y,key);
    }
    @Override protected void mouseClickMove(int x,int y,int key,long t){
        if(dragging)angle=Math.floorMod(initial+2*(x-drag),360);
    }
    @Override public void onGuiClosed(){cfg.set(PREVIEW_ANGLE,angle);super.onGuiClosed();}
    @Override public void drawScreen(int x,int y,float t){
        drawDefaultBackground();title(6);
        drawString(fontRenderer,archive.essentials.Text.tr("Local & BTW skins","Skin trên máy và BTW"),left+3,20,0xaaaaaa);
        int end=height-93;
        drawRect(left,start-2,mid,end,0x88000000);
        for(int i=0;i<rows&&i+offset<entries.size();i++){
            String id=entries.get(offset+i);
            int ty=start+13*i;
            if(id.equals(current))drawRect(left+1,ty,mid-2,ty+12,0x995581ae);
            drawString(fontRenderer,fit(id,mid-left-12),left+4,ty+2,id.equals(cfg.skin)?0x80ff88:0xffffff);
        }
        if(entries.size()>rows){
            int bar=Math.max(4,rows*13*rows/entries.size());
            int y0=start+(rows*13-bar)*offset/(entries.size()-rows);
            drawRect(mid-3,y0,mid-1,y0+bar,0xffaaaaaa);
        }
        int center=(mid+right)/2;
        drawRect(mid+4,19,right,end,0x77000000);
        if(preview!=null && selected!=null){
            drawCenteredString(fontRenderer,fit(current, right-mid-12),center,22,0xffffff);
            float scale=Math.min((end-61)/33f,(right-mid-8)/21f);
            Layers.get(narrow).preview(mc,preview,center,36+(int)(8.5*scale),scale,angle);
            drawCenteredString(fontRenderer,"64x"+selected.height()+archive.essentials.Text.tr("  |  Drag to rotate","  |  Kéo để xoay"),center,end-12,0xcccccc);
        }
        drawCenteredString(fontRenderer,fit(choosing?archive.essentials.Text.tr("Selecting PNG...","Đang chọn PNG..."):message,width-10),cx,height-41,0xcccccc);
        super.drawScreen(x,y,t);
    }
}
