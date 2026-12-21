package archive.essentials.carry;
import net.minecraft.src.*;
import static org.lwjgl.opengl.GL11.*;
public final class HeldModel {
    private static ItemStack stack;
    public static void draw(boolean first){
        Minecraft m=Minecraft.getMinecraft();int id=Link.held(m);if(id==0)return;
        if(stack==null||stack.itemID!=id)stack=new ItemStack(Block.blocksList[id]);
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try {
            if(first){glTranslatef(0,-.48f,-1.05f);glScalef(.49f,.49f,.49f);}
            else{glTranslatef(0,.65f,-.52f);glScalef(.78f,.78f,.78f);glRotatef(180,1,0,0);}
            glColor4f(1,1,1,1);RenderManager.instance.itemRenderer.renderItem(m.thePlayer,stack,0);
        }finally{glPopMatrix();glPopAttrib();}
    }
}
