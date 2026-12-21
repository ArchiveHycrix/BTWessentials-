package archive.essentials.mixin;

import archive.essentials.ui.EnhancementsScreen;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiOptions.class)
abstract class OptionsMixin extends GuiScreen {
    @Unique private GuiButton essentials$open;
    @Inject(method="initGui()V", at=@At("RETURN"))
    private void essentials$addButton(CallbackInfo ci) {
        for (Object obj : buttonList) {
            GuiButton done = (GuiButton)obj;
            if (done.id != 200) continue;
            done.width = 150;
            done.xPosition = width / 2 + 2;
            essentials$open = new GuiButton(7401, width/2-152, done.yPosition, 150, 20, archive.essentials.Text.tr("Client Enhancements...","Tiện ích máy khách..."));
            break;
        }
        if (essentials$open != null) buttonList.add(essentials$open);
    }
    @Inject(method="actionPerformed(Lnet/minecraft/src/GuiButton;)V", at=@At("HEAD"), cancellable=true)
    private void essentials$openScreen(GuiButton button, CallbackInfo ci) {
        if (button == essentials$open) {
            mc.displayGuiScreen(new EnhancementsScreen(this));
            ci.cancel();
        }
    }
}
