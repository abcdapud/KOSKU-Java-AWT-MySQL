package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.service.SettingsService;
import id.kosku.util.Fmt;

import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tagihan untuk ADMIN: buat tagihan bulanan, catat pembayaran tunai, kirim pengingat WhatsApp. */
public class InvoiceAdminScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "No. tagihan", "Penghuni", "Kamar", "Periode", "Jatuh tempo", "Nominal", "Status" }, new double[] { 2, 1.8, 0.8, 1.1, 1.3, 1.3, 1.6 });
    private final KeyValueView detail = new KeyValueView();
    private final Choice filter = new Choice();
    private final FlatButton cash = new FlatButton("Catat Pembayaran Tunai", FlatButton.Kind.PRIMARY), remind = new FlatButton("Kirim Pengingat WhatsApp", FlatButton.Kind.SECONDARY);
    private List<Invoice> data = new ArrayList<>();

    public InvoiceAdminScreen() {
        super("Tagihan", "Buat tagihan per periode dan pantau status pembayaran");
        filter.add("Semua status");
        for (InvoiceStatus s : InvoiceStatus.values()) filter.add(s.label());
        filter.addItemListener(e -> App.guard(this::onShow));
        table.setBadgeColumn(6); table.setRightAligned(5);
        table.setEmptyText("Belum ada tagihan. Klik Buat Tagihan Bulanan.");
        FlatButton create = new FlatButton("+ Buat Tagihan Bulanan", FlatButton.Kind.PRIMARY);
        create.addActionListener(e -> App.guard(() -> { if (new InvoiceCreateDialog().open()) onShow(); }));
        Panel bar = new Panel(new FlowLayout(FlowLayout.LEFT, 10, 0)); bar.setBackground(Theme.BG);
        bar.add(create); bar.add(filter);
        Panel left = new Panel(new BorderLayout(0, 10)); left.setBackground(Theme.BG);
        left.add(bar, BorderLayout.NORTH); left.add(table, BorderLayout.CENTER);

        Card side = new Card(new BorderLayout(0, 10), 16);
        side.add(detail, BorderLayout.CENTER);
        Panel b = new Panel(new GridLayout(0, 1, 0, 8)); b.setBackground(Theme.CARD); b.add(cash); b.add(remind);
        side.add(b, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(360, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(left, BorderLayout.CENTER); p.add(side, BorderLayout.EAST);
        body(p);

        table.addSelectionListener(this::show);
        cash.addActionListener(e -> App.guard(() -> {
            Invoice i = selected();
            if (Dialogs.confirm("Catat pembayaran tunai " + Fmt.money(i.amount()) + " dari " + i.userName() + " untuk " + i.invoiceNo() + "? Tagihan akan berstatus Lunas.")) {
                App.billing.recordCash(i.id()); onShow();
            }
        }));
        remind.addActionListener(e -> App.guard(() -> {
            Invoice i = selected();
            App.whatsApp(i.userPhone(), "Halo " + i.userName() + ", pengingat dari " + App.settings.get(SettingsService.NAME) + ": tagihan " + i.invoiceNo() + " sebesar "
                    + Fmt.money(i.amount()) + " jatuh tempo " + Fmt.date(i.dueDate()) + ". Mohon segera melakukan pembayaran. Terima kasih.");
        }));
        cash.setEnabled(false); remind.setEnabled(false);
    }

    private Invoice selected() {
        Long id = table.selectedId();
        return data.stream().filter(i -> id != null && i.id() == id).findFirst().orElseThrow(() -> new BusinessException("Pilih tagihan terlebih dahulu."));
    }

    private void show(Long id) {
        Invoice i = data.stream().filter(x -> id != null && x.id() == id).findFirst().orElse(null);
        boolean open = i != null && (i.status() == InvoiceStatus.BELUM_BAYAR || i.status() == InvoiceStatus.TERLAMBAT);
        cash.setEnabled(open); remind.setEnabled(open);
        if (i == null) { detail.clear(); return; }
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Penghuni", i.userName() + "  ·  " + i.userPhone() });
        rows.add(new String[] { "Kamar", i.roomCode() });
        rows.add(new String[] { "Periode", Fmt.MONTHS[i.periodStart().getMonthValue() - 1] + " " + i.periodStart().getYear() });
        rows.add(new String[] { "Nominal", Fmt.money(i.amount()) });
        rows.add(new String[] { "Terbit / jatuh tempo", Fmt.date(i.issuedDate()) + " / " + Fmt.date(i.dueDate()) });
        List<Payment> pays = App.billing.paymentsOfInvoice(i.id());
        StringBuilder sb = new StringBuilder();
        for (Payment p : pays) sb.append(Fmt.dateTime(p.createdAt())).append(" - ").append(p.method().label()).append(" - ").append(p.status().label()).append("\n");
        rows.add(new String[] { "Riwayat pembayaran", pays.isEmpty() ? "Belum ada pembayaran." : sb.toString().trim() });
        detail.show(i.invoiceNo(), i.status().label(), rows);
    }

    @Override public void onShow() {
        InvoiceStatus st = filter.getSelectedIndex() == 0 ? null : InvoiceStatus.values()[filter.getSelectedIndex() - 1];
        data = App.billing.allInvoices(st);
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (Invoice i : data) {
            rows.add(new String[] { i.invoiceNo(), i.userName(), i.roomCode(), Fmt.MONTHS[i.periodStart().getMonthValue() - 1].substring(0, 3) + " " + i.periodStart().getYear(), Fmt.date(i.dueDate()), Fmt.money(i.amount()), i.status().label() });
            ids.add(i.id());
        }
        table.setRows(rows, ids);
        show(table.selectedId());
    }

    /** Dialog pilih periode dan jatuh tempo; tagihan dibuat untuk semua penyewaan aktif yang belum punya tagihan periode itu. */
    private static final class InvoiceCreateDialog extends FormDialog {
        private final Choice month = new Choice(), year = new Choice();
        private final DatePicker due;

        InvoiceCreateDialog() {
            super("Buat Tagihan Bulanan", 520, 330, "Buat Tagihan");
            LocalDate now = LocalDate.now();
            for (String m : Fmt.MONTHS) month.add(m);
            for (int y = now.getYear() - 1; y <= now.getYear() + 1; y++) year.add(String.valueOf(y));
            month.select(now.getMonthValue() - 1); year.select(String.valueOf(now.getYear()));
            LocalDate tenth = now.withDayOfMonth(10);
            due = new DatePicker(tenth.isBefore(now) ? now.plusDays(7) : tenth, 0, 2);
            Panel period = new Panel(new FlowLayout(FlowLayout.LEFT, 6, 0)); period.setBackground(Theme.CARD);
            period.add(month); period.add(year);
            form.addRow("Periode tagihan", period);
            form.addRow("Jatuh tempo", due);
            Label hint = new Label("Tagihan dibuat untuk semua penyewaan aktif. Periode yang sudah ada dilewati.");
            hint.setFont(Theme.font(11)); hint.setForeground(Theme.MUTED);
            form.addRow("", hint);
        }

        @Override protected boolean submit() {
            LocalDate period = LocalDate.of(Integer.parseInt(year.getSelectedItem()), month.getSelectedIndex() + 1, 1);
            InvoiceBatch r = App.billing.createInvoices(period, due.get());
            Dialogs.info("Selesai. " + r.created() + " tagihan dibuat, " + r.skipped() + " dilewati karena sudah ada.");
            return true;
        }
    }
}
