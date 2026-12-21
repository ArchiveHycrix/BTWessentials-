package archive.essentials.ui;

import archive.essentials.Settings;
import archive.essentials.audio.MobAudio;
import net.minecraft.src.*;
import static archive.essentials.Settings.Option.*;

public final class AudioScreen extends GuiScreen {
    private final GuiScreen parent;
    private GuiButton repair, reload;
    private final Settings settings = Settings.CLIENT;
    AudioScreen(GuiScreen parent) { this.parent = parent; }

    @Override public void initGui() {
        buttonList.clear();
        int center = width/2, top = height/2 - 74;
        buttonList.add(new GuiButton(0, center-119, top, 238, 20, label(MOB_SOUNDS)));
        buttonList.add(new GuiButton(1, center-119, top+24, 238, 20, label(AUTO_DOWNLOAD)));
        repair = new GuiButton(2, center-153, top+103, 151, 20, archive.essentials.Text.tr("Repair Missing Sounds","Tải âm còn thiếu"));
        reload = new GuiButton(3, center+2, top+103, 151, 20, archive.essentials.Text.tr("Reload Restored Sounds","Nạp lại âm thanh"));
        buttonList.add(repair);
        buttonList.add(reload);
        buttonList.add(new GuiButton(4, center-100, top+132, archive.essentials.Text.tr("Done","Xong")));
    }
    private String label(Settings.Option option) {
        return archive.essentials.Text.local(option.label) + ": " + archive.essentials.Text.local(settings.on(option) ? "ON" : "OFF");
    }
    @Override protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0, 1 -> {
                Settings.Option option = button.id == 0 ? MOB_SOUNDS : AUTO_DOWNLOAD;
                settings.toggle(option);
                button.displayString = label(option);
                MobAudio.apply();
            }
            case 2 -> MobAudio.repair();
            case 3 -> MobAudio.reload();
            case 4 -> mc.displayGuiScreen(parent);
        }
    }
    @Override public void onGuiClosed() { settings.save(); }
    @Override protected void keyTyped(char c, int key) {
        if (key == 1) mc.displayGuiScreen(parent); else super.keyTyped(c, key);
    }
    @Override public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        int top = height/2 - 74;
        drawCenteredString(fontRenderer, archive.essentials.Text.tr("BTW Essentials - Audio","BTW Essentials - Âm thanh"), width/2, top-22, 0xffffff);
        drawCenteredString(fontRenderer, archive.essentials.Text.tr("Sound Asset Status","Trạng thái âm thanh"), width/2, top+53, 0xaaaaaa);
        int color = switch (MobAudio.phase()) {
            case READY -> 0x77ff77;
            case OFFLINE, MISSING, FAILED -> 0xffaa55;
            default -> 0xffffff;
        };
        drawCenteredString(fontRenderer, archive.essentials.Text.local(MobAudio.phase().label), width/2, top+67, color);
        if (settings.on(MOB_SOUNDS)) drawCenteredString(fontRenderer, MobAudio.summary(), width/2, top+81, 0xcccccc);
        repair.enabled = reload.enabled = settings.on(MOB_SOUNDS) && !MobAudio.busy();
        super.drawScreen(x, y, partial);
    }
}
