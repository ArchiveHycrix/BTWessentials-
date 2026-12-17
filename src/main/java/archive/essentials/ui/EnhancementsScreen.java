package archive.essentials.ui;

import archive.essentials.Settings;
import archive.essentials.audio.MobAudio;
import archive.essentials.Settings.Option;
import net.minecraft.src.*;

public final class EnhancementsScreen extends GuiScreen {
    private final GuiScreen parent;
    private final Settings settings = Settings.CLIENT;
    public EnhancementsScreen(GuiScreen parent) { this.parent = parent; }
    @Override public void initGui() {
        buttonList.clear();
        int top = height / 2 - 77;
        for (Option option : Option.values()) {
            if (option == Option.MOB_SOUNDS || option == Option.AUTO_DOWNLOAD) continue;
            int i = option.ordinal();
            GuiButton toggle = new GuiButton(i, width / 2 - 155 + (i % 2) * 158, top + (i / 2) * 24,
                153, 20, label(option));
            toggle.enabled = (option != Option.ENTITIES && option != Option.PARTICLES) || settings.on(Option.FPS);
            buttonList.add(toggle);
        }
        buttonList.add(new BrightnessSlider(10, width / 2 - 100, top + 76));
        buttonList.add(new GuiButton(13, width/2-100, top+100, "Audio..."));
        buttonList.add(new GuiButton(11, width/2-155, top+130, 153, 20, "Reset to Defaults"));
        buttonList.add(new GuiButton(12, width/2+3, top+130, 153, 20, "Done"));
    }
    private String label(Option option) {
        String text = option.label + ": " + (settings.on(option) ? "ON" : "OFF");
        if (fontRenderer.getStringWidth(text) <= 147) return text;
        String compact = option == Option.ENTITIES ? "Optimize Entities" : option.label.replace("Optimization", "Opt.");
        return compact + ": " + (settings.on(option) ? "ON" : "OFF");
    }
    @Override protected void actionPerformed(GuiButton button) {
        if (button.id < Option.values().length) {
            Option option = Option.values()[button.id];
            settings.toggle(option);
            if (option == Option.FPS) initGui(); else button.displayString = label(option);
        } else if (button.id == 11) {
            settings.reset();
            MobAudio.apply();
            initGui();
        } else if (button.id == 12) mc.displayGuiScreen(parent);
        else if (button.id == 13) mc.displayGuiScreen(new AudioScreen(this));
    }
    @Override public void onGuiClosed() { settings.save(); }
    @Override protected void keyTyped(char c, int key) {
        if (key == 1) mc.displayGuiScreen(parent); else super.keyTyped(c, key);
    }
    @Override public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Client Enhancements", width/2, height/2-99, 0xffffff);
        super.drawScreen(x, y, partial);
    }
}
