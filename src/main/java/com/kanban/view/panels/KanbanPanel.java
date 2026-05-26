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
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class KanbanPanel extends JPanel {
    private final MainFrame parentFrame;
    private final TaskDAO taskDAO = new TaskDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private KanbanColumn colTodo;
    private KanbanColumn colInProgress;
    private KanbanColumn colReview;
    private KanbanColumn colDone;

    private JComboBox<Object> cbFilterCategory;
    private JButton btnAddTask;
    
    private JLabel lblTitle;
    private JLabel lblFilter;
    private boolean isUpdatingComboBox = false;

    public KanbanPanel(MainFrame parent) {
        this.parentFrame = parent;

        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- 1. Top Controls Bar ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        // Header Title
        lblTitle = new JLabel("Bảng Công Việc Kanban", IconProvider.getKanbanIcon(24, ThemeManager.getAccentColor()), SwingConstants.LEFT);
        lblTitle.setIconTextGap(10);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(ThemeManager.getTextColor());
        topBar.add(lblTitle, BorderLayout.WEST);

        // Filter & Add Button Panel
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actions.setOpaque(false);

        lblFilter = new JLabel("Danh mục:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFilter.setForeground(ThemeManager.getTextColor());
        actions.add(lblFilter);

        cbFilterCategory = new JComboBox<>();
        cbFilterCategory.setPreferredSize(new Dimension(150, 28));
        cbFilterCategory.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cbFilterCategory.addActionListener(e -> {
            if (!isUpdatingComboBox) {
                filterTasks();
            }
        });
        actions.add(cbFilterCategory);

        btnAddTask = new JButton("Thêm Công Việc", IconProvider.getPlusIcon(14, Color.WHITE));
        btnAddTask.setIconTextGap(6);
        btnAddTask.putClientProperty("JButton.buttonType", "accent");
        btnAddTask.setPreferredSize(new Dimension(160, 28));
        btnAddTask.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAddTask.addActionListener(e -> addNewTask());
        actions.add(btnAddTask);

        topBar.add(actions, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- 2. Columns Scroll Container ---
        JPanel columnsRow = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Container parent = getParent();
                if (parent instanceof JViewport) {
                    int viewportWidth = parent.getWidth();
                    int width = Math.max(1100, viewportWidth);
                    return new Dimension(width, parent.getHeight());
                }
                return super.getPreferredSize();
            }
        };
        columnsRow.setLayout(new GridLayout(1, 4, 15, 0));
        columnsRow.setOpaque(false);

        colTodo = new KanbanColumn("Cần làm (Todo)", new Color(79, 70, 229), this); // Indigo
        colInProgress = new KanbanColumn("Đang làm (In Progress)", new Color(245, 158, 11), this); // Amber
        colReview = new KanbanColumn("Kiểm tra (Review)", new Color(249, 115, 22), this); // Orange
        colDone = new KanbanColumn("Đã xong (Done)", new Color(16, 185, 129), this); // Emerald

        columnsRow.add(colTodo);
        columnsRow.add(colInProgress);
        columnsRow.add(colReview);
        columnsRow.add(colDone);

        JScrollPane scroll = new JScrollPane(columnsRow);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        // Load categories in JComboBox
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
                
                loadAndDistributeTasks();
            });
        }).start();
    }

    private void filterTasks() {
        loadAndDistributeTasks();
    }

    private void loadAndDistributeTasks() {
        Object selected = cbFilterCategory.getSelectedItem();
        Integer selectedCatId = null;
        if (selected instanceof Category) {
            selectedCatId = ((Category) selected).getId();
        }
        
        final Integer filterId = selectedCatId;

        new Thread(() -> {
            List<Task> allTasks = taskDAO.getAllTasks();
            
            // Distribute lists
            List<Task> listTodo = new ArrayList<>();
            List<Task> listInProgress = new ArrayList<>();
            List<Task> listReview = new ArrayList<>();
            List<Task> listDone = new ArrayList<>();

            for (Task t : allTasks) {
                // Apply Category filter if selected
                if (filterId != null && (t.getCategoryId() == null || !t.getCategoryId().equals(filterId))) {
                    continue;
                }

                String status = t.getStatus();
                switch (status) {
                    case "TODO": listTodo.add(t); break;
                    case "IN_PROGRESS": listInProgress.add(t); break;
                    case "REVIEW": listReview.add(t); break;
                    case "DONE": listDone.add(t); break;
                }
            }

            SwingUtilities.invokeLater(() -> {
                colTodo.populateCards(listTodo);
                colInProgress.populateCards(listInProgress);
                colReview.populateCards(listReview);
                colDone.populateCards(listDone);
            });
        }).start();
    }

    private void addNewTask() {
        TaskDialog dialog = new TaskDialog(parentFrame, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            parentFrame.triggerRefreshAll();
        }
    }

    public MainFrame getParentFrame() {
        return parentFrame;
    }

    public void updateTheme() {
        setBackground(ThemeManager.getBackgroundColor());
        if (lblTitle != null) {
            lblTitle.setForeground(ThemeManager.getTextColor());
            lblTitle.setIcon(IconProvider.getKanbanIcon(24, ThemeManager.getAccentColor()));
        }
        if (lblFilter != null) {
            lblFilter.setForeground(ThemeManager.getTextColor());
        }
        if (colTodo != null) colTodo.updateTheme();
        if (colInProgress != null) colInProgress.updateTheme();
        if (colReview != null) colReview.updateTheme();
        if (colDone != null) colDone.updateTheme();
    }
}
