package com.sipeka.client.view.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.model.Identifiable;
import com.sipeka.client.util.UiTheme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.LayoutManager;

/**
 * SRP: factory komponen Swing dengan gaya seragam (DRY), memakai style class FlatLaf.
 */
public final class UiFactory {

    private UiFactory() {
        // Utility class
    }

    public static JPanel createCard(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");
        return card;
    }

    /** styleClass FlatLaf: h00, h0, h1, h2, h3, h4, large, medium, small, mini. */
    public static JLabel createLabel(String text, String styleClass, Color foreground) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, styleClass);
        label.setForeground(foreground);
        return label;
    }

    public static JLabel createTitle(String text) {
        return createLabel(text, "h3", UiTheme.TEXT_DARK);
    }

    public static JLabel createMuted(String text) {
        return createLabel(text, "small", UiTheme.TEXT_MUTED);
    }

    public static JButton createPrimaryButton(String text) {
        JButton button = createButton(text);
        button.setBackground(UiTheme.ACCENT);
        button.setForeground(Color.WHITE);
        button.putClientProperty(FlatClientProperties.STYLE, "font: bold; borderWidth: 0");
        return button;
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text);
    }

    public static JButton createDangerButton(String text) {
        JButton button = createButton(text);
        button.setForeground(UiTheme.DANGER);
        return button;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return field;
    }

    /** Memilih item combo berdasarkan primary key; tidak berubah bila id tidak ditemukan. */
    public static <T extends Identifiable> void selectById(JComboBox<T> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        return button;
    }
}
