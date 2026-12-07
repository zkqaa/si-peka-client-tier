package com.sipeka.client.view;

import com.sipeka.client.api.ApiClient;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.ModulePlaceholderPanel;
import com.sipeka.client.view.component.SidebarPanel;
import com.sipeka.client.view.component.UiFactory;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Frame utama: sidebar (navigasi) + header + konten CardLayout.
 * MainFrame hanya merangkai modul; logika tiap modul ada di panelnya masing-masing (SRP).
 */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel lblTitle = UiFactory.createLabel(" ", "h3", UiTheme.TEXT_DARK);
    private final JLabel lblServerStatus = new JLabel();
    private final SidebarPanel sidebar = new SidebarPanel(Session.hasAksesKas());

    public MainFrame() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setTitle("SI-PEKA — Sistem Pengelolaan Kompetisi Esports & Kas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        setLayout(new MigLayout("fill, insets 0, gap 0", "[240!][grow,fill]", "[grow,fill]"));
        add(sidebar);
        add(buildRightArea());
    }

    private void setupEventHandlers() {
        sidebar.setOnMenuSelected(this::showMenu);
        sidebar.setOnLogout(this::logout);
    }

    private void loadInitialData() {
        showMenu(AppMenu.DASHBOARD);
        updateServerStatus();
    }

    private JPanel buildRightArea() {
        JPanel right = new JPanel(new MigLayout("fill, wrap 1, insets 0, gap 0", "[grow,fill]", "[60!][grow,fill]"));
        right.setBackground(UiTheme.BG_LIGHT);
        contentPanel.setOpaque(false);
        registerModules();
        right.add(buildHeader());
        right.add(contentPanel);
        return right;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new MigLayout("fill, insets 0 24 0 24", "[grow][]", "[center]"));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));
        lblServerStatus.putClientProperty("FlatLaf.styleClass", "medium");
        header.add(lblTitle);
        header.add(lblServerStatus);
        return header;
    }

    /** Pemanggilan panel tiap PIC (cukup 1 baris per modul). */
    private void registerModules() {
        registerModule(AppMenu.DASHBOARD, new DashboardPanel());
        registerModule(AppMenu.USER, new UserManagementPanel());
        registerModule(AppMenu.MASTER, new MasterDataPanel());
        registerModule(AppMenu.KOMPETISI, new ModulePlaceholderPanel("3. Kompetisi", "Alexander Raynanda Wibowo"));
        registerModule(AppMenu.PENGATURAN, new ModulePlaceholderPanel("4. Pengaturan", "Alexander Raynanda Wibowo"));
        if (Session.hasAksesKas()) {
            // Panel kas tidak dibuat sama sekali untuk role tanpa akses kas
            registerModule(AppMenu.KAS, new ModulePlaceholderPanel("5. Transaksi & Kas", "Muhammad Azka Syamil Jundulloh"));
        }
        registerModule(AppMenu.REPORT, new ModulePlaceholderPanel("6. Report (Laporan)", "Muhammad Azka Syamil Jundulloh"));
    }

    private void registerModule(AppMenu menu, JComponent panel) {
        contentPanel.add(panel, menu.name());
    }

    private void showMenu(AppMenu menu) {
        if (!menu.isAllowed(Session.hasAksesKas()) || !sidebar.isMenuVisible(menu)) {
            return;
        }
        sidebar.setActiveMenu(menu);
        lblTitle.setText(menu.getTitle());
        cardLayout.show(contentPanel, menu.name());
    }

    private void updateServerStatus() {
        if (Session.isOfflineMode()) {
            lblServerStatus.setText("● Mode Offline (Data Sampel)");
            lblServerStatus.setForeground(UiTheme.WARNING);
        } else {
            lblServerStatus.setText("● Online: " + ApiClient.getInstance().getBaseUrl());
            lblServerStatus.setForeground(UiTheme.SUCCESS);
        }
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Keluar dari akun " + Session.getUsername() + "?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
