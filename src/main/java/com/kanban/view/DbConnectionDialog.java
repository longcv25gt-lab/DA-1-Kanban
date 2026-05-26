package com.kanban.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import com.kanban.config.DatabaseConfig;
import com.kanban.config.ThemeManager;

public class DbConnectionDialog extends JDialog {
    private JTextField txtHost;
    private JTextField txtPort;
    private JTextField txtDatabase;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    
    private JButton btnTest;
    private JButton btnSave;
    private JButton btnCancel;
    
    private boolean connectionSuccessful = false;

    public DbConnectionDialog(JFrame parent) {
        super(parent, "Cấu hình Kết nối SQL Server", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        
        initUI();
        
        pack();
        setSize(450, 420);
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        JPanel contentPane = new JPanel(new BorderLayout(15, 15));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPane.setBackground(ThemeManager.getBackgroundColor());
        setContentPane(contentPane);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("CẤU HÌNH SQL SERVER", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(ThemeManager.getAccentColor());
        
        JLabel lblSub = new JLabel("Nhập thông tin tài khoản SQL Server Authentication", JLabel.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeManager.getSecondaryTextColor());
        
        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);
        contentPane.add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.weightx = 1.0;

        // Colors
        Color fgColor = ThemeManager.getTextColor();

        // 1. Host
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        JLabel lblHost = new JLabel("Host / Server:");
        lblHost.setForeground(fgColor);
        lblHost.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblHost, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtHost = new JTextField(DatabaseConfig.getHost());
        txtHost.putClientProperty("JTextField.placeholderText", "Ví dụ: localhost hoặc 127.0.0.1");
        formPanel.add(txtHost, gbc);

        // 2. Port
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        JLabel lblPort = new JLabel("Port:");
        lblPort.setForeground(fgColor);
        lblPort.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblPort, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtPort = new JTextField(DatabaseConfig.getPort());
        txtPort.putClientProperty("JTextField.placeholderText", "Mặc định: 1433");
        formPanel.add(txtPort, gbc);

        // 3. Database Name
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        JLabel lblDatabase = new JLabel("Database Name: SmartKanbanDB");
        lblDatabase.setForeground(fgColor);
        lblDatabase.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblDatabase, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtDatabase = new JTextField(DatabaseConfig.getDbName());
        txtDatabase.putClientProperty("JTextField.placeholderText", "Ví dụ: SmartKanbanDB");
        formPanel.add(txtDatabase, gbc);

        // 4. Username
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        JLabel lblUser = new JLabel("Username: ");
        lblUser.setForeground(fgColor);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblUser, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtUsername = new JTextField(DatabaseConfig.getUser());
        txtUsername.putClientProperty("JTextField.placeholderText", "Ví dụ: sa");
        formPanel.add(txtUsername, gbc);

        // 5. Password
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        JLabel lblPass = new JLabel("Password:          ");
        lblPass.setForeground(fgColor);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(lblPass, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtPassword = new JPasswordField(DatabaseConfig.getPassword());
        formPanel.add(txtPassword, gbc);

        contentPane.add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setOpaque(false);

        btnTest = new JButton("Kiểm tra Kết nối");
        btnTest.putClientProperty("JButton.buttonType", "outlined");
        btnTest.addActionListener(e -> performConnectionTest());

        btnSave = new JButton("Lưu & Kết nối");
        btnSave.putClientProperty("JButton.buttonType", "accent");
        btnSave.addActionListener(e -> performSaveAndConnect());

        btnCancel = new JButton("Hủy bỏ");
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnTest);
        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        contentPane.add(btnPanel, BorderLayout.SOUTH);
    }

    private void performConnectionTest() {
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
            private String errorMsg = "";

            @Override
            protected Boolean doInBackground() throws Exception {
                try {
                    DatabaseConfig.testConnection(host, port, user, pass);
                    return true;
                } catch (SQLException e) {
                    errorMsg = e.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                btnTest.setEnabled(true);
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(DbConnectionDialog.this,
                                "Kết nối thành công đến SQL Server!",
                                "Kết Nối Thành Công",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(DbConnectionDialog.this,
                                "Kết nối thất bại. Lỗi:\n" + errorMsg,
                                "Kết Nối Thất Bại",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void performSaveAndConnect() {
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
                // Set and save properties
                DatabaseConfig.setSettings(host, port, dbName, user, pass);
                // Initialize database (creates database and tables if missing)
                return DatabaseConfig.initializeDatabase();
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                btnSave.setEnabled(true);
                try {
                    boolean success = get();
                    if (success) {
                        connectionSuccessful = true;
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(DbConnectionDialog.this,
                                "Không thể khởi tạo cơ sở dữ liệu. Vui lòng kiểm tra lại quyền của tài khoản (sa hoặc có quyền tạo database) và đảm bảo SQL Server đang chạy.",
                                "Khởi Tạo Thất Bại",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    public boolean isConnectionSuccessful() {
        return connectionSuccessful;
    }
}
