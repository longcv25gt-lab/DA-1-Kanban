package com.kanban.view.panels;

import com.kanban.config.ThemeManager;
import com.kanban.dao.TaskDAO;
import com.kanban.model.Task;
import com.kanban.view.MainFrame;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class CalendarPanel extends JPanel {
    private final MainFrame parentFrame;
    private final TaskDAO taskDAO = new TaskDAO();
    private final Calendar currentCal = Calendar.getInstance();

    private JLabel lblTitle;
    private JLabel lblMonthYear;
    private JPanel gridPanel;
    private DefaultListModel<Object> taskListModel;
    private JList<Object> taskJList;
    private List<Task> monthlyTasks = new ArrayList<>();
    private List<DayCell> dayCells = new ArrayList<>();

    public CalendarPanel(MainFrame parent) {
        this.parentFrame = parent;

        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- 1. Top Control Bar ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        lblTitle = new JLabel("Lịch Biểu Deadline", IconProvider.getCalendarIcon(24, ThemeManager.getAccentColor()), SwingConstants.LEFT);
        lblTitle.setIconTextGap(10);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.getTextColor());
        topBar.add(lblTitle, BorderLayout.WEST);

        // Month toggles
        JPanel toggles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toggles.setOpaque(false);

        JButton btnPrev = new JButton("Tháng trước");
        btnPrev.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnPrev.putClientProperty("JButton.buttonType", "outlined");
        btnPrev.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPrev.addActionListener(e -> changeMonth(-1));

        lblMonthYear = new JLabel("", JLabel.CENTER);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMonthYear.setForeground(ThemeManager.getTextColor());
        lblMonthYear.setPreferredSize(new Dimension(150, 25));

        JButton btnNext = new JButton("Tháng sau");
        btnNext.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnNext.putClientProperty("JButton.buttonType", "outlined");
        btnNext.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNext.addActionListener(e -> changeMonth(1));

        toggles.add(btnPrev);
        toggles.add(lblMonthYear);
        toggles.add(btnNext);
        topBar.add(toggles, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // --- 2. Main split view (Calendar left, task details right) ---
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerLocation(650);

        // Calendar Grid Panel (Left)
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setOpaque(false);

        // Week Headers (Mon, Tue...)
        JPanel weekHeaderPanel = new JPanel(new GridLayout(1, 7, 5, 0));
        weekHeaderPanel.setOpaque(false);
        String[] weeks = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
        for (String w : weeks) {
            JLabel lblWeek = new JLabel(w, JLabel.CENTER);
            lblWeek.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblWeek.setForeground(ThemeManager.getSecondaryTextColor());
            weekHeaderPanel.add(lblWeek);
        }
        leftPanel.add(weekHeaderPanel, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(6, 7, 5, 5));
        gridPanel.setOpaque(false);
        leftPanel.add(gridPanel, BorderLayout.CENTER);
        split.setLeftComponent(leftPanel);

        // Task Detail List Panel (Right)
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(ThemeManager.getCardBackgroundColor());
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(225, 225, 225), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblDetailTitle = new JLabel("Công việc trong ngày đã chọn:");
        lblDetailTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDetailTitle.setForeground(ThemeManager.getTextColor());
        rightPanel.add(lblDetailTitle, BorderLayout.NORTH);

        taskListModel = new DefaultListModel<>();
        taskJList = new JList<>(taskListModel);
        taskJList.setCellRenderer(new TaskListCellRenderer());
        taskJList.setBackground(ThemeManager.getCardBackgroundColor());
        taskJList.setForeground(ThemeManager.getTextColor());
        taskJList.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        taskJList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int index = taskJList.getSelectedIndex();
                    if (index >= 0) {
                        Object val = taskListModel.get(index);
                        if (val instanceof Task) {
                            Task task = (Task) val;
                            com.kanban.view.TaskDialog dialog = new com.kanban.view.TaskDialog(parentFrame, task);
                            dialog.setVisible(true);
                            if (dialog.isSaved()) {
                                parentFrame.triggerRefreshAll();
                            }
                        }
                    }
                }
            }
        });
        
        JScrollPane listScroll = new JScrollPane(taskJList);
        listScroll.setBorder(BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(60, 60, 60) : new Color(220, 220, 220)));
        rightPanel.add(listScroll, BorderLayout.CENTER);
        
        split.setRightComponent(rightPanel);
        add(split, BorderLayout.CENTER);
    }

    private void changeMonth(int offset) {
        currentCal.add(Calendar.MONTH, offset);
        refreshData();
    }

    public void refreshData() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy");
        lblMonthYear.setText(sdf.format(currentCal.getTime()).toUpperCase());

        new Thread(() -> {
            monthlyTasks = taskDAO.getAllTasks();
            SwingUtilities.invokeLater(this::rebuildCalendarGrid);
        }).start();
    }

    private void rebuildCalendarGrid() {
        gridPanel.removeAll();
        dayCells.clear();

        Calendar cal = (Calendar) currentCal.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        
        int startDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int offset = (startDayOfWeek == Calendar.SUNDAY) ? 6 : startDayOfWeek - 2;

        int totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Pre-fill empty offset days before month start
        for (int i = 0; i < offset; i++) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            gridPanel.add(empty);
        }

        // Fill month days
        Calendar cellCal = (Calendar) cal.clone();
        for (int day = 1; day <= totalDays; day++) {
            cellCal.set(Calendar.DAY_OF_MONTH, day);
            Date date = cellCal.getTime();

            // Find tasks matching this day
            List<Task> tasksForDay = new ArrayList<>();
            for (Task t : monthlyTasks) {
                if (t.getDueDate() != null && isSameDay(t.getDueDate(), date)) {
                    tasksForDay.add(t);
                }
            }

            DayCell cell = new DayCell(day, tasksForDay);
            gridPanel.add(cell);
            dayCells.add(cell);
        }

        // Fill remaining spaces
        int totalCells = offset + totalDays;
        int remaining = 42 - totalCells;
        for (int i = 0; i < remaining; i++) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            gridPanel.add(empty);
        }

        // Reset detail panel
        taskListModel.clear();
        taskListModel.addElement("Chọn một ngày trên lịch để xem chi tiết...");

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private boolean isSameDay(Date d1, Date d2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(d1);
        cal2.setTime(d2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
               cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    private void showTasksForDay(List<Task> tasks) {
        taskListModel.clear();
        if (tasks.isEmpty()) {
            taskListModel.addElement("Không có deadline công việc nào trong ngày này.");
            return;
        }

        for (Task t : tasks) {
            taskListModel.addElement(t);
        }
    }

    public void updateTheme() {
        setBackground(ThemeManager.getBackgroundColor());
        if (lblTitle != null) {
            lblTitle.setForeground(ThemeManager.getTextColor());
            lblTitle.setIcon(IconProvider.getCalendarIcon(24, ThemeManager.getAccentColor()));
        }
        if (lblMonthYear != null) {
            lblMonthYear.setForeground(ThemeManager.getTextColor());
        }
        rebuildCalendarGrid();
        if (taskJList != null) {
            taskJList.setBackground(ThemeManager.getCardBackgroundColor());
            taskJList.setForeground(ThemeManager.getTextColor());
            taskJList.repaint();
        }
    }

    // Inner class representing a customized Day Panel inside the monthly grid
    private class DayCell extends JPanel {
        private final int day;
        private final List<Task> dayTasks;
        private boolean isSelected = false;
        private boolean isHovered = false;
        private final JLabel lblDay;

        public DayCell(int day, List<Task> tasks) {
            this.day = day;
            this.dayTasks = tasks;

            setLayout(new BorderLayout());
            setBackground(ThemeManager.getCardBackgroundColor());
            setBorder(BorderFactory.createLineBorder(
                    ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(230, 230, 230)
            ));

            // Day Number Centered
            lblDay = new JLabel(String.valueOf(day), SwingConstants.CENTER);
            lblDay.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblDay.setForeground(ThemeManager.getTextColor());
            add(lblDay, BorderLayout.CENTER);

            // Colored Bullets Panel (Indicators for tasks)
            if (!tasks.isEmpty()) {
                JPanel bullets = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
                bullets.setOpaque(false);
                bullets.setBorder(new EmptyBorder(0, 0, 4, 0));
                
                // Max 3 bullet dots to fit clean cell
                int dots = Math.min(tasks.size(), 3);
                for (int i = 0; i < dots; i++) {
                    Task t = tasks.get(i);
                    Color dotColor = Color.GRAY;
                    if (t.getCategory() != null) {
                        dotColor = Color.decode(t.getCategory().getColor());
                    }
                    bullets.add(new BulletDot(dotColor));
                }
                add(bullets, BorderLayout.SOUTH);
            }

            // Click listener
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    clearSelections();
                    setSelected(true);
                    showTasksForDay(dayTasks);
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    isHovered = true;
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        public void setSelected(boolean val) {
            this.isSelected = val;
            if (val) {
                lblDay.setForeground(Color.WHITE);
            } else {
                lblDay.setForeground(ThemeManager.getTextColor());
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int size = 26;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (isSelected) {
                g2.setColor(ThemeManager.getAccentColor());
                g2.fillOval(x, y - 2, size, size);
            } else if (isHovered) {
                if (ThemeManager.isDarkMode()) {
                    g2.setColor(new Color(255, 255, 255, 22)); // white mờ
                } else {
                    g2.setColor(new Color(0, 0, 0, 15)); // đen mờ
                }
                g2.fillOval(x, y - 2, size, size);
            }
            g2.dispose();
        }
    }

    private void clearSelections() {
        for (DayCell cell : dayCells) {
            cell.setSelected(false);
        }
    }

    // Custom bullet dot class drawing indicator circles
    private static class BulletDot extends JComponent {
        private final Color color;

        public BulletDot(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(8, 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, 7, 7);
            g2.dispose();
        }
    }

    // --- Elegant Task list cell renderer ---
    private static class TaskListCellRenderer extends JPanel implements ListCellRenderer<Object> {
        private final JLabel lblTitle;
        private final JLabel lblCategory;
        private final JLabel lblStatus;
        private final JLabel lblPriority;

        public TaskListCellRenderer() {
            setLayout(new BorderLayout(10, 5));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(230, 230, 230)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            setOpaque(true);

            lblTitle = new JLabel();
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblTitle.setForeground(ThemeManager.getTextColor());

            lblCategory = new JLabel();
            lblCategory.setFont(new Font("Segoe UI", Font.BOLD, 9));
            lblCategory.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            lblCategory.setOpaque(true);

            lblStatus = new JLabel();
            lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblStatus.setForeground(ThemeManager.getSecondaryTextColor());

            lblPriority = new JLabel();
            lblPriority.setFont(new Font("Segoe UI", Font.BOLD, 9));
            lblPriority.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            lblPriority.setOpaque(true);

            JPanel leftFlow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            leftFlow.setOpaque(false);
            leftFlow.add(lblCategory);
            leftFlow.add(lblStatus);

            add(leftFlow, BorderLayout.WEST);
            add(lblTitle, BorderLayout.CENTER);
            add(lblPriority, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Object> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value instanceof String) {
                JLabel lbl = new JLabel((String) value);
                lbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                lbl.setForeground(ThemeManager.getSecondaryTextColor());
                lbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }

            Task task = (Task) value;
            lblTitle.setText(task.getTitle());

            // Category styling
            if (task.getCategory() != null) {
                lblCategory.setText(task.getCategory().getName().toUpperCase());
                lblCategory.setBackground(Color.decode(task.getCategory().getColor()));
                lblCategory.setForeground(Color.WHITE);
            } else {
                lblCategory.setText("CÁ NHÂN");
                lblCategory.setBackground(Color.GRAY);
                lblCategory.setForeground(Color.WHITE);
            }

            // Status configuration
            String stat = task.getStatus();
            switch (stat) {
                case "TODO": lblStatus.setText("(Cần làm)"); break;
                case "IN_PROGRESS": lblStatus.setText("(Đang làm)"); break;
                case "REVIEW": lblStatus.setText("(Kiểm tra)"); break;
                case "DONE": lblStatus.setText("(Đã xong)"); break;
                default: lblStatus.setText("(" + stat + ")");
            }

            // Priority styling
            String prio = task.getPriority();
            if (prio == null) prio = "MEDIUM";
            switch (prio) {
                case "LOW":
                    lblPriority.setText("THẤP");
                    lblPriority.setForeground(new Color(4, 120, 87));
                    lblPriority.setBackground(new Color(209, 250, 229));
                    break;
                case "MEDIUM":
                    lblPriority.setText("T.BÌNH");
                    lblPriority.setForeground(new Color(180, 83, 9));
                    lblPriority.setBackground(new Color(254, 243, 199));
                    break;
                case "HIGH":
                    lblPriority.setText("CAO");
                    lblPriority.setForeground(new Color(194, 65, 12));
                    lblPriority.setBackground(new Color(255, 237, 213));
                    break;
                case "CRITICAL":
                    lblPriority.setText("K.CẤP");
                    lblPriority.setForeground(new Color(190, 24, 74));
                    lblPriority.setBackground(new Color(254, 228, 230));
                    break;
            }

            if (isSelected) {
                setBackground(list.getSelectionBackground());
                lblTitle.setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                lblTitle.setForeground(ThemeManager.getTextColor());
            }

            return this;
        }
    }
}
