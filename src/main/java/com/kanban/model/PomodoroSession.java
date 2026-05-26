package com.kanban.model;

import java.util.Date;

public class PomodoroSession {
    private int id;
    private Date completedAt;
    private int durationMinutes;

    public PomodoroSession() {
    }

    public PomodoroSession(int id, Date completedAt, int durationMinutes) {
        this.id = id;
        this.completedAt = completedAt;
        this.durationMinutes = durationMinutes;
    }

    public PomodoroSession(int durationMinutes) {
        this.completedAt = new Date();
        this.durationMinutes = durationMinutes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
