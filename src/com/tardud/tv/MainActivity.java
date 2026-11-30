package com.tardud.tv;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends Activity {

    private TvView view;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        try {
            Data.load(readAsset("data.txt"));
        } catch (IOException e) {
            Data.load("");
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF05070C);
        view = new TvView(this);
        root.addView(view, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private String readAsset(String name) throws IOException {
        InputStream in = getAssets().open(name);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        return new String(out.toByteArray(), "UTF-8");
    }

    @Override
    public boolean onKeyDown(int code, KeyEvent e) {
        String k = key(code);
        if (k != null) {
            if (k.equals("back") && "home".equals(view.state.screen) && "body".equals(view.state.zone)) {
                return super.onKeyDown(code, e);
            }
            view.handle(k);
            return true;
        }
        return super.onKeyDown(code, e);
    }

    private static String key(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP: return "up";
            case KeyEvent.KEYCODE_DPAD_DOWN: return "down";
            case KeyEvent.KEYCODE_DPAD_LEFT: return "left";
            case KeyEvent.KEYCODE_DPAD_RIGHT: return "right";
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER: return "ok";
            case KeyEvent.KEYCODE_BACK: return "back";
            case KeyEvent.KEYCODE_PROG_YELLOW: return "yellow";
            case KeyEvent.KEYCODE_PROG_RED: return "red";
            case KeyEvent.KEYCODE_PROG_GREEN: return "green";
            case KeyEvent.KEYCODE_PROG_BLUE: return "blue";
            case KeyEvent.KEYCODE_0: case KeyEvent.KEYCODE_NUMPAD_0: return "d0";
            case KeyEvent.KEYCODE_1: case KeyEvent.KEYCODE_NUMPAD_1: return "d1";
            case KeyEvent.KEYCODE_2: case KeyEvent.KEYCODE_NUMPAD_2: return "d2";
            case KeyEvent.KEYCODE_3: case KeyEvent.KEYCODE_NUMPAD_3: return "d3";
            case KeyEvent.KEYCODE_4: case KeyEvent.KEYCODE_NUMPAD_4: return "d4";
            case KeyEvent.KEYCODE_5: case KeyEvent.KEYCODE_NUMPAD_5: return "d5";
            case KeyEvent.KEYCODE_6: case KeyEvent.KEYCODE_NUMPAD_6: return "d6";
            case KeyEvent.KEYCODE_7: case KeyEvent.KEYCODE_NUMPAD_7: return "d7";
            case KeyEvent.KEYCODE_8: case KeyEvent.KEYCODE_NUMPAD_8: return "d8";
            case KeyEvent.KEYCODE_9: case KeyEvent.KEYCODE_NUMPAD_9: return "d9";
            default: return null;
        }
    }

    /** The one view that draws every screen. */
    static final class TvView extends View {
        final Nav.State state = new Nav.State();
        private final AndroidRenderer renderer;
        private final Handler handler = new Handler();
        private String lastError;

        TvView(Context ctx) {
            super(ctx);
            renderer = new AndroidRenderer(null, ctx.getAssets());
            setFocusable(true);
            setFocusableInTouchMode(true);
        }

        void handle(String k) {
            String before = state.screen;
            Nav.step(state, k);
            if ("connecting".equals(state.screen)) {
                state.prog = 0;
                tick();
            }
            if (!before.equals(state.screen)) invalidate();
            else invalidate();
        }

        private final Runnable ticker = new Runnable() {
            public void run() {
                if (!"connecting".equals(state.screen)) return;
                state.prog += 7;
                if (state.prog >= 100) {
                    state.prog = 100;
                    invalidate();
                    handler.postDelayed(new Runnable() {
                        public void run() {
                            state.screen = "home";
                            state.tab = 0;
                            state.zone = "body";
                            invalidate();
                        }
                    }, 260);
                    return;
                }
                invalidate();
                handler.postDelayed(this, 90);
            }
        };

        private void tick() {
            handler.removeCallbacks(ticker);
            handler.postDelayed(ticker, 90);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            int save = canvas.save();
            float sc = Math.min(w / (float) Ui.W, h / (float) Ui.H);
            canvas.translate((w - Ui.W * sc) / 2f, (h - Ui.H * sc) / 2f);
            canvas.scale(sc, sc);
            canvas.clipRect(0, 0, Ui.W, Ui.H);
            renderer.setCanvas(canvas);
            try {
                Ui.draw(renderer, state);
            } catch (Throwable t) {
                lastError = t.getClass().getSimpleName() + ": " + t.getMessage();
                canvas.drawColor(0xFF05070C);
                android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                p.setColor(0xFFFF4D5E);
                p.setTextSize(28);
                canvas.drawText("screen=" + state.screen, 60, 80, p);
                canvas.drawText("err=" + lastError, 60, 130, p);
            }
            canvas.restoreToCount(save);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            requestFocus();
        }
    }
}
