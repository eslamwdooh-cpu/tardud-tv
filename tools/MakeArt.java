import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Draws the launcher icon and the Android TV banner. */
public class MakeArt {
    static final Color INK = new Color(0x05, 0x07, 0x0C);
    static final Color CYAN = new Color(0x4F, 0xD6, 0xFF);
    static final Color ICE = new Color(0xA8, 0xEC, 0xFF);

    public static void main(String[] a) throws Exception {
        File dir = new File("/tmp/tardud-app/res/drawable-nodpi");
        dir.mkdirs();
        File tv = new File("/tmp/tardud-app/res/drawable-xhdpi");
        tv.mkdirs();

        BufferedImage icon = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(0x0A, 0x14, 0x20), 512, 512, INK));
        g.fill(new RoundRectangle2D.Float(0, 0, 512, 512, 96, 96));
        g.setStroke(new BasicStroke(10f));
        g.setColor(CYAN);
        g.draw(new Ellipse2D.Float(96, 96, 320, 320));
        g.setFont(new Font("DejaVu Sans", Font.BOLD, 190));
        FontMetrics fm = g.getFontMetrics();
        String t = "ت";
        g.setColor(ICE);
        g.drawString(t, 256 - fm.stringWidth(t) / 2, 256 + (fm.getAscent() - fm.getDescent()) / 2);
        g.dispose();
        ImageIO.write(icon, "png", new File(dir, "ic_launcher.png"));

        BufferedImage banner = new BufferedImage(320, 180, BufferedImage.TYPE_INT_RGB);
        Graphics2D b = banner.createGraphics();
        b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        b.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        b.setPaint(new GradientPaint(0, 0, new Color(0x0A, 0x14, 0x20), 320, 180, INK));
        b.fillRect(0, 0, 320, 180);
        b.setColor(new Color(0x4F, 0xD6, 0xFF, 60));
        b.setStroke(new BasicStroke(2f));
        b.draw(new RoundRectangle2D.Float(8, 8, 304, 164, 18, 18));
        b.setColor(ICE);
        b.setFont(new Font("DejaVu Sans", Font.BOLD, 46));
        FontMetrics bm = b.getFontMetrics();
        String name = "تَرَدُّد";
        b.drawString(name, 160 - bm.stringWidth(name) / 2, 100);
        b.setColor(new Color(0x8C, 0x9B, 0xB0));
        b.setFont(new Font("DejaVu Sans", Font.PLAIN, 15));
        String sub = "IPTV · TV";
        b.drawString(sub, 160 - b.getFontMetrics().stringWidth(sub) / 2, 132);
        b.dispose();
        ImageIO.write(banner, "png", new File(tv, "banner.png"));
        System.out.println("art written");
    }
}
