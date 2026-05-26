package com.kanban.view.panels;

import com.kanban.config.ThemeManager;
import com.kanban.dao.NotificationDAO;
import com.kanban.model.Notification;
import com.kanban.view.MainFrame;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class NotificationPanel extends JPanel {
    private final MainFrame parentFrame;
    private final NotificationDAO notificationDAO = new NotificationDAO();

    private JLabel lblTitle;
    private JButton btnMarkRead;
    private JButton btnClearAll;
    private JPanel listPanel;
    private JScrollPane scrollPane;

    public NotificationPanel(MainFrame parent) {
        this.parentFrame = parent;

        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- 1. Top Title & Actions Bar ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        // Header Title
        lblTitle = new JLabel("Thông Báo Hệ Thống");
        lblTitle.setIcon(IconProvider.getBellIcon(24, ThemeManager.getAccentColor()));
        lblTitle.setIconTextGap(10);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.getTextColor());
        topBar.add(lblTitle, BorderLayout.WEST);

        // Action Buttons Panel
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);

        btnMarkRead = new JButton("Đánh dấu đã đọc");
        btnMarkRead.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnMarkRead.putClientProperty("JButton.buttonType", "outlined");
        btnMarkRead.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMarkRead.addActionListener(e -> markAllAsRead());
        actions.add(btnMarkRead);

        btnClearAll = new JButton("Xóa tất cả");
        btnClearAll.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClearAll.setForeground(new Color(244, 63, 94)); // Red warning
        btnClearAll.putClientProperty("JButton.buttonType", "outlined");
        btnClearAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClearAll.addActionListener(e -> clearAllNotifications());
        actions.add(btnClearAll);

        topBar.add(actions, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- 2. Notifications Scroll Container ---
        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new GridBagLayout());

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        new Thread(() -> {
            List<Notification> list = notificationDAO.getAllNotifications();
            SwingUtilities.invokeLater(() -> populateNotifications(list));
        }).start();
    }

    private void populateNotifications(List<Notification> list) {
        listPanel.removeAll();

        if (list.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setOpaque(false);
            
            JLabel lblEmpty = new JLabel("Không có thông báo nào.", JLabel.CENTER);
            lblEmpty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            lblEmpty.setForeground(ThemeManager.getSecondaryTextColor());
            emptyPanel.add(lblEmpty);

            GridBagConstraints gbcEmpty = new GridBagConstraints();
            gbcEmpty.gridx = 0;
            gbcEmpty.gridy = 0;
            gbcEmpty.weightx = 1.0;
            gbcEmpty.weighty = 1.0;
            gbcEmpty.fill = GridBagConstraints.BOTH;
            listPanel.add(emptyPanel, gbcEmpty);
        } else {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1.0;
            gbc.weighty = 0.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(0, 0, 12, 0); // Spacing between notification cards

            for (Notification n : list) {
                NotificationCard card = new NotificationCard(n);
                listPanel.add(card, gbc);
                gbc.gridy++;
            }

            // Heavyweight vertical spacer to push all notification cards to the top
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.insets = new Insets(0, 0, 0, 0);
            JPanel spacer = new JPanel();
            spacer.setOpaque(false);
            listPanel.add(spacer, gbc);
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private void markAllAsRead() {
        new Thread(() -> {
            notificationDAO.markAllAsRead();
            SwingUtilities.invokeLater(() -> parentFrame.triggerRefreshAll());
        }).start();
    }

    private void clearAllNotifications() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa toàn bộ thông báo lịch sử?",
                "Xác Nhận Xóa Hết",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                notificationDAO.clearAllNotifications();
                SwingUtilities.invokeLater(() -> parentFrame.triggerRefreshAll());
            }).start();
        }
    }

    public void updateTheme() {
        setBackground(ThemeManager.getBackgroundColor());
        if (lblTitle != null) {
            lblTitle.setForeground(ThemeManager.getTextColor());
            lblTitle.setIcon(IconProvider.getBellIcon(24, ThemeManager.getAccentColor()));
        }
        if (btnMarkRead != null) {
            btnMarkRead.setForeground(ThemeManager.getTextColor());
        }
        if (btnClearAll != null) {
            btnClearAll.setForeground(new Color(244, 63, 94));
        }
        
        for (Component comp : listPanel.getComponents()) {
            if (comp instanceof NotificationCard) {
                ((NotificationCard) comp).updateTheme();
            }
        }
    }

    // Inner class representing a beautiful Notification item card
    private class NotificationCard extends JPanel {
        private final Notification notification;
        private JLabel lblCardTitle;
        private JLabel lblCardMessage;
        private JLabel lblCardTime;
        private JPanel leftIndicatorLine;

        public NotificationCard(Notification n) {
            this.notification = n;

            setLayout(new BorderLayout(15, 6));
            setBackground(ThemeManager.getCardBackgroundColor());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(220, 220, 225), 1, true),
                    new EmptyBorder(12, 15, 12, 18)
            ));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Colored Vertical Left Accent Bar
            Color indicatorColor = getCategoryColor(notification.getType());
            leftIndicatorLine = new JPanel();
            leftIndicatorLine.setPreferredSize(new Dimension(4, 50));
            leftIndicatorLine.setBackground(indicatorColor);
            add(leftIndicatorLine, BorderLayout.WEST);

            // Text Panel
            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            // Title
            lblCardTitle = new JLabel(notification.getTitle());
            lblCardTitle.setFont(new Font("Segoe UI", notification.isRead() ? Font.PLAIN : Font.BOLD, 14));
            lblCardTitle.setForeground(ThemeManager.getTextColor());
            textPanel.add(lblCardTitle);
            textPanel.add(Box.createVerticalStrut(4));

            // Message
            String escapedMsg = notification.getMessage().replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
            lblCardMessage = new JLabel("<html>" + escapedMsg + "</html>");
            lblCardMessage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblCardMessage.setForeground(ThemeManager.getTextColor());
            textPanel.add(lblCardMessage);

            add(textPanel, BorderLayout.CENTER);

            // Time and Status Indicator at the Right
            JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
            rightPanel.setOpaque(false);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy");
            String timeStr = notification.getCreatedAt() != null ? sdf.format(notification.getCreatedAt()) : "";
            lblCardTime = new JLabel(timeStr);
            lblCardTime.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblCardTime.setForeground(ThemeManager.getSecondaryTextColor());
            rightPanel.add(lblCardTime, BorderLayout.NORTH);

            // Subtle unread dot
            if (!notification.isRead()) {
                JLabel unreadDot = new JLabel("•");
                unreadDot.setFont(new Font("Segoe UI", Font.BOLD, 24));
                unreadDot.setForeground(ThemeManager.getAccentColor());
                unreadDot.setHorizontalAlignment(SwingConstants.RIGHT);
                rightPanel.add(unreadDot, BorderLayout.SOUTH);
            }

            add(rightPanel, BorderLayout.EAST);

            // Add Hover Effects
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(ThemeManager.getAccentColor(), 1, true),
                            new EmptyBorder(12, 15, 12, 18)
                    ));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(220, 220, 225), 1, true),
                            new EmptyBorder(12, 15, 12, 18)
                    ));
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!notification.isRead()) {
                        new Thread(() -> {
                            notificationDAO.markAsRead(notification.getId());
                            SwingUtilities.invokeLater(() -> parentFrame.triggerRefreshAll());
                        }).start();
                    }
                }
            });
        }

        private Color getCategoryColor(String type) {
            if (type == null) return ThemeManager.getAccentColor();
            switch (type.toUpperCase()) {
                case "SUCCESS":
                    return new Color(16, 185, 129); // Emerald Green
                case "WARNING":
                    return new Color(245, 158, 11); // Amber Orange
                case "DANGER":
                    return new Color(244, 63, 94);  // Rose Red
                case "INFO":
                default:
                    return new Color(79, 70, 229);  // Indigo Blue
            }
        }

        public void updateTheme() {
            setBackground(ThemeManager.getCardBackgroundColor());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(220, 220, 225), 1, true),
                    new EmptyBorder(12, 15, 12, 18)
            ));
            if (lblCardTitle != null) {
                lblCardTitle.setForeground(ThemeManager.getTextColor());
            }
            if (lblCardMessage != null) {
                lblCardMessage.setForeground(ThemeManager.getTextColor());
            }
            if (lblCardTime != null) {
                lblCardTime.setForeground(ThemeManager.getSecondaryTextColor());
            }
            if (leftIndicatorLine != null) {
                leftIndicatorLine.setBackground(getCategoryColor(notification.getType()));
            }
        }
    }
}
