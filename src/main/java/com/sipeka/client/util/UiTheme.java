package com.sipeka.client.util;

import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.UIManager;
import java.awt.Color;

/**
 * SRP: pusat konfigurasi tema (FlatMacLightLaf) dan palet warna aplikasi.
 */
public final class UiTheme {
    public static final Color SIDEBAR_BG = new Color(0x0F172A);
    public static final Color SIDEBAR_CARD = new Color(0x1E293B);
    public static final Color SIDEBAR_TEXT = new Color(0xCBD5E1);
    public static final Color ACCENT = new Color(0x2563EB);
    public static final Color ACCENT_SOFT = new Color(0x60A5FA);
    public static final Color BG_LIGHT = new Color(0xF1F5F9);
    public static final Color TEXT_DARK = new Color(0x0F172A);
    public static final Color TEXT_MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color SUCCESS = new Color(0x059669);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color DANGER = new Color(0xDC2626);

    private UiTheme() {
        // Utility class
    }

    /** Wajib dipanggil di EDT sebelum frame pertama dibuat. */
    public static void install() {
        FlatMacLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("TableHeader.height", 32);
        UIManager.put("TabbedPane.tabHeight", 36);
    }
}
