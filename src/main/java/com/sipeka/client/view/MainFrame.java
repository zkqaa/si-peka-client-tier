package com.sipeka.client.view;

import com.sipeka.client.App;
import com.sipeka.client.api.ApiClient;
import com.sipeka.client.api.RealtimeClient;
import com.sipeka.client.controller.KompetisiController;
import com.sipeka.client.controller.PengaturanController;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.SidebarPanel;
import com.sipeka.client.view.component.UiFactory;
import com.sipeka.client.worker.ApiWorker;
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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * akses role serta menyambungkan listener WebSocket realtime.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel lblTitle = UiFactory.createLabel(" ", "h3", UiTheme.TEXT_DARK);
    private final JLabel lblServerStatus = new JLabel();
    private final SidebarPanel sidebar = new SidebarPanel(Session.hasAksesKas());

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final KompetisiPanel kompetisiPanel = new KompetisiPanel();
    private final transient KompetisiController kompetisiController = new KompetisiController(kompetisiPanel);
    private final ReportPanel reportPanel = new ReportPanel();
    private PengaturanPanel pengaturanPanel;
    private transient PengaturanController pengaturanController;
    private KasPanel kasPanel;
    private transient RealtimeClient realtimeClient;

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
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopRealtime();
            }
        });
    }

    private void loadInitialData() {
        showMenu(AppMenu.DASHBOARD);
        updateServerStatus();
        if (!Session.isOfflineMode()) {
            startRealtime();
        }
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
     * tiap PIC sesuai role dan akses_kas user yang sedang login.
     */
    private void registerModules() {
        String role = Session.getRole();
        boolean aksesKas = Session.hasAksesKas();

        registerModule(AppMenu.DASHBOARD, dashboardPanel);
        if (AppMenu.USER.isAllowed(role, aksesKas)) {
            registerModule(AppMenu.USER, new UserManagementPanel());
        }
        if (AppMenu.MASTER.isAllowed(role, aksesKas)) {
            registerModule(AppMenu.MASTER, new MasterDataPanel());
        }
        if (AppMenu.KOMPETISI.isAllowed(role, aksesKas)) {
            registerModule(AppMenu.KOMPETISI, kompetisiPanel);
        }
        if (AppMenu.PENGATURAN.isAllowed(role, aksesKas)) {
            pengaturanPanel = new PengaturanPanel();
            pengaturanController = new PengaturanController(pengaturanPanel);
            registerModule(AppMenu.PENGATURAN, pengaturanPanel);
        }
        if (AppMenu.KAS.isAllowed(role, aksesKas)) {
            kasPanel = new KasPanel();
            registerModule(AppMenu.KAS, kasPanel);
        }
        if (AppMenu.REPORT.isAllowed(role, aksesKas)) {
            registerModule(AppMenu.REPORT, reportPanel);
        }
    }

    private void registerModule(AppMenu menu, JComponent panel) {
        contentPanel.add(panel, menu.name());
    }

    private void showMenu(AppMenu menu) {
        if (!menu.isAllowed(Session.getRole(), Session.hasAksesKas()) || !sidebar.isMenuVisible(menu)) {
            return;
        }
        sidebar.setActiveMenu(menu);
        lblTitle.setText(menu.getTitle());
        cardLayout.show(contentPanel, menu.name());
        if (menu == AppMenu.KOMPETISI) {
            kompetisiController.reload();
        }
    }

    private void updateServerStatus() {
        String baseUrl = ApiClient.getInstance().getBaseUrl();
        lblServerStatus.setText("● Memeriksa API: " + baseUrl + "...");
        lblServerStatus.setForeground(UiTheme.TEXT_MUTED);
        ApiWorker.run(() -> ApiClient.getInstance().get("/cabang-game"),
                ignored -> {
                    if (Session.isOfflineMode()) {
                        lblServerStatus.setText("● Online (" + baseUrl + ") — Sesi Demo");
                        lblServerStatus.setForeground(UiTheme.WARNING);
                    } else {
                        lblServerStatus.setText("● Online: " + baseUrl);
                        lblServerStatus.setForeground(UiTheme.SUCCESS);
                    }
                },
                error -> {
                    System.err.println("[MainFrame] Pengecekan koneksi API gagal (" + baseUrl + "/cabang-game): " + error.getMessage());
                    error.printStackTrace();
                    lblServerStatus.setText("● Offline (" + ErrorHandler.describe(error) + ")");
                    lblServerStatus.setForeground(UiTheme.DANGER);
                });
    }

    private void startRealtime() {
        realtimeClient = new RealtimeClient(this::handleRealtimeEvent);
        realtimeClient.start();
    }

    private void stopRealtime() {
        if (realtimeClient != null) {
            realtimeClient.stop();
            realtimeClient = null;
        }
    }

    private void handleRealtimeEvent(String event) {
        switch (event) {
            case "FASE_UPDATED", "PERTANDINGAN_UPDATED", "KLASEMEN_UPDATED" -> {
                kompetisiController.reload();
                dashboardPanel.reload();
                reportPanel.reload();
            }
            case "PENGATURAN_UPDATED" -> {
                    if (pengaturanController != null) {
                        pengaturanController.reload();
                    }
                }
            
        case "KAS_UPDATED", "VALIDASI_UPDATED" -> {
                if (kasPanel != null) {
                    kasPanel.reload();
                }
                dashboardPanel.reload();
                reportPanel.reload();
            }
            default -> {
                // Event tidak dikenal: abaikan
            }
        }
    }

    

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Keluar dari akun " + Session.getUsername() + "?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            stopRealtime();
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
