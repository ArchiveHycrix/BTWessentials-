package archive.essentials.carry;
import net.minecraft.src.*;
import archive.essentials.mixin.FurnaceAccess;
import btw.block.tileentity.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;
import static archive.essentials.carry.Channel.*;

/** One instance per server connection. The server never accepts a serialized block from a client. */
public final class Authority {
    private int token=ThreadLocalRandom.current().nextInt(),tick,inspect,action,dimension,previous;
    private Cargo cargo;
    private boolean failed;
    private boolean allowed(EntityPlayerMP p){
        return p.mcServer.isSinglePlayer()?p.username.equals(p.mcServer.getServerOwner()):
            p.mcServer.isServerInOnlineMode()&&p.mcServer.getConfigurationManager().isPlayerOpped(p.username);
    }
    private int mask(EntityPlayerMP p){
        if(failed||!allowed(p)||!CLIENT.yes(CARRY)||cargo==null||cargo.blocked)return 0;
        return (CLIENT.yes(CHESTS)?1:0)|(CLIENT.yes(BENCHES)?2:0)|(CLIENT.yes(FURNACES)?4:0);
    }
    public void tick(EntityPlayerMP p){
        if(p==null||p.worldObj==null)return;
        if(++tick==1||dimension!=p.dimension||tick%80==0){
            dimension=p.dimension;
            if(cargo==null&&!failed&&allowed(p))try{cargo=new Cargo(p);}catch(Exception e){failed=true;log(e);}
            state(p,0);
        }
    }
    private void state(EntityPlayerMP p,int reason){
        int id=cargo==null||cargo.blocked?0:cargo.id();
        p.playerNetServerHandler.sendPacketToPlayer(packet(STATE,token,mask(p),id,CLIENT.get(SPEED),dimension,
            id==0?dimension:cargo.dim(),failed||cargo!=null&&cargo.blocked?3:reason));
    }
    private static void log(Exception e){Logger.getLogger("BTW Essentials").warning("Transport locked or unavailable: "+e);}
    public void receive(EntityPlayerMP p,Packet250CustomPayload packet){
        int[] a=parse(packet,9);
        if(a==null||p==null||p.isDead||p.getHealth()<=0||a[1]!=token||a[2]!=p.dimension||p.dimension!=dimension)return;
        int op=a[0],x=a[3],y=a[4],z=a[5],face=a[6];
        if(op==LOOK){if(tick<inspect)return;inspect=tick+5;}
        else{
            if(op<TAKE||op>CANCEL||tick<action)return;
            action=tick+4;token=ThreadLocalRandom.current().nextInt();
        }
        World w=p.worldObj;
        try{
            if(y<0||y>=256||face<0||face>=6||p.getDistanceSq(x+.5,y+.5,z+.5)>36||!w.blockExists(x,y,z)||
               w.getBlockId(x,y,z)!=a[7])return;
            Vec3 eye=Vec3.createVectorHelper(p.posX,p.posY+p.getEyeHeight(),p.posZ),v=p.getLookVec();
            MovingObjectPosition hit=w.clip(eye,eye.addVector(v.xCoord*4.5,v.yCoord*4.5,v.zCoord*4.5),false);
            if(hit==null||hit.blockX!=x||hit.blockY!=y||hit.blockZ!=z||hit.sideHit!=face)return;
            if(op==LOOK){
                if(!p.mcServer.isBlockProtected(w,x,y,z,p))inspect(p,a);
                return;
            }
            if(!allowed(p)||cargo==null||cargo.blocked||p.getCurrentEquippedItem()!=null||
               p.openContainer!=p.inventoryContainer||p.isRiding()||p.isPlayerSleeping())return;
            boolean ok=false;
            if(op==TAKE&&p.isSneaking())ok=cargo.take(p,x,y,z,face,mask(p));
            else if(op!=TAKE&&cargo.id()!=0){
                x+=Facing.offsetsXForSide[face];y+=Facing.offsetsYForSide[face];z+=Facing.offsetsZForSide[face];
                if(op==PLACE||x==cargo.origin("x")&&y==cargo.origin("y")&&z==cargo.origin("z"))
                    ok=cargo.place(p,x,y,z,face);
            }
            if(ok){previous=1;return;}
        }catch(Exception ex){if(op!=LOOK)log(ex);}
        finally{if(op!=LOOK){state(p,previous==1?1:2);previous=0;}}
    }
    private void inspect(EntityPlayerMP p,int[] a){
        World w=p.worldObj;
        int x=a[3],y=a[4],z=a[5];
        TileEntity t=w.getBlockTileEntity(x,y,z);
        if(t==null)return;
        int[] b={LOOK,a[8],p.dimension,x,y,z,a[7],-1,0,-1,0,0,0,-1,-1,-1};
        if(t instanceof CampfireTileEntity camp){
            NBTTagCompound n=new NBTTagCompound();camp.writeToNBT(n);
            if(camp.getCookStack()!=null)b[7]=n.getInteger("fcCookCounter")*100/4800;
            b[9]=n.getInteger("fcBurnCounter");b[13]=n.getInteger("fcCookBurning");
        }else if(t instanceof UnfiredBrickTileEntity brick){
            NBTTagCompound n=new NBTTagCompound();brick.writeToNBT(n);
            b[7]=n.getInteger("fcCookCounter")*100/11900;
        }else if(allowed(p)&&t instanceof IInventory inv&&inv.isUseableByPlayer(p)){
            if(t instanceof TileEntityFurnace f){
                FurnaceAccess access=(FurnaceAccess)f;
                ItemStack input=f.getStackInSlot(0),out=f.getStackInSlot(2),fuel=f.getStackInSlot(1);
                b[10]=id(input);b[11]=id(out);b[12]=id(fuel);b[9]=f.furnaceBurnTime;
                boolean valid=input!=null&&FurnaceRecipes.smelting().getSmeltingResult(input.itemID)!=null;
                if(valid&&access.essentials$can()){
                    int total=access.essentials$time();
                    b[7]=100*f.furnaceCookTime/Math.max(1,total);
                    if(f.isBurning()&&total-f.furnaceCookTime<=f.furnaceBurnTime)b[13]=total-f.furnaceCookTime;
                }
                b[8]=input==null?(out==null?0:1):!valid?2:!access.essentials$can()?3:f.isBurning()?4:fuel==null?5:6;
            }else if(t instanceof CookingVesselTileEntity v){
                b[7]=v.getCookProgressScaled(100);b[9]=v.getCurrentFireFactor();
            }else if(t instanceof MillstoneTileEntity m){
                b[7]=m.getGrindProgressScaled(100);b[10]=id(m.getStackInSlot(0));
            }else if(!(t instanceof TileEntityChest||t instanceof HopperTileEntity))return;
            if(t instanceof TileEntityChest&&!Cargo.vacant(w,x,y,z,w.getBlockId(x,y,z)))return;
            int n=inv.getSizeInventory();if(n<1||n>100)return;
            b[14]=0;b[15]=n;
            for(int i=0;i<n;i++)if(inv.getStackInSlot(i)!=null)b[14]++;
        }else return;
        p.playerNetServerHandler.sendPacketToPlayer(packet(b));
    }
    private static int id(ItemStack i){return i==null?0:i.itemID;}
}
