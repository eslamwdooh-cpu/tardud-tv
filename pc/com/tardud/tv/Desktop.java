package com.tardud.tv;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Desktop (PC) build of the same app: same Nav, same Ui, keyboard driven. */
public final class Desktop {

    static final Nav.State state = new Nav.State();

    public static void main(String[] args) throws Exception {
        final String[] argv = args;
        Data.load(new String(read("/data.txt"), "UTF-8"));
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                final JFrame f = new JFrame("تردد");
                final Panel p = new Panel();
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                f.setBackground(Color.BLACK);
                f.add(p);
                f.setSize(1280, 720);
                f.setLocationRelativeTo(null);
                if (argv.length > 0) {
                    state.screen = "home";
                    state.tab = 0;
                    state.zone = "body";
                    for (int i = 1; i < argv.length; i++) Nav.step(state, argv[i]);
                }
                f.setVisible(true);
                p.requestFocusInWindow();

                p.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent e) {
                        String k = key(e.getKeyCode());
                        if (k == null) return;
                        if (k.equals("back") && "home".equals(state.screen) && "body".equals(state.zone)) {
                            f.dispose();
                            System.exit(0);
                        }
                        Nav.step(state, k);
                        if ("connecting".equals(state.screen) && !p.connecting) {
                            p.connecting = true;
                            p.timer.start();
                        }
                        p.repaint();
                    }
                });

                p.timer = new Timer(80, new java.awt.event.ActionListener() {
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        if (!"connecting".equals(state.screen)) {
                            p.timer.stop();
                            p.connecting = false;
                            return;
                        }
                        state.prog += 7;
                        if (state.prog >= 100) {
                            state.prog = 100;
                            p.timer.stop();
                            p.connecting = false;
                            state.screen = "home";
                            state.tab = 0;
                            state.zone = "body";
                        }
                        p.repaint();
                    }
                });
            }
        });
    }

    static String key(int code) {
        switch (code) {
            case KeyEvent.VK_UP: return "up";
            case KeyEvent.VK_DOWN: return "down";
            case KeyEvent.VK_LEFT: return "left";
            case KeyEvent.VK_RIGHT: return "right";
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE: return "ok";
            case KeyEvent.VK_ESCAPE:
            case KeyEvent.VK_BACK_SPACE: return "back";
            case KeyEvent.VK_Y: return "yellow";
            case KeyEvent.VK_0: return "d0";
            case KeyEvent.VK_1: return "d1";
            case KeyEvent.VK_2: return "d2";
            case KeyEvent.VK_3: return "d3";
            case KeyEvent.VK_4: return "d4";
            case KeyEvent.VK_5: return "d5";
            case KeyEvent.VK_6: return "d6";
            case KeyEvent.VK_7: return "d7";
            case KeyEvent.VK_8: return "d8";
            case KeyEvent.VK_9: return "d9";
            default: return null;
        }
    }

    static final class Panel extends JPanel {
        Timer timer;
        boolean connecting;

        Panel() {
            setBackground(Color.BLACK);
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            int w = getWidth(), h = getHeight();
            double sc = Math.min(w / (double) Ui.W, h / (double) Ui.H);
            g.translate((w - Ui.W * sc) / 2, (h - Ui.H * sc) / 2);
            g.scale(sc, sc);
            g.clipRect(0, 0, Ui.W, Ui.H);
            try {
                Ui.draw(new AwtRenderer(g), state);
            } catch (Throwable t) {
                g.setColor(Color.RED);
                g.drawString("screen=" + state.screen + " err=" + t, 60, 60);
            }
        }
    }

    static byte[] read(String res) throws Exception {
        InputStream in = Desktop.class.getResourceAsStream(res);
        if (in == null) throw new IllegalStateException("missing resource " + res);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        return out.toByteArray();
    }

    private Desktop() {}
}
