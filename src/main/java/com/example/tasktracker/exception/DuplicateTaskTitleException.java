package com.example.tasktracker.exception;

// This exception is used when a title already exists.
public class DuplicateTaskTitleException extends RuntimeException {

    public DuplicateTaskTitleException(String title) {
        super("Task title already exists: " + title);
    }
}