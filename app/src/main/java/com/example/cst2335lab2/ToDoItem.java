package com.example.cst2335lab2;

public class ToDoItem {

    private final String task;
    private final boolean urgent;

    public ToDoItem(String task, boolean urgent) {
        this.task = task;
        this.urgent = urgent;
    }

    public String getTask() {
        return task;
    }

    public boolean isUrgent() {
        return urgent;
    }
}