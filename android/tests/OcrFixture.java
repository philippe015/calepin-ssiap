import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
class OcrFixture {
    public static void main(String[] args)throws Exception{
        BufferedImage image=new BufferedImage(1200,600,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        g.setColor(Color.WHITE);g.fillRect(0,0,1200,600);
        g.setColor(Color.BLACK);g.setFont(new Font("SansSerif",Font.BOLD,92));
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.drawString("FORMATION SSIAP",60,180);
        g.setFont(new Font("SansSerif",Font.PLAIN,60));g.drawString("SECURITE INCENDIE",60,320);g.drawString("PREVENTION",60,450);
        g.dispose();ImageIO.write(image,"png",new File(args[0]));
    }
}
