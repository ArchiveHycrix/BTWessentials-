package archive.essentials;

import archive.essentials.notes.*;
import archive.essentials.skin.SkinFiles;
import static archive.essentials.Settings.Opt.*;
import java.util.*;
import java.nio.file.*;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

final class QualityChecks {
    private static void expect(boolean valid,String label){
        if(!valid)throw new AssertionError(label);
    }
    private static byte[] png(int w,int h,int argb)throws Exception {
        BufferedImage data=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        data.setRGB(4,4,argb);
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        ImageIO.write(data,"png",bytes);
        return bytes.toByteArray();
    }
    private static void reject(byte[] input)throws IOException {
        try{SkinFiles.decode(input);throw new AssertionError("invalid PNG accepted");}
        catch(IOException expected){}
    }
    public static void run()throws Exception {
        Path root=Files.createTempDirectory("btw-qol-");
        try{
            Path cfg=root.resolve("config.properties");
            Files.writeString(cfg,"brightness=61\ncoordinates=false\nautoJump=true\nmobSounds=false\nautoDownload=false\nother=keep\nSCALE=500\nPOSITION=oops\n");
            Settings prefs=new Settings();prefs.load(cfg);
            expect(prefs.brightness()==61 && prefs.on(Settings.Option.JUMP) && !prefs.on(Settings.Option.COORDS),"legacy settings");
            expect(!prefs.on(Settings.Option.MOB_SOUNDS) && !prefs.on(Settings.Option.AUTO_DOWNLOAD),"old audio choices");
            expect(prefs.get(SCALE)==100 && prefs.get(POSITION)==0 && prefs.get(SNEAK_KEY)==-1,"invalid new options");
            expect(Files.exists(root.resolve("config.properties.pre120")),"migration backup");
            for(var o:Settings.Opt.values())prefs.set(o,o.max);
            prefs.skin="slim/Mẫu.png";prefs.save();
            Settings back=new Settings();back.load(cfg);
            for(var o:Settings.Opt.values())expect(back.get(o)==o.max,"round trip "+o);
            expect(back.skin.equals(prefs.skin) && Files.readString(cfg).contains("other=keep"),"preserve skin and unrelated properties");

            SkinFiles files=new SkinFiles(root);
            Path in=root.resolve("Mẫu.png");
            Files.write(in,png(64,64,0x673427ab));
            String id=files.importFile(in,true);
            expect(id.equals("slim/Mẫu.png") && files.read(id).getRGB(4,4)==0x673427ab,"slim and transparency");
            expect(files.importFile(in,false).equals(id),"duplicate content");
            Files.write(in,png(64,64,0x99001122));
            expect(files.importFile(in,true).endsWith("-1.png"),"filename conflict");
            Files.write(in,png(64,32,0xff1234ab));
            expect(files.importFile(in,true).startsWith("wide/"),"legacy");
            byte[] damaged=png(64,64,0);damaged[44]^=3;reject(damaged);
            reject(png(32,32,0));reject(new byte[]{0,1,2,3});reject(Arrays.copyOf(damaged,35));
            try{files.resolve("slim/../bad.png");throw new AssertionError("unsafe file");}catch(IOException ok){}

            Notebook global=new Notebook(root.resolve("notes"),null);
            Notebook world=new Notebook(root.resolve("notes"),"world/a");
            Notebook other=new Notebook(root.resolve("notes"),"world/b");
            var note=new Notebook.Note(UUID.randomUUID(),"Mỏ sắt","Hầm mỏ\nĐường về nhà\nX: -10\n");
            world.save(note);expect(world.list().equals(List.of(note)) && other.list().isEmpty() && global.list().isEmpty(),"UTF-8 scope");
            world.save(new Notebook.Note(note.id(),"Changed","changed"));
            Files.writeString(world.file(note.id()),"bad");
            expect(world.list().equals(List.of(note)) && world.recovered==1,"recover previous version");
            world.save(note);world.delete(note.id());expect(world.list().isEmpty(),"delete backup and primary");
            var e=new Editor();e.layout(5,2,c->1);e.set("12345abc\nxyz");
            expect(e.lines.size()==3,"wrap");e.move(3,false);e.move(8,true);expect(e.selected().equals("45abc"),"multiline selection");
            e.replace(" Chào\r\n");expect(e.text.equals("123 Chào\n\nxyz"),"paste");
            e.move(e.text.length(),false);expect(e.scroll>0,"scroll");e.vertical(-1,false);
            e.set("Hello 👋");e.move(e.text.length(),false);expect(e.step(-1,false)==6,"code point navigation");
            System.out.println("Passed migration, skin validation, editor, UTF-8 scopes and recovery checks.");
        }finally{
            try(var all=Files.walk(root)){for(Path f:all.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}
        }
    }
}
