package id.kosku.ui;

import id.kosku.model.Models.*;
import id.kosku.util.Fmt;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Riwayat dan status pengajuan sewa milik USER. */
public class MyRequestsScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "Diajukan", "Kamar", "Mulai sewa", "Status" }, new double[] { 1.4, 2, 1.3, 1.2 });
    private final KeyValueView detail = new KeyValueView();
    private final FlatButton cancel = new FlatButton("Batalkan Pengajuan", FlatButton.Kind.DANGER);
    private List<RentalRequest> data = new ArrayList<>();

    public MyRequestsScreen() {
        super("Pengajuan Saya", "Pantau status pengajuan sewa Anda");
        table.setBadgeColumn(3);
        table.setEmptyText("Anda belum pernah mengajukan sewa.");
        Card side = new Card(new BorderLayout(0, 10), 16);
        side.add(detail, BorderLayout.CENTER); side.add(cancel, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(360, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(table, BorderLayout.CENTER); p.add(side, BorderLayout.EAST);
        body(p);
        table.addSelectionListener(id -> show(id));
        cancel.addActionListener(e -> App.guard(() -> {
            Long id = table.selectedId();
            if (id != null && Dialogs.confirm("Batalkan pengajuan ini?")) { App.rentals.cancel(id); onShow(); }
        }));
        cancel.setEnabled(false);
    }

    private void show(Long id) {
        RentalRequest r = data.stream().filter(x -> id != null && x.id() == id).findFirst().orElse(null);
        cancel.setEnabled(r != null && r.status() == RequestStatus.PENDING);
        if (r == null) { detail.clear(); return; }
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Kamar", r.roomCode() + " - " + r.roomName() });
        rows.add(new String[] { "Harga", Fmt.money(r.roomPrice()) + " / bulan" });
        rows.add(new String[] { "Tanggal mulai", Fmt.date(r.startDate()) });
        rows.add(new String[] { "Diajukan", Fmt.dateTime(r.createdAt()) });
        if (r.status() == RequestStatus.REJECTED) rows.add(new String[] { "Alasan penolakan", Fmt.or(r.rejectionReason(), "-") });
        if (r.status() == RequestStatus.APPROVED) rows.add(new String[] { "Informasi", "Pengajuan disetujui. Anda kini tercatat sebagai penghuni." });
        if (r.status() == RequestStatus.PENDING) rows.add(new String[] { "Informasi", "Menunggu konfirmasi admin." });
        detail.show("Pengajuan #" + r.id(), r.status().label(), rows);
    }

    @Override public void onShow() {
        data = App.rentals.myRequests();
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (RentalRequest r : data) { rows.add(new String[] { Fmt.date(r.createdAt().toLocalDate()), r.roomCode() + " - " + r.roomName(), Fmt.date(r.startDate()), r.status().label() }); ids.add(r.id()); }
        table.setRows(rows, ids);
        show(table.selectedId());
    }
}
