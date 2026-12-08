package com.sipeka.client.view.component;

import com.sipeka.client.util.PulseAnimator;
import com.sipeka.client.util.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;

/**
 * Renderer badge/status pill Dark Esports (border-radius 20px, padding 2px 10px, 12px bold),
 * termasuk animasi pulse merah untuk status LIVE.
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;
    private static final Border CELL_PADDING = BorderFactory.createEmptyBorder(0, 12, 0, 12);

    private record BadgePalette(Color fg, Color bg, Color border, boolean pulse) {
    }

    private transient BadgePalette palette;
    private String rawText = "";

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, "", isSelected, false, row, column);
        setBorder(CELL_PADDING);
        rawText = value == null ? "" : String.valueOf(value).trim();
        palette = rawText.isEmpty() || "-".equals(rawText) ? null : resolvePalette(rawText);
        if (palette != null && palette.pulse() && table != null) {
            PulseAnimator.register(table);
        }
        setFont(UiTheme.FONT_SMALL_BOLD);
        if (isSelected) {
            setBackground(UiTheme.TABLE_ROW_SELECTED);
        } else if (ModernCellRenderer.isHoveredRow(table, row)) {
            setBackground(UiTheme.TABLE_ROW_HOVER);
        } else {
            setBackground(UiTheme.CARD_BG);
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (rawText.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();

            if (palette == null) {
                g2.setColor(UiTheme.TEXT_MUTED);
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(rawText, 12, textY);
                return;
            }

            int padX = 10;
            int dotExtra = palette.pulse() ? 11 : 0;
            int pillH = 22;
            int textW = fm.stringWidth(rawText);
            int pillW = Math.min(textW + padX * 2 + dotExtra, Math.max(24, getWidth() - 16));
            int pillX = 12;
            int pillY = (getHeight() - pillH) / 2;

            g2.setColor(palette.bg());
            g2.fill(new RoundRectangle2D.Float(pillX, pillY, pillW, pillH, 22, 22));
            g2.setColor(palette.border());
            g2.draw(new RoundRectangle2D.Float(pillX + 0.5f, pillY + 0.5f, pillW - 1f, pillH - 1f, 22, 22));

            int textX = pillX + Math.max(8, (pillW - textW + dotExtra) / 2);
            if (palette.pulse()) {
                float pulse = PulseAnimator.currentPulse();
                float cx = pillX + 10.5f;
                float cy = pillY + pillH / 2.0f;
                float haloR = 3.0f + pulse * 3.0f;
                int alpha = Math.max(25, Math.round((1.0f - pulse * 0.7f) * 120));
                g2.setColor(new Color(palette.fg().getRed(), palette.fg().getGreen(), palette.fg().getBlue(), alpha));
                g2.fill(new Ellipse2D.Float(cx - haloR, cy - haloR, haloR * 2f, haloR * 2f));
                g2.setColor(palette.fg());
                g2.fill(new Ellipse2D.Float(cx - 2.8f, cy - 2.8f, 5.6f, 5.6f));
                textX = pillX + 18;
            }

            g2.setColor(palette.fg());
            int textY = pillY + (pillH - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(rawText, textX, textY);
        } finally {
            g2.dispose();
        }
    }

    private static BadgePalette resolvePalette(String value) {
        String text = value.toUpperCase(Locale.ROOT);
        if ("LIVE".equals(text)) {
            return new BadgePalette(UiTheme.DANGER, UiTheme.DANGER_BG, UiTheme.DANGER_BORDER, true);
        }
        if (text.startsWith("BELUM_MULAI") || text.startsWith("CADANGAN") || text.startsWith("PENDING")
                || text.startsWith("MENUNGGU")) {
            return new BadgePalette(UiTheme.WARNING_HOVER, UiTheme.WARNING_BG, UiTheme.WARNING_BORDER, false);
        }
        if (text.startsWith("BELUM") || text.startsWith("NONAKTIF") || text.startsWith("FALSE")
                || text.startsWith("DITOLAK") || text.startsWith("ELIMINASI")) {
            return new BadgePalette(UiTheme.DANGER_SOFT, UiTheme.DANGER_BG, UiTheme.DANGER_BORDER, false);
        }
        if (text.startsWith("TERJADWAL") || text.startsWith("INTI") || text.startsWith("BERLANGSUNG")) {
            return new BadgePalette(UiTheme.ACCENT_LIGHT, UiTheme.ACCENT_TINT, UiTheme.ACCENT_BORDER, false);
        }
        // SELESAI, TRUE, AKTIF, LUNAS, LAYAK TANDING, TERVALIDASI, LOLOS PLAYOFFS
        return new BadgePalette(UiTheme.SUCCESS, UiTheme.SUCCESS_BG, UiTheme.SUCCESS_BORDER, false);
    }
}
