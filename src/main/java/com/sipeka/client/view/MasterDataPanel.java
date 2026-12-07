package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.view.master.CabangGameTab;
import com.sipeka.client.view.master.PemainTab;
import com.sipeka.client.view.master.TimTab;
import net.miginfocom.swing.MigLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Modul 2 — Master Data (PIC: Nana Irawan): Cabang Game, Data Tim, Data Pemain (Roster).
 * Hanya merangkai tab; logika CRUD berada di masing-masing kelas tab (SRP).
 */
public class MasterDataPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTabbedPane tabs = new JTabbedPane();
    private final CabangGameTab cabangGameTab = new CabangGameTab();
    private final TimTab timTab = new TimTab();
    private final PemainTab pemainTab = new PemainTab();

    public MasterDataPanel() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 16", "[grow,fill]", "[grow,fill]"));
        setOpaque(false);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, FlatClientProperties.TABBED_PANE_TAB_TYPE_CARD);
        tabs.addTab("Cabang Game", cabangGameTab);
        tabs.addTab("Data Tim", timTab);
        tabs.addTab("Data Pemain (Roster)", pemainTab);
        add(tabs);
    }

    private void setupEventHandlers() {
        tabs.addChangeListener(e -> onTabChanged());
    }

    private void loadInitialData() {
        tabs.setSelectedComponent(cabangGameTab);
    }

    /** Data referensi (cabang/tim) disegarkan saat tab dibuka agar combo selalu terbaru. */
    private void onTabChanged() {
        if (tabs.getSelectedComponent() == timTab) {
            timTab.refreshCabang();
        } else if (tabs.getSelectedComponent() == pemainTab) {
            pemainTab.refreshTim();
        }
    }
}
