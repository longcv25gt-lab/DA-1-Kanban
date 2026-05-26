package com.kanban.view.panels;

import com.kanban.config.ThemeManager;
import com.kanban.model.Task;
import com.kanban.view.TaskDialog;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class KanbanColumn extends JPanel {
    private final String title;
    private final Color accentColor;
    private final KanbanPanel parentPanel;
    private final JPanel cardsPanel;
    private final JLabel lblCount;
    private JLabel lblTitle;
    private JButton btnQuickAdd;

    public KanbanColumn(String title, Color accentColor, KanbanPanel parentPanel) {
        this.title = title;
        this.accentColor = accentColor;
        this.parentPanel = parentPanel;

        setLayout(new BorderLayout(0, 10));
        setBackground(ThemeManager.getSidebarBackgroundColor());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(220, 220, 225), 1, true),
                new EmptyBorder(12, 10, 12, 10)
        ));

        // Enforce bounds that allow columns to stretch inside GridLayout
        setPreferredSize(new Dimension(260, 600));
        setMinimumSize(new Dimension(220, 200));
        setMaximumSize(new Dimension(9999, 9999));

        // Column Header Panel
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 5, 8, 5));

        Icon headerIcon = null;
        if (title.contains("Cần làm") || title.contains("Todo")) {
            headerIcon = IconProvider.getTasksIcon(16, ThemeManager.getTextColor());
        } else if (title.contains("Đang làm") || title.contains("In Progress")) {
            headerIcon = IconProvider.getProgressIcon(16, ThemeManager.getTextColor());
        } else if (title.contains("Kiểm tra") || title.contains("Review")) {
            headerIcon = IconProvider.getSearchIcon(16, ThemeManager.getTextColor());
        } else if (title.contains("Đã xong") || title.contains("Done")) {
            headerIcon = IconProvider.getCheckIcon(16, ThemeManager.getTextColor());
        }

        lblTitle = new JLabel(title.toUpperCase(), headerIcon, SwingConstants.LEFT);
        lblTitle.setIconTextGap(6);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(ThemeManager.getTextColor());
        header.add(lblTitle, BorderLayout.WEST);

        // Right side of Header: count + quick add button
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);

        lblCount = new JLabel("0");
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCount.setForeground(Color.WHITE);
        lblCount.setOpaque(true);
        lblCount.setBackground(accentColor);
        lblCount.setBorder(BorderFactory.createEmptyBorder(1, 8, 1, 8));
        rightHeader.add(lblCount);

        btnQuickAdd = new JButton(IconProvider.getPlusIcon(12, ThemeManager.getTextColor()));
        btnQuickAdd.setPreferredSize(new Dimension(20, 20));
        btnQuickAdd.setContentAreaFilled(false);
        btnQuickAdd.setBorder(BorderFactory.createEmptyBorder());
        btnQuickAdd.setFocusPainted(false);
        btnQuickAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnQuickAdd.setToolTipText("Thêm nhanh công việc vào cột này");
        btnQuickAdd.addActionListener(e -> quickAddTask());
        rightHeader.add(btnQuickAdd);

        header.add(rightHeader, BorderLayout.EAST);
        
        // Dynamic bottom indicator line
        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(50, 3));
        indicator.setBackground(accentColor);
        header.add(indicator, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        // Cards Scrollable Container with GridBagLayout stack
        cardsPanel = new ScrollablePanel(new GridBagLayout());
        cardsPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        add(scroll, BorderLayout.CENTER);
    }

    public void populateCards(List<Task> tasks) {
        cardsPanel.removeAll();
        lblCount.setText(String.valueOf(tasks.size()));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0); // Spacing between cards

        for (Task task : tasks) {
            TaskCard card = new TaskCard(task, parentPanel);
            cardsPanel.add(card, gbc);
            gbc.gridy++;
        }

        // Heavyweight vertical spacer to push all task cards to the top
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        cardsPanel.add(spacer, gbc);

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void quickAddTask() {
        String statusStr = "TODO";
        if (title.contains("Đang làm") || title.contains("In Progress")) {
            statusStr = "IN_PROGRESS";
        } else if (title.contains("Kiểm tra") || title.contains("Review")) {
            statusStr = "REVIEW";
        } else if (title.contains("Đã xong") || title.contains("Done")) {
            statusStr = "DONE";
        }

        Task tempTask = new Task();
        tempTask.setStatus(statusStr);

        TaskDialog dialog = new TaskDialog(parentPanel.getParentFrame(), tempTask);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            parentPanel.getParentFrame().triggerRefreshAll();
        }
    }

    public void updateTheme() {
        setBackground(ThemeManager.getSidebarBackgroundColor());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(220, 220, 225), 1, true),
                new EmptyBorder(12, 10, 12, 10)
        ));
        
        if (lblTitle != null) {
            lblTitle.setForeground(ThemeManager.getTextColor());
            Icon newIcon = null;
            if (title.contains("Cần làm") || title.contains("Todo")) {
                newIcon = IconProvider.getTasksIcon(16, ThemeManager.getTextColor());
            } else if (title.contains("Đang làm") || title.contains("In Progress")) {
                newIcon = IconProvider.getProgressIcon(16, ThemeManager.getTextColor());
            } else if (title.contains("Kiểm tra") || title.contains("Review")) {
                newIcon = IconProvider.getSearchIcon(16, ThemeManager.getTextColor());
            } else if (title.contains("Đã xong") || title.contains("Done")) {
                newIcon = IconProvider.getCheckIcon(16, ThemeManager.getTextColor());
            }
            lblTitle.setIcon(newIcon);
        }
        if (btnQuickAdd != null) {
            btnQuickAdd.setIcon(IconProvider.getPlusIcon(12, ThemeManager.getTextColor()));
        }
        
        for (Component comp : cardsPanel.getComponents()) {
            if (comp instanceof TaskCard) {
                ((TaskCard) comp).updateTheme();
            }
        }
    }

    // Scrollable panel to force children to wrap at the JScrollPane's viewport width
    private static class ScrollablePanel extends JPanel implements Scrollable {
        public ScrollablePanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
