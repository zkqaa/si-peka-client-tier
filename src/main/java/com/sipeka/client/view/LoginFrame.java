package com.sipeka.client.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.sipeka.client.api.ApiClient;
import com.sipeka.client.api.ApiException;
import com.sipeka.client.model.LoginResult;
import com.sipeka.client.service.AuthService;
import com.sipeka.client.util.ErrorHandler;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.component.UiFactory;
import com.sipeka.client.worker.ApiWorker;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.net.HttpURLConnection;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Form login: POST /api/auth/login (via SwingWorker), simpan ke Session, lalu buka MainFrame.
 * Jika server API belum aktif, user dapat masuk Mode Offline memakai akun demo.
 */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(LoginFrame.class.getName());

    private static final String FORM_LAYOUT = "wrap 1, align center center, gapy 6";
    private static final String FORM_COLUMNS = "[320!,fill]";
    private static final String BTN_LOGIN_TEXT = "Masuk";

    private final transient AuthService authService = new AuthService();
    private final JTextField txtUsername = UiFactory.createTextField("Masukkan username");
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnLogin = UiFactory.createPrimaryButton(BTN_LOGIN_TEXT);
    private final JLabel lblStatus = new JLabel(" ");

    public LoginFrame() {
        initializeUI();
        setupEventHandlers();
        loadInitialData();
    }

    private void initializeUI() {
        setTitle("Login — SI-PEKA");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 560);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setLayout(new MigLayout("fill, insets 0, gap 0", "[45%,fill][grow,fill]", "[grow,fill]"));
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    private void setupEventHandlers() {
        btnLogin.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(btnLogin); // Enter pada field langsung login
    }

    private void loadInitialData() {
        showStatus("Server API: " + ApiClient.getInstance().getBaseUrl(), UiTheme.TEXT_MUTED);
        SwingUtilities.invokeLater(txtUsername::requestFocusInWindow);
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new MigLayout("wrap 1, insets 48, gapy 8", "[grow,fill]", "push[][]24[][]push"));
        brand.setBackground(UiTheme.SIDEBAR_BG);
        brand.add(UiFactory.createLabel("SI-PEKA", "h00", Color.WHITE));
        brand.add(UiFactory.createLabel("Sistem Pengelolaan Kompetisi Esports & Kas", "h4", UiTheme.ACCENT_SOFT));
        brand.add(UiFactory.createLabel("<html>Kelola peserta, jadwal liga & playoff, klasemen,"
                + " serta kas internal panitia dalam satu aplikasi.</html>", "medium", UiTheme.SIDEBAR_TEXT));
        brand.add(UiFactory.createLabel("Polindra Esports League • 2026", "small", new Color(0x94A3B8)));
        return brand;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new MigLayout(FORM_LAYOUT, FORM_COLUMNS));
        form.setBackground(Color.WHITE);
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");

        form.add(UiFactory.createLabel("Masuk ke Akun Anda", "h2", UiTheme.TEXT_DARK));
        form.add(UiFactory.createMuted("Panitia, bendahara, operator, atau peserta."), "gapbottom 18");
        form.add(new JLabel("Username"));
        form.add(txtUsername);
        form.add(new JLabel("Password"), "gaptop 8");
        form.add(txtPassword);
        form.add(btnLogin, "gaptop 18, h 38!");
        form.add(lblStatus);
        return form;
    }

    // ===== Method bisnis =====

    private void attemptLogin() {
        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();
        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            showStatus("Username dan password wajib diisi.", UiTheme.DANGER);
            return;
        }
        setLoading(true);
        ApiWorker.run(() -> authService.login(username, password),
                result -> {
                    Arrays.fill(password, '\0');
                    openMainFrame(result);
                },
                error -> handleLoginFailure(error, username, password));
    }

    private void handleLoginFailure(Exception error, String username, char[] password) {
        try {
            setLoading(false);
            System.err.println("[LoginFrame] Login gagal (" + ApiClient.getInstance().getBaseUrl() + "): " + error.getMessage());
            error.printStackTrace();
            if (isInvalidCredential(error)) {
                showStatus("Username atau password salah.", UiTheme.DANGER);
                txtPassword.selectAll();
                txtPassword.requestFocusInWindow();
            } else if (ErrorHandler.canUseSampleData(error)) {
                offerOfflineLogin(username, password);
            } else {
                LOGGER.log(Level.WARNING, "Login gagal", error);
                showStatus(ErrorHandler.describe(error), UiTheme.DANGER);
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static boolean isInvalidCredential(Exception error) {
        return error instanceof ApiException apiError
                && (apiError.getStatusCode() == HttpURLConnection.HTTP_UNAUTHORIZED
                || apiError.getStatusCode() == HttpURLConnection.HTTP_FORBIDDEN);
    }

    private void offerOfflineLogin(String username, char[] password) {
        int choice = JOptionPane.showConfirmDialog(this,
                "<html>Server API <b>" + ApiClient.getInstance().getBaseUrl() + "</b> belum aktif.<br>"
                        + "Masuk dengan <b>Mode Offline</b> (akun demo &amp; data sampel)?<br><br>"
                        + "Akun demo: admin/admin123, bendahara/bendahara123,<br>"
                        + "operator/operator123, peserta/peserta123</html>",
                "Server Tidak Tersedia", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            showStatus("Server API belum aktif. Jalankan server PHP lalu coba lagi.", UiTheme.WARNING);
            return;
        }
        authService.loginOffline(username, password).ifPresentOrElse(
                this::openMainFrame,
                () -> showStatus("Akun demo tidak dikenal (lihat daftar akun demo).", UiTheme.DANGER));
    }

    private void openMainFrame(LoginResult result) {
        if (!result.user().isActiveAccount()) {
            setLoading(false);
            showStatus("Akun Anda dinonaktifkan. Hubungi panitia.", UiTheme.DANGER);
            return;
        }
        Session.start(result);
        dispose();
        new MainFrame().setVisible(true);
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "Memproses..." : BTN_LOGIN_TEXT);
        txtUsername.setEnabled(!loading);
        txtPassword.setEnabled(!loading);
        setCursor(Cursor.getPredefinedCursor(loading ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        if (loading) {
            showStatus("Menghubungi server...", UiTheme.TEXT_MUTED);
        }
    }

    private void showStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }
}
