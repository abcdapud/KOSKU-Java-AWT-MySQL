package id.kosku;

import id.kosku.data.DataException;
import id.kosku.data.Db;
import id.kosku.data.DemoData;
import id.kosku.data.JdbcRepository;
import id.kosku.data.MemoryRepository;
import id.kosku.ui.App;
import id.kosku.ui.AuthFrame;
import id.kosku.ui.Dialogs;

import java.awt.GraphicsEnvironment;

/** Titik masuk aplikasi. Jalankan dengan argumen --demo untuk mode demo tanpa MySQL. */
public class Main {
    public static void main(String[] args) {
        boolean demo = args.length > 0 && args[0].equalsIgnoreCase("--demo");
        if (GraphicsEnvironment.isHeadless()) { System.err.println("KOSKU membutuhkan lingkungan grafis (AWT)."); System.exit(1); }
        try {
            if (demo) {
                MemoryRepository repo = new MemoryRepository();
                App.init(repo, true);
                DemoData.seed(repo);
            } else {
                Db db = Db.fromDefault();
                db.check();
                App.init(new JdbcRepository(db), false);
            }
            App.auth.bootstrapAdmin();
        } catch (DataException e) {
            Dialogs.error(e.getMessage());
            System.exit(1);
        }
        new AuthFrame().setVisible(true);
    }
}
