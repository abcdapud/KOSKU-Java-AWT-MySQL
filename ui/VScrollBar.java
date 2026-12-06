package id.kosku.ui;

import java.awt.*;
import java.awt.event.*;

/** Scrollbar vertikal buatan sendiri agar tampilannya modern dan sama di semua sistem operasi. */
public class VScrollBar extends Canvas {
    private int value, visible = 1, max = 1, unit = 20, block = 100;
    private boolean hover, dragging;
    private int dragOffset;
    private Runnable listener = () -> { };

    public VScrollBar() {
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (max <= visible) return;
                int ty = thumbY(), th = thumbH();
                if (e.getY() >= ty && e.getY() <= ty + th) { dragging = true; dragOffset = e.getY() - ty; }
                else setValue(value + (e.getY() < ty ? -block : block));
            }
            @Override public void mouseReleased(MouseEvent e) { dragging = false; }
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (!dragging) return;
                int range = getHeight() - thumbH();
                if (range <= 0) return;
                setValue((int) Math.round((double) (e.getY() - dragOffset) / range * (max - visible)));
            }
        });
    }

    public void addAdjustmentListener(Runnable r) { listener = r; }
    public int getValue() { return value; }
    public void setUnitIncrement(int u) { unit = u; }
    public void setBlockIncrement(int b) { block = b; }

    public void setValues(int value, int visible, int min, int max) {
        this.visible = Math.max(1, visible); this.max = Math.max(this.visible, max);
        this.value = Math.max(0, Math.min(value, this.max - this.visible));
        repaint();
    }

    public void setValue(int v) {
        int nv = Math.max(0, Math.min(v, max - visible));
        if (nv == value) return;
        value = nv; repaint(); listener.run();
    }

    private int thumbH() { return Math.max(28, (int) ((long) getHeight() * visible / max)); }
    private int thumbY() { int range = getHeight() - thumbH(); return max <= visible ? 0 : (int) ((long) range * value / (max - visible)); }

    @Override public Dimension getPreferredSize() { return new Dimension(14, 100); }
    @Override public void update(Graphics g) { paint(g); }

    @Override public void paint(Graphics g0) {
        Graphics2D g = Theme.quality(g0);
        int w = getWidth(), h = getHeight();
        g.setColor(new Color(236, 240, 246)); g.fillRect(0, 0, w, h);
        if (max > visible) {
            g.setColor(dragging || hover ? new Color(140, 152, 172) : new Color(176, 186, 204));
            g.fillRoundRect(3, thumbY() + 1, w - 6, thumbH() - 2, w - 6, w - 6);
        }
    }
}
