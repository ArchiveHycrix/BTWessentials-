package archive.essentials.skin;

import archive.essentials.*;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.SLIM;
import net.minecraft.src.*;
import java.io.IOException;
import java.awt.image.BufferedImage;

public final class Skins {
    public record Choice(String id,boolean slim,BufferedImage pixels,int height,ResourceLocation preset){}
    private static final ResourceLocation MAIN=new ResourceLocation("archive_essentials","local/main");
    private static final ResourceLocation PREVIEW=new ResourceLocation("archive_essentials","local/preview");
    private static ResourceLocation applied;
    private static boolean slim;
    public static SkinFiles files(){return new SkinFiles(Client.home);}
    public static boolean active(Entity player){return applied!=null && player==Minecraft.getMinecraft().thePlayer;}
    public static ResourceLocation texture(){return applied;}
    public static boolean slim(){return slim;}
    public static Choice read(String id,boolean narrow)throws IOException{
        if(id.startsWith("btw/") && SkinFiles.PRESETS.contains(id.substring(4))){
            return new Choice(id,narrow,null,64,new ResourceLocation("btw","textures/entity/player/"+(narrow?"slim/":"wide/")+id.substring(4)+".png"));
        }
        BufferedImage image=files().read(id);
        int h=image.getHeight();
        if(h==32){
            image=new ImageBufferDownload().parseUserSkin(image);
            narrow=false;
        }
        return new Choice(id,narrow,image,h,null);
    }
    // Two bounded slots. A new selection updates existing GL storage in place.
    private static ResourceLocation bind(Minecraft mc,Choice choice,ResourceLocation slot)throws IOException{
        if(choice.preset()!=null){
            try(var stream=mc.getResourceManager().getResource(choice.preset()).getInputStream()){ if(stream.read()==-1)throw new IOException("Empty CE texture"); }
            return choice.preset();
        }
        var tm=mc.getTextureManager();
        if(tm.getTexture(slot) instanceof DynamicTexture live){
            choice.pixels().getRGB(0,0,64,64,live.getTextureData(),0,64);
            live.updateDynamicTexture();
        }else if(!tm.loadTexture(slot,new DynamicTexture(choice.pixels())))throw new IOException("Texture registration failed");
        return slot;
    }
    public static ResourceLocation preview(Minecraft mc,Choice choice)throws IOException{return bind(mc,choice,PREVIEW);}
    public static void apply(Minecraft mc,Choice choice,boolean save)throws IOException{
        applied=bind(mc,choice,MAIN);slim=choice.slim();
        if(save){CLIENT.skin=choice.id();CLIENT.set(SLIM,slim?1:0);CLIENT.save();}
        Client.LOG.info("Loaded local skin ("+(slim?"slim":"wide")+", 64x"+choice.height()+")");
    }
    public static void clear(){applied=null;slim=false;CLIENT.skin="";CLIENT.set(SLIM,0);CLIENT.save();}
    public static void restore(Minecraft mc) {
        if(CLIENT.skin.isEmpty())return;
        try{apply(mc,read(CLIENT.skin,CLIENT.yes(SLIM)),false);}
        catch(Exception e){Client.LOG.warning("Skin unavailable, keeping CE default: "+e);}
    }
}
