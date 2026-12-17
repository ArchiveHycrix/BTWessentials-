package archive.essentials.mixin;

import archive.essentials.audio.SoundRegistry;
import archive.essentials.audio.MobAudio;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.net.*;
import java.util.*;
import net.minecraft.src.SoundPool;
import net.minecraft.src.SoundPoolEntry;
import org.spongepowered.asm.mixin.*;

@Mixin(SoundPool.class)
abstract class SoundPoolMixin implements SoundRegistry.Access {
    @Shadow @Final private Map<String, List<SoundPoolEntry>> nameToSoundPoolEntriesMapping;
    @Shadow private URL func_110654_c(String name) throws MalformedURLException { throw new AssertionError(); }

    @Inject(method="getRandomSoundFromSoundPool(Ljava/lang/String;)Lnet/minecraft/src/SoundPoolEntry;", at=@At("RETURN"))
    private void essentials$missing(String id, CallbackInfoReturnable<SoundPoolEntry> ci) {
        if (ci.getReturnValue() == null) MobAudio.reportMissing(this, id);
    }

    @Override public Map<String, List<SoundPoolEntry>> essentials$entries() {
        return nameToSoundPoolEntriesMapping;
    }
    @Override public URL essentials$url(String name) throws MalformedURLException {
        return func_110654_c(name);
    }
}
