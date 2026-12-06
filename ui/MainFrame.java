package id.kosku.ui;

import id.kosku.model.Models.Role;
import id.kosku.model.Models.User;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/** Jendela utama: sidebar menu sesuai peran dan area konten berganti-ganti (CardLayout). */
public class MainFrame extends Frame {
    private final CardLayout cards = new CardLayout();
    private final Panel content = new Panel(cards);
    private final Map<String, Screen> screens = new LinkedHashMap<>();
    private final Map<String, FlatButton> navButtons = new LinkedHashMap<>();
    private final User user;

    public MainFrame(User user) {
        super("KOSKU - Smart Boarding House");
        this.user = user;
        setLayout(new BorderLayout());
        Dialogs.setOwner(this);
        content.setBackground(Theme.BG);

        if (user.role() == Role.ADMIN) {
            register("dash", "Dashboard", new DashboardScreen(this::show));
            register("rooms", "Kelola Kamar", new RoomAdminScreen());
            register("requests", "Pengajuan Sewa", new RequestAdminScreen());
            register("tenants", "Data Penghuni", new TenantsScreen());
            register("invoices", "Tagihan", new InvoiceAdminScreen());
            register("payments", "Verifikasi Pembayaran", new PaymentAdminScreen());
            register("report", "Laporan Pemasukan", new ReportScreen());
            register("settings", "Pengaturan Kos", new SettingsScreen());
            register("profile", "Akun Saya", new ProfileScreen());
        } else {
            register("dash", "Dashboard", new DashboardScreen(this::show));
            register("rooms", "Cari Kamar", new RoomBrowseScreen());
            register("myreq", "Pengajuan Saya", new MyRequestsScreen());
            register("myinv", "Tagihan Saya", new MyInvoicesScreen());
            register("profile", "Profil Saya", new ProfileScreen());
        }

        add(sidebar(), BorderLayout.WEST);
        Panel right = new Panel(new BorderLayout());
        right.add(topBar(), BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { System.exit(0); } });
        show("dash");
    }

    private void register(String key, String label, Screen s) {
        screens.put(key, s);
        content.add(s, key);
        FlatButton b = new FlatButton(label, FlatButton.Kind.NAV);
        b.addActionListener(e -> show(key));
        navButtons.put(key, b);
    }

    public void show(String key) {
        Screen s = screens.get(key);
        if (s == null) return;
        navButtons.forEach((k, b) -> b.setActive(k.equals(key)));
        cards.show(content, key);
        App.guard(s::onShow);
    }

    private Panel sidebar() {
        Panel side = new Pad(new BorderLayout(), 0, 0, 14, 0, Theme.NAVY);
        Canvas brand = new Canvas() {
            @Override public Dimension getPreferredSize() { return new Dimension(210, 84); }
            @Override public void update(Graphics g) { paint(g); }
            @Override public void paint(Graphics g0) {
                Graphics2D g = Theme.quality(g0);
                g.setColor(Theme.NAVY); g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE); g.setFont(Theme.bold(26)); g.drawString("KOSKU", 24, 44);
                g.setFont(Theme.font(11)); g.setColor(new Color(160, 184, 220)); g.drawString("Boarding House Management", 24, 63);
            }
        };
        side.add(brand, BorderLayout.NORTH);
        Panel nav = new Panel(new GridLayout(0, 1, 0, 2));
        nav.setBackground(Theme.NAVY);
        navButtons.values().forEach(nav::add);
        Panel navWrap = new Pad(new BorderLayout(), 14, 0, 0, 0, Theme.NAVY);
        navWrap.add(nav, BorderLayout.NORTH);
        side.add(navWrap, BorderLayout.CENTER);
        Panel bottom = new Panel(new GridLayout(0, 1, 0, 8));
        bottom.setBackground(Theme.NAVY);
        if (user.role() == Role.USER) {
            FlatButton help = new FlatButton("Bantuan WhatsApp", FlatButton.Kind.NAV);
            help.addActionListener(e -> App.whatsApp(App.settings.get(id.kosku.service.SettingsService.WHATSAPP),
                    "Halo admin " + App.settings.get(id.kosku.service.SettingsService.NAME) + ", saya " + user.fullName() + " butuh bantuan."));
            bottom.add(help);
        }
        FlatButton out = new FlatButton("Keluar", FlatButton.Kind.NAV);
        out.addActionListener(e -> { if (Dialogs.confirm("Keluar dari akun " + user.username() + "?")) logout(); });
        bottom.add(out);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private void logout() {
        App.auth.logout();
        dispose();
        new AuthFrame().setVisible(true);
    }

    private Panel topBar() {
        Panel bar = new Pad(new BorderLayout(), 0, 26, 0, 26, Theme.CARD) {
            @Override public void paint(Graphics g) { super.paint(g); g.setColor(Theme.BORDER); g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1); }
        };
        Label name = new Label(App.settings.get(id.kosku.service.SettingsService.NAME));
        name.setFont(Theme.bold(15)); name.setForeground(Theme.TEXT);
        Canvas chip = new Canvas() {
            @Override public Dimension getPreferredSize() { return new Dimension(330, 54); }
            @Override public void update(Graphics g) { paint(g); }
            @Override public void paint(Graphics g0) {
                Graphics2D g = Theme.quality(g0);
                g.setColor(Theme.CARD); g.fillRect(0, 0, getWidth(), getHeight());
                String role = user.role() == Role.ADMIN ? "ADMIN" : "USER";
                g.setFont(Theme.bold(11));
                int bw = g.getFontMetrics().stringWidth(role) + 16;
                Theme.badge(g, role, getWidth() - bw, 17, user.role() == Role.ADMIN ? Theme.DANGER : Theme.PRIMARY, 11);
                g.setFont(Theme.bold(13)); g.setColor(Theme.TEXT);
                FontMetrics fm = g.getFontMetrics();
                String n = Theme.ellipsize(user.fullName(), fm, getWidth() - bw - 24);
                g.drawString(n, getWidth() - bw - 12 - fm.stringWidth(n), 25);
                g.setFont(Theme.font(11)); g.setColor(Theme.MUTED);
                String un = user.username();
                g.drawString(un, getWidth() - bw - 12 - g.getFontMetrics().stringWidth(un), 41);
            }
        };
        bar.add(name, BorderLayout.WEST);
        bar.add(chip, BorderLayout.EAST);
        bar.setPreferredSize(new Dimension(100, 54));
        return bar;
    }
}
