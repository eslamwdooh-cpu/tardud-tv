package com.tardud.tv;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.imageio.ImageIO;

/** Java2D Renderer used only by the desktop preview (same layout code as the APK). */
public final class AwtRenderer implements Renderer {

    private final Graphics2D g;
    private final FontRenderContext frc;
    private final HashMap<String, BufferedImage> cache = new HashMap<String, BufferedImage>();
    private final List<AffineTransform> tx = new ArrayList<AffineTransform>();
    private final List<Shape> clips = new ArrayList<Shape>();

    public AwtRenderer(Graphics2D g) {
        this.g = g;
        this.frc = g.getFontRenderContext();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public void save() {
        tx.add(g.getTransform());
        clips.add(g.getClip());
    }

    public void restore() {
        if (tx.isEmpty()) return;
        g.setTransform(tx.remove(tx.size() - 1));
        g.setClip(clips.remove(clips.size() - 1));
    }

    public void clipRect(float x, float y, float w, float h) {
        save();
        g.clip(new Rectangle2D.Float(x, y, w, h));
    }

    public void clipRound(float x, float y, float w, float h, float r) {
        save();
        g.clip(new RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2));
    }

    public void rect(float x, float y, float w, float h, int color) {
        g.setColor(new Color(color, true));
        g.fill(new Rectangle2D.Float(x, y, w, h));
    }

    public void roundRect(float x, float y, float w, float h, float r, int color) {
        if ((color >>> 24) == 0) return;
        g.setColor(new Color(color, true));
        g.fill(new RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2));
    }

    public void strokeRound(float x, float y, float w, float h, float r, float sw, int color) {
        g.setColor(new Color(color, true));
        g.setStroke(new BasicStroke(sw));
        g.draw(new RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2));
    }

    public void circle(float cx, float cy, float rad, int color) {
        if ((color >>> 24) == 0) return;
        g.setColor(new Color(color, true));
        g.fill(new java.awt.geom.Ellipse2D.Float(cx - rad, cy - rad, rad * 2, rad * 2));
    }

    public void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        if ((color >>> 24) == 0) return;
        g.setColor(new Color(color, true));
        g.fill(new java.awt.Polygon(new int[]{(int) x1, (int) x2, (int) x3},
                new int[]{(int) y1, (int) y2, (int) y3}, 3));
    }

    public void star(float cx, float cy, float rad, int color) {
        if ((color >>> 24) == 0) return;
        int[] xs = new int[10], ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double rr = (i % 2 == 0) ? rad : rad * 0.44;
            xs[i] = (int) Math.round(cx + rr * Math.cos(ang));
            ys[i] = (int) Math.round(cy + rr * Math.sin(ang));
        }
        g.setColor(new Color(color, true));
        g.fill(new java.awt.Polygon(xs, ys, 10));
    }

    public void gradient(float x, float y, float w, float h, int c1, int c2, boolean horizontal) {
        g.setPaint(new GradientPaint(x, y, new Color(c1, true),
                horizontal ? x + w : x, horizontal ? y : y + h, new Color(c2, true)));
        g.fill(new Rectangle2D.Float(x, y, w, h));
    }

    public void image(String name, float x, float y, float w, float h, float alpha) {
        BufferedImage img = img(name);
        if (img == null) { rect(x, y, w, h, 0xFF101A26); return; }
        double scale = Math.max(w / img.getWidth(), h / img.getHeight());
        int sw = (int) (w / scale), sh = (int) (h / scale);
        int sx = (img.getWidth() - sw) / 2, sy = (img.getHeight() - sh) / 2;
        java.awt.Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        g.drawImage(img, (int) x, (int) y, (int) (x + w), (int) (y + h), sx, sy, sx + sw, sy + sh, null);
        g.setComposite(old);
    }

    private BufferedImage img(String name) {
        BufferedImage b = cache.get(name);
        if (b != null) return b;
        try {
            java.io.InputStream in = AwtRenderer.class.getResourceAsStream("/photos/" + name + ".jpg");
            if (in != null) {
                b = ImageIO.read(in);
                in.close();
            } else {
                b = ImageIO.read(new File("/tmp/tardud-src/src/photos/" + name + ".jpg"));
            }
        } catch (Exception e) {
            b = null;
        }
        if (b != null) cache.put(name, b);
        return b;
    }

    private static boolean arabic(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x0600 && c <= 0x06FF) return true;
        }
        return false;
    }

    private static final Font PLEX_REG = plex("IBMPlexSansArabic-Regular.ttf");
    private static final Font PLEX_BOLD = plex("IBMPlexSansArabic-SemiBold.ttf");

    private static Font plex(String file) {
        try {
            java.io.InputStream in = AwtRenderer.class.getResourceAsStream("/fonts/" + file);
            if (in != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, in);
                in.close();
                return f;
            }
            File f2 = new File("/tmp/tardud-app/assets/fonts/" + file);
            if (f2.exists()) return Font.createFont(Font.TRUETYPE_FONT, f2);
        } catch (Exception e) {
            // fall through to the system font
        }
        return null;
    }

    private Font font(String s, float size, boolean bold) {
        Font base = bold ? PLEX_BOLD : PLEX_REG;
        if (base == null) base = new Font("DejaVu Sans", bold ? Font.BOLD : Font.PLAIN, 12);
        return base.deriveFont(size);
    }

    public void text(String s, float x, float y, float size, int color, int align, boolean bold) {
        if (s == null || s.length() == 0) return;
        TextLayout tl = new TextLayout(s, font(s, size, bold), frc);
        float w = (float) tl.getAdvance();
        float dx = align == 1 ? x - w / 2 : align == 2 ? x - w : x;
        g.setColor(new Color(color, true));
        tl.draw(g, dx, y);
    }

    public float textWidth(String s, float size, boolean bold) {
        return (float) new TextLayout(s, font(s, size, bold), frc).getAdvance();
    }

    public float ascent(float size) {
        LineMetrics lm = font("ا", size, false).getLineMetrics("ا", frc);
        return lm.getAscent();
    }

    public float descent(float size) {
        return font("ا", size, false).getLineMetrics("ا", frc).getDescent();
    }
}
