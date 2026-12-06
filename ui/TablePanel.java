package id.kosku.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/** Tabel data buatan sendiri (AWT tidak punya JTable): header, baris zebra, seleksi, scroll, lencana status. */
public class TablePanel extends Panel {
    private static final int ROW = 34, HEAD = 36;
    private final String[] headers;
    private final double[] weights;
    private List<String[]> rows = new ArrayList<>();
    private List<Long> ids = new ArrayList<>();
    private int selected = -1, badgeCol = -1;
    private final Set<Integer> rightCols = new HashSet<>();
    private String emptyText = "Belum ada data";
    private final List<Consumer<Long>> listeners = new ArrayList<>();
    private final VScrollBar bar = new VScrollBar();
    private final Surface surface = new Surface();

    public TablePanel(String[] headers, double[] weights) {
        super(new BorderLayout());
        this.headers = headers;
        this.weights = weights;
        add(surface, BorderLayout.CENTER);
        add(bar, BorderLayout.EAST);
        bar.addAdjustmentListener(() -> surface.repaint());
    }

    public void setBadgeColumn(int c) { badgeCol = c; }
    public void setRightAligned(int... cols) { for (int c : cols) rightCols.add(c); }
    public void setEmptyText(String t) { emptyText = t; }
    public void addSelectionListener(Consumer<Long> l) { listeners.add(l); }
    public int rowCount() { return rows.size(); }

    public Long selectedId() { return selected >= 0 && selected < ids.size() ? ids.get(selected) : null; }

    public void select(Long id) {
        selected = id == null ? -1 : ids.indexOf(id);
        ensureVisible();
        surface.repaint();
    }

    /** Mengganti isi tabel; seleksi dipertahankan bila id yang sama masih ada. */
    public void setRows(List<String[]> newRows, List<Long> newIds) {
        Long keep = selectedId();
        rows = newRows;
        ids = newIds;
        selected = keep == null ? -1 : ids.indexOf(keep);
        updateBar();
        surface.repaint();
    }

    private void fire() { Long id = selectedId(); for (Consumer<Long> l : listeners) l.accept(id); }

    private void updateBar() {
        int view = Math.max(1, surface.getHeight() - HEAD), content = rows.size() * ROW;
        int max = Math.max(content, view);
        int value = Math.min(bar.getValue(), Math.max(0, content - view));
        bar.setValues(value, view, 0, max);
        bar.setUnitIncrement(ROW);
        bar.setBlockIncrement(view);
    }

    private void ensureVisible() {
        if (selected < 0) return;
        int view = Math.max(1, surface.getHeight() - HEAD), top = selected * ROW, v = bar.getValue();
        if (top < v) bar.setValue(top);
        else if (top + ROW > v + view) bar.setValue(top + ROW - view);
    }

    private final class Surface extends Canvas {
        private Image buffer;
        private int bw, bh;

        Surface() {
            setBackground(Color.WHITE);
            setFocusable(true);
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    if (e.getY() < HEAD) return;
                    int idx = (e.getY() - HEAD + bar.getValue()) / ROW;
                    if (idx >= 0 && idx < rows.size()) { selected = idx; repaint(); fire(); }
                }
            });
            addMouseWheelListener(e -> bar.setValue(bar.getValue() + e.getWheelRotation() * ROW * 2));
            addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { updateBar(); } });
            addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (rows.isEmpty()) return;
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) selected = Math.min(rows.size() - 1, selected + 1);
                    else if (e.getKeyCode() == KeyEvent.VK_UP) selected = Math.max(0, selected - 1);
                    else return;
                    ensureVisible(); repaint(); fire();
                }
            });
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
            g.setColor(Color.WHITE); g.fillRect(0, 0, w, h);
            double total = 0; for (double d : weights) total += d;
            int[] x = new int[headers.length + 1];
            for (int i = 0; i < headers.length; i++) x[i + 1] = x[i] + (int) Math.round(w * weights[i] / total);
            x[headers.length] = w;
            Shape old = g.getClip();
            g.clipRect(0, HEAD, w, h - HEAD);
            int scroll = bar.getValue();
            for (int r = 0; r < rows.size(); r++) {
                int y = HEAD + r * ROW - scroll;
                if (y + ROW < HEAD || y > h) continue;
                boolean sel = r == selected;
                g.setColor(sel ? Theme.PRIMARY_SOFT : (r % 2 == 1 ? Theme.STRIPE : Color.WHITE));
                g.fillRect(0, y, w, ROW);
                if (sel) { g.setColor(Theme.PRIMARY); g.fillRect(0, y, 4, ROW); }
                String[] cells = rows.get(r);
                for (int c = 0; c < headers.length && c < cells.length; c++) cell(g, cells[c], c, x[c], x[c + 1], y);
                g.setColor(Theme.BORDER); g.drawLine(0, y + ROW - 1, w, y + ROW - 1);
            }
            g.setClip(old);
            if (rows.isEmpty()) {
                g.setFont(Theme.font(13)); g.setColor(Theme.MUTED);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(emptyText, (w - fm.stringWidth(emptyText)) / 2, HEAD + 60);
            }
            g.setColor(new Color(232, 238, 247)); g.fillRect(0, 0, w, HEAD);
            g.setColor(Theme.BORDER); g.drawLine(0, HEAD - 1, w, HEAD - 1);
            g.setFont(Theme.bold(12));
            FontMetrics fm = g.getFontMetrics();
            for (int c = 0; c < headers.length; c++) {
                g.setColor(Theme.TEXT);
                String t = Theme.ellipsize(headers[c], fm, x[c + 1] - x[c] - 16);
                int tx = rightCols.contains(c) ? x[c + 1] - 10 - fm.stringWidth(t) : x[c] + 12;
                g.drawString(t, tx, (HEAD + fm.getAscent() - fm.getDescent()) / 2);
            }
            g.setColor(Theme.BORDER); g.drawRect(0, 0, w - 1, h - 1);
        }

        private void cell(Graphics2D g, String text, int c, int x0, int x1, int y) {
            if (c == badgeCol) {
                FontMetrics fm = g.getFontMetrics(Theme.bold(11));
                Theme.badge(g, text, x0 + 8, y + (ROW - (fm.getHeight() + 2)) / 2, Theme.statusColor(text), 11);
                return;
            }
            g.setFont(Theme.font(13));
            FontMetrics fm = g.getFontMetrics();
            String t = Theme.ellipsize(text, fm, x1 - x0 - 20);
            g.setColor(Theme.TEXT);
            int tx = rightCols.contains(c) ? x1 - 10 - fm.stringWidth(t) : x0 + 12;
            g.drawString(t, tx, y + (ROW + fm.getAscent() - fm.getDescent()) / 2);
        }
    }
}
