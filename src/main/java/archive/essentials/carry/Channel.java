package archive.essentials.carry;

import net.minecraft.src.*;
import java.nio.ByteBuffer;

/** No NBT or free-form strings travel over the wire. */
public final class Channel {
    public static final String ID="BTE|Clarity1";
    public static final int STATE=0, LOOK=1, TAKE=2, PLACE=3, CANCEL=4;
    public static final int SIZE=16;
    public static Packet250CustomPayload packet(int... fields) {
        ByteBuffer buf=ByteBuffer.allocate(fields.length*4);
        for(int v:fields)buf.putInt(v);
        return new Packet250CustomPayload(ID,buf.array());
    }
    public static int[] parse(Packet250CustomPayload p,int n) {
        if(p.data==null || p.length!=4*n || p.data.length!=p.length)return null;
        int[] a=new int[n];ByteBuffer b=ByteBuffer.wrap(p.data);
        for(int i=0;i<n;i++)a[i]=b.getInt();
        return a;
    }
    public static int kind(int id) {
        if(id<=0||id>=Block.blocksList.length)return 0;
        Block b=Block.blocksList[id];
        if(b==null)return 0;
        return b==Block.chest?1:b==Block.workbench?2:b==Block.furnaceIdle?4:0;
    }
}
