package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.service.Session;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Data akun, ganti password, dan (untuk USER) profil calon penghuni. */
public class ProfileScreen extends Screen {
    private final KeyValueView info = new KeyValueView();
    private final TextField oldPw = FormPanel.field(22), newPw = FormPanel.field(22), newPw2 = FormPanel.field(22);
    private final Choice occupation = new Choice();
    private final TextField institution = FormPanel.field(22), emName = FormPanel.field(22), emPhone = FormPanel.field(22);
    private final TextArea address = new TextArea(3, 22);

    public ProfileScreen() {
        super("Akun Saya", "Data akun dan keamanan");
        oldPw.setEchoChar('*'); newPw.setEchoChar('*'); newPw2.setEchoChar('*');
        Panel row = new Panel(new GridLayout(1, 0, 16, 0)); row.setBackground(Theme.BG);
        Card a = new Card(new BorderLayout(), 16); a.add(info, BorderLayout.CENTER);
        row.add(a);

        Card b = new Card(new BorderLayout(0, 10), 16);
        Label t = new Label("Ganti password"); t.setFont(Theme.bold(15)); b.add(t, BorderLayout.NORTH);
        FormPanel fp = new FormPanel();
        fp.addRow("Password lama", oldPw); fp.addRow("Password baru", newPw); fp.addRow("Ulangi password baru", newPw2);
        b.add(fp, BorderLayout.CENTER);
        FlatButton save = new FlatButton("Simpan Password", FlatButton.Kind.PRIMARY);
        save.addActionListener(e -> App.guard(() -> {
            if (!newPw.getText().equals(newPw2.getText())) throw new BusinessException("Konfirmasi password baru tidak sama.");
            App.auth.changePassword(oldPw.getText(), newPw.getText());
            oldPw.setText(""); newPw.setText(""); newPw2.setText("");
            Dialogs.info("Password berhasil diubah.");
        }));
        Panel sp = new Pad(new FlowLayout(FlowLayout.LEFT, 0, 0), 4, 0, 0, 0, Theme.CARD); sp.add(save);
        b.add(sp, BorderLayout.SOUTH);
        row.add(b);

        if (Session.requireLogin().role() == Role.USER) {
            for (Occupation o : Occupation.values()) occupation.add(o.label());
            Card c = new Card(new BorderLayout(0, 10), 16);
            Label t2 = new Label("Profil calon penghuni"); t2.setFont(Theme.bold(15)); c.add(t2, BorderLayout.NORTH);
            FormPanel f2 = new FormPanel();
            f2.addRow("Status pekerjaan", occupation); f2.addRow("Sekolah/kampus/kantor", institution);
            address.setFont(Theme.font(13)); f2.addRow("Alamat asal", address);
            f2.addRow("Kontak darurat", emName); f2.addRow("No. kontak darurat", emPhone);
            c.add(f2, BorderLayout.CENTER);
            FlatButton s2 = new FlatButton("Simpan Profil", FlatButton.Kind.PRIMARY);
            s2.addActionListener(e -> App.guard(() -> {
                App.rentals.saveMyProfile(new TenantProfile(Session.requireLogin().id(), Occupation.values()[occupation.getSelectedIndex()], institution.getText(), address.getText(), emName.getText(), emPhone.getText()));
                Dialogs.info("Profil tersimpan. Data ini akan terisi otomatis pada form pengajuan sewa.");
            }));
            Panel sp2 = new Pad(new FlowLayout(FlowLayout.LEFT, 0, 0), 4, 0, 0, 0, Theme.CARD); sp2.add(s2);
            c.add(sp2, BorderLayout.SOUTH);
            row.add(c);
        }
        body(row);
    }

    @Override public void onShow() {
        User u = Session.requireLogin();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Username", u.username() });
        rows.add(new String[] { "Nama lengkap", u.fullName() });
        rows.add(new String[] { "Nomor telepon", u.phone() });
        rows.add(new String[] { "Email", u.email() });
        info.show("Data akun", u.isAdmin() ? "ADMIN" : "USER", rows);
        if (u.role() == Role.USER) App.rentals.myProfile().ifPresent(p -> {
            occupation.select(p.occupation().label()); institution.setText(p.institution()); address.setText(p.originAddress());
            emName.setText(p.emergencyName()); emPhone.setText(p.emergencyPhone());
        });
    }
}
