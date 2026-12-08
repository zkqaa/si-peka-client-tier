package com.sipeka.client.util;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * SRP: pusat konfigurasi tema Dark Esports (FlatDarkLaf), palet Indigo–Cyan, dan tipografi Inter.
 * Menggunakan inner focus border (focusWidth = 0) dan unified ComboBox (buttonStyle = none)
 * sehingga komponen input tidak pernah memiliki border ganda atau menabrak elemen di sebelahnya.
 */
public final class UiTheme {

    // ===== Palet Latar Utama & Sidebar =====
    public static final Color BG_LIGHT = new Color(0x0A0E1A);       // Body/main: #0a0e1a
    public static final Color HEADER_BG = new Color(0x0D1117);      // Navbar: #0d1117
    public static final Color SIDEBAR_BG = new Color(0x0D1117);     // Sidebar top: #0d1117
    public static final Color SIDEBAR_BG_END = new Color(0x111827); // Sidebar bottom: #111827
    public static final Color SIDEBAR_BORDER = new Color(99, 102, 241, 38); // rgba(99,102,241,0.15)
    public static final Color SIDEBAR_CARD = new Color(255, 255, 255, 11);  // rgba(255,255,255,0.04)
    public static final Color SIDEBAR_CARD_BORDER = new Color(255, 255, 255, 21); // rgba(255,255,255,0.08)
    public static final Color SIDEBAR_HOVER = new Color(99, 102, 241, 31);  // rgba(99,102,241,0.12)
    public static final Color SIDEBAR_ACTIVE_BG = new Color(0x4F46E5);
    public static final Color SIDEBAR_TEXT = new Color(0xF1F5F9);
    public static final Color SIDEBAR_MUTED = new Color(0x94A3B8);

    // ===== Palet Kartu, Permukaan, Input & Teks =====
    public static final Color CARD_BG = new Color(0x111827);        // Card/panel: #111827
    public static final Color CARD_BORDER_ALPHA = new Color(255, 255, 255, 16); // rgba(255,255,255,0.06)
    public static final Color SURFACE_MUTED = new Color(0x161E31);
    public static final Color INPUT_BG = new Color(0x192132);       // rgba(255,255,255,0.05) on #111827
    public static final Color INPUT_BORDER = new Color(0x2A3449);   // rgba(255,255,255,0.10) on #111827
    public static final Color BORDER = new Color(0x1E2637);         // rgba(255,255,255,0.06) solid equiv
    public static final Color BORDER_STRONG = new Color(0x323C50);  // rgba(255,255,255,0.15)
    public static final Color TEXT_DARK = new Color(0xF1F5F9);      // Teks utama: #f1f5f9
    public static final Color TEXT_SUBTLE = new Color(0x94A3B8);    // Teks sekunder/label: #94a3b8
    public static final Color TEXT_MUTED = new Color(0x64748B);     // Subtitle/placeholder/breadcrumb: #64748b

    // ===== Palet Tabel =====
    public static final Color TABLE_HEADER_BG = new Color(0x161F38);    // rgba(99,102,241,0.08) on #111827
    public static final Color TABLE_BORDER = new Color(0x1C2434);       // rgba(255,255,255,0.05)
    public static final Color TABLE_DIVIDER = new Color(0x182030);      // rgba(255,255,255,0.04)
    public static final Color TABLE_ROW_HOVER = new Color(0x151D33);    // rgba(99,102,241,0.06)
    public static final Color TABLE_ROW_SELECTED = new Color(0x1E284B); // rgba(99,102,241,0.18)
    public static final Color TABLE_TEXT = new Color(0xE2E8F0);         // #e2e8f0

    // ===== Palet Aksen Esports (Indigo & Cyan) & Status Semantik =====
    public static final Color ACCENT = new Color(0x6366F1);         // Indigo: #6366f1
    public static final Color ACCENT_HOVER = new Color(0x4F46E5);   // Indigo deep: #4f46e5
    public static final Color ACCENT_LIGHT = new Color(0x818CF8);   // Indigo soft text: #818cf8
    public static final Color CYAN = new Color(0x22D3EE);           // Cyan highlight: #22d3ee
    public static final Color ACCENT_SOFT = CYAN;
    public static final Color PURPLE = new Color(0xA855F7);         // Purple accent: #a855f7
    public static final Color ACCENT_TINT = new Color(99, 102, 241, 38);   // rgba(99,102,241,0.15)
    public static final Color ACCENT_BORDER = new Color(99, 102, 241, 77); // rgba(99,102,241,0.30)

    public static final Color SUCCESS = new Color(0x10B981);        // Emerald: #10b981
    public static final Color SUCCESS_BG = new Color(16, 185, 129, 38);
    public static final Color SUCCESS_BORDER = new Color(16, 185, 129, 77);

    public static final Color WARNING = new Color(0xF59E0B);        // Amber: #f59e0b
    public static final Color WARNING_HOVER = new Color(0xFBBF24);
    public static final Color WARNING_BG = new Color(245, 158, 11, 38);
    public static final Color WARNING_BORDER = new Color(245, 158, 11, 77);

    public static final Color DANGER = new Color(0xEF4444);         // Red: #ef4444
    public static final Color DANGER_SOFT = new Color(0xF87171);    // #f87171
    public static final Color DANGER_HOVER = new Color(0xF87171);
    public static final Color DANGER_BG = new Color(239, 68, 68, 38);
    public static final Color DANGER_BORDER = new Color(239, 68, 68, 77);

    // ===== Hierarki Tipografi =====
    public static final String FONT_FAMILY = resolveFontFamily();
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_METRIC = new Font(FONT_FAMILY, Font.BOLD, 28);

    private UiTheme() {
        // Utility class
    }

    /** Wajib dipanggil di EDT sebelum frame pertama dibuat. */
    public static void install() {
        UIManager.put("defaultFont", FONT_BODY);
        FlatDarkLaf.setup();

        // Latar belakang global & dialog
        UIManager.put("Panel.background", BG_LIGHT);
        UIManager.put("Viewport.background", BG_LIGHT);
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("Label.foreground", TEXT_DARK);
        UIManager.put("CheckBox.foreground", TEXT_DARK);
        UIManager.put("Separator.foreground", BORDER);

        // Sudut membulat 8px & panah chevron tunggal bersih (anti double-border macOS ComboBox)
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ProgressBar.arc", 8);
        UIManager.put("Component.arrowType", "chevron");
        UIManager.put("PopupMenu.borderCornerRadius", 10);
        UIManager.put("PopupMenu.background", CARD_BG);
        UIManager.put("PopupMenu.borderColor", BORDER_STRONG);

        // Inner focus border: tajam di dalam batas komponen, TIDAK makan ruang keluar (anti-nabrak)
        UIManager.put("Component.focusWidth", 0);
        UIManager.put("Component.innerFocusWidth", 1.5f);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.focusedBorderColor", ACCENT);
        UIManager.put("Component.borderColor", INPUT_BORDER);
        UIManager.put("Component.minimumWidth", 50);

        // Input form gelap elegan
        UIManager.put("TextField.background", INPUT_BG);
        UIManager.put("TextField.foreground", TEXT_DARK);
        UIManager.put("TextField.caretForeground", CYAN);
        UIManager.put("TextField.placeholderForeground", TEXT_MUTED);
        UIManager.put("TextField.selectionBackground", ACCENT);
        UIManager.put("TextField.margin", new Insets(6, 10, 6, 10));

        UIManager.put("PasswordField.background", INPUT_BG);
        UIManager.put("PasswordField.foreground", TEXT_DARK);
        UIManager.put("PasswordField.caretForeground", CYAN);
        UIManager.put("PasswordField.placeholderForeground", TEXT_MUTED);
        UIManager.put("PasswordField.selectionBackground", ACCENT);
        UIManager.put("PasswordField.margin", new Insets(6, 10, 6, 10));

        // JComboBox: satu kesatuan kotak (buttonStyle = none), tanpa kapsul ganda di sisi kanan
        UIManager.put("ComboBox.buttonStyle", "none");
        UIManager.put("ComboBox.background", INPUT_BG);
        UIManager.put("ComboBox.editableBackground", INPUT_BG);
        UIManager.put("ComboBox.foreground", TEXT_DARK);
        UIManager.put("ComboBox.buttonBackground", INPUT_BG);
        UIManager.put("ComboBox.buttonEditableBackground", INPUT_BG);
        UIManager.put("ComboBox.buttonSeparatorColor", null);
        UIManager.put("ComboBox.buttonArrowColor", TEXT_SUBTLE);
        UIManager.put("ComboBox.buttonHoverArrowColor", CYAN);
        UIManager.put("ComboBox.popupBackground", CARD_BG);
        UIManager.put("ComboBox.selectionBackground", TABLE_ROW_SELECTED);
        UIManager.put("ComboBox.selectionForeground", TEXT_DARK);
        UIManager.put("ComboBox.padding", new Insets(5, 10, 5, 10));
        UIManager.put("ComboBox.minimumWidth", 60);

        // JSpinner rapi seragam
        UIManager.put("Spinner.buttonStyle", "button");
        UIManager.put("Spinner.background", INPUT_BG);
        UIManager.put("Spinner.foreground", TEXT_DARK);
        UIManager.put("Spinner.buttonBackground", INPUT_BG);
        UIManager.put("Spinner.buttonSeparatorColor", INPUT_BORDER);
        UIManager.put("Spinner.buttonArrowColor", TEXT_SUBTLE);
        UIManager.put("Spinner.buttonHoverArrowColor", CYAN);
        UIManager.put("Spinner.padding", new Insets(5, 10, 5, 10));

        UIManager.put("CheckBox.icon.background", INPUT_BG);
        UIManager.put("CheckBox.icon.borderColor", INPUT_BORDER);
        UIManager.put("CheckBox.icon.selectedBackground", ACCENT);
        UIManager.put("CheckBox.icon.selectedBorderColor", ACCENT);
        UIManager.put("CheckBox.icon.checkmarkColor", Color.WHITE);

        // ScrollBar custom 6px indigo
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(0, 0, 0, 0));
        UIManager.put("ScrollBar.track", new Color(255, 255, 255, 8));
        UIManager.put("ScrollBar.thumb", new Color(99, 102, 241, 102));
        UIManager.put("ScrollBar.hoverThumbColor", new Color(99, 102, 241, 178));
        UIManager.put("ScrollBar.pressedThumbColor", ACCENT);

        // JTable Dark Esports
        Border emptyCell = BorderFactory.createEmptyBorder(0, 12, 0, 12);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("Table.foreground", TABLE_TEXT);
        UIManager.put("Table.background", CARD_BG);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("Table.gridColor", TABLE_DIVIDER);
        UIManager.put("Table.selectionBackground", TABLE_ROW_SELECTED);
        UIManager.put("Table.selectionForeground", TEXT_DARK);
        UIManager.put("Table.selectionInactiveBackground", TABLE_ROW_SELECTED);
        UIManager.put("Table.selectionInactiveForeground", TEXT_DARK);
        UIManager.put("Table.cellMargins", new Insets(0, 12, 0, 12));
        UIManager.put("Table.focusCellHighlightBorder", emptyCell);

        UIManager.put("TableHeader.height", 40);
        UIManager.put("TableHeader.font", FONT_SMALL_BOLD);
        UIManager.put("TableHeader.background", TABLE_HEADER_BG);
        UIManager.put("TableHeader.foreground", TEXT_SUBTLE);
        UIManager.put("TableHeader.bottomSeparatorColor", TABLE_BORDER);
        UIManager.put("TableHeader.separatorColor", TABLE_HEADER_BG);
        UIManager.put("TableHeader.cellMargins", new Insets(0, 12, 0, 12));

        // Tab navigasi underline 2px #6366f1
        UIManager.put("TabbedPane.background", BG_LIGHT);
        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("TabbedPane.tabSelectionHeight", 2);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.inactiveUnderlineColor", BORDER);
        UIManager.put("TabbedPane.contentAreaColor", BORDER);
        UIManager.put("TabbedPane.hoverColor", new Color(99, 102, 241, 22));
        UIManager.put("TabbedPane.focusColor", new Color(99, 102, 241, 22));
        UIManager.put("TabbedPane.selectedForeground", ACCENT);
        UIManager.put("TabbedPane.foreground", TEXT_MUTED);
        UIManager.put("TabbedPane.hoverForeground", TEXT_SUBTLE);
        UIManager.put("TabbedPane.font", FONT_BODY_BOLD);
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 18, 8, 18));
    }

    private static String resolveFontFamily() {
        Set<String> available = Arrays.stream(
                        GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
                .collect(Collectors.toSet());
        if (available.contains("Inter")) {
            return "Inter";
        }
        if (available.contains("Segoe UI")) {
            return "Segoe UI";
        }
        return Font.SANS_SERIF;
    }
}
