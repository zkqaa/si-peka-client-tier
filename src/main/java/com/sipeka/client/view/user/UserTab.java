package com.sipeka.client.view.user;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.api.ApiException;
import com.sipeka.client.model.Role;
import com.sipeka.client.model.User;
import com.sipeka.client.service.CrudService;
import com.sipeka.client.service.SampleData;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.util.ValidationException;
import com.sipeka.client.view.component.AbstractCrudTab;
import com.sipeka.client.view.component.FormPanel;
import com.sipeka.client.view.component.SimpleDocumentListener;
import com.sipeka.client.view.component.UiFactory;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Tab "Data User" — CRUD akun (endpoint /api/user), nonaktifkan akun (active),
 * dan pencarian asynchronous memakai SwingWorker&lt;List&lt;User&gt;, User&gt;.
 */
public final class UserTab extends AbstractCrudTab<User> {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(UserTab.class.getName());

    private static final String ENDPOINT = "/user";
    private static final String[] COLUMNS = {"ID", "Username", "Nama Lengkap", "Email", "Role", "Status Akun"};
    private static final int COL_STATUS = 5;
    private static final int SEARCH_DELAY_MS = 350;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final transient CrudService<Role> roleService = new CrudService<>("/role", Role.class);
    private final JTextField txtUsername = UiFactory.createTextField("Username login");
    private final JPasswordField txtPassword = new JPasswordField();
    private final JTextField txtNamaLengkap = UiFactory.createTextField("Nama lengkap");
    private final JTextField txtEmail = UiFactory.createTextField("email@domain.com (opsional)");
    private final JComboBox<Role> cmbRole = new JComboBox<>();
    private final JCheckBox chkActive = new JCheckBox("Akun aktif", true);
    private final JTextField txtCari = UiFactory.createTextField("Cari username / nama / role / email...");
    private final JButton btnToggleActive = UiFactory.createSecondaryButton("Nonaktifkan Akun");
    private final Timer searchTimer = new Timer(SEARCH_DELAY_MS, null);
    private transient UserSearchWorker searchWorker;

    public UserTab() {
        super("Manajemen Data User", new CrudService<>(ENDPOINT, User.class), COLUMNS);
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    // ===== Siklus hidup =====

    @Override
    protected void initializeUI() {
        super.initializeUI();
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        txtCari.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        searchTimer.setRepeats(false);
        btnToggleActive.setEnabled(false);
        getButtonBar().addExtraComponent(btnToggleActive);
        updatePasswordHint(true);
    }

    @Override
    protected void setupEventHandlers() {
        super.setupEventHandlers();
        searchTimer.addActionListener(e -> searchUsers(txtCari.getText().trim()));
        txtCari.getDocument().addDocumentListener((SimpleDocumentListener) e -> searchTimer.restart());
        btnToggleActive.addActionListener(e -> toggleSelectedUserActive());
    }

    @Override
    protected void loadInitialData() {
        super.loadInitialData();
        refreshRoles();
    }

    // ===== Form & tabel =====

    @Override
    protected void buildForm(FormPanel form) {
        form.addField("Username", txtUsername);
        form.addField("Password", txtPassword);
        form.addField("Nama Lengkap", txtNamaLengkap);
        form.addField("Email", txtEmail);
        form.addField("Role", cmbRole);
        form.addField("Status", chkActive);
    }

    @Override
    protected void buildToolbar(JPanel toolbar) {
        txtCari.setColumns(28);
        toolbar.add(new JLabel("Cari User:"));
        toolbar.add(txtCari);
    }

    @Override
    protected int[] statusColumns() {
        return new int[]{COL_STATUS};
    }

    @Override
    protected Object[] toRow(User user) {
        return new Object[]{
                user.getId(),
                user.getUsername(),
                user.getNamaLengkap(),
                user.getEmail(),
                user.getNamaRole(),
                user.isActiveAccount() ? "AKTIF" : "NONAKTIF"
        };
    }

    @Override
    protected User readForm() throws ValidationException {
        User user = new User();
        user.setUsername(requireText(txtUsername, "Username"));
        user.setNamaLengkap(requireText(txtNamaLengkap, "Nama Lengkap"));
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Format email tidak valid.");
        }
        user.setEmail(email);
        Role role = requireSelection(cmbRole, "Role");
        user.setIdRole(role.getId());
        user.setNamaRole(role.getNamaRole());
        user.setAksesKas(role.isAksesKas());
        user.setActive(chkActive.isSelected());
        user.setPassword(readPassword(getSelectedItem() == null));
        return user;
    }

    /** Password wajib untuk akun baru; saat ubah data boleh kosong (tidak diganti). */
    private String readPassword(boolean required) throws ValidationException {
        char[] password = txtPassword.getPassword();
        try {
            if (password.length == 0) {
                if (required) {
                    throw new ValidationException("Password wajib diisi untuk akun baru.");
                }
                return null;
            }
            if (password.length < MIN_PASSWORD_LENGTH) {
                throw new ValidationException("Password minimal " + MIN_PASSWORD_LENGTH + " karakter.");
            }
            return new String(password);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    @Override
    protected void fillForm(User user) {
        txtUsername.setText(user.getUsername());
        txtPassword.setText("");
        txtNamaLengkap.setText(user.getNamaLengkap());
        txtEmail.setText(user.getEmail());
        UiFactory.selectById(cmbRole, user.getIdRole());
        chkActive.setSelected(user.isActiveAccount());
        updatePasswordHint(false);
    }

    @Override
    protected void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtNamaLengkap.setText("");
        txtEmail.setText("");
        if (cmbRole.getItemCount() > 0) {
            cmbRole.setSelectedIndex(0);
        }
        chkActive.setSelected(true);
        updatePasswordHint(true);
        txtUsername.requestFocusInWindow();
    }

    @Override
    protected List<User> createSampleData() {
        return SampleData.users();
    }

    @Override
    protected void onSelectionChanged(User user) {
        btnToggleActive.setEnabled(user != null);
        btnToggleActive.setText(user != null && !user.isActiveAccount() ? "Aktifkan Akun" : "Nonaktifkan Akun");
    }

    @Override
    protected void onDataLoaded() {
        if (!txtCari.getText().isBlank()) {
            searchTimer.restart(); // Terapkan ulang pencarian setelah data berubah
        }
    }

    // ===== Method bisnis =====

    /** Memuat ulang daftar role untuk combo box (dipanggil juga saat tab dibuka). */
    public void refreshRoles() {
        loadLookup(roleService::findAll, SampleData::roles, this::populateRoles);
    }

    private void populateRoles(List<Role> roles) {
        Role previous = cmbRole.getItemAt(cmbRole.getSelectedIndex());
        cmbRole.removeAllItems();
        roles.forEach(cmbRole::addItem);
        if (previous != null) {
            UiFactory.selectById(cmbRole, previous.getId());
        }
    }

    private void toggleSelectedUserActive() {
        User selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        boolean activate = !selected.isActiveAccount();
        User updated = new User(selected);
        updated.setActive(activate);
        submitUpdate(updated, activate ? "Akun berhasil diaktifkan kembali." : "Akun berhasil dinonaktifkan.");
    }

    private void searchUsers(String keyword) {
        if (searchWorker != null && !searchWorker.isDone()) {
            searchWorker.cancel(true);
        }
        if (keyword.isEmpty()) {
            showItems(getCache());
            showStatus("Menampilkan seluruh user.", UiTheme.TEXT_MUTED);
            return;
        }
        showItems(List.of());
        showStatus("Mencari \"" + keyword + "\"...", UiTheme.TEXT_MUTED);
        searchWorker = new UserSearchWorker(keyword, getCache());
        searchWorker.execute();
    }

    private void updatePasswordHint(boolean newAccount) {
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                newAccount ? "Min. " + MIN_PASSWORD_LENGTH + " karakter" : "Kosongkan jika tidak diubah");
        txtPassword.repaint();
    }

    /**
     * Pencarian asynchronous: GET /api/user?q=... di background thread.
     * Setiap user yang ditemukan di-publish lalu ditambahkan ke tabel lewat process() di EDT.
     * Jika server offline, pencarian dilakukan pada data lokal.
     */
    private final class UserSearchWorker extends SwingWorker<List<User>, User> {
        private final String keyword;
        private final List<User> localSnapshot;
        private volatile boolean localSearch;

        UserSearchWorker(String keyword, List<User> localSnapshot) {
            this.keyword = keyword;
            this.localSnapshot = localSnapshot;
        }

        @Override
        protected List<User> doInBackground() throws IOException, ApiException {
            List<User> found = fetchMatches();
            for (User user : found) {
                if (isCancelled()) {
                    break;
                }
                publish(user);
            }
            return found;
        }

        private List<User> fetchMatches() throws IOException, ApiException {
            if (isSampleMode()) {
                localSearch = true;
                return filterLocally();
            }
            try {
                return getService().search(keyword);
            } catch (IOException | ApiException e) {
                System.err.println("[UserTab] Pencarian API gagal: " + e.getMessage());
                e.printStackTrace();
                if (!ErrorHandler.canUseSampleData(e)) {
                    throw e;
                }
                LOGGER.log(Level.INFO, "Server tidak tersedia, pencarian dilakukan lokal: {0}", e.getMessage());
                localSearch = true;
                return filterLocally();
            }
        }

        private List<User> filterLocally() {
            String needle = keyword.toLowerCase(Locale.ROOT);
            List<User> result = new ArrayList<>();
            for (User user : localSnapshot) {
                if (contains(user.getUsername(), needle) || contains(user.getNamaLengkap(), needle)
                        || contains(user.getNamaRole(), needle) || contains(user.getEmail(), needle)) {
                    result.add(user);
                }
            }
            return result;
        }

        private boolean contains(String value, String needle) {
            return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
        }

        @Override
        protected void process(List<User> chunk) {
            if (!isCancelled()) {
                appendItems(chunk);
            }
        }

        @Override
        protected void done() {
            if (isCancelled()) {
                LOGGER.fine("Pencarian lama dibatalkan karena ada kata kunci baru.");
                return;
            }
            try {
                List<User> result = get();
                String suffix = localSearch ? " (pencarian lokal — server offline)." : ".";
                showStatus("Ditemukan " + result.size() + " user untuk \"" + keyword + "\"" + suffix,
                        result.isEmpty() ? UiTheme.WARNING : UiTheme.SUCCESS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[UserTab] Pencarian user terinterupsi: " + e.getMessage());
                e.printStackTrace();
                showError(e);
            } catch (ExecutionException e) {
                System.err.println("[UserTab] Pencarian user gagal: " + e.getMessage());
                e.printStackTrace();
                showError(e.getCause() instanceof Exception cause ? cause : e);
            }
        }
    }
}
