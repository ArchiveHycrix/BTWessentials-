package archive.essentials.ui;
import archive.essentials.Settings.Opt;
import static archive.essentials.Settings.Opt.*;
import static archive.essentials.Text.tr;
import net.minecraft.src.*;
final class ClarityOptions extends Page {
    private final int group;
    private final Opt[] fields;
    private final String[] names;
    ClarityOptions(GuiScreen parent,int group,String title){
        super(parent,title);this.group=group;
        fields=switch(group){
            case 11->new Opt[]{DELUXE,MODEL,TRACKING,IDLE,PANEL,BLUR,CAP};
            case 12->new Opt[]{SCENE,QUALITY,MOTION,PARALLAX,CLOUDS,WATER,REFLECTIONS,WINDMILL,WHEEL_MILL,FALLS,TREES,SMOKE,LIGHTS,FIREFLIES};
            case 13->new Opt[]{INFO,ICONS,SOURCE,PROGRESS,HEALTH,PROCESS,CROPS,MACHINES,ADVANCED,EXPAND,INFO_POS,INFO_SCALE,OPACITY};
            case 14->new Opt[]{CARRY,CHESTS,BENCHES,FURNACES,SPEED};
            default->new Opt[]{LOADING,BAR,ACTIVITY,COUNTS,PERCENT};
        };
        names=(switch(group){
            case 11->tr("Deluxe menu|Show player|Head tracking|Idle motion|Panel|Blur|FPS limit","Menu Deluxe|Nhân vật|Nhìn theo chuột|Cử động|Nền nút|Làm mờ|Giới hạn FPS");
            case 12->tr("Scene|Quality|Motion|Parallax|Clouds|Lake ripples|Reflections|Windmill|Waterwheel|Waterfall|Plants|Smoke|Lights|Fireflies","Cảnh|Chất lượng|Chuyển động|Thị sai|Mây|Sóng hồ|Phản chiếu|Cối xay gió|Bánh xe nước|Thác|Cây cỏ|Khói|Ánh sáng|Đom đóm");
            case 13->tr("Info HUD|Item icons|Source|Progress|Health|Cooking|Crops|Machines|Always expand|Sneak details|Offset|Scale|Opacity","Bảng thông tin|Biểu tượng|Nguồn|Tiến độ|Máu|Chế biến|Cây trồng|Máy móc|Luôn mở rộng|Cúi xem thêm|Độ lệch|Tỉ lệ|Độ đậm");
            case 14->tr("Pickup|Single chest|Workbench|Cold furnace|Speed","Nhấc khối|Rương đơn|Bàn chế tạo|Lò nguội|Tốc độ");
            default->tr("Startup window|Progress bar|Mod name|Stage counts|Stage percent","Cửa sổ tải|Thanh tiến độ|Tên mod|Số lượng|Phần trăm");
        }).split("[|]");
    }
    private String value(Opt k){
        int v=cfg.get(k);
        return switch(k){
            case SCENE->v==0?tr("Animated","Động"):v==1?tr("Static","Tĩnh"):"Panorama";
            case QUALITY->v==0?tr("Low","Thấp"):v==1?tr("Medium","Vừa"):tr("High","Cao");
            case CAP->String.valueOf(v);
            case INFO_POS->v==0?tr("Top","Trên"):"+"+14*v;
            case INFO_SCALE,SPEED,OPACITY->v+"%";
            default->v==1?tr("ON","Bật"):tr("OFF","Tắt");
        };
    }
    @Override public void initGui(){
        super.initGui();
        for(int i=0;i<fields.length;i++){
            String val=value(fields[i]);int n=fontRenderer.getStringWidth(val);
            button(i,cx-152+i%2*154,top+19+i/2*21,150,fit(names[i],134-n)+": "+val);
        }
        if(group==13||group==14)button(80,cx+2,top+(group==13?145:61),150,tr("Key bindings","Gán phím"));
        button(90,cx-152,top+194,150,"Reset to Defaults");button(91,cx+2,top+194,150,"Done");
    }
    @Override protected void actionPerformed(GuiButton b){
        if(b.id==91){done();return;}
        if(b.id==80){mc.displayGuiScreen(new ControlsScreen(this));return;}
        if(b.id==90){for(Opt k:fields)cfg.set(k,k.initial);}
        else{
            Opt k=fields[b.id];
            int step=switch(k){case CAP->15;case SPEED,INFO_SCALE,OPACITY->5;default->1;};
            int v=cfg.get(k)+(GuiScreen.isShiftKeyDown()?-step:step);
            cfg.set(k,v<k.min?k.max:v>k.max?k.min:v);
        }
        initGui();
    }
    private String help(Opt k){
        if(k==CAP)return tr("Applies to the main menu only.","Chỉ giới hạn FPS ở menu chính.");
        if(k==FURNACES)return tr("Requires an idle, closed, harvestable furnace.","Chỉ áp dụng nếu có thể thu lò nguội đã đóng.");
        if(k==QUALITY)return tr("Changes mesh density, water and particle counts.","Đổi độ chi tiết, hiệu ứng nước và số hạt.");
        if(k==EXPAND)return tr("Hold your Sneak key to reveal verified details.","Giữ phím cúi để hiện thông tin đã xác minh.");
        if(k==INFO)return tr("Toggle during play using the Info HUD binding.","Dùng phím bảng thông tin để bật hoặc tắt khi chơi.");
        if(k==ADVANCED)return tr("Show available detail without holding Sneak.","Hiện chi tiết kể cả khi không giữ phím cúi.");
        return switch(group){
            case 14->tr("Empty hand + Sneak + use. Keep a valid tool on the hotbar. Server rules apply.",
                         "Cúi và dùng tay trống. Để dụng cụ phù hợp trên thanh nhanh. Máy chủ quyết định.");
            case 15->tr("Next launch only. Counts require measurable events.","Áp dụng lần mở sau. Chỉ đếm bước đo được.");
            case 12->tr("Individual effects require Animated and Motion.","Hiệu ứng riêng cần bật cảnh động và chuyển động.");
            case 13->tr("Only available information is shown. Shift-click to decrease.","Chỉ hiện dữ liệu có sẵn. Shift + nhấp để giảm.");
            default->tr("Return to the title to see changes. Press L for languages.","Về menu chính để xem. Bấm L để chọn ngôn ngữ.");
        };
    }
    @Override public void drawScreen(int x,int y,float tick){
        drawDefaultBackground();title(top+4);
        Opt hover=null;
        for(Object o:buttonList){GuiButton b=(GuiButton)o;if(b.id<fields.length&&b.mousePressed(mc,x,y))hover=fields[b.id];}
        String hint=help(hover);
        int j=top+169;
        for(Object line:fontRenderer.listFormattedStringToWidth(hint,304)){
            drawCenteredString(fontRenderer,(String)line,cx,j,0xffd696);j+=10;if(j>=top+190)break;
        }
        super.drawScreen(x,y,tick);
    }
}
