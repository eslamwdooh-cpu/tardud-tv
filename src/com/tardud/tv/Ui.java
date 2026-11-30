package com.tardud.tv;

import java.util.ArrayList;
import java.util.List;

/** All screens, drawn in a fixed 1920x1080 design space. */
public final class Ui {

    public static final int W = 1920, H = 1080, M = 104;

    static final int INK = 0xFF05070C;
    static final int PANEL = 0x8C09101A;
    static final int PANEL_HI = 0xE60C1622;
    static final int LINE = 0x1AFFFFFF;
    static final int TEXT = 0xFFEAF2FA;
    static final int MUTED = 0xFF8C9BB0;
    static final int CYAN = 0xFF4FD6FF;
    static final int ICE = 0xFFA8ECFF;
    static final int RED = 0xFFFF4D5E;

    static int a(int c, int alpha) { return (c & 0x00FFFFFF) | ((alpha & 0xFF) << 24); }

    static int R(float col, float w, float gap, float margin) {
        return (int) (W - margin - (col + 1) * (w + gap) + gap);
    }

    static String rnd(String s) { return s; }

    public static void draw(Renderer r, Nav.State s) {
        if ("setup".equals(s.screen)) { setup(r, s); return; }
        if ("connecting".equals(s.screen)) { connecting(r, s); return; }
        if ("player".equals(s.screen)) { player(r, s); return; }
        r.rect(0, 0, W, H, INK);
        if ("home".equals(s.screen)) home(r, s);
        else if ("channels".equals(s.screen)) channels(r, s);
        else if ("browse".equals(s.screen)) browse(r, s);
        else if ("catsearch".equals(s.screen)) catsearch(r, s);
        else if ("details".equals(s.screen)) details(r, s);
        else if ("search".equals(s.screen)) search(r, s);
        header(r, s);
    }

    /* ---------------- header ---------------- */

    static void header(Renderer r, Nav.State s) {
        r.gradient(0, 0, W, 150, 0xCC05070C, 0x0005070C, false);
        r.text("تَرَدُّد", W - M, 68, 40, ICE, 2, true);
        float cursor = W - M - 240;
        for (int i = 0; i < Nav.TABS.length; i++) {
            String t = Nav.TABS[i];
            float tw = r.textWidth(t, 27, false);
            float w = tw + 52, h = 54;
            float x = cursor - w, y = 24;
            boolean on = s.tab == i;
            boolean foc = "tabs".equals(s.zone) && on;
            r.roundRect(x, y, w, h, 27, foc ? a(CYAN, 0x33) : (on ? PANEL_HI : 0x00000000));
            if (foc) r.strokeRound(x, y, w, h, 27, 3, CYAN);
            r.text(t, x + w / 2, y + h / 2 + 10, 27, foc || on ? TEXT : MUTED, 1, on);
            cursor -= (w + 8);
        }
        r.text("9:41  ·  الاثنين ٣٠ نوفمبر", M, 58, 22, MUTED, 0, false);
    }

    /* ---------------- home ---------------- */

    static void home(Renderer r, Nav.State s) {
        Data.Ch c = Data.CH.get(Math.min(s.ci, Data.CH.size() - 1));
        r.image(c.img, 0, 0, W, H, 1f);
        r.gradient(0, 260, W, 820, 0x0005070C, 0xF205070C, false);
        r.gradient(820, 0, 1100, H, 0x0005070C, 0xF205070C, true);

        r.circle(W - M - 8, 700, 9, RED);
        r.text("مباشر", W - M - 26, 708, 24, a(0xFFFFFFFF, 0xE6), 2, true);
        r.text(c.name, W - M, 768, 84, TEXT, 2, true);
        r.text("الآن: " + c.now, W - M, 826, 34, ICE, 2, false);
        bar(r, W - M - 420, 858, 420, 8, c.p);
        r.text("بعدها: " + c.next, W - M, 896, 24, MUTED, 2, false);



        float tw = 190, th = 104, gap = 14;
        int visible = 8;
        int first = clamp(c0(s.ci, visible, Data.CH.size()));
        for (int i = first; i < Math.min(Data.CH.size(), first + visible); i++) {
            Data.Ch ch = Data.CH.get(i);
            int col = i - first;
            float x = R(col, tw, gap, M);
            float y = 924;
            boolean foc = i == s.ci;
            r.clipRound(x, y, tw, th, 14);
            r.gradient(x, y, tw, th, ch.toneA, ch.toneB, true);
            r.rect(x, y + th - 46, tw, 46, 0x59000000);
            r.text(ch.logo, x + tw / 2, y + th - 34, 26, 0xFFFFFFFF, 1, true);
            r.text(String.valueOf(ch.n), x + tw - 14, y + 30, 20, a(0xFFFFFFFF, 0xB3), 2, true);
            r.restore();
            if (foc) r.strokeRound(x - 3, y - 3, tw + 6, th + 6, 17, 4, CYAN);
        }
    }

    static int c0(int i, int visible, int total) {
        int max = Math.max(0, total - visible);
        return Math.max(0, Math.min(max, i - visible / 2));
    }

    static int clamp(int v) { return Math.max(0, v); }

    static void bar(Renderer r, float x, float y, float w, float h, float p) {
        r.roundRect(x, y, w, h, h / 2, 0x40FFFFFF);
        r.roundRect(x + w * (1 - p), y, w * p, h, h / 2, CYAN);
    }

    /* ---------------- channels ---------------- */

    static void channels(Renderer r, Nav.State s) {
        r.gradient(0, 0, W, 420, 0x33000000, 0x0005070C, false);
        List<Data.Ch> l = Nav.chList(s);

        float cursor = W - M;
        for (int i = 0; i < Data.GROUPS.size(); i++) {
            String g = Data.GROUPS.get(i);
            float gw = r.textWidth(g, 24, false) + 44;
            float x = cursor - gw;
            boolean on = s.grp == i && s.tab != 3;
            r.roundRect(x, 118, gw, 50, 25, on ? a(CYAN, 0x2E) : PANEL);
            if (on) r.strokeRound(x, 118, gw, 50, 25, 2, a(CYAN, 0xCC));
            r.text(g, x + gw / 2, 150, 24, on ? ICE : MUTED, 1, on);
            cursor -= (gw + 10);
        }
        if (s.tab == 3) r.text("مفضلتك", W - M, 152, 30, ICE, 2, true);

        int visible = 8;
        int first = c0(s.ri, visible, l.size());
        for (int i = first; i < Math.min(l.size(), first + visible); i++) {
            Data.Ch c = l.get(i);
            float y = 196 + (i - first) * 100;
            boolean foc = i == s.ri;
            r.roundRect(M - 20, y, W - 2 * M + 40, 88, 14, foc ? PANEL_HI : a(0xFFFFFF, 0x0A));
            if (foc) r.strokeRound(M - 20, y, W - 2 * M + 40, 88, 14, 3, CYAN);
            float tx = W - M - 10 - 128;
            r.clipRound(tx, y + 12, 128, 64, 10);
            r.gradient(tx, y + 12, 128, 64, c.toneA, c.toneB, true);
            r.text(c.logo, tx + 64, y + 50, 22, 0xFFFFFFFF, 1, true);
            r.restore();
            r.text(c.name, W - M - 158, y + 42, 30, foc ? TEXT : 0xFFD6E2EE, 2, true);
            r.text("الآن: " + c.now, W - M - 158, y + 70, 21, MUTED, 2, false);
            r.roundRect(M - 20 + 24, y + 36, 260, 6, 3, 0x33FFFFFF);
            r.roundRect(M - 20 + 24 + 260 * (1 - c.p), y + 36, 260 * c.p, 6, 3, a(CYAN, 0xCC));
            r.text("قناة " + c.n, M - 20 + 24, y + 74, 19, MUTED, 0, false);
        }
    }

    /* ---------------- browse ---------------- */

    static void browse(Renderer r, Nav.State s) {
        List<Data.Cat> cats = Nav.cats(s);
        if ("cats".equals(s.lvl)) {
            r.gradient(0, 0, W, 700, 0x33000000, 0x0005070C, false);
            r.text("movies".equals(s.kind) ? "أفلام" : "مسلسلات", W - M, 168, 56, TEXT, 2, true);
            r.text("اختار القسم وادخل عليه بـ OK", W - M, 210, 25, MUTED, 2, false);
            float cw = 520, chh = 300, gap = 24;
            int rows = (cats.size() + 2) / 3;
            int firstRow = Math.max(0, Math.min(Math.max(0, rows - 2), s.row / 3));
            for (int i = firstRow * 3; i < Math.min(cats.size(), firstRow * 3 + 6); i++) {
                Data.Cat cat = cats.get(i);
                int row = i / 3 - firstRow, col = i % 3;
                float x = R(col, cw, gap, M);
                float y = 250 + row * (chh + 26);
                boolean foc = i == s.row;
                r.roundRect(x, y, cw, chh, 20, foc ? PANEL_HI : PANEL);
                if (foc) r.strokeRound(x - 3, y - 3, cw + 6, chh + 6, 23, 4, CYAN);
                for (int p = 0; p < 3; p++) {
                    Data.Item it = cat.items.get((p * 7) % cat.items.size());
                    float pw = 122, ph = 168;
                    float px = x + cw - 40 - pw - p * (pw - 14);
                    float py = y + 30 + (p == 1 ? 10 : 0);
                    r.clipRound(px, py, pw, ph, 8);
                    r.image(it.img, px, py, pw, ph, foc ? 1f : 0.72f);
                    r.restore();
                }
                r.text(cat.name, x + cw - 34, y + 240, 34, foc ? TEXT : 0xFFD6E2EE, 2, true);
                r.text(cat.items.size() + " عنوان", x + cw - 34, y + 276, 22, MUTED, 2, false);
            }
            return;
        }

        List<Data.Item> l = Nav.items(s);
        Data.Item hero = l.get(Math.min(s.mi, l.size() - 1));
        r.image(hero.img, 0, 0, W, 700, 1f);
        r.gradient(0, 200, W, 620, 0x0005070C, 0xF205070C, false);
        r.gradient(760, 0, 1160, 720, 0x0005070C, 0xF205070C, true);

        r.text(cats.get(Math.min(s.row, cats.size() - 1)).name, W - M, 182, 34, TEXT, 2, true);
        r.text(hero.t, W - M, 430, 64, TEXT, 2, true);
        meta(r, hero.r, String.valueOf(hero.y), hero.len, null, W - M, 480, 26, ICE);
        String[] tag = wrap(r, hero.tag, 27, 1080, false);
        for (int i = 0; i < Math.min(2, tag.length); i++) {
            r.text(tag[i], W - M, 530 + i * 38, 27, a(TEXT, 0xCC), 2, false);
        }

        r.text((s.mi + 1) + " / " + l.size(), M, 186, 30, TEXT, 0, true);
        r.text("الأصفر للبحث  ·  رجوع للأقسام", M, 222, 21, MUTED, 0, false);

        float pw = 190, ph = 285, gap = 16, top = 620;
        int perRow = 8;
        int firstRow = s.mi / perRow;
        for (int i = firstRow * perRow; i < Math.min(l.size(), firstRow * perRow + perRow * 2); i++) {
            int row = i / perRow - firstRow, col = i % perRow;
            float x = R(col, pw, gap, M);
            float y = top + row * (ph + 16);
            if (y > H - 10) break;
            boolean foc = i == s.mi;
            if (i == 0) {
                r.roundRect(x, y, pw, ph, 10, foc ? PANEL_HI : PANEL);
                r.circle(x + pw / 2, y + 118, 26, 0x00000000);
                r.strokeRound(x + pw / 2 - 24, y + 92, 48, 48, 24, 4, foc ? CYAN : MUTED);
                r.rect(x + pw / 2 + 16, y + 132, 26, 5, foc ? CYAN : MUTED);
                r.text("بحث", x + pw / 2, y + 214, 26, foc ? ICE : TEXT, 1, true);
            } else {
                r.clipRound(x, y, pw, ph, 10);
                r.image(l.get(i).img, x, y, pw, ph, foc ? 1f : 0.85f);
                r.gradient(x, y + ph - 110, pw, 110, 0x00000000, 0xD9000000, false);
                r.text(l.get(i).t, x + pw / 2, y + ph - 26, 20, 0xFFFFFFFF, 1, true);
                r.restore();
                if (foc) r.strokeRound(x - 3, y - 3, pw + 6, ph + 6, 13, 4, CYAN);
                if (l.get(i).badge.length() > 0) {
                    float bw = r.textWidth(l.get(i).badge, 16, true) + 22;
                    r.roundRect(x + 10, y + 10, bw, 30, 8, a(CYAN, 0xCC));
                    r.text(l.get(i).badge, x + 10 + bw / 2, y + 30, 16, INK, 1, true);
                }
            }
        }
    }

    /* ---------------- in-section search ---------------- */

    static void catsearch(Renderer r, Nav.State s) {
        r.gradient(0, 0, W, 420, 0x33000000, 0x0005070C, false);
        List<Data.Cat> cats = Nav.cats(s);
        String catName = cats.get(Math.min(s.row, cats.size() - 1)).name;
        List<Data.Item> f = Nav.catResults(s);

        queryBox(r, s, "اكتب اسم العمل جوه " + catName, s.cq);
        keyboard(r, s, 250);

        r.text(f.size() + " نتيجة في " + catName, W - M, 742, 26, "res".equals(s.kzone) ? ICE : MUTED, 2, true);
        r.text("الأصفر للبحث  ·  رجوع للقسم", M, 742, 21, MUTED, 0, false);

        float pw = 190, ph = 285, gap = 16, top = 762;
        int perRow = 8;
        int firstRow = s.ridx / perRow;
        for (int i = firstRow * perRow; i < Math.min(f.size(), firstRow * perRow + perRow); i++) {
            int col = i % perRow;
            float x = R(col, pw, gap, M);
            float y = top;
            boolean foc = "res".equals(s.kzone) && i == s.ridx;
            r.clipRound(x, y, pw, ph, 10);
            r.image(f.get(i).img, x, y, pw, ph, foc ? 1f : 0.85f);
            r.gradient(x, y + ph - 90, pw, 90, 0x00000000, 0xD9000000, false);
            r.text(f.get(i).t, x + pw / 2, y + ph - 22, 20, 0xFFFFFFFF, 1, true);
            r.restore();
            if (foc) r.strokeRound(x - 3, y - 3, pw + 6, ph + 6, 13, 4, CYAN);
        }
        if (f.isEmpty()) {
            r.text("مفيش نتايج بالاسم ده جوه القسم", W - M, top + 60, 30, MUTED, 2, false);
        }
    }

    static void queryBox(Renderer r, Nav.State s, String placeholder, String q) {
        r.roundRect(M, 130, W - 2 * M, 92, 18, PANEL_HI);
        r.strokeRound(M, 130, W - 2 * M, 92, 18, 2, a(CYAN, 0x66));
        r.circle(W - M - 46, 176, 14, 0x00000000);
        r.strokeRound(W - M - 60, 162, 28, 28, 14, 3, MUTED);
        r.rect(W - M - 40, 186, 18, 4, MUTED);
        if (q.length() == 0) {
            r.text(placeholder, W - M - 90, 190, 32, MUTED, 2, false);
        } else {
            r.text(q, W - M - 90, 190, 34, TEXT, 2, true);
            float qw = r.textWidth(q, 34, true);
            r.rect(W - M - 90 - qw - 10, 160, 4, 44, CYAN);
        }
    }

    static void keyboard(Renderer r, Nav.State s, float top) {
        int keys = Data.KEYS.size();
        float cw = 232, chh = 80, gap = 12;
        for (int i = 0; i < keys; i++) {
            int row = i / 7, col = i % 7;
            float x = R(col, cw, gap, M);
            float y = top + row * (chh + 12);
            boolean foc = "kb".equals(s.kzone) && s.kb == i;
            r.roundRect(x, y, cw, chh, 14, foc ? a(CYAN, 0x3D) : PANEL);
            if (foc) r.strokeRound(x, y, cw, chh, 14, 3, CYAN);
            r.text(Data.KEYS.get(i), x + cw / 2, y + 54, 36, foc ? ICE : TEXT, 1, true);
        }
        float y5 = top + 4 * (chh + 12);
        boolean fSpace = "kb".equals(s.kzone) && s.kb == keys;
        float sw = cw * 4 + gap * 3;
        r.roundRect(R(0, sw, gap, M), y5, sw, chh, 14, fSpace ? a(CYAN, 0x3D) : PANEL);
        if (fSpace) r.strokeRound(R(0, sw, gap, M), y5, sw, chh, 14, 3, CYAN);
        r.text("مسافة", R(0, sw, gap, M) + sw / 2, y5 + 50, 26, fSpace ? ICE : MUTED, 1, true);
        boolean fBack = "kb".equals(s.kzone) && s.kb == keys + 1;
        float bw = cw * 2 + gap;
        float bx = R(0, sw, gap, M) - gap - bw;
        r.roundRect(bx, y5, bw, chh, 14, fBack ? a(CYAN, 0x3D) : PANEL);
        if (fBack) r.strokeRound(bx, y5, bw, chh, 14, 3, CYAN);
        r.text("مسح", bx + bw / 2, y5 + 50, 26, fBack ? ICE : MUTED, 1, true);
    }

    /* ---------------- details ---------------- */

    static void details(Renderer r, Nav.State s) {
        List<Data.Item> l = Nav.items(s);
        Data.Item it = l.get(Math.min(s.mi, l.size() - 1));
        r.image(it.img, 0, 0, W, H, 1f);
        r.gradient(0, 120, W, 960, 0x8805070C, 0xFA05070C, false);
        r.gradient(620, 0, 1300, H, 0x0005070C, 0xF205070C, true);

        if (it.badge.length() > 0) {
            float bw = r.textWidth(it.badge, 20, true) + 32;
            r.roundRect(W - M - bw, 150, bw, 40, 10, a(CYAN, 0xCC));
            r.text(it.badge, W - M - bw / 2, 178, 20, INK, 1, true);
        }
        r.text(it.t, W - M, 296, 72, TEXT, 2, true);
        meta(r, it.r, String.valueOf(it.y), it.len, it.g, W - M, 348, 26, ICE);
        String[] tag = wrap(r, it.tag, 30, 1060, false);
        for (int i = 0; i < Math.min(2, tag.length); i++) {
            r.text(tag[i], W - M, 410 + i * 42, 30, TEXT, 2, false);
        }
        String[] desc = wrap(r, it.d, 26, 1020, false);
        for (int i = 0; i < Math.min(3, desc.length); i++) {
            r.text(desc[i], W - M, 512 + i * 38, 26, MUTED, 2, false);
        }

        float by = 640;
        boolean play = s.cta == 0;
        r.roundRect(W - M - 300, by, 300, 76, 14, play ? CYAN : PANEL_HI);
        if (play) r.strokeRound(W - M - 300, by, 300, 76, 14, 3, ICE);
        {
            int pc = play ? INK : TEXT;
            float cy2 = by + 38;
            float tw = r.textWidth("تشغيل", 28, true);
            float triW = 17, triH = 22, gapT = 13;
            float gx = (W - M - 150) - (triW + gapT + tw) / 2;
            r.triangle(gx + triW, cy2 - triH / 2, gx + triW, cy2 + triH / 2, gx, cy2, pc);
            r.text("تشغيل", gx + triW + gapT, cy2 + 10, 28, pc, 0, true);
        }
        boolean fav = s.cta == 1;
        r.roundRect(W - M - 300 - 16 - 260, by, 260, 76, 14, fav ? a(CYAN, 0x33) : PANEL_HI);
        if (fav) r.strokeRound(W - M - 300 - 16 - 260, by, 260, 76, 14, 3, CYAN);
        r.text("+  مفضلة", W - M - 300 - 16 - 130, by + 50, 26, fav ? ICE : TEXT, 1, false);

        if (it.series()) {
            float cursor = W - M;
            for (int i = 0; i < it.seasons.length; i++) {
                String lab = "الموسم " + (i + 1);
                float cwid = r.textWidth(lab, 22, false) + 44;
                float x = cursor - cwid;
                boolean foc = s.ep == -1 && s.season == i;
                r.roundRect(x, 760, cwid, 62, 12, foc ? a(CYAN, 0x3D) : PANEL);
                if (foc) r.strokeRound(x, 760, cwid, 62, 12, 3, CYAN);
                r.text(lab, x + cwid / 2, 800, 22, foc ? ICE : TEXT, 1, foc);
                cursor -= (cwid + 12);
            }
            int eps = it.seasons[s.season];
            float ecw = 160, ech = 86, eg = 12;
            for (int i = 0; i < Math.min(eps, 16); i++) {
                int row = i / 8, col = i % 8;
                float x = R(col, ecw, eg, M);
                float y = 860 + row * (ech + 12);
                boolean foc = s.ep == i;
                r.roundRect(x, y, ecw, ech, 12, foc ? a(CYAN, 0x3D) : PANEL);
                if (foc) r.strokeRound(x, y, ecw, ech, 12, 3, CYAN);
                r.text("حلقة " + (i + 1), x + ecw / 2, y + 52, 22, foc ? ICE : TEXT, 1, false);
            }
            r.text("OK تشغيل  ·  رجوع", M, 186, 21, MUTED, 0, false);
        } else {
            r.text("OK تشغيل  ·  رجوع", M, 1040, 21, MUTED, 0, false);
        }

    }

    /* ---------------- global search ---------------- */

    static void search(Renderer r, Nav.State s) {
        r.gradient(0, 0, W, 420, 0x33000000, 0x0005070C, false);
        List<Data.Item> f = Nav.globalResults(s);
        queryBox(r, s, "ابحث عن فيلم أو مسلسل", s.q);
        keyboard(r, s, 250);
        r.text(f.size() == 0 ? "اكتب بالكيبورد تحت" : f.size() + " نتيجة", W - M, 706, 26, MUTED, 2, true);
        float pw = 190, ph = 285, gap = 16, top = 726;
        int perRow = 8;
        int firstRow = Math.min(Math.max(0, (f.size() - 1) / perRow), 0);
        for (int i = 0; i < Math.min(f.size(), perRow); i++) {
            float x = R(i, pw, gap, M);
            r.clipRound(x, top, pw, ph, 10);
            r.image(f.get(i).img, x, top, pw, ph, 0.9f);
            r.gradient(x, top + ph - 90, pw, 90, 0x00000000, 0xD9000000, false);
            r.text(f.get(i).t, x + pw / 2, top + ph - 22, 20, 0xFFFFFFFF, 1, true);
            r.restore();
        }
    }

    /* ---------------- player ---------------- */

    static void player(Renderer r, Nav.State s) {
        Data.Ch c = Data.CH.get(Math.min(s.ci, Data.CH.size() - 1));
        boolean live = "live".equals(s.pType);
        String img = live ? c.img : (s.pItem != null ? s.pItem.img : c.img);
        r.rect(0, 0, W, H, INK);
        r.image(img, 0, 0, W, H, 1f);
        r.rect(0, 0, W, H, 0x40000000);
        r.gradient(0, 700, W, 380, 0x00000000, 0xFA05070C, false);

        if (live) {
            r.circle(W - M - 10, 120, 10, RED);
            r.text("مباشر", W - M - 30, 129, 24, a(0xFFFFFFFF, 0xE6), 2, true);
        }
        r.text(live ? c.name : (s.pItem != null ? s.pItem.t : ""), W - M, 930, 52, TEXT, 2, true);
        r.text(live ? "الآن: " + c.now : (s.pItem != null ? s.pItem.y + " · " + s.pItem.len : ""),
                W - M, 974, 26, MUTED, 2, false);

        float p = live ? c.p : s.pos;
        r.roundRect(M, 1012, W - 2 * M, 8, 4, 0x4DFFFFFF);
        float fw = (W - 2 * M) * p;
        r.roundRect(W - M - fw, 1012, fw, 8, 4, CYAN);
        r.circle(W - M - fw, 1016, 11, CYAN);
        String total = live ? "" : "1:58:00";
        String cur = live ? "" : clock(p * 7080);
        r.text(cur, W - M, 1058, 20, MUTED, 2, false);
        r.text(total, M, 1058, 20, MUTED, 0, false);
        r.text(live ? "أرقام الريموت تغيّر القناة  ·  رجوع للخروج"
                        : "OK إيقاف/تشغيل  ·  يسار/يمين تقديم  ·  رجوع",
                960, 1058, 20, a(MUTED, 0xCC), 1, false);

        if (!live && s.paused) {
            r.rect(0, 0, W, H, 0x99000000);
            r.roundRect(W / 2 - 80, H / 2 - 120, 160, 160, 80, 0xCC0C1622);
            r.roundRect(W / 2 - 34, H / 2 - 62, 22, 60, 5, TEXT);
            r.roundRect(W / 2 + 12, H / 2 - 62, 22, 60, 5, TEXT);
            r.text("متوقف", W / 2, H / 2 + 90, 40, TEXT, 1, true);
        }
    }

    static String clock(float secs) {
        int t = (int) secs;
        int h = t / 3600, m = (t % 3600) / 60, sec = t % 60;
        return String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, sec);
    }

    /* ---------------- setup / connecting ---------------- */

    static void setup(Renderer r, Nav.State s) {
        r.rect(0, 0, W, H, INK);
        r.gradient(0, 0, W, H, 0xFF0A1420, INK, false);
        r.roundRect(460, 150, 1000, 800, 26, PANEL);
        r.strokeRound(460, 150, 1000, 800, 26, 2, LINE);
        r.text("تَرَدُّد", 960, 260, 64, CYAN, 1, true);
        r.text("شغّل اشتراكك على التلفزيون", 960, 312, 26, MUTED, 1, false);

        for (int i = 0; i < Data.SETUP.size(); i++) {
            String[] f = Data.SETUP.get(i);
            float y = 356 + i * 104;
            boolean foc = s.field == i;
            r.roundRect(520, y, 880, 92, 14, foc ? PANEL_HI : 0x14FFFFFF);
            if (foc) r.strokeRound(520, y, 880, 92, 14, 3, CYAN);
            r.text(f[0], 1360, y + 36, 20, MUTED, 2, false);
            r.text(f[1], 1360, y + 72, 30, TEXT, 2, false);
        }
        boolean foc = s.field == 4;
        r.roundRect(770, 790, 380, 84, 16, foc ? CYAN : PANEL_HI);
        if (foc) r.strokeRound(770, 790, 380, 84, 16, 3, ICE);
        r.text("اتصال", 960, 846, 30, foc ? INK : TEXT, 1, true);
        r.text("نموذج تجريبي: بيانات السيرفر الحقيقية بتتضاف بعدين", 960, 1010, 20, MUTED, 1, false);
    }

    static void connecting(Renderer r, Nav.State s) {
        r.rect(0, 0, W, H, INK);
        r.gradient(0, 0, W, H, 0xFF0A1420, INK, false);
        r.text("بيتم الاتصال بالسيرفر…", 960, 470, 42, TEXT, 1, true);
        r.roundRect(640, 530, 640, 10, 5, 0x33FFFFFF);
        r.roundRect(640, 530, 640 * (s.prog / 100f), 10, 5, CYAN);
        r.text("بنجهّز القنوات والأقسام", 960, 600, 24, MUTED, 1, false);
    }

    /* ---------------- text helpers ---------------- */

    static String[] wrap(Renderer r, String text, float size, float maxW, boolean bold) {
        List<String> out = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String cand = line.length() == 0 ? word : line + " " + word;
            if (r.textWidth(cand, size, bold) > maxW && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(cand);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out.toArray(new String[0]);
    }

    private Ui() {}

    /** "★ 7.4 · 2015 · 1س 55د · HD" drawn piece by piece right-to-left so bidi never reorders it. */
    static void meta(Renderer r, String rating, String y, String len, String extra,
                     float xRight, float baseY, float size, int color) {
        String sep = " \u00B7 ";
        float sepW = r.textWidth(sep, size, false);
        float sr = size * 0.40f;
        float gap = size * 0.30f;
        float x = xRight;
        float numW = r.textWidth(rating, size, false);
        r.text(rating, x, baseY, size, color, 2, false);
        float starCx = x - numW - gap - sr;
        r.star(starCx, baseY - size * 0.34f, sr, color);
        x = starCx - sr;
        String[] parts = {y, len, extra};
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p == null || p.length() == 0) continue;
            x -= sepW;
            r.text(sep, x, baseY, size, color, 2, false);
            float w = r.textWidth(p, size, false);
            x -= w;
            r.text(p, x, baseY, size, color, 2, false);
        }
    }
}
