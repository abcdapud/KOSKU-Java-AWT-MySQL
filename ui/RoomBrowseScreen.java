package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.service.Session;
import id.kosku.service.SettingsService;
import id.kosku.util.Fmt;

import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Pencarian kamar untuk USER: filter, kartu kamar, detail, ajukan sewa, dan WhatsApp. */
public class RoomBrowseScreen extends Screen {
    private final TextField search = FormPanel.field(16), min = FormPanel.field(9), max = FormPanel.field(9);
    private final Choice status = new Choice();
    private final RoomGrid grid = new RoomGrid();
    private final ImageView photo = new ImageView(300, 170);
    private final KeyValueView detail = new KeyValueView();
    private final FlatButton apply = new FlatButton("Ajukan Sewa", FlatButton.Kind.PRIMARY);
    private final FlatButton wa = new FlatButton("Hubungi via WhatsApp", FlatButton.Kind.SECONDARY);

    public RoomBrowseScreen() {
        super("Cari Kamar", "Temukan kamar yang sesuai, lihat detailnya, lalu ajukan penyewaan");
        status.add("Semua status");
        for (RoomStatus s : RoomStatus.values()) status.add(s.label());
        Panel bar = new Pad(new FlowLayout(FlowLayout.LEFT, 8, 0), 0, 0, 12, 0, Theme.BG);
        bar.add(label("Cari")); bar.add(search);
        bar.add(label("Harga min")); bar.add(min);
        bar.add(label("maks")); bar.add(max);
        bar.add(status);
        FlatButton go = new FlatButton("Terapkan", FlatButton.Kind.PRIMARY), reset = new FlatButton("Reset", FlatButton.Kind.SECONDARY);
        go.addActionListener(e -> App.guard(this::load));
        reset.addActionListener(e -> { search.setText(""); min.setText(""); max.setText(""); status.select(0); App.guard(this::load); });
        search.addActionListener(e -> App.guard(this::load));
        bar.add(go); bar.add(reset);

        Card side = new Card(new BorderLayout(0, 10), 14);
        side.add(photo, BorderLayout.NORTH);
        side.add(detail, BorderLayout.CENTER);
        Panel btns = new Panel(new GridLayout(0, 1, 0, 8)); btns.setBackground(Theme.CARD);
        btns.add(apply); btns.add(wa);
        side.add(btns, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(344, 100));
        detail.setEmptyText("Klik salah satu kartu kamar untuk melihat fasilitas, alamat, dan deskripsi.");

        Panel center = new Panel(new BorderLayout(16, 0)); center.setBackground(Theme.BG);
        center.add(grid, BorderLayout.CENTER); center.add(side, BorderLayout.EAST);
        Panel all = new Panel(new BorderLayout()); all.setBackground(Theme.BG);
        all.add(bar, BorderLayout.NORTH); all.add(center, BorderLayout.CENTER);
        body(all);

        grid.addSelectionListener(this::showRoom);
        apply.addActionListener(e -> App.guard(this::applyRent));
        wa.addActionListener(e -> {
            Room r = grid.selected();
            if (r == null) return;
            App.whatsApp(App.settings.get(SettingsService.WHATSAPP), "Halo, saya " + Session.requireLogin().fullName() + " tertarik dengan kamar "
                    + r.code() + " (" + r.name() + ") seharga " + Fmt.money(r.price()) + " per bulan di " + App.settings.get(SettingsService.NAME) + ". Apakah masih tersedia?");
        });
        apply.setEnabled(false); wa.setEnabled(false);
    }

    private static Label label(String t) { Label l = new Label(t); l.setFont(Theme.font(12)); l.setForeground(Theme.MUTED); return l; }

    private static BigDecimal parse(String s, String name) {
        String d = s.replaceAll("[^0-9]", "");
        if (s.isBlank()) return null;
        if (d.isEmpty()) throw new BusinessException("Harga " + name + " harus berupa angka.");
        return new BigDecimal(d);
    }

    private void load() {
        RoomStatus st = status.getSelectedIndex() == 0 ? null : RoomStatus.values()[status.getSelectedIndex() - 1];
        grid.setRooms(App.rooms.search(new RoomFilter(parse(min.getText(), "minimum"), parse(max.getText(), "maksimum"), st, search.getText())));
        showRoom(grid.selected());
    }

    private void showRoom(Room r) {
        apply.setEnabled(r != null && r.isAvailable());
        wa.setEnabled(r != null);
        if (r == null) { photo.setPath(null); detail.clear(); return; }
        photo.setPath(r.photoPath());
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Kode kamar", r.code() });
        rows.add(new String[] { "Harga", Fmt.money(r.price()) + " / bulan" });
        rows.add(new String[] { "Alamat", r.address() });
        rows.add(new String[] { "Fasilitas", r.facilityNames().isEmpty() ? "-" : String.join(", ", r.facilityNames()) });
        rows.add(new String[] { "Deskripsi", Fmt.or(r.description(), "-") });
        detail.show(r.name(), r.status().label(), rows);
    }

    private void applyRent() {
        Room r = grid.selected();
        if (r == null) return;
        Room fresh = App.rooms.get(r.id()).orElseThrow(() -> new BusinessException("Kamar tidak ditemukan."));
        if (!fresh.isAvailable()) { load(); throw new BusinessException("Kamar ini sudah tidak tersedia."); }
        if (new RentalRequestDialog(fresh).open()) {
            Dialogs.info("Pengajuan sewa kamar " + fresh.code() + " berhasil dikirim. Status: menunggu konfirmasi admin. Pantau di menu Pengajuan Saya.");
            load();
        }
    }

    @Override public void onShow() { load(); }
}
