package archive.essentials.input;

import archive.essentials.*;
import archive.essentials.Settings.Opt;
import archive.essentials.ui.NotesScreen;
import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;

public final class Keys {
    public static final Opt[] BINDS={NOTES_KEY,ZOOM_KEY,F3_KEY,SPRINT_KEY,SNEAK_KEY,INFO_KEY,CARRY_KEY,RETURN_KEY};
    public static final String[] LABELS={"BTW Notes","Zoom","Better F3","Sprint","Sneak","Info HUD","Carry (Sneak)","Return cargo"};
    private static boolean sprint,sneak,owned,open,permit;
    private static EntityPlayerSP last;
    public static int code(Minecraft mc,Opt action) {
        int k=CLIENT.get(action);
        return k==-1 ? mc.gameSettings.keyBindSneak.keyCode : k;
    }
    public static boolean down(Minecraft mc,Opt action) {
        int k=code(mc,action);
        return k>0 ? k<Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(k)
                : k<=-1 && k>=-100 && k+100<Mouse.getButtonCount() && Mouse.isButtonDown(k+100);
    }
    public static String conflict(Minecraft mc,int index) {
        int k=code(mc,BINDS[index]);
        if (k==0) return "";
        for(int i=0;i<BINDS.length;i++) if(i!=index && k==code(mc,BINDS[i])) return LABELS[i];
        for(Object o:KeyBinding.keybindArray) {
            KeyBinding other=(KeyBinding)o;
            if(other.keyCode==k && !(index==4 && other==mc.gameSettings.keyBindSneak))
                return I18n.getString(other.keyDescription);
        }
        if(k>=2 && k<=10) return "Hotbar";
        if(k==61 && index!=2 || k==59 || k==60 || k==63 || k==87 || k==66) return "Minecraft";
        return "";
    }
    public static void diagnose(Minecraft mc) {
        for(int i=0;i<BINDS.length;i++) {
            String name=conflict(mc,i);
            if(!name.isEmpty()) Client.LOG.info("Shared key: "+LABELS[i]+" / "+name);
        }
    }
    public static boolean playing(Minecraft mc) {
        return mc.currentScreen==null && mc.thePlayer!=null && mc.theWorld!=null && mc.inGameHasFocus
                && Display.isActive() && !mc.thePlayer.isDead && mc.thePlayer.getHealth()>0;
    }
    public static void reset() {
        if(owned && last!=null && last.isSprinting()) last.setSprinting(false);
        if(last!=null && sneak && last.movementInput!=null) last.movementInput.sneak=false;
        last=null; sprint=sneak=owned=open=permit=false;
        Zoom.reset();
    }
    public static void tick(Minecraft mc) {
        if(!playing(mc)) { if(last!=null) reset(); return; }
        if(last!=mc.thePlayer) { reset(); last=mc.thePlayer; }
        permit=true;
    }
    // Called for actual key-down events only, after Minecraft has consumed the event.
    public static void press(Minecraft mc,int key) {
        if(!permit || key==0 || !playing(mc) || Keyboard.isRepeatEvent()) return;
        if(key!=Keyboard.KEY_F3 && Keyboard.isKeyDown(Keyboard.KEY_F3))return;
        if(key==code(mc,NOTES_KEY)) {open=true; return;}
        if(key==code(mc,INFO_KEY)){CLIENT.flip(INFO);CLIENT.save();return;}
        if(key==code(mc,CARRY_KEY)||key==code(mc,RETURN_KEY))archive.essentials.carry.Link.use(mc,true,key==code(mc,RETURN_KEY));
        if(key==code(mc,F3_KEY) && key!=Keyboard.KEY_F3) mc.gameSettings.debugScreenState^=1;
        if(key==code(mc,SPRINT_KEY) && CLIENT.yes(SPRINT_TOGGLE)) sprint=!sprint;
        if(key==code(mc,SNEAK_KEY) && CLIENT.yes(SNEAK_TOGGLE)) sneak=!sneak;
    }
    public static void finish(Minecraft mc) {
        if(!open) return;
        open=false;
        if(playing(mc)) { KeyBinding.unPressAllKeys(); mc.displayGuiScreen(new NotesScreen(null)); }
    }
    public static boolean sneak(boolean vanilla) {
        if(!permit) return false;
        if(CLIENT.yes(SNEAK_TOGGLE)) return sneak;
        return CLIENT.get(SNEAK_KEY)==-1?vanilla:down(Minecraft.getMinecraft(),SNEAK_KEY);
    }
    // Supply an input edge to the original CE branch. CE still tests status, item use,
    // blindness and forward speed, and remains the only code that starts a sprint.
    public static boolean sprintRequest(EntityPlayerSP player) {
        if(!permit || last!=player) return false;
        boolean wanted=CLIENT.yes(SPRINT_TOGGLE)?sprint:down(Minecraft.getMinecraft(),SPRINT_KEY);
        if(!wanted || player.isSneaking() || player.isRiding() || player.isPlayerSleeping()) {
            if(owned && player.isSprinting()) player.setSprinting(false);
            owned=false;
            return false;
        }
        if(player.isSprinting()) {owned=true;return false;}
        if(player.isCollidedHorizontally || player.movementInput.moveForward<0.8f) return false;
        owned=true;
        return true;
    }
}
