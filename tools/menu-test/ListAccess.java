package probe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.src.GuiScreen;
@Mixin(GuiScreen.class) public interface ListAccess{
 @Accessor("buttonList") java.util.List qa$list();
}
