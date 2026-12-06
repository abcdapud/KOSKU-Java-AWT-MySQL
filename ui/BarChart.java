package id.kosku.ui;

import java.awt.*;
import java.math.BigDecimal;

/** Diagram batang sederhana untuk pemasukan per bulan. */
public class BarChart extends Canvas {
    private String[] labels = new String[0];
    private double[] values = new double[0];
    private String title = "";

    public void setData(String title, String[] labels, BigDecimal[] vals) {
        this.title = title; this.labels = labels;
        values = new double[vals.length];
        for (int i = 0; i < vals.length; i++) values[i] = vals[i].doubleValue();
        repaint();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(480, 260); }
    @Override public void update(Graphics g) { paint(g); }

    private static String compact(double v) {
        if (v >= 1_000_000) return String.format("%.1fjt", v / 1_000_000).replace(".0", "").replace(".", ",");
        if (v >= 1_000) return String.format("%.0frb", v / 1_000);
        return String.format("%.0f", v);
    }

    @Override public void paint(Graphics g0) {
        Graphics2D g = Theme.quality(g0);
        int w = getWidth(), h = getHeight();
        g.setColor(Theme.CARD); g.fillRect(0, 0, w, h);
        g.setColor(Theme.BORDER); g.drawRect(0, 0, w - 1, h - 1);
        g.setFont(Theme.bold(14)); g.setColor(Theme.TEXT);
        g.drawString(title, 18, 28);
        int left = 18, right = 18, top = 52, bottom = 34;
        int cw = w - left - right, ch = h - top - bottom;
        double max = 0; for (double v : values) max = Math.max(max, v);
        if (max <= 0) max = 1;
        g.setColor(Theme.BORDER);
        for (int i = 0; i <= 4; i++) { int y = top + ch - ch * i / 4; g.drawLine(left, y, left + cw, y); }
        int n = values.length; if (n == 0) return;
        int slot = cw / n, bw = Math.max(8, slot - 14);
        for (int i = 0; i < n; i++) {
            int bh = (int) Math.round(ch * values[i] / max), x = left + i * slot + (slot - bw) / 2, y = top + ch - bh;
            g.setColor(values[i] > 0 ? Theme.PRIMARY : new Color(215, 222, 233));
            g.fillRoundRect(x, values[i] > 0 ? y : top + ch - 3, bw, values[i] > 0 ? bh : 3, 6, 6);
            g.setFont(Theme.font(11)); g.setColor(Theme.MUTED);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(labels[i], x + (bw - fm.stringWidth(labels[i])) / 2, top + ch + 18);
            if (values[i] > 0) { String t = compact(values[i]); g.setColor(Theme.TEXT); g.drawString(t, x + (bw - fm.stringWidth(t)) / 2, y - 6); }
        }
    }
}
