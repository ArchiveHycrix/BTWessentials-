package archive.essentials.skin;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;

public final class SkinFiles {
    public static final List<String> PRESETS=List.of("alex","ari","efe","kai","makena","noor","steve","sunny","zuri");
    private final Path root;
    public SkinFiles(Path base){root=base.resolve("skins");}
    public Path folder(boolean slim)throws IOException {
        Path dir=root.resolve(slim?"slim":"wide");
        if(Files.isSymbolicLink(root)||Files.isSymbolicLink(dir))throw new IOException("Unsafe skin directory");
        return Files.createDirectories(dir);
    }
    public Path resolve(String id)throws IOException {
        if(!id.matches("(wide|slim)/[^/\\\\:\\p{Cntrl}]+(?i:[.]png)"))throw new IOException("Invalid skin filename");
        return folder(id.startsWith("slim/")).resolve(id.substring(5));
    }
    public List<String> list()throws IOException {
        List<String> out=new ArrayList<>();
        for(boolean slim:new boolean[]{false,true}){
            try(var files=Files.list(folder(slim))){
                files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS) &&
                    p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .forEach(p->out.add((slim?"slim/":"wide/")+p.getFileName()));
            }
        }
        out.sort(String.CASE_INSENSITIVE_ORDER);
        for(String preset:PRESETS)out.add("btw/"+preset);
        return out;
    }
    public BufferedImage read(String id)throws IOException{return decode(bytes(resolve(id)));}
    private static byte[] bytes(Path path)throws IOException{
        if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS) || Files.size(path)>2097152)
            throw new IOException("Missing PNG or size exceeds 2 MiB");
        try(var in=Files.newInputStream(path,LinkOption.NOFOLLOW_LINKS)){return in.readNBytes(2097153);}
    }
    public static BufferedImage decode(byte[] data)throws IOException{
        try(var input=new DataInputStream(new ByteArrayInputStream(data))){
            if(data.length>2097152 || input.readLong()!=0x89504e470d0a1a0aL)throw new IOException("Expected a PNG image");
            boolean header=false,end=false;
            CRC32 crc=new CRC32();
            while(input.available()>=12){
                int size=input.readInt(),start=data.length-input.available(),type=input.readInt();
                if(size<0||size>input.available()-4)throw new IOException("Truncated PNG");
                if(!header){
                    if(type!=0x49484452 || size!=13)throw new IOException("Invalid header");
                    var buf=java.nio.ByteBuffer.wrap(data,start+4,8);
                    int w=buf.getInt(),h=buf.getInt();
                    if(w!=64 || h!=64 && h!=32)throw new IOException("Use 64x64 or 64x32 PNG");
                    header=true;
                }else if(type==0x49484452)throw new IOException("Duplicate PNG header");
                crc.reset();crc.update(data,start,size+4);
                input.skipNBytes(size);
                if(input.readInt()!=(int)crc.getValue())throw new IOException("Bad PNG checksum");
                if(type==0x49454e44 && size==0){end=true;break;}
            }
            if(!end||input.available()!=0)throw new IOException("Invalid end of PNG");
        }
        var decoded=ImageIO.read(new ByteArrayInputStream(data));
        if(decoded==null)throw new IOException("PNG decode failed");
        return decoded;
    }
    public String importFile(Path path,boolean slim)throws IOException {
        byte[] raw=bytes(path);
        if(decode(raw).getHeight()==32)slim=false;
        String name=path.getFileName().toString().replaceFirst("(?i)[.]png$","").replaceAll("[^\\p{L}0-9._ -]","_").strip();
        if(name.isBlank())name="skin";
        if(name.length()>80)name=name.substring(0,80);
        Path dir=folder(slim);
        Set<String> used=new HashSet<>();
        for(String id:list()){
            used.add(id.toLowerCase(Locale.ROOT));
            if(!id.startsWith("btw/")){
                Path other=resolve(id);
                if(Files.size(other)==raw.length && Arrays.equals(raw,bytes(other)))return id;
            }
        }
        for(int i=0;i<10000;i++){
            String id=(slim?"slim/":"wide/")+name+(i==0?"":"-"+i)+".png";
            if(used.contains(id.toLowerCase(Locale.ROOT)))continue;
            Path tmp=Files.createTempFile(dir,"skin-",".part");
            try{Files.write(tmp,raw);Files.move(tmp,resolve(id));return id;}
            catch(FileAlreadyExistsException race){continue;}
            finally{Files.deleteIfExists(tmp);}
        }
        throw new IOException("Too many identical names");
    }
}
