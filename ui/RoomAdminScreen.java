package id.kosku.ui;

import id.kosku.model.BusinessException;
import id.kosku.model.Models.*;
import id.kosku.util.Fmt;

import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

/** CRUD kamar untuk ADMIN: data, foto, status, dan fasilitas. */
public class RoomAdminScreen extends Screen {
    private final TablePanel table = new TablePanel(new String[] { "Kode", "Nama kamar", "Harga / bulan", "Status" }, new double[] { 0.8, 2, 1.5, 1.2 });
    private final TextField code = FormPanel.field(20), name = FormPanel.field(20), price = FormPanel.field(20), addr = FormPanel.field(20), newFac = FormPanel.field(12);
    private final TextArea desc = new TextArea(3, 20);
    private final Choice status = new Choice();
    private final ImageView photo = new ImageView(300, 120);
    private final Panel facBox = new Panel(new GridLayout(0, 2, 6, 2));
    private final Map<Long, Checkbox> facChecks = new LinkedHashMap<>();
    private final Label formTitle = new Label("Kamar baru");
    private File pendingPhoto;
    private List<Room> data = new ArrayList<>();
    private Room current;

    public RoomAdminScreen() {
        super("Kelola Kamar", "Tambah, ubah, hapus kamar, foto, fasilitas, dan status");
        for (RoomStatus s : RoomStatus.values()) status.add(s.label());
        table.setBadgeColumn(3); table.setRightAligned(2);
        table.setEmptyText("Belum ada kamar. Isi form di kanan lalu klik Simpan.");
        table.addSelectionListener(id -> { current = data.stream().filter(r -> id != null && r.id() == id).findFirst().orElse(null); fill(); });

        Panel f = new Panel(new BorderLayout(0, 10)); f.setBackground(Theme.CARD);
        formTitle.setFont(Theme.bold(16)); f.add(formTitle, BorderLayout.NORTH);
        FormPanel fp = new FormPanel();
        fp.addRow("Kode kamar", code); fp.addRow("Nama kamar", name); fp.addRow("Harga per bulan (Rp)", price); fp.addRow("Alamat", addr);
        desc.setFont(Theme.font(13)); desc.setBackground(Color.WHITE); fp.addRow("Deskripsi", desc);
        fp.addRow("Status", status);
        Panel photoRow = new Panel(new BorderLayout(0, 6)); photoRow.setBackground(Theme.CARD);
        photoRow.add(photo, BorderLayout.CENTER);
        FlatButton pick = new FlatButton("Pilih Foto (JPG/PNG)", FlatButton.Kind.SECONDARY);
        pick.addActionListener(e -> App.guard(() -> {
            File file = App.pickFile("Pilih foto kamar");
            if (file != null) { pendingPhoto = file; Images.forget(file.getPath()); photo.setPath(file.getPath()); }
        }));
        photoRow.add(pick, BorderLayout.SOUTH);
        fp.addRow("Foto kamar", photoRow);
        Panel facCol = new Panel(new BorderLayout(0, 6)); facCol.setBackground(Theme.CARD);
        facBox.setBackground(Theme.CARD);
        facCol.add(facBox, BorderLayout.CENTER);
        Panel addFac = new Panel(new BorderLayout(6, 0)); addFac.setBackground(Theme.CARD);
        FlatButton add = new FlatButton("Tambah", FlatButton.Kind.SECONDARY);
        add.addActionListener(e -> App.guard(() -> { Facility fa = App.rooms.addFacility(newFac.getText()); newFac.setText(""); reloadFacilities(Set.of(fa.id()), true); }));
        addFac.add(newFac, BorderLayout.CENTER); addFac.add(add, BorderLayout.EAST);
        facCol.add(addFac, BorderLayout.SOUTH);
        fp.addRow("Fasilitas", facCol);
        f.add(fp, BorderLayout.CENTER);

        Panel btns = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 4)); btns.setBackground(Theme.CARD);
        FlatButton save = new FlatButton("Simpan", FlatButton.Kind.PRIMARY), fresh = new FlatButton("Kamar Baru", FlatButton.Kind.SECONDARY), del = new FlatButton("Hapus", FlatButton.Kind.DANGER);
        save.addActionListener(e -> App.guard(this::save));
        fresh.addActionListener(e -> { table.select(null); current = null; fill(); });
        del.addActionListener(e -> App.guard(() -> {
            if (current == null) throw new BusinessException("Pilih kamar yang akan dihapus.");
            if (Dialogs.confirm("Hapus kamar " + current.code() + "? Tindakan ini tidak dapat dibatalkan.")) { App.rooms.delete(current.id()); current = null; onShow(); }
        }));
        btns.add(save); btns.add(fresh); btns.add(del);
        f.add(btns, BorderLayout.SOUTH);

        Panel inner = new Pad(new BorderLayout(), 16, Theme.CARD); inner.add(f, BorderLayout.CENTER);
        ScrollPane sp = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        sp.add(inner);
        sp.setPreferredSize(new Dimension(440, 100));
        Panel p = new Panel(new BorderLayout(16, 0)); p.setBackground(Theme.BG);
        p.add(table, BorderLayout.CENTER); p.add(sp, BorderLayout.EAST);
        body(p);
    }

    private void reloadFacilities(Set<Long> checked, boolean keepCurrent) {
        Set<Long> keep = new HashSet<>(checked);
        if (keepCurrent) facChecks.forEach((id, cb) -> { if (cb.getState()) keep.add(id); });
        facBox.removeAll(); facChecks.clear();
        for (Facility fa : App.rooms.facilities()) {
            Checkbox cb = new Checkbox(fa.name(), keep.contains(fa.id()));
            cb.setFont(Theme.font(12)); cb.setBackground(Theme.CARD);
            facChecks.put(fa.id(), cb); facBox.add(cb);
        }
        facBox.getParent().validate();
        validate();
    }

    private void fill() {
        pendingPhoto = null;
        if (current == null) {
            formTitle.setText("Kamar baru"); code.setText(""); name.setText(""); price.setText(""); addr.setText(""); desc.setText(""); status.select(0); photo.setPath(null);
            reloadFacilities(Set.of(), false);
        } else {
            formTitle.setText("Ubah kamar " + current.code());
            code.setText(current.code()); name.setText(current.name()); price.setText(current.price().toBigInteger().toString()); addr.setText(current.address());
            desc.setText(Fmt.or(current.description(), "")); status.select(current.status().label()); photo.setPath(current.photoPath());
            reloadFacilities(new HashSet<>(current.facilityIds()), false);
        }
    }

    private void save() {
        String digits = price.getText().replaceAll("[^0-9]", "");
        if (digits.isEmpty()) throw new BusinessException("Harga harus berupa angka.");
        String photoPath = current == null ? null : current.photoPath();
        if (pendingPhoto != null) photoPath = App.rooms.storePhoto(pendingPhoto);
        List<Long> fids = new ArrayList<>();
        facChecks.forEach((id, cb) -> { if (cb.getState()) fids.add(id); });
        Room r = new Room(current == null ? 0 : current.id(), code.getText().trim(), name.getText().trim(), new BigDecimal(digits), desc.getText().trim(), addr.getText().trim(),
                photoPath, RoomStatus.values()[status.getSelectedIndex()], fids, List.of());
        long id = App.rooms.save(r);
        load();
        table.select(id);
        current = data.stream().filter(x -> x.id() == id).findFirst().orElse(null);
        fill();
        Dialogs.info("Data kamar tersimpan.");
    }

    private void load() {
        data = App.rooms.search(RoomFilter.none());
        List<String[]> rows = new ArrayList<>(); List<Long> ids = new ArrayList<>();
        for (Room r : data) { rows.add(new String[] { r.code(), r.name(), Fmt.money(r.price()), r.status().label() }); ids.add(r.id()); }
        table.setRows(rows, ids);
    }

    @Override public void onShow() {
        load();
        Long sel = table.selectedId();
        current = data.stream().filter(r -> sel != null && r.id() == sel).findFirst().orElse(null);
        fill();
    }
}
