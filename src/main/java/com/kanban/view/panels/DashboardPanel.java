package com.kanban.view.panels;

import com.kanban.config.ThemeManager;
import com.kanban.dao.TaskDAO;
import com.kanban.model.Task;
import com.kanban.view.MainFrame;
import com.kanban.view.components.IconProvider;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final MainFrame parentFrame;
    private final TaskDAO taskDAO = new TaskDAO();

    // Stats components
    private JLabel lblTotalTasks;
    private JLabel lblInProgress;
    private JLabel lblOverdue;
    private JLabel lblGaugeValue;
    private PerformanceGauge performanceGauge;
    
    // Charts and summary lists
    private JPanel chartContainer;
    private JPanel listContainer;

    public DashboardPanel(MainFrame parent) {
        this.parentFrame = parent;
        
        setLayout(new BorderLayout(20, 20));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        // 1. Title Bar
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Bảng Báo Cáo Hiệu Suất Cá Nhân");
        lblTitle.setIcon(IconProvider.getDashboardIcon(24, ThemeManager.getAccentColor()));
        lblTitle.setIconTextGap(10);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.getTextColor());
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        // 2. Main Scrollable Container
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // --- KPI CARDS ROW (4 cards) ---
        JPanel cardRow = new JPanel(new GridLayout(1, 4, 20, 0));
        cardRow.setOpaque(false);
        cardRow.setMaximumSize(new Dimension(1900, 140));
        cardRow.setPreferredSize(new Dimension(800, 145));

        performanceGauge = new PerformanceGauge();
        performanceGauge.setPreferredSize(new Dimension(40, 40));
        lblGaugeValue = new JLabel("0%");

        JLabel lblIconTotal = new JLabel(IconProvider.getTasksIcon(24, ThemeManager.getTextColor()));
        JLabel lblIconProgress = new JLabel(IconProvider.getProgressIcon(24, ThemeManager.getTextColor()));
        JLabel lblIconOverdue = new JLabel(IconProvider.getWarningIcon(24, new Color(244, 63, 94)));

        cardRow.add(createKpiCard("Tổng Công Việc", lblIconTotal, lblTotalTasks = new JLabel("0"), new Color(79, 70, 229), "all"));
        cardRow.add(createKpiCard("Đang Thực Hiện", lblIconProgress, lblInProgress = new JLabel("0"), new Color(16, 185, 129), "in_progress"));
        cardRow.add(createKpiCard("Công Việc Trễ Hạn", lblIconOverdue, lblOverdue = new JLabel("0"), new Color(244, 63, 94), "overdue"));
        cardRow.add(createKpiCard("Hiệu Suất Tuần", performanceGauge, lblGaugeValue, new Color(124, 58, 237), "settings"));

        mainContent.add(cardRow);
        mainContent.add(Box.createVerticalStrut(25));

        // --- CHARTS & TRENDS ROW ---
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 25, 0));
        bottomRow.setOpaque(false);
        bottomRow.setPreferredSize(new Dimension(800, 480));

        // Left Chart Box (Category distribution)
        JPanel leftBox = new JPanel(new BorderLayout());
        leftBox.setBackground(ThemeManager.getCardBackgroundColor());
        leftBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(225, 225, 225), 1, true),
                new EmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblChartHeader = new JLabel("Phân Phối Theo Danh Mục", JLabel.LEFT);
        lblChartHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblChartHeader.setForeground(ThemeManager.getTextColor());
        leftBox.add(lblChartHeader, BorderLayout.NORTH);
        
        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setOpaque(false);
        leftBox.add(chartContainer, BorderLayout.CENTER);
        bottomRow.add(leftBox);

        // Right Box (Recent/Pomo History)
        JPanel rightBox = new JPanel(new BorderLayout());
        rightBox.setBackground(ThemeManager.getCardBackgroundColor());
        rightBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(225, 225, 225), 1, true),
                new EmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblListHeader = new JLabel("Thống Kê Pomodoro & Mục Tiêu Tuần", JLabel.LEFT);
        lblListHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblListHeader.setForeground(ThemeManager.getTextColor());
        rightBox.add(lblListHeader, BorderLayout.NORTH);
        
        listContainer = new JPanel();
        listContainer.setOpaque(false);
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBorder(new EmptyBorder(15, 5, 5, 5));
        
        rightBox.add(listContainer, BorderLayout.CENTER);
        bottomRow.add(rightBox);

        mainContent.add(bottomRow);

        JScrollPane scroll = new JScrollPane(mainContent);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JComponent visualComponent, JLabel valLabel, Color accentColor, String clickAction) {
        class KpiCardPanel extends JPanel {
            private boolean isHovered = false;

            public KpiCardPanel() {
                super(new BorderLayout(10, 5));
                setBackground(ThemeManager.getCardBackgroundColor());
                setOpaque(false);
                setBorder(new EmptyBorder(15, 20, 15, 20));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        isHovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        isHovered = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(java.awt.event.MouseEvent e) {
                        if ("settings".equals(clickAction)) {
                            parentFrame.switchToTab("settings");
                        } else {
                            TaskListPanel listPanel = parentFrame.getTaskListPanel();
                            if (listPanel != null) {
                                if ("all".equals(clickAction)) {
                                    listPanel.clearAllFilters();
                                } else if ("in_progress".equals(clickAction)) {
                                    listPanel.setFilterStatus("IN_PROGRESS");
                                } else if ("overdue".equals(clickAction)) {
                                    listPanel.setFilterOverdueOnly(true);
                                }
                                parentFrame.switchToTab("tasklist");
                            }
                        }
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw background
                Color bg = ThemeManager.getCardBackgroundColor();
                if (isHovered) {
                    bg = blendColors(bg, accentColor, 0.06f);
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Draw border
                Color borderColor = ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(225, 225, 225);
                float strokeThickness = 1.0f;
                if (isHovered) {
                    borderColor = accentColor;
                    strokeThickness = 1.5f;
                }
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(strokeThickness));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2.dispose();
                super.paintComponent(g);
            }
        }

        JPanel card = new KpiCardPanel();

        // Text title
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(ThemeManager.getSecondaryTextColor());

        // Left Accent Line
        JPanel line = new JPanel();
        line.setPreferredSize(new Dimension(4, 50));
        line.setBackground(accentColor);

        // Center Panel (Icon/Component + Value)
        JPanel center = new JPanel(new BorderLayout(25, 0));
        center.setOpaque(false);
        
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLabel.setForeground(ThemeManager.getTextColor());
        
        center.add(visualComponent, BorderLayout.WEST);
        center.add(valLabel, BorderLayout.CENTER);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(line, BorderLayout.WEST);

        return card;
    }

    private static Color blendColors(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        int a = (int) (c1.getAlpha() * (1 - ratio) + c2.getAlpha() * ratio);
        return new Color(
            Math.min(255, Math.max(0, r)),
            Math.min(255, Math.max(0, g)),
            Math.min(255, Math.max(0, b)),
            Math.min(255, Math.max(0, a))
        );
    }

    public void refreshData() {
        // Load data in background SwingWorker
        SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                // Fetch stats from DB
                List<Task> tasks = taskDAO.getAllTasks();
                int total = tasks.size();
                int inProgress = 0;
                int overdue = 0;
                
                long now = System.currentTimeMillis();
                int catStudy = 0, catWork = 0, catPersonal = 0, catProject = 0;

                for (Task t : tasks) {
                    if ("IN_PROGRESS".equals(t.getStatus())) {
                        inProgress++;
                    }
                    // Overdue if not Done, has due date, and due date is past
                    if (!"DONE".equals(t.getStatus()) && t.getDueDate() != null && t.getDueDate().getTime() < now) {
                        overdue++;
                    }

                    // Count category distribution
                    if (t.getCategory() != null) {
                        String name = t.getCategory().getName();
                        if (name.contains("Học tập")) catStudy++;
                        else if (name.contains("Công việc")) catWork++;
                        else if (name.contains("Cá nhân")) catPersonal++;
                        else if (name.contains("Dự án")) catProject++;
                    }
                }

                // Pomodoro Sessions completed this week
                int weeklyPomos = taskDAO.getCompletedPomodoroCountThisWeek();
                int completedTasks = taskDAO.getCompletedTaskCountThisWeek();
                int totalWeeklyTasks = taskDAO.getTotalTaskCountThisWeek();

                // Compute performance score:
                // completed / total * 80 + pomos / target * 20 (Target default to 10 pomodoros per week)
                double taskRatio = totalWeeklyTasks > 0 ? (double) completedTasks / totalWeeklyTasks : 0;
                double pomoRatio = Math.min(1.0, (double) weeklyPomos / 10.0);
                int score = (int) ((taskRatio * 80) + (pomoRatio * 20));
                if (totalWeeklyTasks == 0 && weeklyPomos == 0) score = 0;

                return new DashboardData(total, inProgress, overdue, score, catStudy, catWork, catPersonal, catProject, weeklyPomos, completedTasks);
            }

            @Override
            protected void done() {
                try {
                    DashboardData data = get();
                    
                    // Update KPI numbers
                    lblTotalTasks.setText(String.valueOf(data.total));
                    lblInProgress.setText(String.valueOf(data.inProgress));
                    lblOverdue.setText(String.valueOf(data.overdue));
                    
                    // Update Circular Gauge
                    performanceGauge.setValue(data.score);
                    if (lblGaugeValue != null) {
                        lblGaugeValue.setText(data.score + "%");
                    }

                    // Update JFreeChart Category Pie
                    updateCategoryChart(data.study, data.work, data.personal, data.project);

                    // Update Pomodoro summary lists
                    updatePomodoroSummaryList(data.weeklyPomos, data.completedTasks);
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateCategoryChart(int study, int work, int personal, int project) {
        chartContainer.removeAll();

        DefaultPieDataset dataset = new DefaultPieDataset();
        if (study > 0) dataset.setValue("Học tập", study);
        if (work > 0) dataset.setValue("Công việc", work);
        if (personal > 0) dataset.setValue("Cá nhân", personal);
        if (project > 0) dataset.setValue("Dự án", project);

        // If dataset is completely empty, add a placeholder
        if (study == 0 && work == 0 && personal == 0 && project == 0) {
            dataset.setValue("Chưa có công việc", 1);
        }

        JFreeChart chart = ChartFactory.createPieChart("", dataset, true, true, false);
        chart.setBackgroundPaint(null); // Transparent background!

        // Styles
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(null);
        plot.setOutlineVisible(false);
        plot.setLabelGenerator(null); // Cleaner visual style without text tags pointer
        plot.setCircular(true);
        plot.setInteriorGap(0.08);
        plot.setShadowPaint(null);
        plot.setShadowXOffset(0.0);
        plot.setShadowYOffset(0.0);

        // Add padding to prevent clipping
        chart.setPadding(new org.jfree.chart.ui.RectangleInsets(10, 10, 10, 10));
        
        // Match specific colors
        plot.setSectionPaint("Học tập", Color.decode("#4F46E5")); // Indigo
        plot.setSectionPaint("Công việc", Color.decode("#10B981")); // Emerald
        plot.setSectionPaint("Cá nhân", Color.decode("#F59E0B")); // Amber
        plot.setSectionPaint("Dự án", Color.decode("#F43F5E")); // Rose
        plot.setSectionPaint("Chưa có công việc", Color.LIGHT_GRAY);

        // Legend styles
        chart.getLegend().setBackgroundPaint(null);
        chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (ThemeManager.isDarkMode()) {
            chart.getLegend().setItemPaint(Color.WHITE);
        } else {
            chart.getLegend().setItemPaint(Color.DARK_GRAY);
        }

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setOpaque(false);
        chartPanel.setBackground(new Color(0, 0, 0, 0));
        chartPanel.setMinimumDrawWidth(10);
        chartPanel.setMinimumDrawHeight(10);
        chartPanel.setMaximumDrawWidth(3000);
        chartPanel.setMaximumDrawHeight(3000);
        chartPanel.addChartMouseListener(new org.jfree.chart.ChartMouseListener() {
            @Override
            public void chartMouseClicked(org.jfree.chart.ChartMouseEvent event) {
                // Do nothing
            }

            @Override
            public void chartMouseMoved(org.jfree.chart.ChartMouseEvent event) {
                org.jfree.chart.entity.ChartEntity entity = event.getEntity();
                if (entity != null && (entity instanceof org.jfree.chart.entity.PieSectionEntity || 
                                       entity instanceof org.jfree.chart.entity.LegendItemEntity)) {
                    chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    chartPanel.setCursor(Cursor.getDefaultCursor());
                }
            }
        });
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }

    private void updatePomodoroSummaryList(int weeklyPomos, int completedTasks) {
        listContainer.removeAll();
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 13);
        Color textCol = ThemeManager.getTextColor();
        Color subTextCol = ThemeManager.getSecondaryTextColor();

        // 1. Pomodoro Focus Summary
        JPanel pomoRow = new JPanel(new BorderLayout(15, 0));
        pomoRow.setOpaque(false);
        JLabel lblPomoTitle = new JLabel("Phiên Pomodoro hoàn thành tuần này:");
        lblPomoTitle.setIcon(IconProvider.getClockIcon(18, ThemeManager.getAccentColor()));
        lblPomoTitle.setIconTextGap(8);
        lblPomoTitle.setFont(labelFont);
        lblPomoTitle.setForeground(textCol);
        
        JLabel lblPomoVal = new JLabel(weeklyPomos + " / 10");
        lblPomoVal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPomoVal.setForeground(ThemeManager.getAccentColor());
        pomoRow.add(lblPomoTitle, BorderLayout.WEST);
        pomoRow.add(lblPomoVal, BorderLayout.EAST);
        
        // Pomo progress bar
        JProgressBar pomoProgress = new JProgressBar(0, 10);
        pomoProgress.setValue(Math.min(weeklyPomos, 10));
        pomoProgress.setPreferredSize(new Dimension(300, 8));
        pomoProgress.setForeground(new Color(244, 63, 94)); // Tomato Red for Pomodoro progress!

        // 2. Weekly tasks completed
        JPanel taskRow = new JPanel(new BorderLayout(15, 0));
        taskRow.setOpaque(false);
        JLabel lblTaskTitle = new JLabel("Công việc đã hoàn thành tuần này:");
        lblTaskTitle.setIcon(IconProvider.getTasksIcon(18, Color.decode("#10B981")));
        lblTaskTitle.setIconTextGap(8);
        lblTaskTitle.setFont(labelFont);
        lblTaskTitle.setForeground(textCol);
        
        JLabel lblTaskVal = new JLabel(String.valueOf(completedTasks));
        lblTaskVal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTaskVal.setForeground(Color.decode("#10B981"));
        taskRow.add(lblTaskTitle, BorderLayout.WEST);
        taskRow.add(lblTaskVal, BorderLayout.EAST);

        // Advice text based on scores
        JLabel lblAdvice = new JLabel();
        lblAdvice.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblAdvice.setForeground(subTextCol);
        lblAdvice.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        if (weeklyPomos >= 6 && completedTasks >= 4) {
            lblAdvice.setText("<html><b>Xuất sắc!</b> Bạn đang có một tuần học tập và làm việc cực kỳ năng suất. Hãy tiếp tục duy trì phong độ này nhé!</html>");
        } else if (weeklyPomos > 0 || completedTasks > 0) {
            lblAdvice.setText("<html><b>Đang làm tốt!</b> Hãy hoàn thành thêm vài công việc nữa và bật Pomodoro tập trung để bứt phá hiệu suất nhé!</html>");
        } else {
            lblAdvice.setText("<html><b>Bắt đầu tuần mới nào!</b> Lên lịch cho các công việc cần làm và khởi động phiên Pomodoro đầu tiên của tuần nhé.</html>");
        }

        listContainer.add(pomoRow);
        listContainer.add(Box.createVerticalStrut(8));
        listContainer.add(pomoProgress);
        listContainer.add(Box.createVerticalStrut(20));
        listContainer.add(taskRow);
        listContainer.add(Box.createVerticalStrut(15));
        listContainer.add(new JSeparator(JSeparator.HORIZONTAL));
        listContainer.add(lblAdvice);

        listContainer.revalidate();
        listContainer.repaint();
    }

    // Helper static class to pack fetched dashboard metrics
    private static class DashboardData {
        int total;
        int inProgress;
        int overdue;
        int score;
        int study, work, personal, project;
        int weeklyPomos;
        int completedTasks;

        public DashboardData(int total, int inProgress, int overdue, int score, int study, int work, int personal, int project, int weeklyPomos, int completedTasks) {
            this.total = total;
            this.inProgress = inProgress;
            this.overdue = overdue;
            this.score = score;
            this.study = study;
            this.work = work;
            this.personal = personal;
            this.project = project;
            this.weeklyPomos = weeklyPomos;
            this.completedTasks = completedTasks;
        }
    }

    public void updateTheme() {
        setBackground(ThemeManager.getBackgroundColor());
        removeAll();
        initUI();
        revalidate();
        repaint();
        refreshData();
    }
}

// Custom paint component for drawing a beautiful modern radial circular performance score gauge
class PerformanceGauge extends JComponent {
    private int value = 0; // 0 to 100

    public PerformanceGauge() {
        setOpaque(false);
    }

    public void setValue(int val) {
        this.value = val;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int strokeWidth = 5;
        int margin = 2;
        int size = Math.min(getWidth(), getHeight()) - (margin * 2);
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        // Background Circle (Muted track)
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (ThemeManager.isDarkMode()) {
            g2.setColor(new Color(50, 50, 50));
        } else {
            g2.setColor(new Color(220, 220, 225));
        }
        g2.draw(new Arc2D.Double(x + strokeWidth/2.0, y + strokeWidth/2.0, size - strokeWidth, size - strokeWidth, 0, 360, Arc2D.OPEN));

        // Foreground Active Arc with gradient!
        // Start from top (-90 degrees offset in Swing standard is 90 degrees)
        double extent = -(value / 100.0) * 360.0;
        
        // Define clean performance color (Green if high, Yellow medium, Purple/Indigo low)
        Color accentGrad;
        if (value >= 75) {
            accentGrad = new Color(16, 185, 129); // Emerald
        } else if (value >= 40) {
            accentGrad = new Color(245, 158, 11); // Amber
        } else {
            accentGrad = new Color(124, 58, 237); // Purple
        }

        g2.setColor(accentGrad);
        g2.draw(new Arc2D.Double(x + strokeWidth/2.0, y + strokeWidth/2.0, size - strokeWidth, size - strokeWidth, 90, extent, Arc2D.OPEN));

        g2.dispose();
    }
}
