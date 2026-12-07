package com.sipeka.client.view.master;

import com.sipeka.client.model.CabangGame;
import com.sipeka.client.service.CrudService;
import com.sipeka.client.service.SampleData;
import com.sipeka.client.util.CurrencyFormat;
import com.sipeka.client.util.ValidationException;
import com.sipeka.client.view.component.AbstractCrudTab;
import com.sipeka.client.view.component.FormPanel;
import com.sipeka.client.view.component.UiFactory;

import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.util.List;
import java.util.Locale;

/**
 * Tab "Cabang Game" — CRUD cabang_game: nama game, ukuran tim inti, biaya registrasi (/api/cabang-game).
 */
public final class CabangGameTab extends AbstractCrudTab<CabangGame> {
    private static final long serialVersionUID = 1L;

    private static final String ENDPOINT = "/cabang-game";
    private static final String[] COLUMNS = {"ID", "Nama Game", "Singkatan", "Ukuran Tim Inti", "Biaya Registrasi"};
    private static final int DEFAULT_TEAM_SIZE = 5;
    private static final int MAX_TEAM_SIZE = 10;

    private final JTextField txtNamaGame = UiFactory.createTextField("Contoh: Mobile Legends: Bang Bang");
    private final JTextField txtSingkatan = UiFactory.createTextField("Contoh: MLBB");
    private final JSpinner spnUkuranTim = new JSpinner(new SpinnerNumberModel(DEFAULT_TEAM_SIZE, 1, MAX_TEAM_SIZE, 1));
    private final JTextField txtBiaya = UiFactory.createTextField("Contoh: 150.000");

    public CabangGameTab() {
        super("Master Cabang Game", new CrudService<>(ENDPOINT, CabangGame.class), COLUMNS);
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    @Override
    protected void buildForm(FormPanel form) {
        form.addField("Nama Game", txtNamaGame);
        form.addField("Singkatan", txtSingkatan);
        form.addField("Ukuran Tim Inti", spnUkuranTim);
        form.addField("Biaya Registrasi (Rp)", txtBiaya);
    }

    @Override
    protected Object[] toRow(CabangGame game) {
        return new Object[]{
                game.getId(),
                game.getNamaGame(),
                game.getSingkatan(),
                game.getUkuranTimInti(),
                CurrencyFormat.format(game.getBiayaRegistrasi())
        };
    }

    @Override
    protected CabangGame readForm() throws ValidationException {
        String nama = requireText(txtNamaGame, "Nama Game");
        String singkatan = requireText(txtSingkatan, "Singkatan").toUpperCase(Locale.ROOT);
        int ukuran = (Integer) spnUkuranTim.getValue();
        return new CabangGame(0, nama, singkatan, ukuran, CurrencyFormat.parse(txtBiaya.getText(), "Biaya Registrasi"));
    }

    @Override
    protected void fillForm(CabangGame game) {
        txtNamaGame.setText(game.getNamaGame());
        txtSingkatan.setText(game.getSingkatan());
        spnUkuranTim.setValue(Math.max(1, Math.min(MAX_TEAM_SIZE, game.getUkuranTimInti())));
        txtBiaya.setText(CurrencyFormat.formatPlain(game.getBiayaRegistrasi()));
    }

    @Override
    protected void clearForm() {
        txtNamaGame.setText("");
        txtSingkatan.setText("");
        spnUkuranTim.setValue(DEFAULT_TEAM_SIZE);
        txtBiaya.setText("");
        txtNamaGame.requestFocusInWindow();
    }

    @Override
    protected List<CabangGame> createSampleData() {
        return SampleData.cabangGames();
    }
}
