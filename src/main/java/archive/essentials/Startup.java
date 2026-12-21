package archive.essentials;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.fabricmc.api.EnvType;
import java.nio.file.Files;
import java.util.Properties;
import java.util.logging.Logger;

/** No references to Minecraft classes here. Discovery has already finished. */
public final class Startup implements PreLaunchEntrypoint {
    static volatile String activity="",mod="";
    static volatile int done,total;
    static volatile boolean active;
    static boolean vi;
    static final Properties config=new Properties();
    static boolean enabled(String key){return !"0".equals(config.getProperty(key));}
    public void onPreLaunch(){
        FabricLoader l=FabricLoader.getInstance();
        if(l.getEnvironmentType()!=EnvType.CLIENT||l.isModLoaded("mod-loading-screen"))return;
        try{
            var cfg=l.getConfigDir().resolve("archive-essentials.properties");
            if(Files.isRegularFile(cfg))try(var in=Files.newBufferedReader(cfg)){config.load(in);}
            if(!enabled("LOADING")||java.awt.GraphicsEnvironment.isHeadless())return;
            var options=l.getGameDir().resolve("options.txt");
            if(Files.isRegularFile(options))try(var lines=Files.lines(options)){vi=lines.anyMatch(s->s.startsWith("lang:vi"));}
            active=true;stage("Preparing client","Chuẩn bị máy khách");
            Thread client=Thread.currentThread();
            Thread worker=new Thread(()->Splash.open(client),"BTW startup artwork");
            worker.setDaemon(true);worker.start();
            Runtime.getRuntime().addShutdownHook(new Thread(Startup::close,"BTW startup cleanup"));
        }catch(Exception|LinkageError|java.awt.AWTError e){fail(e);}
    }
    static void fail(Throwable e){active=false;Logger.getLogger("BTW Essentials").warning("Startup display unavailable: "+e);}
    public static boolean tracking(){return active;}
    public static void stage(String en,String vn){
        if(!active)return;total=done=0;mod="";activity=vi?vn:en;
    }
    public static void addon(String name,int count){
        if(!active)return;
        activity=vi?"Khởi tạo tiện ích BTW":"Initializing BTW addons";
        mod=name;total=count;
    }
    public static void step(){if(active&&done<total)done++;}
    public static void close(){if(active){active=false;Splash.close();}}
}
