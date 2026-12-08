package com.sipeka.client.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sipeka.client.api.ApiClient;
import com.sipeka.client.api.ApiException;
import com.sipeka.client.api.JsonHelper;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.ReadOnlyTableModel;
import com.sipeka.client.view.component.UiFactory;
import com.sipeka.client.worker.ApiWorker;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modul 4 — Pengaturan (PIC: Alexander Raynanda Wibowo):
 * Pengaturan Turnamen & WebSocket (/api/pengaturan).
 */
public class PengaturanPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
            "ID", "Game", "Nama Turnamen", "Win", "Seri", "Kalah",
            "BO Liga", "BO Playoff", "Top Playoff", "WS Host", "WS Port"
    };

    private final JLabel lblStatus = UiFactory.createMuted("Memuat pengaturan turnamen...");
    private final JButton btnRefresh = UiFactory.createPrimaryButton("Muat Ulang");
    private final JButton btnSimpan = UiFactory.createPrimaryButton("Simpan Perubahan");
    private final JButton btnReset = UiFactory.createSecondaryButton("Reset Form");

    private final ReadOnlyTableModel tableModel = new ReadOnlyTableModel(COLUMNS);
    private final JTable table = new JTable(tableModel);

    private final JTextField txtNamaTurnamen = UiFactory.createTextField("Nama turnamen...");
    private final JTextField txtGame = UiFactory.createTextField("Game");
    private final JSpinner spPoinMenang = new JSpinner(new SpinnerNumberModel(1, 0, 10, 1));
    private final JSpinner spPoinSeri = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
    private final JSpinner spPoinKalah = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
    private final JSpinner spBoLiga = new JSpinner(new SpinnerNumberModel(3, 1, 9, 2));
    private final JSpinner spBoPlayoff = new JSpinner(new SpinnerNumberModel(5, 1, 9, 2));
    private final JSpinner spTopPlayoff = new JSpinner(new SpinnerNumberModel(4, 2, 16, 1));
    private final JTextField txtWsHost = UiFactory.createTextField("127.0.0.1");
    private final JSpinner spWsPort = new JSpinner(new SpinnerNumberModel(3000, 1024, 65535, 1));

    private final transient List<PengaturanEntry> entries = new ArrayList<>();
    private int selectedRowIndex = -1;
    private boolean sampleMode;

    public PengaturanPanel() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 16, gapy 12", "[grow,fill]", "[][grow,fill][]"));
        setOpaque(false);
        add(buildHeaderCard(), "growx, wrap");
        add(buildTableCard(), "grow, wrap");
        add(buildFormCard(), "growx");
    }

    private void setupEventHandlers() {
        btnRefresh.addActionListener(e -> loadInitialData());
        btnSimpan.addActionListener(e -> savePengaturanAsync());
        btnReset.addActionListener(e -> populateFormFromSelectedRow());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });
    }

    public void reload() {
        loadInitialData();
    }

    private void loadInitialData() {
        btnRefresh.setEnabled(false);
        lblStatus.setText("Memuat pengaturan turnamen secara asynchronous (SwingWorker)...");
        lblStatus.setForeground(UiTheme.TEXT_MUTED);

        ApiWorker.run(this::fetchFromApi,
                rows -> {
                    sampleMode = false;
                    applyRows(rows);
                    lblStatus.setText("● Terhubung ke server (" + ApiClient.getInstance().getBaseUrl() + "/pengaturan)");
                    lblStatus.setForeground(UiTheme.SUCCESS);
                    btnRefresh.setEnabled(true);
                },
                error -> {
                    btnRefresh.setEnabled(true);
                    System.err.println("[PengaturanPanel] Gagal memuat pengaturan dari API: " + error.getMessage());
                    error.printStackTrace();
                    if (ErrorHandler.canUseSampleData(error)) {
                        sampleMode = true;
                        applyRows(sampleEntries());
                        lblStatus.setText("● Server API belum aktif — menampilkan data sampel (mode offline)");
                        lblStatus.setForeground(UiTheme.WARNING);
                    } else {
                        lblStatus.setText(ErrorHandler.describe(error));
                        lblStatus.setForeground(UiTheme.DANGER);
                    }
                });
    }

    private JPanel buildHeaderCard() {
        JPanel header = UiFactory.createCard(new MigLayout("fillx, insets 14 18 14 18", "[grow][]", "[]"));
        JPanel titleBox = new JPanel(new MigLayout("wrap 1, insets 0, gapy 2"));
        titleBox.setOpaque(false);
        titleBox.add(UiFactory.createTitle("Pengaturan Turnamen & Server WebSocket"));
        titleBox.add(lblStatus);

        header.add(titleBox, "growx");
        header.add(btnRefresh, "aligny center");
        return header;
    }

    private JPanel buildTableCard() {
        JPanel card = UiFactory.createCard(new MigLayout("fill, insets 16 18 16 18, gapy 10", "[grow,fill]", "[][grow,fill]"));
        card.add(UiFactory.createLabel("Konfigurasi Turnamen Aktif (Klik baris untuk menyunting)", "h4", UiTheme.TEXT_DARK), "wrap");

        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(1).setMaxWidth(75);

        card.add(new JScrollPane(table));
        return card;
    }

    private JPanel buildFormCard() {
        JPanel card = UiFactory.createCard(new MigLayout("fillx, insets 16 18 16 18, gapy 10", "[grow,fill]", "[][][]"));
        card.add(UiFactory.createLabel("Detail Pengaturan Turnamen", "h4", UiTheme.TEXT_DARK), "wrap");

        txtGame.setEditable(false);

        JPanel grid = new JPanel(new MigLayout(
                "fillx, insets 0, gapx 14, gapy 8",
                "[][grow][][100!][][100!][][100!]",
                "[]"
        ));
        grid.setOpaque(false);

        grid.add(new JLabel("Nama Turnamen"));
        grid.add(txtNamaTurnamen, "growx");
        grid.add(new JLabel("Game"));
        grid.add(txtGame, "growx");
        grid.add(new JLabel("Poin Menang"));
        grid.add(spPoinMenang, "growx");
        grid.add(new JLabel("Poin Seri"));
        grid.add(spPoinSeri, "growx, wrap");

        grid.add(new JLabel("WS Host"));
        grid.add(txtWsHost, "growx");
        grid.add(new JLabel("WS Port"));
        grid.add(spWsPort, "growx");
        grid.add(new JLabel("BO Liga"));
        grid.add(spBoLiga, "growx");
        grid.add(new JLabel("BO Playoff"));
        grid.add(spBoPlayoff, "growx, wrap");

        grid.add(new JLabel("Top Lolos Playoff"));
        grid.add(spTopPlayoff, "width 120!");
        grid.add(new JLabel("Poin Kalah"));
        grid.add(spPoinKalah, "growx");

        card.add(grid, "growx, wrap");

        JPanel actions = new JPanel(new MigLayout("insets 4 0 0 0, gapx 8", "[grow][][]", "[]"));
        actions.setOpaque(false);
        actions.add(new JLabel(), "growx");
        actions.add(btnReset);
        actions.add(btnSimpan);
        card.add(actions, "growx");
        return card;
    }

    private void savePengaturanAsync() {
        if (selectedRowIndex < 0 || selectedRowIndex >= entries.size()) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris pengaturan turnamen terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = txtNamaTurnamen.getText().trim();
        String host = txtWsHost.getText().trim();
        if (nama.isEmpty() || host.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama turnamen dan WS Host wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int row = selectedRowIndex;
        PengaturanEntry entry = entries.get(row);
        int win = (Integer) spPoinMenang.getValue();
        int seri = (Integer) spPoinSeri.getValue();
        int kalah = (Integer) spPoinKalah.getValue();
        int boLiga = (Integer) spBoLiga.getValue();
        int boPlayoff = (Integer) spBoPlayoff.getValue();
        int topPlayoff = (Integer) spTopPlayoff.getValue();
        int wsPort = (Integer) spWsPort.getValue();

        JsonObject payload = new JsonObject();
        payload.addProperty("id_game", entry.idGame);
        payload.addProperty("nama_turnamen", nama);
        payload.addProperty("poin_menang", win);
        payload.addProperty("poin_seri", seri);
        payload.addProperty("poin_kalah", kalah);
        payload.addProperty("bo_liga", boLiga);
        payload.addProperty("bo_playoff", boPlayoff);
        payload.addProperty("top_lolos_playoff", topPlayoff);
        payload.addProperty("ws_host", host);
        payload.addProperty("ws_port", wsPort);

        btnSimpan.setEnabled(false);
        ApiWorker.run(() -> {
                    ApiClient.getInstance().put("/pengaturan/" + entry.id, payload);
                    return null;
                },
                ignored -> {
                    btnSimpan.setEnabled(true);
                    updateRowLocally(row, entry, nama, win, seri, kalah, boLiga, boPlayoff, topPlayoff, host, wsPort);
                    lblStatus.setText("● Pengaturan '" + nama + "' disimpan ke server.");
                    lblStatus.setForeground(UiTheme.SUCCESS);
                },
                error -> {
                    btnSimpan.setEnabled(true);
                    System.err.println("[PengaturanPanel] Gagal menyimpan pengaturan #" + entry.id + ": " + error.getMessage());
                    error.printStackTrace();
                    boolean offlineOk = sampleMode ? ErrorHandler.canUseSampleData(error) : ErrorHandler.isServiceUnavailable(error);
                    if (offlineOk) {
                        sampleMode = true;
                        updateRowLocally(row, entry, nama, win, seri, kalah, boLiga, boPlayoff, topPlayoff, host, wsPort);
                        lblStatus.setText("● Pengaturan '" + nama + "' diperbarui lokal (mode offline).");
                        lblStatus.setForeground(UiTheme.WARNING);
                    } else {
                        JOptionPane.showMessageDialog(this, ErrorHandler.describe(error), "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
                    }
                });
    }

    private void updateRowLocally(int row, PengaturanEntry entry, String nama, int win, int seri, int kalah,
                                  int boLiga, int boPlayoff, int topPlayoff, String host, int wsPort) {
        entry.namaTurnamen = nama;
        entry.poinMenang = win;
        entry.poinSeri = seri;
        entry.poinKalah = kalah;
        entry.boLiga = boLiga;
        entry.boPlayoff = boPlayoff;
        entry.topLolosPlayoff = topPlayoff;
        entry.wsHost = host;
        entry.wsPort = wsPort;

        tableModel.setValueAt(nama, row, 2);
        tableModel.setValueAt(win, row, 3);
        tableModel.setValueAt(seri, row, 4);
        tableModel.setValueAt(kalah, row, 5);
        tableModel.setValueAt(boLiga, row, 6);
        tableModel.setValueAt(boPlayoff, row, 7);
        tableModel.setValueAt(topPlayoff, row, 8);
        tableModel.setValueAt(host, row, 9);
        tableModel.setValueAt(wsPort, row, 10);
    }

    private List<PengaturanEntry> fetchFromApi() throws IOException, ApiException {
        JsonArray arr = JsonHelper.asArray(ApiClient.getInstance().get("/pengaturan"));
        List<PengaturanEntry> list = new ArrayList<>();
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            list.add(new PengaturanEntry(
                    JsonHelper.intVal(o, "id"),
                    JsonHelper.intVal(o, "id_game"),
                    JsonHelper.str(o, "singkatan_game"),
                    JsonHelper.str(o, "nama_turnamen"),
                    JsonHelper.intVal(o, "poin_menang"),
                    JsonHelper.intVal(o, "poin_seri"),
                    JsonHelper.intVal(o, "poin_kalah"),
                    JsonHelper.intVal(o, "bo_liga", 3),
                    JsonHelper.intVal(o, "bo_playoff", 5),
                    JsonHelper.intVal(o, "top_lolos_playoff", 4),
                    JsonHelper.str(o, "ws_host", "127.0.0.1"),
                    JsonHelper.intVal(o, "ws_port", 3000)
            ));
        }
        return list;
    }

    private void applyRows(List<PengaturanEntry> list) {
        entries.clear();
        entries.addAll(list);
        tableModel.setRowCount(0);
        for (PengaturanEntry e : entries) {
            tableModel.addRow(e.toRow());
        }
        if (tableModel.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
            populateFormFromSelectedRow();
        }
    }

    private void populateFormFromSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            selectedRowIndex = -1;
            return;
        }
        selectedRowIndex = table.convertRowIndexToModel(viewRow);
        PengaturanEntry entry = entries.get(selectedRowIndex);
        txtGame.setText(entry.singkatanGame);
        txtNamaTurnamen.setText(entry.namaTurnamen);
        spPoinMenang.setValue(entry.poinMenang);
        spPoinSeri.setValue(entry.poinSeri);
        spPoinKalah.setValue(entry.poinKalah);
        spBoLiga.setValue(entry.boLiga);
        spBoPlayoff.setValue(entry.boPlayoff);
        spTopPlayoff.setValue(entry.topLolosPlayoff);
        txtWsHost.setText(entry.wsHost);
        spWsPort.setValue(entry.wsPort);
    }

    private static List<PengaturanEntry> sampleEntries() {
        return List.of(
                new PengaturanEntry(1, 1, "MLBB", "Polindra Esports League S1 (MLBB)", 1, 0, 0, 3, 5, 4, "127.0.0.1", 3000),
                new PengaturanEntry(2, 2, "VAL", "Polindra Valorant Cup 2026", 3, 1, 0, 1, 3, 4, "127.0.0.1", 3000)
        );
    }

    private static class PengaturanEntry {
        final int id;
        final int idGame;
        final String singkatanGame;
        String namaTurnamen;
        int poinMenang;
        int poinSeri;
        int poinKalah;
        int boLiga;
        int boPlayoff;
        int topLolosPlayoff;
        String wsHost;
        int wsPort;

        PengaturanEntry(int id, int idGame, String singkatanGame, String namaTurnamen,
                        int poinMenang, int poinSeri, int poinKalah, int boLiga, int boPlayoff,
                        int topLolosPlayoff, String wsHost, int wsPort) {
            this.id = id;
            this.idGame = idGame;
            this.singkatanGame = singkatanGame;
            this.namaTurnamen = namaTurnamen;
            this.poinMenang = poinMenang;
            this.poinSeri = poinSeri;
            this.poinKalah = poinKalah;
            this.boLiga = boLiga;
            this.boPlayoff = boPlayoff;
            this.topLolosPlayoff = topLolosPlayoff;
            this.wsHost = wsHost;
            this.wsPort = wsPort;
        }

        Object[] toRow() {
            return new Object[]{
                    id, singkatanGame, namaTurnamen, poinMenang, poinSeri, poinKalah,
                    boLiga, boPlayoff, topLolosPlayoff, wsHost, wsPort
            };
        }
    }
}
