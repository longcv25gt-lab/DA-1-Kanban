package com.kanban.view.panels;

import com.kanban.config.ThemeManager;
import com.kanban.dao.CategoryDAO;
import com.kanban.dao.TaskDAO;
import com.kanban.model.Category;
import com.kanban.model.Task;
import com.kanban.view.MainFrame;
import com.kanban.view.TaskDialog;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class TaskListPanel extends JPanel {
    private final MainFrame parentFrame;
    private final TaskDAO taskDAO = new TaskDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // Filters
    private JTextField txtSearch;
    private JComboBox<Object> cbFilterCategory;
    private JComboBox<String> cbFilterPriority;
    private JComboBox<String> cbFilterStatus;
    
    // Table
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private List<Task> currentTableTasks = new ArrayList<>();

    // Fields for dynamic theme updating
    private JLabel lblTitle;
    private JPanel filterPanel;
    private JLabel lblSearch;
    private JLabel lblCat;
    private JLabel lblPrio;
    private JLabel lblStatus;
    private boolean isUpdatingComboBox = false;
    private boolean filterOverdueOnly = false;
    private boolean isApplyingPreset = false;
    private int hoveredRow = -1;

    public TaskListPanel(MainFrame parent) {
        this.parentFrame = parent;

        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- 1. Top Title ---
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        lblTitle = new JLabel("Tìm Kiếm & Lọc Nâng Cao", IconProvider.getSearchIcon(24, ThemeManager.getAccentColor()), SwingConstants.LEFT);
        lblTitle.setIconTextGap(10);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.getTextColor());
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        // --- 2. Main content: Filters (Top) & Table (Center) ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));
        centerPanel.setOpaque(false);

        // Filter Controls Panel
        filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(ThemeManager.getCardBackgroundColor());
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(225, 225, 225), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        Color textCol = ThemeManager.getTextColor();

        // Row 1: Search text & Category
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.1;
        lblSearch = new JLabel("Tìm từ khóa:");
        lblSearch.setForeground(textCol);
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(lblSearch, gbc);

        gbc.gridx = 1; gbc.weightx = 0.4;
        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm tiêu đề hoặc nội dung chi tiết...");
        txtSearch.putClientProperty("JTextField.showClearButton", true);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                if (!isApplyingPreset) {
                    filterOverdueOnly = false;
                }
                applyFilters();
            }
        });
        filterPanel.add(txtSearch, gbc);

        gbc.gridx = 2; gbc.weightx = 0.1;
        lblCat = new JLabel("Danh mục:");
        lblCat.setForeground(textCol);
        lblCat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(lblCat, gbc);

        gbc.gridx = 3; gbc.weightx = 0.4;
        cbFilterCategory = new JComboBox<>();
        cbFilterCategory.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cbFilterCategory.addActionListener(e -> {
            if (!isUpdatingComboBox) {
                if (!isApplyingPreset) {
                    filterOverdueOnly = false;
                }
                applyFilters();
            }
        });
        filterPanel.add(cbFilterCategory, gbc);

        // Row 2: Priority & Status
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.1;
        lblPrio = new JLabel("Độ ưu tiên:");
        lblPrio.setForeground(textCol);
        lblPrio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(lblPrio, gbc);

        gbc.gridx = 1; gbc.weightx = 0.4;
        cbFilterPriority = new JComboBox<>(new String[]{"Tất cả độ ưu tiên", "LOW", "MEDIUM", "HIGH", "CRITICAL"});
        cbFilterPriority.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cbFilterPriority.addActionListener(e -> {
            if (!isApplyingPreset) {
                filterOverdueOnly = false;
            }
            applyFilters();
        });
        filterPanel.add(cbFilterPriority, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.1;
        lblStatus = new JLabel("Trạng thái:");
        lblStatus.setForeground(textCol);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(lblStatus, gbc);

        gbc.gridx = 3; gbc.weightx = 0.4;
        cbFilterStatus = new JComboBox<>(new String[]{"Tất cả trạng thái", "TODO", "IN_PROGRESS", "REVIEW", "DONE"});
        cbFilterStatus.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cbFilterStatus.addActionListener(e -> {
            if (!isApplyingPreset) {
                filterOverdueOnly = false;
            }
            applyFilters();
        });
        filterPanel.add(cbFilterStatus, gbc);

        centerPanel.add(filterPanel, BorderLayout.NORTH);

        // Table Panel
        String[] columns = {"Tiêu Đề", "Mô Tả", "Danh Mục", "Độ Ưu Tiên", "Trạng Thái", "Hạn Chót"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Immutable cells
            }
        };

        taskTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    if (row == hoveredRow) {
                        c.setBackground(ThemeManager.isDarkMode() ? new Color(55, 55, 65) : new Color(240, 240, 250));
                    } else {
                        c.setBackground(taskTable.getBackground());
                    }
                }
                return c;
            }
        };
        taskTable.setRowHeight(36); // taller row height for beautiful pill rendering
        taskTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        taskTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.getTableHeader().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        taskTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int row = taskTable.rowAtPoint(e.getPoint());
                if (row != hoveredRow) {
                    hoveredRow = row;
                    taskTable.repaint();
                }
                if (row >= 0 && row < taskTable.getRowCount()) {
                    taskTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    taskTable.setCursor(Cursor.getDefaultCursor());
                }
            }
        });
        taskTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                hoveredRow = -1;
                taskTable.repaint();
                taskTable.setCursor(Cursor.getDefaultCursor());
            }
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editSelectedTask();
                }
            }
        });

        // Apply Custom Table Badges Cell Renderer
        BadgeTableCellRenderer badgeRenderer = new BadgeTableCellRenderer();
        taskTable.getColumnModel().getColumn(3).setCellRenderer(badgeRenderer); // Priority column
        taskTable.getColumnModel().getColumn(4).setCellRenderer(badgeRenderer); // Status column

        // Center align category & due date columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        taskTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Category
        taskTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); // Due Date
        
        JScrollPane tableScroll = new JScrollPane(taskTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(60, 60, 60) : new Color(220, 220, 220)));
        centerPanel.add(tableScroll, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // --- 3. Right Action buttons ---
        JPanel rightActions = new JPanel();
        rightActions.setLayout(new BoxLayout(rightActions, BoxLayout.Y_AXIS));
        rightActions.setOpaque(false);
        rightActions.setPreferredSize(new Dimension(150, 400));
        rightActions.setBorder(new EmptyBorder(80, 15, 0, 0));

        JButton btnEdit = new JButton("Chỉnh Sửa", IconProvider.getEditIcon(14, ThemeManager.getTextColor()));
        btnEdit.setMaximumSize(new Dimension(140, 32));
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEdit.setFocusPainted(false);
        btnEdit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEdit.addActionListener(e -> editSelectedTask());

        JButton btnDelete = new JButton("Xóa Bỏ", IconProvider.getDeleteIcon(14, new Color(244, 63, 94)));
        btnDelete.setMaximumSize(new Dimension(140, 32));
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setForeground(new Color(244, 63, 94)); // Red accent
        btnDelete.setFocusPainted(false);
        btnDelete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDelete.addActionListener(e -> deleteSelectedTask());

        rightActions.add(btnEdit);
        rightActions.add(Box.createVerticalStrut(15));
        rightActions.add(btnDelete);

        add(rightActions, BorderLayout.EAST);
    }

    public void refreshData() {
        // Load categories in ComboBox
        new Thread(() -> {
            var cats = categoryDAO.getAllCategories();
            SwingUtilities.invokeLater(() -> {
                Object prevSelected = cbFilterCategory.getSelectedItem();
                
                isUpdatingComboBox = true;
                cbFilterCategory.removeAllItems();
                cbFilterCategory.addItem("Tất cả danh mục");
                
                Object selectedToRestore = "Tất cả danh mục";
                for (Category c : cats) {
                    cbFilterCategory.addItem(c);
                    if (prevSelected != null && prevSelected instanceof Category && 
                        ((Category) prevSelected).getId() == c.getId()) {
                        selectedToRestore = c;
                    }
                }
                cbFilterCategory.setSelectedItem(selectedToRestore);
                isUpdatingComboBox = false;
                
                applyFilters();
            });
        }).start();
    }

    public void clearAllFilters() {
        isApplyingPreset = true;
        txtSearch.setText("");
        if (cbFilterCategory.getItemCount() > 0) {
            cbFilterCategory.setSelectedIndex(0);
        }
        cbFilterPriority.setSelectedIndex(0);
        cbFilterStatus.setSelectedIndex(0);
        filterOverdueOnly = false;
        isApplyingPreset = false;
        applyFilters();
    }

    public void setFilterStatus(String status) {
        isApplyingPreset = true;
        txtSearch.setText("");
        if (cbFilterCategory.getItemCount() > 0) {
            cbFilterCategory.setSelectedIndex(0);
        }
        cbFilterPriority.setSelectedIndex(0);
        cbFilterStatus.setSelectedItem(status);
        filterOverdueOnly = false;
        isApplyingPreset = false;
        applyFilters();
    }

    public void setFilterOverdueOnly(boolean overdueOnly) {
        isApplyingPreset = true;
        txtSearch.setText("");
        if (cbFilterCategory.getItemCount() > 0) {
            cbFilterCategory.setSelectedIndex(0);
        }
        cbFilterPriority.setSelectedIndex(0);
        cbFilterStatus.setSelectedIndex(0);
        this.filterOverdueOnly = overdueOnly;
        isApplyingPreset = false;
        applyFilters();
    }

    private void applyFilters() {
        String query = txtSearch.getText().trim().toLowerCase();
        
        Object selCat = cbFilterCategory.getSelectedItem();
        final Integer filterCatId = (selCat instanceof Category) ? ((Category) selCat).getId() : null;
        
        String selPrio = (String) cbFilterPriority.getSelectedItem();
        final String filterPrio = "Tất cả độ ưu tiên".equals(selPrio) ? null : selPrio;

        String selStat = (String) cbFilterStatus.getSelectedItem();
        final String filterStat = "Tất cả trạng thái".equals(selStat) ? null : selStat;

        new Thread(() -> {
            List<Task> list = taskDAO.getAllTasks();
            List<Task> filtered = new ArrayList<>();
            long now = System.currentTimeMillis();

            for (Task t : list) {
                // Overdue filter
                if (filterOverdueOnly) {
                    boolean isOverdue = !"DONE".equals(t.getStatus()) && t.getDueDate() != null && t.getDueDate().getTime() < now;
                    if (!isOverdue) continue;
                }

                // Search query match
                if (!query.isEmpty()) {
                    boolean titleMatch = t.getTitle().toLowerCase().contains(query);
                    boolean descMatch = t.getDescription() != null && t.getDescription().toLowerCase().contains(query);
                    if (!titleMatch && !descMatch) continue;
                }

                // Category filter
                if (filterCatId != null && (t.getCategoryId() == null || !t.getCategoryId().equals(filterCatId))) {
                    continue;
                }

                // Priority filter
                if (filterPrio != null && !filterPrio.equals(t.getPriority())) {
                    continue;
                }

                // Status filter
                if (filterStat != null && !filterStat.equals(t.getStatus())) {
                    continue;
                }

                filtered.add(t);
            }

            SwingUtilities.invokeLater(() -> populateTable(filtered));
        }).start();
    }

    private void populateTable(List<Task> tasks) {
        currentTableTasks = tasks;
        tableModel.setRowCount(0);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (Task t : tasks) {
            String desc = t.getDescription() != null ? t.getDescription() : "";
            if (desc.length() > 50) desc = desc.substring(0, 47) + "...";

            tableModel.addRow(new Object[]{
                    t.getTitle(),
                    desc,
                    t.getCategory() != null ? t.getCategory().getName() : "-",
                    t.getPriority(),
                    t.getStatus(),
                    t.getDueDate() != null ? sdf.format(t.getDueDate()) : "-"
            });
        }
    }

    private void editSelectedTask() {
        int index = taskTable.getSelectedRow();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một công việc trong bảng để sửa.", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task task = currentTableTasks.get(index);
        TaskDialog dialog = new TaskDialog(parentFrame, task);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            parentFrame.triggerRefreshAll();
        }
    }

    private void deleteSelectedTask() {
        int index = taskTable.getSelectedRow();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một công việc trong bảng để xóa.", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task task = currentTableTasks.get(index);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa công việc: " + task.getTitle() + "?",
                "Xác Nhận Xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                boolean ok = taskDAO.deleteTask(task.getId());
                if (ok) {
                    SwingUtilities.invokeLater(() -> parentFrame.triggerRefreshAll());
                }
            }).start();
        }
    }

    public void updateTheme() {
        setBackground(ThemeManager.getBackgroundColor());
        if (lblTitle != null) {
            lblTitle.setForeground(ThemeManager.getTextColor());
            lblTitle.setIcon(IconProvider.getSearchIcon(24, ThemeManager.getAccentColor()));
        }
        if (filterPanel != null) {
            filterPanel.setBackground(ThemeManager.getCardBackgroundColor());
            filterPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(55, 55, 55) : new Color(225, 225, 225), 1, true),
                    new EmptyBorder(15, 15, 15, 15)
            ));
        }
        if (lblSearch != null) lblSearch.setForeground(ThemeManager.getTextColor());
        if (lblCat != null) lblCat.setForeground(ThemeManager.getTextColor());
        if (lblPrio != null) lblPrio.setForeground(ThemeManager.getTextColor());
        if (lblStatus != null) lblStatus.setForeground(ThemeManager.getTextColor());
        if (taskTable != null) {
            taskTable.setBackground(ThemeManager.getCardBackgroundColor());
            taskTable.setForeground(ThemeManager.getTextColor());
            taskTable.setGridColor(ThemeManager.isDarkMode() ? new Color(50, 50, 50) : new Color(220, 220, 220));
            taskTable.repaint();
        }
    }

    // --- Modern Badge Table Cell Renderer for SaaS Table Style ---
    private static class BadgeTableCellRenderer extends DefaultTableCellRenderer {
        private Color textColor;
        private Color bgColor;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            
            String text = (value != null) ? value.toString() : "";
            configureBadge(text, isSelected);

            return this;
        }

        private void configureBadge(String text, boolean isSelected) {
            if (isSelected) {
                textColor = Color.WHITE;
                bgColor = ThemeManager.getAccentColor();
                setText(text);
                return;
            }

            switch (text) {
                // Priority values
                case "LOW":
                    setText("Thấp");
                    textColor = new Color(4, 120, 87);
                    bgColor = new Color(209, 250, 229);
                    break;
                case "MEDIUM":
                    setText("Trung bình");
                    textColor = new Color(180, 83, 9);
                    bgColor = new Color(254, 243, 199);
                    break;
                case "HIGH":
                    setText("Cao");
                    textColor = new Color(194, 65, 12);
                    bgColor = new Color(255, 237, 213);
                    break;
                case "CRITICAL":
                    setText("Khẩn cấp");
                    textColor = new Color(190, 24, 74);
                    bgColor = new Color(254, 228, 230);
                    break;
                // Status values
                case "TODO":
                    setText("Cần làm");
                    textColor = new Color(79, 70, 229);
                    bgColor = new Color(238, 242, 255);
                    break;
                case "IN_PROGRESS":
                    setText("Đang làm");
                    textColor = new Color(217, 119, 6);
                    bgColor = new Color(254, 243, 199);
                    break;
                case "REVIEW":
                    setText("Kiểm tra");
                    textColor = new Color(234, 88, 12);
                    bgColor = new Color(255, 237, 213);
                    break;
                case "DONE":
                    setText("Đã xong");
                    textColor = new Color(5, 150, 105);
                    bgColor = new Color(209, 250, 229);
                    break;
                default:
                    setText(text);
                    textColor = ThemeManager.getTextColor();
                    bgColor = ThemeManager.getCardBackgroundColor();
                    break;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw background capsule badge
            g2.setColor(bgColor);
            int marginX = 14;
            int marginY = 5;
            g2.fillRoundRect(marginX, marginY, getWidth() - 2 * marginX, getHeight() - 2 * marginY, getHeight() - 2 * marginY, getHeight() - 2 * marginY);
            g2.dispose();

            // Set foreground text color
            setForeground(textColor);
            super.paintComponent(g);
        }
    }
}
