package com.kanban.view.panels;

import com.kanban.config.ThemeManager;
import com.kanban.dao.TaskDAO;
import com.kanban.model.Task;
import com.kanban.view.TaskDialog;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;

public class TaskCard extends JPanel {
    private final Task task;
    private final KanbanPanel parentPanel;
    private final TaskDAO taskDAO = new TaskDAO();

    // Fields to allow dynamic theme updates
    private JLabel lblTitle;
    private JLabel lblDesc;
    private JButton btnMore;
    private JLabel lblDue;
    private JProgressBar progressBar;
    private JLabel lblProg;
    private boolean isHovered = false;

    public TaskCard(Task task, KanbanPanel parent) {
        this.task = task;
        this.parentPanel = parent;

        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeManager.getCardBackgroundColor());
        setOpaque(false);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        initUI();
        addMouseHoverEffects();
    }

    private void initUI() {
        // --- 1. Top Bar: Category Tag & Priority Badge + "More" options ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        // Category Tag
        if (task.getCategory() != null) {
            String catName = task.getCategory().getName();
            String catColor = task.getCategory().getColor();
            topBar.add(new CategoryBadge(catName, Color.decode(catColor)), BorderLayout.WEST);
        } else {
            topBar.add(new CategoryBadge("CÁ NHÂN", new Color(120, 120, 120)), BorderLayout.WEST);
        }

        // East Panel: Priority + More Button
        JPanel eastPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        eastPanel.setOpaque(false);

        // Priority Badge
        eastPanel.add(createPriorityBadge(task.getPriority()));

        // More Options Button (⋮)
        btnMore = new JButton(IconProvider.getMoreIcon(14, ThemeManager.getSecondaryTextColor())) {
            private boolean isBtnHovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        isBtnHovered = true;
                        repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        isBtnHovered = false;
                        repaint();
                    }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                if (isBtnHovered) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (ThemeManager.isDarkMode()) {
                        g2.setColor(new Color(255, 255, 255, 22)); // white mờ
                    } else {
                        g2.setColor(new Color(0, 0, 0, 15)); // đen mờ
                    }
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btnMore.setPreferredSize(new Dimension(20, 20));
        btnMore.setContentAreaFilled(false);
        btnMore.setBorder(BorderFactory.createEmptyBorder());
        btnMore.setFocusPainted(false);
        btnMore.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMore.setToolTipText("Thao tác công việc");
        btnMore.addActionListener(e -> showCardPopupMenu(btnMore));
        eastPanel.add(btnMore);

        topBar.add(eastPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- 2. Center: Title & Description & SubTask Progress ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

        // Title
        lblTitle = new JLabel("<html><b>" + task.getTitle() + "</b></html>");
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setForeground(ThemeManager.getTextColor());
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(lblTitle);

        // Description (Truncated if long, format breaks with <br>)
        String desc = task.getDescription();
        if (desc != null && !desc.trim().isEmpty()) {
            // Setup tooltip showing the full description wrapped to 250px
            String escapedFullDesc = desc.replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
            setToolTipText("<html><body style='width: 250px; font-family: Segoe UI; font-size: 11px;'>" + escapedFullDesc + "</body></html>");

            String displayDesc = desc;
            if (displayDesc.length() > 150) {
                displayDesc = displayDesc.substring(0, 145) + "...";
            }
            String formattedDesc = displayDesc.replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
            
            lblDesc = new JLabel("<html>" + formattedDesc + "</html>");
            lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblDesc.setForeground(ThemeManager.getSecondaryTextColor());
            lblDesc.setBorder(new EmptyBorder(5, 0, 5, 0));
            lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
            centerPanel.add(lblDesc);
        }

        // Subtask checklist progress
        if (task.getTotalSubTaskCount() > 0) {
            int completed = task.getCompletedSubTaskCount();
            int total = task.getTotalSubTaskCount();
            
            JPanel progPanel = new JPanel(new BorderLayout(5, 2));
            progPanel.setOpaque(false);
            progPanel.setBorder(new EmptyBorder(6, 0, 4, 0));
            progPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblProg = new JLabel("Checklist: " + completed + "/" + total);
            lblProg.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblProg.setForeground(ThemeManager.getSecondaryTextColor());
            progPanel.add(lblProg, BorderLayout.NORTH);

            progressBar = new JProgressBar(0, total);
            progressBar.setValue(completed);
            progressBar.setPreferredSize(new Dimension(100, 6));
            progressBar.setForeground(ThemeManager.getAccentColor());
            progPanel.add(progressBar, BorderLayout.CENTER);
            
            centerPanel.add(progPanel);
        }

        add(centerPanel, BorderLayout.CENTER);

        // --- 3. Bottom Bar: Due Date ---
        if (task.getDueDate() != null) {
            JPanel bottomBar = new JPanel(new BorderLayout());
            bottomBar.setOpaque(false);
            bottomBar.setBorder(new EmptyBorder(5, 0, 0, 0));

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            lblDue = new JLabel();
            lblDue.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblDue.setIcon(IconProvider.getClockIcon(12, ThemeManager.getSecondaryTextColor()));
            
            // Highlight overdue in red
            if (!"DONE".equals(task.getStatus()) && task.getDueDate().getTime() < System.currentTimeMillis()) {
                lblDue.setForeground(Color.decode("#F43F5E"));
                lblDue.setIcon(IconProvider.getClockIcon(12, Color.decode("#F43F5E")));
                lblDue.setText(" TRỄ: " + sdf.format(task.getDueDate()));
            } else {
                lblDue.setForeground(ThemeManager.getSecondaryTextColor());
                lblDue.setText(" " + sdf.format(task.getDueDate()));
            }
            bottomBar.add(lblDue, BorderLayout.WEST);
            add(bottomBar, BorderLayout.SOUTH);
        }
    }

    private CapsuleBadge createPriorityBadge(String prio) {
        if (prio == null) prio = "MEDIUM";
        switch (prio) {
            case "LOW":
                return new CapsuleBadge("Thấp", new Color(4, 120, 87), new Color(209, 250, 229)); // Emerald Dark/Light
            case "MEDIUM":
                return new CapsuleBadge("Trung bình", new Color(180, 83, 9), new Color(254, 243, 199)); // Amber Dark/Light
            case "HIGH":
                return new CapsuleBadge("Cao", new Color(194, 65, 12), new Color(255, 237, 213)); // Orange Dark/Light
            case "CRITICAL":
                return new CapsuleBadge("Khẩn cấp", new Color(190, 24, 74), new Color(254, 228, 230)); // Rose Dark/Light
            default:
                return new CapsuleBadge(prio, ThemeManager.getTextColor(), ThemeManager.getBackgroundColor());
        }
    }

    private void showCardPopupMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem itemEdit = new JMenuItem("Chỉnh sửa", IconProvider.getEditIcon(14, ThemeManager.getTextColor()));
        itemEdit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemEdit.addActionListener(e -> editTask());
        menu.add(itemEdit);

        JMenu subMove = new JMenu("Di chuyển sang");
        subMove.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subMove.setIcon(IconProvider.getKanbanIcon(14, ThemeManager.getTextColor()));

        String currentStatus = task.getStatus();
        if (!"TODO".equals(currentStatus)) {
            JMenuItem mTodo = new JMenuItem("Cần làm (Todo)");
            mTodo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            mTodo.addActionListener(e -> updateStatus("TODO"));
            subMove.add(mTodo);
        }
        if (!"IN_PROGRESS".equals(currentStatus)) {
            JMenuItem mInProg = new JMenuItem("Đang làm (In Progress)");
            mInProg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            mInProg.addActionListener(e -> updateStatus("IN_PROGRESS"));
            subMove.add(mInProg);
        }
        if (!"REVIEW".equals(currentStatus)) {
            JMenuItem mReview = new JMenuItem("Kiểm tra (Review)");
            mReview.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            mReview.addActionListener(e -> updateStatus("REVIEW"));
            subMove.add(mReview);
        }
        if (!"DONE".equals(currentStatus)) {
            JMenuItem mDone = new JMenuItem("Đã xong (Done)");
            mDone.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            mDone.addActionListener(e -> updateStatus("DONE"));
            subMove.add(mDone);
        }
        menu.add(subMove);

        menu.addSeparator();

        JMenuItem itemDelete = new JMenuItem("Xóa công việc", IconProvider.getDeleteIcon(14, new Color(244, 63, 94)));
        itemDelete.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemDelete.setForeground(new Color(244, 63, 94));
        itemDelete.addActionListener(e -> deleteTask());
        menu.add(itemDelete);

        menu.show(invoker, 0, invoker.getHeight());
    }

    private void addMouseHoverEffects() {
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

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editTask();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw Background
        Color bg = ThemeManager.getCardBackgroundColor();
        if (isHovered) {
            bg = blendColors(bg, ThemeManager.getAccentColor(), 0.06f);
        }
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        // Draw Border
        Color borderColor = ThemeManager.isDarkMode() ? new Color(60, 60, 60) : new Color(210, 210, 210);
        float strokeThickness = 1.0f;
        if (isHovered) {
            borderColor = ThemeManager.getAccentColor();
            strokeThickness = 1.5f;
        }
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(strokeThickness));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        g2.dispose();
        super.paintComponent(g);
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

    private void updateStatus(String status) {
        new Thread(() -> {
            String oldStatus = task.getStatus();
            boolean ok = taskDAO.updateTaskStatus(task.getId(), status);
            if (ok) {
                if (oldStatus != null && !oldStatus.equals(status)) {
                    String oldStatusStr = getFriendlyStatus(oldStatus);
                    String newStatusStr = getFriendlyStatus(status);
                    new com.kanban.dao.NotificationDAO().addNotification(new com.kanban.model.Notification(
                        "Di chuyển công việc",
                        "Công việc '" + task.getTitle() + "' đã chuyển từ '" + oldStatusStr + "' sang '" + newStatusStr + "'",
                        "SUCCESS"
                    ));
                    SwingUtilities.invokeLater(() -> {
                        parentPanel.getParentFrame().showWindowsNotification(
                            "Di chuyển công việc",
                            "Công việc '" + task.getTitle() + "' đã chuyển sang '" + newStatusStr + "'",
                            "SUCCESS"
                        );
                    });
                }
                SwingUtilities.invokeLater(() -> parentPanel.getParentFrame().triggerRefreshAll());
            }
        }).start();
    }

    private String getFriendlyStatus(String status) {
        if (status == null) return "Cần làm";
        return switch (status) {
            case "TODO" -> "Cần làm";
            case "IN_PROGRESS" -> "Đang làm";
            case "REVIEW" -> "Kiểm tra";
            case "DONE" -> "Đã xong";
            default -> status;
        };
    }

    private void editTask() {
        TaskDialog dialog = new TaskDialog(parentPanel.getParentFrame(), task);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            parentPanel.getParentFrame().triggerRefreshAll();
        }
    }

    private void deleteTask() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa công việc này?",
                "Xác Nhận Xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                String taskTitle = task.getTitle();
                boolean ok = taskDAO.deleteTask(task.getId());
                if (ok) {
                    new com.kanban.dao.NotificationDAO().addNotification(new com.kanban.model.Notification(
                        "Xóa công việc",
                        "Công việc '" + taskTitle + "' đã bị xóa thành công.",
                        "DANGER"
                    ));
                    SwingUtilities.invokeLater(() -> {
                        parentPanel.getParentFrame().showWindowsNotification(
                            "Xóa công việc",
                            "Công việc '" + taskTitle + "' đã bị xóa thành công.",
                            "ERROR"
                        );
                        parentPanel.getParentFrame().triggerRefreshAll();
                    });
                }
            }).start();
        }
    }

    public void updateTheme() {
        setBackground(ThemeManager.getCardBackgroundColor());
        setBorder(new EmptyBorder(12, 12, 12, 12));
        if (lblTitle != null) {
            lblTitle.setForeground(ThemeManager.getTextColor());
        }
        if (lblDesc != null) {
            lblDesc.setForeground(ThemeManager.getSecondaryTextColor());
        }
        if (btnMore != null) {
            btnMore.setIcon(IconProvider.getMoreIcon(14, ThemeManager.getSecondaryTextColor()));
        }
        if (lblProg != null) {
            lblProg.setForeground(ThemeManager.getSecondaryTextColor());
        }
        if (progressBar != null) {
            progressBar.setForeground(ThemeManager.getAccentColor());
        }
        if (lblDue != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            if (!"DONE".equals(task.getStatus()) && task.getDueDate() != null && task.getDueDate().getTime() < System.currentTimeMillis()) {
                lblDue.setForeground(Color.decode("#F43F5E"));
                lblDue.setIcon(IconProvider.getClockIcon(12, Color.decode("#F43F5E")));
            } else {
                lblDue.setForeground(ThemeManager.getSecondaryTextColor());
                lblDue.setIcon(IconProvider.getClockIcon(12, ThemeManager.getSecondaryTextColor()));
            }
        }
        repaint();
    }

    // --- Elegant custom rounded capsule components ---
    private static class CapsuleBadge extends JLabel {
        private final Color bgColor;

        public CapsuleBadge(String text, Color textColor, Color bgColor) {
            super(text);
            this.bgColor = bgColor;
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CategoryBadge extends JLabel {
        private final Color bgColor;

        public CategoryBadge(String text, Color bgColor) {
            super(text.toUpperCase());
            this.bgColor = bgColor;
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 9));
            setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8); // nice 8px rounded corners
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
