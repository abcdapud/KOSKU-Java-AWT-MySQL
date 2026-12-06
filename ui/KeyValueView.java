package id.kosku.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Panel rincian: pasangan label dan nilai dengan teks yang dibungkus otomatis, plus lencana status. */
public class KeyValueView extends Canvas {
    private String title = "";
    private String badge;
    private final List<String[]> rows = new ArrayList<>();
    private String empty = "Pilih data pada daftar untuk melihat rincian.";

    public void clear() { title = ""; badge = null; rows.clear(); repaint(); }
    public void setEmptyText(String s) { empty = s; }

    public void show(String title, String badge, List<String[]> data) {
        this.title = title; this.badge = badge; rows.clear(); rows.addAll(data); repaint();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(300, 200); }
    @Override public void update(Graphics g) { paint(g); }

    @Override public void paint(Graphics g0) {
        Graphics2D g = Theme.quality(g0);
        int w = getWidth(), h = getHeight();
        g.setColor(Theme.CARD); g.fillRect(0, 0, w, h);
        if (rows.isEmpty() && title.isEmpty()) {
            g.setFont(Theme.font(13)); g.setColor(Theme.MUTED);
            wrap(g, empty, 4, 24, w - 8, 18);
            return;
        }
        int y = 8;
        g.setFont(Theme.bold(17)); g.setColor(Theme.TEXT);
        FontMetrics fm = g.getFontMetrics();
        int bw = badge == null ? 0 : g.getFontMetrics(Theme.bold(11)).stringWidth(badge) + 16;
        g.drawString(Theme.ellipsize(title, fm, w - bw - 16), 4, y + fm.getAscent());
        if (badge != null) Theme.badge(g, badge, w - bw - 4, y + 2, Theme.statusColor(badge), 11);
        y += 34;
        g.setColor(Theme.BORDER); g.drawLine(4, y - 8, w - 4, y - 8);
        for (String[] r : rows) {
            g.setFont(Theme.font(11)); g.setColor(Theme.MUTED);
            g.drawString(r[0].toUpperCase(), 4, y + 8);
            g.setFont(Theme.font(13)); g.setColor(Theme.TEXT);
            y = wrap(g, r[1], 4, y + 26, w - 8, 18) + 8;
            if (y > h) break;
        }
    }

    /** Menggambar teks dibungkus per kata; mengembalikan koordinat y baris terakhir. */
    private static int wrap(Graphics2D g, String text, int x, int y, int maxW, int lineH) {
        FontMetrics fm = g.getFontMetrics();
        for (String para : (text == null ? "-" : text).split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : para.split(" ")) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(test) > maxW && line.length() > 0) { g.drawString(line.toString(), x, y); y += lineH; line = new StringBuilder(word); }
                else { line = new StringBuilder(test); }
            }
            g.drawString(line.toString(), x, y);
            y += lineH;
        }
        return y - lineH;
    }
}
