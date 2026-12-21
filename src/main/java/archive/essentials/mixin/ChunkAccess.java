package archive.essentials.mixin;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ChunkProviderServer.class)
public interface ChunkAccess {
    @Accessor("currentChunkLoader") IChunkLoader essentials$loader();
}
