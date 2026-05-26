package com.kanban.dao;

import com.kanban.config.DatabaseConfig;
import com.kanban.model.Category;
import com.kanban.model.SubTask;
import com.kanban.model.Task;

import com.kanban.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    // Helper to map SQL row to Task (without subtasks)
    private Task mapTaskRow(ResultSet rs) throws SQLException {
        Task task = new Task(
                rs.getInt("id"),
                rs.getNString("title"),
                rs.getNString("description"),
                rs.getObject("category_id") != null ? rs.getInt("category_id") : null,
                rs.getString("priority"),
                rs.getString("status"),
                rs.getTimestamp("due_date"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
        if (task.getCategoryId() != null) {
            String catName = null;
            String catColor = null;
            try {
                catName = rs.getNString("category_name");
                catColor = rs.getString("category_color");
            } catch (SQLException ignored) {
                // Column not present in ResultSet, fallback to individual query
            }
            if (catName != null) {
                task.setCategory(new Category(task.getCategoryId(), catName, catColor));
            } else {
                task.setCategory(categoryDAO.getCategoryById(task.getCategoryId()));
            }
        }
        return task;
    }

    private void populateSubTasksInBulk(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) return;

        StringBuilder sqlBuilder = new StringBuilder("SELECT id, task_id, title, is_done FROM SubTasks WHERE task_id IN (");
        for (int i = 0; i < tasks.size(); i++) {
            sqlBuilder.append("?");
            if (i < tasks.size() - 1) {
                sqlBuilder.append(",");
            }
        }
        sqlBuilder.append(") ORDER BY id ASC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < tasks.size(); i++) {
                ps.setInt(i + 1, tasks.get(i).getId());
            }

            java.util.Map<Integer, List<SubTask>> subTasksMap = new java.util.HashMap<>();
            for (Task t : tasks) {
                subTasksMap.put(t.getId(), new ArrayList<>());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int taskId = rs.getInt("task_id");
                    SubTask subTask = new SubTask(
                            rs.getInt("id"),
                            taskId,
                            rs.getNString("title"),
                            rs.getBoolean("is_done")
                    );
                    List<SubTask> subList = subTasksMap.get(taskId);
                    if (subList != null) {
                        subList.add(subTask);
                    }
                }
            }

            for (Task t : tasks) {
                t.setSubTasks(subTasksMap.get(t.getId()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Fallback: Individual subtasks fetching in case of SQL errors
            for (Task t : tasks) {
                t.setSubTasks(getSubTasksForTask(t.getId()));
            }
        }
    }

    public List<Task> getAllTasks() {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT t.id, t.title, t.description, t.category_id, t.priority, t.status, t.due_date, t.created_at, t.updated_at, " +
                     "c.name AS category_name, c.color AS category_color " +
                     "FROM Tasks t LEFT JOIN Categories c ON t.category_id = c.id " +
                     "ORDER BY t.due_date ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Task task = mapTaskRow(rs);
                list.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (!list.isEmpty()) {
            populateSubTasksInBulk(list);
        }
        return list;
    }

    public List<Task> getTasksByStatus(String status) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT t.id, t.title, t.description, t.category_id, t.priority, t.status, t.due_date, t.created_at, t.updated_at, " +
                     "c.name AS category_name, c.color AS category_color " +
                     "FROM Tasks t LEFT JOIN Categories c ON t.category_id = c.id " +
                     "WHERE t.status = ? " +
                     "ORDER BY t.due_date ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Task task = mapTaskRow(rs);
                    list.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (!list.isEmpty()) {
            populateSubTasksInBulk(list);
        }
        return list;
    }

    public Task getTaskById(int id) {
        String sql = "SELECT id, title, description, category_id, priority, status, due_date, created_at, updated_at FROM Tasks WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Task task = mapTaskRow(rs);
                    task.setSubTasks(getSubTasksForTask(task.getId()));
                    return task;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addTask(Task task) {
        String sql = "INSERT INTO Tasks (title, description, category_id, priority, status, due_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setNString(1, task.getTitle());
            ps.setNString(2, task.getDescription());
            if (task.getCategoryId() != null) {
                ps.setInt(3, task.getCategoryId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, task.getPriority());
            ps.setString(5, task.getStatus());
            if (task.getDueDate() != null) {
                ps.setTimestamp(6, new Timestamp(task.getDueDate().getTime()));
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        task.setId(rs.getInt(1));
                    }
                }
                
                // Save subtasks if any
                for (SubTask st : task.getSubTasks()) {
                    st.setTaskId(task.getId());
                    addSubTask(st);
                }

                // Log system notification
                notificationDAO.addNotification(new Notification(
                    "Tạo công việc mới",
                    "Đã thêm công việc: " + task.getTitle(),
                    "SUCCESS"
                ));

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateTask(Task task) {
        String sql = "UPDATE Tasks SET title = ?, description = ?, category_id = ?, priority = ?, status = ?, due_date = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setNString(1, task.getTitle());
            ps.setNString(2, task.getDescription());
            if (task.getCategoryId() != null) {
                ps.setInt(3, task.getCategoryId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, task.getPriority());
            ps.setString(5, task.getStatus());
            if (task.getDueDate() != null) {
                ps.setTimestamp(6, new Timestamp(task.getDueDate().getTime()));
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            ps.setInt(7, task.getId());
            
            // Get old task to check if it has transitioned to DONE
            Task oldTask = getTaskById(task.getId());
            boolean wasDone = oldTask != null && "DONE".equals(oldTask.getStatus());
            boolean isDone = "DONE".equals(task.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                // Sync SubTasks: Clear old ones and add new ones (simple sync approach)
                clearSubTasksForTask(task.getId());
                for (SubTask st : task.getSubTasks()) {
                    st.setTaskId(task.getId());
                    addSubTask(st);
                }

                // Log system notification
                if (isDone && !wasDone) {
                    notificationDAO.addNotification(new Notification(
                        "Hoàn thành công việc",
                        "Chúc mừng! Bạn đã hoàn thành công việc: " + task.getTitle(),
                        "SUCCESS"
                    ));
                } else {
                    notificationDAO.addNotification(new Notification(
                        "Cập nhật công việc",
                        "Đã cập nhật công việc: " + task.getTitle(),
                        "INFO"
                    ));
                }

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateTaskStatus(int taskId, String newStatus) {
        String sql = "UPDATE Tasks SET status = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            // Get task info first
            Task task = getTaskById(taskId);
            String title = (task != null) ? task.getTitle() : "không xác định";
            
            ps.setString(1, newStatus);
            ps.setInt(2, taskId);
            
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                if ("DONE".equals(newStatus)) {
                    notificationDAO.addNotification(new Notification(
                        "Hoàn thành công việc",
                        "Chúc mừng! Bạn đã hoàn thành công việc: " + title,
                        "SUCCESS"
                    ));
                } else {
                    String statusVn = newStatus;
                    if ("TODO".equals(newStatus)) statusVn = "Cần làm";
                    else if ("IN_PROGRESS".equals(newStatus)) statusVn = "Đang làm";
                    else if ("REVIEW".equals(newStatus)) statusVn = "Kiểm tra";
                    
                    notificationDAO.addNotification(new Notification(
                        "Di chuyển công việc",
                        String.format("Công việc '%s' đã chuyển sang trạng thái '%s'", title, statusVn),
                        "INFO"
                    ));
                }
            }
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTask(int id) {
        Task task = getTaskById(id);
        String title = (task != null) ? task.getTitle() : "không xác định";
        String sql = "DELETE FROM Tasks WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                notificationDAO.addNotification(new Notification(
                    "Xóa công việc",
                    "Đã xóa công việc: " + title,
                    "DANGER"
                ));
            }
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --- SubTasks Management ---

    public List<SubTask> getSubTasksForTask(int taskId) {
        List<SubTask> list = new ArrayList<>();
        String sql = "SELECT id, task_id, title, is_done FROM SubTasks WHERE task_id = ? ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SubTask(
                            rs.getInt("id"),
                            rs.getInt("task_id"),
                            rs.getNString("title"),
                            rs.getBoolean("is_done")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addSubTask(SubTask subTask) {
        String sql = "INSERT INTO SubTasks (task_id, title, is_done) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, subTask.getTaskId());
            ps.setNString(2, subTask.getTitle());
            ps.setBoolean(3, subTask.isDone());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        subTask.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSubTaskStatus(int subTaskId, boolean isDone) {
        String sql = "UPDATE SubTasks SET is_done = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setBoolean(1, isDone);
            ps.setInt(2, subTaskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean clearSubTasksForTask(int taskId) {
        String sql = "DELETE FROM SubTasks WHERE task_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --- Pomodoro Management ---

    public boolean addPomodoroSession(int durationMinutes) {
        String sql = "INSERT INTO PomodoroSessions (completed_at, duration_minutes) VALUES (GETDATE(), ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, durationMinutes);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getCompletedPomodoroCountThisWeek() {
        // SQL Server query to count rows in current week
        String sql = "SELECT COUNT(*) FROM PomodoroSessions WHERE completed_at >= DATEADD(day, 1 - DATEPART(dw, GETDATE()), CONVERT(date, GETDATE()))";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // --- Performance Scores ---

    public int getCompletedTaskCountThisWeek() {
        String sql = "SELECT COUNT(*) FROM Tasks WHERE status = 'DONE' AND updated_at >= DATEADD(day, 1 - DATEPART(dw, GETDATE()), CONVERT(date, GETDATE()))";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalTaskCountThisWeek() {
        // Any task completed this week or currently active (not done yet)
        String sql = "SELECT COUNT(*) FROM Tasks WHERE status != 'DONE' OR updated_at >= DATEADD(day, 1 - DATEPART(dw, GETDATE()), CONVERT(date, GETDATE()))";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
