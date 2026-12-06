package id.kosku.ui;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** Cache gambar. Berkas diperkecil saat pertama dimuat agar tampilan tetap ringan. */
public final class Images {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final BufferedImage MISSING = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);

    private Images() { }

    /** Mengembalikan gambar atau null bila tidak ada/rusak. */
    public static synchronized BufferedImage get(String path) {
        if (path == null || path.isBlank()) return null;
        BufferedImage img = CACHE.get(path);
        if (img == null) {
            try {
                File f = new File(path);
                BufferedImage src = f.isFile() ? ImageIO.read(f) : null;
                img = src == null ? MISSING : shrink(src, 900);
            } catch (Exception e) { img = MISSING; }
            CACHE.put(path, img);
        }
        return img == MISSING ? null : img;
    }

    public static synchronized void forget(String path) { CACHE.remove(path); }

    private static BufferedImage shrink(BufferedImage src, int max) {
        int w = src.getWidth(), h = src.getHeight();
        if (w <= max && h <= max) return src;
        double s = Math.min((double) max / w, (double) max / h);
        BufferedImage out = new BufferedImage((int) (w * s), (int) (h * s), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = Theme.quality(out.getGraphics());
        g.drawImage(src, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return out;
    }

    /** Menggambar gambar memenuhi area (crop tengah) atau placeholder bila kosong. */
    public static void drawCover(Graphics2D g, BufferedImage img, int x, int y, int w, int h, String placeholder) {
        Shape old = g.getClip();
        g.clipRect(x, y, w, h);
        if (img == null) {
            g.setPaint(new GradientPaint(x, y, new Color(226, 232, 242), x + w, y + h, new Color(204, 214, 230)));
            g.fillRect(x, y, w, h);
            g.setColor(new Color(130, 145, 170));
            g.setFont(Theme.bold(13));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(placeholder, x + (w - fm.stringWidth(placeholder)) / 2, y + h / 2 + fm.getAscent() / 2);
        } else {
            double s = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
            int dw = (int) Math.ceil(img.getWidth() * s), dh = (int) Math.ceil(img.getHeight() * s);
            g.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        }
        g.setClip(old);
    }
}
