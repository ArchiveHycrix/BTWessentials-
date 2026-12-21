package archive.essentials.ui;

import archive.essentials.Settings;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

final class BrightnessSlider extends GuiButton {
    private boolean dragging;
    BrightnessSlider(int id, int x, int y) {
        super(id, x, y, 200, 20, "");
        label();
    }
    private void label() { displayString = archive.essentials.Text.tr("Brightness: ","Độ sáng: ") + Settings.CLIENT.brightness() + "%"; }
    private void move(int mouseX) {
        Settings.CLIENT.brightness(Math.round(100f * (mouseX-xPosition-4) / (width-8)));
        label();
    }
    @Override protected int getHoverState(boolean hovering) { return 0; }
    @Override protected void mouseDragged(Minecraft mc, int x, int y) {
        if (dragging) move(x);
        int handle = xPosition + Math.round((width-8) * Settings.CLIENT.brightness() / 100f);
        GL11.glColor4f(1, 1, 1, 1);
        drawTexturedModalRect(handle, yPosition, 0, 66, 4, 20);
        drawTexturedModalRect(handle+4, yPosition, 196, 66, 4, 20);
    }
    @Override public boolean mousePressed(Minecraft mc, int x, int y) {
        if (!super.mousePressed(mc, x, y)) return false;
        dragging = true;
        move(x);
        return true;
    }
    @Override public void mouseReleased(int x, int y) { dragging = false; }
}
