package archive.essentials.input;

import net.minecraft.src.Minecraft;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;

public final class Zoom {
    private static double amount;
    private static int factor;
    private static long last;
    private static float dx,dy;
    public static void reset() { amount=0; last=0; factor=0; dx=dy=0; }
    private static boolean valid(Minecraft mc) { return CLIENT.yes(ZOOM) && Keys.playing(mc); }
    public static void frame(Minecraft mc) {
        if(!valid(mc)) {reset();return;}
        boolean pressed=Keys.down(mc,ZOOM_KEY) && !org.lwjgl.input.Keyboard.isKeyDown(61);
        long now=System.nanoTime();
        double step=last==0?0.075:Math.min(1,(now-last)/165000000.0);
        last=now;
        if(pressed && factor==0) factor=CLIENT.get(STRENGTH);
        amount=Math.min(1,Math.max(0,amount+(pressed?step:-step)));
        if(amount==0) {factor=0; dx=dy=0;}
    }
    public static float fov(float original) {
        if(amount<=0 || factor<2) return original;
        double t=amount*amount*(3-2*amount);
        return (float)(original/(1+(factor-1)*t));
    }
    public static int wheel(Minecraft mc,int delta) {
        if(delta==0 || !valid(mc) || !CLIENT.yes(WHEEL) || !Keys.down(mc,ZOOM_KEY)) return delta;
        if(factor==0) factor=CLIENT.get(STRENGTH);
        factor=Math.min(12,Math.max(2,factor+Integer.signum(delta)));
        return 0;
    }
    public static float motion(float input,boolean horizontal) {
        if(amount<=0) return input;
        float v=(float)(input*(1-amount*(1-CLIENT.get(SENSITIVITY)*.01)));
        if(!CLIENT.yes(SMOOTH)) return v;
        if(horizontal) return dx=dx*.55f+v*.45f;
        return dy=dy*.55f+v*.45f;
    }
}
