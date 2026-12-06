package id.kosku.ui;

import java.awt.*;

/** Panel dengan jarak tepi (padding) dan latar tertentu. */
public class Pad extends Panel {
    private final Insets pad;

    public Pad(LayoutManager lm, int top, int left, int bottom, int right, Color bg) {
        super(lm);
        pad = new Insets(top, left, bottom, right);
        setBackground(bg);
    }

    public Pad(LayoutManager lm, int all, Color bg) { this(lm, all, all, all, all, bg); }

    @Override public Insets getInsets() { return pad; }

    public static Pad wrap(Component c, int all, Color bg) {
        Pad p = new Pad(new BorderLayout(), all, bg);
        p.add(c, BorderLayout.CENTER);
        return p;
    }
}
