package com.sipeka.client.view.component;

import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Baris tombol CRUD standar: Simpan | Ubah | Hapus | Bersihkan Form | Refresh ... [tombol tambahan].
 * Hanya menyusun komponen UI dan mengatur state enabled tombol (tanpa listener bisnis).
 */
public class CrudButtonBar extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JButton btnSimpan = UiFactory.createPrimaryButton("Simpan");
    private final JButton btnUbah = UiFactory.createSecondaryButton("Ubah");
    private final JButton btnHapus = UiFactory.createDangerButton("Hapus");
    private final JButton btnBersihkan = UiFactory.createSecondaryButton("Bersihkan Form");
    private final JButton btnRefresh = UiFactory.createSecondaryButton("Refresh");
    private final JPanel extraPanel = new JPanel(new MigLayout("insets 0, gapx 8"));
    private boolean editMode;

    public CrudButtonBar() {
        super(new MigLayout("insets 0, gapx 8", "[][][][][]push[]"));
        initializeUI();
    }

    private void initializeUI() {
        setOpaque(false);
        extraPanel.setOpaque(false);
        add(btnSimpan);
        add(btnUbah);
        add(btnHapus);
        add(btnBersihkan);
        add(btnRefresh);
        add(extraPanel);
        setEditMode(false);
    }

    public void addExtraComponent(JComponent component) {
        extraPanel.add(component);
    }

    /** Mode tambah: Simpan aktif. Mode edit (baris dipilih): Ubah & Hapus aktif. */
    public void setEditMode(boolean editing) {
        this.editMode = editing;
        btnSimpan.setEnabled(!editing);
        btnUbah.setEnabled(editing);
        btnHapus.setEnabled(editing);
        btnBersihkan.setEnabled(true);
        btnRefresh.setEnabled(true);
    }

    /** Menonaktifkan tombol selama request berjalan, lalu memulihkan state sebelumnya. */
    public void setBusy(boolean busy) {
        if (busy) {
            btnSimpan.setEnabled(false);
            btnUbah.setEnabled(false);
            btnHapus.setEnabled(false);
            btnBersihkan.setEnabled(false);
            btnRefresh.setEnabled(false);
        } else {
            setEditMode(editMode);
        }
    }

    // ===== Getter =====

    public JButton getBtnSimpan() {
        return btnSimpan;
    }

    public JButton getBtnUbah() {
        return btnUbah;
    }

    public JButton getBtnHapus() {
        return btnHapus;
    }

    public JButton getBtnBersihkan() {
        return btnBersihkan;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }
}
