package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.util.Fmt;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Verifikasi pembayaran: periksa bukti, terima atau tolak. */
public class PaymentAdminScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "Waktu", "Tagihan", "Penghuni", "Nominal", "Metode", "Status" }, new double[] { 1.6, 1.8, 1.7, 1.3, 1, 1.3 });
    private final KeyValueView detail = new KeyValueView();
    private final ImageView proof = new ImageView(320, 190);
    private final Choice filter = new Choice();
    private final FlatButton accept = new FlatButton("Terima Pembayaran", FlatButton.Kind.PRIMARY), reject = new FlatButton("Tolak", FlatButton.Kind.DANGER),
            open = new FlatButton("Buka Berkas Bukti", FlatButton.Kind.SECONDARY);
    private List<Payment> data = new ArrayList<>();

    public PaymentAdminScreen() {
        super("Verifikasi Pembayaran", "Periksa bukti pembayaran dari penghuni");
        filter.add("Semua status");
        for (PaymentStatus s : PaymentStatus.values()) filter.add(s.label());
        filter.select(1);
        filter.addItemListener(e -> App.guard(this::onShow));
        table.setBadgeColumn(5); table.setRightAligned(3);
        table.setEmptyText("Tidak ada pembayaran pada filter ini.");
        Panel bar = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 0)); bar.setBackground(Theme.BG); bar.add(filter);
        Panel left = new Panel(new BorderLayout(0, 10)); left.setBackground(Theme.BG);
        left.add(bar, BorderLayout.NORTH); left.add(table, BorderLayout.CENTER);

        Card side = new Card(new BorderLayout(0, 10), 16);
        proof.setPlaceholder("Bukti bukan gambar / belum ada");
        side.add(proof, BorderLayout.NORTH);
        side.add(detail, BorderLayout.CENTER);
        Panel b = new Panel(new GridLayout(0, 2, 8, 8)); b.setBackground(Theme.CARD);
        b.add(accept); b.add(reject); b.add(open);
        side.add(b, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(370, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(left, BorderLayout.CENTER); p.add(side, BorderLayout.EAST);
        body(p);

        table.addSelectionListener(this::show);
        accept.addActionListener(e -> App.guard(() -> decide(true)));
        reject.addActionListener(e -> App.guard(() -> decide(false)));
        open.addActionListener(e -> App.guard(() -> { Payment p0 = selected(); if (p0.proofPath() != null) App.openFile(p0.proofPath()); }));
        accept.setEnabled(false); reject.setEnabled(false); open.setEnabled(false);
    }

    private Payment selected() {
        Long id = table.selectedId();
        return data.stream().filter(x -> id != null && x.id() == id).findFirst().orElseThrow(() -> new BusinessException("Pilih pembayaran terlebih dahulu."));
    }

    private void decide(boolean ok) {
        Payment p = selected();
        String msg = ok ? "Terima pembayaran " + Fmt.money(p.amount()) + " dari " + p.userName() + "? Tagihan akan berstatus Lunas."
                : "Tolak bukti pembayaran dari " + p.userName() + "? Tagihan kembali ke Belum Bayar atau Terlambat.";
        if (Dialogs.confirm(msg)) { App.billing.decide(p.id(), ok); onShow(); }
    }

    private void show(Long id) {
        Payment p = data.stream().filter(x -> id != null && x.id() == id).findFirst().orElse(null);
        boolean pending = p != null && p.status() == PaymentStatus.PENDING;
        accept.setEnabled(pending); reject.setEnabled(pending); open.setEnabled(p != null && p.proofPath() != null);
        if (p == null) { detail.clear(); proof.setPath(null); return; }
        String path = p.proofPath();
        proof.setPath(path != null && path.toLowerCase().matches(".*\\.(jpg|jpeg|png)$") ? path : null);
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Tagihan", p.invoiceNo() });
        rows.add(new String[] { "Penghuni", p.userName() });
        rows.add(new String[] { "Nominal", Fmt.money(p.amount()) });
        rows.add(new String[] { "Metode", p.method().label() });
        rows.add(new String[] { "Dikirim", Fmt.dateTime(p.createdAt()) });
        detail.show("Pembayaran #" + p.id(), p.status().label(), rows);
    }

    @Override public void onShow() {
        PaymentStatus st = filter.getSelectedIndex() == 0 ? null : PaymentStatus.values()[filter.getSelectedIndex() - 1];
        data = App.billing.allPayments(st);
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (Payment p : data) { rows.add(new String[] { Fmt.dateTime(p.createdAt()), p.invoiceNo(), p.userName(), Fmt.money(p.amount()), p.method().label(), p.status().label() }); ids.add(p.id()); }
        table.setRows(rows, ids);
        show(table.selectedId());
    }
}
