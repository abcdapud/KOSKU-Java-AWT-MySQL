package id.kosku.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

/** Dialog modal bergaya KOSKU: informasi, kesalahan, konfirmasi, dan isian singkat. */
public final class Dialogs {
    private static Frame owner;

    private Dialogs() { }

    public static void setOwner(Frame f) { owner = f; }
    static Frame owner() { if (owner == null) owner = new Frame(); return owner; }

    public static void info(String msg) { new Box("Informasi", msg, Theme.PRIMARY, null, "OK").open(); }
    public static void error(String msg) { new Box("Terjadi Kesalahan", msg, Theme.DANGER, null, "Tutup").open(); }
    public static boolean confirm(String msg) { return new Box("Konfirmasi", msg, Theme.WARN, "Batal", "Ya").open(); }

    /** Meminta satu isian teks; null bila dibatalkan. */
    public static String ask(String title, String prompt, String initial) {
        final String[] result = { null };
        FormDialog d = new FormDialog(title, 460, 210, "OK") {
            final TextField input = FormPanel.field(28);
            { input.setText(initial == null ? "" : initial); form.addRow(prompt, input); }
            @Override protected boolean submit() { result[0] = input.getText().trim(); return true; }
        };
        return d.open() ? result[0] : null;
    }

    static FontMetrics metrics(Font f) {
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        return img.getGraphics().getFontMetrics(f);
    }

    /** Teks panjang yang dibungkus per kata. */
    private static final class TextBlock extends Canvas {
        private final java.util.List<String> lines = new java.util.ArrayList<>();
        TextBlock(String msg, int width) {
            FontMetrics fm = metrics(Theme.font(13));
            for (String para : msg.split("\n")) {
                StringBuilder line = new StringBuilder();
                for (String word : para.split(" ")) {
                    String t = line.length() == 0 ? word : line + " " + word;
                    if (fm.stringWidth(t) > width && line.length() > 0) { lines.add(line.toString()); line = new StringBuilder(word); } else line = new StringBuilder(t);
                }
                lines.add(line.toString());
            }
            setPreferredSize(new Dimension(width, lines.size() * 19 + 10));
        }
        @Override public void update(Graphics g) { paint(g); }
        @Override public void paint(Graphics g0) {
            Graphics2D g = Theme.quality(g0);
            g.setColor(Theme.CARD); g.fillRect(0, 0, getWidth(), getHeight());
            g.setFont(Theme.font(13)); g.setColor(Theme.TEXT);
            int y = 18; for (String l : lines) { g.drawString(l, 0, y); y += 19; }
        }
    }

    private static final class Box extends Dialog {
        private boolean yes;
        private final String cancelText;

        Box(String title, String msg, Color accent, String cancelText, String okText) {
            super(owner(), title, true);
            this.cancelText = cancelText;
            setLayout(new BorderLayout());
            setBackground(Theme.CARD);
            TextBlock tb = new TextBlock(msg, 340);
            Canvas strip = new Canvas() { @Override public void paint(Graphics g) { g.setColor(accent); g.fillRect(0, 0, getWidth(), getHeight()); } };
            strip.setPreferredSize(new Dimension(6, 10));
            add(strip, BorderLayout.WEST);
            add(new Pad(new BorderLayout(), 18, 20, 8, 20, Theme.CARD) {{ add(tb, BorderLayout.CENTER); }}, BorderLayout.CENTER);
            Panel buttons = new Pad(new FlowLayout(FlowLayout.RIGHT, 10, 0), 6, 20, 16, 20, Theme.CARD);
            if (cancelText != null) { FlatButton c = new FlatButton(cancelText, FlatButton.Kind.SECONDARY); c.addActionListener(e -> dispose()); buttons.add(c); }
            FlatButton ok = new FlatButton(okText, cancelText != null && accent == Theme.DANGER ? FlatButton.Kind.DANGER : FlatButton.Kind.PRIMARY);
            ok.addActionListener(e -> { yes = true; dispose(); });
            buttons.add(ok);
            add(buttons, BorderLayout.SOUTH);
            addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { dispose(); } });
            pack();
            setResizable(false);
            setLocationRelativeTo(owner());
        }

        boolean open() { setVisible(true); return yes; }
    }
}
