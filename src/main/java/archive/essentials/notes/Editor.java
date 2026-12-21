package archive.essentials.notes;
import java.util.*;
import java.util.function.IntUnaryOperator;

public final class Editor {
    public String text="";
    public int cursor,anchor,scroll;
    private int width=1,rows=1;
    private IntUnaryOperator advance=c->1;
    public record Row(int start,int end,String value){}
    public final List<Row> lines=new ArrayList<>();
    public void layout(int w,int visible,IntUnaryOperator measure){
        width=w;rows=visible;advance=measure;wrap();
    }
    public void set(String value){
        text=value;cursor=anchor=scroll=0;wrap();
    }
    private void wrap(){
        lines.clear();
        int start=0,pixels=0;
        for(int i=0;i<text.length();i++){
            char c=text.charAt(i);
            if(c=='\n'){add(start,i);start=i+1;pixels=0;continue;}
            int size=Math.max(1,advance.applyAsInt(c));
            if(pixels+size>width && i>start){add(start,i);start=i;pixels=0;}
            pixels+=size;
        }
        add(start,text.length());reveal();
    }
    private void add(int from,int to){lines.add(new Row(from,to,text.substring(from,to)));}
    public int first(){return Math.min(cursor,anchor);}
    public int last(){return Math.max(cursor,anchor);}
    public String selected(){return text.substring(first(),last());}
    public void move(int pos,boolean extend){
        cursor=Math.max(0,Math.min(text.length(),pos));
        if(!extend)anchor=cursor;
        reveal();
    }
    public void replace(String value){
        value=value.replace("\r\n","\n").replace('\r','\n').replace("\t","    ").replace("§","").replace("\u0000","");
        int n=Math.min(value.length(),Notebook.LIMIT-text.length()+last()-first());
        int at=first();
        if(n>0 && Character.isHighSurrogate(value.charAt(n-1)))n--;
        text=text.substring(0,at)+value.substring(0,n)+text.substring(last());
        cursor=anchor=at+n;wrap();
    }
    public int line(){
        int lo=0,hi=lines.size()-1;
        while(lo<hi){int mid=(lo+hi+1)/2;if(lines.get(mid).start()<=cursor)lo=mid;else hi=mid-1;}
        return lo;
    }
    public void scrollBy(int n){scroll=Math.min(Math.max(0,lines.size()-rows),Math.max(0,scroll+n));}
    public void reveal(){scroll=Math.min(scroll,line());scroll=Math.max(scroll,line()-rows+1);scrollBy(0);}
    public int offset(Row row,int pos){
        int size=0;
        for(int i=row.start();i<Math.min(row.end(),pos);i++)size+=Math.max(1,advance.applyAsInt(text.charAt(i)));
        return size;
    }
    public int find(int row,int x){
        Row l=lines.get(Math.max(0,Math.min(row,lines.size()-1)));int px=0;
        for(int i=l.start();i<l.end();i++){
            int next=Math.max(1,advance.applyAsInt(text.charAt(i)));
            if(x<px+(next+1)/2)return i;
            px+=next;
        }
        return l.end();
    }
    public void vertical(int count,boolean shift){
        int r=line();move(find(r+count,offset(lines.get(r),cursor)),shift);
    }
    public int step(int direction,boolean word){
        int i=cursor;
        if(!word){
            if(direction<0 && i>0 || direction>0 && i<text.length())return text.offsetByCodePoints(i,direction);
        }else if(direction<0){
            while(i>0&&Character.isWhitespace(text.charAt(i-1)))i--;
            while(i>0&&!Character.isWhitespace(text.charAt(i-1)))i--;
        }else{
            while(i<text.length()&&!Character.isWhitespace(text.charAt(i)))i++;
            while(i<text.length()&&Character.isWhitespace(text.charAt(i)))i++;
        }
        return i;
    }
}
