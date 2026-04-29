package com.example.tasktracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.HashMap;
import java.util.Map;

// This class catches exceptions thrown from controllers/services
// and converts them into clean HTTP responses.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles when a task is not found.
    // Example: GET /api/tasks/999
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ApiError> handleTaskNotFound(TaskNotFoundException ex) {

        ApiError error = new ApiError(
                HttpStatus.NOT_FOUND.value(), // 404
                "Not Found",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Handles when someone tries to create/update a duplicate title.
    // Example: creating another task called "Study"
    @ExceptionHandler(DuplicateTaskTitleException.class)
    public ResponseEntity<ApiError> handleDuplicateTitle(DuplicateTaskTitleException ex) {

        ApiError error = new ApiError(
                HttpStatus.CONFLICT.value(), // 409
                "Conflict",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // Handles validation errors from @Valid.
    // Example: title is blank, title is too long, or dueDate is in the past.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        // This map will store field name -> validation message.
        // Example: "title" -> "Title is required"
        Map<String, String> errors = new HashMap<>();

        // ex.getBindingResult().getFieldErrors()
        // gives us all the validation errors for individual fields.
        ex.getBindingResult().getFieldErrors().forEach(error -> {

            // error.getField() gives the field name, like "title"
            // error.getDefaultMessage() gives the message from the annotation
            errors.put(error.getField(), error.getDefaultMessage());
        });

        // Return 400 Bad Request because the client sent invalid input.
        return ResponseEntity.badRequest().body(errors);
    }

}

