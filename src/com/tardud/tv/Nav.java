package com.tardud.tv;

import java.util.ArrayList;
import java.util.List;

/** Pure navigation/state machine, ported 1:1 from the prototype's step(). No Android deps. */
public final class Nav {

    public static final String[] TABS = {"مباشر", "أفلام", "مسلسلات", "مفضلتي", "بحث"};
    public static final int COLS = 8;

    public static final class State {
        public String screen = "setup";
        public int tab = 0;
        public String zone = "body";
        public int ci = 0, grp = 0, ri = 0;
        public String kind = "movies";
        public int row = 0, mi = 0;
        public String lvl = "cats";
        public int field = 4, season = 0, ep = -1;
        public int kb = 0;
        public String q = "";
        public String from = "home";
        public String pType = "live";
        public Data.Item pItem = null;
        public int ui = 0;
        public float pos = 0.32f;
        public boolean paused = false;
        public int prog = 0;
        public String num = "";
        public int cta = 0;
        public String cq = "";
        public String kzone = "kb";
        public int ridx = 0;
    }

    static int clamp(int v, int a, int b) { return Math.max(a, Math.min(b, v)); }

    public static List<Data.Ch> chList(State s) {
        List<Data.Ch> out = new ArrayList<Data.Ch>();
        if (s.tab == 3) {
            for (Data.Ch c : Data.CH) if (c.fav) out.add(c);
            return out;
        }
        if (s.grp == 0) return Data.CH;
        String g = Data.GROUPS.get(s.grp);
        for (Data.Ch c : Data.CH) if (g.equals(c.grp)) out.add(c);
        return out;
    }

    public static List<Data.Cat> cats(State s) {
        return "movies".equals(s.kind) ? Data.MOVIE_CATS : Data.SERIES_CATS;
    }

    public static List<Data.Item> items(State s) {
        List<Data.Cat> c = cats(s);
        return c.get(Math.min(s.row, c.size() - 1)).items;
    }

    public static List<Data.Item> catResults(State s) {
        List<Data.Cat> c = cats(s);
        Data.Cat cat = c.get(Math.min(s.row, c.size() - 1));
        String q = s.cq.trim();
        if (q.length() == 0) return cat.items;
        List<Data.Item> out = new ArrayList<Data.Item>();
        for (Data.Item it : cat.items) if (it.t.contains(q)) out.add(it);
        return out;
    }

    public static List<Data.Item> globalResults(State s) {
        String q = s.q.trim();
        List<Data.Item> out = new ArrayList<Data.Item>();
        if (q.length() == 0) return out;
        for (Data.Item it : Data.all()) if (it.t.contains(q)) out.add(it);
        return out;
    }

    private static void goTab(State s, int t) {
        if (t == 0) { s.tab = 0; s.screen = "home"; return; }
        if (t == 1) { s.tab = 1; s.screen = "browse"; s.kind = "movies"; s.mi = 0; s.row = 0; s.lvl = "cats"; return; }
        if (t == 2) { s.tab = 2; s.screen = "browse"; s.kind = "series"; s.mi = 0; s.row = 0; s.lvl = "cats"; return; }
        if (t == 3) { s.tab = 3; s.screen = "channels"; s.ri = 0; return; }
        s.tab = 4; s.screen = "search"; s.kb = 0;
    }

    /** key is one of: up, down, left, right, ok, back, yellow. */
    public static void step(State s, String k) {
        if ("setup".equals(s.screen)) {
            if (k.equals("up")) s.field = clamp(s.field - 1, 0, 4);
            else if (k.equals("down")) s.field = clamp(s.field + 1, 0, 4);
            else if (k.equals("ok") && s.field == 4) { s.screen = "connecting"; s.prog = 0; }
            return;
        }
        if ("connecting".equals(s.screen)) {
            if (k.equals("ok") || k.equals("back")) { s.screen = "home"; s.tab = 0; s.zone = "body"; }
            return;
        }
        if ("player".equals(s.screen)) {
            boolean live = "live".equals(s.pType);
            if (k.equals("back")) { s.screen = s.from; return; }
            s.ui = 4;
            if (k.equals("ok") && !live) s.paused = !s.paused;
            if (live && (k.equals("up") || k.equals("down"))) {
                s.ci = (s.ci + (k.equals("up") ? 1 : Data.CH.size() - 1)) % Data.CH.size();
            }
            if (live && k.length() == 2 && k.charAt(0) == 'd') {
                int n = Integer.parseInt(s.num + k.substring(1));
                int idx = -1;
                for (int i = 0; i < Data.CH.size(); i++) if (Data.CH.get(i).n == n) idx = i;
                s.num = String.valueOf(n).length() >= 2 ? "" : String.valueOf(n);
                if (idx >= 0) s.ci = idx;
            }
            if (!live && k.equals("left")) s.pos = Math.max(0f, Math.min(1f, s.pos - 0.03f));
            if (!live && k.equals("right")) s.pos = Math.min(1f, s.pos + 0.03f);
            return;
        }
        if (k.equals("yellow")) {
            if ("browse".equals(s.screen)) {
                s.screen = "catsearch"; s.cq = ""; s.kb = 0; s.kzone = "kb"; s.ridx = 0;
            }
            return;
        }
        if (k.equals("back")) {
            if ("details".equals(s.screen)) {
                s.screen = "catsearch".equals(s.from) ? "catsearch" : "browse";
                return;
            }
            if ("catsearch".equals(s.screen)) {
                s.screen = "browse"; s.lvl = "list"; s.cq = ""; s.kzone = "kb"; s.mi = 0;
                return;
            }
            if ("browse".equals(s.screen) && "list".equals(s.lvl)) { s.lvl = "cats"; return; }
            if ("home".equals(s.screen)) return;
            goTab(s, 0); s.zone = "body";
            return;
        }
        if ("tabs".equals(s.zone)) {
            if (k.equals("right")) { goTab(s, clamp(s.tab - 1, 0, 4)); s.zone = "tabs"; return; }
            if (k.equals("left")) { goTab(s, clamp(s.tab + 1, 0, 4)); s.zone = "tabs"; return; }
            if (k.equals("down") || k.equals("ok")) { s.zone = "body"; return; }
            return;
        }
        if ("home".equals(s.screen)) {
            if (k.equals("left")) s.ci = clamp(s.ci - 1, 0, Data.CH.size() - 1);
            else if (k.equals("right")) s.ci = clamp(s.ci + 1, 0, Data.CH.size() - 1);
            else if (k.equals("up")) s.zone = "tabs";
            else if (k.equals("down")) { s.screen = "channels"; s.ri = s.ci; s.grp = 0; s.tab = 0; }
            else if (k.equals("ok")) { s.screen = "player"; s.pType = "live"; s.from = "home"; s.ui = 4; }
            return;
        }
        if ("channels".equals(s.screen)) {
            List<Data.Ch> l = chList(s);
            if (k.equals("up")) {
                if (s.ri == 0) s.zone = "tabs"; else s.ri = s.ri - 1;
            } else if (k.equals("down")) {
                s.ri = clamp(s.ri + 1, 0, l.size() - 1);
            } else if (s.tab != 3 && k.equals("left")) {
                s.grp = clamp(s.grp + 1, 0, Data.GROUPS.size() - 1); s.ri = 0;
            } else if (s.tab != 3 && k.equals("right")) {
                s.grp = clamp(s.grp - 1, 0, Data.GROUPS.size() - 1); s.ri = 0;
            } else if (k.equals("ok")) {
                Data.Ch c = l.get(Math.min(s.ri, l.size() - 1));
                s.ci = Data.CH.indexOf(c); s.screen = "player"; s.pType = "live"; s.from = "channels"; s.ui = 4;
            }
            return;
        }
        if ("browse".equals(s.screen)) {
            List<Data.Cat> c = cats(s);
            List<Data.Item> l = items(s);
            if ("cats".equals(s.lvl)) {
                if (k.equals("up")) {
                    if (s.row < 3) s.zone = "tabs"; else s.row = s.row - 3;
                } else if (k.equals("down")) {
                    if (s.row + 3 <= c.size() - 1) s.row = s.row + 3;
                } else if (k.equals("left")) s.row = clamp(s.row + 1, 0, c.size() - 1);
                else if (k.equals("right")) s.row = clamp(s.row - 1, 0, c.size() - 1);
                else if (k.equals("ok")) { s.lvl = "list"; s.mi = 0; }
                return;
            }
            if (k.equals("up")) {
                if (s.mi < COLS) s.lvl = "cats"; else s.mi = s.mi - COLS;
            } else if (k.equals("down")) s.mi = Math.min(l.size() - 1, s.mi + COLS);
            else if (k.equals("left")) s.mi = clamp(s.mi + 1, 0, l.size() - 1);
            else if (k.equals("right")) s.mi = clamp(s.mi - 1, 0, l.size() - 1);
            else if (k.equals("ok") && s.mi == 0) {
                s.screen = "catsearch"; s.cq = ""; s.kb = 0; s.kzone = "kb"; s.ridx = 0;
            } else if (k.equals("ok")) {
                s.screen = "details"; s.ep = -1; s.season = 0; s.cta = 0; s.from = "browse";
            }
            return;
        }
        if ("catsearch".equals(s.screen)) {
            List<Data.Item> f = catResults(s);
            if ("kb".equals(s.kzone)) {
                int cols = 7, total = Data.KEYS.size() + 2;
                if (k.equals("up")) {
                    if (s.kb < cols) s.zone = "tabs"; else s.kb = s.kb - cols;
                } else if (k.equals("down")) {
                    int nk = s.kb + cols;
                    if (nk > total - 1) { if (!f.isEmpty()) { s.kzone = "res"; s.ridx = 0; } }
                    else s.kb = nk;
                } else if (k.equals("left")) s.kb = Math.min(total - 1, s.kb + 1);
                else if (k.equals("right")) s.kb = Math.max(0, s.kb - 1);
                else if (k.equals("ok")) {
                    if (s.kb < Data.KEYS.size()) s.cq = s.cq + Data.KEYS.get(s.kb);
                    else if (s.kb == Data.KEYS.size()) s.cq = s.cq + " ";
                    else s.cq = s.cq.length() > 0 ? s.cq.substring(0, s.cq.length() - 1) : "";
                    s.ridx = 0;
                }
                return;
            }
            int rcols = 8;
            int ri2 = Math.min(s.ridx, Math.max(0, f.size() - 1));
            if (k.equals("up")) {
                if (ri2 < rcols) { s.kzone = "kb"; s.kb = 0; } else s.ridx = ri2 - rcols;
            } else if (k.equals("down")) s.ridx = Math.min(f.size() - 1, ri2 + rcols);
            else if (k.equals("left")) s.ridx = clamp(ri2 + 1, 0, f.size() - 1);
            else if (k.equals("right")) s.ridx = clamp(ri2 - 1, 0, f.size() - 1);
            else if (k.equals("ok") && !f.isEmpty()) {
                Data.Item pick = f.get(ri2);
                List<Data.Item> l = items(s);
                int oi = l.indexOf(pick);
                s.screen = "details"; s.from = "catsearch"; s.mi = Math.max(0, oi); s.ep = -1; s.season = 0; s.cta = 0;
            }
            return;
        }
        if ("details".equals(s.screen)) {
            List<Data.Item> l = items(s);
            Data.Item it = l.get(Math.min(s.mi, l.size() - 1));
            int eps = it.series() ? it.seasons[s.season] : 0;
            if (k.equals("up")) { s.ep = Math.max(-1, s.ep - 1); s.cta = 0; }
            else if (k.equals("down")) s.ep = clamp(s.ep + 1, -1, eps - 1);
            else if (it.series() && k.equals("left") && s.ep == -1) s.season = clamp(s.season + 1, 0, it.seasons.length - 1);
            else if (it.series() && k.equals("right") && s.ep == -1) s.season = clamp(s.season - 1, 0, it.seasons.length - 1);
            else if (k.equals("ok")) {
                s.screen = "player"; s.pType = "vod"; s.pItem = it; s.from = "details"; s.ui = 4;
                s.pos = 0.05f; s.paused = false;
            }
            return;
        }
        if ("search".equals(s.screen)) {
            int cols = 7, total = Data.KEYS.size() + 2;
            if (k.equals("up")) {
                if (s.kb < cols) s.zone = "tabs"; else s.kb = s.kb - cols;
            } else if (k.equals("down")) s.kb = Math.min(total - 1, s.kb + cols);
            else if (k.equals("left")) s.kb = Math.min(total - 1, s.kb + 1);
            else if (k.equals("right")) s.kb = Math.max(0, s.kb - 1);
            else if (k.equals("ok")) {
                if (s.kb < Data.KEYS.size()) s.q = s.q + Data.KEYS.get(s.kb);
                else if (s.kb == Data.KEYS.size()) s.q = s.q + " ";
                else s.q = s.q.length() > 0 ? s.q.substring(0, s.q.length() - 1) : "";
            }
        }
    }

    private Nav() {}
}
