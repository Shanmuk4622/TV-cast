import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
class Brand {
    public static void main(String[] args)throws Exception {
        for(boolean tv:new boolean[]{false,true}) {
            BufferedImage img=new BufferedImage(tv?320:192,tv?180:192,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0,0,new Color(0x183650),220,170,new Color(0x081420)));
            g.fillRect(0,0,320,192);
            if(tv){g.translate(107,2);g.scale(.55,.55);}
            g.setStroke(new BasicStroke(10,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0x68ebc6));g.drawRoundRect(34,48,124,83,16,16);
            g.drawLine(79,147,113,147);g.setColor(Color.WHITE);
            g.fillPolygon(new int[]{83,83,117},new int[]{69,111,90},3);
            if(tv){
                g.setTransform(new java.awt.geom.AffineTransform());
                g.setFont(new Font("SansSerif",Font.BOLD,33));
                String title="DirectCast TV";
                g.drawString(title,(320-g.getFontMetrics().stringWidth(title))/2,139);
            }
            g.dispose();
            File f=new File(tv?"tv/src/main/res/drawable-xhdpi/banner.png":"platform/res/drawable-xhdpi/icon.png");
            f.getParentFile().mkdirs();ImageIO.write(img,"png",f);
        }
    }
}
