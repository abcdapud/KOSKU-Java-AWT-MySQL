package id.kosku.ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Dasar dialog form modal dengan tombol Batal dan Simpan. Subclass mengisi `form` dan mengimplementasi submit(). */
public abstract class FormDialog extends Dialog {
    protected final FormPanel form = new FormPanel();
    private boolean accepted;

    protected FormDialog(String title, int w, int h, String okText) {
        super(Dialogs.owner(), title, true);
        setLayout(new BorderLayout());
        setBackground(Theme.CARD);
        Label head = new Label(title);
        head.setFont(Theme.bold(17)); head.setForeground(Theme.TEXT);
        add(new Pad(new BorderLayout(), 16, 22, 4, 22, Theme.CARD) {{ add(head, BorderLayout.CENTER); }}, BorderLayout.NORTH);
        add(new Pad(new BorderLayout(), 6, 22, 6, 22, Theme.CARD) {{ add(form, BorderLayout.CENTER); }}, BorderLayout.CENTER);
        Panel buttons = new Pad(new FlowLayout(FlowLayout.RIGHT, 10, 0), 8, 22, 16, 22, Theme.CARD);
        FlatButton cancel = new FlatButton("Batal", FlatButton.Kind.SECONDARY);
        FlatButton ok = new FlatButton(okText, FlatButton.Kind.PRIMARY);
        cancel.addActionListener(e -> dispose());
        ok.addActionListener(e -> App.guard(() -> { if (submit()) { accepted = true; dispose(); } }));
        buttons.add(cancel); buttons.add(ok);
        add(buttons, BorderLayout.SOUTH);
        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { dispose(); } });
        setSize(w, h);
        setLocationRelativeTo(Dialogs.owner());
    }

    /** Mengembalikan true bila data valid dan dialog boleh ditutup. Boleh melempar BusinessException. */
    protected abstract boolean submit();

    public boolean open() { setVisible(true); return accepted; }
}
