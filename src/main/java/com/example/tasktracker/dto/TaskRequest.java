package com.example.tasktracker.dto;

import com.example.tasktracker.model.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// TaskRequest represents the JSON body the client sends to the API.
// Example:
// {
//   "title": "Study Spring Boot",
//   "description": "Review DTOs and validation",
//   "status": "TODO",
//   "dueDate": "2026-05-01"
// }
public class TaskRequest {

    // This is API-level validation before we try to save anything to the DB.
    @NotBlank(message = "Title cannot be blank")

    @Size(max = 100, message = "Title cannot exceed 100 characters")
    private String title;

    // Description is optional, but if provided, it cannot exceed 500 chars.
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    private TaskStatus status;

    // This prevents creating tasks due in the past.
    @FutureOrPresent(message = "Due date must be today or in the future")
    private LocalDate dueDate;

    // Getters are needed so Spring/Jackson can read this object
    // after converting JSON into Java.
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}