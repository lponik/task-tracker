package com.example.tasktracker.service;

import com.example.tasktracker.dto.TaskRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.model.Task;
import com.example.tasktracker.model.TaskStatus;
import com.example.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import com.example.tasktracker.exception.TaskNotFoundException;
import com.example.tasktracker.exception.DuplicateTaskTitleException;

// @Service tells Spring:
// "This class contains application/business logic.
// Create and manage an instance of it for me."
@Service
public class TaskService {

    // The service needs the repository so it can talk to the database.
    // final means this dependency should not change after construction.
    private final TaskRepository taskRepository;

    // Constructor injection:
    // Spring automatically passes in a TaskRepository object here.
    // We do not manually write: new TaskRepository()
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // This method handles the "CREATE task" use case.
    // It receives a TaskRequest DTO from the controller.
    public TaskResponse createTask(TaskRequest request) {

        // Business rule:
        // Before creating a task, check if another task already has this title.
        // This calls the custom repository method:
        if (taskRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new DuplicateTaskTitleException(request.getTitle());
        }

        // Convert DTO -> Entity.
        // Task is the database entity object.
        Task task = new Task();

        // Copy request data into the entity.
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());

        if (request.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        } else {
            task.setStatus(request.getStatus());
        }

        task.setDueDate(request.getDueDate());

        // Save the entity to PostgreSQL.
        Task savedTask = taskRepository.save(task);

        // Convert Entity -> DTO.
        return toResponse(savedTask);
    }

    // get all tasks case
    public List<TaskResponse> getAllTasks() {
        // findAll() is built into JpaRepository.
        return taskRepository.findAll()
                .stream()              // process each Task one by one
                .map(this::toResponse) //"For each Task, run toResponse(task)"
                .toList();             // convert back into a list
    }

    public TaskResponse updateTask(Long id, TaskRequest request){
        // find the task first, check if it exists
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        //use the business rule defined in TaskRepository for duplicates while updating./
        if (taskRepository.existsByTitleIgnoreCaseAndIdNot(request.getTitle(), id)){
            throw new DuplicateTaskTitleException(request.getTitle());
        }

        // Update the existing entity with the new request data.
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        // if user makes status null, set to TODO
        if (request.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        } else {
            task.setStatus(request.getStatus());
        }
        Task updatedTask = taskRepository.save(task);
        return toResponse(updatedTask);
    }
    public void deleteTask(Long id){
        // find the task first, check if it exists
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        taskRepository.delete(task);
    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        return toResponse(task);
    }

    // Private helper method.
    // It converts a Task entity into a TaskResponse DTO.
    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
