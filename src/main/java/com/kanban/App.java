package com.kanban;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.kanban.config.DatabaseConfig;
import com.kanban.config.ThemeManager;
import com.kanban.view.DbConnectionDialog;
import com.kanban.view.MainFrame;

public class App {
    public static void main(String[] args) {
        // Apply Modern FlatLaf Theme
        ThemeManager.applyTheme();

        SwingUtilities.invokeLater(() -> {
            // Check if we can connect and initialize database
            boolean dbReady = DatabaseConfig.initializeDatabase();

            if (dbReady) {
                // Launch main application window
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            } else {
                // Connection failed - launch database connection wizard
                JOptionPane.showMessageDialog(null,
                        "Không thể kết nối đến SQL Server. Vui lòng cấu hình thông tin kết nối trong cửa sổ tiếp theo.",
                        "Lỗi Kết Nối Cơ Sở Dữ Liệu",
                        JOptionPane.WARNING_MESSAGE);

                DbConnectionDialog dialog = new DbConnectionDialog(null);
                dialog.setVisible(true);

                if (dialog.isConnectionSuccessful()) {
                    // Try to launch MainFrame after successful connection
                    MainFrame mainFrame = new MainFrame();
                    mainFrame.setVisible(true);
                } else {
                    // Quit application if database setup is canceled
                    System.exit(0);
                }
            }
        });
    }
}