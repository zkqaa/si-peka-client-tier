package com.sipeka.client.view.component;

import com.sipeka.client.util.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

/**
 * Cell renderer tabel Dark Esports: teks #e2e8f0, row hover rgba(99,102,241,0.06),
 * dan seleksi baris indigo gelap.
 */
public class ModernCellRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;
    private static final Border CELL_PADDING = BorderFactory.createEmptyBorder(0, 12, 0, 12);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        setBorder(CELL_PADDING);
        if (isSelected) {
            setBackground(UiTheme.TABLE_ROW_SELECTED);
            setForeground(UiTheme.TEXT_DARK);
        } else if (isHoveredRow(table, row)) {
            setBackground(UiTheme.TABLE_ROW_HOVER);
            setForeground(UiTheme.TEXT_DARK);
        } else {
            setBackground(UiTheme.CARD_BG);
            setForeground(UiTheme.TABLE_TEXT);
        }
        return this;
    }

    static boolean isHoveredRow(JTable table, int row) {
        Object prop = table.getClientProperty(UiFactory.CLIENT_PROP_HOVER_ROW);
        return prop instanceof Integer hovered && hovered == row;
    }
}
