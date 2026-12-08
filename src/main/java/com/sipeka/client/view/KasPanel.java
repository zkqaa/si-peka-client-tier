package com.sipeka.client.view;

<<<<<<< HEAD
import com.sipeka.client.controller.KasController;
import com.sipeka.client.model.KasTransaksi;
import com.sipeka.client.model.KategoriKas;
import com.sipeka.client.model.MetodePembayaran;
import com.sipeka.client.model.ValidasiPembayaran;
=======
import com.sipeka.client.util.Session;
>>>>>>> feature/azka-ui-kas-final
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
<<<<<<< HEAD
import java.util.List;
import java.util.Map;
=======
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
>>>>>>> feature/azka-ui-kas-final

import static com.sipeka.client.view.UiKit.*;

/**
<<<<<<< HEAD
 * Modul 5 — View Transaksi &amp; Kas (PIC: Azka).
 * <p>
 * Pure View (MVC): hanya membangun komponen Swing untuk 4 tab
 * (Metode Pembayaran, Kategori Kas, Validasi Pembayaran, Kas Transaksi).
 * Seluruh pemanggilan API, SwingWorker, validasi form, dan event listener
 * dikelola oleh {@link KasController}.
 */
public class KasPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final long CONTOH_NOMINAL = 150_000;

    // ===== Table Models & Tables =====
    private final DefaultTableModel metodeModel = model(
            new String[]{"ID", "Nama Metode", "Beban Admin (%)", "Simulasi Biaya per Rp 150.000", "Status"},
            new Class<?>[]{Integer.class, String.class, Double.class, Long.class, String.class});
    private final DefaultTableModel kategoriModel = model(
            new String[]{"ID", "Nama Kategori", "Jenis", "Keterangan", "Jumlah Transaksi"},
            new Class<?>[]{Integer.class, String.class, String.class, String.class, Integer.class});
    private final DefaultTableModel validasiModel = model(
            new String[]{"ID", "No. Pembayaran", "Nama Tim", "Cabang", "Metode", "Tanggal Bayar", "Nominal", "Status", "Validator"},
            new Class<?>[]{Integer.class, String.class, String.class, String.class, String.class, String.class, Long.class, String.class, String.class});
    private final DefaultTableModel kasModel = model(
            new String[]{"ID", "No. Transaksi", "Tanggal & Waktu", "Kategori", "Metode",
                    "Keterangan", "Kas Masuk", "Kas Keluar", "Biaya Admin", "Nominal Bersih"},
            new Class<?>[]{Integer.class, String.class, String.class, String.class, String.class,
                    String.class, Long.class, Long.class, Long.class, Long.class});

    private JTable metodeTable;
    private JTable kategoriTable;
    private JTable validasiTable;
    private JTable kasTable;

    // ===== Komponen Tab 1: Metode Pembayaran =====
    private final JTextField txtMetodeNama = field("", "Contoh: Virtual Account BNI");
    private final JSpinner spMetodePersen = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10.0, 0.05));
    private final JComboBox<String> cbMetodeStatus = new JComboBox<>(new String[]{"AKTIF", "NONAKTIF"});
    private final JButton btnTambahMetode = button("Tambah", BLUE);
    private final JButton btnHapusMetode = button("Hapus", null);

    // ===== Komponen Tab 2: Kategori Kas =====
    private final JTextField txtKategoriNama = field("", "Contoh: Merchandise");
    private final JComboBox<String> cbKategoriJenis = new JComboBox<>(new String[]{"MASUK", "KELUAR"});
    private final JTextField txtKategoriKet = field("", "Keterangan singkat kategori");
    private final JButton btnTambahKategori = button("Tambah", BLUE);
    private final JButton btnHapusKategori = button("Hapus", null);

    // ===== Komponen Tab 3: Validasi Pembayaran =====
    private final JLabel lblValTotal = statValue();
    private final JLabel lblValOk = statValue();
    private final JLabel lblValWait = statValue();
    private final JLabel lblValReject = statValue();
    private final JButton btnValidasi = button("Validasi Pembayaran", GREEN);
    private final JButton btnTolak = button("Tolak", RED);

    // ===== Komponen Tab 4: Kas Transaksi =====
    private final JLabel lblKasMasuk = statValue();
    private final JLabel lblKasKeluar = statValue();
    private final JLabel lblKasSaldo = statValue();
    private final JTextField txtKasTanggal = field(LocalDate.now().toString(), "yyyy-MM-dd");
    private final JComboBox<String> cbKasKategori = new JComboBox<>();
    private final JComboBox<String> cbKasMetode = new JComboBox<>();
    private final JTextField txtKasKet = field("", "Contoh: Registrasi tim Delta Squad (MLBB)");
    private final JTextField txtKasNominal = field("", "150000");
    private final JButton btnSimpanKas = button("Simpan Transaksi", GREEN);
    private final JButton btnHapusKas = button("Hapus", null);

    private final transient KasController controller;

    public KasPanel() {
        initializeUI();
        this.controller = new KasController(this);
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[grow]"));
        setBackground(CONTENT_BG);

=======
 * Modul 5 — Transaksi &amp; Kas (PIC: Azka).
 * <p>
 * Berisi 4 sub-modul dalam tab:
 * <ol>
 *   <li>Metode Pembayaran — master metode + beban admin (%)</li>
 *   <li>Kategori Kas — master kategori pemasukan / pengeluaran</li>
 *   <li>Validasi Pembayaran — validasi bukti bayar registrasi tim (otomatis LUNAS + kas masuk)</li>
 *   <li>Kas Transaksi — buku kas panitia (kas masuk, kas keluar, biaya admin, nominal bersih)</li>
 * </ol>
 * Saat ini memakai data sampel (offline). Pada tahap integrasi, data diganti
 * dengan pemanggilan REST API Application-Tier (PHP).
 */
public class KasPanel extends JPanel {

    // ===== Nama metode & kategori (dipakai juga oleh ReportPanel) =====
    static final String M_TUNAI    = "Tunai (Cash)";
    static final String M_QRIS     = "QRIS";
    static final String M_TRANSFER = "Transfer Bank";
    static final String M_EWALLET  = "E-Wallet (DANA/GoPay)";

    static final String K_SALDO       = "Saldo Awal Kas";
    static final String K_REGISTRASI  = "Registrasi Tim";
    static final String K_SPONSOR     = "Sponsorship & Donasi";
    static final String K_HADIAH      = "Prize Pool & Hadiah";
    static final String K_OPERASIONAL = "Operasional & Produksi";

    private static final long CONTOH_NOMINAL = 150_000;

    /** {id, nama metode, beban admin %, status} */
    private static final Object[][] SAMPLE_METODE = {
        {1, M_TUNAI,              0.00, "AKTIF"},
        {2, M_QRIS,               0.70, "AKTIF"},
        {3, M_TRANSFER,           0.00, "AKTIF"},
        {4, M_EWALLET,            1.50, "AKTIF"},
        {5, "Kartu Kredit (EDC)", 2.00, "NONAKTIF"}
    };

    /** {id, nama kategori, jenis, keterangan} */
    private static final Object[][] SAMPLE_KATEGORI = {
        {1, K_SALDO,       "MASUK",  "Modal kas awal kepanitiaan UKM Esports"},
        {2, K_REGISTRASI,  "MASUK",  "Biaya pendaftaran tim peserta turnamen"},
        {3, K_SPONSOR,     "MASUK",  "Dana sponsor acara & donasi alumni"},
        {4, K_HADIAH,      "KELUAR", "Trofi, medali, dan hadiah juara"},
        {5, K_OPERASIONAL, "KELUAR", "Konsumsi, kabel LAN, sewa alat streaming"}
    };

    /** {id, no pembayaran, nama tim, cabang, metode, tanggal bayar, nominal, status, validator} */
    private static final Object[][] SAMPLE_VALIDASI = {
        {1,  "PAY-20261105-001", "Polindra Phoenix", "MLBB",     M_QRIS,     "2026-11-05", 150_000L, "TERVALIDASI", "Bendahara"},
        {2,  "PAY-20261105-002", "Indramayu Garuda", "MLBB",     M_TRANSFER, "2026-11-05", 150_000L, "TERVALIDASI", "Bendahara"},
        {3,  "PAY-20261106-003", "Cyber Pantura",    "MLBB",     M_TUNAI,    "2026-11-06", 150_000L, "TERVALIDASI", "Bendahara"},
        {4,  "PAY-20261107-004", "Polindra Wolves",  "MLBB",     M_EWALLET,  "2026-11-07", 150_000L, "TERVALIDASI", "Bendahara"},
        {5,  "PAY-20261108-005", "TI Storm",         "MLBB",     M_QRIS,     "2026-11-08", 150_000L, "TERVALIDASI", "Bendahara"},
        {6,  "PAY-20261109-006", "Delta Squad",      "MLBB",     M_TRANSFER, "2026-11-09", 150_000L, "TERVALIDASI", "Bendahara"},
        {7,  "PAY-20261115-007", "Phantom Five",     "Valorant", M_QRIS,     "2026-11-15", 100_000L, "TERVALIDASI", "Bendahara"},
        {8,  "PAY-20261206-008", "Indramayu Cyber",  "MLBB",     M_TRANSFER, "2026-12-06", 150_000L, "MENUNGGU",    "-"},
        {9,  "PAY-20261206-009", "Cimanuk Esports",  "MLBB",     M_QRIS,     "2026-12-06", 150_000L, "MENUNGGU",    "-"},
        {10, "PAY-20261207-010", "Vanguard ID",      "Valorant", M_EWALLET,  "2026-12-07", 100_000L, "DITOLAK",     "Bendahara"}
    };

    static final String[] KAS_COLS = {"ID", "No. Transaksi", "Tanggal & Waktu", "Kategori", "Metode",
        "Keterangan", "Kas Masuk", "Kas Keluar", "Biaya Admin", "Nominal Bersih"};
    static final Class<?>[] KAS_TYPES = {Integer.class, String.class, String.class, String.class, String.class,
        String.class, Long.class, Long.class, Long.class, Long.class};

    /** Data sampel buku kas (dipakai juga oleh Laporan Arus Kas di ReportPanel). */
    static List<Object[]> sampleTransaksi() {
        List<Object[]> l = new ArrayList<>();
        l.add(trx(1,  "KAS-IN-20261101-001",  "2026-11-01 08:00", K_SALDO,       M_TRANSFER, "Saldo awal kas panitia UKM Esports",          1_500_000, 0));
        l.add(trx(2,  "KAS-IN-20261105-002",  "2026-11-05 10:15", K_REGISTRASI,  M_QRIS,     "Registrasi tim Polindra Phoenix (MLBB)",       150_000, 0));
        l.add(trx(3,  "KAS-IN-20261105-003",  "2026-11-05 13:40", K_REGISTRASI,  M_TRANSFER, "Registrasi tim Indramayu Garuda (MLBB)",       150_000, 0));
        l.add(trx(4,  "KAS-IN-20261106-004",  "2026-11-06 09:20", K_REGISTRASI,  M_TUNAI,    "Registrasi tim Cyber Pantura (MLBB)",          150_000, 0));
        l.add(trx(5,  "KAS-IN-20261107-005",  "2026-11-07 15:05", K_REGISTRASI,  M_EWALLET,  "Registrasi tim Polindra Wolves (MLBB)",        150_000, 0));
        l.add(trx(6,  "KAS-IN-20261108-006",  "2026-11-08 11:30", K_REGISTRASI,  M_QRIS,     "Registrasi tim TI Storm (MLBB)",               150_000, 0));
        l.add(trx(7,  "KAS-IN-20261109-007",  "2026-11-09 16:45", K_REGISTRASI,  M_TRANSFER, "Registrasi tim Delta Squad (MLBB)",            150_000, 0));
        l.add(trx(8,  "KAS-IN-20261110-008",  "2026-11-10 10:00", K_SPONSOR,     M_TRANSFER, "Sponsorship Kedai Kopi Pantura",             1_000_000, 0));
        l.add(trx(9,  "KAS-OUT-20261112-001", "2026-11-12 14:00", K_OPERASIONAL, M_TUNAI,    "Sewa kabel LAN & konsumsi technical meeting",        0, 350_000));
        l.add(trx(10, "KAS-IN-20261115-009",  "2026-11-15 19:10", K_REGISTRASI,  M_QRIS,     "Registrasi tim Phantom Five (Valorant)",       100_000, 0));
        l.add(trx(11, "KAS-IN-20261120-010",  "2026-11-20 09:30", K_SPONSOR,     M_TRANSFER, "Donasi alumni Teknik Informatika",             500_000, 0));
        l.add(trx(12, "KAS-OUT-20261128-002", "2026-11-28 13:15", K_OPERASIONAL, M_TRANSFER, "Sewa capture card & lisensi streaming",              0, 250_000));
        l.add(trx(13, "KAS-OUT-20261205-003", "2026-12-05 10:00", K_HADIAH,      M_TUNAI,    "Pengadaan trofi & medali juara",                     0, 400_000));
        return l;
    }

    private static Object[] trx(int id, String no, String waktu, String kategori, String metode, String ket,
                                long masuk, long keluar) {
        return trx(id, no, waktu, kategori, metode, ket, masuk, keluar, samplePersen(metode));
    }

    /** Biaya admin = kas masuk × beban admin metode; nominal bersih = masuk − admin − keluar. */
    static Object[] trx(int id, String no, String waktu, String kategori, String metode, String ket,
                        long masuk, long keluar, double persenAdmin) {
        long admin = masuk > 0 ? Math.round(masuk * persenAdmin / 100.0) : 0;
        return new Object[]{id, no, waktu, kategori, metode, ket, masuk, keluar, admin, masuk - admin - keluar};
    }

    private static double samplePersen(String metode) {
        for (Object[] m : SAMPLE_METODE) if (m[1].equals(metode)) return (Double) m[2];
        return 0;
    }

    // ===== State panel =====
    private final DefaultTableModel metodeModel = model(
        new String[]{"ID", "Nama Metode", "Beban Admin (%)", "Simulasi Biaya per Rp 150.000", "Status"},
        new Class<?>[]{Integer.class, String.class, Double.class, Long.class, String.class});
    private final DefaultTableModel kategoriModel = model(
        new String[]{"ID", "Nama Kategori", "Jenis", "Keterangan", "Jumlah Transaksi"},
        new Class<?>[]{Integer.class, String.class, String.class, String.class, Integer.class});
    private final DefaultTableModel validasiModel = model(
        new String[]{"ID", "No. Pembayaran", "Nama Tim", "Cabang", "Metode", "Tanggal Bayar", "Nominal", "Status", "Validator"},
        new Class<?>[]{Integer.class, String.class, String.class, String.class, String.class, String.class, Long.class, String.class, String.class});
    private final DefaultTableModel kasModel = model(KAS_COLS, KAS_TYPES);

    private final JLabel lblValTotal = statValue(), lblValOk = statValue(), lblValWait = statValue(), lblValReject = statValue();
    private final JLabel lblKasMasuk = statValue(), lblKasKeluar = statValue(), lblKasSaldo = statValue();

    public KasPanel() {
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[grow]"));
        setBackground(CONTENT_BG);

        for (Object[] m : SAMPLE_METODE) metodeModel.addRow(metodeRow((Integer) m[0], (String) m[1], (Double) m[2], (String) m[3]));
        for (Object[] t : sampleTransaksi()) kasModel.addRow(t);
        for (Object[] k : SAMPLE_KATEGORI) kategoriModel.addRow(new Object[]{k[0], k[1], k[2], k[3], 0});
        for (Object[] v : SAMPLE_VALIDASI) validasiModel.addRow(v.clone());

>>>>>>> feature/azka-ui-kas-final
        JTabbedPane tabs = UiKit.tabs();
        tabs.addTab("Metode Pembayaran", createMetodeTab());
        tabs.addTab("Kategori Kas", createKategoriTab());
        tabs.addTab("Validasi Pembayaran", createValidasiTab());
        tabs.addTab("Kas Transaksi", createKasTransaksiTab());
        add(tabs, "grow");
<<<<<<< HEAD
    }

    private JPanel createMetodeTab() {
        JPanel wrap = tabWrapper("[][grow]");
        spMetodePersen.setEditor(new JSpinner.NumberEditor(spMetodePersen, "0.00"));

        JPanel form = card("fillx, insets 14 18 14 18, gapx 10", "[][grow][][90!][][110!]16[][]", "[]");
        form.add(new JLabel("Nama Metode:"));
        form.add(txtMetodeNama, "growx");
        form.add(new JLabel("Beban Admin (%):"));
        form.add(spMetodePersen, "growx");
        form.add(new JLabel("Status:"));
        form.add(cbMetodeStatus, "growx");
        form.add(btnTambahMetode);
        form.add(btnHapusMetode);

        metodeTable = table(metodeModel);
        render(metodeTable, centerRenderer(), 0);
        render(metodeTable, textRenderer(v -> persen(((Number) v).doubleValue()), SwingConstants.CENTER, null), 2);
        render(metodeTable, rupiahRenderer(false), 3);
        render(metodeTable, badgeRenderer(), 4);
        widths(metodeTable, 50, 260, 130, 220, 110);

        wrap.add(form, "growx, wrap");
        wrap.add(tableCard("Daftar Metode Pembayaran",
                "Beban admin (%) otomatis dipotong dari setiap kas masuk sesuai metode yang dipilih", metodeTable), "grow");
        return wrap;
    }

    private JPanel createKategoriTab() {
        JPanel wrap = tabWrapper("[][grow]");

        JPanel form = card("fillx, insets 14 18 14 18, gapx 10", "[][grow][][100!][][grow]16[][]", "[]");
        form.add(new JLabel("Nama Kategori:"));
        form.add(txtKategoriNama, "growx");
        form.add(new JLabel("Jenis:"));
        form.add(cbKategoriJenis, "growx");
        form.add(new JLabel("Keterangan:"));
        form.add(txtKategoriKet, "growx");
        form.add(btnTambahKategori);
        form.add(btnHapusKategori);

        kategoriTable = table(kategoriModel);
        render(kategoriTable, centerRenderer(), 0, 4);
        render(kategoriTable, badgeRenderer(), 2);
        widths(kategoriTable, 50, 210, 100, 340, 130);

        wrap.add(form, "growx, wrap");
        wrap.add(tableCard("Daftar Kategori Kas",
                "Jenis MASUK menambah saldo, jenis KELUAR mengurangi saldo kas panitia", kategoriTable), "grow");
        return wrap;
    }

=======

        refreshAfterKasChange();
        refreshValidasiStats();
    }

    // =====================================================================
    // TAB 1 — METODE PEMBAYARAN
    // =====================================================================
    private JPanel createMetodeTab() {
        JPanel wrap = tabWrapper("[][grow]");

        JTextField txtNama = field("", "Contoh: Virtual Account BNI");
        JSpinner spPersen = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10.0, 0.05));
        spPersen.setEditor(new JSpinner.NumberEditor(spPersen, "0.00"));
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"AKTIF", "NONAKTIF"});
        JButton btnTambah = button("Tambah", BLUE);
        JButton btnHapus = button("Hapus", null);

        JPanel form = card("fillx, insets 14 18 14 18, gapx 10", "[][grow][][90!][][110!]16[][]", "[]");
        form.add(new JLabel("Nama Metode:"));
        form.add(txtNama, "growx");
        form.add(new JLabel("Beban Admin (%):"));
        form.add(spPersen, "growx");
        form.add(new JLabel("Status:"));
        form.add(cbStatus, "growx");
        form.add(btnTambah);
        form.add(btnHapus);

        JTable table = table(metodeModel);
        render(table, centerRenderer(), 0);
        render(table, textRenderer(v -> persen(((Number) v).doubleValue()), SwingConstants.CENTER, null), 2);
        render(table, rupiahRenderer(false), 3);
        render(table, badgeRenderer(), 4);
        widths(table, 50, 260, 130, 220, 110);

        btnTambah.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) { warn("Nama metode pembayaran wajib diisi."); return; }
            double persen = ((Number) spPersen.getValue()).doubleValue();
            metodeModel.addRow(metodeRow(nextId(metodeModel), nama, persen, (String) cbStatus.getSelectedItem()));
            txtNama.setText("");
            spPersen.setValue(0.0);
        });
        btnHapus.addActionListener(e -> {
            int v = table.getSelectedRow();
            if (v >= 0 && countUsage(4, (String) metodeModel.getValueAt(table.convertRowIndexToModel(v), 1)) > 0) {
                warn("Metode ini sudah dipakai pada transaksi kas sehingga tidak dapat dihapus.\nUbah status menjadi NONAKTIF.");
                return;
            }
            deleteSelected(this, table, "metode pembayaran");
        });

        wrap.add(form, "growx, wrap");
        wrap.add(tableCard("Daftar Metode Pembayaran",
            "Beban admin (%) otomatis dipotong dari setiap kas masuk sesuai metode yang dipilih", table), "grow");
        return wrap;
    }

    private static Object[] metodeRow(int id, String nama, double persen, String status) {
        return new Object[]{id, nama, persen, Math.round(CONTOH_NOMINAL * persen / 100.0), status};
    }

    // =====================================================================
    // TAB 2 — KATEGORI KAS
    // =====================================================================
    private JPanel createKategoriTab() {
        JPanel wrap = tabWrapper("[][grow]");

        JTextField txtNama = field("", "Contoh: Merchandise");
        JComboBox<String> cbJenis = new JComboBox<>(new String[]{"MASUK", "KELUAR"});
        JTextField txtKet = field("", "Keterangan singkat kategori");
        JButton btnTambah = button("Tambah", BLUE);
        JButton btnHapus = button("Hapus", null);

        JPanel form = card("fillx, insets 14 18 14 18, gapx 10", "[][grow][][100!][][grow]16[][]", "[]");
        form.add(new JLabel("Nama Kategori:"));
        form.add(txtNama, "growx");
        form.add(new JLabel("Jenis:"));
        form.add(cbJenis, "growx");
        form.add(new JLabel("Keterangan:"));
        form.add(txtKet, "growx");
        form.add(btnTambah);
        form.add(btnHapus);

        JTable table = table(kategoriModel);
        render(table, centerRenderer(), 0, 4);
        render(table, badgeRenderer(), 2);
        widths(table, 50, 210, 100, 340, 130);

        btnTambah.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) { warn("Nama kategori wajib diisi."); return; }
            kategoriModel.addRow(new Object[]{nextId(kategoriModel), nama, cbJenis.getSelectedItem(),
                txtKet.getText().trim().isEmpty() ? "-" : txtKet.getText().trim(), 0});
            txtNama.setText("");
            txtKet.setText("");
        });
        btnHapus.addActionListener(e -> {
            int v = table.getSelectedRow();
            if (v >= 0 && (Integer) kategoriModel.getValueAt(table.convertRowIndexToModel(v), 4) > 0) {
                warn("Kategori ini masih memiliki transaksi kas sehingga tidak dapat dihapus.");
                return;
            }
            deleteSelected(this, table, "kategori kas");
        });

        wrap.add(form, "growx, wrap");
        wrap.add(tableCard("Daftar Kategori Kas",
            "Jenis MASUK menambah saldo, jenis KELUAR mengurangi saldo kas panitia", table), "grow");
        return wrap;
    }

    // =====================================================================
    // TAB 3 — VALIDASI PEMBAYARAN
    // =====================================================================
>>>>>>> feature/azka-ui-kas-final
    private JPanel createValidasiTab() {
        JPanel wrap = tabWrapper("[][][grow]");

        JPanel stats = transparent("fillx, insets 0, gapx 14", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]");
        stats.add(statCard("Total Pengajuan", lblValTotal, "Bukti pembayaran registrasi", BLUE));
        stats.add(statCard("Tervalidasi", lblValOk, "Status tim otomatis LUNAS", GREEN));
        stats.add(statCard("Menunggu Validasi", lblValWait, "Perlu dicek bendahara", AMBER));
        stats.add(statCard("Ditolak", lblValReject, "Bukti bayar tidak valid", RED));

<<<<<<< HEAD
        validasiTable = table(validasiModel);
        render(validasiTable, centerRenderer(), 0, 3, 5);
        render(validasiTable, rupiahRenderer(false), 6);
        render(validasiTable, badgeRenderer(), 7);
        widths(validasiTable, 45, 150, 160, 80, 150, 110, 110, 125, 100);

        JPanel action = card("fillx, insets 12 18 12 18, gapx 10", "[grow][][]", "[]");
        action.add(label("Pilih baris PENDING/MENUNGGU lalu klik Validasi: tim otomatis LUNAS & kas masuk tercatat.",
                Font.PLAIN, 12, TEXT_MUTED), "growx, wmin 0");
=======
        JTable table = table(validasiModel);
        render(table, centerRenderer(), 0, 3, 5);
        render(table, rupiahRenderer(false), 6);
        render(table, badgeRenderer(), 7);
        widths(table, 45, 150, 160, 80, 150, 110, 110, 125, 100);

        JButton btnValidasi = button("Validasi Pembayaran", GREEN);
        JButton btnTolak = button("Tolak", RED);
        btnValidasi.addActionListener(e -> prosesValidasi(table, true));
        btnTolak.addActionListener(e -> prosesValidasi(table, false));

        JPanel action = card("fillx, insets 12 18 12 18, gapx 10", "[grow][][]", "[]");
        action.add(label("Pilih baris MENUNGGU lalu klik Validasi: tim otomatis LUNAS & kas masuk tercatat.",
            Font.PLAIN, 12, TEXT_MUTED), "growx, wmin 0");
>>>>>>> feature/azka-ui-kas-final
        action.add(btnValidasi);
        action.add(btnTolak);

        wrap.add(stats, "growx, wrap");
        wrap.add(action, "growx, wrap");
        wrap.add(tableCard("Daftar Validasi Pembayaran",
<<<<<<< HEAD
                "Biaya registrasi: MLBB Rp 150.000 • Valorant Rp 200.000 per tim", validasiTable), "grow");
        return wrap;
    }

=======
            "Biaya registrasi: MLBB Rp 150.000 • Valorant Rp 100.000 per tim", table), "grow");
        return wrap;
    }

    private void prosesValidasi(JTable table, boolean setujui) {
        int v = table.getSelectedRow();
        if (v < 0) { warn("Pilih data pembayaran terlebih dahulu."); return; }
        int r = table.convertRowIndexToModel(v);
        if (!"MENUNGGU".equals(validasiModel.getValueAt(r, 7))) {
            warn("Hanya pembayaran berstatus MENUNGGU yang dapat diproses.");
            return;
        }
        String noBayar = (String) validasiModel.getValueAt(r, 1);
        String tim = (String) validasiModel.getValueAt(r, 2);
        String validator = Session.getNama() != null ? Session.getNama() : "Bendahara";

        if (!setujui) {
            int ok = JOptionPane.showConfirmDialog(this, "Tolak pembayaran " + noBayar + " (" + tim + ")?",
                "Konfirmasi Penolakan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
            validasiModel.setValueAt("DITOLAK", r, 7);
            validasiModel.setValueAt(validator, r, 8);
            refreshValidasiStats();
            return;
        }

        validasiModel.setValueAt("TERVALIDASI", r, 7);
        validasiModel.setValueAt(validator, r, 8);

        // Aturan bisnis: pembayaran tervalidasi => tim LUNAS + kas masuk otomatis
        String metode = (String) validasiModel.getValueAt(r, 4);
        long nominal = (Long) validasiModel.getValueAt(r, 6);
        String tanggal = LocalDate.now().toString();
        String noKas = generateNoTransaksi(true, tanggal);
        kasModel.addRow(trx(nextId(kasModel), noKas, tanggal + " " + jamSekarang(), K_REGISTRASI, metode,
            "Registrasi tim " + tim + " (" + validasiModel.getValueAt(r, 3) + ")", nominal, 0, persenAdmin(metode)));

        refreshValidasiStats();
        refreshAfterKasChange();
        JOptionPane.showMessageDialog(this,
            "Pembayaran " + noBayar + " berhasil divalidasi.\n"
                + "• Status tim " + tim + " → LUNAS\n"
                + "• Kas masuk " + noKas + " tercatat otomatis (" + rupiah(nominal) + ")",
            "Validasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshValidasiStats() {
        int ok = 0, wait = 0, reject = 0;
        for (int r = 0; r < validasiModel.getRowCount(); r++) {
            switch ((String) validasiModel.getValueAt(r, 7)) {
                case "TERVALIDASI" -> ok++;
                case "MENUNGGU" -> wait++;
                case "DITOLAK" -> reject++;
                default -> { }
            }
        }
        lblValTotal.setText(validasiModel.getRowCount() + " Pengajuan");
        lblValOk.setText(ok + " Tim");
        lblValWait.setText(wait + " Tim");
        lblValReject.setText(reject + " Tim");
    }

    // =====================================================================
    // TAB 4 — KAS TRANSAKSI
    // =====================================================================
>>>>>>> feature/azka-ui-kas-final
    private JPanel createKasTransaksiTab() {
        JPanel wrap = tabWrapper("[][][grow]");

        JPanel stats = transparent("fillx, insets 0, gapx 14", "[grow,fill][grow,fill][grow,fill]", "[]");
        stats.add(statCard("Total Kas Masuk", lblKasMasuk, "Registrasi, sponsorship & saldo awal", GREEN));
        stats.add(statCard("Total Kas Keluar + Biaya Admin", lblKasKeluar, "Operasional, hadiah & potongan admin", RED));
        stats.add(statCard("Saldo Kas Bersih", lblKasSaldo, "Khusus panitia (akses kas)", BLUE));

<<<<<<< HEAD
        JPanel form = card("fillx, insets 14 18 14 18, gapx 10, gapy 10", "[][grow][][grow][][grow]", "[][]");
        form.add(new JLabel("Tanggal:"));
        form.add(txtKasTanggal, "growx");
        form.add(new JLabel("Kategori:"));
        form.add(cbKasKategori, "growx");
        form.add(new JLabel("Metode:"));
        form.add(cbKasMetode, "growx, wrap");
        form.add(new JLabel("Keterangan:"));
        form.add(txtKasKet, "span 3, growx");
        form.add(new JLabel("Nominal (Rp):"));
        form.add(txtKasNominal, "growx, split 3");
        form.add(btnSimpanKas);
        form.add(btnHapusKas);

        kasTable = table(kasModel);
        render(kasTable, centerRenderer(), 0, 2);
        render(kasTable, rupiahRenderer(false), 6, 7, 8);
        render(kasTable, rupiahRenderer(true), 9);
        widths(kasTable, 40, 170, 135, 160, 150, 290, 110, 105, 100, 120);
=======
        JTextField txtTanggal = field(LocalDate.now().toString(), "yyyy-MM-dd");
        JComboBox<String> cbKategori = new JComboBox<>();
        JComboBox<String> cbMetode = new JComboBox<>();
        JTextField txtKet = field("", "Contoh: Registrasi tim Delta Squad (MLBB)");
        JTextField txtNominal = field("", "150000");
        JButton btnSimpan = button("Simpan Transaksi", GREEN);
        JButton btnHapus = button("Hapus", null);

        Runnable isiKategori = () -> fillCombo(cbKategori, kategoriModel, false);
        Runnable isiMetode = () -> fillCombo(cbMetode, metodeModel, true);
        isiKategori.run();
        isiMetode.run();
        kategoriModel.addTableModelListener(e -> isiKategori.run());
        metodeModel.addTableModelListener(e -> isiMetode.run());

        JPanel form = card("fillx, insets 14 18 14 18, gapx 10, gapy 10", "[][grow][][grow][][grow]", "[][]");
        form.add(new JLabel("Tanggal:"));
        form.add(txtTanggal, "growx");
        form.add(new JLabel("Kategori:"));
        form.add(cbKategori, "growx");
        form.add(new JLabel("Metode:"));
        form.add(cbMetode, "growx, wrap");
        form.add(new JLabel("Keterangan:"));
        form.add(txtKet, "span 3, growx");
        form.add(new JLabel("Nominal (Rp):"));
        form.add(txtNominal, "growx, split 3");
        form.add(btnSimpan);
        form.add(btnHapus);

        JTable table = table(kasModel);
        render(table, centerRenderer(), 0, 2);
        render(table, rupiahRenderer(false), 6, 7, 8);
        render(table, rupiahRenderer(true), 9);
        widths(table, 40, 170, 135, 160, 150, 290, 110, 105, 100, 120);

        btnSimpan.addActionListener(e -> {
            String tanggal = txtTanggal.getText().trim();
            String kategori = (String) cbKategori.getSelectedItem();
            String metode = (String) cbMetode.getSelectedItem();
            String ket = txtKet.getText().trim();
            long nominal = parseRupiah(txtNominal.getText());
            if (!tanggal.matches("\\d{4}-\\d{2}-\\d{2}")) { warn("Format tanggal harus yyyy-MM-dd."); return; }
            if (kategori == null || metode == null) { warn("Kategori dan metode wajib dipilih."); return; }
            if (ket.isEmpty()) { warn("Keterangan transaksi wajib diisi."); return; }
            if (nominal <= 0) { warn("Nominal harus lebih dari 0."); return; }

            boolean masuk = "MASUK".equals(jenisKategori(kategori));
            String no = generateNoTransaksi(masuk, tanggal);
            kasModel.addRow(trx(nextId(kasModel), no, tanggal + " " + jamSekarang(), kategori, metode, ket,
                masuk ? nominal : 0, masuk ? 0 : nominal, persenAdmin(metode)));
            refreshAfterKasChange();
            txtKet.setText("");
            txtNominal.setText("");
            JOptionPane.showMessageDialog(this, "Transaksi " + no + " berhasil disimpan.",
                "Kas Transaksi", JOptionPane.INFORMATION_MESSAGE);
        });
        btnHapus.addActionListener(e -> {
            if (deleteSelected(this, table, "transaksi kas")) refreshAfterKasChange();
        });
>>>>>>> feature/azka-ui-kas-final

        wrap.add(stats, "growx, wrap");
        wrap.add(form, "growx, wrap");
        wrap.add(tableCard("Buku Kas Transaksi",
<<<<<<< HEAD
                "Nominal Bersih = Kas Masuk − Biaya Admin − Kas Keluar", kasTable), "grow");
        return wrap;
    }

    // ===== Delegasi reload untuk pemanggil luar (MainFrame / Realtime) =====

    public void reload() {
        controller.reload();
    }

    public KasController getController() {
        return controller;
    }

    // ===== Pembaruan tampilan (dipanggil oleh KasController di EDT) =====

    public void setMetodeRows(List<MetodePembayaran> items) {
        metodeModel.setRowCount(0);
        Object prevMetode = cbKasMetode.getSelectedItem();
        cbKasMetode.removeAllItems();
        for (MetodePembayaran m : items) {
            long simulasi = Math.round(CONTOH_NOMINAL * m.getBebanPersen() / 100.0);
            metodeModel.addRow(new Object[]{m.getId(), m.getKeterangan(), m.getBebanPersen(), simulasi, m.getStatusLabel()});
            if (m.isActive()) {
                cbKasMetode.addItem(m.getKeterangan());
            }
        }
        if (prevMetode != null) {
            cbKasMetode.setSelectedItem(prevMetode);
        }
    }

    public void setKategoriRows(List<KategoriKas> items, Map<String, Integer> usageCounts) {
        kategoriModel.setRowCount(0);
        Object prevKategori = cbKasKategori.getSelectedItem();
        cbKasKategori.removeAllItems();
        for (KategoriKas k : items) {
            int count = usageCounts.getOrDefault(k.getNamaKategori(), 0);
            kategoriModel.addRow(new Object[]{k.getId(), k.getNamaKategori(), k.getJenis(), k.getKeterangan(), count});
            cbKasKategori.addItem(k.getNamaKategori());
        }
        if (prevKategori != null) {
            cbKasKategori.setSelectedItem(prevKategori);
        }
    }

    public void setValidasiRows(List<ValidasiPembayaran> items) {
        validasiModel.setRowCount(0);
        for (ValidasiPembayaran v : items) {
            validasiModel.addRow(new Object[]{
                    v.getId(),
                    v.getNoPembayaran(),
                    v.getNamaTim(),
                    v.getCabangGame(),
                    v.getMetodeBayar(),
                    v.getTanggalBayar(),
                    Math.round(v.getNominal()),
                    v.getStatusValidasi(),
                    v.getValidator()
            });
        }
    }

    public void setKasRows(List<KasTransaksi> items) {
        kasModel.setRowCount(0);
        for (KasTransaksi t : items) {
            kasModel.addRow(new Object[]{
                    t.getId(),
                    t.getNoTransaksi(),
                    t.getTanggalWaktu(),
                    t.getNamaKategori(),
                    t.getMetodePembayaran(),
                    t.getKeterangan(),
                    Math.round(t.getKasMasuk()),
                    Math.round(t.getKasKeluar()),
                    Math.round(t.getBiayaAdmin()),
                    Math.round(t.getNominalBersih())
            });
        }
    }

    public void updateValidasiStats(int total, int tervalidasi, int menunggu, int ditolak) {
        lblValTotal.setText(total + " Pengajuan");
        lblValOk.setText(tervalidasi + " Tim");
        lblValWait.setText(menunggu + " Tim");
        lblValReject.setText(ditolak + " Tim");
    }

    public void updateKasStats(long totalMasuk, long totalKeluarPlusAdmin, long saldoBersih) {
        lblKasMasuk.setText(rupiah(totalMasuk));
        lblKasKeluar.setText(rupiah(totalKeluarPlusAdmin));
        lblKasSaldo.setText(rupiah(saldoBersih));
        lblKasSaldo.setForeground(saldoBersih < 0 ? RED : TEXT_DARK);
    }

    public void clearMetodeForm() {
        txtMetodeNama.setText("");
        spMetodePersen.setValue(0.0);
    }

    public void clearKategoriForm() {
        txtKategoriNama.setText("");
        txtKategoriKet.setText("");
    }

    public void clearKasForm() {
        txtKasKet.setText("");
        txtKasNominal.setText("");
    }

    // ===== Dialog Helper =====

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean confirmAction(String title, String message) {
        return JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ===== Seleksi Baris Tabel (indeks model) =====

    public int getSelectedMetodeModelRow() {
        return selectedModelRow(metodeTable);
    }

    public int getSelectedKategoriModelRow() {
        return selectedModelRow(kategoriTable);
    }

    public int getSelectedValidasiModelRow() {
        return selectedModelRow(validasiTable);
    }

    public int getSelectedKasModelRow() {
        return selectedModelRow(kasTable);
    }

    private static int selectedModelRow(JTable table) {
        int viewRow = table != null ? table.getSelectedRow() : -1;
        return viewRow >= 0 ? table.convertRowIndexToModel(viewRow) : -1;
    }

    // ===== Getter Input Form =====

    public String getMetodeNamaInput() { return txtMetodeNama.getText(); }
    public double getMetodePersenInput() { return ((Number) spMetodePersen.getValue()).doubleValue(); }
    public String getMetodeStatusInput() { return (String) cbMetodeStatus.getSelectedItem(); }

    public String getKategoriNamaInput() { return txtKategoriNama.getText(); }
    public String getKategoriJenisInput() { return (String) cbKategoriJenis.getSelectedItem(); }
    public String getKategoriKetInput() { return txtKategoriKet.getText(); }

    public String getKasTanggalInput() { return txtKasTanggal.getText(); }
    public String getKasKategoriInput() { return (String) cbKasKategori.getSelectedItem(); }
    public String getKasMetodeInput() { return (String) cbKasMetode.getSelectedItem(); }
    public String getKasKetInput() { return txtKasKet.getText(); }
    public String getKasNominalInput() { return txtKasNominal.getText(); }

    // ===== Getter Tombol untuk Listener Controller =====

    public JButton getBtnTambahMetode() { return btnTambahMetode; }
    public JButton getBtnHapusMetode() { return btnHapusMetode; }
    public JButton getBtnTambahKategori() { return btnTambahKategori; }
    public JButton getBtnHapusKategori() { return btnHapusKategori; }
    public JButton getBtnValidasi() { return btnValidasi; }
    public JButton getBtnTolak() { return btnTolak; }
    public JButton getBtnSimpanKas() { return btnSimpanKas; }
    public JButton getBtnHapusKas() { return btnHapusKas; }
=======
            "Nominal Bersih = Kas Masuk − Biaya Admin − Kas Keluar", table), "grow");
        return wrap;
    }

    private void refreshAfterKasChange() {
        long masuk = 0, keluar = 0, admin = 0, bersih = 0;
        for (int r = 0; r < kasModel.getRowCount(); r++) {
            masuk += (Long) kasModel.getValueAt(r, 6);
            keluar += (Long) kasModel.getValueAt(r, 7);
            admin += (Long) kasModel.getValueAt(r, 8);
            bersih += (Long) kasModel.getValueAt(r, 9);
        }
        lblKasMasuk.setText(rupiah(masuk));
        lblKasKeluar.setText(rupiah(keluar + admin));
        lblKasSaldo.setText(rupiah(bersih));
        lblKasSaldo.setForeground(bersih < 0 ? RED : TEXT_DARK);

        for (int r = 0; r < kategoriModel.getRowCount(); r++) {
            int count = countUsage(3, (String) kategoriModel.getValueAt(r, 1));
            if (!Integer.valueOf(count).equals(kategoriModel.getValueAt(r, 4))) kategoriModel.setValueAt(count, r, 4);
        }
    }

    // =====================================================================
    // Helper
    // =====================================================================
    private int countUsage(int kasColumn, String value) {
        int n = 0;
        for (int r = 0; r < kasModel.getRowCount(); r++) if (value.equals(kasModel.getValueAt(r, kasColumn))) n++;
        return n;
    }

    private double persenAdmin(String metode) {
        for (int r = 0; r < metodeModel.getRowCount(); r++) {
            if (metode.equals(metodeModel.getValueAt(r, 1))) return (Double) metodeModel.getValueAt(r, 2);
        }
        return 0;
    }

    private String jenisKategori(String kategori) {
        for (int r = 0; r < kategoriModel.getRowCount(); r++) {
            if (kategori.equals(kategoriModel.getValueAt(r, 1))) return (String) kategoriModel.getValueAt(r, 2);
        }
        return "MASUK";
    }

    /** Format: KAS-IN-yyyyMMdd-NNN / KAS-OUT-yyyyMMdd-NNN (NNN = urutan per jenis). */
    private String generateNoTransaksi(boolean masuk, String tanggal) {
        String prefix = masuk ? "KAS-IN-" : "KAS-OUT-";
        int seq = 0;
        for (int r = 0; r < kasModel.getRowCount(); r++) {
            if (((String) kasModel.getValueAt(r, 1)).startsWith(prefix)) seq++;
        }
        return prefix + tanggal.replace("-", "") + "-" + String.format("%03d", seq + 1);
    }

    private static String jamSekarang() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    /** Isi combo dari kolom nama (kolom 1); jika aktifSaja, hanya baris berstatus AKTIF (kolom 4). */
    private static void fillCombo(JComboBox<String> combo, DefaultTableModel m, boolean aktifSaja) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        for (int r = 0; r < m.getRowCount(); r++) {
            if (aktifSaja && !"AKTIF".equals(m.getValueAt(r, 4))) continue;
            combo.addItem((String) m.getValueAt(r, 1));
        }
        if (selected != null) combo.setSelectedItem(selected);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
>>>>>>> feature/azka-ui-kas-final
}
