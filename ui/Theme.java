package id.kosku.ui;

import java.awt.*;

/** Warna, font, dan helper gambar yang dipakai seluruh tampilan AWT. */
public final class Theme {
    public static final Color NAVY = new Color(18, 34, 61);
    public static final Color PRIMARY = new Color(37, 99, 176);
    public static final Color PRIMARY_DARK = new Color(27, 76, 140);
    public static final Color PRIMARY_SOFT = new Color(226, 238, 252);
    public static final Color BG = new Color(243, 246, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 114, 128);
    public static final Color BORDER = new Color(218, 224, 232);
    public static final Color STRIPE = new Color(248, 250, 253);
    public static final Color SUCCESS = new Color(22, 148, 92);
    public static final Color WARN = new Color(210, 118, 8);
    public static final Color DANGER = new Color(198, 48, 48);

    private Theme() { }

    public static Font font(int size) { return new Font("SansSerif", Font.PLAIN, size); }
    public static Font bold(int size) { return new Font("SansSerif", Font.BOLD, size); }

    public static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return g2;
    }

    /** Warna lencana berdasarkan label status (bahasa Indonesia). */
    public static Color statusColor(String label) {
        if (label == null) return MUTED;
        switch (label.toLowerCase()) {
            case "tersedia": case "aktif": case "lunas": case "terverifikasi": case "disetujui": case "tunai": return SUCCESS;
            case "dipesan": case "menunggu": case "menunggu verifikasi": case "belum bayar": return WARN;
            case "terisi": case "transfer": return PRIMARY;
            case "terlambat": case "ditolak": case "maintenance": return DANGER;
            default: return MUTED;
        }
    }

    /** Menggambar lencana berwarna dan mengembalikan lebarnya. */
    public static int badge(Graphics2D g, String text, int x, int y, Color c, int fontSize) {
        g.setFont(bold(fontSize));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 16, h = fm.getHeight() + 2;
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 32));
        g.fillRoundRect(x, y, w, h, h, h);
        g.setColor(c);
        g.drawString(text, x + 8, y + fm.getAscent() + 1);
        return w;
    }

    public static String ellipsize(String s, FontMetrics fm, int maxWidth) {
        if (s == null) return "";
        if (fm.stringWidth(s) <= maxWidth) return s;
        String dots = "...";
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + dots) > maxWidth) n--;
        return s.substring(0, Math.max(0, n)) + dots;
    }
}
