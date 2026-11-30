package com.tardud.tv;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Desktop harness: runs the app's real layout code and writes PNG screens. */
public final class Preview {

    static Nav.State s = new Nav.State();

    static void keys(String... ks) {
        for (String k : ks) Nav.step(s, k);
    }

    static void shot(String name) throws Exception {
        BufferedImage img = new BufferedImage(Ui.W, Ui.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Ui.draw(new AwtRenderer(g), s);
        g.dispose();
        File f = new File("/tmp/tardud-app/shots/" + name + ".png");
        f.getParentFile().mkdirs();
        ImageIO.write(img, "png", f);
        System.out.println("wrote " + f + "  screen=" + s.screen + " lvl=" + s.lvl + " mi=" + s.mi);
    }

    static void type(String text) {
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            if (ch.equals(" ")) { s.kb = Data.KEYS.size(); Nav.step(s, "ok"); continue; }
            int idx = Data.KEYS.indexOf(ch);
            if (idx < 0) continue;
            s.kb = idx;
            Nav.step(s, "ok");
        }
    }

    public static void main(String[] args) throws Exception {
        String data = new String(java.nio.file.Files.readAllBytes(
                new File("/tmp/tardud-app/assets/data.txt").toPath()), "UTF-8");
        Data.load(data);
        System.out.println("channels=" + Data.CH.size() + " movies=" + Data.MOVIES.size()
                + " series=" + Data.SERIES.size() + " movieCats=" + Data.MOVIE_CATS.size()
                + " seriesCats=" + Data.SERIES_CATS.size() + " keys=" + Data.KEYS.size());
        for (Data.Cat c : Data.MOVIE_CATS) System.out.println("  cat " + c.name + " -> " + c.items.size());
        for (Data.Cat c : Data.SERIES_CATS) System.out.println("  cat " + c.name + " -> " + c.items.size());

        // 1. setup
        shot("01-setup");

        // 2. home (after connecting)
        keys("ok");
        s.screen = "home"; s.tab = 0; s.zone = "body"; s.ci = 0;
        shot("02-home");

        // 3. channels list
        keys("down");
        shot("03-channels");
        keys("left", "left");
        shot("04-channels-filter");

        // 4. browse: movies -> section picker
        s.screen = "home"; s.zone = "tabs"; s.tab = 0;
        keys("left", "down");
        shot("05-movie-sections");

        // 5. section grid, item 17
        keys("ok");
        for (int i = 0; i < 17; i++) keys("left");
        shot("06-section-grid");

        // 6. in-section search
        keys("yellow");
        type("الفيل");
        shot("07-section-search");

        // 7. details from search
        s.kzone = "res"; s.ridx = 0;
        shot("08-section-search-focus");
        keys("ok");
        shot("09-details");

        // 8. player
        keys("ok");
        shot("10-player");
        keys("ok");
        shot("11-player-paused");

        // 9. series sections + series details
        s = new Nav.State();
        s.screen = "home"; s.zone = "tabs"; s.tab = 0;
        keys("left", "left", "down");
        shot("12-series-sections");
        keys("ok");
        for (int i = 0; i < 4; i++) keys("left");
        shot("13-series-grid");
        keys("ok");
        shot("14-series-details");

        // 10. global search
        s = new Nav.State();
        s.screen = "home"; s.zone = "tabs"; s.tab = 0;
        keys("left", "left", "left", "left", "down");
        type("الفيل");
        shot("15-global-search");
    }

    private Preview() {}
}
