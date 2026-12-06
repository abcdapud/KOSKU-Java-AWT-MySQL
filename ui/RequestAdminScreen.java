package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.service.SettingsService;
import id.kosku.util.Fmt;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** ADMIN meninjau pengajuan sewa: setujui, tolak, atau hubungi pemohon. */
public class RequestAdminScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "Pemohon", "Kamar", "Mulai sewa", "Status" }, new double[] { 2, 1.2, 1.3, 1.2 });
    private final KeyValueView detail = new KeyValueView();
    private final Choice filter = new Choice();
    private final FlatButton approve = new FlatButton("Setujui", FlatButton.Kind.PRIMARY), reject = new FlatButton("Tolak", FlatButton.Kind.DANGER),
            wa = new FlatButton("Hubungi via WhatsApp", FlatButton.Kind.SECONDARY), end = new FlatButton("Akhiri Sewa", FlatButton.Kind.SECONDARY);
    private List<RentalRequest> data = new ArrayList<>();

    public RequestAdminScreen() {
        super("Pengajuan Sewa", "Tinjau data calon penghuni lalu setujui atau tolak");
        filter.add("Semua status");
        for (RequestStatus s : RequestStatus.values()) filter.add(s.label());
        filter.select(1);
        filter.addItemListener(e -> App.guard(this::onShow));
        table.setBadgeColumn(3);
        table.setEmptyText("Tidak ada pengajuan pada filter ini.");
        Panel left = new Panel(new BorderLayout(0, 10)); left.setBackground(Theme.BG);
        Panel bar = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 0)); bar.setBackground(Theme.BG);
        Label l = new Label("Tampilkan"); l.setFont(Theme.font(12)); l.setForeground(Theme.MUTED);
        bar.add(l); bar.add(filter);
        left.add(bar, BorderLayout.NORTH); left.add(table, BorderLayout.CENTER);

        Card side = new Card(new BorderLayout(0, 10), 16);
        side.add(detail, BorderLayout.CENTER);
        Panel b = new Panel(new GridLayout(0, 2, 8, 8)); b.setBackground(Theme.CARD);
        b.add(approve); b.add(reject); b.add(wa); b.add(end);
        side.add(b, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(400, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(left, BorderLayout.CENTER); p.add(side, BorderLayout.EAST);
        body(p);

        table.addSelectionListener(this::show);
        approve.addActionListener(e -> App.guard(() -> {
            RentalRequest r = selected();
            if (Dialogs.confirm("Setujui pengajuan " + r.userName() + " untuk kamar " + r.roomCode() + "? Penyewaan aktif akan dibuat dan status kamar diperbarui.")) {
                App.rentals.approve(r.id()); Dialogs.info("Pengajuan disetujui. Penyewaan aktif telah dibuat."); onShow();
            }
        }));
        reject.addActionListener(e -> App.guard(() -> {
            RentalRequest r = selected();
            String reason = Dialogs.ask("Tolak Pengajuan", "Alasan penolakan", "");
            if (reason == null) return;
            App.rentals.reject(r.id(), reason); onShow();
        }));
        wa.addActionListener(e -> App.guard(() -> {
            RentalRequest r = selected();
            App.whatsApp(r.userPhone(), "Halo " + r.userName() + ", ini admin " + App.settings.get(SettingsService.NAME) + " terkait pengajuan sewa kamar " + r.roomCode() + ".");
        }));
        end.addActionListener(e -> App.guard(() -> {
            RentalRequest r = selected();
            if (r.activeRentalId() == null) throw new BusinessException("Tidak ada penyewaan aktif untuk pengajuan ini.");
            if (Dialogs.confirm("Akhiri sewa " + r.userName() + " di kamar " + r.roomCode() + "? Kamar akan kembali tersedia.")) { App.rentals.endRental(r.activeRentalId()); onShow(); }
        }));
        setButtons(null);
    }

    private RentalRequest selected() {
        Long id = table.selectedId();
        return data.stream().filter(r -> id != null && r.id() == id).findFirst().orElseThrow(() -> new BusinessException("Pilih pengajuan terlebih dahulu."));
    }

    private void setButtons(RentalRequest r) {
        boolean pending = r != null && r.status() == RequestStatus.PENDING;
        approve.setEnabled(pending); reject.setEnabled(pending);
        wa.setEnabled(r != null);
        end.setEnabled(r != null && r.activeRentalId() != null);
    }

    private void show(Long id) {
        RentalRequest r = data.stream().filter(x -> id != null && x.id() == id).findFirst().orElse(null);
        setButtons(r);
        if (r == null) { detail.clear(); return; }
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Pemohon", r.userName() + "  ·  " + r.userPhone() });
        rows.add(new String[] { "Kamar", r.roomCode() + " - " + r.roomName() + " (" + Fmt.money(r.roomPrice()) + ")" });
        rows.add(new String[] { "Tanggal mulai", Fmt.date(r.startDate()) });
        TenantProfile p = r.profile();
        if (p != null) {
            rows.add(new String[] { "Pekerjaan", p.occupation().label() + " - " + p.institution() });
            rows.add(new String[] { "Alamat asal", p.originAddress() });
            rows.add(new String[] { "Kontak darurat", p.emergencyName() + "  ·  " + p.emergencyPhone() });
        }
        if (r.status() == RequestStatus.REJECTED) rows.add(new String[] { "Alasan penolakan", Fmt.or(r.rejectionReason(), "-") });
        detail.show("Pengajuan #" + r.id(), r.status().label(), rows);
    }

    @Override public void onShow() {
        RequestStatus st = filter.getSelectedIndex() == 0 ? null : RequestStatus.values()[filter.getSelectedIndex() - 1];
        data = App.rentals.allRequests(st);
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (RentalRequest r : data) { rows.add(new String[] { r.userName(), r.roomCode(), Fmt.date(r.startDate()), r.status().label() }); ids.add(r.id()); }
        table.setRows(rows, ids);
        show(table.selectedId());
    }
}
