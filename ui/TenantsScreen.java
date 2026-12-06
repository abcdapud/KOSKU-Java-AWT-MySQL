package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.service.SettingsService;
import id.kosku.util.Fmt;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Data penghuni (penyewaan aktif dan riwayat) untuk ADMIN. */
public class TenantsScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "Penghuni", "Kamar", "Mulai", "Selesai", "Status" }, new double[] { 2, 1, 1.3, 1.3, 1.1 });
    private final KeyValueView detail = new KeyValueView();
    private final Choice filter = new Choice();
    private final FlatButton wa = new FlatButton("Hubungi via WhatsApp", FlatButton.Kind.SECONDARY), end = new FlatButton("Akhiri Sewa", FlatButton.Kind.DANGER);
    private List<Rental> data = new ArrayList<>();

    public TenantsScreen() {
        super("Data Penghuni", "Penghuni aktif dan riwayat penyewaan");
        filter.add("Hanya penghuni aktif"); filter.add("Semua riwayat");
        filter.addItemListener(e -> App.guard(this::onShow));
        table.setBadgeColumn(4);
        table.setEmptyText("Belum ada penghuni.");
        Panel left = new Panel(new BorderLayout(0, 10)); left.setBackground(Theme.BG);
        Panel bar = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 0)); bar.setBackground(Theme.BG); bar.add(filter);
        left.add(bar, BorderLayout.NORTH); left.add(table, BorderLayout.CENTER);
        Card side = new Card(new BorderLayout(0, 10), 16);
        side.add(detail, BorderLayout.CENTER);
        Panel b = new Panel(new GridLayout(0, 1, 0, 8)); b.setBackground(Theme.CARD); b.add(wa); b.add(end);
        side.add(b, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(390, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(left, BorderLayout.CENTER); p.add(side, BorderLayout.EAST);
        body(p);
        table.addSelectionListener(this::show);
        wa.addActionListener(e -> App.guard(() -> { Rental r = selected(); App.whatsApp(r.userPhone(), "Halo " + r.userName() + ", ini admin " + App.settings.get(SettingsService.NAME) + "."); }));
        end.addActionListener(e -> App.guard(() -> {
            Rental r = selected();
            if (Dialogs.confirm("Akhiri sewa " + r.userName() + " di kamar " + r.roomCode() + "? Kamar akan kembali tersedia.")) { App.rentals.endRental(r.id()); onShow(); }
        }));
        wa.setEnabled(false); end.setEnabled(false);
    }

    private Rental selected() {
        Long id = table.selectedId();
        return data.stream().filter(r -> id != null && r.id() == id).findFirst().orElseThrow(() -> new BusinessException("Pilih penghuni terlebih dahulu."));
    }

    private void show(Long id) {
        Rental r = data.stream().filter(x -> id != null && x.id() == id).findFirst().orElse(null);
        wa.setEnabled(r != null); end.setEnabled(r != null && r.status() == RentalStatus.ACTIVE);
        if (r == null) { detail.clear(); return; }
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Kontak", r.userPhone() });
        rows.add(new String[] { "Kamar", r.roomCode() + " - " + r.roomName() });
        rows.add(new String[] { "Harga sewa", Fmt.money(r.monthlyPrice()) + " / bulan" });
        rows.add(new String[] { "Periode", Fmt.date(r.startDate()) + " sampai " + (r.endDate() == null ? "sekarang" : Fmt.date(r.endDate())) });
        TenantProfile p = r.profile();
        if (p != null) {
            rows.add(new String[] { "Pekerjaan", p.occupation().label() + " - " + p.institution() });
            rows.add(new String[] { "Alamat asal", p.originAddress() });
            rows.add(new String[] { "Kontak darurat", p.emergencyName() + "  ·  " + p.emergencyPhone() });
        }
        detail.show(r.userName(), r.status().label(), rows);
    }

    @Override public void onShow() {
        data = App.rentals.tenants(filter.getSelectedIndex() == 0);
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (Rental r : data) { rows.add(new String[] { r.userName(), r.roomCode(), Fmt.date(r.startDate()), Fmt.date(r.endDate()), r.status().label() }); ids.add(r.id()); }
        table.setRows(rows, ids);
        show(table.selectedId());
    }
}
