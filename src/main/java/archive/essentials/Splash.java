package archive.essentials;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import static archive.essentials.Startup.*;
final class Splash extends JPanel {
    private static JFrame frame;
    private static Timer timer;
    private BufferedImage scene;
    private int slide;
    private static BufferedImage image(String name)throws Exception{
        try(var in=Splash.class.getResourceAsStream("/assets/archive_essentials/"+name+".png")){
            return ImageIO.read(in);
        }
    }
    static void open(Thread client){
        try{
            var art=image("workshop");var icons=new java.util.ArrayList<Image>();
            for(int n:new int[]{16,24,32,48,64})icons.add(image("wolf"+n));
            if(active)SwingUtilities.invokeLater(()->{
                if(!active)return;
                try{
                    GraphicsConfiguration cfg=MouseInfo.getPointerInfo().getDevice().getDefaultConfiguration();
                    Rectangle r=cfg.getBounds();Insets i=Toolkit.getDefaultToolkit().getScreenInsets(cfg);
                    int w=Math.min(960,Math.min(r.width-i.left-i.right-36,(r.height-i.top-i.bottom-80)*16/9));
                    if(w<=0){active=false;return;}
                    Splash panel=new Splash();panel.scene=art;panel.setPreferredSize(new Dimension(w,w*9/16));
                    frame=new JFrame("Better Than Wolves Deluxe",cfg);frame.setIconImages(icons);
                    frame.setResizable(false);frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                    frame.setContentPane(panel);frame.pack();
                    frame.setLocation(r.x+(r.width-frame.getWidth())/2,r.y+(r.height-frame.getHeight())/2);
                    timer=new Timer(50,e->{
                        if(!client.isAlive()||!active){active=false;dispose();return;}
                        panel.slide=(panel.slide+9)%1160;
                        panel.repaint(0,Math.max(0,panel.getHeight()-76),panel.getWidth(),76);
                    });
                    timer.start();frame.setVisible(true);
                }catch(Exception|LinkageError|AWTError e){dispose();fail(e);}
            });
        }catch(Exception|LinkageError|AWTError e){fail(e);}
    }
    private static void dispose(){
        if(timer!=null){timer.stop();timer=null;}
        if(frame!=null){frame.dispose();frame=null;}
    }
    static void close(){SwingUtilities.invokeLater(Splash::dispose);}
    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D t=(Graphics2D)g.create();
        try{
            t.scale(getWidth()/960d,getHeight()/540d);t.drawImage(scene,0,0,960,540,null);
            t.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            t.setFont(new Font("Dialog",Font.BOLD,16));int n=total,j=Math.min(done,n);
            String label=activity+(!mod.isEmpty()&&enabled("ACTIVITY")?"  ·  "+mod:"");
            String count=n<=0?"":(enabled("COUNTS")?j+" / "+n:"")+(enabled("PERCENT")?"    "+(100*j/n)+"%":"");
            t.setColor(new Color(29,14,8,210));t.fillRect(28,470,904,55);
            int end=914-t.getFontMetrics().stringWidth(count);
            if(t.getFontMetrics().stringWidth(label)>end-56){
                while(!label.isEmpty()&&t.getFontMetrics().stringWidth(label)>end-80)label=label.substring(0,label.length()-1);
                label+="…";
            }
            for(int a=1;a>=0;a--){t.setColor(a>0?Color.BLACK:Color.WHITE);t.drawString(label,46+a,494+a);t.drawString(count,end+a,494+a);}
            if(enabled("BAR")){
                t.setColor(new Color(0xad7438));t.fillRect(46,503,868,11);
                t.setColor(new Color(0x251609));t.fillRect(47,504,866,9);
                t.clipRect(48,505,864,7);t.setPaint(new GradientPaint(0,505,new Color(0xffdb77),0,512,new Color(0xbd661d)));
                t.fillRect(n==0?slide-145:48,505,n==0?190:864*j/n,7);
            }
        }finally{t.dispose();}
    }
}
