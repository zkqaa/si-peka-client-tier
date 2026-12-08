package com.sipeka.client.view.component;

import com.sipeka.client.util.NavIcons;
import com.sipeka.client.util.Session;
import com.sipeka.client.util.UiTheme;
import com.sipeka.client.view.AppMenu;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * SRP: sidebar navigasi Dark Esports:
 * background gradient (#0d1117 → #111827), border kanan rgba(99,102,241,0.15),
 * logo SI-PEKA dengan gradient text Indigo → Cyan (#6366f1 → #22d3ee),
 * item aktif gradient Indigo + border-left 3px Cyan #22d3ee, hover halus 0.2s,
 * serta user card rgba(255,255,255,0.04).
 */
public class SidebarPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public static final int SIDEBAR_WIDTH = 238;
    private static final int ICON_TEXT_GAP = 12;
    private static final Color INACTIVE_FG = new Color(0x94A3B8);
    private static final Color HOVER_FG = new Color(0xE2E8F0);
    private static final Color LOGOUT_FG = new Color(0xF87171);

    private static final String LAYOUT_CONSTRAINTS = "wrap 1, fill, insets 20 14 18 14";
    private static final String COLUMN_CONSTRAINTS = "[0::, grow, fill]";
    private static final String ROW_CONSTRAINTS = "[]16[]8[]push[]10[]";

    private final Map<AppMenu, JButton> menuButtons = new EnumMap<>(AppMenu.class);
    private final JButton btnLogout = new LogoutMenuButton("Keluar dari Akun", NavIcons.logout());
    private final boolean aksesKas;
    private transient Consumer<AppMenu> menuListener = menu -> { };
    private transient Runnable logoutListener = () -> { };

    public SidebarPanel(boolean aksesKas) {
        this.aksesKas = aksesKas;
        initializeUI();
        setupEventHandlers();
    }

    private void initializeUI() {
        setOpaque(false);
        setLayout(new MigLayout(LAYOUT_CONSTRAINTS, COLUMN_CONSTRAINTS, ROW_CONSTRAINTS));
        setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));

        add(buildBrandHeader());

        JLabel navCaption = new JLabel("MENU NAVIGASI");
        navCaption.setFont(UiTheme.FONT_SMALL_BOLD);
        navCaption.setForeground(UiTheme.TEXT_MUTED);
        add(navCaption, "gapleft 6");

        add(buildMenuList());
        add(buildUserBadge());
        add(btnLogout);
    }

    private void setupEventHandlers() {
        menuButtons.forEach((menu, button) -> button.addActionListener(e -> menuListener.accept(menu)));
        btnLogout.addActionListener(e -> logoutListener.run());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            int w = getWidth();
            int h = getHeight();
            // Background: linear-gradient(180deg, #0d1117 0%, #111827 100%)
            g2.setPaint(new GradientPaint(0, 0, UiTheme.SIDEBAR_BG, 0, h, UiTheme.SIDEBAR_BG_END));
            g2.fillRect(0, 0, w, h);

            // Border kanan subtle: rgba(99,102,241,0.15)
            g2.setColor(UiTheme.SIDEBAR_BORDER);
            g2.drawLine(w - 1, 0, w - 1, h);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    private JPanel buildBrandHeader() {
        JPanel brand = new JPanel(new MigLayout("insets 0 4 16 4, gapx 12", "[38!][0::, grow, fill]", "[center]"));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.SIDEBAR_BORDER));

        PillLabel iconBadge = new PillLabel("SP", SwingConstants.CENTER, 0, 0);
        iconBadge.setArc(12);
        iconBadge.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 14));
        iconBadge.configureGradient("SP", Color.WHITE, UiTheme.ACCENT, UiTheme.CYAN,
                new Color(99, 102, 241, 110), 1.0f);

        JPanel textStack = new JPanel(new MigLayout("wrap 1, insets 0, gapy 1", "[0::, grow, fill]"));
        textStack.setOpaque(false);
        GradientLogoLabel appTitle = new GradientLogoLabel("SI-PEKA", new Font(UiTheme.FONT_FAMILY, Font.BOLD, 19));
        JLabel appSubtitle = new JLabel("Esports & Kas Manager");
        appSubtitle.setFont(UiTheme.FONT_SMALL);
        appSubtitle.setForeground(UiTheme.TEXT_SUBTLE);
        textStack.add(appTitle);
        textStack.add(appSubtitle);

        brand.add(iconBadge, "w 38!, h 38!");
        brand.add(textStack);
        return brand;
    }

    private JPanel buildMenuList() {
        JPanel menus = new JPanel(new MigLayout("wrap 1, insets 0, gapy 4", COLUMN_CONSTRAINTS));
        menus.setOpaque(false);
        for (AppMenu menu : AppMenu.values()) {
            if (!menu.isAllowed(Session.getRole(), aksesKas)) {
                continue;
            }
            SidebarMenuButton button = new SidebarMenuButton(menu.getLabel(), NavIcons.forMenu(menu));
            menuButtons.put(menu, button);
            menus.add(button);
        }
        return menus;
    }

    private JPanel buildUserBadge() {
        JPanel badge = new JPanel(new MigLayout("wrap 1, insets 12 14 12 14, gapy 3", COLUMN_CONSTRAINTS)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth();
                    int h = getHeight();
                    g2.setColor(UiTheme.SIDEBAR_CARD); // rgba(255,255,255,0.04)
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 20, 20));
                    g2.setColor(UiTheme.SIDEBAR_CARD_BORDER); // rgba(255,255,255,0.08)
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 20, 20));
                } finally {
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);

        String nama = Session.getNama() != null ? Session.getNama() : "Pengguna";
        String role = (Session.getRole() != null ? Session.getRole() : "-")
                + (aksesKas ? " • Akses Kas" : "");

        JLabel lblNama = new JLabel(nama);
        lblNama.setFont(UiTheme.FONT_BODY_BOLD);
        lblNama.setForeground(UiTheme.TEXT_DARK);

        JLabel lblRole = new JLabel(role);
        lblRole.setFont(UiTheme.FONT_SMALL);
        lblRole.setForeground(UiTheme.SIDEBAR_MUTED);

        badge.add(lblNama);
        badge.add(lblRole);
        if (Session.isOfflineMode()) {
            JLabel lblOffline = new JLabel("● Sesi Demo Offline");
            lblOffline.setFont(UiTheme.FONT_SMALL_BOLD);
            lblOffline.setForeground(UiTheme.WARNING_HOVER);
            badge.add(lblOffline);
        }
        return badge;
    }

    /** Menandai menu aktif dengan gradient Indigo + garis kiri 3px Cyan #22d3ee. */
    public void setActiveMenu(AppMenu active) {
        menuButtons.forEach((menu, button) -> {
            if (button instanceof SidebarMenuButton navBtn) {
                navBtn.setActive(menu == active);
            }
        });
    }

    public boolean isMenuVisible(AppMenu menu) {
        return menuButtons.containsKey(menu);
    }

    // ===== Setter listener =====

    public void setOnMenuSelected(Consumer<AppMenu> listener) {
        this.menuListener = Objects.requireNonNull(listener);
    }

    public void setOnLogout(Runnable listener) {
        this.logoutListener = Objects.requireNonNull(listener);
    }

    /** Label teks logo dengan gradient horizontal Indigo (#6366f1) → Cyan (#22d3ee). */
    public static final class GradientLogoLabel extends JLabel {
        private static final long serialVersionUID = 1L;

        public GradientLogoLabel(String text, Font font) {
            super(text);
            setFont(font);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String text = getText();
                int textW = Math.max(1, fm.stringWidth(text));
                int x = getHorizontalAlignment() == SwingConstants.CENTER
                        ? Math.max(0, (getWidth() - textW) / 2)
                        : 0;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.setPaint(new GradientPaint(x, 0, UiTheme.ACCENT, x + textW, 0, UiTheme.CYAN));
                g2.drawString(text, x, y);
            } finally {
                g2.dispose();
            }
        }
    }

    /** Tombol menu sidebar dengan transisi hover 0.2s, gradient aktif, dan border-left 3px #22d3ee. */
    private static final class SidebarMenuButton extends JButton {
        private static final long serialVersionUID = 1L;
        private static final int ARC = 16; // radius 8px

        private boolean active;
        private float hoverProgress;
        private boolean hovered;
        private final Timer hoverTimer;

        SidebarMenuButton(String text, Icon icon) {
            super(text, icon);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(ICON_TEXT_GAP);
            setFont(UiTheme.FONT_BODY);
            setForeground(INACTIVE_FG);
            setMargin(new Insets(10, 14, 10, 14));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            hoverTimer = new Timer(16, e -> stepHoverAnimation());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    if (!hoverTimer.isRunning()) {
                        hoverTimer.start();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    if (!hoverTimer.isRunning()) {
                        hoverTimer.start();
                    }
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setFont(active ? UiTheme.FONT_BODY_BOLD : UiTheme.FONT_BODY);
            updateForegroundColor();
            repaint();
        }

        private void stepHoverAnimation() {
            float target = hovered ? 1.0f : 0.0f;
            float delta = 0.14f; // ~115-180ms smooth transition
            if (Math.abs(hoverProgress - target) <= delta) {
                hoverProgress = target;
                hoverTimer.stop();
            } else {
                hoverProgress += hovered ? delta : -delta;
            }
            updateForegroundColor();
            repaint();
        }

        private void updateForegroundColor() {
            if (active) {
                setForeground(Color.WHITE);
            } else if (hoverProgress > 0.35f) {
                setForeground(HOVER_FG);
            } else {
                setForeground(INACTIVE_FG);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                if (active) {
                    // Active: linear-gradient(135deg, #6366f1, #4f46e5) + border-left 3px #22d3ee
                    g2.setPaint(new GradientPaint(0, 0, UiTheme.ACCENT, w, h, UiTheme.ACCENT_HOVER));
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, ARC, ARC));

                    g2.setColor(UiTheme.CYAN);
                    g2.fill(new RoundRectangle2D.Float(0, 5, 3.2f, h - 10, 3, 3));
                } else if (hoverProgress > 0.01f) {
                    // Hover: rgba(99,102,241,0.12) diinterpolasi mulus
                    int alpha = Math.min(34, Math.round(31 * hoverProgress));
                    g2.setColor(new Color(99, 102, 241, alpha));
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, ARC, ARC));
                }
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** Tombol logout di bagian bawah sidebar dengan aksen danger halus. */
    private static final class LogoutMenuButton extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean hovered;

        LogoutMenuButton(String text, Icon icon) {
            super(text, icon);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(ICON_TEXT_GAP);
            setFont(UiTheme.FONT_BODY);
            setForeground(LOGOUT_FG);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(hovered ? new Color(239, 68, 68, 42) : new Color(239, 68, 68, 20));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
                g2.setColor(new Color(239, 68, 68, hovered ? 85 : 48));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 16, 16));
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
