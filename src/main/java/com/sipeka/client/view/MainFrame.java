package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.sipeka.client.util.Session;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    // Palet Warna Modern (Navy Gelap & Biru Segar)
    private static final Color SIDEBAR_BG   = new Color(0x0F, 0x17, 0x2A);
    private static final Color SIDEBAR_TEXT = new Color(0xCB, 0xD5, 0xE1);
    private static final Color ACCENT_BLUE  = new Color(0x25, 0x63, 0xEB);
    private static final Color CONTENT_BG   = new Color(0xF1, 0xF5, 0xF9);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color TEXT_DARK    = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_MUTED   = new Color(0x64, 0x74, 0x8B);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel lblPageTitle = new JLabel("Dashboard Utama");
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public MainFrame() {
        setTitle("SI-PEKA — Sistem Pengelolaan Kompetisi Esports & Kas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
        setLayout(new MigLayout("fill, insets 0, gap 0", "[240!][grow]", "[grow]"));

        // 1. SIDEBAR KIRI
        JPanel sidebar = new JPanel(new MigLayout("wrap 1, fillx, insets 20 16 20 16, gapy 6", "[grow]", "[][][grow][]"));
        sidebar.setBackground(SIDEBAR_BG);

        // Brand Header
        JPanel brandPanel = new JPanel(new MigLayout("wrap 1, insets 0 4 16 4, gapy 2"));
        brandPanel.setOpaque(false);
        JLabel lblLogo = new JLabel("SI-PEKA");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Esports & Kas Manager");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(0x60, 0xA5, 0xFA));
        brandPanel.add(lblLogo);
        brandPanel.add(lblSub);
        sidebar.add(brandPanel, "growx");

        // Menu Navigasi
        JPanel menuPanel = new JPanel(new MigLayout("wrap 1, fillx, insets 0, gapy 6", "[grow]"));
        menuPanel.setOpaque(false);

        addNavButton(menuPanel, "DASHBOARD", "Dashboard Utama", "Dashboard");
        addNavButton(menuPanel, "USER", "1. Manajemen User", "1. Manajemen User");
        addNavButton(menuPanel, "MASTER", "2. Master Data", "2. Master Data");
        addNavButton(menuPanel, "KOMPETISI", "3. Kompetisi", "3. Kompetisi");
        addNavButton(menuPanel, "PENGATURAN", "4. Pengaturan", "4. Pengaturan");
        if (Session.hasAksesKas()) {
            addNavButton(menuPanel, "KAS", "5. Transaksi & Kas", "5. Transaksi & Kas");
        }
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
        contentPanel.add(createPlaceholder("Modul 5: Transaksi & Kas (Internal)", "PIC: M. Azka Syamil J. — Metode, Kategori, Validasi, Kas Transaksi"), "KAS");
        contentPanel.add(createPlaceholder("Modul 6: Report (Laporan)", "PIC: M. Azka Syamil J. — Laporan Arus Kas & Laporan Kompetisi"), "REPORT");

        rightArea.add(topBar, "growx, wrap");
        rightArea.add(contentPanel, "grow");

        add(sidebar, "growy");
        add(rightArea, "grow");

        // Set menu awal aktif ke Dashboard
        setActiveNav("DASHBOARD", "Dashboard Utama");
    }

    private void addNavButton(JPanel parent, String key, String pageTitle, String label) {
        JButton btn = new JButton(label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 10,14,10,14");
        btn.addActionListener(e -> setActiveNav(key, pageTitle));
        navButtons.put(key, btn);
        parent.add(btn, "growx");
    }

    private void setActiveNav(String activeKey, String pageTitle) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(activeKey)) {
                b.setBackground(ACCENT_BLUE);
                b.setForeground(Color.WHITE);
                b.setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else {
                b.setBackground(SIDEBAR_BG);
                b.setForeground(SIDEBAR_TEXT);
                b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            }
        }
        lblPageTitle.setText(pageTitle);
        cardLayout.show(contentPanel, activeKey);
    }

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
            cards.add(createKpiCard("Saldo Kas Internal", "Rp 4.250.000", "Khusus Panitia", new Color(0x05, 0x96, 0x69)));
        } else {
            cards.add(createKpiCard("Fase Aktif", "Liga S1", "Top 4 Lolos Playoffs", new Color(0x05, 0x96, 0x69)));
        }
        dash.add(cards, "growx, wrap");

        // Tabel Jadwal Pertandingan Terbaru (Data Sampel)
        JPanel tableCard = new JPanel(new MigLayout("fill, insets 18 20 18 20, gapy 12", "[grow]", "[][grow]"));
        tableCard.setBackground(CARD_BG);
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        JLabel lblTblTitle = new JLabel("Jadwal & Hasil Pertandingan Terbaru");
        lblTblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTblTitle.setForeground(TEXT_DARK);
        tableCard.add(lblTblTitle, "wrap");

        String[] cols = {"Kode Match", "Turnamen", "Babak", "Tim A", "Skor", "Tim B", "Status"};
        Object[][] rows = {
            {"ML-W1-01", "Polindra Esports League S1", "Regular Season W1", "Polindra Wolves", "2 - 1", "Indramayu Cyber", "SELESAI"},
            {"ML-W1-02", "Polindra Esports League S1", "Regular Season W1", "TI Storm", "1 - 1", "Delta Squad", "LIVE"},
            {"VAL-QF-01", "Polindra Valorant Cup 2026", "Quarter Final", "Phantom Five", "0 - 0", "Vanguard ID", "TERJADWAL"}
        };
        JTable table = new JTable(new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xE2, 0xE8, 0xF0));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0)));
        tableCard.add(scroll, "grow");

        dash.add(tableCard, "grow");
        return dash;
    }

    private JPanel createKpiCard(String title, String value, String sub, Color accent) {
        JPanel card = new JPanel(new MigLayout("wrap 1, fillx, insets 16 18 16 18, gapy 4"));
        card.setBackground(CARD_BG);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 14");
        card.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, accent));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(TEXT_MUTED);

        JLabel lblVal = new JLabel(value);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblVal.setForeground(TEXT_DARK);

        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(accent);

        card.add(lblTitle);
        card.add(lblVal);
        card.add(lblSub);
        return card;
    }

    private JPanel createPlaceholder(String title, String subtitle) {
        JPanel p = new JPanel(new MigLayout("fill, insets 24"));
        p.setBackground(CONTENT_BG);

        JPanel box = new JPanel(new MigLayout("wrap 1, insets 30 40 30 40, gapy 8", "[center]"));
        box.setBackground(CARD_BG);
        box.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(TEXT_DARK);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(TEXT_MUTED);

        box.add(lbl);
        box.add(lblSub);
        p.add(box, "align center");
        return p;
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}