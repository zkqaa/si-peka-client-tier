package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.service.SampleData;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.ReadOnlyTableModel;
import com.sipeka.client.view.component.StatusCellRenderer;
import com.sipeka.client.view.component.UiFactory;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Dashboard ringkasan: banner, kartu KPI, dan jadwal pertandingan terbaru.
 */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] MATCH_COLUMNS = {"Kode Match", "Turnamen", "Babak", "Tim A", "Skor", "Tim B", "Status"};
    private static final int STATUS_COLUMN = 6;

    private final ReadOnlyTableModel matchTableModel = new ReadOnlyTableModel(MATCH_COLUMNS);
    private final JTable matchTable = new JTable(matchTableModel);

    public DashboardPanel() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, wrap 1, insets 24, gapy 20", "[grow,fill]", "[][][grow,fill]"));
        setOpaque(false);
        add(buildBanner());
        add(buildKpiRow());
        add(buildMatchCard());
    }

    private void setupEventHandlers() {
        matchTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && matchTable.getSelectedRow() >= 0) {
                    showMatchDetail(matchTable.convertRowIndexToModel(matchTable.getSelectedRow()));
                }
            }
        });
    }

    private void loadInitialData() {
        SampleData.recentMatches().forEach(matchTableModel::addRow);
    }

    private JPanel buildBanner() {
        JPanel banner = new JPanel(new MigLayout("wrap 1, insets 20 24 20 24, gapy 4", "[grow,fill]"));
        banner.setBackground(UiTheme.ACCENT);
        banner.putClientProperty(FlatClientProperties.STYLE, "arc: 16");
        String nama = Session.getNama() != null ? Session.getNama() : "Panitia";
        banner.add(UiFactory.createLabel("Selamat Datang, " + nama, "h2", Color.WHITE));
        banner.add(UiFactory.createLabel("Polindra Esports League S1 (MLBB) & Polindra Valorant Cup 2026"
                + " — Format Liga & Playoffs", "medium", new Color(0xDBEAFE)));
        return banner;
    }

    private JPanel buildKpiRow() {
        JPanel kpis = new JPanel(new MigLayout("insets 0, gapx 16", "[grow,fill,sg kpi][grow,fill,sg kpi][grow,fill,sg kpi][grow,fill,sg kpi]"));
        kpis.setOpaque(false);
        kpis.add(createKpiCard("Cabang Game", "3 Aktif", "MLBB, Valorant, eFootball", UiTheme.ACCENT));
        kpis.add(createKpiCard("Tim Terdaftar", "5 Tim", "3 Lunas • 2 Belum Lunas", new Color(0x0284C7)));
        kpis.add(createKpiCard("Pertandingan", "12 Match", "Regular Season (BO3)", new Color(0x7C3AED)));
        kpis.add(Session.hasAksesKas()
                ? createKpiCard("Saldo Kas Internal", "Rp 4.250.000", "Khusus Panitia", UiTheme.SUCCESS)
                : createKpiCard("Fase Aktif", "Liga S1", "Top 4 Lolos Playoffs", UiTheme.SUCCESS));
        return kpis;
    }

    private JPanel createKpiCard(String title, String value, String subtitle, Color accent) {
        JPanel card = UiFactory.createCard(new MigLayout("wrap 1, insets 16 18 16 18, gapy 4", "[grow,fill]"));
        card.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, accent));
        card.add(UiFactory.createLabel(title, "medium", UiTheme.TEXT_MUTED));
        card.add(UiFactory.createLabel(value, "h2", UiTheme.TEXT_DARK));
        card.add(UiFactory.createLabel(subtitle, "small", accent));
        return card;
    }

    private JPanel buildMatchCard() {
        JPanel card = UiFactory.createCard(new MigLayout("fill, wrap 1, insets 18 20 18 20, gapy 12", "[grow,fill]", "[][grow,fill]"));
        matchTable.setAutoCreateRowSorter(true);
        matchTable.setFillsViewportHeight(true);
        matchTable.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusCellRenderer());
        card.add(UiFactory.createTitle("Jadwal & Hasil Pertandingan Terbaru"));
        card.add(new JScrollPane(matchTable));
        return card;
    }

    private void showMatchDetail(int modelRow) {
        String detail = matchTableModel.getValueAt(modelRow, 3) + "  " + matchTableModel.getValueAt(modelRow, 4)
                + "  " + matchTableModel.getValueAt(modelRow, 5) + "\n" + matchTableModel.getValueAt(modelRow, 2)
                + " • " + matchTableModel.getValueAt(modelRow, STATUS_COLUMN);
        JOptionPane.showMessageDialog(this, detail, "Detail " + matchTableModel.getValueAt(modelRow, 0),
                JOptionPane.INFORMATION_MESSAGE);
    }
}
