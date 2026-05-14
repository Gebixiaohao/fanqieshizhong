package com.fanqieshizhong.ui;

import com.fanqieshizhong.audio.AlarmPlayer;
import com.fanqieshizhong.model.TimerModel;
import com.fanqieshizhong.model.TimerModel.Mode;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Main application window — a refined, Japanese-modernist Pomodoro timer.
 *
 * Design direction: warm minimalism with earthy tones, generous negative space,
 * subtle textures, and smooth animated transitions. Dark and warm — like a
 * quiet evening study.
 */
public class MainFrame extends JFrame {

    private static final Color CLR_BG = new Color(0xF5F1EC);

    private final TimerModel model;
    private final AlarmPlayer alarm;
    private final TimerPanel timerPanel;
    private final ControlPanel controlPanel;

    private javax.swing.Timer tickTimer;

    public MainFrame() {
        model = new TimerModel();
        alarm = new AlarmPlayer();

        // ── Frame setup ────────────────────────────────────
        setTitle("番茄时钟");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // ── Content pane with custom background ────────────
        JPanel contentPane = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(CLR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Subtle radial warmth — soft gradient from centre
                int cx = getWidth() / 2;
                int cy = getHeight() / 3;
                Paint grain = new RadialGradientPaint(
                        cx, cy, Math.max(getWidth(), getHeight()) * 0.7f,
                        new float[]{0f, 1f},
                        new Color[]{new Color(0xFFFCF8), CLR_BG}
                );
                g2.setPaint(grain);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };
        contentPane.setOpaque(false);
        setContentPane(contentPane);

        // ── Title ──────────────────────────────────────────
        JLabel title = new JLabel("番茄时钟", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.PLAIN, 60));
        title.setForeground(new Color(0x3C3630));
        title.setBorder(BorderFactory.createEmptyBorder(96, 0, 0, 0));
        contentPane.add(title, BorderLayout.NORTH);

        // ── Centre: Timer ring + controls ──────────────────
        JPanel centre = new JPanel();
        centre.setOpaque(false);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));

        centre.add(Box.createVerticalStrut(72));

        // Timer ring
        timerPanel = new TimerPanel(model);
        timerPanel.setAlignmentX(CENTER_ALIGNMENT);
        centre.add(timerPanel);

        // Controls (tabs, buttons, settings)
        controlPanel = new ControlPanel(model);
        controlPanel.setAlignmentX(CENTER_ALIGNMENT);
        centre.add(controlPanel);

        centre.add(Box.createVerticalStrut(108));
        contentPane.add(centre, BorderLayout.CENTER);

        // ── Wire button actions ────────────────────────────
        controlPanel.getToggleButton().addActionListener(e -> toggleTimer());
        controlPanel.getResetButton().addActionListener(e  -> resetTimer());
        controlPanel.getSkipButton().addActionListener(e   -> skipTimer());

        // ── Keyboard shortcuts ─────────────────────────────
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() != KeyEvent.KEY_PRESSED) return false;

            switch (e.getKeyCode()) {
                case KeyEvent.VK_SPACE: e.consume(); toggleTimer(); return true;
                case KeyEvent.VK_R:     e.consume(); resetTimer();  return true;
                case KeyEvent.VK_S:     e.consume(); skipTimer();   return true;
                case KeyEvent.VK_1:     e.consume(); model.setMode(Mode.WORK);        return true;
                case KeyEvent.VK_2:     e.consume(); model.setMode(Mode.SHORT_BREAK); return true;
                case KeyEvent.VK_3:     e.consume(); model.setMode(Mode.LONG_BREAK);  return true;
            }
            return false;
        });

        // ── Tick timer (1 second interval) ─────────────────
        tickTimer = new javax.swing.Timer(1000, e -> {
            boolean finished = model.tick();
            if (finished) {
                onSessionEnd();
            }
        });
        tickTimer.setInitialDelay(0);

        // ── Finish ─────────────────────────────────────────
        pack();
        setSize(1260, 2340);
        setLocationRelativeTo(null);
    }

    // ── Timer actions ──────────────────────────────────────────

    private void toggleTimer() {
        if (model.isRunning()) {
            model.setRunning(false);
            tickTimer.stop();
        } else {
            model.setRunning(true);
            tickTimer.start();
        }
    }

    private void resetTimer() {
        tickTimer.stop();
        model.reset();
        controlPanel.getToggleButton().repaint();
    }

    private void skipTimer() {
        tickTimer.stop();
        Mode current = model.getMode();
        if (current == Mode.WORK) {
            model.setSessions(model.getSessions() + 1);
        }
        Mode next = current == Mode.WORK ? Mode.SHORT_BREAK : Mode.WORK;
        model.setMode(next);
    }

    private void onSessionEnd() {
        tickTimer.stop();
        model.setRunning(false);

        // Play alarm melody
        alarm.playAlarm();

        // Increment session count if work was completed
        if (model.getMode() == Mode.WORK) {
            model.setSessions(model.getSessions() + 1);
        }

        // Auto-switch: work → short break, short break → work
        Mode next = model.getMode() == Mode.WORK ? Mode.SHORT_BREAK : Mode.WORK;
        model.setMode(next);

        // Auto-start the next session
        model.setRunning(true);
        tickTimer.start();
    }

    // ── Lifecycle ──────────────────────────────────────────────

    @Override
    public void dispose() {
        timerPanel.stopAnimation();
        if (tickTimer != null) tickTimer.stop();
        alarm.stop();
        super.dispose();
    }
}
