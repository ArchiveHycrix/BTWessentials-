package archive.essentials.mixin;
import net.minecraft.src.TileEntityFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(TileEntityFurnace.class)
public interface FurnaceAccess {
    @Invoker("getCookTimeForCurrentItem") int essentials$time();
    @Invoker("canSmelt") boolean essentials$can();
}
