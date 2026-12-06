package id.kosku.ui;

import id.kosku.model.Models.*;
import id.kosku.service.SettingsService;
import id.kosku.util.Fmt;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Tagihan dan riwayat pembayaran milik USER, serta unggah bukti pembayaran. */
public class MyInvoicesScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "No. tagihan", "Periode", "Jatuh tempo", "Nominal", "Status" }, new double[] { 2, 1.3, 1.4, 1.3, 1.6 });
    private final KeyValueView detail = new KeyValueView();
    private final FlatButton upload = new FlatButton("Kirim Bukti Pembayaran", FlatButton.Kind.PRIMARY);
    private List<Invoice> data = new ArrayList<>();

    public MyInvoicesScreen() {
        super("Tagihan Saya", "Tagihan bulanan, status pembayaran, dan riwayatnya");
        table.setBadgeColumn(4); table.setRightAligned(3);
        table.setEmptyText("Belum ada tagihan.");
        Card side = new Card(new BorderLayout(0, 10), 16);
        side.add(detail, BorderLayout.CENTER); side.add(upload, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(380, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(table, BorderLayout.CENTER); p.add(side, BorderLayout.EAST);
        body(p);
        table.addSelectionListener(this::show);
        upload.setEnabled(false);
        upload.addActionListener(e -> App.guard(() -> {
            Long id = table.selectedId();
            if (id == null) return;
            File f = App.pickFile("Pilih bukti pembayaran (JPG, PNG, atau PDF)");
            if (f == null) return;
            App.billing.submitProof(id, f);
            Dialogs.info("Bukti pembayaran terkirim. Status tagihan: menunggu verifikasi admin.");
            onShow();
        }));
    }

    private void show(Long id) {
        Invoice i = data.stream().filter(x -> id != null && x.id() == id).findFirst().orElse(null);
        upload.setEnabled(i != null && (i.status() == InvoiceStatus.BELUM_BAYAR || i.status() == InvoiceStatus.TERLAMBAT));
        if (i == null) { detail.clear(); return; }
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Kamar", i.roomCode() });
        rows.add(new String[] { "Periode", Fmt.MONTHS[i.periodStart().getMonthValue() - 1] + " " + i.periodStart().getYear() });
        rows.add(new String[] { "Nominal", Fmt.money(i.amount()) });
        rows.add(new String[] { "Terbit / jatuh tempo", Fmt.date(i.issuedDate()) + " / " + Fmt.date(i.dueDate()) });
        if (i.status() != InvoiceStatus.LUNAS) {
            String bank = App.settings.get(SettingsService.BANK);
            rows.add(new String[] { "Rekening pembayaran", Fmt.or(bank, "Hubungi admin untuk informasi rekening.") });
        }
        List<Payment> pays = App.billing.paymentsOfInvoice(i.id());
        StringBuilder sb = new StringBuilder();
        for (Payment p : pays) sb.append(Fmt.dateTime(p.createdAt())).append(" - ").append(p.method().label()).append(" - ").append(p.status().label()).append("\n");
        rows.add(new String[] { "Riwayat pembayaran", pays.isEmpty() ? "Belum ada pembayaran." : sb.toString().trim() });
        detail.show(i.invoiceNo(), i.status().label(), rows);
    }

    @Override public void onShow() {
        data = App.billing.myInvoices();
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (Invoice i : data) { rows.add(new String[] { i.invoiceNo(), Fmt.MONTHS[i.periodStart().getMonthValue() - 1].substring(0, 3) + " " + i.periodStart().getYear(), Fmt.date(i.dueDate()), Fmt.money(i.amount()), i.status().label() }); ids.add(i.id()); }
        table.setRows(rows, ids);
        show(table.selectedId());
    }
}
