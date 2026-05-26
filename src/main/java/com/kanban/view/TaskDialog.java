package com.kanban.view;

import com.kanban.config.ThemeManager;
import com.kanban.dao.CategoryDAO;
import com.kanban.dao.TaskDAO;
import com.kanban.model.Category;
import com.kanban.model.SubTask;
import com.kanban.model.Task;
import com.kanban.view.components.IconProvider;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TaskDialog extends JDialog {
    private final TaskDAO taskDAO = new TaskDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final JFrame parentFrame;
    private final Task existingTask;
    private boolean saved = false;

    // Fields
    private JTextField txtTitle;
    private JTextArea txtDesc;
    private JComboBox<Category> cbCategory;
    private JComboBox<String> cbPriority;
    private JComboBox<String> cbStatus;
    private JSpinner spinDueDate;
    private JCheckBox chkHasDueDate;

    // Checklist panel
    private DefaultListModel<SubTaskItem> subTaskListModel;
    private JList<SubTaskItem> subTaskJList;
    private JTextField txtNewSubTask;
    private JButton btnAddSubTask;
    private JButton btnRemoveSubTask;

    public TaskDialog(JFrame parent, Task taskToEdit) {
        super(parent, (taskToEdit == null || taskToEdit.getId() == 0) ? "Thêm Công Việc Mới" : "Chỉnh Sửa Công Việc", true);
        this.parentFrame = parent;
        this.existingTask = taskToEdit;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(true);

        initUI();
        
        if (existingTask != null) {
            loadTaskData();
        } else {
            // Set default date to today + 1 day
            spinDueDate.setValue(new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000));
        }

        pack();
        setSize(550, 650);
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        JPanel contentPane = new JPanel(new BorderLayout(15, 15));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPane.setBackground(ThemeManager.getBackgroundColor());
        setContentPane(contentPane);

        // Header
        JLabel lblHeader = new JLabel(
            (existingTask == null || existingTask.getId() == 0) ? "TẠO CÔNG VIỆC MỚI" : "CHỈNH SỬA CÔNG VIỆC",
            (existingTask == null || existingTask.getId() == 0) ? IconProvider.getPlusIcon(18, ThemeManager.getAccentColor()) : IconProvider.getEditIcon(18, ThemeManager.getAccentColor()),
            SwingConstants.CENTER
        );
        lblHeader.setIconTextGap(10);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(ThemeManager.getAccentColor());
        contentPane.add(lblHeader, BorderLayout.NORTH);

        // Form Container (Scrollable because of subtask list)
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);

        // Form Details
        JPanel formDetails = new JPanel(new GridBagLayout());
        formDetails.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.weightx = 1.0;

        Color textCol = ThemeManager.getTextColor();

        // 1. Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        JLabel lblTitle = new JLabel("Tiêu đề:");
        lblTitle.setForeground(textCol);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formDetails.add(lblTitle, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtTitle = new JTextField();
        txtTitle.putClientProperty("JTextField.placeholderText", "Nhập tiêu đề công việc...");
        formDetails.add(txtTitle, gbc);

        // 2. Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        JLabel lblDesc = new JLabel("Chi tiết:");
        lblDesc.setForeground(textCol);
        lblDesc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formDetails.add(lblDesc, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtDesc = new JTextArea(3, 20);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(txtDesc);
        formDetails.add(descScroll, gbc);

        // 3. Category
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        JLabel lblCat = new JLabel("Danh mục:");
        lblCat.setForeground(textCol);
        lblCat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formDetails.add(lblCat, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        cbCategory = new JComboBox<>();
        loadCategories();
        formDetails.add(cbCategory, gbc);

        // 4. Priority
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.25;
        JLabel lblPrio = new JLabel("Độ ưu tiên:");
        lblPrio.setForeground(textCol);
        lblPrio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formDetails.add(lblPrio, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        cbPriority = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH", "CRITICAL"});
        cbPriority.setSelectedItem("MEDIUM");
        formDetails.add(cbPriority, gbc);

        // 5. Status
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.25;
        JLabel lblStatus = new JLabel("Trạng thái:");
        lblStatus.setForeground(textCol);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formDetails.add(lblStatus, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        cbStatus = new JComboBox<>(new String[]{"TODO", "IN_PROGRESS", "REVIEW", "DONE"});
        formDetails.add(cbStatus, gbc);

        // 6. Due Date
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.25;
        chkHasDueDate = new JCheckBox("Hạn chót:");
        chkHasDueDate.setSelected(true);
        chkHasDueDate.setForeground(textCol);
        chkHasDueDate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkHasDueDate.setOpaque(false);
        formDetails.add(chkHasDueDate, gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        spinDueDate = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinDueDate, "dd/MM/yyyy HH:mm");
        spinDueDate.setEditor(dateEditor);
        formDetails.add(spinDueDate, gbc);

        chkHasDueDate.addActionListener(e -> spinDueDate.setEnabled(chkHasDueDate.isSelected()));

        formContainer.add(formDetails);
        formContainer.add(Box.createVerticalStrut(15));

        // --- SUBTASK CHECKLIST SECTION ---
        JPanel checklistPanel = new JPanel(new BorderLayout(5, 5));
        checklistPanel.setOpaque(false);
        checklistPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeManager.isDarkMode() ? new Color(60, 60, 60) : new Color(200, 200, 200)),
                " Checklist công việc phụ ",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                ThemeManager.getAccentColor()
        ));

        // Checklist Add row
        JPanel addRow = new JPanel(new BorderLayout(5, 0));
        addRow.setOpaque(false);
        txtNewSubTask = new JTextField();
        txtNewSubTask.putClientProperty("JTextField.placeholderText", "Thêm mục checklist mới...");
        
        btnAddSubTask = new JButton("Thêm");
        btnAddSubTask.addActionListener(e -> addSubTaskItem());
        txtNewSubTask.addActionListener(e -> addSubTaskItem());

        addRow.add(txtNewSubTask, BorderLayout.CENTER);
        addRow.add(btnAddSubTask, BorderLayout.EAST);
        checklistPanel.add(addRow, BorderLayout.NORTH);

        // Checklist list view
        subTaskListModel = new DefaultListModel<>();
        subTaskJList = new JList<>(subTaskListModel);
        subTaskJList.setCellRenderer(new SubTaskCellRenderer());
        subTaskJList.setBackground(ThemeManager.getCardBackgroundColor());
        
        // Double-click to toggle check status
        subTaskJList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) {
                    int index = subTaskJList.locationToIndex(evt.getPoint());
                    if (index >= 0) {
                        SubTaskItem item = subTaskListModel.getElementAt(index);
                        // Only toggle check box if clicked near the left edge
                        if (evt.getX() < 30) {
                            item.isDone = !item.isDone;
                            subTaskJList.repaint();
                        }
                    }
                }
            }
        });

        JScrollPane listScroll = new JScrollPane(subTaskJList);
        listScroll.setPreferredSize(new Dimension(300, 120));
        checklistPanel.add(listScroll, BorderLayout.CENTER);

        // Checklist action button row
        JPanel checklistActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        checklistActions.setOpaque(false);
        btnRemoveSubTask = new JButton("Xóa mục chọn");
        btnRemoveSubTask.addActionListener(e -> {
            int selected = subTaskJList.getSelectedIndex();
            if (selected >= 0) {
                subTaskListModel.remove(selected);
            }
        });
        checklistActions.add(btnRemoveSubTask);
        checklistPanel.add(checklistActions, BorderLayout.SOUTH);

        formContainer.add(checklistPanel);

        // ScrollPane for entire form container
        JScrollPane formScroll = new JScrollPane(formContainer);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        contentPane.add(formScroll, BorderLayout.CENTER);

        // Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setOpaque(false);

        JButton btnSave = new JButton("Lưu lại");
        btnSave.putClientProperty("JButton.buttonType", "accent");
        btnSave.setPreferredSize(new Dimension(100, 28));
        btnSave.addActionListener(e -> saveTask());

        JButton btnCancel = new JButton("Hủy");
        btnCancel.setPreferredSize(new Dimension(80, 28));
        btnCancel.addActionListener(e -> dispose());

        footer.add(btnSave);
        footer.add(btnCancel);
        contentPane.add(footer, BorderLayout.SOUTH);
    }

    private void loadCategories() {
        new Thread(() -> {
            var cats = categoryDAO.getAllCategories();
            SwingUtilities.invokeLater(() -> {
                cbCategory.removeAllItems();
                cbCategory.addItem(null); // No category option
                for (Category c : cats) {
                    cbCategory.addItem(c);
                }
                
                // Re-select category if editing
                if (existingTask != null && existingTask.getCategory() != null) {
                    for (int i = 0; i < cbCategory.getItemCount(); i++) {
                        Category item = cbCategory.getItemAt(i);
                        if (item != null && item.getId() == existingTask.getCategoryId()) {
                            cbCategory.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            });
        }).start();
    }

    private void loadTaskData() {
        txtTitle.setText(existingTask.getTitle() != null ? existingTask.getTitle() : "");
        txtDesc.setText(existingTask.getDescription() != null ? existingTask.getDescription() : "");
        
        if (existingTask.getPriority() != null) {
            cbPriority.setSelectedItem(existingTask.getPriority());
        } else {
            cbPriority.setSelectedItem("MEDIUM");
        }
        
        if (existingTask.getStatus() != null) {
            cbStatus.setSelectedItem(existingTask.getStatus());
        } else {
            cbStatus.setSelectedItem("TODO");
        }
        
        if (existingTask.getDueDate() != null) {
            chkHasDueDate.setSelected(true);
            spinDueDate.setEnabled(true);
            spinDueDate.setValue(existingTask.getDueDate());
        } else {
            chkHasDueDate.setSelected(false);
            spinDueDate.setEnabled(false);
            // Default date to today + 1 day
            spinDueDate.setValue(new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000));
        }

        // Load Subtasks
        if (existingTask.getSubTasks() != null) {
            for (SubTask st : existingTask.getSubTasks()) {
                subTaskListModel.addElement(new SubTaskItem(st.getTitle(), st.isDone()));
            }
        }
    }

    private void addSubTaskItem() {
        String title = txtNewSubTask.getText().trim();
        if (!title.isEmpty()) {
            subTaskListModel.addElement(new SubTaskItem(title, false));
            txtNewSubTask.setText("");
            txtNewSubTask.requestFocus();
        }
    }

    private void saveTask() {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tiêu đề không được để trống.",
                    "Lỗi Dữ Liệu",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldStatus = existingTask != null ? existingTask.getStatus() : null;
        String newStatus = (String) cbStatus.getSelectedItem();

        Task task = existingTask != null ? existingTask : new Task();
        task.setTitle(title);
        task.setDescription(txtDesc.getText().trim());
        
        Category selectedCat = (Category) cbCategory.getSelectedItem();
        task.setCategory(selectedCat);
        task.setPriority((String) cbPriority.getSelectedItem());
        task.setStatus(newStatus);
        
        if (chkHasDueDate.isSelected()) {
            task.setDueDate((Date) spinDueDate.getValue());
        } else {
            task.setDueDate(null);
        }

        // Build list of subtasks
        List<SubTask> subTasks = new ArrayList<>();
        for (int i = 0; i < subTaskListModel.size(); i++) {
            SubTaskItem item = subTaskListModel.getElementAt(i);
            SubTask st = new SubTask();
            st.setTitle(item.title);
            st.setDone(item.isDone);
            if (existingTask != null) {
                st.setTaskId(existingTask.getId());
            }
            subTasks.add(st);
        }
        task.setSubTasks(subTasks);

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            boolean success;
            boolean isNew = (existingTask == null || existingTask.getId() == 0);
            if (isNew) {
                success = taskDAO.addTask(task);
                if (success) {
                    new com.kanban.dao.NotificationDAO().addNotification(new com.kanban.model.Notification(
                        "Thêm công việc",
                        "Công việc '" + task.getTitle() + "' đã được thêm thành công!",
                        "SUCCESS"
                    ));
                    if (parentFrame instanceof MainFrame) {
                        SwingUtilities.invokeLater(() -> {
                            ((MainFrame) parentFrame).showWindowsNotification(
                                "Thêm công việc",
                                "Công việc '" + task.getTitle() + "' đã được thêm thành công!",
                                "SUCCESS"
                            );
                        });
                    }
                }
            } else {
                success = taskDAO.updateTask(task);
                if (success) {
                    if (oldStatus != null && !oldStatus.equals(newStatus)) {
                        String oldStatusStr = getFriendlyStatus(oldStatus);
                        String newStatusStr = getFriendlyStatus(newStatus);
                        new com.kanban.dao.NotificationDAO().addNotification(new com.kanban.model.Notification(
                            "Di chuyển công việc",
                            "Công việc '" + task.getTitle() + "' đã chuyển từ '" + oldStatusStr + "' sang '" + newStatusStr + "'",
                            "SUCCESS"
                        ));
                        if (parentFrame instanceof MainFrame) {
                            SwingUtilities.invokeLater(() -> {
                                ((MainFrame) parentFrame).showWindowsNotification(
                                    "Di chuyển công việc",
                                    "Công việc '" + task.getTitle() + "' đã chuyển sang '" + newStatusStr + "'",
                                    "SUCCESS"
                                );
                            });
                        }
                    }
                }
            }

            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (success) {
                    saved = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Lưu công việc thất bại. Vui lòng thử lại.",
                            "Lỗi Cơ Sở Dữ Liệu",
                            JOptionPane.ERROR_MESSAGE);
                }
            });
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

    public boolean isSaved() {
        return saved;
    }

    // Helper model representing a checklist item in dialog UI
    private static class SubTaskItem {
        String title;
        boolean isDone;

        public SubTaskItem(String title, boolean isDone) {
            this.title = title;
            this.isDone = isDone;
        }
    }

    // Custom cell renderer to display checklist items with high-DPI checkboxes
    private static class SubTaskCellRenderer extends JPanel implements ListCellRenderer<SubTaskItem> {
        private final JCheckBox checkBox;
        private final JLabel label;

        public SubTaskCellRenderer() {
            setLayout(new BorderLayout(8, 0));
            setBorder(new EmptyBorder(5, 8, 5, 8));
            setOpaque(true);

            checkBox = new JCheckBox();
            checkBox.setOpaque(false);
            checkBox.setFocusable(false);
            
            label = new JLabel();
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            add(checkBox, BorderLayout.WEST);
            add(label, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends SubTaskItem> list, SubTaskItem item, int index, boolean isSelected, boolean cellHasFocus) {
            checkBox.setSelected(item.isDone);
            label.setText(item.title);

            // Strike through if done
            if (item.isDone) {
                label.setText("<html><s>" + item.title + "</s></html>");
                label.setForeground(Color.GRAY);
            } else {
                label.setForeground(list.getForeground());
            }

            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }

            return this;
        }
    }
}
