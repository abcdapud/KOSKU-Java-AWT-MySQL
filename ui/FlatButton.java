package id.kosku.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/** Tombol datar buatan sendiri (Canvas) agar tampilannya sama di semua sistem operasi. */
public class FlatButton extends Canvas {
    public enum Kind { PRIMARY, SECONDARY, DANGER, NAV }

    private String text;
    private final Kind kind;
    private boolean hover, pressed, active;
    private final List<ActionListener> listeners = new ArrayList<>();

    public FlatButton(String text, Kind kind) {
        this.text = text;
        this.kind = kind;
        setFont(Theme.bold(13));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) {
                boolean fire = pressed && hover && isEnabled();
                pressed = false; repaint();
                if (fire) for (ActionListener l : new ArrayList<>(listeners)) l.actionPerformed(new ActionEvent(FlatButton.this, ActionEvent.ACTION_PERFORMED, FlatButton.this.text));
            }
        });
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void addActionListener(ActionListener l) { listeners.add(l); }
    public void setText(String t) { text = t; invalidate(); repaint(); }
    public String getText() { return text; }
    public void setActive(boolean a) { active = a; repaint(); }
    @Override public void setEnabled(boolean b) { super.setEnabled(b); repaint(); }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return kind == Kind.NAV ? new Dimension(190, 40) : new Dimension(fm.stringWidth(text) + 40, 38);
    }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override public void update(Graphics g) { paint(g); }

    @Override public void paint(Graphics g0) {
        Graphics2D g = Theme.quality(g0);
        int w = getWidth(), h = getHeight();
        Color parent = getParent() != null ? getParent().getBackground() : Theme.BG;
        g.setColor(parent); g.fillRect(0, 0, w, h);
        Color fill, fg;
        boolean on = isEnabled();
        switch (kind) {
            case PRIMARY: fill = !on ? new Color(160, 184, 214) : pressed ? Theme.PRIMARY_DARK : hover ? new Color(50, 115, 195) : Theme.PRIMARY; fg = Color.WHITE; break;
            case DANGER: fill = !on ? new Color(226, 180, 180) : pressed ? new Color(150, 30, 30) : hover ? new Color(215, 65, 65) : Theme.DANGER; fg = Color.WHITE; break;
            case NAV: fill = active ? new Color(255, 255, 255, 40) : hover ? new Color(255, 255, 255, 18) : new Color(0, 0, 0, 0); fg = Color.WHITE; break;
            default: fill = pressed ? new Color(220, 228, 240) : hover ? Theme.PRIMARY_SOFT : Color.WHITE; fg = on ? Theme.PRIMARY : Theme.MUTED; break;
        }
        if (kind == Kind.NAV) {
            g.setColor(Theme.NAVY); g.fillRect(0, 0, w, h);
            if (fill.getAlpha() > 0) { g.setColor(fill); g.fillRoundRect(8, 3, w - 16, h - 6, 10, 10); }
            if (active) { g.setColor(new Color(120, 180, 255)); g.fillRoundRect(2, 9, 4, h - 18, 4, 4); }
        } else {
            g.setColor(fill); g.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            if (kind == Kind.SECONDARY) { g.setColor(on ? Theme.PRIMARY : Theme.BORDER); g.drawRoundRect(0, 0, w - 1, h - 1, 10, 10); }
        }
        g.setFont(kind == Kind.NAV && !active ? Theme.font(13) : Theme.bold(13));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(kind == Kind.NAV && !active ? new Color(205, 217, 235) : fg);
        int tx = kind == Kind.NAV ? 24 : (w - fm.stringWidth(text)) / 2;
        g.drawString(text, tx, (h + fm.getAscent() - fm.getDescent()) / 2);
    }
}
