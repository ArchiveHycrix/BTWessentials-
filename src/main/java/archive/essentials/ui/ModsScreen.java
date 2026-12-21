package archive.essentials.ui;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.src.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.lwjgl.input.*;
import org.lwjgl.opengl.GL11;
import archive.essentials.menu.Scene;
import static archive.essentials.Text.tr;
public final class ModsScreen extends Page {
    private GuiTextField search;
    private final ArrayList<ModContainer> all=new ArrayList<>(),shown=new ArrayList<>();
    private final ArrayList<String> lines=new ArrayList<>();
    private static final HashMap<String,ResourceLocation> icons=new HashMap<>();
    private int scroll,selected,detail,rows,edge;
    private String query="";
    private GuiButton settings;
    public ModsScreen(GuiScreen parent){
        super(parent,"Mods");
        var unique=new java.util.TreeMap<String,ModContainer>();
        for(var m:FabricLoader.getInstance().getAllMods())unique.putIfAbsent(m.getMetadata().getId(),m);
        all.addAll(unique.values());
    }
    @Override public void initGui(){
        super.initGui();Keyboard.enableRepeatEvents(true);
        edge=width*2/5;rows=(height-84)/22;
        search=new GuiTextField(fontRenderer,11,24,edge-19,17);search.setText(query);search.setFocused(true);
        settings=button(1,cx-151,height-27,149,tr("Configure","Cài đặt"));
        button(2,cx+2,height-27,149,tr("Back","Quay lại"));filter(false);
    }
    private void filter(boolean reset){
        shown.clear();query=search.getText();
        for(var c:all){var m=c.getMetadata();if((m.getName()+" "+m.getId()).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))shown.add(c);}
        if(reset)scroll=selected=0;select(selected);
    }
    private void line(String text){for(Object s:fontRenderer.listFormattedStringToWidth(text,width-edge-26))lines.add((String)s);}
    private void select(int i){
        detail=0;lines.clear();settings.enabled=false;if(shown.isEmpty())return;
        selected=Math.max(0,Math.min(i,shown.size()-1));var c=shown.get(selected);var m=c.getMetadata();
        settings.enabled=m.getId().equals("archive_essentials");
        line("§7ID  §f"+m.getId());line("§7"+tr("Version ","Phiên bản ")+"§f"+m.getVersion().getFriendlyString());
        line("§7"+tr("Authors  ","Tác giả  ")+"§f"+String.join(", ",m.getAuthors().stream().map(p->p.getName()).toList()));
        lines.add("");line(m.getDescription()==null?"":m.getDescription());
        if(!m.getDepends().isEmpty()){lines.add("");line("§6"+tr("Dependencies","Phụ thuộc"));for(var dep:m.getDepends())line(dep.getModId()+" "+dep.getVersionRequirements());}
        if(!icons.containsKey(m.getId())&&icons.size()<128){
            icons.put(m.getId(),null);
            try{
                var file=m.getIconPath(64).flatMap(c::findPath);
                if(file.isPresent()&&java.nio.file.Files.size(file.get())<2097152)try(var input=java.nio.file.Files.newInputStream(file.get())){
                    var img=ImageIO.read(input);
                    if(img!=null&&img.getWidth()<=1024&&img.getHeight()<=1024){
                        var icon=new ResourceLocation("archive_essentials","icons/"+m.getId());
                        if(mc.getTextureManager().loadTexture(icon,new DynamicTexture(img)))icons.put(m.getId(),icon);
                    }
                }
            }catch(Exception ignored){}
        }
    }
    @Override protected void mouseClicked(int x,int y,int b){
        search.mouseClicked(x,y,b);
        if(b==0&&x>=9&&x<edge&&y>=48&&y<48+rows*22&&scroll+(y-48)/22<shown.size())select(scroll+(y-48)/22);
        super.mouseClicked(x,y,b);
    }
    @Override protected void keyTyped(char c,int k){
        if(k==1){done();return;}
        if(k==200||k==208){
            select(selected+(k==200?-1:1));scroll=Math.max(0,Math.min(selected,Math.max(scroll,selected-rows+1)));
        }else if(search.textboxKeyTyped(c,k))filter(true);
    }
    @Override public void handleMouseInput(){
        super.handleMouseInput();int n=-Integer.signum(Mouse.getEventDWheel());if(n==0)return;
        if(Mouse.getEventX()*width/mc.displayWidth<edge)scroll=Math.max(0,Math.min(shown.size()-rows,scroll+n));
        else detail=Math.max(0,Math.min(lines.size()-(height-94)/11,detail+n));
    }
    @Override public void onGuiClosed(){Keyboard.enableRepeatEvents(false);super.onGuiClosed();}
    @Override protected void actionPerformed(GuiButton b){if(b.id==1)mc.displayGuiScreen(new EnhancementsScreen(this));else done();}
    @Override public void drawScreen(int x,int y,float tick){
        drawDefaultBackground();drawCenteredString(fontRenderer,"Mods ("+shown.size()+" / "+all.size()+")",cx,7,0xffffff);
        search.drawTextBox();if(query.isEmpty())drawString(fontRenderer,tr("Search...","Tìm kiếm..."),17,29,0x999999);
        for(int i=0;i<rows&&i+scroll<shown.size();i++){
            int top=48+i*22;var m=shown.get(i+scroll).getMetadata();
            drawRect(10,top,edge-6,top+21,i+scroll==selected?0xa5565c87:0x77000000);
            drawString(fontRenderer,fit(m.getName(),edge-25),14,top+2,0xffffff);
            drawString(fontRenderer,fit(m.getVersion().getFriendlyString(),edge-25),14,top+12,0xaaaaaa);
        }
        if(!shown.isEmpty()){
            var m=shown.get(selected).getMetadata();var icon=icons.get(m.getId());
            if(icon!=null){GL11.glColor4f(1,1,1,1);mc.getTextureManager().bindTexture(icon);Scene.quad(edge+6,23,28,28,0,0,1,1);}
            drawString(fontRenderer,fit(m.getName(),width-edge-56),edge+40,32,0xffde88);
            for(int i=0;i<(height-94)/11&&detail+i<lines.size();i++)drawString(fontRenderer,lines.get(detail+i),edge+7,57+i*11,0xffffff);
        }
        super.drawScreen(x,y,tick);
    }
}
