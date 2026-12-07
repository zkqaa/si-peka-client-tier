package com.sipeka.client.view.component;

import com.sipeka.client.util.UiTheme;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Locale;

/**
 * Pewarnaan kolom status (LUNAS/BELUM_LUNAS, AKTIF/NONAKTIF, INTI/CADANGAN, dll).
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        component.setFont(component.getFont().deriveFont(Font.BOLD));
        if (!isSelected) {
            component.setForeground(resolveColor(String.valueOf(value)));
        }
        return component;
    }

    private static Color resolveColor(String value) {
        String text = value.toUpperCase(Locale.ROOT);
        if (text.startsWith("BELUM_MULAI") || text.startsWith("CADANGAN") || text.startsWith("PENDING")) {
            return UiTheme.WARNING;
        }
        if (text.startsWith("BELUM") || text.startsWith("NONAKTIF") || text.startsWith("FALSE")
                || text.startsWith("DITOLAK") || "LIVE".equals(text)) {
            return UiTheme.DANGER;
        }
        if (text.startsWith("INTI") || "BERLANGSUNG".equals(text) || "TERJADWAL".equals(text)) {
            return UiTheme.ACCENT;
        }
        return UiTheme.SUCCESS;
    }
}
