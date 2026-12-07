package com.sipeka.client.view.component;

import com.sipeka.client.model.Identifiable;
import com.sipeka.client.util.UiTheme;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.RowSorter;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.awt.Cursor;
import java.util.List;

/**
 * View dasar untuk satu tab CRUD (pola MVC murni):
 * hanya menyusun komponen Swing (judul, form, tombol CRUD, toolbar, JTable, status bar)
 * dan menyediakan method pembaruan UI serta getter komponen bagi Controller.
 * <p>
 * Kelas ini sama sekali tidak memanggil API, Service, maupun SwingWorker.
 *
 * @param <T> tipe model entitas yang ditampilkan pada tabel & form
 */
public abstract class AbstractCrudTab<T extends Identifiable> extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String CARD_LAYOUT = "fill, wrap 1, insets 20, gapy 12, hidemode 3";
    private static final String CARD_COLUMNS = "[grow,fill]";
    private static final String CARD_ROWS = "[][][][][grow,fill][]";

    private final FormPanel formPanel = new FormPanel();
    private final CrudButtonBar buttonBar = new CrudButtonBar();
    private final JPanel toolbarPanel = new JPanel(new MigLayout("insets 0, gapx 8"));
    private final ReadOnlyTableModel tableModel;
    private final JTable table;
    private final JLabel lblTitle;
    private final JLabel lblStatus = new JLabel(" ");

    protected AbstractCrudTab(String title, String[] columns) {
        this.tableModel = new ReadOnlyTableModel(columns);
        this.table = new JTable(tableModel);
        this.lblTitle = UiFactory.createTitle(title);
    }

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

    // ===== Method pembaruan tampilan (dipanggil oleh Controller di EDT) =====

    /** Mengganti seluruh isi JTable dengan daftar item terbaru. */
    public void setTableData(List<T> data) {
        tableModel.setRowCount(0);
        appendTableData(data);
    }

    /** Menambahkan baris ke JTable tanpa menghapus baris sebelumnya. */
    public void appendTableData(List<T> chunk) {
        for (T item : chunk) {
            tableModel.addRow(toRow(item));
        }
    }

    public void clearTable() {
        tableModel.setRowCount(0);
    }

    public void clearSelection() {
        table.clearSelection();
    }

    /** Mengembalikan indeks baris model yang dipilih, atau -1 jika belum ada seleksi. */
    public int getSelectedModelRowIndex() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    public int getVisibleRowCount() {
        return table.getRowCount();
    }

    @SuppressWarnings("unchecked")
    public void applyRowFilter(RowFilter<TableModel, Integer> filter) {
        RowSorter<? extends TableModel> sorter = table.getRowSorter();
        if (sorter instanceof TableRowSorter<?>) {
            ((TableRowSorter<TableModel>) sorter).setRowFilter(filter);
        }
    }

    public void setEditMode(boolean editing) {
        buttonBar.setEditMode(editing);
    }

    public void setBusy(boolean busy, String statusMessage) {
        buttonBar.setBusy(busy);
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        if (statusMessage != null) {
            showStatus(statusMessage, UiTheme.TEXT_MUTED);
        }
    }

    public void showStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }

    public void showWarningDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmDelete(String itemLabel, int id) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus data \"" + itemLabel + "\" (ID " + id + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    // ===== Kontrak tampilan untuk subclass View =====

    protected abstract void buildForm(FormPanel form);

    protected abstract Object[] toRow(T item);

    public abstract void fillForm(T item);

    public abstract void clearForm();

    /** Opsional: komponen filter/pencarian di atas tabel. */
    protected void buildToolbar(JPanel toolbar) {
        // Default: tanpa toolbar
    }

    /** Opsional: indeks kolom yang diberi pewarnaan status. */
    protected int[] statusColumns() {
        return new int[0];
    }

    // ===== Getter komponen UI =====

    public CrudButtonBar getButtonBar() {
        return buttonBar;
    }

    public JTable getTable() {
        return table;
    }
}
