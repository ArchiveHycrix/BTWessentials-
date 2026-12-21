package archive.essentials.notes;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import java.util.logging.Logger;
import java.util.zip.CRC32;

public final class Notebook {
    public static final int LIMIT=65536;
    private static final Logger LOG=Logger.getLogger("BTW Essentials Notes");
    private final Path dir;
    public int recovered,unreadable;
    public record Note(UUID id,String title,String body){}
    public Notebook(Path root,String world)throws IOException{
        dir=world==null?root.resolve("global"):root.resolve("worlds").resolve(UUID.nameUUIDFromBytes(world.getBytes(StandardCharsets.UTF_8)).toString());
        Files.createDirectories(dir);
    }
    public Path file(UUID id){return dir.resolve(id+".txt");}
    private Path backup(UUID id){return dir.resolve(id+".bak");}
    private static String checksum(String text){
        CRC32 hash=new CRC32();hash.update(text.getBytes(StandardCharsets.UTF_8));return Long.toHexString(hash.getValue());
    }
    private Note read(Path path,UUID id)throws IOException{
        if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||Files.size(path)>300000)throw new IOException("Unreadable note");
        String[] parts=Files.readString(path,StandardCharsets.UTF_8).split("\n",3);
        if(parts.length!=3||parts[1].length()>80||parts[2].length()>LIMIT||
           !parts[0].equals("BTW1 "+checksum(parts[1]+"\n"+parts[2])))throw new IOException("Invalid note checksum");
        return new Note(id,parts[1],parts[2]);
    }
    public List<Note> list()throws IOException{
        List<Note> result=new ArrayList<>();Set<UUID> ids=new LinkedHashSet<>();recovered=unreadable=0;
        try(var paths=Files.list(dir)){
            for(var path:paths.sorted().toList()){
                String name=path.getFileName().toString();
                if(name.matches("[0-9a-f-]{36}[.](txt|bak)")){
                    try{ids.add(UUID.fromString(name.substring(0,36)));}catch(IllegalArgumentException ignored){}
                }
            }
        }
        for(UUID id:ids){
            try{result.add(read(file(id),id));}
            catch(IOException bad){
                try{result.add(read(backup(id),id));recovered++;}
                catch(IOException missing){unreadable++;}
            }
        }
        result.sort(Comparator.comparing(Note::title,String.CASE_INSENSITIVE_ORDER));
        LOG.info("Notes loaded="+result.size()+", recovered="+recovered+", skipped="+unreadable);
        return result;
    }
    public static void write(Path dest,String text)throws IOException{
        Path tmp=Files.createTempFile(dest.getParent(),"note-",".part");
        try{
            Files.writeString(tmp,text,StandardCharsets.UTF_8);
            try{Files.move(tmp,dest,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ex){Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
    public void save(Note note)throws IOException{
        if(note.title().length()>80||note.title().contains("\n")||note.title().contains("\r")||note.body().length()>LIMIT)
            throw new IOException("Note exceeds limits");
        UUID id=note.id();Path dest=file(id);
        String data=note.title()+"\n"+note.body();
        String content="BTW1 "+checksum(data)+"\n"+data;
        if(Files.exists(dest)){
            boolean good=true;
            try{read(dest,id);}catch(IOException invalid){good=false;}
            if(good)write(backup(id),Files.readString(dest,StandardCharsets.UTF_8));
            else Files.move(dest,dir.resolve(id+"-"+System.nanoTime()+".damaged"));
        }else if(!Files.exists(backup(id)))write(backup(id),content);
        write(dest,content);LOG.fine("Saved local note");
    }
    public void delete(UUID id)throws IOException{Files.deleteIfExists(backup(id));Files.deleteIfExists(file(id));}
}
