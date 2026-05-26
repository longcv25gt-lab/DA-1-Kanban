package com.kanban.config;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;

public class ThemeManager {
    private static final String CONFIG_FILE = "theme_settings.properties";
    private static boolean isDarkMode = true; // Default to dark mode

    static {
        loadSettings();
    }

    private static void loadSettings() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            Properties props = new Properties();
            try (InputStream input = new FileInputStream(file)) {
                props.load(input);
                isDarkMode = Boolean.parseBoolean(props.getProperty("theme.dark", "true"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void saveSettings() {
        Properties props = new Properties();
        props.setProperty("theme.dark", String.valueOf(isDarkMode));
        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            props.store(output, "Smart Kanban Planner Theme Settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean isDarkMode() {
        return isDarkMode;
    }

    public static void applyTheme() {
        try {
            if (isDarkMode) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                // Custom Dark styling overrides
                UIManager.put("Button.arc", 8);
                UIManager.put("Component.arc", 8);
                UIManager.put("ProgressBar.arc", 8);
                UIManager.put("TextComponent.arc", 8);
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
                UIManager.put("Button.arc", 8);
                UIManager.put("Component.arc", 8);
                UIManager.put("ProgressBar.arc", 8);
                UIManager.put("TextComponent.arc", 8);
            }
            FlatLaf.updateUI();
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf theme.");
            e.printStackTrace();
        }
    }

    public static void toggleTheme(JFrame frame) {
        isDarkMode = !isDarkMode;
        saveSettings();
        applyTheme();
        
        // Refresh component tree hierarchy
        if (frame != null) {
            SwingUtilities.updateComponentTreeUI(frame);
            if (frame instanceof com.kanban.view.MainFrame) {
                ((com.kanban.view.MainFrame) frame).updateTheme();
            }
            frame.revalidate();
            frame.repaint();
        }
    }

    // Get a color that matches the current theme
    public static Color getBackgroundColor() {
        return isDarkMode ? new Color(30, 30, 30) : new Color(245, 245, 247);
    }

    public static Color getCardBackgroundColor() {
        return isDarkMode ? new Color(40, 40, 40) : Color.WHITE;
    }

    public static Color getSidebarBackgroundColor() {
        return isDarkMode ? new Color(22, 22, 22) : new Color(230, 230, 235);
    }

    public static Color getTextColor() {
        return isDarkMode ? new Color(220, 220, 220) : new Color(30, 30, 30);
    }

    public static Color getSecondaryTextColor() {
        return isDarkMode ? new Color(150, 150, 150) : new Color(110, 110, 110);
    }

    public static Color getAccentColor() {
        return new Color(79, 70, 229); // Indigo (#4F46E5)
    }
}
