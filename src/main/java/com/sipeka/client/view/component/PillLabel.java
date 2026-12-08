package com.sipeka.client.view.component;

import com.sipeka.client.util.PulseAnimator;
import com.sipeka.client.util.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Badge berbentuk pill/lingkaran dengan dukungan gradient Indigo→Cyan
 * serta dot indikator beranimasi pulse (mis. badge "Online").
 */
public class PillLabel extends JLabel {
    private static final long serialVersionUID = 1L;

    private Color pillBackground = UiTheme.SURFACE_MUTED;
    private Color gradientEndBackground;
    private Color pillBorder = UiTheme.BORDER;
    private float borderStrokeWidth = 1.0f;
    private Color pulseDotColor;
    private int padY = 5;
    private int padX = 12;
    private int arc = 999;

    public PillLabel(String text) {
        this(text, SwingConstants.CENTER, 5, 12);
    }

    public PillLabel(String text, int horizontalAlignment, int padY, int padX) {
        super(text, horizontalAlignment);
        this.padY = padY;
        this.padX = padX;
        setOpaque(false);
        setFont(UiTheme.FONT_SMALL_BOLD);
        setForeground(UiTheme.TEXT_SUBTLE);
        applyPadding();
    }

    public void configure(String text, Color fg, Color bg, Color borderColor) {
        setText(text);
        setForeground(fg);
        this.pillBackground = bg;
        this.gradientEndBackground = null;
        this.pillBorder = borderColor;
        repaint();
    }

    /** Mengatur background gradient diagonal (mis. avatar Indigo → Cyan) dan ketebalan border. */
    public void configureGradient(String text, Color fg, Color startBg, Color endBg,
                                  Color borderColor, float strokeWidth) {
        setText(text);
        setForeground(fg);
        this.pillBackground = startBg;
        this.gradientEndBackground = endBg;
        this.pillBorder = borderColor;
        this.borderStrokeWidth = strokeWidth;
        repaint();
    }

    /** Mengaktifkan/menonaktifkan dot animasi pulse di sisi kiri teks. */
    public void setPulseDot(Color dotColor) {
        this.pulseDotColor = dotColor;
        if (dotColor != null) {
            PulseAnimator.register(this);
        }
        applyPadding();
        revalidate();
        repaint();
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    private void applyPadding() {
        int leftPad = pulseDotColor != null ? padX + 14 : padX;
        setBorder(BorderFactory.createEmptyBorder(padY, leftPad, padY, padX));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int radius = Math.min(arc, h);

            if (pillBackground != null) {
                if (gradientEndBackground != null) {
                    g2.setPaint(new GradientPaint(0, 0, pillBackground, w, h, gradientEndBackground));
                } else {
                    g2.setColor(pillBackground);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));
            }
            if (pillBorder != null && borderStrokeWidth > 0f) {
                g2.setColor(pillBorder);
                g2.setStroke(new java.awt.BasicStroke(borderStrokeWidth));
                float inset = borderStrokeWidth * 0.5f;
                g2.draw(new RoundRectangle2D.Float(inset, inset, w - borderStrokeWidth, h - borderStrokeWidth,
                        radius, radius));
            }
            if (pulseDotColor != null) {
                paintPulsingDot(g2, h);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    private void paintPulsingDot(Graphics2D g2, int height) {
        float pulse = PulseAnimator.currentPulse();
        float centerX = padX + 4.0f;
        float centerY = height / 2.0f;

        float haloRadius = 3.5f + pulse * 3.8f;
        int haloAlpha = Math.max(20, Math.round((1.0f - pulse * 0.7f) * 115));
        g2.setColor(new Color(pulseDotColor.getRed(), pulseDotColor.getGreen(), pulseDotColor.getBlue(), haloAlpha));
        g2.fill(new Ellipse2D.Float(centerX - haloRadius, centerY - haloRadius, haloRadius * 2f, haloRadius * 2f));

        float dotRadius = 3.4f;
        g2.setColor(pulseDotColor);
        g2.fill(new Ellipse2D.Float(centerX - dotRadius, centerY - dotRadius, dotRadius * 2f, dotRadius * 2f));
    }
}
