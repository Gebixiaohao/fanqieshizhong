package com.fanqieshizhong.ui;

import com.fanqieshizhong.model.TimerModel;
import com.fanqieshizhong.model.TimerModel.Mode;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

public class TimerPanel extends JPanel {

    // ── Colour palette (light warm tone) ────────────────────
    private static final Color CLR_BG           = new Color(0xF5F1EC);
    private static final Color CLR_RING_TRACK   = new Color(0xE8E3DC);
    private static final Color CLR_WORK         = new Color(0xC47A5A);
    private static final Color CLR_BREAK        = new Color(0x7A9E8E);
    private static final Color CLR_TEXT         = new Color(0x3C3630);
    private static final Color CLR_MUTED        = new Color(0x9A9590);

    private static final int   RING_RADIUS      = 372;
    private static final float RING_STROKE      = 21f;
    private static final double CIRCUMFERENCE   = 2.0 * Math.PI * RING_RADIUS;

    private final TimerModel model;
    private final Timer animTimer;

    private double animatedProgress = 1.0;
    private double targetProgress = 1.0;
    private float pulsePhase = 0f;

    public TimerPanel(TimerModel model) {
        this.model = model;
        setOpaque(false);
        setPreferredSize(new Dimension(900, 900));

        animTimer = new Timer(16, this::onAnimTick);
        animTimer.start();

        model.addListener(evt -> {
            if (TimerModel.PROP_REMAINING.equals(evt.getPropertyName())) {
                targetProgress = model.getProgress();
            }
            if (TimerModel.PROP_MODE.equals(evt.getPropertyName())) {
                targetProgress = 1.0;
                animatedProgress = 1.0;
            }
            repaint();
        });
    }

    private void onAnimTick(ActionEvent e) {
        double diff = targetProgress - animatedProgress;
        if (Math.abs(diff) < 0.0005) {
            animatedProgress = targetProgress;
        } else {
            animatedProgress += diff * 0.18;
        }

        pulsePhase += 0.05f;
        if (model.isRunning() && model.getRemaining() > 0) {
            repaint();
        } else if (Math.abs(diff) > 0.0005) {
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        int cy = h / 2;
        int ringSize = RING_RADIUS * 2;

        boolean isWork = model.getMode() == Mode.WORK;
        Color accent = isWork ? CLR_WORK : CLR_BREAK;

        // ── Outer glow when running ────────────────────────
        if (model.isRunning() && model.getRemaining() > 0) {
            float glowAlpha = 0.06f + (float) (Math.sin(pulsePhase) * 0.03f);
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(),
                    (int) (glowAlpha * 255)));
            g2.setStroke(new BasicStroke(60f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(cx - ringSize / 2 - 30, cy - ringSize / 2 - 30, ringSize + 60, ringSize + 60);
        }

        // ── Track ring ────────────────────────────────────
        g2.setColor(CLR_RING_TRACK);
        g2.setStroke(new BasicStroke(RING_STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(cx - ringSize / 2, cy - ringSize / 2, ringSize, ringSize);

        // ── Progress arc ──────────────────────────────────
        double progress = model.isRunning() ? animatedProgress : model.getProgress();
        if (progress > 0.001) {
            double extent = -progress * 360.0;
            double start = 90.0;

            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
            g2.setStroke(new BasicStroke(RING_STROKE + 9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Arc2D shadowArc = new Arc2D.Double(
                    cx - ringSize / 2.0 - 3, cy - ringSize / 2.0 - 3,
                    ringSize + 6, ringSize + 6,
                    start, extent, Arc2D.OPEN);
            g2.draw(shadowArc);

            g2.setColor(accent);
            g2.setStroke(new BasicStroke(RING_STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Arc2D progressArc = new Arc2D.Double(
                    cx - ringSize / 2.0, cy - ringSize / 2.0,
                    ringSize, ringSize,
                    start, extent, Arc2D.OPEN);
            g2.draw(progressArc);

            // Endpoint dot
            double angleRad = Math.toRadians(start + extent);
            double dotX = cx + (ringSize / 2.0) * Math.cos(angleRad);
            double dotY = cy - (ringSize / 2.0) * Math.sin(angleRad);
            g2.setColor(accent.brighter());
            g2.fill(new Ellipse2D.Double(dotX - 12, dotY - 12, 24, 24));
        }

        // ── Time text ─────────────────────────────────────
        int remaining = model.getRemaining();
        int mins = remaining / 60;
        int secs = remaining % 60;
        String timeStr = String.format("%02d:%02d", mins, secs);

        g2.setFont(loadTimeFont());
        g2.setColor(CLR_TEXT);
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(timeStr);
        g2.drawString(timeStr, cx - textW / 2f, cy + fm.getAscent() / 2f - 6);

        // ── Status label ──────────────────────────────────
        String status;
        if (!model.isRunning() && model.getRemaining() == model.getTotalSeconds()) {
            status = "准备开始";
        } else if (!model.isRunning()) {
            status = "已暂停";
        } else {
            switch (model.getMode()) {
                case WORK:        status = "专注中"; break;
                case SHORT_BREAK: status = "短休息"; break;
                case LONG_BREAK:  status = "长休息"; break;
                default:          status = "";       break;
            }
        }

        g2.setFont(new Font("Serif", Font.PLAIN, 36));
        g2.setColor(CLR_MUTED);
        FontMetrics sfm = g2.getFontMetrics();
        int sw = sfm.stringWidth(status);
        g2.drawString(status, cx - sw / 2f, cy + fm.getAscent() / 2f + 60);

        g2.dispose();
    }

    private Font loadTimeFont() {
        Font[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts();
        for (Font f : available) {
            String name = f.getFontName();
            if (name.contains("Garamond") || name.contains("Baskerville")
                    || name.contains("Palatino") || name.contains("Georgia")) {
                return f.deriveFont(Font.PLAIN, 216f);
            }
        }
        return new Font("Serif", Font.PLAIN, 216);
    }

    public void stopAnimation() {
        if (animTimer != null) animTimer.stop();
    }
}
