package com.tardud.tv;

/** Minimal drawing surface so the same layout code runs on Android and on the desktop preview. */
public interface Renderer {
    void save();
    void restore();
    void clipRect(float x, float y, float w, float h);
    void clipRound(float x, float y, float w, float h, float r);
    void rect(float x, float y, float w, float h, int color);
    void roundRect(float x, float y, float w, float h, float r, int color);
    void strokeRound(float x, float y, float w, float h, float r, float sw, int color);
    void circle(float cx, float cy, float rad, int color);
    void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int color);
    void star(float cx, float cy, float rad, int color);
    void gradient(float x, float y, float w, float h, int c1, int c2, boolean horizontal);
    void image(String name, float x, float y, float w, float h, float alpha);
    void text(String s, float x, float y, float size, int color, int align, boolean bold);
    float textWidth(String s, float size, boolean bold);
    float ascent(float size);
    float descent(float size);
}
