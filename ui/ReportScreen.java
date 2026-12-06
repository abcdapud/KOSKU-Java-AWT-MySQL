package id.kosku.ui;

import id.kosku.util.Fmt;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Laporan pemasukan per bulan dari pembayaran yang sudah terverifikasi. */
public class ReportScreen extends Screen {
    private final Choice year = new Choice();
    private final BarChart chart = new BarChart();
    private final TablePanel table = new TablePanel(new String[] { "Bulan", "Pemasukan" }, new double[] { 1.5, 1.5 });
    private final StatCard total = new StatCard("Total Pemasukan Tahun Ini", "Rp 0", Theme.PRIMARY), best = new StatCard("Bulan Tertinggi", "-", Theme.SUCCESS);

    public ReportScreen() {
        super("Laporan Pemasukan", "Berdasarkan pembayaran yang sudah diverifikasi");
        int now = LocalDate.now().getYear();
        for (int y = now - 3; y <= now; y++) year.add(String.valueOf(y));
        year.select(String.valueOf(now));
        year.addItemListener(e -> App.guard(this::onShow));
        table.setRightAligned(1);
        Panel bar = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 0)); bar.setBackground(Theme.BG);
        Label l = new Label("Tahun"); l.setFont(Theme.font(12)); l.setForeground(Theme.MUTED);
        bar.add(l); bar.add(year);
        Panel stats = new Panel(new GridLayout(1, 2, 16, 0)); stats.setBackground(Theme.BG); stats.add(total); stats.add(best);
        Panel top = new Panel(new BorderLayout(0, 10)); top.setBackground(Theme.BG);
        top.add(bar, BorderLayout.NORTH); top.add(stats, BorderLayout.CENTER);
        Panel low = new Panel(new BorderLayout(16, 0)); low.setBackground(Theme.BG);
        low.add(chart, BorderLayout.CENTER);
        table.setPreferredSize(new Dimension(340, 100));
        low.add(table, BorderLayout.EAST);
        Panel all = new Panel(new BorderLayout(0, 14)); all.setBackground(Theme.BG);
        all.add(top, BorderLayout.NORTH); all.add(low, BorderLayout.CENTER);
        body(all);
    }

    @Override public void onShow() {
        int y = Integer.parseInt(year.getSelectedItem());
        BigDecimal[] m = App.billing.incomeByMonth(y);
        BigDecimal sum = BigDecimal.ZERO; int bestIdx = -1;
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            sum = sum.add(m[i]);
            if (m[i].signum() > 0 && (bestIdx < 0 || m[i].compareTo(m[bestIdx]) > 0)) bestIdx = i;
            rows.add(new String[] { Fmt.MONTHS[i], Fmt.money(m[i]) }); ids.add((long) i);
        }
        rows.add(new String[] { "TOTAL", Fmt.money(sum) }); ids.add(99L);
        table.setRows(rows, ids);
        chart.setData("Pemasukan per bulan " + y, new String[] { "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des" }, m);
        total.set(Fmt.money(sum), "Tahun " + y);
        best.set(bestIdx < 0 ? "-" : Fmt.MONTHS[bestIdx], bestIdx < 0 ? "Belum ada pemasukan" : Fmt.money(m[bestIdx]));
    }
}
