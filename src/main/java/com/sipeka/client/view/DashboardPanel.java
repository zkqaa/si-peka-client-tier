package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sipeka.client.api.ApiClient;
import com.sipeka.client.api.JsonHelper;
import com.sipeka.client.service.SampleData;
import com.sipeka.client.util.CurrencyFormat;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.ReadOnlyTableModel;
import com.sipeka.client.view.component.StatusCellRenderer;
import com.sipeka.client.view.component.UiFactory;
import com.sipeka.client.worker.ApiWorker;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dashboard ringkasan: banner, kartu KPI, dan jadwal pertandingan terbaru.
 * <p>
 * Setiap kartu dimuat oleh SwingWorker terpisah, sehingga endpoint yang belum tersedia (404)
 * atau gagal hanya membuat kartu tersebut menampilkan "-" — tanpa popup yang memblokir layar.
 * Detail error dicatat ke terminal melalui Logger.
 */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(DashboardPanel.class.getName());

    // Endpoint sesuai route si-peka-application-tier/public/index.php
    private static final String EP_CABANG_GAME = "/cabang-game";
    private static final String EP_TIM = "/tim";
    private static final String EP_PERTANDINGAN = "/pertandingan"; // milik modul Kompetisi (belum ada route-nya)
    private static final String EP_KAS = "/kas";

    private static final String[] MATCH_COLUMNS = {"Kode Match", "Turnamen", "Babak", "Tim A", "Skor", "Tim B", "Status"};
    private static final int STATUS_COLUMN = 6;
    private static final int MAX_RECENT_MATCHES = 8;
    private static final String EMPTY_VALUE = "-";

    private final ReadOnlyTableModel matchTableModel = new ReadOnlyTableModel(MATCH_COLUMNS);
    private final JTable matchTable = new JTable(matchTableModel);
    private final JLabel lblMatchInfo = UiFactory.createMuted(" ");

    private final JLabel lblKpiGameVal = UiFactory.createLabel(EMPTY_VALUE, "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiGameSub = UiFactory.createLabel("Memuat data...", "small", UiTheme.ACCENT);
    private final JLabel lblKpiTimVal = UiFactory.createLabel(EMPTY_VALUE, "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiTimSub = UiFactory.createLabel("Memuat data...", "small", new Color(0x0284C7));
    private final JLabel lblKpiMatchVal = UiFactory.createLabel(EMPTY_VALUE, "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiMatchSub = UiFactory.createLabel("Memuat data...", "small", new Color(0x7C3AED));
    private final JLabel lblKpiExtraVal = UiFactory.createLabel(EMPTY_VALUE, "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiExtraSub = UiFactory.createLabel("Memuat data...", "small", UiTheme.SUCCESS);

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
        if (Session.isOfflineMode()) {
            loadOfflineFallback();
        } else {
            reload();
        }
    }

    // ===== Method bisnis =====

    /** Memuat ulang semua kartu; tiap kartu berjalan di SwingWorker sendiri (saling independen). */
    public void reload() {
        loadCard(EP_CABANG_GAME, this::applyGames, lblKpiGameVal, lblKpiGameSub);
        loadCard(EP_TIM, this::applyTims, lblKpiTimVal, lblKpiTimSub);
        loadCard(EP_PERTANDINGAN, this::applyMatches, lblKpiMatchVal, lblKpiMatchSub);
        if (Session.hasAksesKas()) {
            loadCard(EP_KAS, this::applyKas, lblKpiExtraVal, lblKpiExtraSub);
        } else {
            lblKpiExtraVal.setText("Liga S1");
            lblKpiExtraSub.setText("Top 4 Lolos Playoffs");
        }
    }

    private void loadCard(String endpoint, Consumer<JsonArray> onData, JLabel lblValue, JLabel lblSubtitle) {
        ApiWorker.run(() -> JsonHelper.asArray(ApiClient.getInstance().get(endpoint)),
                onData,
                error -> markCardUnavailable(endpoint, error, lblValue, lblSubtitle));
    }

    /** Kartu gagal dimuat: tampilkan "-" dan catat ke terminal, tanpa JOptionPane. */
    private void markCardUnavailable(String endpoint, Exception error, JLabel lblValue, JLabel lblSubtitle) {
        lblValue.setText(EMPTY_VALUE);
        if (ErrorHandler.isEndpointMissing(error)) {
            LOGGER.log(Level.WARNING, "[Dashboard] Endpoint GET /api{0} belum tersedia (HTTP 404).", endpoint);
            lblSubtitle.setText("Endpoint /api" + endpoint + " belum tersedia");
        } else {
            LOGGER.log(Level.WARNING, "[Dashboard] Gagal memuat /api" + endpoint + ": " + ErrorHandler.describe(error), error);
            lblSubtitle.setText(ErrorHandler.isServiceUnavailable(error) ? "Server tidak terjangkau" : "Gagal memuat data");
        }
        if (EP_PERTANDINGAN.equals(endpoint)) {
            matchTableModel.setRowCount(0);
            lblMatchInfo.setText("Data pertandingan belum tersedia dari server.");
        }
    }

    private void applyGames(JsonArray games) {
        int aktif = 0;
        StringBuilder tags = new StringBuilder();
        for (JsonElement el : games) {
            JsonObject game = el.getAsJsonObject();
            if (JsonHelper.boolVal(game, "active", true)) {
                aktif++;
                if (tags.length() > 0) {
                    tags.append(", ");
                }
                tags.append(JsonHelper.str(game, "singkatan"));
            }
        }
        lblKpiGameVal.setText(aktif + " Aktif");
        lblKpiGameSub.setText(tags.length() > 0 ? tags.toString() : "Belum ada game");
    }

    private void applyTims(JsonArray tims) {
        int lunas = 0;
        for (JsonElement el : tims) {
            if ("LUNAS".equalsIgnoreCase(JsonHelper.str(el.getAsJsonObject(), "status_bayar"))) {
                lunas++;
            }
        }
        lblKpiTimVal.setText(tims.size() + " Tim");
        lblKpiTimSub.setText(lunas + " Lunas • " + (tims.size() - lunas) + " Belum Lunas");
    }

    private void applyMatches(JsonArray matches) {
        int live = 0;
        matchTableModel.setRowCount(0);
        for (JsonElement el : matches) {
            JsonObject match = el.getAsJsonObject();
            String status = JsonHelper.str(match, "status_match");
            if ("LIVE".equalsIgnoreCase(status)) {
                live++;
            }
            if (matchTableModel.getRowCount() < MAX_RECENT_MATCHES) {
                matchTableModel.addRow(new Object[]{
                        JsonHelper.str(match, "kode_match"),
                        JsonHelper.str(match, "nama_turnamen"),
                        JsonHelper.str(match, "babak"),
                        JsonHelper.str(match, "nama_tim_a"),
                        JsonHelper.intVal(match, "skor_a") + " - " + JsonHelper.intVal(match, "skor_b"),
                        JsonHelper.str(match, "nama_tim_b"),
                        status
                });
            }
        }
        lblKpiMatchVal.setText(matches.size() + " Match");
        lblKpiMatchSub.setText(live > 0 ? live + " Match Sedang LIVE" : "Regular Season & Playoffs");
        lblMatchInfo.setText(matches.size() == 0 ? "Belum ada jadwal pertandingan." : " ");
    }

    private void applyKas(JsonArray kas) {
        BigDecimal saldo = BigDecimal.ZERO;
        for (JsonElement el : kas) {
            saldo = saldo.add(JsonHelper.decimalVal(el.getAsJsonObject(), "nominal_bersih"));
        }
        lblKpiExtraVal.setText(CurrencyFormat.format(saldo));
        lblKpiExtraSub.setText("Saldo Bersih Real-time");
    }

    private void loadOfflineFallback() {
        lblKpiGameVal.setText("3 Aktif");
        lblKpiGameSub.setText("MLBB, Valorant, eFootball");
        lblKpiTimVal.setText("5 Tim");
        lblKpiTimSub.setText("3 Lunas • 2 Belum Lunas");
        lblKpiMatchVal.setText("12 Match");
        lblKpiMatchSub.setText("Regular Season (BO3) — Sampel");
        lblKpiExtraVal.setText(Session.hasAksesKas() ? "Rp 4.250.000" : "Liga S1");
        lblKpiExtraSub.setText(Session.hasAksesKas() ? "Khusus Panitia (Sampel)" : "Top 4 Lolos Playoffs");
        matchTableModel.setRowCount(0);
        SampleData.recentMatches().forEach(matchTableModel::addRow);
    }

    // ===== Builder UI =====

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
        kpis.add(createKpiCard("Cabang Game", lblKpiGameVal, lblKpiGameSub, UiTheme.ACCENT));
        kpis.add(createKpiCard("Tim Terdaftar", lblKpiTimVal, lblKpiTimSub, new Color(0x0284C7)));
        kpis.add(createKpiCard("Pertandingan", lblKpiMatchVal, lblKpiMatchSub, new Color(0x7C3AED)));
        kpis.add(createKpiCard(
                Session.hasAksesKas() ? "Saldo Kas Internal" : "Fase Aktif",
                lblKpiExtraVal, lblKpiExtraSub, UiTheme.SUCCESS));
        return kpis;
    }

    private JPanel createKpiCard(String title, JLabel lblValue, JLabel lblSubtitle, Color accent) {
        JPanel card = UiFactory.createCard(new MigLayout("wrap 1, insets 16 18 16 18, gapy 4", "[grow,fill]"));
        card.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, accent));
        card.add(UiFactory.createLabel(title, "medium", UiTheme.TEXT_MUTED));
        card.add(lblValue);
        card.add(lblSubtitle);
        return card;
    }

    private JPanel buildMatchCard() {
        JPanel card = UiFactory.createCard(new MigLayout("fill, wrap 1, insets 18 20 18 20, gapy 12", "[grow,fill]", "[][grow,fill][]"));
        matchTable.setAutoCreateRowSorter(true);
        matchTable.setFillsViewportHeight(true);
        matchTable.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusCellRenderer());
        card.add(UiFactory.createTitle("Jadwal & Hasil Pertandingan Terbaru"));
        card.add(new JScrollPane(matchTable));
        card.add(lblMatchInfo);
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
