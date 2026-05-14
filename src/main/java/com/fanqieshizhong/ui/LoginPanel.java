package com.fanqieshizhong.ui;

import com.fanqieshizhong.db.UserDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Login / Register panel — warm minimal light aesthetic, matching the main timer UI.
 * Serves as the entry point before the Pomodoro timer.
 */
public class LoginPanel extends JPanel {

    // ── Colours (matches main app) ────────────────────────
    private static final Color CLR_BG       = new Color(0xF5F1EC);
    private static final Color CLR_SURFACE  = new Color(0xFFFFFF);
    private static final Color CLR_BORDER   = new Color(0xD8D3CC);
    private static final Color CLR_TEXT     = new Color(0x3C3630);
    private static final Color CLR_MUTED    = new Color(0x9A9590);
    private static final Color CLR_ACCENT   = new Color(0xC47A5A);
    private static final Color CLR_ERROR    = new Color(0xC0392B);

    private final JTextField  userField;
    private final JPasswordField passField;
    private final JLabel      msgLabel;
    private final JButton     loginBtn;
    private final JButton     regBtn;
    private final JLabel      modeLabel;

    private boolean isLoginMode = true;

    private Runnable onLoginSuccess;

    public LoginPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(1260, 2340));

        // ── Spacer ────────────────────────────────────────
        add(Box.createVerticalStrut(360));

        // ── Title ─────────────────────────────────────────
        JLabel title = new JLabel("番茄时钟", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.PLAIN, 72));
        title.setForeground(CLR_TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);
        add(title);

        add(Box.createVerticalStrut(24));

        JLabel subtitle = new JLabel("登录以开始专注", SwingConstants.CENTER);
        subtitle.setFont(new Font("Serif", Font.PLAIN, 30));
        subtitle.setForeground(CLR_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        add(subtitle);

        add(Box.createVerticalStrut(120));

        // ── Form panel ────────────────────────────────────
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(720, 500));
        form.setPreferredSize(new Dimension(720, 500));
        form.setAlignmentX(CENTER_ALIGNMENT);

        // Username
        JLabel userLbl = new JLabel("用户名");
        userLbl.setFont(new Font("Serif", Font.PLAIN, 30));
        userLbl.setForeground(CLR_MUTED);
        userLbl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(userLbl);
        form.add(Box.createVerticalStrut(12));

        userField = new JTextField();
        userField.setFont(new Font("Serif", Font.PLAIN, 36));
        userField.setForeground(CLR_TEXT);
        userField.setBackground(CLR_SURFACE);
        userField.setCaretColor(CLR_ACCENT);
        userField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_BORDER, 3, true),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)
        ));
        userField.setMaximumSize(new Dimension(720, 90));
        userField.setPreferredSize(new Dimension(720, 90));
        userField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(userField);
        form.add(Box.createVerticalStrut(36));

        // Password
        JLabel passLbl = new JLabel("密码");
        passLbl.setFont(new Font("Serif", Font.PLAIN, 30));
        passLbl.setForeground(CLR_MUTED);
        passLbl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passLbl);
        form.add(Box.createVerticalStrut(12));

        passField = new JPasswordField();
        passField.setFont(new Font("Serif", Font.PLAIN, 36));
        passField.setForeground(CLR_TEXT);
        passField.setBackground(CLR_SURFACE);
        passField.setCaretColor(CLR_ACCENT);
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CLR_BORDER, 3, true),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)
        ));
        passField.setMaximumSize(new Dimension(720, 90));
        passField.setPreferredSize(new Dimension(720, 90));
        passField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passField);
        form.add(Box.createVerticalStrut(24));

        // Message
        msgLabel = new JLabel(" ", SwingConstants.CENTER);
        msgLabel.setFont(new Font("Serif", Font.PLAIN, 24));
        msgLabel.setForeground(CLR_ERROR);
        msgLabel.setAlignmentX(CENTER_ALIGNMENT);
        form.add(msgLabel);
        form.add(Box.createVerticalStrut(24));

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 36, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(CENTER_ALIGNMENT);

        loginBtn = createMainButton("登录");
        regBtn   = createOutlineButton("注册账号");

        btnRow.add(loginBtn);
        btnRow.add(regBtn);
        form.add(btnRow);

        // Toggle mode
        add(Box.createVerticalStrut(36));
        modeLabel = new JLabel("还没有账号？点击注册", SwingConstants.CENTER);
        modeLabel.setFont(new Font("Serif", Font.PLAIN, 24));
        modeLabel.setForeground(CLR_MUTED);
        modeLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        modeLabel.setAlignmentX(CENTER_ALIGNMENT);
        add(modeLabel);

        add(form);

        // ── Listeners ─────────────────────────────────────

        loginBtn.addActionListener(e -> doAction());
        regBtn.addActionListener(e -> doAction());

        // Enter key triggers login/register
        KeyAdapter enterListener = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doAction();
            }
        };
        userField.addKeyListener(enterListener);
        passField.addKeyListener(enterListener);

        modeLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                toggleMode();
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                modeLabel.setForeground(CLR_ACCENT);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                modeLabel.setForeground(CLR_MUTED);
            }
        });
    }

    private void doAction() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.isEmpty()) { showMsg("请输入用户名"); return; }
        if (pass.isEmpty()) { showMsg("请输入密码"); return; }

        if (isLoginMode) {
            int uid = UserDAO.login(user, pass);
            if (uid > 0) {
                showMsg("");
                if (onLoginSuccess != null) onLoginSuccess.run();
            } else {
                showMsg("用户名或密码错误");
            }
        } else {
            String err = UserDAO.register(user, pass);
            if (err == null) {
                showMsg("注册成功！请登录");
                toggleMode();
                userField.setText(user);
                passField.setText("");
            } else {
                showMsg(err);
            }
        }
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            loginBtn.setText("登录");
            regBtn.setText("注册账号");
            modeLabel.setText("还没有账号？点击注册");
        } else {
            loginBtn.setText("注册");
            regBtn.setText("返回登录");
            modeLabel.setText("已有账号？点击登录");
        }
        msgLabel.setText(" ");
    }

    private void showMsg(String msg) {
        msgLabel.setText(msg);
        msgLabel.setForeground(msg.contains("成功") ? CLR_ACCENT : CLR_ERROR);
    }

    public void setOnLoginSuccess(Runnable r) { this.onLoginSuccess = r; }

    // ── Styled buttons ────────────────────────────────────

    private JButton createMainButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Serif", Font.PLAIN, 36));
        btn.setForeground(Color.WHITE);
        btn.setBackground(CLR_ACCENT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(240, 84));

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CLR_ACCENT);
                g2.fill(new RoundRectangle2D.Double(0, 0, c.getWidth() - 1, c.getHeight() - 1, 42, 42));
                super.paint(g, c);
                g2.dispose();
            }
        });
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Serif", Font.PLAIN, 36));
        btn.setForeground(CLR_MUTED);
        btn.setBackground(CLR_SURFACE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(240, 84));

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CLR_SURFACE);
                g2.fill(new RoundRectangle2D.Double(0, 0, c.getWidth() - 1, c.getHeight() - 1, 42, 42));
                g2.setColor(CLR_BORDER);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(new RoundRectangle2D.Double(1, 1, c.getWidth() - 3, c.getHeight() - 3, 42, 42));
                super.paint(g, c);
                g2.dispose();
            }
        });
        return btn;
    }

    // ── Background ────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(CLR_BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Soft radial warmth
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
}
