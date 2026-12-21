package archive.essentials.overlay;
import net.minecraft.src.*;
import api.entity.mechanical.MechanicalPowerSourceEntity;
import api.block.blocks.CropsBlock;
import archive.essentials.mixin.CropAccess;
import btw.block.BTWBlocks;
import btw.block.blocks.*;
import btw.block.tileentity.*;
import btw.item.BTWItems;
import static archive.essentials.Text.tr;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;

final class Providers {
    static final int GOOD=0x91ed59,HOT=0xffa735,BAD=0xff665e,GOLD=0xffdd52;
    String title="",source="",status="",row="",extra="";
    ItemStack icon,item;
    int color=GOLD,progress=-1;
    float hp=-1,max;
    private void state(String text,int c){status=text;color=c;}
    private void power(boolean on){state(on?tr("Powered","Có lực"):tr("No power","Mất lực"),on?GOOD:BAD);}
    void entity(Entity e,boolean more){
        title=e.getTranslatedEntityName();
        source=e.getClass().getName().startsWith("btw.")?"Better Than Wolves":e.getClass().getName().startsWith("net.minecraft.")?"Minecraft":"";
        if(e instanceof MechanicalPowerSourceEntity rotor&&CLIENT.yes(MACHINES)){
            boolean spinning=rotor.getRotationSpeed()!=0;
            state(spinning?tr("Turning","Đang quay"):tr("Stopped","Đã dừng"),spinning?GOOD:BAD);
            if(more)row=tr("Rotation","Tốc độ quay")+" "+rotor.getRotationSpeed();
        }else if(e instanceof EntityLivingBase mob&&CLIENT.yes(HEALTH)){
            hp=mob.getHealth();max=mob.getMaxHealth();
            if(max>0)state(number(hp)+" / "+number(max)+" HP",hp<=max*.25f?BAD:GOLD);
            if(more&&mob instanceof EntityAgeable age)row=age.isChild()?tr("Young","Con non"):tr("Adult","Trưởng thành");
            if(more&&mob.isBurning())extra=tr("On fire","Đang cháy");
        }
    }
    private static String number(float f){return f==(int)f?""+(int)f:Float.toString(Math.round(f*10)/10f);}
    private static ItemStack stack(int id){
        return id>0&&id<Item.itemsList.length&&Item.itemsList[id]!=null?new ItemStack(id,1,0):null;
    }
    private String name(int id){ItemStack i=stack(id);return i==null?"":i.getDisplayName();}
    void block(World w,int x,int y,int z,int id,int meta,boolean more,int[] a){
        Block b=Block.blocksList[id];
        source=b.getClass().getName().startsWith("btw.")||b.getClass().getName().startsWith("api.")?"Better Than Wolves":
            b.getClass().getName().startsWith("net.minecraft.")?"Minecraft":"";
        title=b.getLocalizedName();
        icon=stack(id);
        if(icon==null)icon=stack(b.idPicked(w,x,y,z));
        if(title.isEmpty()||title.startsWith("tile.")||title.endsWith(".name")){
            if(icon!=null)title=icon.getDisplayName();
            if(title.isEmpty()||title.endsWith(".name"))title=tr("Block ","Khối ")+id;
        }
        if(b==Block.stone){item=new ItemStack(Item.pickaxeIron);state(tr("Pickaxe","Cuốc chim"),GOLD);return;}
        if(CLIENT.yes(PROCESS)){
            if(b instanceof CampfireBlock fire){camp(w,x,y,z,fire,more,a);return;}
            if(b==Block.furnaceIdle||b==Block.furnaceBurning){icon=stack(Block.furnaceIdle.blockID);furnace(b,more,a);return;}
            if(b instanceof UnfiredBrickBlock brick){
                title=tr("Wet Brick","Gạch ướt");int stage=brick.getCookLevel(meta);
                boolean rain=w.isRaining()&&w.isRainingAtPos(x,y,z);
                Block above=Block.blocksList[w.getBlockId(x,y+1,z)];
                boolean dry=w.getBlockNaturalLightValueMaximum(x,y,z)-w.skylightSubtracted>=15&&(above==null||!above.isGroundCover());
                state(rain?tr("Rain","Mưa"):dry?tr("Drying","Đang phơi"):tr("Paused","Tạm dừng"),rain?BAD:GOLD);
                if(a!=null)progress=a[7];
                row=stage==7?tr("Nearly dry","Gần khô"):!dry?tr("Needs full sunlight","Cần đủ nắng"):tr("Stage ","Giai đoạn ")+stage+"/7";
                return;
            }
            if(b==BTWBlocks.placedBrick){state(tr("Ready","Đã khô"),GOOD);return;}
            if(b instanceof KilnBlock kiln){int n=kiln.getCookCounter(meta);state(tr("Stage ","Bước ")+n+"/15",n>0?HOT:GOLD);return;}
            if(b instanceof StokedFireBlock){state(tr("Stoked","Lửa mạnh"),HOT);return;}
            if(b instanceof CookingVesselBlock){
                Block below=Block.blocksList[w.getBlockId(x,y-1,z)];
                if(below==BTWBlocks.stokedFire)state(tr("Stoked fire","Lửa mạnh"),HOT);
                else if(a!=null)state(a[9]>0?tr("Heating","Đang đun"):tr("No heat","Thiếu nhiệt"),a[9]>0?HOT:BAD);
                if(a!=null&&a[7]>0)progress=a[7];
                if(more&&a!=null&&a[9]>0)row=tr("Heat factor ","Hệ số nhiệt ")+a[9];
            }
        }
        if(CLIENT.yes(CROPS)){
            if(b instanceof FarmlandBlockBase soil){
                boolean wet=soil.isBlockHydratedForPlantGrowthOn(w,x,y,z);
                state(wet?tr("Hydrated","Đủ nước"):tr("Dry","Khô"),wet?GOOD:BAD);
            }else if(b instanceof CropsBlock crop){
                if(crop instanceof WheatCropBlock wheat&&wheat.hasTopBlock(w,x,y,z)&&Block.blocksList[w.getBlockId(x,y+1,z)] instanceof CropsBlock top){
                    crop=top;y++;
                }
                boolean ripe=((CropAccess)crop).essentials$ripe(w,x,y,z);
                state(ripe?tr("Mature","Đã chín"):tr("Stage ","Giai đoạn ")+crop.getGrowthLevel(w,x,y,z),ripe?GOOD:GOLD);
                if(ripe)row=tr("Ready to harvest","Có thể thu hoạch");
            }else if(b instanceof BlockCrops)state((meta&7)==7?tr("Mature","Đã chín"):tr("Stage ","Giai đoạn ")+(meta&7)+"/7",(meta&7)==7?GOOD:GOLD);
        }
        if(CLIENT.yes(MACHINES)){
            if(b instanceof GearBoxBlock box)power(box.isGearBoxOn(meta));
            else if(b instanceof SawBlock saw)power(saw.isBlockOn(w,x,y,z));
            else if(b instanceof AxleBlock axle){int level=axle.getPowerLevelFromMetadata(meta);power(level>0);if(more)row=tr("Power level ","Mức lực ")+level;}
            else if(b instanceof TurntableBlock table)power(table.isBlockMechanicalOn(w,x,y,z));
            else if(b instanceof BellowsBlock bellows)power(bellows.isBlockMechanicalOn(w,x,y,z));
            else if(b instanceof PulleyBlock pulley)power(pulley.isBlockOn(w,x,y,z));
            else if(b instanceof HopperBlock hopper)power(hopper.isBlockOn(w,x,y,z));
            else if(b instanceof MillstoneBlock mill){
                power(mill.getIsMechanicalOn(meta));
                if(a!=null&&a[10]>0){progress=a[7];item=stack(a[10]);row=name(a[10]);}
            }
        }
        if(a!=null&&more&&a[14]>=0)extra=tr("Slots ","Ô đã dùng ")+a[14]+" / "+a[15];
    }
    private void furnace(Block b,boolean more,int[] a){
        title=tr("Furnace","Lò nung");
        if(a==null){if(b==Block.furnaceBurning)state(tr("Burning","Đang cháy"),HOT);return;}
        switch(a[8]){
            case 0->state(tr("Idle","Trống"),GOLD);
            case 1->state(tr("Ready","Lấy thành phẩm"),GOOD);
            case 2->state(tr("Invalid input","Sai nguyên liệu"),BAD);
            case 3->state(tr("Output full","Đầu ra bị chặn"),BAD);
            case 4->state(tr("Smelting","Đang nung"),HOT);
            case 5->state(tr("No fuel","Hết nhiên liệu"),BAD);
            case 6->state(tr("Stopped","Đã dừng"),BAD);
        }
        progress=a[7];item=stack(a[10]==0?a[11]:a[10]);
        if(item!=null)row=item.getDisplayName();
        if(a[13]>=0)row+="  ~"+(a[13]+19)/20+" s";
        if(more)extra=tr("Fuel ","Nhiên liệu ")+name(a[12])+" "+a[9]+" t"+(a[11]!=0?"   > "+name(a[11]):"");
    }
    private void camp(World w,int x,int y,int z,CampfireBlock fire,boolean more,int[] a){
        title=tr("Campfire","Lửa trại");
        state(switch(fire.fireLevel){case 1->tr("Low flame","Lửa nhỏ");case 2->tr("Burning","Đang cháy");case 3->tr("High flame","Lửa lớn");default->tr("Out","Đã tắt");},fire.fireLevel==0?BAD:HOT);
        if(w.getBlockTileEntity(x,y,z) instanceof CampfireTileEntity camp){
            item=camp.getCookStack();
            if(item!=null){
                row=item.getDisplayName();
                if(camp.getIsFoodBurning())state(tr("Burn risk","Dễ cháy khét"),BAD);
                else if(item.itemID==BTWItems.burnedMeat.itemID)state(tr("Burnt","Cháy khét"),BAD);
                else if(!fire.isValidCookItem(item))state(tr("Collect","Có thể lấy"),GOOD);
                else if(camp.getIsCooking())state(tr("Cooking","Đang nướng"),HOT);
                if(a!=null&&fire.isValidCookItem(item))progress=a[7];
            }
            if(more)extra=tr("Fire ","Lửa ")+fire.fireLevel+"/3   "+tr("Fuel ","Nhiên liệu ")+(a==null?""+fire.getFuelState(w,x,y,z):a[9]+" t")
                +(a!=null&&camp.getIsFoodBurning()?"  ! "+a[13]+"/1200":"");
        }
    }
}
