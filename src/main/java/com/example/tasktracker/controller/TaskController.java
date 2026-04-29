package com.example.tasktracker.controller;

import com.example.tasktracker.dto.TaskRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// @RestController tells Spring:
// "This class handles HTTP requests and returns JSON responses."
@RestController

// Base URL for all endpoints in this controller.
// Every route here starts with /api/tasks.
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    // Constructor injection.
    // Spring gives this controller the TaskService object automatically.
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // POST /api/tasks
    // Creates a new task.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // returns 201 Created instead of 200 OK
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request) {
        return taskService.createTask(request);
    }

    // GET /api/tasks
    // Gets all tasks.
    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
    }

    // GET /api/tasks/{id}
    // Gets one task by ID.
    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    // PUT /api/tasks/{id}
    // Updates an existing task by ID.
    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {

        return taskService.updateTask(id, request);
    }

    // DELETE /api/tasks/{id}
    // Deletes an existing task by ID.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // returns 204 No Content
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }
}