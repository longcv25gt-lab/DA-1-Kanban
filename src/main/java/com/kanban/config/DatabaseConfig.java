package com.kanban.config;

import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConfig {
    private static final String PROPERTIES_FILE = "db_connection.properties";
    private static Properties properties = new Properties();

    static {
        loadProperties();
    }

    public static void loadProperties() {
        File file = new File(PROPERTIES_FILE);
        if (file.exists()) {
            try (InputStream input = new FileInputStream(file)) {
                properties.load(input);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            // Set default settings
            properties.setProperty("db.host", "localhost");
            properties.setProperty("db.port", "1433");
            properties.setProperty("db.name", "SmartKanbanDB");
            properties.setProperty("db.user", "sa");
            properties.setProperty("db.password", "");
            saveProperties();
        }
    }

    public static void saveProperties() {
        try (OutputStream output = new FileOutputStream(PROPERTIES_FILE)) {
            properties.store(output, "Smart Kanban Planner SQL Server Connection Settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getHost() { return properties.getProperty("db.host", "localhost"); }
    public static String getPort() { return properties.getProperty("db.port", "1433"); }
    public static String getDbName() { return properties.getProperty("db.name", "SmartKanbanDB"); }
    public static String getUser() { return properties.getProperty("db.user", "sa"); }
    public static String getPassword() { return properties.getProperty("db.password", ""); }

    public static void setSettings(String host, String port, String dbName, String user, String password) {
        properties.setProperty("db.host", host);
        properties.setProperty("db.port", port);
        properties.setProperty("db.name", dbName);
        properties.setProperty("db.user", user);
        properties.setProperty("db.password", password);
        saveProperties();
    }

    // Direct connection without specifying database (useful to create the DB first)
    public static Connection getMasterConnection() throws SQLException {
        String url = String.format("jdbc:sqlserver://%s:%s;encrypt=true;trustServerCertificate=true;", getHost(), getPort());
        return DriverManager.getConnection(url, getUser(), getPassword());
    }

    // Main connection to SmartKanbanDB
    public static Connection getConnection() throws SQLException {
        String url = String.format("jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true;", 
                getHost(), getPort(), getDbName());
        return DriverManager.getConnection(url, getUser(), getPassword());
    }

    // Test a specific set of credentials without saving
    public static void testConnection(String host, String port, String user, String password) throws SQLException {
        String url = String.format("jdbc:sqlserver://%s:%s;encrypt=true;trustServerCertificate=true;", host, port);
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // Success
        }
    }

    // Automatically check and initialize DB + Tables
    public static boolean initializeDatabase() {
        try {
            // 1. First connect to Master to check/create the Database
            try (Connection masterConn = getMasterConnection();
                 Statement stmt = masterConn.createStatement()) {
                
                String dbName = getDbName();
                // Check if DB exists
                var rs = stmt.executeQuery(String.format("SELECT database_id FROM sys.databases WHERE name = '%s'", dbName));
                if (!rs.next()) {
                    System.out.println("Database does not exist. Creating " + dbName + "...");
                    stmt.executeUpdate("CREATE DATABASE " + dbName);
                    System.out.println("Database created successfully.");
                }
            }

            // 2. Connect to the actual database to initialize tables
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                
                // Determine if this is a brand new database setup (no Categories table yet)
                boolean isNewDb = false;
                try (ResultSet rsCheck = stmt.executeQuery("SELECT 1 FROM sysobjects WHERE name='Categories' AND xtype='U'")) {
                    if (!rsCheck.next()) {
                        isNewDb = true;
                    }
                } catch (SQLException e) {
                    // Table not found, so it is a new db
                    isNewDb = true;
                }

                System.out.println("Checking and ensuring all tables exist...");

                // 1. Ensure Categories table exists
                stmt.executeUpdate(
                    "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Categories' AND xtype='U') " +
                    "BEGIN " +
                    "  CREATE TABLE Categories (" +
                    "    id INT IDENTITY(1,1) PRIMARY KEY," +
                    "    name NVARCHAR(100) NOT NULL UNIQUE," +
                    "    color VARCHAR(7) NOT NULL" +
                    "  )" +
                    "END"
                );

                // 2. Ensure Tasks table exists
                stmt.executeUpdate(
                    "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Tasks' AND xtype='U') " +
                    "BEGIN " +
                    "  CREATE TABLE Tasks (" +
                    "    id INT IDENTITY(1,1) PRIMARY KEY," +
                    "    title NVARCHAR(200) NOT NULL," +
                    "    description NVARCHAR(MAX)," +
                    "    category_id INT FOREIGN KEY REFERENCES Categories(id) ON DELETE SET NULL," +
                    "    priority VARCHAR(20) NOT NULL," +
                    "    status VARCHAR(50) NOT NULL," +
                    "    due_date DATETIME," +
                    "    created_at DATETIME DEFAULT GETDATE()," +
                    "    updated_at DATETIME DEFAULT GETDATE()" +
                    "  )" +
                    "END"
                );

                // 3. Ensure SubTasks table exists
                stmt.executeUpdate(
                    "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='SubTasks' AND xtype='U') " +
                    "BEGIN " +
                    "  CREATE TABLE SubTasks (" +
                    "    id INT IDENTITY(1,1) PRIMARY KEY," +
                    "    task_id INT FOREIGN KEY REFERENCES Tasks(id) ON DELETE CASCADE," +
                    "    title NVARCHAR(200) NOT NULL," +
                    "    is_done BIT DEFAULT 0" +
                    "  )" +
                    "END"
                );

                // 4. Ensure PomodoroSessions table exists
                stmt.executeUpdate(
                    "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='PomodoroSessions' AND xtype='U') " +
                    "BEGIN " +
                    "  CREATE TABLE PomodoroSessions (" +
                    "    id INT IDENTITY(1,1) PRIMARY KEY," +
                    "    completed_at DATETIME DEFAULT GETDATE()," +
                    "    duration_minutes INT DEFAULT 25" +
                    "  )" +
                    "END"
                );

                // 5. Ensure Notifications table exists
                stmt.executeUpdate(
                    "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Notifications' AND xtype='U') " +
                    "BEGIN " +
                    "  CREATE TABLE Notifications ( " +
                    "    id INT IDENTITY(1,1) PRIMARY KEY, " +
                    "    title NVARCHAR(200) NOT NULL, " +
                    "    message NVARCHAR(MAX) NOT NULL, " +
                    "    type VARCHAR(50) NOT NULL, " +
                    "    created_at DATETIME DEFAULT GETDATE(), " +
                    "    is_read BIT DEFAULT 0 " +
                    "  ) " +
                    "END"
                );

                // Seed data if this was a new database
                if (isNewDb) {
                    System.out.println("Seeding initial data for new database...");
                    
                    // Seed Categories
                    stmt.executeUpdate("INSERT INTO Categories (name, color) VALUES (N'Học tập', '#4F46E5')");
                    stmt.executeUpdate("INSERT INTO Categories (name, color) VALUES (N'Công việc', '#10B981')");
                    stmt.executeUpdate("INSERT INTO Categories (name, color) VALUES (N'Cá nhân', '#F59E0B')");
                    stmt.executeUpdate("INSERT INTO Categories (name, color) VALUES (N'Dự án', '#F43F5E')");

                    // Seed Sample Tasks
                    stmt.executeUpdate(
                        "INSERT INTO Tasks (title, description, category_id, priority, status, due_date) VALUES " +
                        "(N'Thiết lập khung ứng dụng Smart Kanban', N'Tạo khung giao diện chính với Swing và FlatLaf, thiết lập Sidebar điều hướng.', 4, 'HIGH', 'IN_PROGRESS', DATEADD(day, 2, GETDATE())), " +
                        "(N'Tìm hiểu về Java Swing & FlatLaf', N'Đọc tài liệu FlatLaf để thiết kế giao diện bo góc tròn, màu sắc gradient rực rỡ.', 1, 'MEDIUM', 'DONE', DATEADD(day, -1, GETDATE())), " +
                        "(N'Cài đặt và cấu hình SQL Server', N'Đảm bảo SQL Server đang chạy và bật kết nối TCP/IP qua cổng 1433 mặc định.', 2, 'CRITICAL', 'TODO', DATEADD(day, 1, GETDATE())), " +
                        "(N'Mua quà sinh nhật cho mẹ', N'Nghĩ quà ý nghĩa và đi mua vào cuối tuần này.', 3, 'LOW', 'TODO', DATEADD(day, 4, GETDATE())), " +
                        "(N'Viết tài liệu hướng dẫn sử dụng', N'Viết file hướng dẫn người dùng kết nối database và sử dụng bảng Kanban.', 4, 'LOW', 'REVIEW', DATEADD(day, 5, GETDATE()))"
                    );

                    // Seed Sample SubTasks
                    stmt.executeUpdate(
                        "INSERT INTO SubTasks (task_id, title, is_done) VALUES " +
                        "(1, N'Tạo lớp MainFrame chính', 1), " +
                        "(1, N'Tích hợp thư viện giao diện FlatLaf', 1), " +
                        "(1, N'Thiết kế Sidebar điều hướng', 0), " +
                        "(1, N'Tạo các panel hiển thị', 0)"
                    );
                    System.out.println("Database seeding completed.");
                }

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
