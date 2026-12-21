package archive.essentials;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static archive.essentials.Settings.Opt.*;

final class ClarityChecks {
    static void require(boolean v,String message){if(!v)throw new AssertionError(message);}
    static BufferedImage asset(String key,int w,int h)throws Exception{
        try(var stream=ClarityChecks.class.getResourceAsStream("/assets/archive_essentials/"+key+".png")){
            require(stream!=null,key);
            BufferedImage b=ImageIO.read(stream);
            require(b!=null&&b.getWidth()==w&&b.getHeight()==h,"Invalid "+key);return b;
        }
    }
    static void run()throws Exception{
        Path dir=Files.createTempDirectory("clarity-"),file=dir.resolve("prefs.properties");
        try{
            String old="schema=1.1.0\nplugin=keep\nskin=slim/Test.png\nSLIM=1\nZOOM_KEY=34\nSNEAK_KEY=56\nSPEED=0\nQUALITY=bad\n";
            Files.writeString(file,old);
            var c=new Settings();c.load(file);
            require(c.skin.equals("slim/Test.png")&&c.yes(SLIM)&&c.get(ZOOM_KEY)==34&&c.get(SNEAK_KEY)==56,"player preferences");
            require(c.get(SPEED)==65&&c.get(QUALITY)==1&&c.get(CAP)==60&&c.yes(MOTION)&&c.yes(INFO)&&!c.yes(FURNACES),"default policy");
            require(Files.readString(dir.resolve("prefs.properties.pre120")).equals(old),"untouched backup");
            c.set(SCENE,2);c.flip(LOADING);c.save();c.load(file);
            require(c.get(SCENE)==2&&!c.yes(LOADING)&&Files.readString(file).contains("plugin=keep"),"migration retains extra keys");
            String broken="skin=bad"+(char)92+"uZZZZ";
            Files.writeString(file,broken);c.load(file);c.save();require(broken.equals(Files.readString(file)),"preserve unreadable file");
        }finally{Files.deleteIfExists(file);Files.deleteIfExists(dir.resolve("prefs.properties.pre120"));Files.deleteIfExists(dir);}
        for(String name:new String[]{"plate","lake","workshop"})asset(name,1920,1080);
        for(int s:new int[]{16,24,32,48,64})require((asset("wolf"+s,s,s).getRGB(0,0)>>>24)==0,"icon alpha");
        BufferedImage[] b=new BufferedImage[6];for(int i=0;i<6;i++)b[i]=asset("panorama_"+i,256,256);
        for(int j=0;j<256;j++){
            for(int n=0;n<4;n++)require(b[n].getRGB(255,j)==b[(n+1)%4].getRGB(0,j),"side "+n);
            for(int k=0;k<2;k++){
                int edge=k*255,op=255-edge;
                BufferedImage pole=b[4+k];
                require(b[0].getRGB(j,edge)==pole.getRGB(j,op),"front");
                require(b[1].getRGB(j,edge)==pole.getRGB(255,k==0?255-j:j),"right");
                require(b[2].getRGB(j,edge)==pole.getRGB(255-j,edge),"back");
                require(b[3].getRGB(j,edge)==pole.getRGB(0,k==0?j:255-j),"left");
            }
        }
        System.out.println("Passed Clarity settings, safe migration, icon and HD assets, 3072 cube edge pair checks.");
    }
}
