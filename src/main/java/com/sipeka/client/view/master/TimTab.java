package com.sipeka.client.view.master;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.model.CabangGame;
import com.sipeka.client.model.Tim;
import com.sipeka.client.service.CrudService;
import com.sipeka.client.service.SampleData;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.util.ValidationException;
import com.sipeka.client.view.component.AbstractCrudTab;
import com.sipeka.client.view.component.FormPanel;
import com.sipeka.client.view.component.SimpleDocumentListener;
import com.sipeka.client.view.component.UiFactory;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.TableModel;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tab "Data Tim" — pendaftaran tim (status awal BELUM_LUNAS), filter per cabang game,
 * dan tampilan status kelayakan tanding (active) (/api/tim).
 */
public final class TimTab extends AbstractCrudTab<Tim> {
    private static final long serialVersionUID = 1L;

    private static final String ENDPOINT = "/tim";
    private static final String[] COLUMNS = {"ID", "Cabang", "Nama Tim", "Tag", "Kapten", "Kontak", "Status Bayar", "Kelayakan Tanding"};
    private static final int COL_STATUS_BAYAR = 6;
    private static final int COL_KELAYAKAN = 7;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(\\+62|0)[0-9]{8,13}$");
    private static final CabangGame ALL_CABANG = new CabangGame(0, "Semua Cabang", "", 0, BigDecimal.ZERO);

    private final transient CrudService<CabangGame> cabangService = new CrudService<>("/cabang-game", CabangGame.class);
    private final JComboBox<CabangGame> cmbCabang = new JComboBox<>();
    private final JTextField txtNamaTim = UiFactory.createTextField("Nama tim");
    private final JTextField txtTag = UiFactory.createTextField("Tag/singkatan, mis. PWV");
    private final JTextField txtKapten = UiFactory.createTextField("Nama kapten tim");
    private final JTextField txtKontak = UiFactory.createTextField("08xxxxxxxxxx");
    private final JLabel lblStatusBayar = new JLabel();
    private final JLabel lblKelayakan = new JLabel();
    private final JComboBox<CabangGame> cmbFilterCabang = new JComboBox<>();
    private final JTextField txtCari = UiFactory.createTextField("Cari nama tim / tag / kapten...");

    public TimTab() {
        super("Master Data Tim", new CrudService<>(ENDPOINT, Tim.class), COLUMNS);
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    // ===== Siklus hidup =====

    @Override
    protected void setupEventHandlers() {
        super.setupEventHandlers();
        cmbFilterCabang.addActionListener(e -> applyFilters());
        txtCari.getDocument().addDocumentListener((SimpleDocumentListener) e -> applyFilters());
    }

    @Override
    protected void loadInitialData() {
        super.loadInitialData();
        refreshCabang();
    }

    // ===== Form & tabel =====

    @Override
    protected void buildForm(FormPanel form) {
        form.addField("Cabang Game", cmbCabang);
        form.addField("Nama Tim", txtNamaTim);
        form.addField("Tag", txtTag);
        form.addField("Kapten", txtKapten);
        form.addField("Kontak", txtKontak);
        form.addField("Status Bayar", lblStatusBayar);
        form.addField("Kelayakan", lblKelayakan);
        showReadOnlyStatus(Tim.STATUS_BELUM_LUNAS, false);
    }

    @Override
    protected void buildToolbar(JPanel toolbar) {
        txtCari.setColumns(24);
        txtCari.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        toolbar.add(new JLabel("Filter Cabang:"));
        toolbar.add(cmbFilterCabang);
        toolbar.add(new JLabel("Cari:"));
        toolbar.add(txtCari);
    }

    @Override
    protected int[] statusColumns() {
        return new int[]{COL_STATUS_BAYAR, COL_KELAYAKAN};
    }

    @Override
    protected Object[] toRow(Tim tim) {
        return new Object[]{
                tim.getId(),
                tim.getNamaCabang(),
                tim.getNamaTim(),
                tim.getTag(),
                tim.getNamaKapten(),
                tim.getKontak(),
                tim.getStatusBayar(),
                kelayakanLabel(tim.isLayakTanding())
        };
    }

    @Override
    protected Tim readForm() throws ValidationException {
        CabangGame cabang = requireSelection(cmbCabang, "Cabang Game");
        String kontak = requireText(txtKontak, "Kontak");
        if (!PHONE_PATTERN.matcher(kontak).matches()) {
            throw new ValidationException("Kontak harus nomor HP valid (08xx / +62xx, 10-15 digit).");
        }
        Tim tim = new Tim();
        tim.setIdCabang(cabang.getId());
        tim.setNamaCabang(cabang.getSingkatan());
        tim.setNamaTim(requireText(txtNamaTim, "Nama Tim"));
        tim.setTag(requireText(txtTag, "Tag").toUpperCase(Locale.ROOT));
        tim.setNamaKapten(requireText(txtKapten, "Kapten"));
        tim.setKontak(kontak);

        // Status bayar & kelayakan diatur oleh modul Validasi Pembayaran, bukan dari form ini
        Tim selected = getSelectedItem();
        tim.setStatusBayar(selected != null ? selected.getStatusBayar() : Tim.STATUS_BELUM_LUNAS);
        tim.setActive(selected != null ? selected.getActive() : Boolean.FALSE);
        return tim;
    }

    @Override
    protected void fillForm(Tim tim) {
        UiFactory.selectById(cmbCabang, tim.getIdCabang());
        txtNamaTim.setText(tim.getNamaTim());
        txtTag.setText(tim.getTag());
        txtKapten.setText(tim.getNamaKapten());
        txtKontak.setText(tim.getKontak());
        showReadOnlyStatus(tim.getStatusBayar(), tim.isLayakTanding());
    }

    @Override
    protected void clearForm() {
        if (cmbCabang.getItemCount() > 0) {
            cmbCabang.setSelectedIndex(0);
        }
        txtNamaTim.setText("");
        txtTag.setText("");
        txtKapten.setText("");
        txtKontak.setText("");
        showReadOnlyStatus(Tim.STATUS_BELUM_LUNAS, false);
        txtNamaTim.requestFocusInWindow();
    }

    @Override
    protected List<Tim> createSampleData() {
        return SampleData.tims();
    }

    // ===== Method bisnis =====

    /** Memuat ulang daftar cabang game untuk combo form & filter. */
    public void refreshCabang() {
        loadLookup(cabangService::findAll, SampleData::cabangGames, this::populateCabang);
    }

    private void populateCabang(List<CabangGame> cabangList) {
        CabangGame formSelection = cmbCabang.getItemAt(cmbCabang.getSelectedIndex());
        CabangGame filterSelection = cmbFilterCabang.getItemAt(cmbFilterCabang.getSelectedIndex());

        cmbCabang.removeAllItems();
        cmbFilterCabang.removeAllItems();
        cmbFilterCabang.addItem(ALL_CABANG);
        for (CabangGame cabang : cabangList) {
            cmbCabang.addItem(cabang);
            cmbFilterCabang.addItem(cabang);
        }
        if (formSelection != null) {
            UiFactory.selectById(cmbCabang, formSelection.getId());
        }
        if (filterSelection != null) {
            UiFactory.selectById(cmbFilterCabang, filterSelection.getId());
        }
    }

    /** Filter client-side berdasarkan cabang game dan kata kunci (RowFilter pada row sorter). */
    private void applyFilters() {
        CabangGame filter = cmbFilterCabang.getItemAt(cmbFilterCabang.getSelectedIndex());
        int idCabang = filter != null ? filter.getId() : 0;
        String keyword = txtCari.getText().trim().toLowerCase(Locale.ROOT);

        applyRowFilter(new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                Tim tim = getItems().get(entry.getIdentifier());
                boolean cabangMatch = idCabang == 0 || tim.getIdCabang() == idCabang;
                boolean keywordMatch = keyword.isEmpty()
                        || contains(tim.getNamaTim(), keyword)
                        || contains(tim.getTag(), keyword)
                        || contains(tim.getNamaKapten(), keyword);
                return cabangMatch && keywordMatch;
            }
        });
        int visible = getTable().getRowCount();
        showStatus("Menampilkan " + visible + " dari " + getItems().size() + " tim.", UiTheme.TEXT_MUTED);
    }

    private static boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private void showReadOnlyStatus(String statusBayar, boolean layak) {
        boolean lunas = Tim.STATUS_LUNAS.equalsIgnoreCase(statusBayar);
        lblStatusBayar.setText(statusBayar + (lunas ? "" : "  (otomatis LUNAS setelah divalidasi Bendahara)"));
        lblStatusBayar.setForeground(lunas ? UiTheme.SUCCESS : UiTheme.DANGER);
        lblKelayakan.setText(kelayakanLabel(layak));
        lblKelayakan.setForeground(layak ? UiTheme.SUCCESS : UiTheme.DANGER);
    }

    private static String kelayakanLabel(boolean layak) {
        return layak ? "LAYAK TANDING" : "BELUM LAYAK";
    }
}
