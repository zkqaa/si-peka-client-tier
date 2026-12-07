package com.sipeka.client.view.master;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.model.Pemain;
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
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Tab "Data Pemain (Roster)" — input pemain inti & cadangan per tim
 * lengkap dengan nickname dan role_ingame (/api/pemain).
 */
public final class PemainTab extends AbstractCrudTab<Pemain> {
    private static final long serialVersionUID = 1L;

    private static final String ENDPOINT = "/pemain";
    private static final String[] COLUMNS = {"ID", "Tim", "Nickname", "Nama Lengkap", "Role In-Game", "Status Roster"};
    private static final int COL_STATUS = 5;
    private static final String[] ROLE_SUGGESTIONS = {
            "Jungler", "Gold Laner", "EXP Laner", "Mid Laner", "Roamer",
            "Duelist", "Controller", "Initiator", "Sentinel", "Flex"
    };
    private static final Tim ALL_TIM = new Tim(0, 0, null, "Semua Tim", null, null, null, null, null);

    private final transient CrudService<Tim> timService = new CrudService<>("/tim", Tim.class);
    private final JComboBox<Tim> cmbTim = new JComboBox<>();
    private final JTextField txtNickname = UiFactory.createTextField("Nickname in-game");
    private final JTextField txtNamaLengkap = UiFactory.createTextField("Nama lengkap pemain");
    private final JComboBox<String> cmbRoleIngame = new JComboBox<>(ROLE_SUGGESTIONS);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{Pemain.STATUS_INTI, Pemain.STATUS_CADANGAN});
    private final JComboBox<Tim> cmbFilterTim = new JComboBox<>();
    private final JTextField txtCari = UiFactory.createTextField("Cari nickname / nama / role...");

    public PemainTab() {
        super("Master Data Pemain (Roster)", new CrudService<>(ENDPOINT, Pemain.class), COLUMNS);
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    // ===== Siklus hidup =====

    @Override
    protected void initializeUI() {
        super.initializeUI();
        cmbRoleIngame.setEditable(true); // Boleh diketik bebas selain pilihan yang tersedia
    }

    @Override
    protected void setupEventHandlers() {
        super.setupEventHandlers();
        cmbFilterTim.addActionListener(e -> applyFilters());
        txtCari.getDocument().addDocumentListener((SimpleDocumentListener) e -> applyFilters());
    }

    @Override
    protected void loadInitialData() {
        super.loadInitialData();
        refreshTim();
    }

    // ===== Form & tabel =====

    @Override
    protected void buildForm(FormPanel form) {
        form.addField("Tim", cmbTim);
        form.addField("Nickname", txtNickname);
        form.addField("Nama Lengkap", txtNamaLengkap);
        form.addField("Role In-Game", cmbRoleIngame);
        form.addField("Status Roster", cmbStatus);
    }

    @Override
    protected void buildToolbar(JPanel toolbar) {
        txtCari.setColumns(24);
        txtCari.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        toolbar.add(new JLabel("Filter Tim:"));
        toolbar.add(cmbFilterTim);
        toolbar.add(new JLabel("Cari:"));
        toolbar.add(txtCari);
    }

    @Override
    protected int[] statusColumns() {
        return new int[]{COL_STATUS};
    }

    @Override
    protected Object[] toRow(Pemain pemain) {
        return new Object[]{
                pemain.getId(),
                pemain.getNamaTim(),
                pemain.getNickname(),
                pemain.getNamaLengkap(),
                pemain.getRoleIngame(),
                pemain.getStatusPemain()
        };
    }

    @Override
    protected Pemain readForm() throws ValidationException {
        Tim tim = requireSelection(cmbTim, "Tim");
        String roleIngame = Objects.toString(cmbRoleIngame.getEditor().getItem(), "").trim();
        if (roleIngame.isEmpty()) {
            throw new ValidationException("Role In-Game wajib diisi.");
        }
        String status = requireSelection(cmbStatus, "Status Roster");
        return new Pemain(0, tim.getId(), tim.getNamaTim(),
                requireText(txtNickname, "Nickname"),
                requireText(txtNamaLengkap, "Nama Lengkap"),
                roleIngame, status);
    }

    @Override
    protected void fillForm(Pemain pemain) {
        UiFactory.selectById(cmbTim, pemain.getIdTim());
        txtNickname.setText(pemain.getNickname());
        txtNamaLengkap.setText(pemain.getNamaLengkap());
        cmbRoleIngame.setSelectedItem(pemain.getRoleIngame());
        cmbStatus.setSelectedItem(pemain.getStatusPemain());
    }

    @Override
    protected void clearForm() {
        if (cmbTim.getItemCount() > 0) {
            cmbTim.setSelectedIndex(0);
        }
        txtNickname.setText("");
        txtNamaLengkap.setText("");
        cmbRoleIngame.setSelectedIndex(0);
        cmbStatus.setSelectedItem(Pemain.STATUS_INTI);
        txtNickname.requestFocusInWindow();
    }

    @Override
    protected List<Pemain> createSampleData() {
        return SampleData.pemains();
    }

    // ===== Method bisnis =====

    /** Memuat ulang daftar tim untuk combo form & filter. */
    public void refreshTim() {
        loadLookup(timService::findAll, SampleData::tims, this::populateTim);
    }

    private void populateTim(List<Tim> timList) {
        Tim formSelection = cmbTim.getItemAt(cmbTim.getSelectedIndex());
        Tim filterSelection = cmbFilterTim.getItemAt(cmbFilterTim.getSelectedIndex());

        cmbTim.removeAllItems();
        cmbFilterTim.removeAllItems();
        cmbFilterTim.addItem(ALL_TIM);
        for (Tim tim : timList) {
            cmbTim.addItem(tim);
            cmbFilterTim.addItem(tim);
        }
        if (formSelection != null) {
            UiFactory.selectById(cmbTim, formSelection.getId());
        }
        if (filterSelection != null) {
            UiFactory.selectById(cmbFilterTim, filterSelection.getId());
        }
    }

    private void applyFilters() {
        Tim filter = cmbFilterTim.getItemAt(cmbFilterTim.getSelectedIndex());
        int idTim = filter != null ? filter.getId() : 0;
        String keyword = txtCari.getText().trim().toLowerCase(Locale.ROOT);

        applyRowFilter(new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                Pemain pemain = getItems().get(entry.getIdentifier());
                boolean timMatch = idTim == 0 || pemain.getIdTim() == idTim;
                boolean keywordMatch = keyword.isEmpty()
                        || contains(pemain.getNickname(), keyword)
                        || contains(pemain.getNamaLengkap(), keyword)
                        || contains(pemain.getRoleIngame(), keyword);
                return timMatch && keywordMatch;
            }
        });
        long inti = getItems().stream()
                .filter(p -> idTim == 0 || p.getIdTim() == idTim)
                .filter(p -> Pemain.STATUS_INTI.equalsIgnoreCase(p.getStatusPemain()))
                .count();
        showStatus("Menampilkan " + getTable().getRowCount() + " pemain • " + inti + " pemain inti"
                + (idTim == 0 ? " (semua tim)." : " di tim terpilih."), UiTheme.TEXT_MUTED);
    }

    private static boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }
}
