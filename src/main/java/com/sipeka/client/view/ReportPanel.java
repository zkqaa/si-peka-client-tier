package com.sipeka.client.view;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static com.sipeka.client.view.UiKit.*;

/**
 * Modul 6 — Report / Laporan (PIC: Azka).
 * <ol>
 *   <li>Laporan Arus Kas — rekap kas per periode (khusus Bendahara &amp; Admin)</li>
 *   <li>Laporan Kompetisi — klasemen akhir &amp; status kelolosan playoffs</li>
 * </ol>
 * Saat ini memakai data sampel; ekspor PDF (OpenPDF) disiapkan untuk Tahap 7.
 */
public class ReportPanel extends JPanel {

    private static final String T_MLBB = "Polindra Esports League S1 (MLBB)";
    private static final String T_VALORANT = "Polindra Valorant Cup 2026";
    private static final int POIN_MENANG = 3;
    private static final int SLOT_PLAYOFFS = 4;

    /** {nama tim, singkatan, menang, kalah, game menang, game kalah} — liga round-robin BO3. */
    private static final Object[][] KLASEMEN_MLBB = {
        {"Polindra Phoenix", "PLX", 7, 0, 14, 2},
        {"Indramayu Garuda", "IDG", 5, 2, 11, 6},
        {"Polindra Wolves",  "PLW", 5, 2, 11, 5},
        {"TI Storm",         "TIS", 4, 3, 10, 8},
        {"Cyber Pantura",    "CYP", 3, 4,  8, 9},
        {"Delta Squad",      "DLT", 2, 5,  6, 11},
        {"Indramayu Cyber",  "IDC", 1, 6,  3, 12},
        {"Cimanuk Esports",  "CMK", 1, 6,  3, 13}
    };

    private static final Object[][] KLASEMEN_VALORANT = {
        {"Phantom Five",       "PH5", 5, 0, 10, 1},
        {"Vanguard ID",        "VGD", 4, 1,  9, 4},
        {"Radiant Polindra",   "RDP", 3, 2,  7, 5},
        {"Spike Rush TI",      "SRT", 2, 3,  6, 7},
        {"Ascend Squad",       "ASC", 1, 4,  3, 8},
        {"Headshot Indramayu", "HSI", 0, 5,  0, 10}
    };

    private final JLabel lblMasuk = statValue(), lblAdmin = statValue(), lblKeluar = statValue(), lblBersih = statValue();
    private final JLabel lblJmlTim = statValue(), lblJmlMatch = statValue(), lblJmlGame = statValue(), lblPemuncak = statValue();

    private final DefaultTableModel klasemenModel = model(
        new String[]{"Peringkat", "Nama Tim", "Singkatan", "Main", "Menang", "Kalah",
            "Game Menang", "Game Kalah", "Selisih Game", "Poin", "Status Fase"},
        new Class<?>[]{Integer.class, String.class, String.class, Integer.class, Integer.class, Integer.class,
            Integer.class, Integer.class, Integer.class, Integer.class, String.class});

    public ReportPanel() {
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[grow]"));
        setBackground(CONTENT_BG);

        JTabbedPane tabs = UiKit.tabs();
        tabs.addTab("Laporan Arus Kas", createArusKasTab());
        tabs.addTab("Laporan Kompetisi", createKompetisiTab());
        add(tabs, "grow");
    }

    // =====================================================================
    // TAB 1 — LAPORAN ARUS KAS
    // =====================================================================
    private JPanel createArusKasTab() {
        JPanel wrap = tabWrapper("[][][grow]");

        DefaultTableModel m = model(
            new String[]{"Tanggal & Waktu", "No. Transaksi", "Kategori", "Jenis", "Metode",
                "Kas Masuk", "Biaya Admin", "Kas Keluar", "Nominal Bersih", "Saldo Berjalan"},
            new Class<?>[]{String.class, String.class, String.class, String.class, String.class,
                Long.class, Long.class, Long.class, Long.class, Long.class});

        Set<String> kategoriSet = new LinkedHashSet<>();
        long saldo = 0;
        for (Object[] t : KasPanel.sampleTransaksi()) {
            long masuk = (Long) t[6], keluar = (Long) t[7], admin = (Long) t[8], bersih = (Long) t[9];
            saldo += bersih;
            m.addRow(new Object[]{t[2], t[1], t[3], masuk > 0 ? "MASUK" : "KELUAR", t[4],
                masuk, admin, keluar, bersih, saldo});
            kategoriSet.add((String) t[3]);
        }

        JTable table = table(m);
        render(table, centerRenderer(), 0);
        render(table, badgeRenderer(), 3);
        render(table, rupiahRenderer(false), 5, 6, 7);
        render(table, rupiahRenderer(true), 8, 9);
        widths(table, 125, 150, 145, 85, 125, 105, 95, 100, 115, 120);

        // --- Filter periode, jenis, kategori ---
        JTextField txtAwal = field("2026-11-01", "yyyy-MM-dd");
        JTextField txtAkhir = field("2026-12-31", "yyyy-MM-dd");
        JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Semua", "MASUK", "KELUAR"});
        List<String> kategoriItems = new ArrayList<>();
        kategoriItems.add("Semua Kategori");
        kategoriItems.addAll(kategoriSet);
        JComboBox<String> cbKategori = new JComboBox<>(kategoriItems.toArray(new String[0]));
        JButton btnTerapkan = button("Terapkan Filter", BLUE);
        JButton btnReset = button("Reset", null);

        JPanel filter = card("fillx, insets 14 18 14 18, gapx 8",
            "[][80:105]14[][80:105]14[][80:95]14[][120:180]16[][]push", "[]");
        filter.add(new JLabel("Periode:"));
        filter.add(txtAwal, "growx");
        filter.add(new JLabel("s.d."));
        filter.add(txtAkhir, "growx");
        filter.add(new JLabel("Jenis:"));
        filter.add(cbJenis, "growx");
        filter.add(new JLabel("Kategori:"));
        filter.add(cbKategori, "growx");
        filter.add(btnTerapkan);
        filter.add(btnReset);

        Runnable terapkan = () -> {
            String awal = txtAwal.getText().trim(), akhir = txtAkhir.getText().trim();
            if (!awal.matches("\\d{4}-\\d{2}-\\d{2}") || !akhir.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Format periode harus yyyy-MM-dd.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String jenis = (String) cbJenis.getSelectedItem();
            String kategori = cbKategori.getSelectedIndex() <= 0 ? null : (String) cbKategori.getSelectedItem();
            table.putClientProperty(EXTRA_FILTER, new RowFilter<TableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends TableModel, ? extends Integer> e) {
                    String tgl = ((String) e.getValue(0)).substring(0, 10);
                    return tgl.compareTo(awal) >= 0 && tgl.compareTo(akhir) <= 0
                        && ("Semua".equals(jenis) || jenis.equals(e.getValue(3)))
                        && (kategori == null || kategori.equals(e.getValue(2)));
                }
            });
            refilter(table);
        };
        btnTerapkan.addActionListener(e -> terapkan.run());
        btnReset.addActionListener(e -> {
            txtAwal.setText("2026-11-01");
            txtAkhir.setText("2026-12-31");
            cbJenis.setSelectedIndex(0);
            cbKategori.setSelectedIndex(0);
            terapkan.run();
        });

        // --- Kartu ringkasan (dihitung dari baris yang sedang tampil) ---
        JPanel summary = transparent("fillx, insets 0, gapx 14", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]");
        summary.add(statCard("Total Kas Masuk (Kotor)", lblMasuk, "Sesuai filter periode", GREEN));
        summary.add(statCard("Total Biaya Admin", lblAdmin, "Potongan metode pembayaran", AMBER));
        summary.add(statCard("Total Kas Keluar", lblKeluar, "Operasional & hadiah", RED));
        summary.add(statCard("Arus Kas Bersih", lblBersih, "Masuk − Admin − Keluar", BLUE));
        table.getRowSorter().addRowSorterListener(e -> refreshArusSummary(table));
        refreshArusSummary(table);

        JButton btnPdf = button("Ekspor PDF", RED);
        btnPdf.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Ekspor PDF Laporan Arus Kas (OpenPDF) disiapkan untuk Tahap 7.", "Ekspor PDF", JOptionPane.INFORMATION_MESSAGE));

        wrap.add(filter, "growx, wrap");
        wrap.add(summary, "growx, wrap");
        wrap.add(tableCard("Rekapitulasi Arus Kas Panitia",
            "Khusus Bendahara & Admin • Saldo berjalan dihitung kronologis dari seluruh transaksi", table, btnPdf), "grow");
        return wrap;
    }

    private void refreshArusSummary(JTable table) {
        long masuk = 0, admin = 0, keluar = 0, bersih = 0;
        TableModel m = table.getModel();
        for (int i = 0; i < table.getRowCount(); i++) {
            int r = table.convertRowIndexToModel(i);
            masuk += (Long) m.getValueAt(r, 5);
            admin += (Long) m.getValueAt(r, 6);
            keluar += (Long) m.getValueAt(r, 7);
            bersih += (Long) m.getValueAt(r, 8);
        }
        lblMasuk.setText(rupiah(masuk));
        lblAdmin.setText(rupiah(admin));
        lblKeluar.setText(rupiah(keluar));
        lblBersih.setText(rupiah(bersih));
        lblBersih.setForeground(bersih < 0 ? RED : TEXT_DARK);
    }

    // =====================================================================
    // TAB 2 — LAPORAN KOMPETISI
    // =====================================================================
    private JPanel createKompetisiTab() {
        JPanel wrap = tabWrapper("[][][grow]");

        JComboBox<String> cbTurnamen = new JComboBox<>(new String[]{T_MLBB, T_VALORANT});
        JPanel filter = card("fillx, insets 14 18 14 18, gapx 10", "[][260!]16[grow]", "[]");
        filter.add(new JLabel("Turnamen:"));
        filter.add(cbTurnamen, "growx");
        filter.add(label("Format: Liga Round-Robin BO3  •  Menang = " + POIN_MENANG + " poin, Kalah = 0  •  Top "
            + SLOT_PLAYOFFS + " lolos Playoffs", Font.PLAIN, 12, TEXT_MUTED));

        JPanel stats = transparent("fillx, insets 0, gapx 14", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]");
        stats.add(statCard("Jumlah Tim", lblJmlTim, "Tim lunas & terverifikasi", BLUE));
        stats.add(statCard("Total Pertandingan", lblJmlMatch, "Regular season selesai", PURPLE));
        stats.add(statCard("Total Game Dimainkan", lblJmlGame, "Akumulasi seri BO3", AMBER));
        stats.add(statCard("Pemuncak Klasemen", lblPemuncak, "Unggulan #1 Playoffs", GREEN));

        JTable table = table(klasemenModel);
        render(table, centerRenderer(), 0, 2, 3, 4, 5, 6, 7, 9);
        render(table, textRenderer(
            v -> (Integer) v > 0 ? "+" + v : String.valueOf(v),
            SwingConstants.CENTER,
            v -> (Integer) v > 0 ? GREEN : (Integer) v < 0 ? RED : TEXT_DARK), 8);
        render(table, badgeRenderer(), 10);
        widths(table, 75, 170, 80, 55, 65, 60, 100, 90, 100, 55, 135);

        cbTurnamen.addActionListener(e -> loadKlasemen((String) cbTurnamen.getSelectedItem()));
        lblPemuncak.setFont(lblPemuncak.getFont().deriveFont(18f));
        loadKlasemen(T_MLBB);

        JButton btnPdf = button("Ekspor PDF", BLUE);
        btnPdf.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Ekspor PDF Laporan Kompetisi \"" + cbTurnamen.getSelectedItem() + "\" (OpenPDF) disiapkan untuk Tahap 7.",
            "Ekspor PDF", JOptionPane.INFORMATION_MESSAGE));

        wrap.add(filter, "growx, wrap");
        wrap.add(stats, "growx, wrap");
        wrap.add(tableCard("Klasemen Akhir Regular Season",
            "Urutan: Poin → Selisih Game → Game Menang • Status kelolosan fase Playoffs", table, btnPdf), "grow");
        return wrap;
    }

    /** Hitung main, selisih game, poin, peringkat &amp; status dari data mentah klasemen. */
    private void loadKlasemen(String turnamen) {
        Object[][] src = T_VALORANT.equals(turnamen) ? KLASEMEN_VALORANT : KLASEMEN_MLBB;
        List<Object[]> rows = new ArrayList<>();
        int totalMatch = 0, totalGame = 0;
        for (Object[] s : src) {
            int w = (Integer) s[2], l = (Integer) s[3], gw = (Integer) s[4], gl = (Integer) s[5];
            rows.add(new Object[]{0, s[0], s[1], w + l, w, l, gw, gl, gw - gl, w * POIN_MENANG, ""});
            totalMatch += w;
            totalGame += gw;
        }
        rows.sort((a, b) -> {
            int c = Integer.compare((Integer) b[9], (Integer) a[9]);
            if (c == 0) c = Integer.compare((Integer) b[8], (Integer) a[8]);
            if (c == 0) c = Integer.compare((Integer) b[6], (Integer) a[6]);
            return c;
        });

        klasemenModel.setRowCount(0);
        for (int i = 0; i < rows.size(); i++) {
            Object[] r = rows.get(i);
            r[0] = i + 1;
            r[10] = i < SLOT_PLAYOFFS ? "LOLOS PLAYOFFS" : "ELIMINASI";
            klasemenModel.addRow(r);
        }

        lblJmlTim.setText(rows.size() + " Tim");
        lblJmlMatch.setText(totalMatch + " Match");
        lblJmlGame.setText(totalGame + " Game");
        lblPemuncak.setText(rows.get(0)[1] + " (" + rows.get(0)[9] + " poin)");
    }
}
