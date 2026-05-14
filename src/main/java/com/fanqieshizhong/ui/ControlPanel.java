package com.fanqieshizhong.ui;

import com.fanqieshizhong.model.TimerModel;
import com.fanqieshizhong.model.TimerModel.Mode;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class ControlPanel extends JPanel {

    // ── Colours (light warm tone) ──────────────────────────
    private static final Color CLR_BG          = new Color(0xF5F1EC);
    private static final Color CLR_SURFACE     = new Color(0xFFFFFF);
    private static final Color CLR_BORDER      = new Color(0xD8D3CC);
    private static final Color CLR_TEXT        = new Color(0x3C3630);
    private static final Color CLR_MUTED       = new Color(0x9A9590);
    private static final Color CLR_WORK        = new Color(0xC47A5A);
    private static final Color CLR_BREAK       = new Color(0x7A9E8E);

    private final TimerModel model;

    private final JLabel sessionLabel;
    private final JButton btnWork, btnShort, btnLong;
    private final JButton btnToggle, btnReset, btnSkip;
    private final JSpinner spinWork, spinShort, spinLong;
    private Font iconFont;

    public ControlPanel(TimerModel model) {
        this.model = model;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        loadIconFont();

        // ── Mode tabs ──────────────────────────────────────
        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tabBar.setOpaque(false);

        btnWork  = createTab("专注", Mode.WORK);
        btnShort = createTab("短休息", Mode.SHORT_BREAK);
        btnLong  = createTab("长休息", Mode.LONG_BREAK);

        // Group tabs visually
        JPanel tabGroup = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CLR_SURFACE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 42, 42));
                g2.setColor(CLR_BORDER);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 42, 42));
                g2.dispose();
            }
        };
        tabGroup.setOpaque(false);
        tabGroup.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 12));
        tabGroup.add(btnWork);
        tabGroup.add(btnShort);
        tabGroup.add(btnLong);
        tabGroup.setMaximumSize(new Dimension(1020, 126));
        tabGroup.setPreferredSize(new Dimension(1020, 126));

        tabBar.add(tabGroup);

        add(Box.createVerticalStrut(108));
        add(tabBar);
        add(Box.createVerticalStrut(24));

        // ── Control buttons ────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 42, 0));
        btnRow.setOpaque(false);

        btnReset = createCircleButton("↺", "重置 (R)");
        btnToggle = createPlayButton();
        btnSkip  = createCircleButton("⏭", "跳过 (S)");

        btnRow.add(btnReset);
        btnRow.add(btnToggle);
        btnRow.add(btnSkip);

        add(Box.createVerticalStrut(72));
        add(btnRow);
        add(Box.createVerticalStrut(60));

        // ── Session counter ────────────────────────────────
        sessionLabel = new JLabel("已完成 0 个番茄", SwingConstants.CENTER);
        sessionLabel.setFont(new Font("Serif", Font.PLAIN, 39));
        sessionLabel.setForeground(CLR_MUTED);
        sessionLabel.setAlignmentX(CENTER_ALIGNMENT);
        add(sessionLabel);
        add(Box.createVerticalStrut(84));

        // ── Settings ───────────────────────────────────────
        JPanel settingsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 72, 0));
        settingsRow.setOpaque(false);

        settingsRow.add(createSettingGroup("专注", spinWork  = createDurationSpinner(25)));
        settingsRow.add(createSettingGroup("短休", spinShort = createDurationSpinner(5)));
        settingsRow.add(createSettingGroup("长休", spinLong  = createDurationSpinner(15)));

        add(settingsRow);

        // ── Listeners ──────────────────────────────────────
        btnWork.addActionListener(new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { model.setMode(Mode.WORK); }
        });
        btnShort.addActionListener(new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { model.setMode(Mode.SHORT_BREAK); }
        });
        btnLong.addActionListener(new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { model.setMode(Mode.LONG_BREAK); }
        });

        spinWork.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                model.setWorkDuration((Integer) spinWork.getValue());
            }
        });
        spinShort.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                model.setShortBreakDuration((Integer) spinShort.getValue());
            }
        });
        spinLong.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                model.setLongBreakDuration((Integer) spinLong.getValue());
            }
        });

        model.addListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                String name = evt.getPropertyName();
                if (TimerModel.PROP_MODE.equals(name)) {
                    updateTabHighlights();
                } else if (TimerModel.PROP_RUNNING.equals(name)) {
                    updateToggleAppearance();
                } else if (TimerModel.PROP_SESSIONS.equals(name)) {
                    sessionLabel.setText("已完成 " + model.getSessions() + " 个番茄");
                }
            }
        });

        updateTabHighlights();
        updateToggleAppearance();
    }

    // ── Tab buttons ────────────────────────────────────────────

    private JButton createTab(String text, Mode mode) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Serif", Font.PLAIN, 39));
        btn.setForeground(CLR_MUTED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(288, 90));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (model.getMode() != mode) btn.setForeground(CLR_TEXT);
            }
            public void mouseExited(MouseEvent e) {
                if (model.getMode() != mode) btn.setForeground(CLR_MUTED);
            }
        });

        btn.setUI(new BasicButtonUI() {
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                AbstractButton b = (AbstractButton) c;
                boolean active = model.getMode() == mode;

                if (active) {
                    Color accent = mode == Mode.WORK ? CLR_WORK : CLR_BREAK;
                    g2.setColor(accent);
                    g2.fill(new RoundRectangle2D.Double(6, 6, c.getWidth() - 12, c.getHeight() - 12, 27, 27));
                    b.setForeground(Color.WHITE);
                }

                super.paint(g, c);
                g2.dispose();
            }
        });

        return btn;
    }

    private void updateTabHighlights() {
        Mode current = model.getMode();
        btnWork.setForeground(current == Mode.WORK ? Color.WHITE : CLR_MUTED);
        btnShort.setForeground(current == Mode.SHORT_BREAK ? Color.WHITE : CLR_MUTED);
        btnLong.setForeground(current == Mode.LONG_BREAK ? Color.WHITE : CLR_MUTED);
    }

    // ── Circle buttons ─────────────────────────────────────────

    private JButton createCircleButton(String icon, String tooltip) {
        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setFont(iconFont != null ? iconFont : new Font("Serif", Font.PLAIN, 54));
        btn.setForeground(CLR_MUTED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(138, 138));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e)  { btn.setForeground(CLR_TEXT); }
            public void mouseExited(MouseEvent e)   { btn.setForeground(CLR_MUTED); }
        });

        btn.setUI(new CircleButtonUI(CLR_SURFACE, CLR_BORDER));
        return btn;
    }

    private JButton createPlayButton() {
        JButton btn = new JButton("▶");
        btn.setToolTipText("开始 / 暂停 (Space)");
        btn.setFont(iconFont != null ? iconFont.deriveFont(72f) : new Font("Serif", Font.PLAIN, 72));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(186, 186));

        btn.setUI(new CircleButtonUI(CLR_WORK, CLR_WORK));
        btn.setForeground(Color.WHITE);
        return btn;
    }

    public JButton getToggleButton()  { return btnToggle; }
    public JButton getResetButton()   { return btnReset; }
    public JButton getSkipButton()    { return btnSkip; }

    private void updateToggleAppearance() {
        if (model.isRunning()) {
            btnToggle.setText("⏸");
            btnToggle.setUI(new CircleButtonUI(CLR_BREAK, CLR_BREAK));
        } else {
            btnToggle.setText("▶");
            Color accent = model.getMode() == Mode.WORK ? CLR_WORK : CLR_BREAK;
            btnToggle.setUI(new CircleButtonUI(accent, accent));
        }
        btnToggle.setForeground(Color.WHITE);
        btnToggle.repaint();
    }

    // ── Settings ───────────────────────────────────────────────

    private JSpinner createDurationSpinner(int initial) {
        SpinnerNumberModel spinModel = new SpinnerNumberModel(initial, 1, 60, 1);
        JSpinner spinner = new JSpinner(spinModel);
        spinner.setPreferredSize(new Dimension(156, 84));
        spinner.setFont(new Font("Monospaced", Font.PLAIN, 36));

        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JSpinner.DefaultEditor defEd = (JSpinner.DefaultEditor) editor;
            defEd.getTextField().setBackground(CLR_SURFACE);
            defEd.getTextField().setForeground(CLR_TEXT);
            defEd.getTextField().setCaretColor(CLR_TEXT);
            defEd.getTextField().setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
            defEd.getTextField().setHorizontalAlignment(JTextField.CENTER);
        }

        for (Component c : spinner.getComponents()) {
            if (c instanceof JButton) {
                JButton arrowBtn = (JButton) c;
                arrowBtn.setBackground(CLR_SURFACE);
                arrowBtn.setForeground(CLR_MUTED);
            }
        }

        return spinner;
    }

    private JPanel createSettingGroup(String label, JSpinner spinner) {
        JPanel group = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        group.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Serif", Font.PLAIN, 36));
        lbl.setForeground(CLR_MUTED);

        JLabel unit = new JLabel("分");
        unit.setFont(new Font("Serif", Font.PLAIN, 36));
        unit.setForeground(CLR_MUTED);

        group.add(lbl);
        group.add(spinner);
        group.add(unit);
        return group;
    }

    private void loadIconFont() {
        Font[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts();
        for (Font f : fonts) {
            if (f.canDisplay('▶') && f.canDisplay('⏸') && f.canDisplay('↺')) {
                iconFont = f.deriveFont(54f);
            }
        }
    }

    // ── Custom circle button UI ────────────────────────────────

    private static class CircleButtonUI extends BasicButtonUI {
        private final Color fill, stroke;
        private boolean hover;

        CircleButtonUI(Color fill, Color stroke) {
            this.fill = fill;
            this.stroke = stroke;
        }

        public void installUI(JComponent c) {
            super.installUI(c);
            c.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; c.repaint(); }
                public void mouseExited(MouseEvent e)  { hover = false; c.repaint(); }
            });
        }

        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = c.getWidth();
            int h = c.getHeight();
            int d = Math.min(w, h) - 18;
            int x = (w - d) / 2;
            int y = (h - d) / 2;

            if (hover) {
                g2.setColor(new Color(0, 0, 0, 25));
                g2.fill(new Ellipse2D.Double(x + 3, y + 6, d, d));
            }

            g2.setColor(fill);
            g2.fill(new Ellipse2D.Double(x, y, d, d));

            if (!fill.equals(stroke)) {
                g2.setColor(stroke);
                g2.setStroke(new BasicStroke(4.5f));
                g2.draw(new Ellipse2D.Double(x, y, d, d));
            }

            if (hover) {
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fill(new Ellipse2D.Double(x, y, d, d));
            }

            g2.dispose();
            super.paint(g, c);
        }
    }
}
