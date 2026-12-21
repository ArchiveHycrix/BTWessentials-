package archive.essentials.overlay;
import net.minecraft.src.*;
import archive.essentials.Client;
import archive.essentials.carry.Link;
import archive.essentials.input.Keys;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;
import static archive.essentials.Text.tr;
import static org.lwjgl.opengl.GL11.*;
public final class TargetHud extends Gui {
    private static final TargetHud UI=new TargetHud();
    private RenderItem renderer;
    private World world;private Entity entity;
    private int x,y,z,id,meta;
    private boolean expanded,logged;
    private long refresh;
    private Providers data;
    public static void render(Minecraft m,ScaledResolution size){
        try{UI.draw(m,size.getScaledWidth(),size.getScaledHeight());}
        catch(RuntimeException|LinkageError e){
            UI.data=null;if(!UI.logged){UI.logged=true;Client.LOG.warning("Target skipped: "+e);}
        }
    }
    private void reset(){data=null;world=null;entity=null;Link.clear();}
    private void draw(Minecraft m,int width,int height){
        if(!DisplayInfo.show(m)){if(world!=null)reset();return;}
        int msg=Link.message(m);
        if(msg>=2)drawCenteredString(m.fontRenderer,switch(msg){
            case 3->tr("Carry locked - check journal","Đã khóa vận chuyển - kiểm tra nhật ký");
            case 4->tr("Return to the original dimension","Hãy về chiều không gian cũ");
            default->tr("Cannot move this block here","Không thể di chuyển khối tại đây");
        },width/2,height/2+22,0xff9566);
        MovingObjectPosition hit=m.objectMouseOver;
        if(!CLIENT.yes(INFO)||hit==null){if(world!=null)reset();return;}
        Entity e=hit.entityHit;World w=m.theWorld;
        int block=e==null?w.getBlockId(hit.blockX,hit.blockY,hit.blockZ):0;
        if(e==null&&(block==0||Block.blocksList[block]==null)){if(world!=null)reset();return;}
        int md=e==null?w.getBlockMetadata(hit.blockX,hit.blockY,hit.blockZ):0;
        boolean more=CLIENT.yes(ADVANCED)||CLIENT.yes(EXPAND)&&Keys.down(m,SNEAK_KEY);
        boolean change=world!=w||entity!=e||id!=block||x!=hit.blockX||y!=hit.blockY||z!=hit.blockZ||meta!=md;
        long now=System.nanoTime();
        if(change||expanded!=more||now>=refresh){
            if(change){Link.clear();data=null;}
            world=w;entity=e;id=block;x=hit.blockX;y=hit.blockY;z=hit.blockZ;meta=md;expanded=more;
            refresh=now+120000000L;
            Providers next=new Providers();
            if(e!=null)next.entity(e,more);
            else{
                TileEntity t=w.getBlockTileEntity(x,y,z);
                boolean inspect=t instanceof btw.block.tileentity.CampfireTileEntity||t instanceof btw.block.tileentity.UnfiredBrickTileEntity||
                    t instanceof TileEntityFurnace||t instanceof btw.block.tileentity.CookingVesselTileEntity||
                    t instanceof btw.block.tileentity.MillstoneTileEntity||more&&t instanceof IInventory;
                next.block(w,x,y,z,id,md,more,inspect?Link.inspect(m,hit,id):null);
            }
            data=next;
        }
        if(data==null)return;
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try{
            glDisable(GL_LIGHTING);glDisable(GL_DEPTH_TEST);glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            panel(m,width,height,data);
        }finally{glPopMatrix();glPopAttrib();}
    }
    private String fit(FontRenderer f,String text,int width){
        return f.getStringWidth(text)>width?f.trimStringToWidth(text,Math.max(1,width-10))+"...":text;
    }
    private void item(Minecraft m,ItemStack s,int x,int y,float scale){
        if(renderer==null)renderer=new RenderItem();
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try{
            glColor4f(1,1,1,1);glTranslatef(x,y,80);glScalef(scale,scale,scale);glEnable(GL_DEPTH_TEST);
            RenderHelper.enableGUIStandardItemLighting();
            renderer.renderItemIntoGUI(m.fontRenderer,m.getTextureManager(),s,0,0);
        }finally{glPopMatrix();glPopAttrib();}
    }
    private void panel(Minecraft m,int sw,int sh,Providers v){
        FontRenderer f=m.fontRenderer;
        boolean icon=CLIENT.yes(ICONS)&&v.icon!=null,source=CLIENT.yes(SOURCE)&&!v.source.isEmpty();
        int width=Math.min(260,Math.max(164,f.getStringWidth(v.title)+f.getStringWidth(v.status)+(icon?51:30)));
        width=Math.min(260,Math.max(width,Math.max(f.getStringWidth(v.row)+53,f.getStringWidth(v.extra)+16)));
        int bar=CLIENT.yes(PROGRESS)?v.progress:-1;
        boolean hearts=v.hp>=0&&v.max>0;
        int top=source||icon?27:18;
        int h=top+(v.row.isEmpty()?0:14)+(v.extra.isEmpty()?0:11)+(bar>=0?8:0)+(hearts?12:0)+3;
        float scale=Math.min(CLIENT.get(INFO_SCALE)/100f,(sw-10f)/width);
        int offset=6+CLIENT.get(INFO_POS)*14;
        if(CLIENT.get(POSITION)<2&&(CLIENT.yes(FPS)||CLIENT.yes(XYZ)||CLIENT.yes(STATUS))){
            int clearance=(int)(CLIENT.get(SCALE)*.01f*DisplayInfo.hudWidth());
            if(sw-width*scale<2*clearance)offset=Math.max(offset,8+CLIENT.get(SCALE)*30/100);
        }
        glTranslatef(Math.round((sw-width*scale)/2),offset,0);glScalef(scale,scale,1);
        int bg=CLIENT.get(OPACITY)*255/100<<24|0x1e100c;
        drawRect(2,0,width-2,1,0xff1b110a);drawRect(2,h-1,width-2,h,0xff1b110a);
        drawRect(0,2,1,h-2,0xff1b110a);drawRect(width-1,2,width,h-2,0xff1b110a);
        drawRect(2,1,width-2,2,0xffdaaa62);drawRect(2,h-2,width-2,h-1,0xffa57436);
        drawRect(1,2,2,h-2,0xffb78542);drawRect(width-2,2,width-1,h-2,0xffb78542);
        drawRect(2,2,width-2,h-2,bg);
        for(int i=0;i<4;i++){int u=(i&1)==0?2:width-4,b=(i&2)==0?2:h-4;drawRect(u,b,u+2,b+2,0xffffd47b);}
        int left=icon?28:7;
        if(icon)item(m,v.icon,6,6,1.12f);
        int y=source?6:(top-8)/2;
        String label=fit(f,v.status,width/2-6);int right=width-7-f.getStringWidth(label);
        drawString(f,fit(f,v.title,right-left-(v.item!=null&&v.row.isEmpty()?15:9)),left,y,0xffffff);
        if(!label.isEmpty()){
            if(v.item!=null&&v.row.isEmpty()&&CLIENT.yes(ICONS)){
                item(m,v.item,right-13,y-2,.69f);
            }else
            drawRect(right-6,y+2,right-3,y+6,0xff000000|v.color);
            drawString(f,label,right,y,v.color);
        }
        if(source)drawString(f,"§o"+fit(f,v.source,width-left-10),left,16,0xbd99ff);
        y=top;
        if(h>top+3)drawRect(6,y-1,width-6,y,0xff966526);
        if(!v.row.isEmpty()){
            int inset=CLIENT.yes(ICONS)&&v.item!=null?21:7;
            if(inset>7)item(m,v.item,6,y+1,.72f);
            drawString(f,fit(f,v.row,width-inset-36),inset,y+3,0xfff2df);
            if(bar>=0){String pct=bar+"%";drawString(f,pct,width-7-f.getStringWidth(pct),y+3,0xffd550);}
            y+=14;
        }
        if(!v.extra.isEmpty()){drawString(f,fit(f,v.extra,width-14),7,y+2,0xf0ccb0);y+=11;}
        if(bar>=0){
            int end=7+Math.min(100,bar)*(width-14)/100;
            drawRect(6,y+1,width-6,y+7,0xff674526);drawRect(7,y+2,width-7,y+6,0xff281b13);
            for(int i=7;i<end;i+=7){int j=Math.min(i+6,end);drawRect(i,y+2,j,y+6,0xffe99914);drawRect(i,y+2,j,y+3,0xffffda52);}
            y+=8;
        }
        if(hearts){
            int count=(int)Math.ceil(v.max/2f);
            if(count<=((width-14)/9)){
                glColor4f(1,1,1,1);m.getTextureManager().bindTexture(Gui.icons);
                for(int i=0;i<count;i++){
                    int u=(width-count*9)/2+i*9;drawTexturedModalRect(u,y+2,16,0,9,9);
                    if(v.hp>2*i)drawTexturedModalRect(u,y+2,v.hp>=2*i+2?52:61,0,9,9);
                }
            }else{drawRect(7,y+3,width-7,y+9,0xff41262b);drawRect(7,y+3,7+(int)((width-14)*Math.min(1,v.hp/v.max)),y+9,0xffdb3b36);}
        }
    }
}
