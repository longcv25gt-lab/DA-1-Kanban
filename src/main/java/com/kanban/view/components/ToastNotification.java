package com.kanban.view.components;

import com.kanban.config.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * A beautiful, non-blocking toast notification popup.
 * Slides up from the bottom right and automatically slides down/dismisses after a delay.
 */
public class ToastNotification extends JWindow {
    private final int width = 340;
    private final int height = 85;
    private final int targetX;
    private final int targetY;
    private final int startY;
    private boolean isDismissing = false;
    private Timer autoCloseTimer;

    public ToastNotification(JFrame parent, String title, String message, String type) {
        super(parent);

        // Styling properties
        boolean dark = ThemeManager.isDarkMode();
        Color bg = ThemeManager.getCardBackgroundColor();
        Color fg = ThemeManager.getTextColor();
        Color secondaryFg = ThemeManager.getSecondaryTextColor();
        
        // Type color indicator
        Color typeColor = ThemeManager.getAccentColor();
        Icon icon = IconProvider.getBellIcon(22, typeColor);
        if ("SUCCESS".equalsIgnoreCase(type)) {
            typeColor = new Color(34, 197, 94); // Green
            icon = IconProvider.getCheckIcon(22, typeColor);
        } else if ("WARNING".equalsIgnoreCase(type)) {
            typeColor = new Color(245, 158, 11); // Amber
            icon = IconProvider.getClockIcon(22, typeColor);
        } else if ("ERROR".equalsIgnoreCase(type)) {
            typeColor = new Color(239, 68, 68); // Red
            icon = IconProvider.getBellIcon(22, typeColor);
        }

        // Set JWindow properties
        setSize(width, height);
        setAlwaysOnTop(true);
        setFocusableWindowState(false);
        try {
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            if (gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.TRANSLUCENT)) {
                setBackground(new Color(0, 0, 0, 0)); // Transparent window background for custom shapes
            } else {
                setBackground(bg);
            }
        } catch (Exception e) {
            setBackground(bg);
        }

        // Custom shape (rounded corners)
        setShape(new RoundRectangle2D.Double(0, 0, width, height, 12, 12));

        // Root container with custom paint for background and border
        Color finalTypeColor = typeColor;
        JPanel container = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background card
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Draw left colored accent stripe
                g2.setColor(finalTypeColor);
                g2.fillRoundRect(0, 0, 6, getHeight(), 6, 6);
                g2.fillRect(3, 0, 3, getHeight()); // flatten right side of stripe
                
                // Draw outline border
                g2.setColor(dark ? new Color(70, 70, 75) : new Color(200, 200, 205));
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                
                g2.dispose();
            }
        };
        container.setBorder(new EmptyBorder(10, 15, 10, 15));
        container.setOpaque(false);

        // Icon Container
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setPreferredSize(new Dimension(30, height));
        container.add(lblIcon, BorderLayout.WEST);

        // Content Panel (Title & Body)
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(fg);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea txtMsg = new JTextArea(message);
        txtMsg.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtMsg.setForeground(secondaryFg);
        txtMsg.setLineWrap(true);
        txtMsg.setWrapStyleWord(true);
        txtMsg.setOpaque(false);
        txtMsg.setEditable(false);
        txtMsg.setFocusable(false);
        txtMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtMsg.setMargin(new Insets(4, 0, 0, 0));

        contentPanel.add(lblTitle);
        contentPanel.add(Box.createVerticalStrut(2));
        contentPanel.add(txtMsg);
        
        container.add(contentPanel, BorderLayout.CENTER);

        // Close Button
        JLabel btnClose = new JLabel("✕");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClose.setForeground(secondaryFg);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setBorder(new EmptyBorder(0, 5, 0, 0));
        btnClose.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dismiss();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnClose.setForeground(fg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnClose.setForeground(secondaryFg);
            }
        });
        
        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.setOpaque(false);
        eastPanel.add(btnClose, BorderLayout.NORTH);
        container.add(eastPanel, BorderLayout.EAST);

        setContentPane(container);

        // Calculate positions relative to the screen (bottom-right corner)
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle screenBounds = ge.getMaximumWindowBounds();
        int x = screenBounds.x + screenBounds.width - width - 25;
        int y = screenBounds.y + screenBounds.height - height - 25;
        
        this.targetX = x;
        this.targetY = y;
        this.startY = y + 40;

        // Slide Up Entrance Animation
        setLocation(targetX, startY);
        setVisible(true);
        toFront();

        Timer entranceTimer = new Timer(10, null);
        entranceTimer.addActionListener(e -> {
            Point p = getLocation();
            if (p.y > targetY) {
                int nextY = Math.max(targetY, p.y - 3);
                setLocation(targetX, nextY);
            } else {
                entranceTimer.stop();
            }
        });
        entranceTimer.start();

        // Auto Close Timer (5 seconds)
        autoCloseTimer = new Timer(5000, e -> dismiss());
        autoCloseTimer.setRepeats(false);
        autoCloseTimer.start();
    }

    /**
     * Slides down and disposes the notification window.
     */
    public synchronized void dismiss() {
        if (isDismissing) return;
        isDismissing = true;

        if (autoCloseTimer != null && autoCloseTimer.isRunning()) {
            autoCloseTimer.stop();
        }

        Timer exitTimer = new Timer(10, null);
        exitTimer.addActionListener(e -> {
            Point p = getLocation();
            if (p.y < startY) {
                int nextY = Math.min(startY, p.y + 3);
                setLocation(targetX, nextY);
            } else {
                exitTimer.stop();
                dispose();
            }
        });
        exitTimer.start();
    }
}
