package archive.essentials.carry;
import net.minecraft.src.*;
import archive.essentials.input.Keys;
import static archive.essentials.Settings.CLIENT;
import static archive.essentials.Settings.Opt.*;
import static archive.essentials.carry.Channel.*;
public final class Link {
    private static NetClientHandler connection;
    private static int token,mask,held,dim,home,speed,seq;
    private static long next,until,notice;
    private static int[] detail;
    public static int reason;
    public static void reset(){connection=null;held=mask=reason=0;clear();}
    public static void clear(){seq++;detail=null;}
    private static boolean connected(Minecraft m){
        return connection!=null&&m.thePlayer!=null&&m.thePlayer.sendQueue==connection&&
            dim==m.thePlayer.dimension;
    }
    public static int held(Minecraft m){return connected(m)&&m.thePlayer.getHealth()>0?held:0;}
    public static int message(Minecraft m){return !connected(m)?0:held!=0&&home!=dim?4:System.nanoTime()<notice?reason:0;}
    public static void receive(NetClientHandler c,Packet250CustomPayload p){
        if(p.length==32){
            int[] a=parse(p,8);
            if(a==null||a[0]!=STATE||a[3]!=0&&kind(a[3])==0||a[4]<30||a[4]>100)return;
            if(c!=connection||dim!=a[5])reset();
            connection=c;token=a[1];mask=a[2];held=a[3];speed=a[4];dim=a[5];home=a[6];
            if(a[7]!=0){reason=a[7];notice=System.nanoTime()+2200000000L;}
            
        }else if(c==connection){
            int[] a=parse(p,SIZE);
            if(a!=null&&a[0]==LOOK&&a[1]==seq&&a[2]==dim){detail=a;until=System.nanoTime()+900000000L;}
        }
    }
    public static int[] inspect(Minecraft m,MovingObjectPosition h,int id){
        if(!connected(m))return null;
        long now=System.nanoTime();
        if(now>=next){next=now+320000000L;send(LOOK,h,id);}
        int[] a=detail;
        return a!=null&&a[3]==h.blockX&&a[4]==h.blockY&&a[5]==h.blockZ&&a[6]==id&&now<until?a:null;
    }
    private static void send(int op,MovingObjectPosition h,int id){
        connection.addToSendQueue(packet(op,token,dim,h.blockX,h.blockY,h.blockZ,h.sideHit,id,seq));
    }
    public static boolean use(Minecraft m,boolean key,boolean cancel){
        if(!connected(m)||!Keys.playing(m)||m.thePlayer.getCurrentEquippedItem()!=null)return false;
        MovingObjectPosition h=m.objectMouseOver;
        if(h==null||h.entityHit!=null)return false;
        int id=m.theWorld.getBlockId(h.blockX,h.blockY,h.blockZ);
        if(held==0){
            if(cancel||!CLIENT.yes(CARRY)||!m.thePlayer.isSneaking()||key!=CLIENT.yes(CARRY_KEY)||
              (kind(id)&mask)==0)return false;
            send(TAKE,h,id);
        }else send(cancel?CANCEL:PLACE,h,id);
        return true;
    }
    public static void slow(MovementInput input){
        if(held(Minecraft.getMinecraft())!=0&&dim==home){
            input.moveForward*=speed*.01f;input.moveStrafe*=speed*.01f;
        }
    }
}
