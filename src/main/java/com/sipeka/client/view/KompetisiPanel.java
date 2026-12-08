package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sipeka.client.api.ApiClient;
import com.sipeka.client.api.ApiException;
import com.sipeka.client.api.JsonHelper;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.ReadOnlyTableModel;
import com.sipeka.client.view.component.StatusCellRenderer;
import com.sipeka.client.view.component.UiFactory;
import com.sipeka.client.worker.ApiWorker;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modul 3 — Kompetisi (PIC: Alexander Raynanda Wibowo):
 * 3 tab: Fase Kompetisi, Pertandingan & Skor, Klasemen & Bracket.
 */
public class KompetisiPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] FASE_COLS = {"ID", "Turnamen", "Nama Fase", "Tipe Fase", "Urutan", "Status"};
    private static final String[] MATCH_COLS = {"ID", "Kode Match", "Fase", "Babak", "Tanggal", "Waktu", "Tim A", "Skor", "Tim B", "BO", "Status", "Pemenang"};
    private static final String[] KLASEMEN_COLS = {"Rank", "Tim", "Main", "Menang", "Kalah", "GW", "GL", "Net GW", "Poin", "Keterangan"};

    private final JLabel lblStatus = UiFactory.createMuted("Memuat data kompetisi...");
    private final JButton btnRefresh = UiFactory.createPrimaryButton("Muat Ulang Data");
    private final JComboBox<String> cbFilterStatus = new JComboBox<>(new String[]{"SEMUA", "TERJADWAL", "LIVE", "SELESAI"});

    private final ReadOnlyTableModel faseModel = new ReadOnlyTableModel(FASE_COLS);
    private final ReadOnlyTableModel matchModel = new ReadOnlyTableModel(MATCH_COLS);
    private final ReadOnlyTableModel klasemenModel = new ReadOnlyTableModel(KLASEMEN_COLS);

    private final JTable tblFase = configureTable(new JTable(faseModel));
    private final JTable tblMatch = configureTable(new JTable(matchModel));
    private final JTable tblKlasemen = configureTable(new JTable(klasemenModel));

    private final transient List<MatchEntry> allMatchesCache = new ArrayList<>();
    private final JPanel bracketGrid = new JPanel(new MigLayout("fill, insets 0, gapx 12", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[grow,fill]"));
    private boolean sampleMode;

    public KompetisiPanel() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 16, gapy 12", "[grow,fill]", "[][grow,fill]"));
        setOpaque(false);
        add(buildHeaderCard(), "growx, wrap");
        add(buildTabs(), "grow");
    }

    private void setupEventHandlers() {
        btnRefresh.addActionListener(e -> loadInitialData());
        cbFilterStatus.addActionListener(e -> applyMatchFilter());
    }

    public void reload() {
        loadInitialData();
    }

    private void loadInitialData() {
        btnRefresh.setEnabled(false);
        lblStatus.setText("Memuat data kompetisi secara asynchronous (SwingWorker)...");
        lblStatus.setForeground(UiTheme.TEXT_MUTED);

        ApiWorker.run(this::fetchAllFromApi,
                snapshot -> {
                    sampleMode = false;
                    applySnapshot(snapshot);
                    lblStatus.setText("● Terhubung ke server (" + ApiClient.getInstance().getBaseUrl() + ")");
                    lblStatus.setForeground(UiTheme.SUCCESS);
                    btnRefresh.setEnabled(true);
                },
                error -> {
                    btnRefresh.setEnabled(true);
                    System.err.println("[KompetisiPanel] Gagal memuat data kompetisi dari API: " + error.getMessage());
                    error.printStackTrace();
                    if (ErrorHandler.canUseSampleData(error)) {
                        sampleMode = true;
                        applySnapshot(sampleSnapshot());
                        lblStatus.setText("● Server API belum aktif — menampilkan data sampel (mode offline)");
                        lblStatus.setForeground(UiTheme.WARNING);
                    } else {
                        String msg = ErrorHandler.describe(error);
                        lblStatus.setText(msg);
                        lblStatus.setForeground(UiTheme.DANGER);
                    }
                });
    }

    private JPanel buildHeaderCard() {
        JPanel header = UiFactory.createCard(new MigLayout("fillx, insets 14 18 14 18", "[grow][]", "[]"));
        JPanel titleBox = new JPanel(new MigLayout("wrap 1, insets 0, gapy 2"));
        titleBox.setOpaque(false);
        titleBox.add(UiFactory.createTitle("Manajemen Kompetisi Esports (Liga & Playoffs)"));
        titleBox.add(lblStatus);

        header.add(titleBox, "growx");
        header.add(btnRefresh, "aligny center");
        return header;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, FlatClientProperties.TABBED_PANE_TAB_TYPE_CARD);
        tabs.addTab("Fase Kompetisi", buildFaseTab());
        tabs.addTab("Pertandingan & Skor", buildPertandinganTab());
        tabs.addTab("Klasemen & Bracket", buildKlasemenBracketTab());
        return tabs;
    }

    private JPanel buildFaseTab() {
        JPanel card = UiFactory.createCard(new MigLayout("fill, insets 16 18 16 18, gapy 12", "[grow,fill]", "[][grow,fill]"));
        card.add(UiFactory.createLabel("Daftar Fase Kompetisi (Regular Season Liga & Babak Playoffs)", "h4", UiTheme.TEXT_DARK), "wrap");

        tblFase.getColumnModel().getColumn(0).setMaxWidth(55);
        tblFase.getColumnModel().getColumn(4).setMaxWidth(75);
        tblFase.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        card.add(new JScrollPane(tblFase));
        return card;
    }

    private JPanel buildPertandinganTab() {
        JPanel card = UiFactory.createCard(new MigLayout("fill, insets 16 18 16 18, gapy 12", "[grow,fill]", "[][grow,fill]"));

        JPanel toolbar = new JPanel(new MigLayout("fillx, insets 0", "[grow][][][]", "[]"));
        toolbar.setOpaque(false);

        JButton btnUpdateSkor = UiFactory.createSecondaryButton("Update Skor Terpilih");
        btnUpdateSkor.addActionListener(e -> openUpdateScoreDialog());
        boolean isPeserta = Session.getRole() != null && Session.getRole().toLowerCase().contains("peserta");
        btnUpdateSkor.setVisible(!isPeserta);

        toolbar.add(UiFactory.createLabel("Jadwal & Skor Pertandingan", "h4", UiTheme.TEXT_DARK), "growx");
        toolbar.add(UiFactory.createMuted("Filter Status:"));
        toolbar.add(cbFilterStatus);
        if (!isPeserta) {
            toolbar.add(btnUpdateSkor);
        }

        tblMatch.getColumnModel().getColumn(0).setMaxWidth(48);
        tblMatch.getColumnModel().getColumn(7).setMaxWidth(70);
        tblMatch.getColumnModel().getColumn(9).setMaxWidth(48);
        tblMatch.getColumnModel().getColumn(10).setCellRenderer(new StatusCellRenderer());

        card.add(toolbar, "growx, wrap");
        card.add(new JScrollPane(tblMatch));
        return card;
    }

    private JPanel buildKlasemenBracketTab() {
        JPanel wrapper = new JPanel(new MigLayout("fill, insets 12 0 0 0, gapy 14", "[grow,fill]", "[grow,fill][175!]"));
        wrapper.setOpaque(false);

        JPanel klasemenCard = UiFactory.createCard(new MigLayout("fill, insets 16 18 16 18, gapy 12", "[grow,fill]", "[][grow,fill]"));
        klasemenCard.add(UiFactory.createLabel("Klasemen Regular Season (Top 4 Lolos Playoffs)", "h4", UiTheme.TEXT_DARK), "wrap");
        tblKlasemen.getColumnModel().getColumn(0).setMaxWidth(55);
        tblKlasemen.getColumnModel().getColumn(8).setMaxWidth(60);
        klasemenCard.add(new JScrollPane(tblKlasemen));

        JPanel bracketCard = UiFactory.createCard(new MigLayout("fill, insets 14 18 14 18, gapy 10", "[grow,fill]", "[][grow,fill]"));
        bracketCard.add(UiFactory.createLabel("Ringkasan Bracket Playoffs — Polindra Esports League S1 (BO5)", "h4", UiTheme.TEXT_DARK), "wrap");

        JPanel bracketGridWrap = bracketGrid;
        bracketGridWrap.setOpaque(false);
        refreshBracketCards();
        bracketCard.add(bracketGridWrap);

        wrapper.add(klasemenCard, "wrap");
        wrapper.add(bracketCard);
        return wrapper;
    }

    private void refreshBracketCards() {
        bracketGrid.removeAll();
        List<MatchEntry> knockoutMatches = allMatchesCache.stream()
                .filter(m -> m.kodeMatch.startsWith("PO-"))
                .limit(4)
                .toList();
        if (knockoutMatches.isEmpty()) {
            if (sampleMode) {
                bracketGrid.add(createBracketNode("Upper Bracket SF 1", "Polindra Phoenix", 3, "Bima Sakti Squad", 1, "SELESAI"));
                bracketGrid.add(createBracketNode("Upper Bracket SF 2", "Cyber Pantura", 2, "Indramayu Garuda", 3, "SELESAI"));
                bracketGrid.add(createBracketNode("Lower Bracket R1", "Bima Sakti Squad", 1, "Cyber Pantura", 2, "LIVE"));
                bracketGrid.add(createBracketNode("Upper Bracket Final", "Polindra Phoenix", 0, "Indramayu Garuda", 0, "TERJADWAL"));
            } else {
                bracketGrid.add(UiFactory.createMuted("Belum ada pertandingan playoff dari server."), "span");
            }
        } else {
            for (MatchEntry m : knockoutMatches) {
                bracketGrid.add(createBracketNode(m.babak, m.namaTimA, m.skorA, m.namaTimB, m.skorB, m.statusMatch));
            }
        }
        bracketGrid.revalidate();
        bracketGrid.repaint();
    }

    private JPanel createBracketNode(String title, String timA, int skorA, String timB, int skorB, String status) {
        JPanel node = new JPanel(new MigLayout("wrap 1, fillx, insets 10 12 10 12, gapy 4", "[grow]"));
        node.setBackground(UiTheme.BG_LIGHT);
        node.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        node.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));

        Color headColor = "LIVE".equals(status) ? UiTheme.DANGER
                : ("SELESAI".equals(status) ? UiTheme.SUCCESS : UiTheme.ACCENT);
        JLabel lblHead = UiFactory.createLabel(title + " [" + status + "]", "small", headColor);
        lblHead.putClientProperty(FlatClientProperties.STYLE, "font: bold");

        JLabel lblA = UiFactory.createLabel(timA + "  —  " + skorA, "medium", UiTheme.TEXT_DARK);
        if (skorA > skorB) {
            lblA.putClientProperty(FlatClientProperties.STYLE, "font: bold");
        }
        JLabel lblB = UiFactory.createLabel(timB + "  —  " + skorB, "medium", UiTheme.TEXT_DARK);
        if (skorB > skorA) {
            lblB.putClientProperty(FlatClientProperties.STYLE, "font: bold");
        }

        node.add(lblHead);
        node.add(lblA);
        node.add(lblB);
        return node;
    }

    private void applyMatchFilter() {
        String selected = (String) cbFilterStatus.getSelectedItem();
        matchModel.setRowCount(0);
        for (MatchEntry entry : allMatchesCache) {
            if ("SEMUA".equals(selected) || entry.statusMatch.equalsIgnoreCase(selected)) {
                matchModel.addRow(entry.toRow());
            }
        }
    }

    private void openUpdateScoreDialog() {
        int viewRow = tblMatch.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu pertandingan pada tabel terlebih dahulu.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tblMatch.convertRowIndexToModel(viewRow);
        int id = (Integer) matchModel.getValueAt(modelRow, 0);
        MatchEntry entry = allMatchesCache.stream().filter(m -> m.id == id).findFirst().orElse(null);
        if (entry == null) {
            return;
        }

        JSpinner spA = new JSpinner(new SpinnerNumberModel(entry.skorA, 0, 10, 1));
        JSpinner spB = new JSpinner(new SpinnerNumberModel(entry.skorB, 0, 10, 1));
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"TERJADWAL", "LIVE", "SELESAI"});
        cbStatus.setSelectedItem(entry.statusMatch);

        JPanel form = new JPanel(new MigLayout("wrap 2, insets 8", "[][120!]", "[]6[]6[]"));
        form.add(new JLabel("Skor " + entry.namaTimA + ":"));
        form.add(spA, "growx");
        form.add(new JLabel("Skor " + entry.namaTimB + ":"));
        form.add(spB, "growx");
        form.add(new JLabel("Status Match:"));
        form.add(cbStatus, "growx");

        int res = JOptionPane.showConfirmDialog(this, form, "Update Skor — " + entry.kodeMatch,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        int newA = (Integer) spA.getValue();
        int newB = (Integer) spB.getValue();
        String newStatus = (String) cbStatus.getSelectedItem();

        JsonObject payload = new JsonObject();
        payload.addProperty("id_fase", entry.idFase);
        payload.addProperty("kode_match", entry.kodeMatch);
        payload.addProperty("babak", entry.babak);
        payload.addProperty("tanggal", entry.tanggal);
        payload.addProperty("waktu", entry.waktu);
        payload.addProperty("id_tim_a", entry.idTimA);
        payload.addProperty("id_tim_b", entry.idTimB);
        payload.addProperty("skor_a", newA);
        payload.addProperty("skor_b", newB);
        payload.addProperty("best_of", entry.bestOf);
        payload.addProperty("status_match", newStatus);

        ApiWorker.run(() -> {
                    ApiClient.getInstance().put("/pertandingan/" + entry.id, payload);
                    return null;
                },
                ignored -> {
                    updateEntryLocally(entry, newA, newB, newStatus);
                    lblStatus.setText("● Skor " + entry.kodeMatch + " disimpan ke server (" + newA + " - " + newB + ")");
                    lblStatus.setForeground(UiTheme.SUCCESS);
                },
                error -> {
                    System.err.println("[KompetisiPanel] Gagal update skor pertandingan #" + entry.id + ": " + error.getMessage());
                    error.printStackTrace();
                    boolean offlineOk = sampleMode ? ErrorHandler.canUseSampleData(error) : ErrorHandler.isServiceUnavailable(error);
                    if (offlineOk) {
                        sampleMode = true;
                        updateEntryLocally(entry, newA, newB, newStatus);
                        lblStatus.setText("● Skor " + entry.kodeMatch + " diperbarui lokal (" + newA + " - " + newB + " — mode offline)");
                        lblStatus.setForeground(UiTheme.WARNING);
                    } else {
                        JOptionPane.showMessageDialog(this, ErrorHandler.describe(error), "Gagal Update Skor", JOptionPane.ERROR_MESSAGE);
                    }
                });
    }

    private void updateEntryLocally(MatchEntry entry, int newA, int newB, String newStatus) {
        entry.skorA = newA;
        entry.skorB = newB;
        entry.statusMatch = newStatus;
        if ("SELESAI".equals(newStatus)) {
            entry.namaPemenang = newA > newB ? entry.namaTimA : (newB > newA ? entry.namaTimB : "-");
        } else {
            entry.namaPemenang = "-";
        }
        applyMatchFilter();
    }

    private KompetisiSnapshot fetchAllFromApi() throws IOException, ApiException {
        JsonArray faseArr = JsonHelper.asArray(ApiClient.getInstance().get("/fase"));
        JsonArray matchArr = JsonHelper.asArray(ApiClient.getInstance().get("/pertandingan"));
        JsonArray klasemenArr = JsonHelper.asArray(ApiClient.getInstance().get("/klasemen"));

        List<Object[]> faseRows = new ArrayList<>();
        for (JsonElement el : faseArr) {
            JsonObject o = el.getAsJsonObject();
            faseRows.add(new Object[]{
                    JsonHelper.intVal(o, "id"),
                    JsonHelper.str(o, "nama_turnamen"),
                    JsonHelper.str(o, "nama_fase"),
                    JsonHelper.str(o, "tipe_fase"),
                    JsonHelper.intVal(o, "urutan"),
                    JsonHelper.str(o, "status")
            });
        }

        List<MatchEntry> matchRows = new ArrayList<>();
        for (JsonElement el : matchArr) {
            JsonObject o = el.getAsJsonObject();
            matchRows.add(new MatchEntry(
                    JsonHelper.intVal(o, "id"),
                    JsonHelper.intVal(o, "id_fase"),
                    JsonHelper.str(o, "kode_match"),
                    JsonHelper.str(o, "nama_fase"),
                    JsonHelper.str(o, "babak"),
                    JsonHelper.str(o, "tanggal"),
                    JsonHelper.str(o, "waktu"),
                    JsonHelper.intVal(o, "id_tim_a"),
                    JsonHelper.str(o, "nama_tim_a"),
                    JsonHelper.intVal(o, "id_tim_b"),
                    JsonHelper.str(o, "nama_tim_b"),
                    JsonHelper.intVal(o, "skor_a"),
                    JsonHelper.intVal(o, "skor_b"),
                    JsonHelper.intVal(o, "best_of", 3),
                    JsonHelper.str(o, "status_match"),
                    JsonHelper.str(o, "nama_pemenang")
            ));
        }

        List<Object[]> klasemenRows = new ArrayList<>();
        int rank = 1;
        for (JsonElement el : klasemenArr) {
            JsonObject o = el.getAsJsonObject();
            int top = JsonHelper.intVal(o, "top_lolos_playoff", 4);
            int net = JsonHelper.intVal(o, "net_game_win");
            klasemenRows.add(new Object[]{
                    rank,
                    JsonHelper.str(o, "nama_tim"),
                    JsonHelper.intVal(o, "main"),
                    JsonHelper.intVal(o, "menang"),
                    JsonHelper.intVal(o, "kalah"),
                    JsonHelper.intVal(o, "game_win"),
                    JsonHelper.intVal(o, "game_lose"),
                    (net > 0 ? "+" : "") + net,
                    JsonHelper.intVal(o, "poin"),
                    rank <= top ? "Lolos Playoffs" : "Zona Eliminasi"
            });
            rank++;
        }

        return new KompetisiSnapshot(faseRows, matchRows, klasemenRows);
    }

    private void applySnapshot(KompetisiSnapshot snap) {
        faseModel.setRowCount(0);
        for (Object[] r : snap.faseRows) {
            faseModel.addRow(r);
        }
        allMatchesCache.clear();
        allMatchesCache.addAll(snap.matchRows);
        applyMatchFilter();
        refreshBracketCards();

        klasemenModel.setRowCount(0);
        for (Object[] r : snap.klasemenRows) {
            klasemenModel.addRow(r);
        }
    }

    private static KompetisiSnapshot sampleSnapshot() {
        List<Object[]> fase = List.of(
                new Object[]{1, "Polindra Esports League S1 (MLBB)", "Regular Season (Liga)", "LIGA", 1, "SELESAI"},
                new Object[]{2, "Polindra Esports League S1 (MLBB)", "Playoffs (Upper & Lower Bracket)", "KNOCKOUT", 2, "BERLANGSUNG"},
                new Object[]{3, "Polindra Valorant Cup 2026", "Babak Gugur Utama", "KNOCKOUT", 1, "BELUM_MULAI"}
        );

        List<MatchEntry> matches = List.of(
                new MatchEntry(1, 1, "REG-W1-M01", "Regular Season (Liga)", "Week 1 - Day 1", "2026-11-14", "13:00:00", 1, "Polindra Phoenix", 2, "Indramayu Garuda", 2, 0, 3, "SELESAI", "Polindra Phoenix"),
                new MatchEntry(2, 1, "REG-W1-M02", "Regular Season (Liga)", "Week 1 - Day 1", "2026-11-14", "15:30:00", 3, "Cyber Pantura", 4, "Cimanuk Esports", 2, 1, 3, "SELESAI", "Cyber Pantura"),
                new MatchEntry(3, 1, "REG-W1-M03", "Regular Season (Liga)", "Week 1 - Day 2", "2026-11-15", "13:00:00", 5, "Cantigi Knight", 6, "Bima Sakti Squad", 1, 2, 3, "SELESAI", "Bima Sakti Squad"),
                new MatchEntry(4, 1, "REG-W2-M04", "Regular Season (Liga)", "Week 2 - Day 1", "2026-11-21", "13:00:00", 1, "Polindra Phoenix", 3, "Cyber Pantura", 2, 1, 3, "SELESAI", "Polindra Phoenix"),
                new MatchEntry(5, 1, "REG-W2-M05", "Regular Season (Liga)", "Week 2 - Day 1", "2026-11-21", "15:30:00", 2, "Indramayu Garuda", 4, "Cimanuk Esports", 2, 0, 3, "SELESAI", "Indramayu Garuda"),
                new MatchEntry(6, 1, "REG-W2-M06", "Regular Season (Liga)", "Week 2 - Day 2", "2026-11-22", "13:00:00", 1, "Polindra Phoenix", 6, "Bima Sakti Squad", 2, 0, 3, "SELESAI", "Polindra Phoenix"),
                new MatchEntry(7, 2, "PO-UB-SF1", "Playoffs (Upper & Lower Bracket)", "Upper Bracket SF", "2026-12-05", "14:00:00", 1, "Polindra Phoenix", 6, "Bima Sakti Squad", 3, 1, 5, "SELESAI", "Polindra Phoenix"),
                new MatchEntry(8, 2, "PO-UB-SF2", "Playoffs (Upper & Lower Bracket)", "Upper Bracket SF", "2026-12-05", "17:00:00", 3, "Cyber Pantura", 2, "Indramayu Garuda", 2, 3, 5, "SELESAI", "Indramayu Garuda"),
                new MatchEntry(9, 2, "PO-LB-R1", "Playoffs (Upper & Lower Bracket)", "Lower Bracket R1", "2026-12-06", "14:00:00", 6, "Bima Sakti Squad", 3, "Cyber Pantura", 1, 2, 5, "LIVE", "-"),
                new MatchEntry(10, 2, "PO-UB-FIN", "Playoffs (Upper & Lower Bracket)", "Upper Bracket Final", "2026-12-06", "18:30:00", 1, "Polindra Phoenix", 2, "Indramayu Garuda", 0, 0, 5, "TERJADWAL", "-")
        );

        List<Object[]> klasemen = List.of(
                new Object[]{1, "Polindra Phoenix", 3, 3, 0, 6, 1, "+5", 3, "Lolos Playoffs"},
                new Object[]{2, "Indramayu Garuda", 2, 1, 1, 2, 2, "0", 1, "Lolos Playoffs"},
                new Object[]{3, "Cyber Pantura", 2, 1, 1, 3, 3, "0", 1, "Lolos Playoffs"},
                new Object[]{4, "Bima Sakti Squad", 2, 1, 1, 2, 3, "-1", 1, "Lolos Playoffs"},
                new Object[]{5, "Cantigi Knight", 1, 0, 1, 1, 2, "-1", 0, "Zona Eliminasi"},
                new Object[]{6, "Cimanuk Esports", 2, 0, 2, 1, 4, "-3", 0, "Zona Eliminasi"}
        );

        return new KompetisiSnapshot(fase, matches, klasemen);
    }

    private static JTable configureTable(JTable table) {
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private static class MatchEntry {
        final int id;
        final int idFase;
        final String kodeMatch;
        final String namaFase;
        final String babak;
        final String tanggal;
        final String waktu;
        final int idTimA;
        final String namaTimA;
        final int idTimB;
        final String namaTimB;
        int skorA;
        int skorB;
        final int bestOf;
        String statusMatch;
        String namaPemenang;

        MatchEntry(int id, int idFase, String kodeMatch, String namaFase, String babak,
                   String tanggal, String waktu, int idTimA, String namaTimA, int idTimB, String namaTimB,
                   int skorA, int skorB, int bestOf, String statusMatch, String namaPemenang) {
            this.id = id;
            this.idFase = idFase;
            this.kodeMatch = kodeMatch;
            this.namaFase = namaFase;
            this.babak = babak;
            this.tanggal = tanggal;
            this.waktu = waktu;
            this.idTimA = idTimA;
            this.namaTimA = namaTimA;
            this.idTimB = idTimB;
            this.namaTimB = namaTimB;
            this.skorA = skorA;
            this.skorB = skorB;
            this.bestOf = bestOf;
            this.statusMatch = statusMatch;
            this.namaPemenang = namaPemenang;
        }

        Object[] toRow() {
            return new Object[]{
                    id, kodeMatch, namaFase, babak, tanggal, waktu,
                    namaTimA, skorA + " - " + skorB, namaTimB,
                    "BO" + bestOf, statusMatch, namaPemenang
            };
        }
    }

    private static class KompetisiSnapshot {
        final List<Object[]> faseRows;
        final List<MatchEntry> matchRows;
        final List<Object[]> klasemenRows;

        KompetisiSnapshot(List<Object[]> faseRows, List<MatchEntry> matchRows, List<Object[]> klasemenRows) {
            this.faseRows = faseRows;
            this.matchRows = matchRows;
            this.klasemenRows = klasemenRows;
        }
    }
}
