package com.sipeka.client.view;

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
import com.sipeka.client.view.component.PillLabel;
import com.sipeka.client.view.component.ReadOnlyTableModel;
import com.sipeka.client.view.component.StatusCellRenderer;
import com.sipeka.client.view.component.UiFactory;
import com.sipeka.client.worker.ApiWorker;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dashboard Dark Esports:
 * 4 kartu statistik (#111827, border-top 3px Indigo / Cyan / Purple / Emerald,
 * animasi hover translateY(-2px) + glow, angka 1.75rem 800, icon badge rgba(warna, 0.15)),
 * serta tabel jadwal & hasil pertandingan terbaru.
 */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(DashboardPanel.class.getName());

    private static final String EP_CABANG_GAME = "/cabang-game";
    private static final String EP_TIM = "/tim";
    private static final String EP_PERTANDINGAN = "/pertandingan";
    private static final String EP_KAS = "/kas";

    private static final String[] MATCH_COLUMNS = {"Kode Match", "Turnamen", "Babak", "Tim A", "Skor", "Tim B", "Status"};
    private static final int STATUS_COLUMN = 6;
    private static final int MAX_RECENT_MATCHES = 8;
    private static final String EMPTY_VALUE = "-";

    private static final Color CYAN_BG = new Color(34, 211, 238, 38);
    private static final Color CYAN_BORDER = new Color(34, 211, 238, 77);
    private static final Color PURPLE_BG = new Color(168, 85, 247, 38);
    private static final Color PURPLE_BORDER = new Color(168, 85, 247, 77);

    private final ReadOnlyTableModel matchTableModel = new ReadOnlyTableModel(MATCH_COLUMNS);
    private final JTable matchTable = new JTable(matchTableModel);
    private final JLabel lblMatchInfo = UiFactory.createMuted("Klik dua kali baris pertandingan untuk melihat rincian.");
    private final JButton btnRefresh = UiFactory.createSecondaryButton("Muat Ulang");

    private final JLabel lblKpiGameVal = createMetricLabel();
    private final JLabel lblKpiGameSub = createSubMetricLabel(UiTheme.ACCENT_LIGHT);
    private final JLabel lblKpiTimVal = createMetricLabel();
    private final JLabel lblKpiTimSub = createSubMetricLabel(UiTheme.CYAN);
    private final JLabel lblKpiMatchVal = createMetricLabel();
    private final JLabel lblKpiMatchSub = createSubMetricLabel(new Color(0xC084FC));
    private final JLabel lblKpiExtraVal = createMetricLabel();
    private final JLabel lblKpiExtraSub = createSubMetricLabel(UiTheme.SUCCESS);

    public DashboardPanel() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        ViewportTrackingPanel content = new ViewportTrackingPanel(new MigLayout(
                "fill, wrap 1, insets 24, gapy 20",
                "[0::, grow, fill]",
                "[][][180::, grow, fill]"));
        content.setOpaque(false);
        content.add(buildWelcomeCard());
        content.add(buildKpiRow());
        content.add(buildMatchCard());

        JScrollPane scrollPane = new JScrollPane(
                content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        btnRefresh.addActionListener(e -> {
            if (Session.isOfflineMode()) {
                loadOfflineFallback();
            } else {
                reload();
            }
        });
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
                    tags.append(" • ");
                }
                tags.append(JsonHelper.str(game, "singkatan"));
            }
        }
        lblKpiGameVal.setText(aktif + " Aktif");
        lblKpiGameSub.setText(tags.length() > 0 ? tags.toString() : "Belum ada game terdaftar");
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
        lblMatchInfo.setText(matches.size() == 0
                ? "Belum ada jadwal pertandingan."
                : "Klik dua kali baris pertandingan untuk melihat rincian.");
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
        lblKpiGameSub.setText("MLBB • VAL • EFB");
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

    private JPanel buildWelcomeCard() {
        JPanel card = UiFactory.createCard(new MigLayout(
                "fillx, insets 20 24 20 24, gapx 16",
                "[0::, grow, fill][pref!]",
                "[center]"));

        JPanel textCol = new JPanel(new MigLayout("wrap 1, fillx, insets 0, gapy 5", "[0::, grow, fill]"));
        textCol.setOpaque(false);

        PillLabel seasonBadge = new PillLabel("MUSIM AKTIF • 2026", SwingConstants.LEFT, 3, 10);
        seasonBadge.configure("MUSIM AKTIF • 2026", UiTheme.CYAN, CYAN_BG, CYAN_BORDER);

        String nama = Session.getNama() != null ? Session.getNama() : "Panitia";
        JLabel greeting = new JLabel("Selamat Datang, " + nama);
        greeting.setFont(UiTheme.FONT_SECTION_TITLE.deriveFont(20f));
        greeting.setForeground(UiTheme.TEXT_DARK);

        JLabel desc = new JLabel("Polindra Esports League S1 (MLBB) & Polindra Valorant Cup 2026 — Format Liga & Playoffs");
        desc.setFont(UiTheme.FONT_SUBTITLE);
        desc.setForeground(UiTheme.TEXT_SUBTLE);

        textCol.add(seasonBadge, "w pref!");
        textCol.add(greeting);
        textCol.add(desc);

        card.add(textCol);
        card.add(btnRefresh, "h 36!");
        return card;
    }

    private JPanel buildKpiRow() {
        JPanel kpis = new JPanel(new MigLayout(
                "insets 0, fillx, gap 16",
                "[0::, grow, fill, sg cards][0::, grow, fill, sg cards][0::, grow, fill, sg cards][0::, grow, fill, sg cards]",
                "[]"));
        kpis.setOpaque(false);

        // 4 warna border-top berbeda per card: Indigo, Cyan, Purple, Emerald
        kpis.add(new StatCardPanel("Cabang Game", "GM", lblKpiGameVal, lblKpiGameSub,
                UiTheme.ACCENT, UiTheme.ACCENT_LIGHT, UiTheme.ACCENT_TINT, UiTheme.ACCENT_BORDER));
        kpis.add(new StatCardPanel("Tim Terdaftar", "TM", lblKpiTimVal, lblKpiTimSub,
                UiTheme.CYAN, UiTheme.CYAN, CYAN_BG, CYAN_BORDER));
        kpis.add(new StatCardPanel("Pertandingan", "VS", lblKpiMatchVal, lblKpiMatchSub,
                UiTheme.PURPLE, new Color(0xC084FC), PURPLE_BG, PURPLE_BORDER));

        String extraTitle = Session.hasAksesKas() ? "Saldo Kas Internal" : "Fase Aktif";
        String extraTag = Session.hasAksesKas() ? "RP" : "FS";
        kpis.add(new StatCardPanel(extraTitle, extraTag, lblKpiExtraVal, lblKpiExtraSub,
                UiTheme.SUCCESS, UiTheme.SUCCESS, UiTheme.SUCCESS_BG, UiTheme.SUCCESS_BORDER));
        return kpis;
    }

    private JPanel buildMatchCard() {
        JPanel card = UiFactory.createCard(new MigLayout(
                "fill, wrap 1, insets 22 24 18 24, gapy 14",
                "[0::, grow, fill]",
                "[][180::, grow, fill][]"));

        JPanel titleRow = new JPanel(new MigLayout("fillx, insets 0, gapx 12", "[0::, grow, fill][pref!]", "[center]"));
        titleRow.setOpaque(false);
        titleRow.add(UiFactory.createTitle("Jadwal & Hasil Pertandingan Terbaru"));
        PillLabel tableBadge = new PillLabel("Ringkasan Match", SwingConstants.CENTER, 4, 12);
        tableBadge.configure("Ringkasan Match", UiTheme.ACCENT_LIGHT, UiTheme.ACCENT_TINT, UiTheme.ACCENT_BORDER);
        titleRow.add(tableBadge);

        matchTable.setAutoCreateRowSorter(true);
        UiFactory.styleTable(matchTable);
        matchTable.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusCellRenderer());

        card.add(titleRow);
        card.add(UiFactory.createTableScrollPane(matchTable), "grow, push");
        card.add(lblMatchInfo);
        return card;
    }

    private static JLabel createMetricLabel() {
        JLabel label = new JLabel(EMPTY_VALUE);
        label.setFont(UiTheme.FONT_METRIC);
        label.setForeground(UiTheme.TEXT_DARK);
        return label;
    }

    private static JLabel createSubMetricLabel(Color color) {
        JLabel label = new JLabel("Memuat data...");
        label.setFont(UiTheme.FONT_SMALL_BOLD);
        label.setForeground(color);
        return label;
    }

    private void showMatchDetail(int modelRow) {
        String detail = matchTableModel.getValueAt(modelRow, 3) + "  " + matchTableModel.getValueAt(modelRow, 4)
                + "  " + matchTableModel.getValueAt(modelRow, 5) + "\n" + matchTableModel.getValueAt(modelRow, 2)
                + " • " + matchTableModel.getValueAt(modelRow, STATUS_COLUMN);
        JOptionPane.showMessageDialog(this, detail, "Detail " + matchTableModel.getValueAt(modelRow, 0),
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Kartu statistik Dark Esports: #111827, border rgba(255,255,255,0.06),
     * border-top 3px berwarna, serta animasi hover translateY(-2px) + box-shadow glow 0.2s.
     */
    private static final class StatCardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int RADIUS = 24; // border-radius 12px

        private final Color accent;
        private boolean hovered;
        private float liftProgress;
        private final Timer liftTimer;
        private transient AWTEventListener pointerWatcher;

        StatCardPanel(String title, String badgeCode, JLabel lblValue, JLabel lblSubtitle,
                      Color topAccent, Color badgeFg, Color badgeBg, Color badgeBorder) {
            super(new MigLayout("fillx, wrap 1, insets 20 20 18 20, gapy 8", "[0::, grow, fill]"));
            this.accent = topAccent;
            setOpaque(false);

            JPanel headRow = new JPanel(new MigLayout("fillx, insets 0, gapx 8", "[0::, grow, fill][36!]", "[center]"));
            headRow.setOpaque(false);
            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(UiTheme.FONT_BODY_BOLD);
            lblTitle.setForeground(UiTheme.TEXT_SUBTLE);

            PillLabel iconBadge = new PillLabel(badgeCode, SwingConstants.CENTER, 0, 0);
            iconBadge.setArc(10);
            iconBadge.configure(badgeCode, badgeFg, badgeBg, badgeBorder);

            headRow.add(lblTitle);
            headRow.add(iconBadge, "w 36!, h 36!");

            add(headRow);
            add(lblValue);
            add(lblSubtitle);

            liftTimer = new Timer(16, e -> stepLift());
        }

        @Override
        public void addNotify() {
            super.addNotify();
            if (pointerWatcher == null) {
                pointerWatcher = event -> {
                    if (event instanceof MouseEvent me && isShowing()) {
                        checkHover(me);
                    }
                };
                Toolkit.getDefaultToolkit().addAWTEventListener(pointerWatcher,
                        AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK);
            }
        }

        @Override
        public void removeNotify() {
            if (pointerWatcher != null) {
                Toolkit.getDefaultToolkit().removeAWTEventListener(pointerWatcher);
                pointerWatcher = null;
            }
            liftTimer.stop();
            super.removeNotify();
        }

        private void checkHover(MouseEvent me) {
            if (!isShowing()) {
                return;
            }
            try {
                Point screenPt = me.getLocationOnScreen();
                Point topLeft = getLocationOnScreen();
                boolean inside = screenPt.x >= topLeft.x && screenPt.x < topLeft.x + getWidth()
                        && screenPt.y >= topLeft.y && screenPt.y < topLeft.y + getHeight();
                if (inside != hovered) {
                    hovered = inside;
                    if (!liftTimer.isRunning()) {
                        liftTimer.start();
                    }
                }
            } catch (java.awt.IllegalComponentStateException ignored) {
                // Komponen baru saja disembunyikan saat event diproses
            }
        }

        private void stepLift() {
            float target = hovered ? 1.0f : 0.0f;
            float step = 0.16f;
            if (Math.abs(liftProgress - target) <= step) {
                liftProgress = target;
                liftTimer.stop();
            } else {
                liftProgress += hovered ? step : -step;
            }
            repaint();
        }

        @Override
        public void paint(Graphics g) {
            int dy = -Math.round(2.0f * liftProgress); // translateY(-2px) saat hover
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.translate(0, dy);
                super.paint(g2);
            } finally {
                g2.dispose();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                float topY = 3.0f;
                float cardH = h - 6.0f;

                // Box-shadow & pendaran aksen lebih terang saat hover
                int shadowAlpha = Math.round(55 + 45 * liftProgress);
                g2.setColor(new Color(0, 0, 0, shadowAlpha));
                g2.fill(new RoundRectangle2D.Float(1, topY + 3, w - 2, cardH, RADIUS, RADIUS));
                if (liftProgress > 0.02f) {
                    int glowAlpha = Math.round(36 * liftProgress);
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), glowAlpha));
                    g2.fill(new RoundRectangle2D.Float(0, topY + 1, w, cardH + 2, RADIUS + 2, RADIUS + 2));
                }

                // Body kartu #111827
                RoundRectangle2D.Float cardShape = new RoundRectangle2D.Float(0.5f, topY, w - 1f, cardH, RADIUS, RADIUS);
                g2.setColor(UiTheme.CARD_BG);
                g2.fill(cardShape);

                // Border-top 3px solid mengikuti klip sudut atas kartu
                java.awt.Shape oldClip = g2.getClip();
                g2.clip(cardShape);
                g2.setColor(accent);
                g2.fillRect(0, Math.round(topY), w, 3);
                g2.setClip(oldClip);

                // Border sekeliling kartu
                Color borderColor = liftProgress > 0.05f
                        ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(),
                        Math.round(35 + 85 * liftProgress))
                        : UiTheme.CARD_BORDER_ALPHA;
                g2.setColor(borderColor);
                g2.draw(cardShape);
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private static final class ViewportTrackingPanel extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;
        private static final int SCROLL_UNIT = 16;

        ViewportTrackingPanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return SCROLL_UNIT;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(SCROLL_UNIT, visibleRect.height - SCROLL_UNIT * 2);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport
                    && viewport.getHeight() > super.getPreferredSize().height;
        }
    }
}
