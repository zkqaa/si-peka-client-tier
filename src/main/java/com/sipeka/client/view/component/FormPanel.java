package com.sipeka.client.view.component;

import net.miginfocom.swing.MigLayout;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Form 2 kolom (label : field | label : field).
 * Seluruh aturan align/grow/wrap/gap ditaruh di Layout & Column Constraints,
 * sehingga pemanggil cukup menulis {@code addField("Label", field)}.
 */
public class FormPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String LAYOUT_CONSTRAINTS = "wrap 4, insets 0, gapy 10";
    private static final String COLUMN_CONSTRAINTS = "[right]8[grow,fill,160::]24[right]8[grow,fill,160::]";

    public FormPanel() {
        super(new MigLayout(LAYOUT_CONSTRAINTS, COLUMN_CONSTRAINTS));
        setOpaque(false);
    }

    public void addField(String label, JComponent field) {
        add(new JLabel(label));
        add(field);
    }

    /** Field yang membentang hingga ujung kanan form. */
    public void addFullWidth(String label, JComponent field) {
        add(new JLabel(label));
        add(field, "span 3");
    }
}
