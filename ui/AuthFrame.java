package id.kosku.ui;

import id.kosku.model.Models.User;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Jendela awal: masuk dan registrasi. */
public class AuthFrame extends Frame {
    private final CardLayout cards = new CardLayout();
    private final Panel right = new Panel(cards);
    private final TextField loginUser = FormPanel.field(24), loginPass = FormPanel.field(24);
    private final TextField regName = FormPanel.field(24), regPhone = FormPanel.field(24), regEmail = FormPanel.field(24),
            regPass = FormPanel.field(24), regPass2 = FormPanel.field(24);

    public AuthFrame() {
        super("KOSKU - Masuk");
        setLayout(new BorderLayout());
        Dialogs.setOwner(this);
        add(new Brand(), BorderLayout.WEST);
        right.setBackground(Theme.CARD);
        right.add(loginPanel(), "login");
        right.add(registerPanel(), "register");
        add(right, BorderLayout.CENTER);
        setSize(960, 640);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { System.exit(0); } });
    }

    private static final class Brand extends Canvas {
        Brand() { setPreferredSize(new Dimension(360, 100)); }
        @Override public void update(Graphics g) { paint(g); }
        @Override public void paint(Graphics g0) {
            Graphics2D g = Theme.quality(g0);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, Theme.NAVY, w, h, Theme.PRIMARY));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(255, 255, 255, 22));
            g.fillOval(-80, h - 220, 300, 300); g.fillOval(w - 140, -60, 240, 240);
            g.setColor(Color.WHITE);
            g.setFont(Theme.bold(44)); g.drawString("KOSKU", 40, 150);
            g.setFont(Theme.font(15)); g.setColor(new Color(214, 228, 248));
            g.drawString("Smart Boarding House", 42, 178);
            g.drawString("Management System", 42, 200);
            g.setFont(Theme.font(13)); g.setColor(new Color(190, 208, 236));
            String[] pts = { "Cari dan ajukan sewa kamar", "Pantau tagihan dan pembayaran", "Kelola kos dalam satu aplikasi" };
            int y = h - 150;
            for (String p : pts) { g.setColor(new Color(120, 180, 255)); g.fillOval(42, y - 9, 8, 8); g.setColor(new Color(214, 228, 248)); g.drawString(p, 62, y); y += 28; }
        }
    }

    private static Panel labeled(String label, Component field) {
        Panel p = new Panel(new BorderLayout(0, 4));
        p.setBackground(Theme.CARD);
        Label l = new Label(label); l.setFont(Theme.bold(12)); l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        return p;
    }

    private static Label title(String t, String sub, Panel into) {
        Label a = new Label(t); a.setFont(Theme.bold(26)); a.setForeground(Theme.TEXT);
        Label b = new Label(sub); b.setFont(Theme.font(13)); b.setForeground(Theme.MUTED);
        into.add(a); into.add(b);
        return a;
    }

    private Panel loginPanel() {
        Panel col = new Panel(new GridLayout(0, 1, 0, 12));
        col.setBackground(Theme.CARD);
        title("Selamat datang", "Masuk untuk melanjutkan ke KOSKU", col);
        loginPass.setEchoChar('*');
        col.add(labeled("USERNAME", loginUser));
        col.add(labeled("PASSWORD", loginPass));
        Checkbox show = new Checkbox("Tampilkan password");
        show.setFont(Theme.font(12)); show.setBackground(Theme.CARD);
        show.addItemListener(e -> loginPass.setEchoChar(show.getState() ? (char) 0 : '*'));
        col.add(show);
        FlatButton login = new FlatButton("Masuk", FlatButton.Kind.PRIMARY);
        login.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        loginUser.addActionListener(e -> loginPass.requestFocus());
        col.add(login);
        FlatButton toReg = new FlatButton("Belum punya akun? Daftar sekarang", FlatButton.Kind.SECONDARY);
        toReg.addActionListener(e -> { cards.show(right, "register"); regName.requestFocus(); });
        col.add(toReg);
        if (App.demo) {
            Label d = new Label("Mode demo (data di memori):  admin.kosku / Admin123!   |   budi.4821 / Budi12345");
            d.setFont(Theme.font(11)); d.setForeground(Theme.WARN);
            col.add(d);
        }
        return wrapForm(col);
    }

    private Panel registerPanel() {
        Panel col = new Panel(new GridLayout(0, 1, 0, 8));
        col.setBackground(Theme.CARD);
        title("Buat akun baru", "Username dibuat otomatis setelah pendaftaran", col);
        regPass.setEchoChar('*'); regPass2.setEchoChar('*');
        col.add(labeled("NAMA LENGKAP", regName));
        col.add(labeled("NOMOR TELEPON", regPhone));
        col.add(labeled("EMAIL", regEmail));
        col.add(labeled("PASSWORD (minimal 8 karakter, huruf dan angka)", regPass));
        col.add(labeled("ULANGI PASSWORD", regPass2));
        FlatButton reg = new FlatButton("Daftar", FlatButton.Kind.PRIMARY);
        reg.addActionListener(e -> doRegister());
        col.add(reg);
        FlatButton back = new FlatButton("Sudah punya akun? Masuk", FlatButton.Kind.SECONDARY);
        back.addActionListener(e -> cards.show(right, "login"));
        col.add(back);
        return wrapForm(col);
    }

    private static Panel wrapForm(Panel col) {
        Panel outer = new Pad(new BorderLayout(), 36, 60, 36, 60, Theme.CARD);
        outer.add(col, BorderLayout.NORTH);
        return outer;
    }

    private void doLogin() {
        App.guard(() -> {
            User u = App.auth.login(loginUser.getText(), loginPass.getText());
            loginPass.setText("");
            dispose();
            new MainFrame(u).setVisible(true);
        });
    }

    private void doRegister() {
        App.guard(() -> {
            if (!regPass.getText().equals(regPass2.getText())) throw new id.kosku.model.BusinessException("Konfirmasi password tidak sama.");
            User u = App.auth.register(regName.getText(), regPhone.getText(), regEmail.getText(), regPass.getText());
            regName.setText(""); regPhone.setText(""); regEmail.setText(""); regPass.setText(""); regPass2.setText("");
            loginUser.setText(u.username());
            cards.show(right, "login");
            new UsernameDialog(u.username()).open();
            loginPass.requestFocus();
        });
    }

    /** Menampilkan username otomatis dengan besar agar tidak terlewat. */
    private static final class UsernameDialog extends FormDialog {
        private final String username;
        UsernameDialog(String username) {
            super("Registrasi Berhasil", 460, 260, "Salin Username");
            this.username = username;
            Label a = new Label("Akun Anda telah dibuat. Username untuk login:");
            a.setFont(Theme.font(13)); a.setForeground(Theme.TEXT);
            Label b = new Label(username); b.setFont(new Font("Monospaced", Font.BOLD, 26)); b.setForeground(Theme.PRIMARY);
            Label c = new Label("Catat username ini. Password Anda tetap yang Anda isi saat mendaftar.");
            c.setFont(Theme.font(12)); c.setForeground(Theme.MUTED);
            Panel col = new Panel(new GridLayout(0, 1, 0, 8)); col.setBackground(Theme.CARD);
            col.add(a); col.add(b); col.add(c);
            form.addRow("", col);
        }
        @Override protected boolean submit() {
            try { Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(username), null); } catch (Exception ignored) { }
            return true;
        }
    }
}
