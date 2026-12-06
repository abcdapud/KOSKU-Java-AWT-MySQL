package id.kosku.ui;

import java.awt.*;

/** Dasar semua layar konten: judul, subjudul, dan area isi. */
public abstract class Screen extends Panel {
    protected Screen(String title, String subtitle) {
        super(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        Panel head = new Panel(new GridLayout(2, 1, 0, 2));
        head.setBackground(Theme.BG);
        Label t = new Label(title); t.setFont(Theme.bold(22)); t.setForeground(Theme.TEXT);
        Label s = new Label(subtitle); s.setFont(Theme.font(13)); s.setForeground(Theme.MUTED);
        head.add(t); head.add(s);
        super.add(head, BorderLayout.NORTH);
    }

    protected void body(Component c) { super.add(c, BorderLayout.CENTER); }
    @Override public Insets getInsets() { return new Insets(22, 26, 22, 26); }

    /** Dipanggil setiap layar ditampilkan: muat ulang data. */
    public abstract void onShow();
}
