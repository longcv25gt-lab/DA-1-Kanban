package com.kanban.view.panels;

import com.kanban.config.DatabaseConfig;
import com.kanban.config.ThemeManager;
import com.kanban.view.MainFrame;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class SettingsPanel extends JPanel {
    private final MainFrame parentFrame;

    private JTextField txtHost;
    private JTextField txtPort;
    private JTextField txtDatabase;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    
    private JButton btnSave;
    private JButton btnTest;

    // Fields for dynamic theme updating
    private JLabel lblTitle;
    private JPanel cardSql;
    private JLabel lblCardTitle;
    private JLabel lblHost;
    private JLabel lblPort;
    private JLabel lblDb;
    private JLabel lblUser;
    private JLabel lblPass;

    public SettingsPanel(MainFrame parent) {
        this.parentFrame = parent;
        
        setLayout(new BorderLayout());
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(30, 40, 30, 40));

        initUI();
    }

    private void initUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        lblTitle = new JLabel("Cấu Hình Hệ Thống & Kết Nối");
        lblTitle.setIcon(IconProvider.getSettingsIcon(24, ThemeManager.getAccentColor()));
        lblTitle.setIconTextGap(10);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.getTextColor());
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        // Content ScrollPane
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // Section 1: SQL Server Settings Card
        cardSql = new JPanel(new GridBagLayout());
        cardSql.setBackground(ThemeManager.getCardBackgroundColor());
        cardSql.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(60, 60, 60) : new Color(200, 200, 200), 1, true),
                new EmptyBorder(20, 25, 20, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        Color textCol = ThemeManager.getTextColor();

        // Subtitle inside card
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        lblCardTitle = new JLabel("THÔNG TIN KẾT NỐI DATABASE");
        lblCardTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCardTitle.setForeground(ThemeManager.getAccentColor());
        cardSql.add(lblCardTitle, gbc);

        gbc.gridwidth = 1;
        
        // Host
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        lblHost = new JLabel("SQL Server Host:");
        lblHost.setForeground(textCol);
        lblHost.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cardSql.add(lblHost, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtHost = new JTextField(DatabaseConfig.getHost());
        cardSql.add(txtHost, gbc);

        // Port
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        lblPort = new JLabel("Cổng (Port):");
        lblPort.setForeground(textCol);
        lblPort.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cardSql.add(lblPort, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtPort = new JTextField(DatabaseConfig.getPort());
        cardSql.add(txtPort, gbc);

        // Database
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.25;
        lblDb = new JLabel("Tên Cơ sở dữ liệu:");
        lblDb.setForeground(textCol);
        lblDb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cardSql.add(lblDb, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtDatabase = new JTextField(DatabaseConfig.getDbName());
        cardSql.add(txtDatabase, gbc);

        // Username
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.25;
        lblUser = new JLabel("Username (Tài khoản):");
        lblUser.setForeground(textCol);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cardSql.add(lblUser, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtUsername = new JTextField(DatabaseConfig.getUser());
        cardSql.add(txtUsername, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.25;
        lblPass = new JLabel("Mật khẩu (Password):");
        lblPass.setForeground(textCol);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cardSql.add(lblPass, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtPassword = new JPasswordField(DatabaseConfig.getPassword());
        cardSql.add(txtPassword, gbc);

        // Actions Row inside Card
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel cardBtnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        cardBtnRow.setOpaque(false);

        btnTest = new JButton("Test Kết nối");
        btnTest.putClientProperty("JButton.buttonType", "outlined");
        btnTest.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTest.addActionListener(e -> testSettings());

        btnSave = new JButton("Lưu cấu hình");
        btnSave.putClientProperty("JButton.buttonType", "accent");
        btnSave.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(e -> saveSettings());

        cardBtnRow.add(btnTest);
        cardBtnRow.add(btnSave);
        cardSql.add(cardBtnRow, gbc);

        mainContent.add(Box.createVerticalStrut(25));
        mainContent.add(cardSql);

        // Add mainContent inside scrollpane to handle resizing nicely
        JScrollPane scroll = new JScrollPane(mainContent);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private void testSettings() {
        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (host.isEmpty() || port.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng điền đầy đủ thông tin Host, Port và Username.",
                    "Thiếu Thông Tin",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnTest.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            private String errMsg = "";

            @Override
            protected Boolean doInBackground() throws Exception {
                try {
                    DatabaseConfig.testConnection(host, port, user, pass);
                    return true;
                } catch (SQLException e) {
                    errMsg = e.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                btnTest.setEnabled(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(SettingsPanel.this,
                                "Test kết nối thành công!",
                                "Thành Công",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(SettingsPanel.this,
                                "Test kết nối thất bại. Lỗi:\n" + errMsg,
                                "Lỗi Kết Nối",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void saveSettings() {
        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String dbName = txtDatabase.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (host.isEmpty() || port.isEmpty() || dbName.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng điền đầy đủ thông tin.",
                    "Thiếu Thông Tin",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnSave.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                DatabaseConfig.setSettings(host, port, dbName, user, pass);
                return DatabaseConfig.initializeDatabase();
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                btnSave.setEnabled(true);
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(SettingsPanel.this,
                                "Đã lưu và kết nối cơ sở dữ liệu thành công!",
                                "Thành Công",
                                JOptionPane.INFORMATION_MESSAGE);
                        parentFrame.triggerRefreshAll();
                    } else {
                        JOptionPane.showMessageDialog(SettingsPanel.this,
                                "Lưu cấu hình thành công nhưng không thể khởi tạo database. Vui lòng kiểm tra lại quyền truy cập SQL Server.",
                                "Cảnh Báo",
                                JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }


    public void updateTheme() {
        setBackground(ThemeManager.getBackgroundColor());
        
        if (lblTitle != null) {
            lblTitle.setIcon(IconProvider.getSettingsIcon(24, ThemeManager.getAccentColor()));
            lblTitle.setForeground(ThemeManager.getTextColor());
        }
        if (cardSql != null) {
            cardSql.setBackground(ThemeManager.getCardBackgroundColor());
            cardSql.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(60, 60, 60) : new Color(200, 200, 200), 1, true),
                    new EmptyBorder(20, 25, 20, 25)
            ));
        }
        if (lblCardTitle != null) {
            lblCardTitle.setForeground(ThemeManager.getAccentColor());
        }
        Color textCol = ThemeManager.getTextColor();
        if (lblHost != null) lblHost.setForeground(textCol);
        if (lblPort != null) lblPort.setForeground(textCol);
        if (lblDb != null) lblDb.setForeground(textCol);
        if (lblUser != null) lblUser.setForeground(textCol);
        if (lblPass != null) lblPass.setForeground(textCol);
    }

    // Refresh display
    public void refreshData() {
        txtHost.setText(DatabaseConfig.getHost());
        txtPort.setText(DatabaseConfig.getPort());
        txtDatabase.setText(DatabaseConfig.getDbName());
        txtUsername.setText(DatabaseConfig.getUser());
        txtPassword.setText(DatabaseConfig.getPassword());
    }
}
