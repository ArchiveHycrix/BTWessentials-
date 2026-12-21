package archive.essentials.mixin;
import api.block.blocks.CropsBlock;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(value=CropsBlock.class,remap=false)
public interface CropAccess {
    @Invoker("isFullyGrown") boolean essentials$ripe(World w,int x,int y,int z);
}
