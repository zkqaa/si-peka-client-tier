package com.sipeka.client.view.user;

import com.sipeka.client.model.Role;
import com.sipeka.client.service.CrudService;
import com.sipeka.client.service.SampleData;
import com.sipeka.client.util.ValidationException;
import com.sipeka.client.view.component.AbstractCrudTab;
import com.sipeka.client.view.component.FormPanel;
import com.sipeka.client.view.component.UiFactory;

import javax.swing.JCheckBox;
import javax.swing.JTextField;
import java.util.List;

/**
 * Tab "Role & Hak Akses" — CRUD tabel role + flag akses_kas (endpoint /api/role).
 */
public final class RoleTab extends AbstractCrudTab<Role> {
    private static final long serialVersionUID = 1L;

    private static final String ENDPOINT = "/role";
    private static final String[] COLUMNS = {"ID", "Nama Role", "Akses Kas Internal", "Deskripsi"};
    private static final int COL_AKSES_KAS = 2;

    private final JTextField txtNamaRole = UiFactory.createTextField("Contoh: Bendahara");
    private final JCheckBox chkAksesKas = new JCheckBox("Izinkan menu Transaksi & Kas");
    private final JTextField txtDeskripsi = UiFactory.createTextField("Keterangan singkat peran");

    public RoleTab() {
        super("Manajemen Role & Hak Akses", new CrudService<>(ENDPOINT, Role.class), COLUMNS);
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    @Override
    protected void buildForm(FormPanel form) {
        form.addField("Nama Role", txtNamaRole);
        form.addField("Akses Kas", chkAksesKas);
        form.addFullWidth("Deskripsi", txtDeskripsi);
    }

    @Override
    protected int[] statusColumns() {
        return new int[]{COL_AKSES_KAS};
    }

    @Override
    protected Object[] toRow(Role role) {
        return new Object[]{
                role.getId(),
                role.getNamaRole(),
                role.isAksesKas() ? "TRUE (Diizinkan)" : "FALSE (Ditolak)",
                role.getDeskripsi()
        };
    }

    @Override
    protected Role readForm() throws ValidationException {
        String nama = requireText(txtNamaRole, "Nama Role");
        return new Role(0, nama, chkAksesKas.isSelected(), txtDeskripsi.getText().trim());
    }

    @Override
    protected void fillForm(Role role) {
        txtNamaRole.setText(role.getNamaRole());
        chkAksesKas.setSelected(role.isAksesKas());
        txtDeskripsi.setText(role.getDeskripsi());
    }

    @Override
    protected void clearForm() {
        txtNamaRole.setText("");
        chkAksesKas.setSelected(false);
        txtDeskripsi.setText("");
        txtNamaRole.requestFocusInWindow();
    }

    @Override
    protected List<Role> createSampleData() {
        return SampleData.roles();
    }
}
