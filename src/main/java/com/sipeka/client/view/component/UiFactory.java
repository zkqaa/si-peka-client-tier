package com.sipeka.client.view.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.model.Identifiable;
import com.sipeka.client.util.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;

/**
 * SRP: factory komponen Swing dengan tema Dark Esports (Indigo #6366f1 & Cyan #22d3ee).
 */
public final class UiFactory {

    /** Client property pada JTable untuk menyimpan indeks baris yang sedang di-hover kursor. */
    public static final String CLIENT_PROP_HOVER_ROW = "sipeka.hoverRow";

    private static final Color GRADIENT_PRIMARY_START = new Color(0x6366F1);
    private static final Color GRADIENT_PRIMARY_END = new Color(0x4F46E5);
    private static final Color GRADIENT_HOVER_START = new Color(0x7477F8);
    private static final Color GRADIENT_HOVER_END = new Color(0x5B52F0);
    private static final Color GRADIENT_PRESS_START = new Color(0x4F46E5);
    private static final Color GRADIENT_PRESS_END = new Color(0x4338CA);
    private static final Color BTN_DISABLED_BG = new Color(0x192030);
    private static final Color BTN_DISABLED_FG = new Color(0x475569);

    private static final String WARNING_BTN_STYLE =
            "arc: 8; background: #2A2317; foreground: #FBBF24; "
                    + "hoverBackground: #3B2F19; pressedBackground: #4B3B1B; "
                    + "borderColor: #6B501E; disabledBackground: #141B29; "
                    + "disabledText: #475569; disabledBorderColor: #1E2637; "
                    + "borderWidth: 1; focusWidth: 0; font: bold; margin: 8,16,8,16";

    private static final String DANGER_BTN_STYLE =
            "arc: 8; background: #2A1621; foreground: #EF4444; "
                    + "hoverBackground: #3D1A28; pressedBackground: #4F1D2E; "
                    + "borderColor: #632433; disabledBackground: #141B29; "
                    + "disabledText: #475569; disabledBorderColor: #1E2637; "
                    + "borderWidth: 1; focusWidth: 0; font: bold; margin: 8,16,8,16";

    private static final String SECONDARY_BTN_STYLE =
            "arc: 8; background: #111827; foreground: #94A3B8; "
                    + "hoverBackground: #1E2638; pressedBackground: #283248; "
                    + "borderColor: #323C50; disabledBackground: #121826; "
                    + "disabledText: #475569; disabledBorderColor: #1E2637; "
                    + "borderWidth: 1; focusWidth: 0; margin: 8,16,8,16";

    private UiFactory() {
        // Utility class
    }

    /** Kartu #111827 dengan sudut membulat 12px, border rgba(255,255,255,0.06), dan bayangan halus. */
    public static JPanel createCard(LayoutManager layout) {
        return new DarkCardPanel(layout);
    }

    /** styleClass FlatLaf: h00, h0, h1, h2, h3, h4, large, medium, small, mini. */
    public static JLabel createLabel(String text, String styleClass, Color foreground) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, styleClass);
        label.setForeground(foreground);
        return label;
    }

    public static JLabel createPageTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.FONT_PAGE_TITLE);
        label.setForeground(UiTheme.TEXT_DARK);
        return label;
    }

    public static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.FONT_SECTION_TITLE);
        label.setForeground(UiTheme.TEXT_DARK);
        return label;
    }

    public static JLabel createSubtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.FONT_SUBTITLE);
        label.setForeground(UiTheme.TEXT_MUTED);
        return label;
    }

    public static JLabel createMuted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.FONT_SMALL);
        label.setForeground(UiTheme.TEXT_MUTED);
        return label;
    }

    /** Tombol Primary dengan linear-gradient(135deg, #6366f1, #4f46e5) dan hover brightness(1.1). */
    public static JButton createPrimaryButton(String text) {
        return new GradientPrimaryButton(text);
    }

    public static JButton createWarningButton(String text) {
        return createStyledButton(text, WARNING_BTN_STYLE);
    }

    /** Tombol Secondary: latar transparan/gelap, border rgba(255,255,255,0.15), teks #94a3b8. */
    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, SECONDARY_BTN_STYLE);
    }

    /** Tombol Danger: latar rgba(239,68,68,0.15), border rgba(239,68,68,0.3), teks #ef4444. */
    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER_BTN_STYLE);
    }

    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return field;
    }

    /** Menerapkan gaya tabel Dark Esports: header rgba(99,102,241,0.08), hover rgba(99,102,241,0.06). */
    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setBackground(UiTheme.CARD_BG);
        table.setForeground(UiTheme.TABLE_TEXT);
        table.setGridColor(UiTheme.TABLE_DIVIDER);
        table.setSelectionBackground(UiTheme.TABLE_ROW_SELECTED);
        table.setSelectionForeground(UiTheme.TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(UiTheme.FONT_SMALL_BOLD);
        table.getTableHeader().setBackground(UiTheme.TABLE_HEADER_BG);
        table.getTableHeader().setForeground(UiTheme.TEXT_SUBTLE);
        ModernCellRenderer renderer = new ModernCellRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        installHoverTracker(table);
    }

    /** Membungkus JTable dalam JScrollPane dengan border 1px rgba(255,255,255,0.05). */
    public static JScrollPane createTableScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.TABLE_BORDER));
        scrollPane.setBackground(UiTheme.CARD_BG);
        scrollPane.getViewport().setBackground(UiTheme.CARD_BG);
        return scrollPane;
    }

    public static <T extends Identifiable> void selectById(JComboBox<T> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private static JButton createStyledButton(String text, String flatStyle) {
        JButton button = new JButton(text);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE, flatStyle);
        return button;
    }

    private static void installHoverTracker(JTable table) {
        table.putClientProperty(CLIENT_PROP_HOVER_ROW, -1);
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHoverRow(table, table.rowAtPoint(e.getPoint()));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                updateHoverRow(table, -1);
            }
        });
    }

    private static void updateHoverRow(JTable table, int newRow) {
        Object current = table.getClientProperty(CLIENT_PROP_HOVER_ROW);
        int oldRow = current instanceof Integer idx ? idx : -1;
        if (oldRow != newRow) {
            table.putClientProperty(CLIENT_PROP_HOVER_ROW, newRow);
            table.repaint();
        }
    }

    /** Panel kartu #111827 dengan radius 12px, bayangan luar halus, dan border rgba(255,255,255,0.06). */
    private static final class DarkCardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int RADIUS = 24; // diameter 24 = border-radius 12px

        DarkCardPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBackground(UiTheme.CARD_BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Box-shadow halus di bawah kartu
                g2.setColor(new Color(0, 0, 0, 55));
                g2.fill(new RoundRectangle2D.Float(0, 2, w, h - 2, RADIUS, RADIUS));

                // Isi kartu #111827
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h - 1, RADIUS, RADIUS));

                // Border 1px rgba(255,255,255,0.06)
                g2.setColor(UiTheme.CARD_BORDER_ALPHA);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.0f, h - 2.0f, RADIUS, RADIUS));
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** Tombol Primary dengan gradient diagonal #6366f1 → #4f46e5 dan radius 8px. */
    private static final class GradientPrimaryButton extends JButton {
        private static final long serialVersionUID = 1L;
        private static final int ARC_DIAMETER = 16; // border-radius 8px

        GradientPrimaryButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(UiTheme.FONT_BODY_BOLD);
            setForeground(Color.WHITE);
            setMargin(new Insets(8, 16, 8, 16));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                if (!isEnabled()) {
                    g2.setColor(BTN_DISABLED_BG);
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, ARC_DIAMETER, ARC_DIAMETER));
                    g2.setColor(UiTheme.BORDER);
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, ARC_DIAMETER, ARC_DIAMETER));
                    setForeground(BTN_DISABLED_FG);
                } else {
                    setForeground(Color.WHITE);
                    Color start = GRADIENT_PRIMARY_START;
                    Color end = GRADIENT_PRIMARY_END;
                    if (getModel().isPressed()) {
                        start = GRADIENT_PRESS_START;
                        end = GRADIENT_PRESS_END;
                    } else if (getModel().isRollover()) {
                        start = GRADIENT_HOVER_START;
                        end = GRADIENT_HOVER_END;
                    }
                    g2.setPaint(new GradientPaint(0, 0, start, w, h, end));
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, ARC_DIAMETER, ARC_DIAMETER));
                }
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
