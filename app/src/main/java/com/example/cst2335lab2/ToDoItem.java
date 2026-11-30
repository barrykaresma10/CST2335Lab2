package com.example.cst2335lab2;

public class ToDoItem {

    private final long id;
    private final String task;
    private final boolean urgent;

    public ToDoItem(long id, String task, boolean urgent) {
        this.id = id;
        this.task = task;
        this.urgent = urgent;
    }

    public long getId() {
        return id;
    }

    public String getTask() {
        return task;
    }

    public boolean isUrgent() {
        return urgent;
    }
}
