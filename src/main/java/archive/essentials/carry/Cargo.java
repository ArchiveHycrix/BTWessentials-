package archive.essentials.carry;

import java.nio.file.Path;
import archive.essentials.mixin.ChunkAccess;
import net.minecraft.src.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.nio.ByteBuffer;
import java.io.IOException;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import static java.nio.file.StandardCopyOption.*;

/** The world owns the object on either side of a transfer. Only HELD can be placed.
 * Pending records survive a crash. Never replay an unconfirmed write automatically. */
final class Cargo {
    final Path path;
    NBTTagCompound record;
    boolean blocked;
    Cargo(EntityPlayerMP player) throws IOException {
        String key=UUID.nameUUIDFromBytes(player.username.getBytes(StandardCharsets.UTF_8)).toString();
        path=player.mcServer.worldServerForDimension(0).getSaveHandler().getMapFileFromName("essentials-"+key).toPath();
        if(Files.exists(path)){
            record=CompressedStreamTools.decompress(Files.readAllBytes(path));
            if(record==null||Channel.kind(id())==0||!player.username.equals(record.getString("owner")))
                throw new IOException("Invalid transport journal");
            blocked=!record.getString("phase").equals("HELD");
        }
    }
    int id(){return record==null?0:record.getInteger("block");}
    int dim(){return record==null?0:record.getInteger("dimension");}
    int origin(String a){return record.getInteger(a);}
    private void save(String phase) throws IOException {
        record.setString("phase",phase);
        byte[] data=CompressedStreamTools.compress(record);
        Files.createDirectories(path.getParent());
        Path tmp=Files.createTempFile(path.getParent(),"transfer",".tmp");
        try {
            try(FileChannel out=FileChannel.open(tmp,StandardOpenOption.WRITE)){
                ByteBuffer b=ByteBuffer.wrap(data);while(b.hasRemaining())out.write(b);out.force(true);
            }
            Files.move(tmp,path,ATOMIC_MOVE,REPLACE_EXISTING);
        } finally {Files.deleteIfExists(tmp);}
    }
    private static void persist(WorldServer w,int x,int z) {
        // Flush just the changed chunk before advancing the journal.
        IChunkLoader l=((ChunkAccess)w.theChunkProviderServer).essentials$loader();
        l.saveChunk(w,w.getChunkFromBlockCoords(x,z));
        ThreadedFileIOBase.threadedIOInstance.waitForFinish();
    }
    static boolean vacant(World w,int x,int y,int z,int id){
        if(id==Block.chest.blockID){
            for(int i=2;i<6;i++){
                int dx=x+Facing.offsetsXForSide[i],dz=z+Facing.offsetsZForSide[i];
                if(!w.blockExists(dx,y,dz)||w.getBlockId(dx,y,dz)==id)return false;
            }
        }
        return true;
    }
    static boolean editable(EntityPlayerMP p,World w,int x,int y,int z,int side){
        return y>0&&y<255&&w.blockExists(x,y,z)&&!p.mcServer.isBlockProtected(w,x,y,z,p)
            &&w.canMineBlock(p,x,y,z)&&p.canPlayerEdit(x,y,z,side,null);
    }
    private boolean equipped(EntityPlayerMP p,World w,int id,int x,int y,int z){
        Block b=Block.blocksList[id];
        if(p.capabilities.isCreativeMode||p.canHarvestBlock(b,x,y,z))return true;
        for(int i=0;i<9;i++){
            ItemStack tool=p.inventory.getStackInSlot(i);
            if(tool!=null&&tool.stackSize>0&&tool.canHarvestBlock(w,b,x,y,z))return true;
        }
        return false;
    }
    boolean take(EntityPlayerMP p,int x,int y,int z,int side,int mask)throws IOException{
        WorldServer w=p.getServerForPlayer();
        int id=w.getBlockId(x,y,z);
        if(record!=null||(Channel.kind(id)&mask)==0||!editable(p,w,x,y,z,side)
           ||!vacant(w,x,y,z,id)||!w.isAirBlock(x,y+1,z)
           ||!w.doesBlockHaveSolidTopSurface(x,y-1,z)
           ||!equipped(p,w,id,x,y,z))return false;
        TileEntity tile=w.getBlockTileEntity(x,y,z);
        if(id==Block.chest.blockID && (tile==null||tile.getClass()!=TileEntityChest.class||((TileEntityChest)tile).numUsingPlayers!=0))return false;
        if(id==Block.furnaceIdle.blockID && (tile==null||tile.getClass()!=TileEntityFurnace.class||
            ((TileEntityFurnace)tile).isBurning()||((TileEntityFurnace)tile).furnaceCookTime!=0))return false;
        if(id==Block.workbench.blockID&&tile!=null)return false;
        if(tile instanceof IInventory inv){
            if(!inv.isUseableByPlayer(p))return false;
            for(Object o:w.playerEntities){
                Container c=((EntityPlayer)o).openContainer;
                if(c!=null)for(Object s:c.inventorySlots)if(((Slot)s).inventory==tile)return false;
            }
        }
        NBTTagCompound tag=new NBTTagCompound();
        tag.setInteger("block",id);tag.setInteger("meta",w.getBlockMetadata(x,y,z));
        tag.setInteger("dimension",p.dimension);tag.setString("owner",p.username);
        tag.setInteger("x",x);tag.setInteger("y",y);tag.setInteger("z",z);
        if(tile!=null){NBTTagCompound n=new NBTTagCompound();tile.writeToNBT(n);tag.setCompoundTag("tile",n);}
        record=tag;blocked=true;save("TAKING");
        // Detach the inventory before breakBlock can emit item entities.
        try{
            if(tile instanceof IInventory inv)for(int i=0;i<inv.getSizeInventory();i++)inv.getStackInSlotOnClosing(i);
            if(!w.setBlock(x,y,z,0,0,2)||!w.isAirBlock(x,y,z))throw new IOException("Source changed");
        }catch(Exception failure){
            if(w.getBlockId(x,y,z)==id||w.isAirBlock(x,y,z)){
                restore(w,x,y,z);finish(w,x,z);
            }
            throw failure;
        }
        w.notifyBlockChange(x,y,z,id);persist(w,x,z);
        save("HELD");blocked=false;return true;
    }
    private void restore(WorldServer w,int x,int y,int z)throws IOException {
        int meta=record.getInteger("meta");
        if(w.isAirBlock(x,y,z)&&!w.setBlock(x,y,z,id(),meta,2))throw new IOException("Cannot place");
        if(w.getBlockId(x,y,z)!=id())throw new IOException("Destination changed");
        if(w.getBlockMetadata(x,y,z)!=meta)w.setBlockMetadataWithNotify(x,y,z,meta,2);
        if(record.hasKey("tile")){
            TileEntity te=w.getBlockTileEntity(x,y,z);
            if(te==null)throw new IOException("Missing destination tile");
            NBTTagCompound n=(NBTTagCompound)record.getCompoundTag("tile").copy();
            n.setInteger("x",x);n.setInteger("y",y);n.setInteger("z",z);
            te.readFromNBT(n);te.updateContainingBlockInfo();te.onInventoryChanged();
        }
        w.markBlockForUpdate(x,y,z);w.notifyBlockChange(x,y,z,id());
    }
    void finish(WorldServer w,int x,int z)throws IOException{
        persist(w,x,z);Files.delete(path);record=null;blocked=false;
    }
    boolean place(EntityPlayerMP p,int x,int y,int z,int side)throws IOException {
        WorldServer w=p.getServerForPlayer();
        if(blocked||record==null||dim()!=p.dimension||p.getDistanceSq(x+.5,y+.5,z+.5)>25||
           !editable(p,w,x,y,z,side)||!w.isAirBlock(x,y,z)||!vacant(w,x,y,z,id())||
           !w.doesBlockHaveSolidTopSurface(x,y-1,z)||!w.canPlaceEntityOnSide(id(),x,y,z,false,side,null,new ItemStack(Block.blocksList[id()])))return false;
        record.setInteger("toX",x);record.setInteger("toY",y);record.setInteger("toZ",z);
        blocked=true;save("PLACING");
        try{restore(w,x,y,z);}
        catch(Exception failure){
            if(w.isAirBlock(x,y,z)){save("HELD");blocked=false;}
            throw failure;
        }
        finish(w,x,z);return true;
    }
}
