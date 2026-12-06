package id.kosku.ui;

import id.kosku.model.Models.Room;
import id.kosku.util.Fmt;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Kisi kartu kamar (foto, nama, harga, status, fasilitas) dengan scroll vertikal. */
public class RoomGrid extends Panel {
    private static final int CW = 250, CH = 252, GAP = 16, PHOTO = 124;
    private List<Room> rooms = new ArrayList<>();
    private long selectedId = -1;
    private final List<Consumer<Room>> listeners = new ArrayList<>();
    private final VScrollBar bar = new VScrollBar();
    private final Surface surface = new Surface();

    public RoomGrid() {
        super(new BorderLayout());
        add(surface, BorderLayout.CENTER);
        add(bar, BorderLayout.EAST);
        bar.addAdjustmentListener(() -> surface.repaint());
    }

    public void addSelectionListener(Consumer<Room> l) { listeners.add(l); }
    public Room selected() { return rooms.stream().filter(r -> r.id() == selectedId).findFirst().orElse(null); }

    public void setRooms(List<Room> list) {
        rooms = list;
        if (rooms.stream().noneMatch(r -> r.id() == selectedId)) selectedId = -1;
        updateBar();
        surface.repaint();
    }

    private int cols() { return Math.max(1, (surface.getWidth() - GAP) / (CW + GAP)); }
    private int contentHeight() { int rowsN = (rooms.size() + cols() - 1) / cols(); return GAP + rowsN * (CH + GAP); }

    private void updateBar() {
        int view = Math.max(1, surface.getHeight()), max = Math.max(contentHeight(), view);
        bar.setValues(Math.min(bar.getValue(), Math.max(0, max - view)), view, 0, max);
        bar.setUnitIncrement(40);
        bar.setBlockIncrement(view);
    }

    private final class Surface extends Canvas {
        private Image buffer;
        private int bw, bh;

        Surface() {
            setFocusable(true);
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    int c = cols(), cx = (e.getX() - GAP) / (CW + GAP), cy = (e.getY() + bar.getValue() - GAP) / (CH + GAP);
                    int inX = (e.getX() - GAP) % (CW + GAP), inY = (e.getY() + bar.getValue() - GAP) % (CH + GAP);
                    if (e.getX() < GAP || e.getY() + bar.getValue() < GAP || inX >= CW || inY >= CH || cx >= c) return;
                    int idx = cy * c + cx;
                    if (idx >= 0 && idx < rooms.size()) { selectedId = rooms.get(idx).id(); repaint(); for (Consumer<Room> l : listeners) l.accept(rooms.get(idx)); }
                }
            });
            addMouseWheelListener(e -> bar.setValue(bar.getValue() + e.getWheelRotation() * 60));
            addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { updateBar(); } });
        }

        @Override public void update(Graphics g) { paint(g); }

        @Override public void paint(Graphics g0) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            if (buffer == null || bw != w || bh != h) { buffer = createImage(w, h); bw = w; bh = h; }
            if (buffer == null) { render(Theme.quality(g0), w, h); return; }
            Graphics2D g = Theme.quality(buffer.getGraphics());
            render(g, w, h);
            g.dispose();
            g0.drawImage(buffer, 0, 0, null);
        }

        private void render(Graphics2D g, int w, int h) {
            g.setColor(Theme.BG); g.fillRect(0, 0, w, h);
            if (rooms.isEmpty()) {
                g.setFont(Theme.font(14)); g.setColor(Theme.MUTED);
                String t = "Tidak ada kamar yang cocok dengan filter.";
                g.drawString(t, (w - g.getFontMetrics().stringWidth(t)) / 2, 80);
                return;
            }
            int c = cols(), scroll = bar.getValue();
            for (int i = 0; i < rooms.size(); i++) {
                int x = GAP + (i % c) * (CW + GAP), y = GAP + (i / c) * (CH + GAP) - scroll;
                if (y + CH < 0 || y > h) continue;
                card(g, rooms.get(i), x, y);
            }
        }

        private void card(Graphics2D g, Room r, int x, int y) {
            boolean sel = r.id() == selectedId;
            g.setColor(Color.WHITE); g.fillRoundRect(x, y, CW, CH, 14, 14);
            Shape old = g.getClip();
            g.clip(new java.awt.geom.RoundRectangle2D.Float(x, y, CW, CH, 14, 14));
            Images.drawCover(g, Images.get(r.photoPath()), x, y, CW, PHOTO, "Belum ada foto");
            g.setClip(old);
            g.setColor(sel ? Theme.PRIMARY : Theme.BORDER);
            g.setStroke(new BasicStroke(sel ? 2.5f : 1f));
            g.drawRoundRect(x, y, CW, CH, 14, 14);
            g.setStroke(new BasicStroke(1f));
            String st = r.status().label();
            g.setFont(Theme.bold(11));
            int bw = g.getFontMetrics().stringWidth(st) + 16;
            g.setColor(Color.WHITE); g.fillRoundRect(x + CW - bw - 10, y + 10, bw, 22, 22, 22);
            Theme.badge(g, st, x + CW - bw - 10, y + 10 + 1, Theme.statusColor(st), 11);
            g.setFont(Theme.bold(15)); g.setColor(Theme.TEXT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(Theme.ellipsize(r.name(), fm, CW - 28), x + 14, y + PHOTO + 26);
            g.setFont(Theme.font(12)); g.setColor(Theme.MUTED);
            g.drawString("Kode " + r.code(), x + 14, y + PHOTO + 45);
            g.setFont(Theme.bold(16)); g.setColor(Theme.PRIMARY);
            String price = Fmt.money(r.price());
            g.drawString(price, x + 14, y + PHOTO + 72);
            g.setFont(Theme.font(12)); g.setColor(Theme.MUTED);
            g.drawString("/ bulan", x + 22 + g.getFontMetrics(Theme.bold(16)).stringWidth(price), y + PHOTO + 72);
            String fac = r.facilityNames().isEmpty() ? "Fasilitas belum diisi" : String.join(" · ", r.facilityNames());
            g.drawString(Theme.ellipsize(fac, g.getFontMetrics(), CW - 28), x + 14, y + PHOTO + 96);
        }
    }
}
