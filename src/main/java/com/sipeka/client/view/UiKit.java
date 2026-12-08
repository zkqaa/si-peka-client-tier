package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.UiFactory;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Kumpulan helper UI bersama (palet warna, kartu, JTable, renderer, pencarian)
 * agar tampilan KasPanel &amp; ReportPanel konsisten dengan MainFrame.
 */
final class UiKit {

    private UiKit() { }

    // ===== Palet warna Dark Esports (selaras dengan MainFrame & UiTheme) =====
    static final Color CONTENT_BG = UiTheme.BG_LIGHT;
    static final Color CARD_BG    = UiTheme.CARD_BG;
    static final Color BORDER     = UiTheme.BORDER;
    static final Color TEXT_DARK  = UiTheme.TEXT_DARK;
    static final Color TEXT_MUTED = UiTheme.TEXT_SUBTLE;
    static final Color BLUE       = UiTheme.ACCENT;
    static final Color GREEN      = UiTheme.SUCCESS;
    static final Color RED        = UiTheme.DANGER;
    static final Color AMBER      = UiTheme.WARNING;
    static final Color PURPLE     = UiTheme.PURPLE;
    static final Color SELECTION  = UiTheme.TABLE_ROW_SELECTED;

    static final String FONT = UiTheme.FONT_FAMILY;

    /** Warna badge untuk setiap nilai status / jenis. */
    static final Map<String, Color> STATUS_COLORS = Map.ofEntries(
        Map.entry("AKTIF", GREEN), Map.entry("NONAKTIF", TEXT_MUTED),
        Map.entry("MASUK", GREEN), Map.entry("KELUAR", RED),
        Map.entry("TERVALIDASI", GREEN), Map.entry("PENDING", AMBER), Map.entry("MENUNGGU", AMBER), Map.entry("DITOLAK", RED),
        Map.entry("LOLOS PLAYOFFS", GREEN), Map.entry("ELIMINASI", RED),
        Map.entry("SELESAI", GREEN), Map.entry("LIVE", RED), Map.entry("TERJADWAL", BLUE)
    );

    private static final String SEARCH_FIELD = "sipeka.searchField";
    /** Client property JTable untuk filter tambahan (mis. filter periode laporan). */
    static final String EXTRA_FILTER = "sipeka.extraFilter";

    private static final DecimalFormatSymbols ID_SYMBOLS = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID"));
    private static final DecimalFormat NUM = new DecimalFormat("#,##0", ID_SYMBOLS);
    private static final DecimalFormat PCT = new DecimalFormat("0.00", ID_SYMBOLS);

    // ===== Format angka =====
    static String rupiah(long v) {
        return (v < 0 ? "-Rp " : "Rp ") + NUM.format(Math.abs(v));
    }

    static String persen(double v) {
        return PCT.format(v) + " %";
    }

    static long parseRupiah(String s) {
        String digits = s == null ? "" : s.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Long.parseLong(digits);
    }

    // ===== Komponen dasar =====
    static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, style, size));
        l.setForeground(color);
        return l;
    }

    static JPanel card(String layout, String cols, String rows) {
        return UiFactory.createCard(new MigLayout(layout, cols, rows));
    }

    static JPanel transparent(String layout, String cols, String rows) {
        JPanel p = new JPanel(new MigLayout(layout, cols, rows));
        p.setOpaque(false);
        return p;
    }

    /** Wrapper isi tab: transparan di atas latar utama, menyusut otomatis mengikuti lebar layar. */
    static JPanel tabWrapper(String rows) {
        JPanel p = new JPanel(new MigLayout("fill, insets 18 4 6 4, gapy 16", "[0::, grow, fill]", rows));
        p.setOpaque(false);
        return p;
    }

    static JTabbedPane tabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font(FONT, Font.BOLD, 13));
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, FlatClientProperties.TABBED_PANE_TAB_TYPE_UNDERLINED);
        tabs.putClientProperty(FlatClientProperties.STYLE, "tabHeight: 40; tabSelectionHeight: 2");
        return tabs;
    }

    static JButton button(String text, Color bg) {
        if (bg == null) {
            return UiFactory.createSecondaryButton(text);
        }
        if (BLUE.equals(bg)) {
            return UiFactory.createPrimaryButton(text);
        }
        if (RED.equals(bg)) {
            return UiFactory.createDangerButton(text);
        }
        JButton b = new JButton(text);
        b.setFont(new Font(FONT, Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (GREEN.equals(bg)) {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 8; background: #10B981; foreground: #FFFFFF; hoverBackground: #059669; "
                            + "pressedBackground: #047857; borderWidth: 0; focusWidth: 0; font: bold; margin: 8,16,8,16");
        } else {
            b.setBackground(bg);
            b.setForeground(Color.WHITE);
            b.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 8; borderWidth: 0; focusWidth: 0; font: bold; margin: 8,16,8,16");
        }
        return b;
    }

    static JTextField field(String text, String placeholder) {
        JTextField f = new JTextField(text);
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return f;
    }

    static JLabel statValue() {
        return label("-", Font.BOLD, 20, TEXT_DARK);
    }

    /** Kartu ringkasan (KPI) bergaya Dark Esports dengan garis aksen atas 3px dan sudut membulat 12px. */
    static JPanel statCard(String title, JLabel value, String sub, Color accent) {
        JPanel c = new AccentStatCardPanel(
                new MigLayout("wrap 1, fillx, insets 18 20 16 20, gapy 6", "[0::, grow, fill]", "[][][]"),
                accent);
        syncLabelTooltip(value);
        c.add(label(title, Font.BOLD, 12, TEXT_MUTED), "wmin 0, growx");
        c.add(value, "wmin 0, growx");
        c.add(label(sub, Font.PLAIN, 11, accent), "wmin 0, growx");
        return c;
    }

    private static void syncLabelTooltip(JLabel lbl) {
        Runnable apply = () -> {
            String t = lbl.getText();
            lbl.setToolTipText(t == null || t.isBlank() || "-".equals(t) ? null : t);
        };
        lbl.addPropertyChangeListener("text", evt -> apply.run());
        apply.run();
    }

    // ===== JTable =====
    static DefaultTableModel model(String[] cols, Class<?>[] types) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return types[c]; }
        };
    }

    static JTable table(TableModel m) {
        JTable t = new JTable(m) {
            // Bentangkan penuh saat viewport cukup lebar; tampilkan scroll horizontal halus
            // saat jendela lebih sempit agar kolom tidak pernah saling menumpuk/nempel.
            @Override public boolean getScrollableTracksViewportWidth() {
                Container p = getParent();
                return p == null || p.getWidth() >= getPreferredSize().width;
            }
        };
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiFactory.styleTable(t);
        t.setRowHeight(40);
        t.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "height: 40");
        return t;
    }

    static void widths(JTable t, int... w) {
        for (int i = 0; i < w.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    static void render(JTable t, TableCellRenderer r, int... cols) {
        for (int c : cols) t.getColumnModel().getColumn(c).setCellRenderer(r);
    }

    private static boolean isRowHovered(JTable t, int row) {
        Object prop = t.getClientProperty(UiFactory.CLIENT_PROP_HOVER_ROW);
        return prop instanceof Integer hr && hr == row;
    }

    /** Renderer teks generik dengan padding sel 12px kiri-kanan serta dukungan hover & seleksi baris. */
    static TableCellRenderer textRenderer(Function<Object, String> fmt, int align, Function<Object, Color> fg) {
        return new DefaultTableCellRenderer() {
            private final Border cellPad = BorderFactory.createEmptyBorder(0, 12, 0, 12);

            { setHorizontalAlignment(align); }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v == null ? "" : fmt.apply(v), sel, false, r, c);
                setBorder(cellPad);
                boolean hovered = isRowHovered(t, r);
                if (sel) {
                    setBackground(SELECTION);
                } else if (hovered) {
                    setBackground(UiTheme.TABLE_ROW_HOVER);
                } else {
                    setBackground(CARD_BG);
                }
                Color customFg = fg != null && v != null ? fg.apply(v) : null;
                setForeground(customFg != null ? customFg : (sel || hovered ? TEXT_DARK : UiTheme.TABLE_TEXT));
                return this;
            }
        };
    }

    static TableCellRenderer centerRenderer() {
        return textRenderer(String::valueOf, SwingConstants.CENTER, null);
    }

    static TableCellRenderer rupiahRenderer(boolean colorize) {
        return textRenderer(
            v -> v instanceof Number n ? rupiah(n.longValue()) : String.valueOf(v),
            SwingConstants.RIGHT,
            v -> colorize && v instanceof Number n && n.longValue() < 0 ? RED : null);
    }

    /** Renderer badge (pill) berwarna untuk kolom status / jenis dengan padding lega. */
    static TableCellRenderer badgeRenderer() {
        return new DefaultTableCellRenderer() {
            private Color badge = TEXT_MUTED;

            { setHorizontalAlignment(CENTER); }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v == null ? "" : String.valueOf(v), sel, false, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                badge = STATUS_COLORS.getOrDefault(String.valueOf(v), TEXT_MUTED);
                if (sel) {
                    setBackground(SELECTION);
                } else if (isRowHovered(t, r)) {
                    setBackground(UiTheme.TABLE_ROW_HOVER);
                } else {
                    setBackground(CARD_BG);
                }
                setFont(t.getFont().deriveFont(Font.BOLD, 11f));
                setForeground(badge);
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                FontMetrics fm = g2.getFontMetrics(getFont());
                int w = Math.min(Math.max(24, getWidth() - 12), fm.stringWidth(getText()) + 24);
                int h = fm.getHeight() + 8;
                int x = Math.max(6, (getWidth() - w) / 2);
                int y = (getHeight() - h) / 2;
                g2.setColor(new Color(badge.getRed(), badge.getGreen(), badge.getBlue(), 38));
                g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(new Color(badge.getRed(), badge.getGreen(), badge.getBlue(), 82));
                g2.drawRoundRect(x, y, w - 1, h - 1, h, h);
                g2.dispose();
                getUI().paint(g, this);
            }
        };
    }

    /**
     * Kartu tabel: judul + subjudul, kolom pencarian, tombol aksi opsional,
     * JTable dalam JScrollPane, dan info jumlah baris.
     */
    static JPanel tableCard(String title, String subtitle, JTable table, JComponent... actions) {
        JPanel card = card("fill, insets 20 22 16 22, gapy 14", "[0::, grow, fill]", "[][160::, grow, fill][]");

        JPanel head = transparent("fillx, insets 0, gapx 12",
                "[0::, grow, fill][170:220:250, fill]" + "[pref!]".repeat(actions.length),
                "[center]");
        JPanel titles = transparent("wrap 1, insets 0, gapy 3", "[0::, grow, fill]", "[][]");
        titles.add(label(title, Font.BOLD, 15, TEXT_DARK), "wmin 0, growx");
        titles.add(label(subtitle, Font.PLAIN, 12, TEXT_MUTED), "wmin 0, growx");
        head.add(titles, "growx");

        JTextField search = field("", "Cari data...");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        head.add(search, "h 38!");
        for (JComponent a : actions) {
            head.add(a, "h 38!");
        }
        card.add(head, "growx, wrap");

        JScrollPane sp = UiFactory.createTableScrollPane(table);
        card.add(sp, "grow, wrap");

        JLabel info = label("", Font.PLAIN, 11, TEXT_MUTED);
        card.add(info, "wmin 0, growx");

        Runnable update = () -> info.setText("Menampilkan " + table.getRowCount() + " dari "
            + table.getModel().getRowCount() + " data  •  Klik judul kolom untuk mengurutkan");
        table.getRowSorter().addRowSorterListener(e -> update.run());
        table.getModel().addTableModelListener(e -> SwingUtilities.invokeLater(update));
        update.run();

        table.putClientProperty(SEARCH_FIELD, search);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refilter(table); }
            @Override public void removeUpdate(DocumentEvent e) { refilter(table); }
            @Override public void changedUpdate(DocumentEvent e) { refilter(table); }
        });
        return card;
    }

    /** Kartu KPI bulat 12px (#111827) dengan border rgba(255,255,255,0.06) dan garis aksen atas 3px. */
    private static final class AccentStatCardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int RADIUS = 24;
        private final Color accentColor;

        AccentStatCardPanel(LayoutManager layout, Color accentColor) {
            super(layout);
            this.accentColor = accentColor;
            setOpaque(false);
            setBackground(CARD_BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(0, 0, 0, 55));
                g2.fill(new RoundRectangle2D.Float(0, 2, w, h - 2, RADIUS, RADIUS));

                RoundRectangle2D.Float cardShape = new RoundRectangle2D.Float(0, 0, w, h - 1, RADIUS, RADIUS);
                g2.setColor(getBackground());
                g2.fill(cardShape);

                Shape oldClip = g2.getClip();
                g2.clip(cardShape);
                g2.setColor(accentColor);
                g2.fillRect(0, 0, w, 3);
                g2.setClip(oldClip);

                g2.setColor(UiTheme.CARD_BORDER_ALPHA);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.0f, h - 2.0f, RADIUS, RADIUS));
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** Terapkan gabungan filter pencarian teks + filter tambahan (EXTRA_FILTER). */
    @SuppressWarnings("unchecked")
    static void refilter(JTable table) {
        if (!(table.getRowSorter() instanceof TableRowSorter<?>)) return;
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) table.getRowSorter();
        List<RowFilter<TableModel, Integer>> filters = new ArrayList<>();
        if (table.getClientProperty(SEARCH_FIELD) instanceof JTextField f && !f.getText().isBlank()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(f.getText().trim())));
        }
        if (table.getClientProperty(EXTRA_FILTER) instanceof RowFilter<?, ?> rf) {
            filters.add((RowFilter<TableModel, Integer>) rf);
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    static int nextId(DefaultTableModel m) {
        int max = 0;
        for (int r = 0; r < m.getRowCount(); r++) max = Math.max(max, (Integer) m.getValueAt(r, 0));
        return max + 1;
    }

    /** Hapus baris terpilih (dengan konfirmasi). Kolom 1 dipakai sebagai nama data. */
    static boolean deleteSelected(Component parent, JTable t, String what) {
        int v = t.getSelectedRow();
        if (v < 0) {
            JOptionPane.showMessageDialog(parent, "Pilih data " + what + " yang akan dihapus terlebih dahulu.",
                "Hapus Data", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        int r = t.convertRowIndexToModel(v);
        int ok = JOptionPane.showConfirmDialog(parent,
            "Hapus data " + what + " \"" + t.getModel().getValueAt(r, 1) + "\"?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return false;
        ((DefaultTableModel) t.getModel()).removeRow(r);
        return true;
    }
}
