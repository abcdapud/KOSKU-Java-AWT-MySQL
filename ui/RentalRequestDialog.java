package id.kosku.ui;

import id.kosku.model.Models.*;
import id.kosku.service.Session;
import id.kosku.util.Fmt;

import java.awt.*;
import java.time.LocalDate;

/** Form calon penghuni saat mengajukan sewa. Data akun terisi otomatis; profil lama dimuat bila ada. */
public class RentalRequestDialog extends FormDialog {
    private final Room room;
    private final Choice occupation = new Choice();
    private final TextField institution = FormPanel.field(28), emName = FormPanel.field(28), emPhone = FormPanel.field(28);
    private final TextArea address = new TextArea(3, 28);
    private final DatePicker start = new DatePicker(LocalDate.now().plusDays(7), 0, 2);

    public RentalRequestDialog(Room room) {
        super("Form Calon Penghuni", 600, 690, "Kirim Pengajuan");
        this.room = room;
        User u = Session.requireLogin();
        form.addRow("Kamar pilihan", bold(room.code() + " - " + room.name() + "  (" + Fmt.money(room.price()) + " / bulan)"));
        form.addRow("Nama lengkap", plain(u.fullName()));
        form.addRow("Nomor telepon", plain(u.phone()));
        Label hint = new Label("Data akun di atas terisi otomatis. Periksa kembali sebelum mengirim.");
        hint.setFont(Theme.font(11)); hint.setForeground(Theme.MUTED);
        form.addRow("", hint);
        for (Occupation o : Occupation.values()) occupation.add(o.label());
        form.addRow("Status pekerjaan", occupation);
        form.addRow("Sekolah / kampus / perusahaan", institution);
        address.setFont(Theme.font(13)); address.setBackground(Color.WHITE);
        form.addRow("Alamat asal", address);
        form.addRow("Nama kontak darurat", emName);
        form.addRow("Nomor kontak darurat", emPhone);
        form.addRow("Tanggal mulai sewa", start);
        App.rentals.myProfile().ifPresent(p -> {
            occupation.select(p.occupation().label()); institution.setText(p.institution()); address.setText(p.originAddress());
            emName.setText(p.emergencyName()); emPhone.setText(p.emergencyPhone());
        });
    }

    private static Label plain(String t) { Label l = new Label(t); l.setFont(Theme.font(13)); l.setForeground(Theme.TEXT); return l; }
    private static Label bold(String t) { Label l = new Label(t); l.setFont(Theme.bold(13)); l.setForeground(Theme.PRIMARY); return l; }

    @Override protected boolean submit() {
        Occupation occ = Occupation.values()[occupation.getSelectedIndex()];
        TenantProfile p = new TenantProfile(Session.requireLogin().id(), occ, institution.getText(), address.getText(), emName.getText(), emPhone.getText());
        App.rentals.submit(room.id(), start.get(), p);
        return true;
    }
}
