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

    /**
     * Pemanggilan panel tiap PIC (cukup 1 baris per modul).
     */
    private void registerModules() {
        registerModule(AppMenu.DASHBOARD, new DashboardPanel());
        registerModule(AppMenu.USER, new UserManagementPanel());
        registerModule(AppMenu.MASTER, new MasterDataPanel());
        registerModule(AppMenu.KOMPETISI, new KompetisiPanel());
        registerModule(AppMenu.PENGATURAN, new PengaturanPanel());
        if (Session.hasAksesKas()) {
            // Panel kas tidak dibuat sama sekali untuk role tanpa akses kas
            registerModule(AppMenu.KAS, new ModulePlaceholderPanel("5. Transaksi & Kas", "Muhammad Azka Syamil Jundulloh"));
        }
<<<<<<< HEAD
        addNavButton(menuPanel, "REPORT", "6. Report (Laporan)", "6. Report (Laporan)");

        sidebar.add(menuPanel, "growx");
        sidebar.add(new JLabel(), "growy"); // Spacer dorong ke bawah

        // Footer Info User di Sidebar
        JPanel userBadge = new JPanel(new MigLayout("wrap 1, insets 10 12 10 12, gapy 2", "[grow]"));
        userBadge.setBackground(new Color(0x1E, 0x29, 0x3B));
        userBadge.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        String userName = Session.getNama() != null ? Session.getNama() : "Admin Panitia";
        String userRole = Session.getRole() != null ? Session.getRole() : "Administrator";
        JLabel lblUser = new JLabel(userName);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(Color.WHITE);
        JLabel lblRole = new JLabel(userRole + (Session.hasAksesKas() ? " • Akses Kas" : ""));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRole.setForeground(new Color(0x94, 0xA3, 0xB8));
        userBadge.add(lblUser);
        userBadge.add(lblRole);
        sidebar.add(userBadge, "growx");

        // 2. AREA KANAN (HEADER + KONTEN)
        JPanel rightArea = new JPanel(new MigLayout("fill, insets 0, gap 0", "[grow]", "[60!][grow]"));
        rightArea.setBackground(CONTENT_BG);

        // Top Bar
        JPanel topBar = new JPanel(new MigLayout("fillx, insets 0 24 0 24", "[grow][]", "[]"));
        topBar.setBackground(CARD_BG);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE2, 0xE8, 0xF0)));

        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPageTitle.setForeground(TEXT_DARK);
        topBar.add(lblPageTitle, "aligny center");

        JLabel lblStatus = new JLabel("● Server: Lokal (Draft)");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(new Color(0x05, 0x96, 0x69));
        topBar.add(lblStatus, "aligny center");

        // Panel Konten (CardLayout)
        contentPanel.setBackground(CONTENT_BG);
        contentPanel.add(createDashboardPanel(), "DASHBOARD");
        contentPanel.add(createPlaceholder("Modul 1: Manajemen User", "PIC: Nana Irawan — Role & Hak Akses, Data User"), "USER");
        contentPanel.add(createPlaceholder("Modul 2: Master Data", "PIC: Nana Irawan — Cabang Game, Data Tim, Data Pemain (Roster)"), "MASTER");
        contentPanel.add(createPlaceholder("Modul 3: Kompetisi", "PIC: Alexander R. W. — Fase Kompetisi, Pertandingan & Skor, Klasemen"), "KOMPETISI");
        contentPanel.add(createPlaceholder("Modul 4: Pengaturan", "PIC: Alexander R. W. — Pengaturan Turnamen & WebSocket"), "PENGATURAN");
        if (Session.hasAksesKas()) {
            contentPanel.add(new KasPanel(), "KAS");
        }
        contentPanel.add(new ReportPanel(), "REPORT");

        rightArea.add(topBar, "growx, wrap");
        rightArea.add(contentPanel, "grow");

        add(sidebar, "growy");
        add(rightArea, "grow");

        // Set menu awal aktif ke Dashboard
        setActiveNav("DASHBOARD", "Dashboard Utama");
=======
        registerModule(AppMenu.REPORT, new ModulePlaceholderPanel("6. Report (Laporan)", "Muhammad Azka Syamil Jundulloh"));
>>>>>>> 10d0511812ebdea45554c067490898ac8edcb145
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

<<<<<<< HEAD
    private JPanel createDashboardPanel() {
        JPanel dash = new JPanel(new MigLayout("fillx, insets 24, gapy 20", "[grow]", "[][][grow]"));
        dash.setBackground(CONTENT_BG);

        // Banner Sambutan
        JPanel banner = new JPanel(new MigLayout("fillx, insets 20 24 20 24", "[grow]", "[]4[]"));
        banner.setBackground(ACCENT_BLUE);
        banner.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        JLabel lblHi = new JLabel("Selamat Datang di SI-PEKA");
        lblHi.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHi.setForeground(Color.WHITE);
        JLabel lblDesc = new JLabel("Polindra Esports League S1 (MLBB) & Polindra Valorant Cup 2026 — Format Liga & Playoffs");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(0xDB, 0xEA, 0xFE));

        banner.add(lblHi, "wrap");
        banner.add(lblDesc);
        dash.add(banner, "growx, wrap");

        // 4 Kartu Ringkasan (KPI Cards)
        JPanel cards = new JPanel(new MigLayout("fillx, insets 0, gapx 16", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]"));
        cards.setOpaque(false);
        cards.add(createKpiCard("Cabang Game", "2 Aktif", "MLBB & Valorant", new Color(0x25, 0x63, 0xEB)));
        cards.add(createKpiCard("Tim Terdaftar", "8 Tim", "6 Lunas • 2 Pending", new Color(0x02, 0x84, 0xC7)));
        cards.add(createKpiCard("Pertandingan", "12 Match", "Regular Season (BO3)", new Color(0x7C, 0x3A, 0xED)));
        if (Session.hasAksesKas()) {
            cards.add(createKpiCard("Saldo Kas Internal", "Rp 2.994.950", "Khusus Panitia", new Color(0x05, 0x96, 0x69)));
=======
    private void updateServerStatus() {
        if (Session.isOfflineMode()) {
            lblServerStatus.setText("● Mode Offline (Data Sampel)");
            lblServerStatus.setForeground(UiTheme.WARNING);
>>>>>>> 10d0511812ebdea45554c067490898ac8edcb145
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
