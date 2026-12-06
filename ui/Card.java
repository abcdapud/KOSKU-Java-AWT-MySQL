package id.kosku.ui;

import java.awt.*;

/** Panel putih dengan garis tepi tipis, dipakai sebagai kartu konten. */
public class Card extends Pad {
    public Card(LayoutManager lm, int padding) { super(lm, padding, Theme.CARD); }

    @Override public void paint(Graphics g) {
        super.paint(g);
        g.setColor(Theme.BORDER);
        g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
    }
}
