package com.tardud.tv;

import java.util.ArrayList;
import java.util.List;

/** Data model + asset loader. Mirrors the prototype's data.ts exactly. */
public final class Data {

    public static final class Ch {
        public int n;
        public String name, grp, img, logo, now, next;
        public int toneA, toneB;
        public float p;
        public boolean fav;
    }

    public static final class Item {
        public String src, t, g, len, img, r, tag, d, badge;
        public int y;
        public int[] seasons; // null when it is a film
        public boolean series() { return seasons != null && seasons.length > 0; }
    }

    public static final class Cat {
        public final String name;
        public final List<Item> items;
        Cat(String name, List<Item> items) { this.name = name; this.items = items; }
    }

    public static final List<Ch> CH = new ArrayList<Ch>();
    public static final List<Item> MAR = new ArrayList<Item>();
    public static final List<Item> SAR = new ArrayList<Item>();
    public static final List<Item> MINT = new ArrayList<Item>();
    public static final List<Item> MIN = new ArrayList<Item>();
    public static final List<Item> STR = new ArrayList<Item>();
    public static final List<Item> SIN = new ArrayList<Item>();
    public static final List<Item> MOVIES = new ArrayList<Item>();
    public static final List<Item> SERIES = new ArrayList<Item>();
    public static final List<Cat> MOVIE_CATS = new ArrayList<Cat>();
    public static final List<Cat> SERIES_CATS = new ArrayList<Cat>();
    public static final List<String> GROUPS = new ArrayList<String>();
    public static final List<String> KEYS = new ArrayList<String>();
    public static final List<String[]> SETUP = new ArrayList<String[]>();

    private static boolean loaded;

    public static void load(String text) {
        if (loaded) return;
        loaded = true;
        String section = "";
        for (String line : text.split("\n")) {
            if (line.length() == 0) continue;
            if (line.equals("CH") || line.equals("ITEMS") || line.equals("GROUPS")
                    || line.equals("KEYS") || line.equals("SETUP")) {
                section = line;
                continue;
            }
            String[] f = line.split("\u0001", -1);
            if (section.equals("CH")) {
                Ch c = new Ch();
                c.n = Integer.parseInt(f[0]);
                c.name = f[1];
                c.grp = f[2];
                c.img = f[3];
                c.logo = f[4];
                c.toneA = hex(f[5]);
                c.toneB = hex(f[6]);
                c.now = f[7];
                c.next = f[8];
                c.p = Float.parseFloat(f[9]);
                c.fav = "1".equals(f[10]);
                CH.add(c);
            } else if (section.equals("ITEMS")) {
                Item it = new Item();
                it.src = f[0];
                it.t = f[1];
                it.g = f[2];
                it.y = Integer.parseInt(f[3]);
                it.len = f[4];
                it.img = f[5];
                it.r = f[6];
                it.tag = f[7];
                it.d = f[8];
                it.badge = f[9];
                if (f.length > 10 && f[10].length() > 0) {
                    String[] parts = f[10].split(",");
                    it.seasons = new int[parts.length];
                    for (int i = 0; i < parts.length; i++) it.seasons[i] = Integer.parseInt(parts[i]);
                }
                bucket(it.src).add(it);
            } else if (section.equals("GROUPS")) {
                for (String s : f) if (s.length() > 0) GROUPS.add(s);
            } else if (section.equals("KEYS")) {
                for (String s : f) if (s.length() > 0) KEYS.add(s);
            } else if (section.equals("SETUP")) {
                SETUP.add(f);
            }
        }
        MOVIES.addAll(MAR); MOVIES.addAll(MINT); MOVIES.addAll(MIN);
        SERIES.addAll(SAR); SERIES.addAll(STR); SERIES.addAll(SIN);

        MOVIE_CATS.add(new Cat("أفلام عربية", pad(MAR, 212)));
        MOVIE_CATS.add(new Cat("أفلام أجنبية", pad(MINT, 148)));
        MOVIE_CATS.add(new Cat("أفلام هندية", pad(MIN, 96)));
        List<Item> comedy = new ArrayList<Item>(only(MAR, "كوميدي"));
        if (!MINT.isEmpty()) comedy.add(MINT.get(0));
        MOVIE_CATS.add(new Cat("أفلام كوميدي", pad(comedy, 64)));
        List<Item> action = new ArrayList<Item>(only(MAR, "أكشن"));
        action.addAll(only(MINT, "أكشن"));
        action.addAll(only(MIN, "أكشن"));
        MOVIE_CATS.add(new Cat("أفلام أكشن", pad(action, 72)));
        List<Item> romance = new ArrayList<Item>(only(MIN, "رومانسي"));
        romance.addAll(only(MAR, "دراما"));
        MOVIE_CATS.add(new Cat("أفلام رومانسية", pad(romance, 40)));

        SERIES_CATS.add(new Cat("مسلسلات عربية", pad(SAR, 180)));
        SERIES_CATS.add(new Cat("مسلسلات تركية", pad(STR, 120)));
        SERIES_CATS.add(new Cat("مسلسلات هندية", pad(SIN, 84)));
        List<Item> ramadan = new ArrayList<Item>(SAR.subList(0, Math.min(4, SAR.size())));
        SERIES_CATS.add(new Cat("مسلسلات رمضان", pad(ramadan, 56)));
        SERIES_CATS.add(new Cat("مسلسلات كوميدية", pad(only(SAR, "كوميدي"), 36)));
    }

    private static List<Item> bucket(String src) {
        if ("MAR".equals(src)) return MAR;
        if ("SAR".equals(src)) return SAR;
        if ("MINT".equals(src)) return MINT;
        if ("MIN".equals(src)) return MIN;
        if ("STR".equals(src)) return STR;
        return SIN;
    }

    private static List<Item> pad(List<Item> l, int n) {
        List<Item> out = new ArrayList<Item>(n);
        for (int i = 0; i < n; i++) out.add(l.get(i % l.size()));
        return out;
    }

    private static List<Item> only(List<Item> l, String g) {
        List<Item> out = new ArrayList<Item>();
        for (Item it : l) if (g.equals(it.g)) out.add(it);
        return out;
    }

    public static int hex(String s) {
        return 0xFF000000 | Integer.parseInt(s, 16);
    }

    public static List<Item> all() {
        List<Item> out = new ArrayList<Item>(MOVIES);
        out.addAll(SERIES);
        return out;
    }

    private Data() {}
}
