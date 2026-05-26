package com.kanban.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Task {
    private int id;
    private String title;
    private String description;
    private Integer categoryId;
    private Category category; // Loaded helper
    private String priority; // LOW, MEDIUM, HIGH, CRITICAL
    private String status; // TODO, IN_PROGRESS, REVIEW, DONE
    private Date dueDate;
    private Date createdAt;
    private Date updatedAt;
    private List<SubTask> subTasks = new ArrayList<>();

    public Task() {
    }

    public Task(int id, String title, String description, Integer categoryId, String priority, String status, Date dueDate, Date createdAt, Date updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.categoryId = categoryId;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
        if (category != null) {
            this.categoryId = category.getId();
        }
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<SubTask> getSubTasks() {
        return subTasks;
    }

    public void setSubTasks(List<SubTask> subTasks) {
        this.subTasks = subTasks;
    }

    public int getCompletedSubTaskCount() {
        int count = 0;
        for (SubTask st : subTasks) {
            if (st.isDone()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalSubTaskCount() {
        return subTasks.size();
    }

    public double getCompletionPercentage() {
        if (subTasks.isEmpty()) {
            return "DONE".equals(status) ? 100.0 : 0.0;
        }
        return (double) getCompletedSubTaskCount() / getTotalSubTaskCount() * 100.0;
    }
}
