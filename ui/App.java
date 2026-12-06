package id.kosku.ui;

import id.kosku.data.DataException;
import id.kosku.data.Repository;
import id.kosku.model.BusinessException;
import id.kosku.service.*;
import id.kosku.util.WhatsApp;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;

/** Penyimpan service global dan helper yang dipakai semua layar. */
public final class App {
    public static Repository repo;
    public static AuthService auth;
    public static RoomService rooms;
    public static RentalService rentals;
    public static BillingService billing;
    public static SettingsService settings;
    public static boolean demo;

    private App() { }

    public static void init(Repository r, boolean demoMode) {
        repo = r; demo = demoMode;
        auth = new AuthService(r); rooms = new RoomService(r); rentals = new RentalService(r);
        billing = new BillingService(r); settings = new SettingsService(r);
    }

    /** Menjalankan aksi UI; pesan bisnis ditampilkan ramah, kesalahan lain dilaporkan tanpa menutup aplikasi. */
    public static void guard(Runnable r) {
        try { r.run(); }
        catch (BusinessException | DataException e) { Dialogs.error(e.getMessage()); }
        catch (RuntimeException e) { e.printStackTrace(); Dialogs.error("Terjadi kesalahan tak terduga: " + e); }
    }

    public static void whatsApp(String phone, String message) {
        try {
            URI uri = WhatsApp.link(phone, message);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) Desktop.getDesktop().browse(uri);
            else Dialogs.info("Buka tautan berikut di browser:\n" + uri);
        } catch (IllegalArgumentException e) {
            Dialogs.error("Nomor WhatsApp admin belum diatur. Admin dapat mengisinya di menu Pengaturan Kos.");
        } catch (Exception e) {
            Dialogs.error("Tidak dapat membuka WhatsApp: " + e.getMessage());
        }
    }

    public static void openFile(String path) {
        try {
            File f = new File(path);
            if (!f.isFile()) { Dialogs.error("Berkas tidak ditemukan: " + path); return; }
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) Desktop.getDesktop().open(f);
            else Dialogs.info("Berkas ada di: " + f.getAbsolutePath());
        } catch (Exception e) { Dialogs.error("Tidak dapat membuka berkas: " + e.getMessage()); }
    }

    /** Dialog pilih berkas bawaan AWT. Mengembalikan null bila dibatalkan. */
    public static File pickFile(String title) {
        java.awt.FileDialog d = new java.awt.FileDialog(Dialogs.owner(), title, java.awt.FileDialog.LOAD);
        d.setVisible(true);
        if (d.getFile() == null) return null;
        return new File(d.getDirectory(), d.getFile());
    }
}
