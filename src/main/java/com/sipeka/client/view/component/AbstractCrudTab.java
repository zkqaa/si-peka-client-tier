package com.sipeka.client.view.component;

import com.sipeka.client.model.Identifiable;
import com.sipeka.client.service.CrudService;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.util.ValidationException;
import com.sipeka.client.worker.ApiTask;
import com.sipeka.client.worker.ApiWorker;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.RowSorter;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.awt.Cursor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Template satu tab CRUD: judul, form input, tombol Simpan/Ubah/Hapus, toolbar (cari/filter),
 * JTable (DefaultTableModel + auto row sorter), dan status bar.
 * <p>
 * Semua panggilan API memakai {@link ApiWorker} (SwingWorker). Bila server belum aktif,
 * tab otomatis menampilkan data sampel dan perubahan disimpan sementara secara lokal.
 * <p>
 * Subclass (final) WAJIB memanggil di constructor-nya:
 * {@code initializeUI(); setupEventHandlers(); loadInitialData();}
 * (tidak dipanggil di sini agar field subclass sudah terinisialisasi).
 *
 * @param <T> entitas yang dikelola
 */
public abstract class AbstractCrudTab<T extends Identifiable> extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(AbstractCrudTab.class.getName());

    private static final String CARD_LAYOUT = "fill, wrap 1, insets 20, gapy 12, hidemode 3";
    private static final String CARD_COLUMNS = "[grow,fill]";
    private static final String CARD_ROWS = "[][][][][grow,fill][]";

    private final transient CrudService<T> service;
    private final FormPanel formPanel = new FormPanel();
    private final CrudButtonBar buttonBar = new CrudButtonBar();
    private final JPanel toolbarPanel = new JPanel(new MigLayout("insets 0, gapx 8"));
    private final ReadOnlyTableModel tableModel;
    private final JTable table;
    private final JLabel lblTitle;
    private final JLabel lblStatus = new JLabel(" ");
    private final transient List<T> items = new ArrayList<>();
    private final transient List<T> itemsView = Collections.unmodifiableList(items);
    private final transient List<T> cache = new ArrayList<>();
    private transient T selectedItem;
    private boolean sampleMode;

    protected AbstractCrudTab(String title, CrudService<T> service, String[] columns) {
        this.service = service;
        this.tableModel = new ReadOnlyTableModel(columns);
        this.table = new JTable(tableModel);
        this.lblTitle = UiFactory.createTitle(title);
    }

    // ===== Siklus hidup: initializeUI -> setupEventHandlers -> loadInitialData =====

    protected void initializeUI() {
        setLayout(new MigLayout("fill, insets 12", "[grow,fill]", "[grow,fill]"));
        setOpaque(false);

        buildForm(formPanel);
        toolbarPanel.setOpaque(false);
        buildToolbar(toolbarPanel);
        toolbarPanel.setVisible(toolbarPanel.getComponentCount() > 0);

        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        StatusCellRenderer statusRenderer = new StatusCellRenderer();
        for (int column : statusColumns()) {
            table.getColumnModel().getColumn(column).setCellRenderer(statusRenderer);
        }
        lblStatus.setForeground(UiTheme.TEXT_MUTED);

        JPanel card = UiFactory.createCard(new MigLayout(CARD_LAYOUT, CARD_COLUMNS, CARD_ROWS));
        card.add(lblTitle);
        card.add(formPanel);
        card.add(buttonBar);
        card.add(toolbarPanel);
        card.add(new JScrollPane(table));
        card.add(lblStatus);
        add(card);
    }

    protected void setupEventHandlers() {
        buttonBar.getBtnSimpan().addActionListener(e -> onSave());
        buttonBar.getBtnUbah().addActionListener(e -> onUpdate());
        buttonBar.getBtnHapus().addActionListener(e -> onDelete());
        buttonBar.getBtnBersihkan().addActionListener(e -> resetForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }

    protected void loadInitialData() {
        reload(null);
    }

    // ===== Method bisnis =====

    /** Memuat ulang seluruh data dari server (GET endpoint) secara asynchronous. */
    public void reload(String successMessage) {
        setBusy(true, "Memuat data dari server...");
        ApiWorker.run(service::findAll,
                data -> onLoadSuccess(data, successMessage),
                this::onLoadFailure);
    }

    private void onLoadSuccess(List<T> data, String successMessage) {
        sampleMode = false;
        setBusy(false, null);
        replaceCache(data);
        String prefix = successMessage != null ? successMessage + " • " : "Terhubung ke server • ";
        showStatus(prefix + data.size() + " data dimuat.", UiTheme.SUCCESS);
        onDataLoaded();
    }

    private void onLoadFailure(Exception error) {
        setBusy(false, null);
        System.err.println("[AbstractCrudTab] Gagal memuat " + service.getEndpoint() + ": " + error.getMessage());
        error.printStackTrace();
        if (ErrorHandler.canUseSampleData(error)) {
            LOGGER.log(Level.INFO, "API belum aktif, memakai data sampel: {0}", error.getMessage());
            sampleMode = true;
            replaceCache(createSampleData());
            showStatus("Server API belum aktif — menampilkan data sampel (mode offline).", UiTheme.WARNING);
            onDataLoaded();
        } else {
            showError(error);
        }
    }

    private void onSave() {
        readFormSafely().ifPresent(item -> runMutation(
                () -> {
                    service.create(item);
                    return null;
                },
                "Data berhasil disimpan.",
                () -> {
                    item.setId(nextLocalId());
                    cache.add(item);
                }));
    }

    private void onUpdate() {
        if (selectedItem == null) {
            showStatus("Pilih data pada tabel terlebih dahulu.", UiTheme.WARNING);
            return;
        }
        int id = selectedItem.getId();
        readFormSafely().ifPresent(item -> {
            item.setId(id);
            submitUpdate(item, "Data berhasil diubah.");
        });
    }

    /** Mengirim PUT untuk item; dipakai juga oleh aksi khusus (mis. nonaktifkan akun). */
    protected void submitUpdate(T item, String successMessage) {
        runMutation(
                () -> {
                    service.update(item);
                    return null;
                },
                successMessage,
                () -> replaceInCache(item));
    }

    private void onDelete() {
        if (selectedItem == null) {
            showStatus("Pilih data pada tabel terlebih dahulu.", UiTheme.WARNING);
            return;
        }
        T target = selectedItem;
        int choice = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus data \"" + target + "\" (ID " + target.getId() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        runMutation(
                () -> {
                    service.delete(target.getId());
                    return null;
                },
                "Data berhasil dihapus.",
                () -> cache.removeIf(i -> i.getId() == target.getId()));
    }

    private void runMutation(ApiTask<Void> task, String successMessage, Runnable offlineFallback) {
        setBusy(true, "Mengirim data ke server...");
        ApiWorker.run(task,
                ignored -> {
                    setBusy(false, null);
                    resetForm();
                    reload(successMessage);
                },
                error -> {
                    setBusy(false, null);
                    System.err.println("[AbstractCrudTab] Gagal mutasi " + service.getEndpoint() + ": " + error.getMessage());
                    error.printStackTrace();
                    boolean useLocal = sampleMode
                            ? ErrorHandler.canUseSampleData(error)
                            : ErrorHandler.isServiceUnavailable(error);
                    if (useLocal) {
                        sampleMode = true;
                        offlineFallback.run();
                        showItems(cache);
                        resetForm();
                        showStatus(successMessage + " (disimpan lokal — server offline)", UiTheme.WARNING);
                        onDataLoaded();
                    } else {
                        showError(error);
                    }
                });
    }

    /** Memuat data pendukung (combo box) dengan fallback data sampel. */
    protected <L> void loadLookup(ApiTask<List<L>> task, Supplier<List<L>> fallback, Consumer<List<L>> apply) {
        ApiWorker.run(task, apply, error -> {
            System.err.println("[AbstractCrudTab] Gagal memuat lookup: " + error.getMessage());
            error.printStackTrace();
            if (ErrorHandler.canUseSampleData(error)) {
                apply.accept(fallback.get());
            } else {
                showError(error);
            }
        });
    }

    private Optional<T> readFormSafely() {
        try {
            return Optional.of(readForm());
        } catch (ValidationException e) {
            showStatus(e.getMessage(), UiTheme.WARNING);
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return Optional.empty();
        }
    }

    private void onRowSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            selectedItem = null;
            buttonBar.setEditMode(false);
            onSelectionChanged(null);
            return;
        }
        selectedItem = items.get(table.convertRowIndexToModel(viewRow));
        fillForm(selectedItem);
        buttonBar.setEditMode(true);
        onSelectionChanged(selectedItem);
    }

    protected void resetForm() {
        table.clearSelection();
        selectedItem = null;
        clearForm();
        buttonBar.setEditMode(false);
        onSelectionChanged(null);
    }

    /** Mengganti isi tabel (list yang ditampilkan). */
    protected void showItems(List<T> source) {
        List<T> snapshot = new ArrayList<>(source);
        items.clear();
        tableModel.setRowCount(0);
        appendItems(snapshot);
    }

    /** Menambah baris ke tabel tanpa menghapus isi sebelumnya (dipakai SwingWorker.process). */
    protected void appendItems(List<T> source) {
        for (T item : source) {
            items.add(item);
            tableModel.addRow(toRow(item));
        }
    }

    @SuppressWarnings("unchecked")
    protected void applyRowFilter(RowFilter<TableModel, Integer> filter) {
        RowSorter<? extends TableModel> sorter = table.getRowSorter();
        if (sorter instanceof TableRowSorter<?>) {
            ((TableRowSorter<TableModel>) sorter).setRowFilter(filter);
        }
    }

    protected void showStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }

    protected void showError(Exception error) {
        LOGGER.log(Level.WARNING, "Operasi API gagal", error);
        String message = ErrorHandler.describe(error);
        showStatus(message, UiTheme.DANGER);
        JOptionPane.showMessageDialog(this, message, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private void setBusy(boolean busy, String message) {
        buttonBar.setBusy(busy);
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        if (message != null) {
            showStatus(message, UiTheme.TEXT_MUTED);
        }
    }

    private void replaceCache(List<T> data) {
        cache.clear();
        cache.addAll(data);
        showItems(cache);
    }

    private void replaceInCache(T updated) {
        for (int i = 0; i < cache.size(); i++) {
            if (cache.get(i).getId() == updated.getId()) {
                cache.set(i, updated);
                return;
            }
        }
    }

    private int nextLocalId() {
        return cache.stream().mapToInt(Identifiable::getId).max().orElse(0) + 1;
    }

    // ===== Validasi input (dipakai subclass di readForm) =====

    protected static String requireText(JTextField field, String label) throws ValidationException {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            field.requestFocusInWindow();
            throw new ValidationException(label + " wajib diisi.");
        }
        return value;
    }

    protected static <C> C requireSelection(JComboBox<C> combo, String label) throws ValidationException {
        int index = combo.getSelectedIndex();
        if (index < 0) {
            combo.requestFocusInWindow();
            throw new ValidationException(label + " wajib dipilih.");
        }
        return combo.getItemAt(index);
    }

    // ===== Hook untuk subclass =====

    protected abstract void buildForm(FormPanel form);

    protected abstract Object[] toRow(T item);

    protected abstract T readForm() throws ValidationException;

    protected abstract void fillForm(T item);

    protected abstract void clearForm();

    protected abstract List<T> createSampleData();

    /** Opsional: komponen pencarian/filter di atas tabel. */
    protected void buildToolbar(JPanel toolbar) {
        // Default: tanpa toolbar (panel otomatis disembunyikan)
    }

    /** Opsional: indeks kolom yang diberi pewarnaan status. */
    protected int[] statusColumns() {
        return new int[0];
    }

    /** Opsional: dipanggil setelah data tabel dimuat/berubah. */
    protected void onDataLoaded() {
        // Default: tidak ada aksi tambahan
    }

    /** Opsional: dipanggil saat baris dipilih (item) atau seleksi dihapus (null). */
    protected void onSelectionChanged(T item) {
        // Default: tidak ada aksi tambahan
    }

    // ===== Getter =====

    protected CrudService<T> getService() {
        return service;
    }

    protected CrudButtonBar getButtonBar() {
        return buttonBar;
    }

    protected JTable getTable() {
        return table;
    }

    /** Item yang sedang tampil di tabel, urut sesuai indeks model. */
    protected List<T> getItems() {
        return itemsView;
    }

    /** Salinan seluruh data terakhir dari server/sampel. */
    protected List<T> getCache() {
        return new ArrayList<>(cache);
    }

    protected T getSelectedItem() {
        return selectedItem;
    }

    protected boolean isSampleMode() {
        return sampleMode;
    }
}
