package id.kosku.ui;

import java.awt.*;

/** Susunan form dua kolom: label di kiri, isian di kanan. */
public class FormPanel extends Panel {
    private int row = 0;

    public FormPanel() { super(new GridBagLayout()); setBackground(Theme.CARD); }

    public Component addRow(String label, Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++; c.insets = new Insets(5, 0, 5, 12); c.anchor = GridBagConstraints.NORTHWEST;
        Label l = new Label(label); l.setFont(Theme.font(12)); l.setForeground(Theme.MUTED);
        c.gridx = 0; c.weightx = 0; add(l, c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(5, 0, 5, 0);
        add(field, c);
        return field;
    }

    public static TextField field(int cols) {
        TextField t = new TextField(cols);
        t.setFont(Theme.font(13));
        t.setBackground(Color.WHITE);
        return t;
    }
}
