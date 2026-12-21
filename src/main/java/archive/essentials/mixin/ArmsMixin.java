package archive.essentials.mixin;
import archive.essentials.skin.*;
import com.unascribed.ears.platform_btwce.EarsBTWCE;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
abstract class ArmsMixin {
    @Shadow private ModelBiped modelBipedMain;
    @Shadow private ModelRenderer leftArm,rightArm,slimLeftArm,slimRightArm;
    @Shadow protected abstract void renderPlayerScale(AbstractClientPlayer p,float t);
    @Unique private ModelRenderer essentials$left,essentials$right;
    @Unique private void essentials$select(){
        essentials$left=modelBipedMain.bipedLeftArm;essentials$right=modelBipedMain.bipedRightArm;
        modelBipedMain.bipedLeftArm=Skins.slim()?slimLeftArm:leftArm;
        modelBipedMain.bipedRightArm=Skins.slim()?slimRightArm:rightArm;
    }
    @Unique private void essentials$restore(){
        if(essentials$left!=null){
            modelBipedMain.bipedLeftArm=essentials$left;modelBipedMain.bipedRightArm=essentials$right;
            essentials$left=essentials$right=null;
        }
    }
    @Inject(method="preRenderCallback(Lnet/minecraft/src/EntityLivingBase;F)V",at=@At("HEAD"),cancellable=true)
    private void essentials$third(EntityLivingBase p,float t,CallbackInfo ci){
        if(Skins.active(p)){essentials$select();renderPlayerScale((AbstractClientPlayer)p,t);ci.cancel();}
    }
    @Inject(method="func_130009_a(Lnet/minecraft/src/AbstractClientPlayer;DDDFF)V",at=@At("RETURN"))
    private void essentials$after(AbstractClientPlayer p,double x,double y,double z,float yaw,float t,CallbackInfo ci){
        essentials$restore();
    }
    @Redirect(method="renderSpecials(Lnet/minecraft/src/AbstractClientPlayer;F)V",at=@At(value="INVOKE",
        target="Lcom/unascribed/ears/platform_btwce/EarsBTWCE;runPlayerLayerRenderer(Lnet/minecraft/src/RenderPlayer;Lnet/minecraft/src/AbstractClientPlayer;)V"))
    private void essentials$layers(RenderPlayer renderer,AbstractClientPlayer p){
        if(!Skins.active(p)){EarsBTWCE.runPlayerLayerRenderer(renderer,p);return;}
        if(!p.isInvisible()){
            Minecraft.getMinecraft().getTextureManager().bindTexture(Skins.texture());
            Layers.get(Skins.slim()).wear(modelBipedMain,.0625f,false,p.getFatPenaltyLevel());
        }
    }
    @Inject(method="renderFirstPersonArm(Lnet/minecraft/src/EntityPlayer;)V",at=@At("HEAD"),cancellable=true)
    private void essentials$first(EntityPlayer p,CallbackInfo ci){
        if(!Skins.active(p))return;
        essentials$select();
        try{
            org.lwjgl.opengl.GL11.glColor4f(1,1,1,1);
            modelBipedMain.onGround=0;
            modelBipedMain.setRotationAngles(0,0,0,0,0,.0625f,p);
            modelBipedMain.bipedRightArm.render(.0625f);
            Layers.get(Skins.slim()).wear(modelBipedMain,.0625f,true,0);
        }finally{essentials$restore();}
        ci.cancel();
    }
    @Inject(method="renderSpecials(Lnet/minecraft/src/AbstractClientPlayer;F)V",at=@At("RETURN"))
    private void essentials$cargo(AbstractClientPlayer p,float partial,CallbackInfo ci){
        if(p==Minecraft.getMinecraft().thePlayer)archive.essentials.carry.HeldModel.draw(false);
    }
}
