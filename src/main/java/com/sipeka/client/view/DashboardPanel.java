package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sipeka.client.api.ApiClient;
import com.sipeka.client.api.ApiException;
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
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard ringkasan: banner, kartu KPI, dan jadwal pertandingan terbaru.
 * Mengambil data live dari REST API (jika online) dengan fallback ke SampleData.
 */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] MATCH_COLUMNS = {"Kode Match", "Turnamen", "Babak", "Tim A", "Skor", "Tim B", "Status"};
    private static final int STATUS_COLUMN = 6;

    private final ReadOnlyTableModel matchTableModel = new ReadOnlyTableModel(MATCH_COLUMNS);
    private final JTable matchTable = new JTable(matchTableModel);

    private final JLabel lblKpiGameVal = UiFactory.createLabel("-", "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiGameSub = UiFactory.createLabel("Memuat data...", "small", UiTheme.ACCENT);
    private final JLabel lblKpiTimVal = UiFactory.createLabel("-", "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiTimSub = UiFactory.createLabel("Memuat data...", "small", new Color(0x0284C7));
    private final JLabel lblKpiMatchVal = UiFactory.createLabel("-", "h2", UiTheme.TEXT_DARK);
    private final JLabel lblKpiMatchSub = UiFactory.createLabel("Memuat data...", "small", new Color(0x7C3AED));
    private final JLabel lblKpiExtraVal = UiFactory.createLabel("-", "h2", UiTheme.TEXT_DARK);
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

    public void reload() {
        ApiWorker.run(this::fetchDashboardSnapshot,
                this::applySnapshot,
                error -> {
                    System.err.println("[DashboardPanel] Gagal memuat dashboard dari API: " + error.getMessage());
                    error.printStackTrace();
                    if (ErrorHandler.canUseSampleData(error)) {
                        loadOfflineFallback();
                        lblKpiMatchSub.setText("Mode offline — server API tidak terjangkau");
                    } else {
                        lblKpiMatchSub.setText(ErrorHandler.describe(error));
                    }
                });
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

    private DashboardSnapshot fetchDashboardSnapshot() throws IOException, ApiException {
        ApiClient api = ApiClient.getInstance();
        JsonArray games = JsonHelper.asArray(api.get("/cabang-game"));
        JsonArray tims = JsonHelper.asArray(api.get("/tim"));
        JsonArray matches = JsonHelper.asArray(api.get("/pertandingan"));

        int aktifGames = 0;
        StringBuilder gameTags = new StringBuilder();
        for (JsonElement el : games) {
            JsonObject g = el.getAsJsonObject();
            if (JsonHelper.boolVal(g, "active", true)) {
                aktifGames++;
                if (gameTags.length() > 0) {
                    gameTags.append(", ");
                }
                gameTags.append(JsonHelper.str(g, "singkatan"));
            }
        }

        int lunas = 0;
        int belum = 0;
        for (JsonElement el : tims) {
            String status = JsonHelper.str(el.getAsJsonObject(), "status_bayar");
            if ("LUNAS".equalsIgnoreCase(status)) {
                lunas++;
            } else {
                belum++;
            }
        }

        int liveCount = 0;
        List<Object[]> recentRows = new ArrayList<>();
        for (JsonElement el : matches) {
            JsonObject m = el.getAsJsonObject();
            String status = JsonHelper.str(m, "status_match");
            if ("LIVE".equalsIgnoreCase(status)) {
                liveCount++;
            }
            if (recentRows.size() < 8) {
                recentRows.add(new Object[]{
                        JsonHelper.str(m, "kode_match"),
                        JsonHelper.str(m, "nama_turnamen"),
                        JsonHelper.str(m, "babak"),
                        JsonHelper.str(m, "nama_tim_a"),
                        JsonHelper.intVal(m, "skor_a") + " - " + JsonHelper.intVal(m, "skor_b"),
                        JsonHelper.str(m, "nama_tim_b"),
                        status
                });
            }
        }

        BigDecimal saldo = null;
        if (Session.hasAksesKas()) {
            JsonArray kas = JsonHelper.asArray(api.get("/kas"));
            BigDecimal sum = BigDecimal.ZERO;
            for (JsonElement el : kas) {
                sum = sum.add(JsonHelper.decimalVal(el.getAsJsonObject(), "nominal_bersih"));
            }
            saldo = sum;
        }

        return new DashboardSnapshot(
                aktifGames + " Aktif",
                gameTags.length() > 0 ? gameTags.toString() : "Belum ada game",
                tims.size() + " Tim",
                lunas + " Lunas • " + belum + " Belum Lunas",
                matches.size() + " Match",
                liveCount > 0 ? liveCount + " Match Sedang LIVE" : "Regular Season & Playoffs",
                saldo,
                recentRows
        );
    }

    private void applySnapshot(DashboardSnapshot snap) {
        lblKpiGameVal.setText(snap.gameVal);
        lblKpiGameSub.setText(snap.gameSub);
        lblKpiTimVal.setText(snap.timVal);
        lblKpiTimSub.setText(snap.timSub);
        lblKpiMatchVal.setText(snap.matchVal);
        lblKpiMatchSub.setText(snap.matchSub);
        if (Session.hasAksesKas() && snap.saldoKas != null) {
            lblKpiExtraVal.setText(CurrencyFormat.format(snap.saldoKas));
            lblKpiExtraSub.setText("Saldo Bersih Real-time");
        } else {
            lblKpiExtraVal.setText("Liga S1");
            lblKpiExtraSub.setText("Top 4 Lolos Playoffs");
        }
        matchTableModel.setRowCount(0);
        for (Object[] r : snap.recentMatches) {
            matchTableModel.addRow(r);
        }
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

    private record DashboardSnapshot(
            String gameVal, String gameSub,
            String timVal, String timSub,
            String matchVal, String matchSub,
            BigDecimal saldoKas,
            List<Object[]> recentMatches) {
    }
}
