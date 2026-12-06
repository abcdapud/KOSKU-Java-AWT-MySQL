package id.kosku.ui;

import java.awt.*;

/** Kartu ringkasan angka di dashboard. */
public class StatCard extends Canvas {
    private final String title;
    private String value, note = "";
    private final Color accent;

    public StatCard(String title, String value, Color accent) { this.title = title; this.value = value; this.accent = accent; }

    public void set(String value, String note) { this.value = value; this.note = note == null ? "" : note; repaint(); }
    @Override public Dimension getPreferredSize() { return new Dimension(190, 96); }
    @Override public void update(Graphics g) { paint(g); }

    @Override public void paint(Graphics g0) {
        Graphics2D g = Theme.quality(g0);
        int w = getWidth(), h = getHeight();
        g.setColor(Theme.BG); g.fillRect(0, 0, w, h);
        g.setColor(Theme.CARD); g.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        g.setColor(Theme.BORDER); g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        g.setColor(accent); g.fillRoundRect(0, 12, 5, h - 24, 5, 5);
        g.setFont(Theme.font(12)); g.setColor(Theme.MUTED);
        g.drawString(title, 20, 28);
        g.setFont(Theme.bold(26)); g.setColor(Theme.TEXT);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(Theme.ellipsize(value, fm, w - 32), 20, 64);
        if (!note.isEmpty()) { g.setFont(Theme.font(11)); g.setColor(Theme.MUTED); g.drawString(Theme.ellipsize(note, g.getFontMetrics(), w - 32), 20, 84); }
    }
}
