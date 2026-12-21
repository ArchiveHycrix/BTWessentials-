package archive.essentials.skin;

import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import static org.lwjgl.opengl.GL11.*;

// Cached geometry for modern UV islands. Worn layers follow the animated CE model.
public final class Layers extends ModelBiped {
    private static Layers wide,narrow;
    private final ModelRenderer coat,rl,ll,ra,la;
    public static Layers get(boolean slim){
        if(slim)return narrow==null?(narrow=new Layers(true)):narrow;
        return wide==null?(wide=new Layers(false)):wide;
    }
    private ModelRenderer part(int u,int v,int x,int y,int w,int d,float extra){
        ModelRenderer r=new ModelRenderer(this,u,v);
        r.addBox(x,y,-2,w,d,4,extra);return r;
    }
    private Layers(boolean slim){
        super(0,0,64,64);
        int size=slim?3:4,offset=1-size;
        float y=slim?2.5f:2;
        bipedLeftArm=part(32,48,-1,-2,size,12,0);bipedLeftArm.setRotationPoint(5,y,0);
        bipedRightArm=part(40,16,offset,-2,size,12,0);bipedRightArm.setRotationPoint(-5,y,0);
        bipedLeftLeg=part(16,48,-2,0,4,12,0);bipedLeftLeg.setRotationPoint(1.9f,12,0);
        coat=part(16,32,-4,0,8,12,.25f);
        rl=part(0,32,-2,0,4,12,.25f);ll=part(0,48,-2,0,4,12,.25f);
        ra=part(40,32,offset,-2,size,12,.25f);la=part(48,48,-1,-2,size,12,.25f);
    }
    private static void draw(ModelRenderer base,ModelRenderer layer,float scale,float fat){
        if(!base.showModel || base.isHidden)return;
        glPushMatrix();
        base.postRender(scale);
        if(fat>0)glScalef(1+fat*.125f,1,1+fat*.625f);
        layer.render(scale);
        glPopMatrix();
    }
    public void wear(ModelBiped model,float scale,boolean armOnly,int fat){
        glPushAttrib(GL_ENABLE_BIT|GL_COLOR_BUFFER_BIT|GL_CURRENT_BIT);
        glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
        glDisable(GL_CULL_FACE);glColor4f(1,1,1,1);
        draw(model.bipedRightArm,ra,scale,0);
        if(!armOnly){
            draw(model.bipedLeftArm,la,scale,0);draw(model.bipedBody,coat,scale,Math.min(4,fat));
            draw(model.bipedRightLeg,rl,scale,0);draw(model.bipedLeftLeg,ll,scale,0);
        }
        glPopAttrib();
    }
    public void preview(Minecraft mc,ResourceLocation texture,int x,int y,float scale,int angle){
        pose(mc,texture,x,y,scale,angle,0,0,0);
    }
    public void pose(Minecraft mc,ResourceLocation texture,int x,int y,float scale,float angle,float look,float tilt,float breath){
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glPushMatrix();
        try{
            mc.getTextureManager().bindTexture(texture);
            // ModelRenderer caches its first scale in a display list. Keep 1/16 for every pass.
            glTranslatef(x,y,120);glScalef(-16*scale,16*scale,16*scale);glRotatef(180+angle,0,1,0);
            glEnable(GL_DEPTH_TEST); glDepthMask(true);glDisable(GL_CULL_FACE);
            glDisable(GL_LIGHTING);glColor4f(1,1,1,1);
            glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            bipedHead.rotateAngleY=bipedHeadwear.rotateAngleY=look;bipedHead.rotateAngleX=bipedHeadwear.rotateAngleX=tilt;
            bipedRightArm.rotateAngleZ=.07f+breath*.024f;bipedLeftArm.rotateAngleZ=-bipedRightArm.rotateAngleZ;
            bipedRightArm.rotateAngleX=.04f*breath;bipedLeftArm.rotateAngleX=-.04f*breath;
            bipedHead.render(.0625f);bipedBody.render(.0625f);bipedRightArm.render(.0625f);bipedLeftArm.render(.0625f);
            bipedLeftLeg.render(.0625f);bipedRightLeg.render(.0625f);bipedHeadwear.render(.0625f);wear(this,.0625f,false,0);
        }finally{glPopMatrix();glPopAttrib();}
    }
}
