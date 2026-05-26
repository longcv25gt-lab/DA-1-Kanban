package com.kanban.model;

public class SubTask {
    private int id;
    private int taskId;
    private String title;
    private boolean isDone;

    public SubTask() {
    }

    public SubTask(int id, int taskId, String title, boolean isDone) {
        this.id = id;
        this.taskId = taskId;
        this.title = title;
        this.isDone = isDone;
    }

    public SubTask(int taskId, String title, boolean isDone) {
        this.taskId = taskId;
        this.title = title;
        this.isDone = isDone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
    }

    @Override
    public String toString() {
        return title;
    }
}
