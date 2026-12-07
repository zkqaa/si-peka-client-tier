package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.view.user.RoleTab;
import com.sipeka.client.view.user.UserTab;
import net.miginfocom.swing.MigLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Modul 1 — Manajemen User (PIC: Nana Irawan).
 * Hanya merangkai tab; logika CRUD berada di masing-masing kelas tab (SRP).
 */
public class UserManagementPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTabbedPane tabs = new JTabbedPane();
    private final RoleTab roleTab = new RoleTab();
    private final UserTab userTab = new UserTab();

    public UserManagementPanel() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 16", "[grow,fill]", "[grow,fill]"));
        setOpaque(false);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, FlatClientProperties.TABBED_PANE_TAB_TYPE_CARD);
        tabs.addTab("Role & Hak Akses", roleTab);
        tabs.addTab("Data User", userTab);
        add(tabs);
    }

    private void setupEventHandlers() {
        tabs.addChangeListener(e -> onTabChanged());
    }

    private void loadInitialData() {
        tabs.setSelectedComponent(roleTab);
    }

    /** Role baru/berubah langsung tersedia di combo Data User. */
    private void onTabChanged() {
        if (tabs.getSelectedComponent() == userTab) {
            userTab.refreshRoles();
        }
    }
}
