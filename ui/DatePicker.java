package id.kosku.ui;

import id.kosku.util.Fmt;

import java.awt.*;
import java.time.LocalDate;

/** Pemilih tanggal dari tiga Choice (hari, bulan, tahun) agar pengguna tidak mengetik format tanggal. */
public class DatePicker extends Panel {
    private final Choice day = new Choice(), month = new Choice(), year = new Choice();
    private final int firstYear;

    public DatePicker(LocalDate initial, int yearsBack, int yearsAhead) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (int d = 1; d <= 31; d++) day.add(String.valueOf(d));
        for (String m : Fmt.MONTHS) month.add(m);
        firstYear = LocalDate.now().getYear() - yearsBack;
        for (int y = firstYear; y <= LocalDate.now().getYear() + yearsAhead; y++) year.add(String.valueOf(y));
        add(day); add(month); add(year);
        set(initial);
    }

    public void set(LocalDate d) {
        day.select(d.getDayOfMonth() - 1);
        month.select(d.getMonthValue() - 1);
        year.select(String.valueOf(d.getYear()));
    }

    /** Hari yang melebihi panjang bulan dipotong ke hari terakhir bulan itu. */
    public LocalDate get() {
        int y = Integer.parseInt(year.getSelectedItem()), m = month.getSelectedIndex() + 1;
        int d = Math.min(day.getSelectedIndex() + 1, java.time.YearMonth.of(y, m).lengthOfMonth());
        return LocalDate.of(y, m, d);
    }
}
