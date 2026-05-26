package com.kanban.view;

import com.kanban.config.ThemeManager;
import com.kanban.view.components.IconProvider;
import com.kanban.view.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainFrame extends JFrame {
    private JPanel cardPanel;
    private CardLayout cardLayout;
    
    // Core panels
    private DashboardPanel dashboardPanel;
    private KanbanPanel kanbanPanel;
    private CalendarPanel calendarPanel;
    private TaskListPanel taskListPanel;
    private SettingsPanel settingsPanel;

    // Header labels
    private JLabel lblClock;
    private JLabel lblPomodoro;
    private JButton btnPomoAction;
    private JButton btnPomoReset;
    
    // Pomodoro logic variables
    private Timer realTimeTimer;
    private Timer pomodoroTimer;
    private int pomoSecondsRemaining = 25 * 60; // 25 minutes
    private boolean isPomoRunning = false;
    private boolean isPomoBreak = false; // true = break, false = focus
    
    // Sidebar buttons
    private SidebarButton btnDashboard;
    private SidebarButton btnKanban;
    private SidebarButton btnCalendar;
    private SidebarButton btnTaskList;
    private SidebarButton btnNotifications;
    private SidebarButton btnSettings;

    // Sidebar components for dynamic updates
    private JPanel sidebar;
    private JLabel lblLogo;
    private ThemeToggleButton btnToggleTheme;
    
    // Additional components
    private NotificationPanel notificationPanel;
    private JPanel headerBar;
    private JLabel lblHeaderTitle;
    
    public MainFrame() {
        setTitle("Smart Kanban Planner");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250, 800);
        setMinimumSize(new Dimension(1050, 720));
        setLocationRelativeTo(null);
        
        initSystemTray();
        initUI();
        startRealTimeClock();
        triggerRefreshAll();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeManager.getBackgroundColor());
        setContentPane(mainPanel);

        // --- 1. SIDEBAR (Left) ---
        sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 800));
        sidebar.setBackground(ThemeManager.getSidebarBackgroundColor());
        sidebar.setLayout(new BorderLayout());
        
        // Sidebar Logo/Header
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        logoPanel.setOpaque(false);
        lblLogo = new JLabel("SMART PLANNER", JLabel.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblLogo.setForeground(ThemeManager.getAccentColor()); // Indigo accent
        lblLogo.setIcon(IconProvider.getKanbanIcon(20, ThemeManager.getAccentColor()));
        lblLogo.setIconTextGap(8);
        logoPanel.add(lblLogo);
        sidebar.add(logoPanel, BorderLayout.NORTH);

        // Sidebar Navigation Buttons
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        btnDashboard = new SidebarButton("Dashboard", "dashboard", "dashboard");
        btnKanban = new SidebarButton("Bảng Kanban", "kanban", "kanban");
        btnCalendar = new SidebarButton("Lịch Biểu", "calendar", "calendar");
        btnTaskList = new SidebarButton("Tìm Kiếm & Lọc", "tasklist", "tasklist");
        btnNotifications = new SidebarButton("Thông báo", "notifications", "notifications");
        btnSettings = new SidebarButton("Cài Đặt", "settings", "settings");

        navPanel.add(btnKanban);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(btnDashboard);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(btnCalendar);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(btnTaskList);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(btnNotifications);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(btnSettings);

        sidebar.add(navPanel, BorderLayout.CENTER);

        // Theme Toggle at bottom of Sidebar
        JPanel bottomSidebarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        bottomSidebarPanel.setOpaque(false);
        btnToggleTheme = new ThemeToggleButton("Đổi Giao Diện");
        btnToggleTheme.addActionListener(e -> {
            ThemeManager.toggleTheme(this);
        });
        bottomSidebarPanel.add(btnToggleTheme);
        sidebar.add(bottomSidebarPanel, BorderLayout.SOUTH);

        mainPanel.add(sidebar, BorderLayout.WEST);

        // --- 2. HEADER BAR (Top) ---
        headerBar = new JPanel(new BorderLayout(15, 0));
        headerBar.setPreferredSize(new Dimension(1030, 65));
        headerBar.setBackground(ThemeManager.getCardBackgroundColor());
        headerBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, 
                ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(220, 220, 220)));
        
        // Left part of header (Page title)
        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 18));
        headerLeft.setOpaque(false);
        lblHeaderTitle = new JLabel("Smart Kanban Planner");
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeaderTitle.setForeground(ThemeManager.getTextColor());
        headerLeft.add(lblHeaderTitle);
        headerBar.add(headerLeft, BorderLayout.WEST);

        // Right part of header (Pomodoro & Clock)
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 15));
        headerRight.setOpaque(false);

        // Clock Widget
        lblClock = new JLabel("00:00:00");
        lblClock.setFont(new Font("Consolas", Font.BOLD, 14));
        lblClock.setForeground(ThemeManager.getTextColor());
        lblClock.setIcon(IconProvider.getClockIcon(14, ThemeManager.getTextColor()));
        lblClock.setIconTextGap(6);
        
        // Pomodoro Widget
        JPanel pomoWidget = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pomoWidget.setOpaque(false);
        lblPomodoro = new JLabel("Pomodoro: 25:00");
        lblPomodoro.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPomodoro.setForeground(ThemeManager.getTextColor());
        
        btnPomoAction = new JButton("Bắt đầu");
        btnPomoAction.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnPomoAction.putClientProperty("JButton.buttonType", "accent");
        btnPomoAction.setPreferredSize(new Dimension(85, 24));
        btnPomoAction.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPomoAction.addActionListener(e -> togglePomodoro());

        btnPomoReset = new JButton("Đặt lại");
        btnPomoReset.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnPomoReset.putClientProperty("JButton.buttonType", "outlined");
        btnPomoReset.setPreferredSize(new Dimension(75, 24));
        btnPomoReset.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPomoReset.addActionListener(e -> resetPomodoro());

        pomoWidget.add(lblPomodoro);
        pomoWidget.add(btnPomoAction);
        pomoWidget.add(btnPomoReset);

        headerRight.add(pomoWidget);
        headerRight.add(new JSeparator(JSeparator.VERTICAL));
        headerRight.add(lblClock);

        headerBar.add(headerRight, BorderLayout.EAST);
        mainPanel.add(headerBar, BorderLayout.NORTH);

        // --- 3. CENTER CONTENT AREA (CardLayout) ---
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(ThemeManager.getBackgroundColor());
        
        // Initialize Panels
        dashboardPanel = new DashboardPanel(this);
        kanbanPanel = new KanbanPanel(this);
        calendarPanel = new CalendarPanel(this);
        taskListPanel = new TaskListPanel(this);
        notificationPanel = new NotificationPanel(this);
        settingsPanel = new SettingsPanel(this);

        // Add to CardLayout
        cardPanel.add(dashboardPanel, "dashboard");
        cardPanel.add(kanbanPanel, "kanban");
        cardPanel.add(calendarPanel, "calendar");
        cardPanel.add(taskListPanel, "tasklist");
        cardPanel.add(notificationPanel, "notifications");
        cardPanel.add(settingsPanel, "settings");

        mainPanel.add(cardPanel, BorderLayout.CENTER);
        
        // Highlight active nav button initially
        btnKanban.setActive(true);
        cardLayout.show(cardPanel, "kanban");
    }

    // Custom Sidebar Button with dynamic hovering states and vertical indicator line
    private class SidebarButton extends JButton {
        private final String cardName;
        private final String type;
        private boolean isActive = false;
        private boolean isHovered = false;

        public SidebarButton(String text, String type, String cardName) {
            super(text);
            this.type = type;
            this.cardName = cardName;
            
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(12, 28, 12, 10)); // Left margin holds indicator
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setMaximumSize(new Dimension(230, 42));
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });

            addActionListener(e -> switchToTab(cardName));
            
            updateButtonTheme();
        }

        public void setActive(boolean active) {
            this.isActive = active;
            updateButtonTheme();
        }

        public void updateButtonTheme() {
            Color color;
            if (isActive) {
                color = ThemeManager.isDarkMode() ? Color.WHITE : ThemeManager.getAccentColor();
            } else {
                color = ThemeManager.getSecondaryTextColor();
            }
            setForeground(color);
            
            // Re-create icon with matching color dynamically
            Icon icon = null;
            int size = 16;
            switch (type) {
                case "dashboard" -> icon = IconProvider.getDashboardIcon(size, color);
                case "kanban" -> icon = IconProvider.getKanbanIcon(size, color);
                case "calendar" -> icon = IconProvider.getCalendarIcon(size, color);
                case "tasklist" -> icon = IconProvider.getSearchIcon(size, color);
                case "notifications" -> icon = IconProvider.getBellIcon(size, color);
                case "settings" -> icon = IconProvider.getSettingsIcon(size, color);
            }
            setIcon(icon);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean dark = ThemeManager.isDarkMode();
            // Draw Background (translucent tint if selected or hovered)
            if (isActive) {
                Color accent = ThemeManager.getAccentColor();
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
                g2.fillRoundRect(12, 2, getWidth() - 24, getHeight() - 4, 6, 6);
                
                // Draw vertical indicator line at left
                g2.setColor(accent);
                g2.fillRoundRect(6, 4, 4, getHeight() - 8, 2, 2);
            } else if (isHovered) {
                if (dark) {
                    g2.setColor(new Color(255, 255, 255, 12));
                } else {
                    g2.setColor(new Color(0, 0, 0, 12));
                }
                g2.fillRoundRect(12, 2, getWidth() - 24, getHeight() - 4, 6, 6);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void resetAllSidebarButtons() {
        SidebarButton[] buttons = {btnDashboard, btnKanban, btnCalendar, btnTaskList, btnNotifications, btnSettings};
        for (SidebarButton b : buttons) {
            b.setActive(false);
        }
    }

    // --- Clock Logic ---
    private void startRealTimeClock() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        realTimeTimer = new Timer(1000, e -> {
            lblClock.setText(sdf.format(new Date()));
        });
        realTimeTimer.start();
    }

    // --- Pomodoro Timer Logic ---
    private void initPomodoroTimer() {
        if (pomodoroTimer == null) {
            pomodoroTimer = new Timer(1000, e -> {
                pomoSecondsRemaining--;
                if (pomoSecondsRemaining <= 0) {
                    pomodoroTimer.stop();
                    isPomoRunning = false;
                    
                    if (isPomoBreak) {
                        // Break finished -> back to Focus
                        isPomoBreak = false;
                        pomoSecondsRemaining = 25 * 60;
                        btnPomoAction.setText("Bắt đầu");
                        
                        showWindowsNotification("Bắt đầu tập trung", "Hết giờ nghỉ ngơi rồi! Bắt đầu 25 phút tập trung mới nhé!", "SUCCESS", true);
                        
                        new Thread(() -> {
                            new com.kanban.dao.NotificationDAO().addNotification(new com.kanban.model.Notification(
                                "Hết giờ nghỉ",
                                "Đã hết thời gian nghỉ ngơi. Hãy bắt đầu một chu kỳ tập trung mới!",
                                "INFO"
                            ));
                            SwingUtilities.invokeLater(() -> triggerRefreshAll());
                        }).start();
                    } else {
                        // Focus finished -> to Break
                        isPomoBreak = true;
                        pomoSecondsRemaining = 5 * 60;
                        btnPomoAction.setText("Nghỉ ngơi");
                        
                        showWindowsNotification("Hoàn thành Pomodoro", "Tuyệt vời! Bạn đã hoàn thành 25 phút tập trung. Hãy nghỉ ngơi 5 phút!", "SUCCESS", true);
                        
                        // Save Pomodoro Session to DB in background
                        new Thread(() -> {
                            new com.kanban.dao.TaskDAO().addPomodoroSession(25);
                            new com.kanban.dao.NotificationDAO().addNotification(new com.kanban.model.Notification(
                                "Hoàn thành Pomodoro",
                                "Bạn đã hoàn thành 25 phút tập trung. Hãy nghỉ ngơi 5 phút!",
                                "SUCCESS"
                            ));
                            SwingUtilities.invokeLater(() -> triggerRefreshAll());
                        }).start();
                    }
                    updatePomodoroLabel();
                } else {
                    updatePomodoroLabel();
                }
            });
        }
    }

    private void togglePomodoro() {
        initPomodoroTimer();
        if (isPomoRunning) {
            // Pause
            pomodoroTimer.stop();
            btnPomoAction.setText("Tiếp tục");
            isPomoRunning = false;
        } else {
            // Start
            isPomoRunning = true;
            btnPomoAction.setText("Tạm dừng");
            pomodoroTimer.start();
        }
        updatePomodoroLabel();
    }

    private void resetPomodoro() {
        if (pomodoroTimer != null) {
            pomodoroTimer.stop();
        }
        isPomoRunning = false;
        isPomoBreak = false;
        pomoSecondsRemaining = 25 * 60;
        btnPomoAction.setText("Bắt đầu");
        updatePomodoroLabel();
    }

    private void updatePomodoroLabel() {
        int mins = pomoSecondsRemaining / 60;
        int secs = pomoSecondsRemaining % 60;
        String statusText = isPomoBreak ? "Nghỉ ngơi" : "Tập trung";
        lblPomodoro.setText(String.format("Pomodoro (%s): %02d:%02d", statusText, mins, secs));
    }

    // --- Windows System Notification ---
    private TrayIcon trayIcon;

    private void initSystemTray() {
        if (SystemTray.isSupported()) {
            SystemTray tray = SystemTray.getSystemTray();
            
            // Draw a high quality round Indigo icon
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(99, 102, 241));
            g.fillOval(0, 0, 16, 16);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g.drawString("S", 5, 12);
            g.dispose();

            trayIcon = new TrayIcon(img, "Smart Kanban Planner");
            trayIcon.setImageAutoSize(true);
            try {
                tray.add(trayIcon);
                
                // Scan immediately at startup in a separate thread
                new Thread(this::scanForUpcomingTasks).start();
                
                // Start a periodic background thread to scan for tasks due in 1 hour
                new Timer(15 * 60 * 1000, e -> scanForUpcomingTasks()).start(); // Run every 15 minutes
                
            } catch (AWTException e) {
                System.err.println("TrayIcon could not be added.");
            }
        }
    }

    public void showWindowsNotification(String title, String message) {
        showWindowsNotification(title, message, "INFO", false);
    }

    public void showWindowsNotification(String title, String message, String type) {
        showWindowsNotification(title, message, type, false);
    }

    public void showWindowsNotification(String title, String message, String type, boolean playSound) {
        if (playSound) {
            // Play synthesized "rengreng" warning bell sound!
            com.kanban.view.components.SoundPlayer.playRingingSound();
        }
        
        if (trayIcon != null) {
            TrayIcon.MessageType msgType = TrayIcon.MessageType.INFO;
            if ("SUCCESS".equalsIgnoreCase(type)) {
                msgType = TrayIcon.MessageType.INFO;
            } else if ("WARNING".equalsIgnoreCase(type)) {
                msgType = TrayIcon.MessageType.WARNING;
            } else if ("ERROR".equalsIgnoreCase(type)) {
                msgType = TrayIcon.MessageType.ERROR;
            }
            trayIcon.displayMessage(title, message, msgType);
        }
        
        // Show our beautiful non-blocking Toast on the screen!
        SwingUtilities.invokeLater(() -> {
            new com.kanban.view.components.ToastNotification(this, title, message, type);
        });
    }

    private void scanForUpcomingTasks() {
        new Thread(() -> {
            var tasks = new com.kanban.dao.TaskDAO().getTasksByStatus("TODO");
            tasks.addAll(new com.kanban.dao.TaskDAO().getTasksByStatus("IN_PROGRESS"));
            
            long oneHourMillis = 60 * 60 * 1000;
            long now = System.currentTimeMillis();
            com.kanban.dao.NotificationDAO notifDAO = new com.kanban.dao.NotificationDAO();
            
            for (var task : tasks) {
                if (task.getDueDate() != null) {
                    long diff = task.getDueDate().getTime() - now;
                    if (diff > 0 && diff <= oneHourMillis) {
                        String title = "Công việc Sắp Đến Hạn!";
                        String msg = String.format("Công việc '%s' sẽ hết hạn vào lúc %s! Đừng quên hoàn thành nhé.", 
                                task.getTitle(), new SimpleDateFormat("HH:mm").format(task.getDueDate()));
                        
                        if (!notifDAO.hasRecentNotification(title, task.getTitle(), 2)) {
                            notifDAO.addNotification(new com.kanban.model.Notification(title, msg, "WARNING"));
                            SwingUtilities.invokeLater(() -> {
                                showWindowsNotification(title, msg, "WARNING");
                                triggerRefreshAll();
                            });
                        }
                    }
                }
            }
        }).start();
    }

    public void triggerRefreshAll() {
        if (dashboardPanel != null) dashboardPanel.refreshData();
        if (kanbanPanel != null) kanbanPanel.refreshData();
        if (calendarPanel != null) calendarPanel.refreshData();
        if (taskListPanel != null) taskListPanel.refreshData();
        if (notificationPanel != null) notificationPanel.refreshData();
        
        new Thread(() -> {
            int count = new com.kanban.dao.NotificationDAO().getUnreadNotificationsCount();
            SwingUtilities.invokeLater(() -> {
                if (btnNotifications != null) {
                    btnNotifications.setText(count > 0 ? "Thông báo (" + count + ")" : "Thông báo");
                }
            });
        }).start();
    }

    public void updateTheme() {
        // Update Content Pane
        getContentPane().setBackground(ThemeManager.getBackgroundColor());
        
        // Update Sidebar
        if (sidebar != null) {
            sidebar.setBackground(ThemeManager.getSidebarBackgroundColor());
        }
        if (lblLogo != null) {
            lblLogo.setForeground(ThemeManager.getAccentColor());
            lblLogo.setIcon(IconProvider.getKanbanIcon(20, ThemeManager.getAccentColor()));
        }
        if (btnToggleTheme != null) {
            btnToggleTheme.updateToggleTheme();
        }
        
        // Update Sidebar buttons
        if (btnDashboard != null) btnDashboard.updateButtonTheme();
        if (btnKanban != null) btnKanban.updateButtonTheme();
        if (btnCalendar != null) btnCalendar.updateButtonTheme();
        if (btnTaskList != null) btnTaskList.updateButtonTheme();
        if (btnNotifications != null) btnNotifications.updateButtonTheme();
        if (btnSettings != null) btnSettings.updateButtonTheme();
        
        // Update Header Bar
        if (headerBar != null) {
            headerBar.setBackground(ThemeManager.getCardBackgroundColor());
            headerBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, 
                    ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(220, 220, 220)));
        }
        if (lblHeaderTitle != null) {
            lblHeaderTitle.setForeground(ThemeManager.getTextColor());
        }
        if (lblClock != null) {
            lblClock.setForeground(ThemeManager.getTextColor());
            lblClock.setIcon(IconProvider.getClockIcon(14, ThemeManager.getTextColor()));
        }
        if (lblPomodoro != null) {
            lblPomodoro.setForeground(ThemeManager.getTextColor());
        }
        
        // Update Card Panel
        if (cardPanel != null) {
            cardPanel.setBackground(ThemeManager.getBackgroundColor());
        }
        
        // Propagate theme updates to child panels
        if (dashboardPanel != null) dashboardPanel.updateTheme();
        if (kanbanPanel != null) kanbanPanel.updateTheme();
        if (calendarPanel != null) calendarPanel.updateTheme();
        if (taskListPanel != null) taskListPanel.updateTheme();
        if (notificationPanel != null) notificationPanel.updateTheme();
        if (settingsPanel != null) settingsPanel.updateTheme();
    }

    // Custom toggle button that adapts dynamically across light/dark themes
    private class ThemeToggleButton extends JButton {
        private boolean isHovered = false;

        public ThemeToggleButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setIconTextGap(8);
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            updateToggleTheme();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        public void updateToggleTheme() {
            Color color = ThemeManager.getTextColor();
            setForeground(color);
            setIcon(IconProvider.getThemeIcon(14, color));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean dark = ThemeManager.isDarkMode();
            // Translucent background fill
            if (isHovered) {
                g2.setColor(dark ? new Color(255, 255, 255, 20) : new Color(0, 0, 0, 15));
            } else {
                g2.setColor(dark ? new Color(255, 255, 255, 5) : new Color(0, 0, 0, 5));
            }
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);

            // Semi-transparent border outline
            g2.setColor(dark ? new Color(255, 255, 255, 60) : new Color(0, 0, 0, 40));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);

            g2.dispose();
            super.paintComponent(g);
        }
    }
    public void switchToTab(String tabName) {
        cardLayout.show(cardPanel, tabName);
        resetAllSidebarButtons();
        
        if ("dashboard".equals(tabName)) {
            btnDashboard.setActive(true);
            dashboardPanel.refreshData();
        } else if ("kanban".equals(tabName)) {
            btnKanban.setActive(true);
            kanbanPanel.refreshData();
        } else if ("calendar".equals(tabName)) {
            btnCalendar.setActive(true);
            calendarPanel.refreshData();
        } else if ("tasklist".equals(tabName)) {
            btnTaskList.setActive(true);
            taskListPanel.refreshData();
        } else if ("notifications".equals(tabName)) {
            btnNotifications.setActive(true);
            notificationPanel.refreshData();
        } else if ("settings".equals(tabName)) {
            btnSettings.setActive(true);
            settingsPanel.refreshData();
        }
    }

    public TaskListPanel getTaskListPanel() {
        return taskListPanel;
    }

    public KanbanPanel getKanbanPanel() {
        return kanbanPanel;
    }

    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }
}
