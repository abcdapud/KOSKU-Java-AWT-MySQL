package id.kosku.ui;

import java.awt.*;

/** Kanvas penampil foto (kamar atau bukti pembayaran). */
public class ImageView extends Canvas {
    private String path;
    private String placeholder = "Belum ada foto";
    private final int prefW, prefH;

    public ImageView(int w, int h) { prefW = w; prefH = h; }

    public void setPath(String p) { path = p; repaint(); }
    public void setPlaceholder(String s) { placeholder = s; repaint(); }
    @Override public Dimension getPreferredSize() { return new Dimension(prefW, prefH); }
    @Override public void update(Graphics g) { paint(g); }

    @Override public void paint(Graphics g0) {
        Graphics2D g = Theme.quality(g0);
        Images.drawCover(g, Images.get(path), 0, 0, getWidth(), getHeight(), placeholder);
        g.setColor(Theme.BORDER);
        g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
    }
}
