import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

class CometeFixture {
    public static void main(String[] args) throws Exception {
        BufferedImage image=new BufferedImage(1400,650,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        try{
            g.setColor(Color.WHITE);g.fillRect(0,0,image.getWidth(),image.getHeight());
            g.setColor(Color.BLACK);g.setFont(new Font("SansSerif",Font.BOLD,64));
            g.drawString("PLANNING",80,125);
            g.drawString("03/12/2040   07:00 - 19:00",80,280);
            g.drawString("06/12/2040   19:00 - 07:00",80,430);
        }finally{g.dispose();}
        ImageIO.write(image,"png",new File(args[0]));
    }
}
