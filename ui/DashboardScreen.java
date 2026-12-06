package id.kosku.ui;

import id.kosku.model.Models.*;
import id.kosku.service.Session;
import id.kosku.service.SettingsService;
import id.kosku.util.Fmt;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Dashboard berbeda untuk USER dan ADMIN. */
public class DashboardScreen extends Screen {
    private final Consumer<String> go;
    private final Panel host = new Panel(new BorderLayout());

    public DashboardScreen(Consumer<String> go) {
        super("Dashboard", "Ringkasan terbaru kos Anda");
        this.go = go;
        host.setBackground(Theme.BG);
        body(host);
    }

    @Override public void onShow() {
        host.removeAll();
        User u = Session.requireLogin();
        host.add(u.isAdmin() ? admin() : user(u), BorderLayout.CENTER);
        host.validate();
        host.repaint();
    }

    private Panel user(User u) {
        UserSummary s = App.billing.userSummary();
        Panel root = new Panel(new BorderLayout(0, 16)); root.setBackground(Theme.BG);
        Label hello = new Label("Halo, " + u.fullName() + "!"); hello.setFont(Theme.bold(18)); hello.setForeground(Theme.TEXT);

        String status, statusNote; Color sc;
        if (s.activeRental() != null) { status = "Penghuni Aktif"; statusNote = "Kamar " + s.activeRental().roomCode(); sc = Theme.SUCCESS; }
        else if (s.latestRequest() != null && s.latestRequest().status() == RequestStatus.PENDING) { status = "Diproses"; statusNote = "Menunggu admin"; sc = Theme.WARN; }
        else { status = "Belum Menyewa"; statusNote = "Ajukan sewa kamar"; sc = Theme.MUTED; }
        String bill, billNote; Color bc;
        if (s.nextInvoice() != null) { bill = Fmt.money(s.nextInvoice().amount()); billNote = s.nextInvoice().status().label() + " · jatuh tempo " + Fmt.date(s.nextInvoice().dueDate()); bc = s.nextInvoice().status() == InvoiceStatus.TERLAMBAT ? Theme.DANGER : Theme.WARN; }
        else if (s.activeRental() != null) { bill = "Lunas"; billNote = "Tidak ada tagihan terbuka"; bc = Theme.SUCCESS; }
        else { bill = "-"; billNote = "Belum ada tagihan"; bc = Theme.MUTED; }

        Panel stats = new Panel(new GridLayout(1, 3, 16, 0)); stats.setBackground(Theme.BG);
        StatCard c1 = new StatCard("Kamar Tersedia", String.valueOf(s.availableRooms()), Theme.PRIMARY); c1.set(String.valueOf(s.availableRooms()), "Siap diajukan");
        StatCard c2 = new StatCard("Status Penyewaan", status, sc); c2.set(status, statusNote);
        StatCard c3 = new StatCard("Tagihan", bill, bc); c3.set(bill, billNote);
        stats.add(c1); stats.add(c2); stats.add(c3);

        Panel top = new Panel(new BorderLayout(0, 12)); top.setBackground(Theme.BG);
        top.add(hello, BorderLayout.NORTH); top.add(stats, BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH);

        KeyValueView kv = new KeyValueView();
        List<String[]> rows = new ArrayList<>();
        String title, badge = null;
        RentalRequest lr = s.latestRequest();
        if (s.activeRental() != null) {
            Rental r = s.activeRental();
            title = "Penyewaan aktif"; badge = "Aktif";
            rows.add(new String[] { "Kamar", r.roomCode() + " - " + r.roomName() });
            rows.add(new String[] { "Harga per bulan", Fmt.money(r.monthlyPrice()) });
            rows.add(new String[] { "Periode sewa", "Mulai " + Fmt.date(r.startDate()) + (r.endDate() == null ? " (berjalan)" : " sampai " + Fmt.date(r.endDate())) });
            rows.add(new String[] { "Tagihan", s.nextInvoice() == null ? "Semua tagihan sudah lunas. Riwayat dapat dilihat di menu Tagihan Saya."
                    : s.nextInvoice().invoiceNo() + " - " + Fmt.money(s.nextInvoice().amount()) + " - " + s.nextInvoice().status().label() + ", jatuh tempo " + Fmt.date(s.nextInvoice().dueDate()) });
        } else if (lr != null && lr.status() == RequestStatus.PENDING) {
            title = "Pengajuan sedang diproses"; badge = "Menunggu";
            rows.add(new String[] { "Kamar diajukan", lr.roomCode() + " - " + lr.roomName() });
            rows.add(new String[] { "Tanggal mulai", Fmt.date(lr.startDate()) });
            rows.add(new String[] { "Status", "Menunggu konfirmasi admin. Anda akan melihat hasilnya di sini dan di menu Pengajuan Saya." });
        } else {
            title = "Belum menjadi penghuni";
            rows.add(new String[] { "Informasi", "Anda belum menjadi penghuni kos. Temukan kamar yang sesuai dengan kebutuhan Anda dan ajukan penyewaan sekarang." });
            if (lr != null && lr.status() == RequestStatus.REJECTED) { badge = "Ditolak"; rows.add(new String[] { "Pengajuan terakhir ditolak", Fmt.or(lr.rejectionReason(), "Tanpa keterangan") }); }
        }
        kv.show(title, badge, rows);
        Card status0 = new Card(new BorderLayout(), 18);
        status0.add(kv, BorderLayout.CENTER);
        Panel actions = new Pad(new FlowLayout(FlowLayout.LEFT, 10, 0), 14, 0, 0, 0, Theme.CARD);
        FlatButton b1 = new FlatButton("Cari Kamar", FlatButton.Kind.PRIMARY); b1.addActionListener(e -> go.accept("rooms"));
        FlatButton b2 = new FlatButton("Tagihan Saya", FlatButton.Kind.SECONDARY); b2.addActionListener(e -> go.accept("myinv"));
        FlatButton b3 = new FlatButton("Bantuan via WhatsApp", FlatButton.Kind.SECONDARY);
        b3.addActionListener(e -> App.whatsApp(App.settings.get(SettingsService.WHATSAPP), "Halo admin, saya " + u.fullName() + " butuh bantuan terkait kos."));
        actions.add(b1); actions.add(b2); actions.add(b3);
        status0.add(actions, BorderLayout.SOUTH);
        root.add(status0, BorderLayout.CENTER);
        return root;
    }

    private Panel admin() {
        AdminSummary s = App.billing.adminSummary();
        Panel root = new Panel(new BorderLayout(0, 16)); root.setBackground(Theme.BG);
        Panel stats = new Panel(new GridLayout(2, 4, 16, 16)); stats.setBackground(Theme.BG);
        stat(stats, "Total Kamar", s.rooms() + "", "Semua kamar terdaftar", Theme.PRIMARY);
        stat(stats, "Kamar Tersedia", s.available() + "", "Dapat diajukan", Theme.SUCCESS);
        stat(stats, "Kamar Terisi", (s.occupied() + s.booked()) + "", s.booked() + " dipesan", Theme.PRIMARY_DARK);
        stat(stats, "Maintenance", s.maintenance() + "", "Tidak disewakan", Theme.WARN);
        stat(stats, "Penghuni Aktif", s.activeTenants() + "", "Penyewaan berjalan", Theme.SUCCESS);
        stat(stats, "Pengajuan Menunggu", s.pendingRequests() + "", "Perlu keputusan", s.pendingRequests() > 0 ? Theme.WARN : Theme.MUTED);
        stat(stats, "Tagihan Belum Lunas", s.unpaidInvoices() + "", "Termasuk terlambat", s.unpaidInvoices() > 0 ? Theme.DANGER : Theme.SUCCESS);
        stat(stats, "Pemasukan Bulan Ini", Fmt.money(s.incomeMonth()), "Total: " + Fmt.money(s.incomeTotal()), Theme.PRIMARY);
        root.add(stats, BorderLayout.NORTH);

        BarChart chart = new BarChart();
        int year = LocalDate.now().getYear();
        String[] lbl = { "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des" };
        BigDecimal[] inc = App.billing.incomeByMonth(year);
        chart.setData("Pemasukan " + year + " (pembayaran terverifikasi)", lbl, inc);
        Panel low = new Panel(new BorderLayout(16, 0)); low.setBackground(Theme.BG);
        low.add(chart, BorderLayout.CENTER);
        Card quick = new Card(new GridLayout(0, 1, 0, 10), 16);
        Label q = new Label("Aksi cepat"); q.setFont(Theme.bold(14)); q.setForeground(Theme.TEXT);
        quick.add(q);
        quick.add(quickBtn("Proses Pengajuan (" + s.pendingRequests() + ")", "requests", FlatButton.Kind.PRIMARY));
        quick.add(quickBtn("Buat Tagihan Bulanan", "invoices", FlatButton.Kind.SECONDARY));
        quick.add(quickBtn("Verifikasi Pembayaran", "payments", FlatButton.Kind.SECONDARY));
        quick.add(quickBtn("Kelola Kamar", "rooms", FlatButton.Kind.SECONDARY));
        quick.setPreferredSize(new Dimension(270, 100));
        low.add(quick, BorderLayout.EAST);
        root.add(low, BorderLayout.CENTER);
        return root;
    }

    private static void stat(Panel p, String t, String v, String note, Color c) { StatCard s = new StatCard(t, v, c); s.set(v, note); p.add(s); }

    private FlatButton quickBtn(String label, String key, FlatButton.Kind k) {
        FlatButton b = new FlatButton(label, k);
        b.addActionListener(e -> go.accept(key));
        return b;
    }
}
