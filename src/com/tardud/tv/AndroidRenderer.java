package com.tardud.tv;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/** Canvas-backed Renderer. */
public final class AndroidRenderer implements Renderer {

    private Canvas c;
    private final AssetManager assets;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bmp = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect src = new Rect();
    private final RectF dst = new RectF();
    private final Path path = new Path();
    private final HashMap<String, Bitmap> cache = new HashMap<String, Bitmap>();
    private final Typeface regular;
    private final Typeface boldTf;

    public void setCanvas(Canvas canvas) { this.c = canvas; }

    public AndroidRenderer(Canvas c, AssetManager assets) {
        this.c = c;
        this.assets = assets;
        stroke.setStyle(Paint.Style.STROKE);
        Typeface r = null, b = null;
        try {
            r = Typeface.createFromAsset(assets, "fonts/IBMPlexSansArabic-Regular.ttf");
            b = Typeface.createFromAsset(assets, "fonts/IBMPlexSansArabic-SemiBold.ttf");
        } catch (Throwable t) {
            r = null;
            b = null;
        }
        this.regular = r != null ? r : Typeface.create("sans-serif", Typeface.NORMAL);
        this.boldTf = b != null ? b : Typeface.create("sans-serif", Typeface.BOLD);
    }

    public void save() { c.save(); }
    public void restore() { c.restore(); }

    public void clipRect(float x, float y, float w, float h) { c.save(); c.clipRect(x, y, x + w, y + h); }

    public void clipRound(float x, float y, float w, float h, float r) {
        c.save();
        path.reset();
        path.addRoundRect(new RectF(x, y, x + w, y + h), r, r, Path.Direction.CW);
        c.clipPath(path);
    }

    public void rect(float x, float y, float w, float h, int color) {
        fill.setColor(color);
        fill.setShader(null);
        c.drawRect(x, y, x + w, y + h, fill);
    }

    public void roundRect(float x, float y, float w, float h, float r, int color) {
        fill.setColor(color);
        fill.setShader(null);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), r, r, fill);
    }

    public void strokeRound(float x, float y, float w, float h, float r, float sw, int color) {
        stroke.setColor(color);
        stroke.setStrokeWidth(sw);
        c.drawRoundRect(new RectF(x + sw / 2, y + sw / 2, x + w - sw / 2, y + h - sw / 2), r, r, stroke);
    }

    public void circle(float cx, float cy, float rad, int color) {
        fill.setColor(color);
        fill.setShader(null);
        c.drawCircle(cx, cy, rad, fill);
    }

    public void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        if ((color >>> 24) == 0) return;
        fill.setColor(color);
        fill.setShader(null);
        path.reset();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.lineTo(x3, y3);
        path.close();
        c.drawPath(path, fill);
    }

    public void star(float cx, float cy, float rad, int color) {
        if ((color >>> 24) == 0) return;
        fill.setColor(color);
        fill.setShader(null);
        path.reset();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double rr = (i % 2 == 0) ? rad : rad * 0.44;
            float px = (float) (cx + rr * Math.cos(ang));
            float py = (float) (cy + rr * Math.sin(ang));
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.close();
        c.drawPath(path, fill);
    }

    public void gradient(float x, float y, float w, float h, int c1, int c2, boolean horizontal) {
        fill.setShader(new LinearGradient(x, y, horizontal ? x + w : x, horizontal ? y : y + h,
                c1, c2, Shader.TileMode.CLAMP));
        c.drawRect(x, y, x + w, y + h, fill);
        fill.setShader(null);
    }

    public void image(String name, float x, float y, float w, float h, float alpha) {
        Bitmap b = bitmap(name);
        if (b == null) { rect(x, y, w, h, 0xFF101A26); return; }
        float scale = Math.max(w / b.getWidth(), h / b.getHeight());
        float sw = w / scale, sh = h / scale;
        src.set((int) ((b.getWidth() - sw) / 2), (int) ((b.getHeight() - sh) / 2),
                (int) ((b.getWidth() - sw) / 2 + sw), (int) ((b.getHeight() - sh) / 2 + sh));
        dst.set(x, y, x + w, y + h);
        bmp.setAlpha((int) (alpha * 255));
        c.drawBitmap(b, src, dst, bmp);
    }

    private Bitmap bitmap(String name) {
        Bitmap b = cache.get(name);
        if (b != null) return b;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 2;
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            InputStream in = assets.open("photos/" + name + ".jpg");
            b = BitmapFactory.decodeStream(in, null, o);
            in.close();
        } catch (IOException e) {
            b = null;
        } catch (OutOfMemoryError e) {
            b = null;
        }
        if (b != null) {
            if (cache.size() > 24) cache.clear();
            cache.put(name, b);
        }
        return b;
    }

    public void text(String s, float x, float y, float size, int color, int align, boolean bold) {
        if (s == null || s.length() == 0) return;
        fill.setShader(null);
        fill.setColor(color);
        fill.setTextSize(size);
        fill.setTypeface(bold ? boldTf : regular);
        fill.setTextAlign(align == 1 ? Paint.Align.CENTER : align == 2 ? Paint.Align.RIGHT : Paint.Align.LEFT);
        c.drawText(s, x, y, fill);
    }

    public float textWidth(String s, float size, boolean bold) {
        fill.setTextSize(size);
        fill.setTypeface(bold ? boldTf : regular);
        return fill.measureText(s);
    }

    public float ascent(float size) {
        fill.setTextSize(size);
        return -fill.getFontMetrics().ascent;
    }

    public float descent(float size) {
        fill.setTextSize(size);
        return fill.getFontMetrics().descent;
    }
}
