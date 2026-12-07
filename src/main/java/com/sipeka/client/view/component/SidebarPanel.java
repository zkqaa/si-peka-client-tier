package com.sipeka.client.view.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.AppMenu;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * SRP: sidebar navigasi. Hanya bertugas menampilkan menu sesuai hak akses
 * dan memberi tahu listener saat menu dipilih; tidak mengetahui isi panel.
 */
public class SidebarPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String LAYOUT_CONSTRAINTS = "wrap 1, fill, insets 20 16 20 16";
    private static final String COLUMN_CONSTRAINTS = "[grow,fill]";
    private static final String ROW_CONSTRAINTS = "[]2[]18[]push[]8[]";
    private static final String MENU_STYLE = "arc: 10; margin: 10,14,10,14; borderWidth: 0; focusWidth: 0";

    private final Map<AppMenu, JButton> menuButtons = new EnumMap<>(AppMenu.class);
    private final JButton btnLogout = new JButton("Keluar (Logout)");
    private final boolean aksesKas;
    private transient Consumer<AppMenu> menuListener = menu -> { };
    private transient Runnable logoutListener = () -> { };

    public SidebarPanel(boolean aksesKas) {
        this.aksesKas = aksesKas;
        initializeUI();
        setupEventHandlers();
    }

    private void initializeUI() {
        setLayout(new MigLayout(LAYOUT_CONSTRAINTS, COLUMN_CONSTRAINTS, ROW_CONSTRAINTS));
        setBackground(UiTheme.SIDEBAR_BG);
        add(UiFactory.createLabel("SI-PEKA", "h2", Color.WHITE));
        add(UiFactory.createLabel("Esports & Kas Manager", "small", UiTheme.ACCENT_SOFT));
        add(buildMenuList());
        add(buildUserBadge());
        styleMenuButton(btnLogout);
        btnLogout.setForeground(new Color(0xFCA5A5));
        add(btnLogout);
    }

    private void setupEventHandlers() {
        menuButtons.forEach((menu, button) -> button.addActionListener(e -> menuListener.accept(menu)));
        btnLogout.addActionListener(e -> logoutListener.run());
    }

    private JPanel buildMenuList() {
        JPanel menus = new JPanel(new MigLayout("wrap 1, insets 0, gapy 4", COLUMN_CONSTRAINTS));
        menus.setOpaque(false);
        for (AppMenu menu : AppMenu.values()) {
            if (!menu.isAllowed(Session.getRole(), aksesKas)) {
                continue; // Sembunyikan menu yang tidak sesuai role / akses_kas
            }
            JButton button = new JButton(menu.getLabel());
            styleMenuButton(button);
            menuButtons.put(menu, button);
            menus.add(button);
        }
        return menus;
    }

    private JPanel buildUserBadge() {
        JPanel badge = new JPanel(new MigLayout("wrap 1, insets 10 12 10 12, gapy 2", COLUMN_CONSTRAINTS));
        badge.setBackground(UiTheme.SIDEBAR_CARD);
        badge.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        String nama = Session.getNama() != null ? Session.getNama() : "-";
        String role = (Session.getRole() != null ? Session.getRole() : "-")
                + (aksesKas ? " • Akses Kas" : "");
        badge.add(UiFactory.createLabel(nama, "medium", Color.WHITE));
        badge.add(UiFactory.createLabel(role, "small", new Color(0x94A3B8)));
        if (Session.isOfflineMode()) {
            badge.add(UiFactory.createLabel("Mode Offline (Demo)", "mini", new Color(0xFBBF24)));
        }
        return badge;
    }

    private void styleMenuButton(JButton button) {
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBackground(UiTheme.SIDEBAR_BG);
        button.setForeground(UiTheme.SIDEBAR_TEXT);
        button.putClientProperty(FlatClientProperties.STYLE, MENU_STYLE);
    }

    /** Menandai menu aktif (warna aksen + huruf tebal). */
    public void setActiveMenu(AppMenu active) {
        menuButtons.forEach((menu, button) -> {
            boolean selected = menu == active;
            button.setBackground(selected ? UiTheme.ACCENT : UiTheme.SIDEBAR_BG);
            button.setForeground(selected ? Color.WHITE : UiTheme.SIDEBAR_TEXT);
            button.setFont(button.getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN));
        });
    }

    public boolean isMenuVisible(AppMenu menu) {
        return menuButtons.containsKey(menu);
    }

    // ===== Setter listener =====

    public void setOnMenuSelected(Consumer<AppMenu> listener) {
        this.menuListener = Objects.requireNonNull(listener);
    }

    public void setOnLogout(Runnable listener) {
        this.logoutListener = Objects.requireNonNull(listener);
    }
}
