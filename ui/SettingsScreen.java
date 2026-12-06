package id.kosku.ui;

import id.kosku.service.SettingsService;

import java.awt.*;

/** Pengaturan profil kos: nama, alamat, WhatsApp admin, dan rekening pembayaran. */
public class SettingsScreen extends Screen {
    private final TextField name = FormPanel.field(34), address = FormPanel.field(34), whatsapp = FormPanel.field(34), bank = FormPanel.field(34);

    public SettingsScreen() {
        super("Pengaturan Kos", "Data ini tampil kepada penghuni (WhatsApp dan rekening pembayaran)");
        Card c = new Card(new BorderLayout(0, 14), 22);
        FormPanel f = new FormPanel();
        f.addRow("Nama kos", name); f.addRow("Alamat kos", address);
        f.addRow("WhatsApp admin (08xx / 62xx)", whatsapp);
        f.addRow("Rekening pembayaran", bank);
        Label hint = new Label("Contoh rekening: BCA 1234567890 a.n. Pengelola Kos"); hint.setFont(Theme.font(11)); hint.setForeground(Theme.MUTED);
        f.addRow("", hint);
        c.add(f, BorderLayout.NORTH);
        FlatButton save = new FlatButton("Simpan Pengaturan", FlatButton.Kind.PRIMARY);
        save.addActionListener(e -> App.guard(() -> {
            App.settings.save(SettingsService.NAME, name.getText()); App.settings.save(SettingsService.ADDRESS, address.getText());
            App.settings.save(SettingsService.WHATSAPP, whatsapp.getText()); App.settings.save(SettingsService.BANK, bank.getText());
            Dialogs.info("Pengaturan tersimpan. Nama kos pada header akan berubah setelah Anda login ulang.");
        }));
        Panel sp = new Panel(new FlowLayout(FlowLayout.LEFT, 0, 0)); sp.setBackground(Theme.CARD); sp.add(save);
        c.add(sp, BorderLayout.CENTER);
        Panel wrap = new Panel(new BorderLayout()); wrap.setBackground(Theme.BG);
        c.setPreferredSize(new Dimension(640, 300));
        Panel left = new Panel(new FlowLayout(FlowLayout.LEFT, 0, 0)); left.setBackground(Theme.BG); left.add(c);
        wrap.add(left, BorderLayout.NORTH);
        body(wrap);
    }

    @Override public void onShow() {
        name.setText(App.settings.get(SettingsService.NAME)); address.setText(App.settings.get(SettingsService.ADDRESS));
        whatsapp.setText(App.settings.get(SettingsService.WHATSAPP)); bank.setText(App.settings.get(SettingsService.BANK));
    }
}
