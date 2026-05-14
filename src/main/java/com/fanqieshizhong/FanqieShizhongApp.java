package com.fanqieshizhong;

import com.fanqieshizhong.db.DatabaseManager;
import com.fanqieshizhong.ui.LoginPanel;
import com.fanqieshizhong.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

/**
 * 番茄时钟 — Pomodoro timer with MySQL-backed user accounts.
 *
 * Run with: mvn exec:java
 * Or build:  mvn package && java -jar target/fanqieshizhong-1.0.0.jar
 */
public class FanqieShizhongApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // Check DB connection
            if (!DatabaseManager.testConnection()) {
                JOptionPane.showMessageDialog(null,
                        "无法连接到 MySQL 数据库，请确认 MySQL 服务已启动。",
                        "数据库连接失败", JOptionPane.ERROR_MESSAGE);
                return;
            }

            showLogin();
        });
    }

    private static void showLogin() {
        JFrame loginFrame = new JFrame("番茄时钟 - 登录");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        LoginPanel loginPanel = new LoginPanel();
        loginFrame.setContentPane(loginPanel);
        loginFrame.pack();
        loginFrame.setSize(1260, 2340);
        loginFrame.setLocationRelativeTo(null);

        loginPanel.setOnLoginSuccess(() -> {
            loginFrame.dispose();
            SwingUtilities.invokeLater(() -> {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            });
        });

        loginFrame.setVisible(true);
    }
}
